package eu.hxreborn.pixelinjector.ui.screentime

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.hxreborn.pixelinjector.App
import eu.hxreborn.pixelinjector.ui.theme.AppTheme
import eu.hxreborn.pixelinjector.util.screenTimeSummary

class ScreenTimeActivity : ComponentActivity() {
    private var dismissing by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
        overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        val barStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(barStyle, barStyle)
        window.isNavigationBarContrastEnforced = false
        val summary = intent.screenTimeSummary()
        if (summary == null) {
            finish()
            return
        }
        setContent {
            val useSystemFont by (application as App).useSystemFont.collectAsStateWithLifecycle()
            AppTheme(useSystemFont = useSystemFont, useDynamicColors = true) {
                BackHandler { dismissing = true }
                ScreenTimePopup(
                    summary = summary,
                    dismissing = dismissing,
                    onDismissRequest = { dismissing = true },
                    onDismissed = ::finish,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        dismissing = true
    }
}
