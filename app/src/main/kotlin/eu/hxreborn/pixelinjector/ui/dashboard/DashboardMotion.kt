package eu.hxreborn.pixelinjector.ui.dashboard

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.DeferredTransitionBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import eu.hxreborn.pixelinjector.ui.util.LocalReducedMotion
import eu.hxreborn.pixelinjector.ui.util.rememberReducedMotion

@OptIn(ExperimentalSharedTransitionApi::class)
private val LocalDashboardSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

private val LocalDashboardEntryScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

private val LocalSharedTitleVisible = staticCompositionLocalOf<() -> Boolean> { { true } }

@Composable
internal fun SharedTitleVisibility(
    visible: () -> Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSharedTitleVisible provides visible, content = content)
}

@Composable
internal fun DashboardEntry(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDashboardEntryScope provides LocalNavAnimatedContentScope.current, content = content)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun DashboardMotion(content: @Composable () -> Unit) {
    val reduced = rememberReducedMotion()
    CompositionLocalProvider(LocalReducedMotion provides reduced) {
        SharedTransitionLayout {
            CompositionLocalProvider(LocalDashboardSharedScope provides if (reduced) null else this, content = content)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun dashboardSharedBounds(key: String): Modifier {
    val scope = LocalDashboardSharedScope.current ?: return Modifier
    val animated = LocalDashboardEntryScope.current ?: return Modifier
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val visible = LocalSharedTitleVisible.current
    val config = remember(visible) { TitleContentConfig(visible) }
    return with(scope) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key, config = config),
            animatedVisibilityScope = animated,
            boundsTransform = { _, _ -> spec },
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun dashboardSharedElement(key: String): Modifier {
    val scope = LocalDashboardSharedScope.current ?: return Modifier
    val animated = LocalDashboardEntryScope.current ?: return Modifier
    return with(scope) {
        Modifier.sharedElement(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = animated,
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
private class TitleContentConfig(
    private val visible: () -> Boolean,
) : SharedTransitionScope.SharedContentConfig {
    override val SharedTransitionScope.SharedContentState.isEnabled: Boolean
        get() = visible()
    override val shouldKeepEnabledForOngoingAnimation = false
    override val deferredTransitionBehavior = DeferredTransitionBehavior.SeekToTarget
}
