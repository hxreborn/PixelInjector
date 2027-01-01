package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.content.res.Resources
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
import java.lang.ref.WeakReference
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier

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
private val ICON_CONTROLLERS =
    listOf(
        "com.android.systemui.statusbar.phone.ui.StatusBarIconControllerImpl",
        "com.android.systemui.statusbar.phone.StatusBarIconControllerImpl",
    )
private val STATUS_BAR_POLICIES =
    listOf(
        "com.android.systemui.statusbar.phone.PhoneStatusBarPolicy",
        "com.android.systemui.statusbar.phone.MiuiPhoneStatusBarPolicy",
    )
private const val MAX_POLICY_CLASS_INDEX = 15

@Volatile private var bindings: DndIconBindings? = null

@Volatile private var legacy: LegacyZenIcon? = null

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

private val switch =
    Switch(Prefs.HIDE_DND_ICON) { enabled ->
        bindings?.refresh(enabled)
        legacy?.refresh(enabled)
    }

internal val hideDndIcon =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs = listOf(switch),
        saveState = { legacy?.let { arrayListOf<Any?>(it.controller, it.requested) } },
        restoreState = ::restoreLegacyZenIcon,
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

private class LegacyZenIcon(
    val setIconVisibility: Method,
    val slot: String,
    val callers: List<Method>,
) {
    @Volatile var controller: WeakReference<Any>? = null

    @Volatile var requested = false

    fun refresh(enabled: Boolean) {
        val target = controller?.get()
        if (target == null) {
            Logger.info("applied tweak=$TWEAK on=$enabled path=legacy pending=no-zen-update")
            return
        }
        mainHandler.post {
            try {
                setIconVisibility.invoke(target, slot, requested)
                Logger.info("applied tweak=$TWEAK on=$enabled path=legacy modeActive=$requested")
            } catch (e: Exception) {
                Logger.warn("refresh failed tweak=$TWEAK path=legacy reason=${e.reason()}")
            } catch (e: LinkageError) {
                Logger.warn("refresh failed tweak=$TWEAK path=legacy reason=${e.reason()}")
            }
        }
    }

    companion object {
        fun resolve(cl: ClassLoader): LegacyZenIcon {
            val controller =
                ICON_CONTROLLERS.firstNotNullOfOrNull { orNullIfMissing { cl.loadClass(it) } }
                    ?: throw ClassNotFoundException("StatusBarIconControllerImpl")
            val slotId = Resources.getSystem().getIdentifier("status_bar_zen", "string", "android")
            if (slotId == 0) throw NoSuchFieldException("R.string.status_bar_zen")
            return LegacyZenIcon(
                setIconVisibility =
                    controller.requiredMethod(
                        "setIconVisibility",
                        String::class.java,
                        Boolean::class.javaPrimitiveType,
                    ),
                slot = Resources.getSystem().getString(slotId),
                callers = policyMethods(cl),
            )
        }

        private fun policyMethods(cl: ClassLoader): List<Method> =
            STATUS_BAR_POLICIES
                .flatMap(::policyClassNames)
                .mapNotNull { orNullIfMissing { cl.loadClass(it) } }
                .flatMap { it.declaredMethods.asList() }
                .filterNot { Modifier.isAbstract(it.modifiers) }

        private fun policyClassNames(policy: String): List<String> =
            listOf(policy) +
                (0..MAX_POLICY_CLASS_INDEX).flatMap { index ->
                    listOf("$policy\$\$ExternalSyntheticLambda$index", "$policy\$$index")
                }
    }
}

private fun restoreLegacyZenIcon(saved: Any?) {
    val state = saved as? List<*> ?: return
    val bound = legacy ?: return
    bound.controller = (state.getOrNull(0) as? WeakReference<*>)?.get()?.let(::WeakReference)
    bound.requested = state.getOrNull(1) as? Boolean ?: false
    bound.refresh(switch.enabled)
}

private fun XposedModule.installLegacyZenIcon(cl: ClassLoader): Boolean {
    // LineageOS 23.2 SystemUI BP4A.251205.006
    val bound =
        resolving { LegacyZenIcon.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info(
        "resolved tweak=$TWEAK path=legacy members=${bound.setIconVisibility.signature()} slot=${bound.slot} deoptimized=${bound.callers.size}",
    )
    hook(bound.setIconVisibility).intercept { chain ->
        if (chain.args[0] != bound.slot) return@intercept chain.proceed()
        bound.controller = WeakReference(chain.thisObject)
        bound.requested = chain.args[1] as Boolean
        if (switch.enabled) chain.proceed(arrayOf<Any?>(bound.slot, false)) else chain.proceed()
    }
    bound.callers.forEach(::deoptimize)
    legacy = bound
    return true
}

private fun XposedModule.installHideDndIcon(cl: ClassLoader): Boolean {
    val zenIcon = orNullIfMissing { cl.loadClass(ZEN_ICON_VIEW_MODEL) }
    if (zenIcon?.optionalMethod("getIcon") == null) return installLegacyZenIcon(cl)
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
