package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.os.Build
import android.os.Handler
import android.os.Looper
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.optionalMethod
import eu.hxreborn.pixelinjector.util.orNullIfMissing
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredField
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import io.github.libxposed.api.XposedModule
import java.lang.reflect.Field
import java.lang.reflect.Method

private const val TWEAK = "HideDndIcon"
private const val ZEN_ICON_VIEW_MODEL =
    "com.android.systemui.statusbar.systemstatusicons.zenmode.ui.viewmodel.ZenModeIconViewModel"
private const val VISIBLE_ICONS_LAMBDA =
    "com.android.systemui.statusbar.systemstatusicons.ui.viewmodel.SystemStatusIconsViewModelImpl\$\$ExternalSyntheticLambda0"
private const val APPLICATION = "com.android.systemui.application.impl.SystemUIApplicationImpl"
private const val INITIALIZER = "com.google.android.systemui.SystemUIGoogleInitializer"
private const val SYSUI_COMPONENT =
    "com.google.android.systemui.dagger.DaggerSysUIGoogleGlobalRootComponent\$SysUIGoogleSysUIComponentImpl"
private const val STATE = "androidx.compose.runtime.State"
private const val MUTABLE_STATE = "androidx.compose.runtime.MutableState"

@Volatile private var bindings: DndIconBindings? = null

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

private val switch = Switch(Prefs.HIDE_DND_ICON) { enabled -> bindings?.refresh(enabled) }

internal val hideDndIcon =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs = listOf(switch),
        install = XposedModule::installHideDndIcon,
    )

private class DndIconBindings(
    val visible: Method,
    val visibleIcons: Method,
    private val currentApplication: Method,
    private val initializer: Field,
    private val sysUiComponent: Field,
    private val zenIconViewModel: Field,
    private val zenModeState: Field,
    private val getValue: Method,
    private val setValue: Method,
) {
    fun refresh(enabled: Boolean) {
        mainHandler.post {
            try {
                val app = currentApplication.invoke(null) ?: return@post
                val component = sysUiComponent.get(initializer.get(app)) ?: return@post
                val provider = zenIconViewModel.get(component) ?: return@post
                val viewModel = provider.javaClass.getMethod("get").invoke(provider)
                val state = zenModeState.get(viewModel) ?: return@post
                val mode = getValue.invoke(state)
                setValue.invoke(state, null)
                setValue.invoke(state, mode)
                Logger.info("applied tweak=$TWEAK on=$enabled modeActive=${mode != null}")
            } catch (e: Exception) {
                Logger.warn("refresh failed tweak=$TWEAK reason=${e.reason()}")
            } catch (e: LinkageError) {
                Logger.warn("refresh failed tweak=$TWEAK reason=${e.reason()}")
            }
        }
    }

    companion object {
        fun resolve(cl: ClassLoader): DndIconBindings {
            val viewModel = cl.loadClass(ZEN_ICON_VIEW_MODEL)
            return DndIconBindings(
                visible = viewModel.requiredMethod("getVisible"),
                visibleIcons = cl.loadClass(VISIBLE_ICONS_LAMBDA).requiredMethod("invoke"),
                currentApplication =
                    Class
                        .forName(
                            "android.app.ActivityThread",
                            false,
                            cl,
                        ).getMethod("currentApplication"),
                initializer = cl.loadClass(APPLICATION).requiredField("mInitializer"),
                sysUiComponent = cl.loadClass(INITIALIZER).requiredField("mSysUIComponent"),
                zenIconViewModel =
                    cl
                        .loadClass(
                            SYSUI_COMPONENT,
                        ).requiredField("zenModeIconViewModelProvider"),
                zenModeState = viewModel.requiredField("zenModeState\$delegate"),
                getValue = cl.loadClass(STATE).getMethod("getValue"),
                setValue = cl.loadClass(MUTABLE_STATE).getMethod("setValue", Any::class.java),
            )
        }
    }
}

private fun XposedModule.installHideDndIcon(cl: ClassLoader): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) {
        Logger.info(
            "install skipped tweak=$TWEAK build=${Build.ID} reason=sdk sdk=${Build.VERSION.SDK_INT}",
        )
        return false
    }
    val zenIcon = orNullIfMissing { cl.loadClass(ZEN_ICON_VIEW_MODEL) }
    if (zenIcon != null && zenIcon.optionalMethod("getIcon") == null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=ZenModeIconViewModel.getIcon() build=${Build.ID} reason=no-zen-icon",
        )
        return false
    }
    // SystemUIGoogle CP4A.261105.040.A1
    val bound =
        resolving { DndIconBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info(
        "resolved tweak=$TWEAK members=${bound.visible.signature()},${bound.visibleIcons.signature()}",
    )
    hook(bound.visible).intercept { chain ->
        val result = chain.proceed()
        if (switch.enabled) false else result
    }
    deoptimize(bound.visibleIcons)
    bindings = bound
    bound.refresh(switch.enabled)
    return true
}
