package eu.hxreborn.pixelinjector.ui.dashboard

import eu.hxreborn.pixelinjector.prefs.AppPrefs
import eu.hxreborn.pixelinjector.ui.log.InstallError
import eu.hxreborn.pixelinjector.ui.log.InstallErrorKind
import eu.hxreborn.pixelinjector.ui.log.processKey
import org.junit.Assert.assertEquals
import org.junit.Test

class ModuleStatusTest {
    private fun state(
        errors: Map<String, InstallError> = emptyMap(),
        errorLines: Map<String, String> = emptyMap(),
        bound: Boolean = true,
        rootDenied: Boolean = false,
    ) = DashboardState(
        prefs = AppPrefs(),
        bound = bound,
        everBound = true,
        reloadCount = 0,
        errors = errors,
        errorLines = errorLines,
        homeApp = null,
        packages = emptyMap(),
        rootDenied = rootDenied,
    )

    @Test
    fun healthyWithoutFailures() {
        assertEquals(ModuleStatus.Active("Vector"), state().moduleStatus("Vector"))
    }

    @Test
    fun countsInstallAndRuntimeFailuresOncePerTweak() {
        val failing =
            state(
                errors = mapOf("WarmTiles" to InstallError("CP41", InstallErrorKind.TARGET_NOT_FOUND)),
                errorLines = mapOf("WarmTiles" to "line", "DoubleTapSleep" to "line"),
            )
        assertEquals(2, failing.failedTweaks)
        assertEquals(ModuleStatus.Degraded("Vector", 2), failing.moduleStatus("Vector"))
    }

    @Test
    fun processKeysCollapseIntoTheirTweak() {
        val keys =
            listOf(
                "BetterfoxPrefs",
                processKey("BetterfoxPrefs", "org.mozilla.firefox"),
                processKey("BetterfoxPrefs", "io.github.forkmaintainers.iceraven"),
            )
        assertEquals(1, failedTweakCount(keys))
    }

    @Test
    fun bindingAndRootStatesWinOverFailures() {
        val lines = mapOf("WarmTiles" to "line")
        assertEquals(ModuleStatus.NotBound, state(errorLines = lines, bound = false).moduleStatus(null))
        assertEquals(ModuleStatus.RootDenied, state(errorLines = lines, rootDenied = true).moduleStatus(null))
    }
}
