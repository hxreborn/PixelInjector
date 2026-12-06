package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.app.Application
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.member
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
import java.util.Collections
import java.util.WeakHashMap

private const val TWEAK = "TunerIcons"
private const val ICON_BLACKLIST = "icon_blacklist"
private const val VIEW_MODEL =
    "com.android.systemui.statusbar.systemstatusicons.ui.viewmodel.SystemStatusIconsViewModelImpl"
private const val VISIBLE_ICONS_LAMBDA = "$VIEW_MODEL\$\$ExternalSyntheticLambda0"
private const val FLOW_ICON_LIST = "$VIEW_MODEL\$iconViewModels\$2"
private const val ICON_VIEW_MODEL =
    "com.android.systemui.statusbar.systemstatusicons.ui.viewmodel.SystemStatusIconViewModel"
private const val STATE_DELEGATE =
    "com.android.systemui.lifecycle.Hydrator\$StateDelegateProvider\$provideDelegate\$1"
private const val STATE = "androidx.compose.runtime.State"
private const val MUTABLE_STATE = "androidx.compose.runtime.MutableState"

@Volatile private var bindings: TunerIconBindings? = null

@Volatile private var hiddenSlots: Set<String> = emptySet()

private val viewModels: MutableSet<Any> =
    Collections.synchronizedSet(
        Collections.newSetFromMap(WeakHashMap()),
    )

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

private val blacklistObserver =
    object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            readHiddenSlots()
            bindings?.refresh("setting")
        }
    }

private val switch = Switch(Prefs.TUNER_ICONS) { bindings?.refresh("pref") }

internal val tunerIcons =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs = listOf(switch),
        saveState = ::saveTunerIcons,
        onReloadRejected = ::observeBlacklist,
        restoreState = ::restoreTunerIcons,
        install = XposedModule::installTunerIcons,
    )

private class TunerIconBindings(
    val visibleIcons: Method,
    val owner: Field,
    val slotName: Method,
    private val blockedSlots: Field,
    private val internalState: Field,
    private val getValue: Method,
    private val setValue: Method,
) {
    fun refresh(origin: String) {
        mainHandler.post {
            val live = synchronized(viewModels) { viewModels.toList() }
            var refreshed = 0
            for (viewModel in live) {
                try {
                    val state =
                        internalState.get(blockedSlots.get(viewModel) ?: continue) ?: continue
                    val slots = getValue.invoke(state)
                    setValue.invoke(state, emptySet<String>())
                    setValue.invoke(state, slots)
                    refreshed++
                } catch (e: Exception) {
                    Logger.warn("refresh failed tweak=$TWEAK reason=${e.reason()}")
                } catch (e: LinkageError) {
                    Logger.warn("refresh failed tweak=$TWEAK reason=${e.reason()}")
                }
            }
            val hidden = hiddenSlots.sorted().joinToString(",")
            Logger.info(
                "applied tweak=$TWEAK on=${switch.enabled} origin=$origin hidden=$hidden viewModels=$refreshed",
            )
        }
    }

    companion object {
        fun resolve(cl: ClassLoader): TunerIconBindings {
            val lambda = cl.loadClass(VISIBLE_ICONS_LAMBDA)
            return TunerIconBindings(
                visibleIcons = lambda.requiredMethod("invoke"),
                owner = lambda.requiredField("f\$0"),
                slotName = cl.loadClass(ICON_VIEW_MODEL).requiredMethod("getSlotName"),
                blockedSlots = cl.loadClass(VIEW_MODEL).requiredField("blockedSlots\$delegate"),
                internalState = cl.loadClass(STATE_DELEGATE).requiredField("\$internalState"),
                getValue = cl.loadClass(STATE).getMethod("getValue"),
                setValue = cl.loadClass(MUTABLE_STATE).getMethod("setValue", Any::class.java),
            )
        }
    }
}

private fun currentApplication(): Application? =
    Class
        .forName(
            "android.app.ActivityThread",
        ).getMethod("currentApplication")
        .invoke(null) as? Application

private fun readHiddenSlots() {
    val resolver = currentApplication()?.contentResolver ?: return
    hiddenSlots =
        Settings.Secure
            .getString(resolver, ICON_BLACKLIST)
            ?.split(',')
            ?.map(String::trim)
            ?.filterTo(mutableSetOf(), String::isNotEmpty)
            .orEmpty()
}

private fun observeBlacklist() {
    try {
        val resolver = currentApplication()?.contentResolver ?: return
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(ICON_BLACKLIST),
            false,
            blacklistObserver,
        )
        readHiddenSlots()
    } catch (e: Exception) {
        Logger.warn("setting observer failed tweak=$TWEAK reason=${e.reason()}")
    } catch (e: LinkageError) {
        Logger.warn("setting observer failed tweak=$TWEAK reason=${e.reason()}")
    }
}

private fun saveTunerIcons(): Any {
    try {
        currentApplication()?.contentResolver?.unregisterContentObserver(blacklistObserver)
    } catch (e: Exception) {
        Logger.warn("setting observer removal failed tweak=$TWEAK reason=${e.reason()}")
    }
    return synchronized(viewModels) { viewModels.mapTo(ArrayList()) { WeakReference(it) } }
}

private fun restoreTunerIcons(saved: Any?) {
    (saved as? List<*>)?.forEach { ref -> (ref as? WeakReference<*>)?.get()?.let(viewModels::add) }
    bindings?.refresh("reload")
}

private fun XposedModule.installTunerIcons(cl: ClassLoader): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) {
        Logger.info(
            "install skipped tweak=$TWEAK build=${Build.ID} reason=sdk sdk=${Build.VERSION.SDK_INT}",
        )
        return false
    }
    if (orNullIfMissing { cl.loadClass(FLOW_ICON_LIST) } != null) {
        Logger.info(
            "install skipped tweak=$TWEAK member=SystemStatusIconsViewModelImpl\$iconViewModels\$2 build=${Build.ID} reason=flow-icon-list",
        )
        return false
    }
    // SystemUIGoogle CP4A.261105.040.A1
    val bound =
        resolving { TunerIconBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info(
        "resolved tweak=$TWEAK members=${bound.visibleIcons.signature()},${bound.slotName.signature()}",
    )
    hook(bound.visibleIcons).intercept { chain ->
        val result = chain.proceed()
        bound.owner.get(chain.thisObject)?.let(viewModels::add)
        val hidden = hiddenSlots
        if (!switch.enabled || hidden.isEmpty() || result !is List<*>) return@intercept result
        result.filterNot { icon -> icon != null && bound.slotName.invoke(icon) in hidden }
    }
    deoptimize(bound.visibleIcons)
    bindings = bound
    observeBlacklist()
    bound.refresh("install")
    return true
}
