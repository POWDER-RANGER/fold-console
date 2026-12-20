package dev.powderranger.foldconsole.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.location.GnssStatus
import android.location.LocationListener
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock
import android.telephony.CellIdentityNr
import android.telephony.CellInfo
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellInfoWcdma
import android.telephony.CellSignalStrengthNr
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import dev.powderranger.foldconsole.core.Apps
import dev.powderranger.foldconsole.core.CellReading
import dev.powderranger.foldconsole.core.GnssReading
import dev.powderranger.foldconsole.core.Snapshot
import dev.powderranger.foldconsole.core.WifiChannels
import dev.powderranger.foldconsole.core.WifiReading
import java.io.File

data class PollResult(val snapshot: Snapshot, val apps: Map<String, AppStatus>)

/**
 * Reads everything the console can see through public Android APIs, without root and without
 * any network calls. [poll] is safe to call off the main thread; [startGnss]/[stopGnss] run on main.
 */
class Readouts(context: Context, private val launcher: AppLauncher) {
    private val ctx = context.applicationContext
    private val lm = ctx.getSystemService(LocationManager::class.java)
    private val tm = ctx.getSystemService(TelephonyManager::class.java)
    private val wm = ctx.getSystemService(WifiManager::class.java)
    private val cm = ctx.getSystemService(ConnectivityManager::class.java)
    private val power = ctx.getSystemService(PowerManager::class.java)
    private val sensors = ctx.getSystemService(SensorManager::class.java)

    @Volatile private var gnss: GnssReading? = null
    @Volatile private var accuracy: Float? = null
    private var gnssOn = false
    private var lastBytes = -1L
    private var lastBytesAt = 0L
    private var lastScanAt = 0L

    fun hasLocation(): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private val gnssCallback = object : GnssStatus.Callback() {
        override fun onSatelliteStatusChanged(status: GnssStatus) {
            var used = 0
            for (i in 0 until status.satelliteCount) if (status.usedInFix(i)) used++
            gnss = GnssReading(used, status.satelliteCount, accuracy)
        }
    }

    // A full object, not a lambda: before API 30 the other callbacks were abstract.
    private val locationListener = object : LocationListener {
        override fun onLocationChanged(loc: android.location.Location) {
            accuracy = if (loc.hasAccuracy()) loc.accuracy else null
            gnss = gnss?.copy(accuracyM = accuracy)
        }
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
    }

    /** Turns on GNSS while the console is on screen. Idempotent; call on the main thread. */
    @SuppressLint("MissingPermission")
    fun startGnss() {
        if (gnssOn || lm == null || !hasLocation()) return
        try {
            val main = Handler(Looper.getMainLooper())
            lm.registerGnssStatusCallback(gnssCallback, main)
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 0f, locationListener, Looper.getMainLooper())
            }
            gnssOn = true
        } catch (_: SecurityException) {
        } catch (_: IllegalArgumentException) {
        }
    }

    fun stopGnss() {
        if (!gnssOn || lm == null) return
        lm.unregisterGnssStatusCallback(gnssCallback)
        lm.removeUpdates(locationListener)
        gnssOn = false
    }

    fun poll(): PollResult {
        val apps = launcher.statusAll(Apps.ALL)
        val loc = hasLocation()
        val battery = ContextCompat.registerReceiver(
            ctx, null, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        val snapshot = Snapshot(
            locationGranted = loc,
            cell = if (loc) safe { readCell() } else null,
            wifi = if (loc) safe { readWifi() } else null,
            gnss = if (loc) gnss else null,
            trafficKBps = safe { readTraffic() },
            vpnActive = safe { readVpn() },
            privateDns = safe { readPrivateDns() },
            frozenConsoleApps = apps.values.count { it == AppStatus.FROZEN },
            installedConsoleApps = apps.values.count { it != AppStatus.NOT_INSTALLED },
            shizuku = ShizukuBridge.state(apps[Apps.SHIZUKU.packageId] ?: AppStatus.NOT_INSTALLED),
            thermalStatus = safe { power?.currentThermalStatus?.let { thermalName(it) } },
            batteryTempC = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
                ?.takeIf { it != Int.MIN_VALUE }?.let { it / 10.0 },
            batteryPct = battery?.let {
                val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) level * 100 / scale else null
            },
            topCoreMHz = safe { readTopCoreMHz() },
            sensorCount = safe { sensors?.getSensorList(Sensor.TYPE_ALL)?.size },
            storageFreeGb = safe { StatFs(Environment.getDataDirectory().path).availableBytes / 1e9 },
        )
        return PollResult(snapshot, apps)
    }

    private inline fun <T> safe(block: () -> T?): T? = try { block() } catch (_: Exception) { null }

    private fun Int.orNull(): Int? = takeIf { it != CellInfo.UNAVAILABLE }

    @SuppressLint("MissingPermission")
    private fun readCell(): CellReading? {
        val t = tm ?: return null
        val reg = t.allCellInfo?.firstOrNull { it.isRegistered } ?: return null
        val op = t.networkOperatorName?.takeIf { it.isNotBlank() }
        return when (reg) {
            is CellInfoNr -> {
                val id = reg.cellIdentity as CellIdentityNr
                val ss = reg.cellSignalStrength as CellSignalStrengthNr
                val nci = id.nci.takeIf { it != CellInfo.UNAVAILABLE_LONG }?.toString() ?: "?"
                CellReading("NR", "$nci PCI ${id.pci.orNull() ?: "?"}", ss.ssRsrp.orNull(), op)
            }
            is CellInfoLte -> CellReading(
                "LTE", "${reg.cellIdentity.ci.orNull() ?: "?"} PCI ${reg.cellIdentity.pci.orNull() ?: "?"}",
                reg.cellSignalStrength.rsrp.orNull(), op,
            )
            is CellInfoWcdma -> CellReading("WCDMA", "${reg.cellIdentity.cid.orNull() ?: "?"}", reg.cellSignalStrength.dbm.orNull(), op)
            is CellInfoGsm -> CellReading("GSM", "${reg.cellIdentity.cid.orNull() ?: "?"}", reg.cellSignalStrength.dbm.orNull(), op)
            else -> CellReading("Cell", "registered", null, op)
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun readWifi(): WifiReading? {
        val w = wm ?: return null
        val now = SystemClock.elapsedRealtime()
        if (now - lastScanAt > 30_000L) {
            lastScanAt = now
            // Android throttles this to 4 scans per 2 minutes; the cached results below still update.
            try { w.startScan() } catch (_: Exception) { }
        }
        val results = w.scanResults ?: return null
        return WifiReading(results.size, WifiChannels.busiest(results.map { it.frequency }))
    }

    private fun readTraffic(): Double? {
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        if (rx == TrafficStats.UNSUPPORTED.toLong() || tx == TrafficStats.UNSUPPORTED.toLong()) return null
        val total = rx + tx
        val now = SystemClock.elapsedRealtime()
        val prev = lastBytes
        val prevAt = lastBytesAt
        lastBytes = total
        lastBytesAt = now
        if (prev < 0 || now <= prevAt || total < prev) return null
        return (total - prev) / 1024.0 / ((now - prevAt) / 1000.0)
    }

    private fun readVpn(): Boolean? {
        val c = cm ?: return null
        val net = c.activeNetwork ?: return false
        return c.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }

    private fun readPrivateDns(): String? {
        val c = cm ?: return null
        val lp = c.getLinkProperties(c.activeNetwork ?: return null) ?: return null
        if (!lp.isPrivateDnsActive) return null
        return lp.privateDnsServerName ?: "automatic"
    }

    private fun readTopCoreMHz(): Int? {
        val khz = (0 until Runtime.getRuntime().availableProcessors()).mapNotNull { i ->
            try {
                File("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq").readText().trim().toLongOrNull()
            } catch (_: Exception) {
                null
            }
        }
        return khz.maxOrNull()?.let { (it / 1000).toInt() }
    }

    private fun thermalName(s: Int): String = when (s) {
        PowerManager.THERMAL_STATUS_NONE -> "none"
        PowerManager.THERMAL_STATUS_LIGHT -> "light"
        PowerManager.THERMAL_STATUS_MODERATE -> "moderate"
        PowerManager.THERMAL_STATUS_SEVERE -> "severe"
        PowerManager.THERMAL_STATUS_CRITICAL -> "critical"
        PowerManager.THERMAL_STATUS_EMERGENCY -> "emergency"
        PowerManager.THERMAL_STATUS_SHUTDOWN -> "shutdown"
        else -> "unknown"
    }
}
