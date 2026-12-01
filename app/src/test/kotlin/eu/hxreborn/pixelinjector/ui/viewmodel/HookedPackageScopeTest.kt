package eu.hxreborn.pixelinjector.ui.viewmodel

import eu.hxreborn.pixelinjector.ModuleConstants
import eu.hxreborn.pixelinjector.ui.dashboard.TweakGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HookedPackageScopeTest {
    private val launcher = HomeApp("com.google.android.apps.nexuslauncher", "Pixel Launcher", supported = true, loaded = false)
    private val firefox = ModuleConstants.FIREFOX_PACKAGES.first()
    private val gboard = ModuleConstants.GBOARD_PACKAGES.first()
    private val installed = setOf(firefox, gboard)

    private fun resolve(
        scope: Set<String>?,
        running: Set<String> = emptySet(),
        home: HomeApp? = launcher,
    ) = resolveHookedPackages(scope, running, home, installed::contains) { it }

    @Test
    fun unknownScopeFlagsNothing() {
        val packages = resolve(scope = null)
        assertTrue(packages.values.all { it.scoped })
        assertTrue(packages.getValue(TweakGroup.FIREFOX).outOfScope.isEmpty())
        assertTrue(packages.getValue(TweakGroup.LAUNCHER).scoped)
    }

    @Test
    fun knownScopeFlagsLauncherThatIsNotLoaded() {
        assertFalse(resolve(scope = emptySet()).getValue(TweakGroup.LAUNCHER).scoped)
        assertTrue(resolve(scope = emptySet(), home = launcher.copy(loaded = true)).getValue(TweakGroup.LAUNCHER).scoped)
    }

    @Test
    fun knownScopeFlagsAppsOutsideIt() {
        val packages = resolve(scope = setOf(gboard))
        assertTrue(packages.getValue(TweakGroup.GBOARD).scoped)
        assertEquals(setOf(firefox), packages.getValue(TweakGroup.FIREFOX).outOfScope)
    }

    @Test
    fun systemScopeFollowsKnownScope() {
        val missing = resolve(scope = setOf(gboard))
        assertFalse(missing.getValue(TweakGroup.SYSTEM).scoped)
        assertFalse(missing.getValue(TweakGroup.SYSTEM_UI).scoped)
        val scoped = resolve(scope = setOf(SYSTEM_PROCESS, ModuleConstants.SYSTEMUI_PACKAGE))
        assertTrue(scoped.getValue(TweakGroup.SYSTEM).scoped)
        assertTrue(scoped.getValue(TweakGroup.SYSTEM_UI).scoped)
    }

    @Test
    fun runningProcessCountsAsScoped() {
        val packages = resolve(scope = emptySet(), running = setOf(ModuleConstants.SYSTEMUI_PACKAGE))
        assertTrue(packages.getValue(TweakGroup.SYSTEM_UI).scoped)
    }
}
