package eu.hxreborn.pixelinjector.util

import android.content.Intent
import android.graphics.Rect
import eu.hxreborn.pixelinjector.BuildConfig

private const val POPUP_ACTIVITY = "eu.hxreborn.pixelinjector.ui.screentime.ScreenTimeActivity"
private const val EXTRA_USED = "usedMillis"
private const val EXTRA_SINCE_MIDNIGHT = "sinceMidnightMillis"
private const val EXTRA_DAY = "dayMillis"
private const val EXTRA_NOTIFICATIONS = "notifications"
private const val EXTRA_UNLOCKS = "unlocks"
private const val EXTRA_LIMIT = "limitMillis"
private const val EXTRA_DAY_START = "dayStartMillis"
private const val EXTRA_CHIP_BOUNDS = "chipBounds"

class ScreenTimeSummary(
    val reading: ScreenTimeReading,
    val plan: ScreenTimePlan,
    val chipBounds: Rect,
)

fun ScreenTimeSummary.toPopupIntent(): Intent =
    Intent()
        .setClassName(BuildConfig.APPLICATION_ID, POPUP_ACTIVITY)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        .putExtra(EXTRA_USED, reading.usedMillis)
        .putExtra(EXTRA_SINCE_MIDNIGHT, reading.sinceMidnightMillis)
        .putExtra(EXTRA_DAY, reading.dayMillis)
        .putExtra(EXTRA_NOTIFICATIONS, reading.notifications)
        .putExtra(EXTRA_UNLOCKS, reading.unlocks)
        .putExtra(EXTRA_LIMIT, plan.limitMillis)
        .putExtra(EXTRA_DAY_START, plan.dayStartMillis)
        .putExtra(EXTRA_CHIP_BOUNDS, chipBounds)

fun Intent.screenTimeSummary(): ScreenTimeSummary? {
    val chipBounds = getParcelableExtra(EXTRA_CHIP_BOUNDS, Rect::class.java) ?: return null
    val dayMillis = getLongExtra(EXTRA_DAY, 0L)
    if (dayMillis <= 0L) return null
    return ScreenTimeSummary(
        ScreenTimeReading(
            usedMillis = getLongExtra(EXTRA_USED, 0L).coerceIn(0L, dayMillis),
            sinceMidnightMillis = getLongExtra(EXTRA_SINCE_MIDNIGHT, 0L).coerceIn(0L, dayMillis),
            dayMillis = dayMillis,
            notifications = getIntExtra(EXTRA_NOTIFICATIONS, 0),
            unlocks = getIntExtra(EXTRA_UNLOCKS, 0),
        ),
        ScreenTimePlan(
            limitMillis = getLongExtra(EXTRA_LIMIT, 0L).coerceIn(0L, dayMillis),
            dayStartMillis = getLongExtra(EXTRA_DAY_START, 0L).coerceIn(0L, dayMillis - 1),
        ),
        chipBounds,
    )
}
