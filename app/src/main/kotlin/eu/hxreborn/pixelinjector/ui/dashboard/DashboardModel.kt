package eu.hxreborn.pixelinjector.ui.dashboard

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import eu.hxreborn.pixelinjector.R
import eu.hxreborn.pixelinjector.prefs.AppPrefs
import eu.hxreborn.pixelinjector.prefs.BoolPref
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.ui.log.InstallErrorKind
import eu.hxreborn.pixelinjector.ui.log.isRootSleepFailure
import eu.hxreborn.pixelinjector.ui.log.processKey
import eu.hxreborn.pixelinjector.ui.navigation.Destination

internal data class Section(
    val group: TweakGroup,
    val title: String,
    val packages: List<String>,
    val scoped: Boolean,
    val browser: String?,
    val rows: List<TweakRow> = emptyList(),
) {
    val key: String get() = browser ?: group.name

    val tweakCount: Int = rows.count { it.toggle.screen == null }
    val enabledCount: Int = rows.count { it.toggle.screen == null && it.toggle.checked }

    fun errorKey(tweak: String): String = browser?.let { processKey(tweak, it) } ?: tweak
}

internal data class TweakRow(
    val toggle: DashTile.Toggle,
    val children: List<DashTile>,
)

internal sealed interface DashTile {
    val title: Int

    data class Toggle(
        val tweak: TweakUi,
        val pref: BoolPref,
        val checked: Boolean,
        val screen: Destination?,
        val errorKey: String,
    ) : DashTile {
        override val title: Int get() = tweak.title
    }

    data class Link(
        val editor: TweakEditor,
        val summary: String,
    ) : DashTile {
        override val title: Int get() = editor.title
    }

    data class Slide(
        val slider: TweakSlider,
        val value: Int,
    ) : DashTile {
        override val title: Int get() = slider.title
    }

    data class Sound(
        val sound: TweakSound,
        val path: String,
    ) : DashTile {
        override val title: Int get() = sound.title
    }
}

internal fun rows(
    section: Section,
    prefs: AppPrefs,
    hidden: Set<String>,
    resources: Resources,
): List<TweakRow> =
    tweakUis.filter { it.group == section.group && section.errorKey(it.key) !in hidden }.map { tweak ->
        val pref = tweak.pref(section.browser)
        TweakRow(
            DashTile.Toggle(tweak, pref, prefs[pref], tweak.screen(section.browser), section.errorKey(tweak.key)),
            listOfNotNull(
                tweak.editor?.let { DashTile.Link(it, it.summary(prefs, resources)) },
                tweak.slider?.let { DashTile.Slide(it, prefs[it.pref]) },
                tweak.sound?.let { DashTile.Sound(it, prefs[it.pref]) },
            ),
        )
    }

internal data class TileError(
    val text: String,
    val reportable: Boolean,
    val unavailable: Boolean = true,
)

internal data class DashboardModel(
    val sections: List<Section>,
    val errors: Map<String, TileError>,
    val failing: Int = 0,
    val showPackages: Boolean = false,
)

internal fun failingEnabledTweaks(
    sections: List<Section>,
    errors: Set<String>,
    prefs: AppPrefs,
): Int =
    sections
        .flatMap { section ->
            tweakUis
                .filter { it.group == section.group && section.errorKey(it.key) in errors && prefs[it.pref(section.browser)] }
                .map { it.key }
        }.toSet()
        .size

@Composable
internal fun dashboardModel(
    state: DashboardState,
    hideUnavailable: Boolean,
    showPackages: Boolean,
): DashboardModel {
    val homeApp = state.homeApp
    val launcherTitle = homeApp?.takeIf { it.supported }?.label ?: stringResource(R.string.scope_launcher)
    val sectionTitles =
        listOf(
            TweakGroup.SYSTEM_UI to stringResource(R.string.scope_systemui),
            TweakGroup.SYSTEM to stringResource(R.string.scope_system),
            TweakGroup.LAUNCHER to launcherTitle,
            TweakGroup.GBOARD to stringResource(R.string.scope_gboard),
            TweakGroup.DIALER to stringResource(R.string.scope_dialer),
            TweakGroup.FILES to stringResource(R.string.scope_files),
            TweakGroup.KDE_CONNECT to stringResource(R.string.scope_kde_connect),
            TweakGroup.GITHUB to stringResource(R.string.scope_github),
            TweakGroup.FIREFOX to stringResource(R.string.scope_firefox),
        ).filter { (group, _) -> group == TweakGroup.LAUNCHER || group in state.packages }
    val sections =
        remember(state.packages, sectionTitles) {
            sectionTitles.flatMap { (group, title) ->
                val hooked = state.packages[group]
                if (group == TweakGroup.FIREFOX && hooked != null) {
                    hooked.packages.map { pkg -> Section(group, hooked.labels[pkg] ?: pkg, listOf(pkg), pkg !in hooked.outOfScope, pkg) }
                } else {
                    listOf(Section(group, title, hooked?.packages.orEmpty(), hooked?.scoped != false, null))
                }
            }
        }
    val resources = LocalResources.current
    val launcherError =
        when {
            homeApp == null || !homeApp.supported -> resources.getString(R.string.home_app_unsupported, homeApp?.label ?: "?")
            else -> null
        }
    val errors = dashboardErrors(state, launcherTitle, launcherError)
    val configuration = LocalConfiguration.current
    return remember(state.prefs, sections, errors, hideUnavailable, showPackages, resources, configuration) {
        val hidden = if (hideUnavailable) errors.filterValues { it.unavailable }.keys else emptySet()
        DashboardModel(
            sections.map { section ->
                section.copy(
                    rows =
                        if (hideUnavailable &&
                            !section.scoped
                        ) {
                            emptyList()
                        } else {
                            rows(section, state.prefs, hidden, resources)
                        },
                )
            },
            errors,
            failingEnabledTweaks(sections, errors.keys, state.prefs),
            showPackages,
        )
    }
}

@Composable
private fun dashboardErrors(
    state: DashboardState,
    launcherTitle: String,
    launcherError: String?,
): Map<String, TileError> {
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    return remember(state.errors, state.errorLines, launcherTitle, launcherError, configuration) {
        buildMap {
            state.errorLines.forEach { (tweak, line) ->
                val error =
                    if (isRootSleepFailure(line)) {
                        TileError(resources.getString(R.string.sleep_root_failed, launcherTitle), reportable = false)
                    } else {
                        TileError(resources.getString(R.string.tweak_error_failed), reportable = true)
                    }
                put(tweak, error)
            }
            state.errors.forEach { (tweak, error) ->
                if (error.kind.isSkip && tweak in state.errorLines) return@forEach
                val message =
                    when (error.kind) {
                        InstallErrorKind.TARGET_NOT_FOUND -> {
                            resources.getString(R.string.tweak_error_target_not_found, error.build)
                        }

                        InstallErrorKind.INSTALL_FAILED -> {
                            resources.getString(R.string.tweak_error_install_failed, error.build)
                        }

                        InstallErrorKind.SAFE_MODE -> {
                            resources.getString(R.string.tweak_error_safe_mode)
                        }

                        InstallErrorKind.EXTERNAL_FINGERPRINT_ICON -> {
                            resources.getString(R.string.fingerprint_icon_outside_systemui)
                        }
                    }
                put(tweak, TileError(message, reportable = true, unavailable = error.kind.isUnavailable))
            }
            launcherError?.let { error ->
                tweakUis.filter { it.group == TweakGroup.LAUNCHER }.forEach { put(it.key, TileError(error, reportable = false)) }
            }
        }
    }
}
