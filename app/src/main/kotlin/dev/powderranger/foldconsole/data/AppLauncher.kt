package dev.powderranger.foldconsole.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import dev.powderranger.foldconsole.core.AppRef

enum class AppStatus { NOT_INSTALLED, INSTALLED, FROZEN }

/** Finds and launches the console's apps by package ID. Only packages listed in the manifest's queries are visible. */
class AppLauncher(private val context: Context) {
    private val pm: PackageManager = context.packageManager

    @Suppress("DEPRECATION")
    fun status(packageId: String): AppStatus {
        val any = try {
            pm.getApplicationInfo(packageId, PackageManager.MATCH_UNINSTALLED_PACKAGES or PackageManager.MATCH_DISABLED_COMPONENTS)
        } catch (_: PackageManager.NameNotFoundException) {
            return AppStatus.NOT_INSTALLED
        }
        if (any.flags and ApplicationInfo.FLAG_INSTALLED == 0) return AppStatus.NOT_INSTALLED
        // A hidden package (Hail's "hide" mode) only shows up with MATCH_UNINSTALLED_PACKAGES.
        val visible = try {
            pm.getApplicationInfo(packageId, PackageManager.MATCH_DISABLED_COMPONENTS); true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
        return if (visible && any.enabled) AppStatus.INSTALLED else AppStatus.FROZEN
    }

    fun statusAll(apps: List<AppRef>): Map<String, AppStatus> = apps.associate { it.packageId to status(it.packageId) }

    /** Launches the app. Returns a short failure reason, or null on success. */
    fun launch(app: AppRef): String? {
        val intent = pm.getLaunchIntentForPackage(app.packageId)
            ?: return when (status(app.packageId)) {
                AppStatus.NOT_INSTALLED -> "${app.name} is not installed"
                AppStatus.FROZEN -> "${app.name} is frozen; unfreeze it first"
                AppStatus.INSTALLED -> "${app.name} has no launcher screen"
            }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent); null
        } catch (e: Exception) {
            "${app.name} did not open: ${e.javaClass.simpleName}"
        }
    }
}
