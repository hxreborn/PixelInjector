package eu.hxreborn.pixelinjector.xposed.hook.launcher

import android.graphics.Color
import android.os.Build
import android.view.View
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.detail
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.optionalField
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredField
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import java.lang.ref.WeakReference
import java.lang.reflect.Field
import java.lang.reflect.Method

private const val TWEAK = "PillTint"
private const val HANDLE_VIEW = "com.android.launcher3.taskbar.StashedHandleView"

@Volatile private var current: PillTintBindings? = null

private val tintPill = Switch(Prefs.TINT_PILL) { current?.refreshHandleColors() }

internal val pillTint =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.LAUNCHER),
        prefs = listOf(tintPill),
        install = XposedModule::installPillTint,
    )

private class PillTintBindings(
    val updateHandleColor: Method,
    val lightColor: Field,
    val darkColor: Field,
    val regionDark: Field?,
) {
    @Volatile var live: WeakReference<View>? = null

    @Volatile var lastRegionDark = false

    fun updateHandleColors(view: View) {
        if (!tintPill.enabled) return
        val hidden =
            lightColor.getInt(view) == Color.TRANSPARENT &&
                darkColor.getInt(view) == Color.TRANSPARENT
        if (hidden) return
        lightColor.setInt(view, view.context.getColor(android.R.color.system_accent1_200))
        darkColor.setInt(view, view.context.getColor(android.R.color.system_accent1_600))
    }

    fun refreshHandleColors() {
        val view = live?.get() ?: return
        view.post {
            try {
                regionDark?.set(view, null)
                updateHandleColor.invoke(view, lastRegionDark, true)
                Logger.info("applied tweak=$TWEAK on=${tintPill.enabled}")
            } catch (e: Exception) {
                Logger.error("apply failed tweak=$TWEAK reason=${e.detail()}", e)
            } catch (e: LinkageError) {
                Logger.error("apply failed tweak=$TWEAK reason=${e.detail()}", e)
            }
        }
    }

    companion object {
        fun resolve(cl: ClassLoader): PillTintBindings {
            val handle = cl.loadClass(HANDLE_VIEW)
            return PillTintBindings(
                updateHandleColor =
                    handle.requiredMethod(
                        "updateHandleColor",
                        Boolean::class.javaPrimitiveType,
                        Boolean::class.javaPrimitiveType,
                    ),
                lightColor = handle.requiredField("mStashedHandleLightColor"),
                darkColor = handle.requiredField("mStashedHandleDarkColor"),
                regionDark = handle.optionalField("mIsRegionDark"),
            )
        }
    }
}

private fun XposedModule.installPillTint(cl: ClassLoader): Boolean {
    val bindings =
        resolving { PillTintBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info("resolved tweak=$TWEAK members=${bindings.updateHandleColor.signature()}")
    current = bindings
    hook(bindings.updateHandleColor)
        .setPriority(XposedInterface.PRIORITY_DEFAULT - 1)
        .intercept { chain ->
            try {
                val view = chain.thisObject as View
                if (bindings.live?.get() !== view) bindings.live = WeakReference(view)
                bindings.lastRegionDark = chain.getArg(0) as Boolean
                bindings.updateHandleColors(view)
            } catch (e: Exception) {
                Logger.error("paint failed tweak=$TWEAK reason=${e.detail()}", e)
            } catch (e: LinkageError) {
                Logger.error("paint failed tweak=$TWEAK reason=${e.detail()}", e)
            }
            chain.proceed()
        }
    return true
}
