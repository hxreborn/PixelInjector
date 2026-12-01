package eu.hxreborn.pixelinjector.ui.viewmodel

import eu.hxreborn.pixelinjector.ModuleConstants
import eu.hxreborn.pixelinjector.ModuleConstants.FILES_PACKAGES
import eu.hxreborn.pixelinjector.ModuleConstants.GBOARD_PACKAGES
import eu.hxreborn.pixelinjector.ui.dashboard.HookedPackages
import eu.hxreborn.pixelinjector.ui.dashboard.TweakGroup

internal const val SYSTEM_PROCESS = "system"

internal val fixedPackages =
    mapOf(
        TweakGroup.SYSTEM_UI to HookedPackages(listOf(ModuleConstants.SYSTEMUI_PACKAGE), true),
        TweakGroup.SYSTEM to HookedPackages(listOf(SYSTEM_PROCESS), true),
    )

internal fun resolveHookedPackages(
    scope: Set<String>?,
    running: Set<String>,
    home: HomeApp?,
    installed: (String) -> Boolean,
    label: (String) -> String,
): Map<TweakGroup, HookedPackages> {
    fun inScope(pkg: String) = scope == null || pkg in running || pkg in scope

    fun hooked(candidates: Set<String>): HookedPackages? {
        val present = candidates.filter(installed)
        val scoped = present.filter(::inScope)
        return when {
            scoped.isNotEmpty() -> HookedPackages(scoped, true)
            present.isNotEmpty() -> HookedPackages(present, false)
            else -> null
        }
    }
    return buildMap {
        fixedPackages.forEach { (group, fixed) -> put(group, fixed.copy(scoped = fixed.packages.all(::inScope))) }
        home?.let { put(TweakGroup.LAUNCHER, HookedPackages(listOf(it.packageName), scope == null || !it.supported || it.loaded)) }
        hooked(GBOARD_PACKAGES)?.let { put(TweakGroup.GBOARD, it) }
        hooked(setOf(ModuleConstants.DIALER_PACKAGE))?.let { put(TweakGroup.DIALER, it) }
        hooked(FILES_PACKAGES)?.let { put(TweakGroup.FILES, it) }
        hooked(setOf(ModuleConstants.KDE_CONNECT_PACKAGE))?.let { put(TweakGroup.KDE_CONNECT, it) }
        hooked(setOf(ModuleConstants.GITHUB_PACKAGE))?.let { put(TweakGroup.GITHUB, it) }
        val browsers = ModuleConstants.FIREFOX_PACKAGES.filter(installed)
        if (browsers.isNotEmpty()) {
            put(
                TweakGroup.FIREFOX,
                HookedPackages(
                    packages = browsers,
                    scoped = true,
                    labels = browsers.associateWith(label),
                    outOfScope = browsers.filterNot(::inScope).toSet(),
                ),
            )
        }
    }
}
