package dev.powderranger.foldconsole

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dev.powderranger.foldconsole.core.AppRef
import dev.powderranger.foldconsole.core.Category
import dev.powderranger.foldconsole.core.Skins
import dev.powderranger.foldconsole.data.AppLauncher
import dev.powderranger.foldconsole.data.Prefs
import dev.powderranger.foldconsole.data.Readouts
import dev.powderranger.foldconsole.data.ShizukuBridge
import dev.powderranger.foldconsole.ui.ConsoleActions
import dev.powderranger.foldconsole.ui.ConsoleRoot
import dev.powderranger.foldconsole.ui.SkinTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity(), ConsoleActions {
    private lateinit var controller: ConsoleController
    private lateinit var launcher: AppLauncher
    private lateinit var readouts: Readouts

    private val locationRequest = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        controller.log(Category.RADIO, if (granted.values.any { it }) "Location allowed" else "Location not allowed")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        controller = ConsoleController(Prefs(this))
        launcher = AppLauncher(this)
        readouts = Readouts(this, launcher)

        setContent {
            SkinTheme(Skins.byId(controller.state.skinId)) {
                ConsoleRoot(controller, this)
            }
        }

        // Poll only while the console is on screen, so it costs nothing in the background.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    while (true) {
                        readouts.startGnss()
                        val result = withContext(Dispatchers.Default) { readouts.poll() }
                        controller.onPoll(result)
                        delay(POLL_MS)
                    }
                } finally {
                    readouts.stopGnss()
                }
            }
        }
    }

    override fun open(app: AppRef) {
        launcher.launch(app)?.let { controller.log(Category.CONTROL, it) }
    }

    override fun shizuku(action: ShizukuBridge.Action, app: AppRef) {
        lifecycleScope.launch {
            val error = withContext(Dispatchers.IO) { ShizukuBridge.run(action, app) }
            controller.log(Category.CONTROL, error?.let { "${action.label} ${app.name} failed: $it" } ?: "${app.name} ${action.pastTense}")
        }
    }

    override fun requestLocation() {
        locationRequest.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    override fun requestShizuku() = ShizukuBridge.requestPermission()

    private companion object {
        const val POLL_MS = 2000L
    }
}
