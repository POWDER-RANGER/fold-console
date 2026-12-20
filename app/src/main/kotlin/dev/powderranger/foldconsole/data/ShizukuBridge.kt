package dev.powderranger.foldconsole.data

import android.content.pm.PackageManager
import dev.powderranger.foldconsole.core.AppRef
import dev.powderranger.foldconsole.core.Apps
import dev.powderranger.foldconsole.core.ShizukuState
import rikka.shizuku.Shizuku
import java.util.concurrent.TimeUnit

/**
 * ADB-level actions through Shizuku: force-stop, freeze (disable) and unfreeze.
 * Every action is limited to the console's own app list, and never touches Shizuku itself.
 */
object ShizukuBridge {
    const val REQUEST_CODE = 4242

    fun state(shizukuApp: AppStatus): ShizukuState {
        val alive = try { Shizuku.pingBinder() } catch (_: Throwable) { false }
        if (!alive) {
            return if (shizukuApp == AppStatus.NOT_INSTALLED) ShizukuState.NOT_INSTALLED else ShizukuState.NOT_RUNNING
        }
        if (Shizuku.isPreV11()) return ShizukuState.NO_PERMISSION
        return if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) ShizukuState.READY
        else ShizukuState.NO_PERMISSION
    }

    fun requestPermission() {
        try { Shizuku.requestPermission(REQUEST_CODE) } catch (_: Throwable) { }
    }

    enum class Action(val label: String, val pastTense: String) {
        FORCE_STOP("Force stop", "force-stopped"),
        FREEZE("Freeze", "frozen"),
        UNFREEZE("Unfreeze", "unfrozen"),
    }

    /** Runs the action. Returns null on success or a short reason on failure. Call off the main thread. */
    fun run(action: Action, app: AppRef): String? {
        if (app !in Apps.ALL) return "${app.name} is not a console app"
        if (app == Apps.SHIZUKU) return "The console will not stop or freeze Shizuku itself"
        if (state(AppStatus.INSTALLED) != ShizukuState.READY) return "Needs Shizuku running with permission"
        val argv = when (action) {
            Action.FORCE_STOP -> arrayOf("am", "force-stop", app.packageId)
            Action.FREEZE -> arrayOf("pm", "disable-user", "--user", "0", app.packageId)
            Action.UNFREEZE -> arrayOf("pm", "enable", "--user", "0", app.packageId)
        }
        return try {
            val process = newProcess.invoke(null, argv, null, null) as Process
            val err = process.errorStream.bufferedReader().readText().trim()
            process.inputStream.bufferedReader().readText()
            val finished = process.waitFor(10, TimeUnit.SECONDS)
            when {
                !finished -> { process.destroy(); "Timed out" }
                process.exitValue() != 0 -> err.ifEmpty { "Exit code ${process.exitValue()}" }.take(160)
                else -> null
            }
        } catch (e: Throwable) {
            "Shizuku call failed: ${(e.cause ?: e).javaClass.simpleName}"
        }
    }

    // Shizuku 13 keeps newProcess private (it prefers bound UserServices). The console only needs
    // three fixed argv commands, so it calls it reflectively. Revisit if Shizuku removes it.
    private val newProcess by lazy {
        Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java,
        ).apply { isAccessible = true }
    }
}
