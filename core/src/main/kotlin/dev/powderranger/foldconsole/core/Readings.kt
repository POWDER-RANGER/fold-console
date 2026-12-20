package dev.powderranger.foldconsole.core

import java.util.Locale

/** How trustworthy a row is, so the UI can mark it. */
enum class RowKind {
    /** Read from the phone by the console itself, just now. */
    LIVE,
    /** Only the source app has this number; the console shows a marked stand-in. */
    PLACEHOLDER,
    /** The console can read this, but the user has not granted the permission yet. */
    NEEDS_PERMISSION,
    /** The console can read this, but no value has arrived yet (or the radio is off). */
    WAITING,
}

data class Row(val text: String, val kind: RowKind)

data class CellReading(val rat: String, val cellId: String, val signalDbm: Int?, val operator: String?)
data class WifiReading(val networks: Int, val busiestChannel: Int?)
data class GnssReading(val used: Int, val visible: Int, val accuracyM: Float?)

enum class ShizukuState(val label: String) {
    NOT_INSTALLED("not installed"),
    NOT_RUNNING("not running"),
    NO_PERMISSION("running, needs permission"),
    READY("ready"),
}

/**
 * One poll of everything the console can read without root. Every field is nullable:
 * null means "no value", never zero. Built on the phone by the app's Readouts class.
 */
data class Snapshot(
    val locationGranted: Boolean = false,
    val cell: CellReading? = null,
    val wifi: WifiReading? = null,
    val gnss: GnssReading? = null,
    val trafficKBps: Double? = null,
    val vpnActive: Boolean? = null,
    val privateDns: String? = null,
    val frozenConsoleApps: Int? = null,
    val installedConsoleApps: Int? = null,
    val totalConsoleApps: Int = Apps.ALL.size,
    val shizuku: ShizukuState? = null,
    val thermalStatus: String? = null,
    val batteryTempC: Double? = null,
    val batteryPct: Int? = null,
    val topCoreMHz: Int? = null,
    val sensorCount: Int? = null,
    val storageFreeGb: Double? = null,
)

private fun fmt1(v: Double) = String.format(Locale.US, "%.1f", v)

/** Turns a snapshot into the rows each tile shows. Pure, so it is unit tested. */
object TileRows {
    fun rowsFor(tile: TileDef, s: Snapshot): List<Row> {
        val ph = tile.placeholderRows
        fun placeholder(i: Int) = Row(ph[i] + "  (in ${tile.apps.first().name})", RowKind.PLACEHOLDER)
        val needLoc = !s.locationGranted
        return when (tile.id) {
            "towers" -> when {
                needLoc -> listOf(Row("Serving cell: needs location permission", RowKind.NEEDS_PERMISSION))
                s.cell == null -> listOf(Row("Serving cell: waiting for the modem", RowKind.WAITING))
                else -> listOf(
                    Row("Serving cell: ${s.cell.rat} ${s.cell.cellId}", RowKind.LIVE),
                    Row("Signal: " + (s.cell.signalDbm?.let { "$it dBm" } ?: "unknown") +
                        (s.cell.operator?.let { ", $it" } ?: ""), RowKind.LIVE),
                )
            }
            "wifi" -> when {
                needLoc -> listOf(Row("Wi-Fi scan: needs location permission", RowKind.NEEDS_PERMISSION))
                s.wifi == null -> listOf(Row("Wi-Fi scan: waiting for results", RowKind.WAITING))
                else -> listOf(
                    Row("Networks seen: ${s.wifi.networks}", RowKind.LIVE),
                    Row("Busiest channel: " + (s.wifi.busiestChannel?.toString() ?: "none"), RowKind.LIVE),
                )
            }
            "gps" -> when {
                needLoc -> listOf(Row("GPS: needs location permission", RowKind.NEEDS_PERMISSION))
                s.gnss == null -> listOf(Row("GPS: searching for satellites", RowKind.WAITING))
                else -> listOf(
                    Row("Satellites used: ${s.gnss.used} of ${s.gnss.visible}", RowKind.LIVE),
                    Row("Accuracy: " + (s.gnss.accuracyM?.let { "${it.toInt()} m" } ?: "no fix yet"), RowKind.LIVE),
                )
            }
            "traffic" -> listOf(
                s.trafficKBps?.let { Row("Rate: ${fmt1(it)} KB/s (whole phone)", RowKind.LIVE) }
                    ?: Row("Rate: measuring", RowKind.WAITING),
                placeholder(0),
            )
            "firewall" -> listOf(
                s.vpnActive?.let { Row("VPN firewall: " + if (it) "on" else "off", RowKind.LIVE) }
                    ?: Row("VPN firewall: checking", RowKind.WAITING),
                Row("Private DNS: " + (s.privateDns ?: "off"), RowKind.LIVE),
                placeholder(0),
            )
            "trackers" -> listOf(placeholder(0), placeholder(1))
            "frozen" -> listOf(
                s.frozenConsoleApps?.let { Row("Frozen console apps: $it", RowKind.LIVE) }
                    ?: Row("Frozen console apps: checking", RowKind.WAITING),
                placeholder(1),
            )
            "perms" -> listOf(placeholder(0), placeholder(1))
            "shizuku" -> listOf(
                Row("Service: " + (s.shizuku?.label ?: "checking"),
                    if (s.shizuku == null) RowKind.WAITING else RowKind.LIVE),
                placeholder(1),
            )
            "cpu" -> listOf(
                Row("Thermal: " + (s.thermalStatus ?: "unknown"), if (s.thermalStatus == null) RowKind.WAITING else RowKind.LIVE),
                s.batteryTempC?.let { Row("Battery temp: ${fmt1(it)} C", RowKind.LIVE) }
                    ?: Row("Battery temp: reading", RowKind.WAITING),
                s.topCoreMHz?.let { Row("Fastest core: $it MHz", RowKind.LIVE) }
                    ?: Row("Fastest core: not readable", RowKind.WAITING),
            )
            "sensors" -> listOf(
                s.sensorCount?.let { Row("Sensors on device: $it", RowKind.LIVE) }
                    ?: Row("Sensors: counting", RowKind.WAITING),
                placeholder(1),
            )
            "privacy" -> listOf(
                s.installedConsoleApps?.let { Row("Console apps installed: $it of ${s.totalConsoleApps}", RowKind.LIVE) }
                    ?: Row("Console apps installed: checking", RowKind.WAITING),
                placeholder(1),
            )
            else -> ph.indices.map { placeholder(it) }
        }
    }
}

/** The four lines of the cover-screen glance. */
object Glance {
    fun radio(s: Snapshot): String = when {
        !s.locationGranted -> "Needs location permission"
        s.cell == null -> "Waiting for the modem"
        else -> "Cell ${s.cell.cellId}, " + (s.cell.signalDbm?.let { "$it dBm" } ?: "signal unknown")
    }

    fun network(s: Snapshot): String =
        "Firewall " + when (s.vpnActive) { true -> "on"; false -> "off"; null -> "checking" } +
            (s.trafficKBps?.let { ", ${fmt1(it)} KB/s" } ?: "")

    fun control(s: Snapshot): String =
        "Shizuku " + (s.shizuku?.label ?: "checking") + (s.frozenConsoleApps?.let { ", $it frozen" } ?: "")
}
