package eu.hxreborn.pixelinjector.ui.screentime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import eu.hxreborn.pixelinjector.ui.util.Root
import eu.hxreborn.pixelinjector.util.ScreenTimeReading
import eu.hxreborn.pixelinjector.util.screenTimeToday
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.minutes

private val ReadingInterval = 1.minutes

@Composable
internal fun rememberScreenTimeReading(): ScreenTimeReading? {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val reading by produceState<ScreenTimeReading?>(null, context, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value =
                    withContext(Dispatchers.IO) {
                        Root.readUsageEvents()?.let { events -> screenTimeToday(context) { _, _ -> events } }
                    }
                delay(ReadingInterval)
            }
        }
    }
    return reading
}
