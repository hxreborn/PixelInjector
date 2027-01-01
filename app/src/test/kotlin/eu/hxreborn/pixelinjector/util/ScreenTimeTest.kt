package eu.hxreborn.pixelinjector.util

import android.app.usage.UsageEvents.Event.ACTIVITY_PAUSED
import android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED
import android.app.usage.UsageEvents.Event.ACTIVITY_STOPPED
import android.app.usage.UsageEvents.Event.SCREEN_NON_INTERACTIVE
import eu.hxreborn.pixelinjector.ui.util.parseDumpedUsageEvent
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

class ScreenTimeTest {
    private val launcher = "com.google.android.apps.nexuslauncher"

    private fun event(
        pkg: String,
        type: Int,
        at: Long,
        className: String = "Main",
    ) = UsageEvent(pkg, className, type, at)

    @Test
    fun sumsForegroundIntervals() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 100),
                event("a", ACTIVITY_PAUSED, 400),
                event("a", ACTIVITY_STOPPED, 410),
                event("b", ACTIVITY_RESUMED, 1_000),
                event("b", ACTIVITY_PAUSED, 1_500),
            )
        assertEquals(800L, foregroundMillis(events, 0, 2_000, emptySet()))
    }

    @Test
    fun countsOverlappingAppsOnce() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 0),
                event("b", ACTIVITY_RESUMED, 100),
                event("a", ACTIVITY_PAUSED, 300),
                event("b", ACTIVITY_PAUSED, 500),
            )
        assertEquals(500L, foregroundMillis(events, 0, 1_000, emptySet()))
    }

    @Test
    fun skipsExcludedPackages() {
        val events =
            listOf(
                event(launcher, ACTIVITY_RESUMED, 0),
                event(launcher, ACTIVITY_PAUSED, 900),
            )
        assertEquals(0L, foregroundMillis(events, 0, 1_000, setOf(launcher)))
    }

    @Test
    fun countsNotificationsFromAppsOnly() {
        val events =
            listOf(
                event("a", NOTIFICATION_INTERRUPTION, 100),
                event("a", NOTIFICATION_INTERRUPTION, 200),
                event("b", NOTIFICATION_INTERRUPTION, 300),
                event("android", NOTIFICATION_INTERRUPTION, 400),
                event("com.android.systemui", NOTIFICATION_INTERRUPTION, 500),
                event("a", ACTIVITY_RESUMED, 600),
            )
        assertEquals(3, appNotificationCount(events))
    }

    @Test
    fun runningAppCountsUntilNow() {
        assertEquals(
            700L,
            foregroundMillis(listOf(event("a", ACTIVITY_RESUMED, 300)), 0, 1_000, emptySet()),
        )
    }

    @Test
    fun screenOffEndsTheInterval() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 0),
                event("", SCREEN_NON_INTERACTIVE, 200),
                event("a", ACTIVITY_PAUSED, 600),
            )
        assertEquals(200L, foregroundMillis(events, 0, 1_000, emptySet()))
    }

    @Test
    fun appOpenBeforeMidnightCountsFromMidnight() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 700),
                event("a", ACTIVITY_PAUSED, 1_250),
            )
        assertEquals(250L, foregroundMillis(events, 1_000, 2_000, emptySet()))
    }

    @Test
    fun usageBeforeMidnightIsNotCounted() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 700),
                event("a", ACTIVITY_PAUSED, 900),
            )
        assertEquals(0L, foregroundMillis(events, 1_000, 2_000, emptySet()))
    }

    @Test
    fun endWithoutAStartAddsNothing() {
        val events =
            listOf(
                event("a", ACTIVITY_PAUSED, 900_000),
                event("a", ACTIVITY_STOPPED, 900_010),
            )
        assertEquals(0L, foregroundMillis(events, 0, 1_000_000, emptySet()))
    }

    @Test
    fun switchingScreensInsideAnAppKeepsCounting() {
        val events =
            listOf(
                event("a", ACTIVITY_RESUMED, 100, "List"),
                event("a", ACTIVITY_PAUSED, 200, "List"),
                event("a", ACTIVITY_RESUMED, 200, "Detail"),
                event("a", ACTIVITY_STOPPED, 250, "List"),
                event("a", ACTIVITY_PAUSED, 900, "Detail"),
            )
        assertEquals(800L, foregroundMillis(events, 0, 1_000, emptySet()))
    }

    private val hour = 3_600_000L
    private val day = 24 * hour
    private val minute = 60_000L
    private val limit = 6 * hour + 30 * minute
    private val plan = ScreenTimePlan(limitMillis = limit, dayStartMillis = 7 * hour)

    private fun reading(
        used: Long,
        sinceMidnight: Long,
    ) = ScreenTimeReading(used, sinceMidnight, day, notifications = 0, unlocks = 0)

    @Test
    fun useJustAfterMidnightStaysSmall() {
        assertEquals(2L, pacePercent(reading(6 * minute, 10 * minute), plan))
    }

    @Test
    fun sleepAddsNoAllowance() {
        assertEquals(0L, evenPaceMillis(reading(0L, 7 * hour), plan))
        assertEquals(0L, pacePercent(reading(0L, 7 * hour), plan))
    }

    @Test
    fun evenUseAcrossTheWakingDayStaysOnPace() {
        val wakingDay = day - plan.dayStartMillis
        for (hoursAwake in 1L..17L) {
            val used = plan.limitMillis * hoursAwake * hour / wakingDay
            val sinceMidnight = plan.dayStartMillis + hoursAwake * hour
            assertEquals(0L, pacePercent(reading(used, sinceMidnight), plan))
        }
    }

    @Test
    fun percentageIsAShareOfTheLimit() {
        val noon = 12 * hour
        assertEquals(17L, pacePercent(reading(3 * hour, noon), plan))
        assertEquals(-29L, pacePercent(reading(0L, noon), plan))
    }

    @Test
    fun dayEndComparesWithTheWholeLimit() {
        assertEquals(0L, pacePercent(reading(plan.limitMillis, day), plan))
        assertEquals(100L, pacePercent(reading(2 * plan.limitMillis, day), plan))
        assertEquals(-100L, pacePercent(reading(0L, day), plan))
    }

    @Test
    fun noPaceWithoutALimit() {
        assertEquals(null, pacePercent(reading(hour, 12 * hour), ScreenTimePlan(0L, 7 * hour)))
    }

    @Test
    fun parsesADumpedEvent() {
        val line =
            "time=\"1970-01-01 00:01:00\" type=ACTIVITY_RESUMED package=com.example " +
                "class=com.example.Main instanceId=7"
        val event = parseDumpedUsageEvent(line, ZoneOffset.UTC)
        assertEquals("com.example", event?.packageName)
        assertEquals("com.example.Main", event?.className)
        assertEquals(ACTIVITY_RESUMED, event?.type)
        assertEquals(60_000L, event?.timeStamp)
    }

    @Test
    fun ignoresOtherDumpLines() {
        assertEquals(null, parseDumpedUsageEvent("  In-memory daily stats", ZoneOffset.UTC))
        assertEquals(
            null,
            parseDumpedUsageEvent(
                "time=\"1970-01-01 00:01:00\" type=NOTIFICATION_SEEN package=a",
                ZoneOffset.UTC,
            ),
        )
    }
}
