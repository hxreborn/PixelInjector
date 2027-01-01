package eu.hxreborn.pixelinjector.util

import android.app.usage.UsageEvents
import android.content.Context
import eu.hxreborn.pixelinjector.ModuleConstants
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

class UsageEvent(
    val packageName: String,
    val className: String,
    val type: Int,
    val timeStamp: Long,
)

class ScreenTimeReading(
    val usedMillis: Long,
    val sinceMidnightMillis: Long,
    val dayMillis: Long,
    val notifications: Int,
    val unlocks: Int,
)

internal const val NOTIFICATION_INTERRUPTION = 12
private val EVENT_LOOKBACK = Duration.ofHours(6)
private const val ANDROID_PACKAGE = "android"
private val SYSTEM_NOTICE_PACKAGES = setOf(ANDROID_PACKAGE, ModuleConstants.SYSTEMUI_PACKAGE)

private val FOREGROUND_END =
    setOf(UsageEvents.Event.ACTIVITY_PAUSED, UsageEvents.Event.ACTIVITY_STOPPED)
private val SCREEN_END =
    setOf(
        UsageEvents.Event.SCREEN_NON_INTERACTIVE,
        UsageEvents.Event.KEYGUARD_SHOWN,
        UsageEvents.Event.DEVICE_SHUTDOWN,
    )

val countedEventTypes =
    FOREGROUND_END + SCREEN_END +
        setOf(
            UsageEvents.Event.ACTIVITY_RESUMED,
            NOTIFICATION_INTERRUPTION,
            UsageEvents.Event.KEYGUARD_HIDDEN,
        )

fun foregroundMillis(
    events: List<UsageEvent>,
    start: Long,
    now: Long,
    excluded: Set<String>,
): Long {
    val open = HashSet<Pair<String, String>>()
    var openSince = start
    var total = 0L

    fun close(at: Long) {
        if (open.isNotEmpty()) total += at - openSince
        open.clear()
    }
    for (event in events.sortedBy { it.timeStamp }) {
        if (event.packageName in excluded && event.type !in SCREEN_END) continue
        val at = event.timeStamp.coerceIn(start, now)
        val activity = event.packageName to event.className
        when {
            event.type in SCREEN_END -> {
                close(at)
            }

            event.type == UsageEvents.Event.ACTIVITY_RESUMED -> {
                if (open.isEmpty()) openSince = at
                open.add(activity)
            }

            event.type in FOREGROUND_END -> {
                if (open.remove(activity) && open.isEmpty()) total += at - openSince
            }
        }
    }
    close(now)
    return total
}

fun appNotificationCount(events: List<UsageEvent>): Int =
    events.count {
        it.type == NOTIFICATION_INTERRUPTION && it.packageName !in SYSTEM_NOTICE_PACKAGES
    }

fun screenTimeToday(
    context: Context,
    queryEvents: (start: Long, end: Long) -> List<UsageEvent>,
): ScreenTimeReading {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val midnight = today.atStartOfDay(zone)
    val start = midnight.toInstant().toEpochMilli()
    val now = System.currentTimeMillis()
    val events = queryEvents(start - EVENT_LOOKBACK.toMillis(), now).filter { it.timeStamp <= now }
    val eventsToday = events.filter { it.timeStamp >= start }
    return ScreenTimeReading(
        usedMillis =
            foregroundMillis(
                events,
                start,
                now,
                setOfNotNull(
                    context.packageManager
                        .resolveHomeActivity()
                        ?.activityInfo
                        ?.packageName,
                    ModuleConstants.SYSTEMUI_PACKAGE,
                ),
            ),
        sinceMidnightMillis = now - start,
        dayMillis = Duration.between(midnight, today.plusDays(1).atStartOfDay(zone)).toMillis(),
        notifications = appNotificationCount(eventsToday),
        unlocks = eventsToday.count { it.type == UsageEvents.Event.KEYGUARD_HIDDEN },
    )
}
