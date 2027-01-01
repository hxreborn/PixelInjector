package eu.hxreborn.pixelinjector.xposed.hook.systemui

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.PowerManager
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.ChipFont
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.prefs.customChipColor
import eu.hxreborn.pixelinjector.prefs.mediumTypeface
import eu.hxreborn.pixelinjector.util.ScreenTimeLabel
import eu.hxreborn.pixelinjector.util.ScreenTimePlan
import eu.hxreborn.pixelinjector.util.ScreenTimeReading
import eu.hxreborn.pixelinjector.util.ScreenTimeSummary
import eu.hxreborn.pixelinjector.util.UsageEvent
import eu.hxreborn.pixelinjector.util.countedEventTypes
import eu.hxreborn.pixelinjector.util.isLightText
import eu.hxreborn.pixelinjector.util.screenTimeLabel
import eu.hxreborn.pixelinjector.util.screenTimeToday
import eu.hxreborn.pixelinjector.util.toPopupIntent
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import eu.hxreborn.pixelinjector.xposed.Value
import io.github.libxposed.api.XposedModule
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private const val TWEAK = "ScreenTimeChip"
private const val STATE_BAR = "bar"
private const val STATE_TINT = "tint"
private const val REFRESH_MS = 60_000L
private const val TEARDOWN_SECONDS = 3L
private const val MINUTE_MS = 60_000L
private const val TEXT_SHADOW_DP = 2
private const val TEXT_SHADOW_COLOR = 0x99000000.toInt()

private val main = Handler(Looper.getMainLooper())

@Volatile private var bar: ViewGroup? = null
private var chip: TextView? = null
private var tint = Color.WHITE
private var defaultTypeface = Typeface.DEFAULT
private var shownLabel: ScreenTimeLabel? = null
private var textIsLight: Boolean? = null

@Volatile private var keyguardShown = false
private var tornDown = false
private var worker: HandlerThread? = null
private var refreshNow: (() -> Unit)? = null
private val switch = Switch(Prefs.SCREEN_TIME_CHIP) { postUi(::restartTicker) }
private val limitMinutes =
    Value(Prefs.SCREEN_TIME_LIMIT, onLoad = { postUi(::refreshText) }) {
        it.coerceIn(0, Prefs.SCREEN_TIME_LIMIT_MAX).toLong()
    }
private val dayStartMinutes =
    Value(Prefs.SCREEN_TIME_DAY_START, onLoad = { postUi(::refreshText) }) {
        it.coerceIn(0, Prefs.SCREEN_TIME_DAY_START_MAX).toLong()
    }
private val rightSide =
    Value(Prefs.SCREEN_TIME_CHIP_SIDE, onLoad = { postUi(::place) }) {
        it == Prefs.CHIP_SIDE_RIGHT
    }
private val font =
    Value(
        Prefs.SCREEN_TIME_CHIP_FONT,
        onLoad = { postUi(::setTypeface) },
        map = ChipFont::fromPreference,
    )
private val customTextColor =
    Value(Prefs.SCREEN_TIME_CHIP_TEXT_COLOR, onLoad = { postUi(::applyColors) }) { it }
private val chipColor =
    Value(Prefs.SCREEN_TIME_CHIP_COLOR, onLoad = { postUi(::applyColors) }) { it }
private val chipOpacity =
    Value(Prefs.SCREEN_TIME_CHIP_OPACITY, onLoad = { postUi(::applyColors) }) {
        it.coerceIn(Prefs.CHIP_OPACITY_MIN, Prefs.CHIP_OPACITY_MAX)
    }
private val textSizeSp =
    Value(Prefs.SCREEN_TIME_CHIP_TEXT_SIZE, onLoad = { postUi(::applySize) }) {
        it.coerceIn(Prefs.SCREEN_TIME_TEXT_SIZE_RANGE)
    }
private val paddingDp =
    Value(Prefs.SCREEN_TIME_CHIP_PADDING, onLoad = { postUi(::applySize) }) {
        it.coerceIn(Prefs.SCREEN_TIME_PADDING_RANGE)
    }
private val marginDp =
    Value(Prefs.SCREEN_TIME_CHIP_MARGIN, onLoad = { postUi(::place) }) {
        it.coerceIn(Prefs.SCREEN_TIME_MARGIN_RANGE)
    }

@Volatile private var lastReading: ScreenTimeReading? = null

internal val screenTimeChip =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEMUI),
        prefs =
            listOf(
                switch,
                limitMinutes,
                dayStartMinutes,
                rightSide,
                font,
                customTextColor,
                chipColor,
                chipOpacity,
                textSizeSp,
                paddingDp,
                marginDp,
            ),
        install = XposedModule::installScreenTimeChip,
        saveState = ::saveScreenTimeChipState,
        onReloadRejected = {
            main.post {
                tornDown = false
                postUi { bar?.let(::attach) }
            }
        },
        restoreState = { state ->
            val saved = state as? Map<*, *>
            (saved?.get(STATE_BAR) as? ViewGroup)?.let { savedBar ->
                postUi {
                    if (!savedBar.isAttachedToWindow) return@postUi
                    tint = saved[STATE_TINT] as? Int ?: Color.WHITE
                    attach(savedBar)
                }
            }
        },
    )

@SuppressLint("MissingPermission")
private fun readScreenTime(context: Context): ScreenTimeReading {
    val stats =
        context.getSystemService(UsageStatsManager::class.java) ?: error("no UsageStatsManager")
    return screenTimeToday(context) { start, end ->
        buildList {
            val query = stats.queryEvents(start, end) ?: return@buildList
            val event = UsageEvents.Event()
            while (query.hasNextEvent()) {
                query.getNextEvent(event)
                if (event.eventType in countedEventTypes) {
                    add(
                        UsageEvent(
                            event.packageName.orEmpty(),
                            event.className.orEmpty(),
                            event.eventType,
                            event.timeStamp,
                        ),
                    )
                }
            }
        }
    }
}

private fun postUi(action: () -> Unit) {
    main.post { if (!tornDown) isolateChipCallback(TWEAK, "ui", action) }
}

private fun stopTicker() {
    refreshNow = null
    worker?.quitSafely()
    worker = null
}

private fun restartTicker() {
    stopTicker()
    val view = chip ?: return
    render()
    if (!switch.enabled) return
    val thread = HandlerThread("PixelInjector-$TWEAK").apply { start() }
    val handler = Handler(thread.looper)
    worker = thread
    val context = view.context.applicationContext ?: view.context
    val tick =
        object : Runnable {
            override fun run() {
                isolateChipCallback(TWEAK, "tick") {
                    val interactive =
                        context.getSystemService(PowerManager::class.java)?.isInteractive != false
                    if ((interactive && !keyguardShown) || lastReading == null) {
                        val reading = readScreenTime(context)
                        postUi { showScreenTime(reading) }
                    }
                }
                handler.postDelayed(this, REFRESH_MS)
            }
        }
    refreshNow = {
        handler.removeCallbacks(tick)
        handler.post(tick)
    }
    handler.post(tick)
}

private fun render() {
    chip?.visibility =
        if (switch.enabled && lastReading != null && !keyguardShown) View.VISIBLE else View.GONE
}

private fun textColor(): Int = customChipColor(customTextColor.value) ?: tint

private fun plan() =
    ScreenTimePlan(limitMinutes.value * MINUTE_MS, dayStartMinutes.value * MINUTE_MS)

private fun showScreenTime(reading: ScreenTimeReading) {
    lastReading = reading
    val view = chip ?: return
    val label =
        screenTimeLabel(
            reading,
            plan(),
            textColor(),
            view.resources.configuration.locales[0],
        )
    if (label != shownLabel) {
        shownLabel = label
        view.text = label.toSpanned()
        view.contentDescription = label.text
        Logger.debug {
            "screen time tweak=$TWEAK text=\"${label.text}\" limitMinutes=${limitMinutes.value}"
        }
    }
    render()
}

private fun ScreenTimeLabel.toSpanned(): CharSequence {
    val pace = arrow ?: return duration
    val text = SpannableStringBuilder(duration).append(' ')
    val start = text.length
    text.append(pace.text)
    for (span in listOf(ForegroundColorSpan(pace.color), StyleSpan(Typeface.BOLD))) {
        text.setSpan(span, start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    return text
}

private fun refreshText() {
    lastReading?.let(::showScreenTime)
}

private fun place() {
    val view = chip ?: return
    val statusBar = bar ?: return
    placeStatusBarChip(
        statusBar,
        view,
        rightSide.value,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        TWEAK,
        marginDp.value,
    )
}

private fun setTypeface() {
    chip?.typeface = font.value.typeface(defaultTypeface)
}

private fun applyColors() {
    val view = chip ?: return
    view.setPillColor(customChipColor(chipColor.value) ?: tint, chipOpacity.value)
    view.setTextColor(textColor())
    val lightText = isLightText(textColor())
    if (lightText == textIsLight) return
    textIsLight = lightText
    val shadowColor = if (lightText) TEXT_SHADOW_COLOR else Color.TRANSPARENT
    view.setShadowLayer(view.context.dp(TEXT_SHADOW_DP).toFloat(), 0f, 0f, shadowColor)
    refreshText()
}

private fun applySize() {
    val view = chip ?: return
    view.textSize = textSizeSp.value.toFloat()
    val horizontal = view.context.dp(paddingDp.value)
    val vertical = view.context.dp(Prefs.SCREEN_TIME_VERTICAL_PADDING)
    view.setPadding(horizontal, vertical, horizontal, vertical)
}

private fun openPopup(view: View) {
    val reading = lastReading ?: return
    val (left, top) = IntArray(2).also(view::getLocationOnScreen)
    val bounds = Rect(left, top, left + view.width, top + view.height)
    val summary = ScreenTimeSummary(reading, plan(), bounds)
    view.context.startActivity(summary.toPopupIntent())
    Logger.info("opened tweak=$TWEAK")
}

private fun attach(view: ViewGroup) {
    bar = view
    view.statusBarClockColor()?.let { tint = it }
    chip = chip?.takeIf { it.context === view.context }
        ?: view.findViewWithTag(TWEAK)
        ?: TextView(view.context).apply {
            tag = TWEAK
            setSingleLine()
            includeFontPadding = false
            background = GradientDrawable().apply { cornerRadius = Float.MAX_VALUE }
            visibility = View.GONE
            defaultTypeface = mediumTypeface(typeface ?: Typeface.DEFAULT)
        }
    shownLabel = null
    textIsLight = null
    chip?.setOnClickListener { isolateChipCallback(TWEAK, "tap") { openPopup(it) } }
    keyguardShown =
        view.context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true
    postUi(::setTypeface)
    place()
    applySize()
    applyColors()
    restartTicker()
    Logger.info("attached tweak=$TWEAK")
}

private fun saveScreenTimeChipState(): HashMap<String, Any?> {
    val tornDownOnMain = CountDownLatch(1)
    var stopping: HandlerThread? = null
    main.post {
        isolateChipCallback(TWEAK, "retire") {
            tornDown = true
            stopping = worker
            stopTicker()
            chip?.let { (it.parent as? ViewGroup)?.removeView(it) }
            chip = null
        }
        tornDownOnMain.countDown()
    }
    check(tornDownOnMain.await(TEARDOWN_SECONDS, TimeUnit.SECONDS)) { "$TWEAK teardown timed out" }
    stopping?.let { thread ->
        thread.join(TimeUnit.SECONDS.toMillis(TEARDOWN_SECONDS))
        check(!thread.isAlive) { "$TWEAK worker did not stop" }
    }
    return hashMapOf(STATE_BAR to bar, STATE_TINT to tint)
}

private fun XposedModule.installScreenTimeChip(cl: ClassLoader): Boolean =
    installStatusBarChip(
        cl,
        StatusBarChipHost(
            tweak = TWEAK,
            bar = { bar },
            postUi = ::postUi,
            attach = ::attach,
            onTint = { color ->
                tint = color
                applyColors()
            },
            onKeyguardShown = { shown ->
                val unlocked = keyguardShown && !shown
                keyguardShown = shown
                render()
                if (unlocked) refreshNow?.invoke()
            },
        ),
    )
