package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.detail
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import io.github.libxposed.api.XposedModule
import java.lang.reflect.Method
import java.util.ArrayList

private const val WINDOW_MANAGER_GLOBAL = "android.view.WindowManagerGlobal"
internal const val STATUS_BAR_VIEW = "com.android.systemui.statusbar.phone.PhoneStatusBarView"
private const val KEYGUARD_STATE =
    "com.android.systemui.statusbar.policy.KeyguardStateControllerImpl"
internal const val ICON_AREA_ID = "notification_icon_area"
private const val CLOCK = "com.android.systemui.statusbar.policy.Clock"
private const val QS_CLOCK_INDICATOR = "com.android.systemui.statusbar.policy.QSClockIndicatorView"
private const val START_SIDE_ID = "status_bar_start_side_except_heads_up"
private const val END_SIDE_ID = "status_bar_end_side_content"
private const val SYSTEM_ICONS_ID = "system_icons"
private const val CHIP_MARGIN_DP = 3
private const val ALPHA_OPAQUE = 0xFF
private const val ALPHA_SHIFT = 24
private const val COLOR_MASK = 0x00FFFFFF

private fun View.childOf(ancestor: ViewGroup): View? {
    var child: View = this
    while (child.parent !== ancestor) child = child.parent as? View ?: return null
    return child
}

internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

internal fun ViewGroup.idOf(name: String): Int =
    resources.getIdentifier(name, "id", context.packageName)

private fun startAnchor(bar: ViewGroup): Pair<ViewGroup, Int> {
    val iconArea = bar.findViewById<View>(bar.idOf(ICON_AREA_ID)) ?: error("no $ICON_AREA_ID")
    val startSide = bar.findViewById<View>(bar.idOf(START_SIDE_ID)) ?: iconArea.parent as ViewGroup
    val anchor = iconArea.childOf(startSide as ViewGroup) ?: iconArea
    val container = anchor.parent as ViewGroup
    return container to container.indexOfChild(anchor)
}

private fun endAnchor(
    bar: ViewGroup,
    tweak: String,
): Pair<ViewGroup, Int>? {
    val endSide = bar.findViewById<ViewGroup>(bar.idOf(END_SIDE_ID))
    val icons = bar.findViewById<View>(bar.idOf(SYSTEM_ICONS_ID))
    val anchor = endSide?.let { icons?.childOf(it) }
    if (endSide == null || anchor == null) {
        val member = if (endSide == null) END_SIDE_ID else SYSTEM_ICONS_ID
        Logger.error("target not found tweak=$tweak member=$member build=${Build.ID} reason=no-id")
        return null
    }
    return endSide to endSide.indexOfChild(anchor)
}

internal fun placeStatusBarChip(
    bar: ViewGroup,
    view: View,
    right: Boolean,
    width: Int,
    tweak: String,
    marginDp: Int = CHIP_MARGIN_DP,
) {
    (view.parent as? ViewGroup)?.removeView(view)
    val (container, index) = (if (right) endAnchor(bar, tweak) else null) ?: startAnchor(bar)
    val onEnd = container.id == bar.idOf(END_SIDE_ID)
    val margin = view.context.dp(marginDp)
    container.addView(
        view,
        index,
        LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginStart = margin
            if (onEnd) marginEnd = margin
            gravity = Gravity.CENTER_VERTICAL
        },
    )
    Logger.info("placed tweak=$tweak side=${if (onEnd) "right" else "left"}")
}

internal fun withAlpha(
    color: Int,
    alpha: Int,
): Int = (alpha shl ALPHA_SHIFT) or (color and COLOR_MASK)

internal fun View.setPillColor(
    color: Int,
    opacityPercent: Int,
) {
    val alpha = opacityPercent * ALPHA_OPAQUE / Prefs.CHIP_OPACITY_MAX
    (background as GradientDrawable).setColor(withAlpha(color, alpha))
}

internal class StatusBarChipBindings(
    val inflate: Method,
    val tint: List<Method>,
    val keyguardState: Method?,
) {
    val members: String
        get() =
            (listOf(inflate) + tint).joinToString { it.signature() } +
                ", ${keyguardState?.signature() ?: "no-keyguard"}"

    companion object {
        fun resolve(cl: ClassLoader): StatusBarChipBindings =
            StatusBarChipBindings(
                cl.loadClass(STATUS_BAR_VIEW).requiredMethod("onFinishInflate"),
                resolveStatusBarTint(cl).also { check(it.isNotEmpty()) { "Clock.onDarkChanged" } },
                resolveKeyguardState(cl),
            )
    }
}

internal class StatusBarChipHost(
    val tweak: String,
    val bar: () -> ViewGroup?,
    val postUi: (() -> Unit) -> Unit,
    val attach: (ViewGroup) -> Unit,
    val onTint: (Int) -> Unit,
    val onKeyguardShown: (Boolean) -> Unit,
)

internal fun XposedModule.installStatusBarChip(
    cl: ClassLoader,
    host: StatusBarChipHost,
): Boolean {
    val tweak = host.tweak
    val bindings =
        resolving { StatusBarChipBindings.resolve(cl) }.getOrElse {
            Logger.error(
                "target not found tweak=$tweak member=${it.member()} " +
                    "build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info("resolved tweak=$tweak members=${bindings.members}")
    hook(bindings.inflate).intercept { chain ->
        val result = chain.proceed()
        isolateChipCallback(tweak, "inflate") {
            val view = chain.thisObject as ViewGroup
            host.postUi { host.attach(view) }
        }
        result
    }
    installStatusBarTint(bindings.tint, tweak, host = host.bar) { color ->
        host.postUi { host.onTint(color) }
    }
    bindings.keyguardState?.let { method ->
        installKeyguardState(method, tweak) { shown ->
            host.postUi { host.onKeyguardShown(shown) }
        }
    }
    host.postUi {
        if (host.bar() == null) {
            findLiveStatusBar(bindings.inflate.declaringClass)?.let(host.attach)
        }
    }
    return true
}

internal fun resolveKeyguardState(cl: ClassLoader): Method? =
    resolving {
        cl.loadClass(KEYGUARD_STATE).requiredMethod(
            "notifyKeyguardState",
            Boolean::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType,
        )
    }.getOrNull()

private fun XposedModule.installKeyguardState(
    method: Method,
    tweak: String,
    onShownChange: (Boolean) -> Unit,
) {
    hook(method).intercept { chain ->
        val result = chain.proceed()
        isolateChipCallback(tweak, "keyguard") {
            val showing = chain.getArg(0) as Boolean
            val occluded = chain.getArg(1) as Boolean
            onShownChange(showing && !occluded)
        }
        result
    }
}

internal fun resolveStatusBarTint(cl: ClassLoader): List<Method> =
    listOf(CLOCK, QS_CLOCK_INDICATOR).mapNotNull { name ->
        resolving {
            cl
                .loadClass(
                    name,
                ).requiredMethod(
                    "onDarkChanged",
                    ArrayList::class.java,
                    Float::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType,
                )
        }.getOrNull()
    }

internal fun XposedModule.installStatusBarTint(
    methods: List<Method>,
    tweak: String,
    host: () -> View?,
    onTint: (Int) -> Unit,
) {
    for (method in methods) {
        hook(method).intercept { chain ->
            val result = chain.proceed()
            isolateChipCallback(tweak, "tint") {
                val clock = chain.thisObject as? TextView
                val bar = host()
                if (clock == null || bar == null || clock.isInside(bar)) {
                    onTint(clock?.currentTextColor ?: chain.getArg(2) as Int)
                }
            }
            result
        }
    }
}

internal fun View.statusBarClockColor(): Int? {
    if (javaClass.name == CLOCK) return (this as? TextView)?.currentTextColor
    val group = this as? ViewGroup ?: return null
    for (index in 0 until group.childCount) {
        group.getChildAt(index).statusBarClockColor()?.let { return it }
    }
    return null
}

private fun View.isInside(host: View): Boolean {
    var view: View? = this
    while (view != null) {
        if (view === host) return true
        view = view.parent as? View
    }
    return false
}

internal inline fun isolateChipCallback(
    tweak: String,
    callback: String,
    action: () -> Unit,
) {
    try {
        action()
    } catch (e: Exception) {
        Logger.error("callback failed tweak=$tweak callback=$callback reason=${e.detail()}", e)
    } catch (e: LinkageError) {
        Logger.error("callback failed tweak=$tweak callback=$callback reason=${e.detail()}", e)
    }
}

private fun View.findInstance(type: Class<*>): View? {
    if (type.isInstance(this)) return this
    val group = this as? ViewGroup ?: return null
    for (index in 0 until group.childCount) {
        group.getChildAt(index).findInstance(type)?.let { return it }
    }
    return null
}

internal fun findLiveStatusBar(statusBarClass: Class<*>): ViewGroup? {
    val global = Class.forName(WINDOW_MANAGER_GLOBAL)
    val instance = global.getMethod("getInstance").invoke(null)
    val names = global.getMethod("getViewRootNames").invoke(instance) as Array<*>
    val getRootView = global.getMethod("getRootView", String::class.java)
    return names.firstNotNullOfOrNull { name ->
        (getRootView.invoke(instance, name) as? View)?.findInstance(statusBarClass) as? ViewGroup
    }
}
