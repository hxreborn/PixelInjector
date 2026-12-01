package eu.hxreborn.pixelinjector.ui.dashboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TweakSearchTest {
    private val systemUiPackage = "com.android.systemui"
    private val statusBarKeys = listOf("StatusBarDoubleTap", "NowPlayingChip", "DownloadChip", "HideDndIcon", "TunerIcons")
    private val entries =
        listOf(
            systemUi("WarmTiles", "Warm Tiles", "Lifts the custom tile limit in Quick Settings"),
            systemUi("NowPlayingChip", "Now playing chip", "Shows the app icon and playing track in the status bar", "Layout and colors"),
            systemUi("DownloadChip", "Download progress chip", "Shows download progress in the status bar"),
            systemUi("HideDndIcon", "Hide Do Not Disturb icon", "Removes the Modes icon from the status bar"),
            systemUi("TunerIcons", "Fix System UI Tuner icons", "Makes the status bar switches hide their icons"),
            systemUi("StatusBarDoubleTap", "Double tap status bar to sleep", "Sleeps the phone on a double tap of the status bar"),
            SearchEntry(
                "LAUNCHER",
                "Pixel Launcher",
                listOf("com.google.android.apps.nexuslauncher"),
                "DoubleTapSleep",
                "Double tap to sleep",
                "Sleeps the phone on a double tap of empty home screen space",
                emptyList(),
            ),
        )

    @Test
    fun findsBothSleepTweaks() {
        assertEquals(setOf("StatusBarDoubleTap", "DoubleTapSleep"), searchTweaks("  SLEEP ", entries).map { it.entry.tweakKey }.toSet())
    }

    @Test
    fun findsStatusBarTweaksAndRanksTitleFirst() {
        val hits = searchTweaks("status \t bar", entries)
        assertEquals(statusBarKeys, hits.map { it.entry.tweakKey })
        assertEquals(listOf(11..16, 18..20), hits.first().titleRanges)
        assertEquals(listOf(40..45, 47..49), hits.first().descriptionRanges)
    }

    @Test
    fun appLabelAndPackageReturnAllAppTweaks() {
        val expected = entries.filter { it.sectionKey == "SYSTEM_UI" }
        assertEquals(expected, searchTweaks("systemui", entries).map { it.entry })
        assertEquals(expected.toSet(), searchTweaks("System UI", entries).map { it.entry }.toSet())
    }

    @Test
    fun requiresAllTermsAndMatchesAcrossFields() {
        assertEquals(listOf("NowPlayingChip"), searchTweaks("colors nowplayingchip systemui", entries).map { it.entry.tweakKey })
        assertTrue(searchTweaks("sleep colors", entries).isEmpty())
    }

    @Test
    fun blankAndMissingQueriesReturnNothing() {
        assertTrue(searchTweaks("   ", entries).isEmpty())
        assertTrue(searchTweaks("volume", entries).isEmpty())
    }

    @Test
    fun highlightingKeepsOriginalOffsetsAfterUnicodeCaseFolding() {
        val entry = systemUi("Example", "İ Status bar", "")
        assertEquals(listOf(2..7, 9..11), searchTweaks("status bar", listOf(entry)).single().titleRanges)
    }

    private fun systemUi(
        key: String,
        title: String,
        description: String,
        vararg children: String,
    ) = SearchEntry("SYSTEM_UI", "System UI", listOf(systemUiPackage), key, title, description, children.toList())
}
