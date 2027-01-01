package eu.hxreborn.pixelinjector.util

import android.graphics.Color
import android.icu.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private const val MINUTE_MILLIS = 60_000L
private const val PERCENT = 100L
private const val MAX_CHIP_PERCENT = 99L
private const val MORE_THAN_SHOWN = "+"
private const val PERCENT_SCALE = 100.0
private const val DOWN_ARROW = "\u2193"
private const val UP_ARROW = "\u2191"
private const val UNDER_PACE_ON_DARK = 0xFF5BE38A.toInt()
private const val UNDER_PACE_ON_LIGHT = 0xFF188038.toInt()
private const val OVER_PACE_ON_DARK = 0xFFFF6B60.toInt()
private const val OVER_PACE_ON_LIGHT = 0xFFD93025.toInt()
private const val LIGHT_TEXT_LUMINANCE = 0.5f

class ScreenTimePlan(
    val limitMillis: Long,
    val dayStartMillis: Long,
)

data class PaceArrow(
    val text: String,
    val color: Int,
)

data class ScreenTimeLabel(
    val duration: String,
    val arrow: PaceArrow?,
) {
    val text: String
        get() = if (arrow == null) duration else "$duration ${arrow.text}"
}

fun screenTimeLabel(
    reading: ScreenTimeReading,
    plan: ScreenTimePlan,
    textColor: Int,
    locale: Locale,
): ScreenTimeLabel =
    ScreenTimeLabel(
        durationText(reading.usedMillis / MINUTE_MILLIS, locale),
        pacePercent(reading, plan)?.let { paceArrow(it, textColor, locale) },
    )

fun isLightText(color: Int): Boolean = Color.luminance(color) > LIGHT_TEXT_LUMINANCE

fun paceArrow(
    percent: Long,
    textColor: Int,
    locale: Locale,
): PaceArrow? {
    if (percent == 0L) return null
    val underPace = percent < 0
    val lightText = isLightText(textColor)
    val color =
        when {
            underPace && lightText -> UNDER_PACE_ON_DARK
            underPace -> UNDER_PACE_ON_LIGHT
            lightText -> OVER_PACE_ON_DARK
            else -> OVER_PACE_ON_LIGHT
        }
    val shown = abs(percent).coerceAtMost(MAX_CHIP_PERCENT)
    val magnitude = NumberFormat.getPercentInstance(locale).format(shown / PERCENT_SCALE)
    val suffix = if (percent > MAX_CHIP_PERCENT) MORE_THAN_SHOWN else ""
    return PaceArrow((if (underPace) DOWN_ARROW else UP_ARROW) + magnitude + suffix, color)
}

fun evenPaceMillis(
    reading: ScreenTimeReading,
    plan: ScreenTimePlan,
): Long {
    val pacedMillis = (reading.sinceMidnightMillis - plan.dayStartMillis).coerceAtLeast(0L)
    return plan.limitMillis * pacedMillis / (reading.dayMillis - plan.dayStartMillis)
}

fun pacePercent(
    reading: ScreenTimeReading,
    plan: ScreenTimePlan,
): Long? {
    if (plan.limitMillis <= 0L) return null
    val overPaceMillis = reading.usedMillis - evenPaceMillis(reading, plan)
    return Math.round(overPaceMillis * PERCENT / plan.limitMillis.toDouble())
}
