package eu.hxreborn.pixelinjector.ui.util

import android.app.usage.UsageEvents
import eu.hxreborn.pixelinjector.util.NOTIFICATION_INTERRUPTION
import eu.hxreborn.pixelinjector.util.UsageEvent
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val dumpTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
private val dumpedEvent = Regex("""time="([^"]+)" type=(\w+) package=(\S+)(?: class=(\S+))?""")
private val dumpedEventTypes =
    mapOf(
        "ACTIVITY_RESUMED" to UsageEvents.Event.ACTIVITY_RESUMED,
        "ACTIVITY_PAUSED" to UsageEvents.Event.ACTIVITY_PAUSED,
        "ACTIVITY_STOPPED" to UsageEvents.Event.ACTIVITY_STOPPED,
        "NOTIFICATION_INTERRUPTION" to NOTIFICATION_INTERRUPTION,
        "KEYGUARD_HIDDEN" to UsageEvents.Event.KEYGUARD_HIDDEN,
        "SCREEN_NON_INTERACTIVE" to UsageEvents.Event.SCREEN_NON_INTERACTIVE,
        "KEYGUARD_SHOWN" to UsageEvents.Event.KEYGUARD_SHOWN,
        "DEVICE_SHUTDOWN" to UsageEvents.Event.DEVICE_SHUTDOWN,
    )

internal fun usageDumpCommand(user: Int): String =
    "dumpsys usagestats | sed -n '/^user=$user /,/In-memory/p' | " +
        "grep -E 'type=(${dumpedEventTypes.keys.joinToString("|")}) '"

internal fun parseDumpedUsageEvent(
    line: String,
    zone: ZoneId,
): UsageEvent? {
    val (time, typeName, packageName, className) = dumpedEvent.find(line)?.destructured ?: return null
    val type = dumpedEventTypes[typeName] ?: return null
    val timeStamp =
        try {
            LocalDateTime
                .parse(time, dumpTimeFormat)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()
        } catch (_: DateTimeParseException) {
            return null
        }
    return UsageEvent(packageName, className, type, timeStamp)
}
