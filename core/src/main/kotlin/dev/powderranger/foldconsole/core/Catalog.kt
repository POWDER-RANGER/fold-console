package dev.powderranger.foldconsole.core

/** The four job groups that tiles are filed under. Tabs are "All" plus these. */
enum class Category(val label: String) {
    NETWORK("Network"),
    RADIO("Radio"),
    CONTROL("Control"),
    DEVICE("Device"),
}

/** An installed F-Droid app the console can open or stop. */
data class AppRef(val name: String, val packageId: String)

/** One tile on the console: what it shows and which apps back it. */
data class TileDef(
    val id: String,
    val title: String,
    val category: Category,
    /** Apps that own the full view, in preference order. "Open" launches the first one installed. */
    val apps: List<AppRef>,
    /** Rows shown until a live reading exists, or forever when no public API can supply one. */
    val placeholderRows: List<String>,
) {
    val sourceLabel: String get() = apps.joinToString(", ") { it.name }
}

/** Every app the console knows about. Package IDs are the F-Droid builds. */
object Apps {
    val APP_MANAGER = AppRef("App Manager", "io.github.muntashirakon.AppManager")
    val TERMUX = AppRef("Termux", "com.termux")
    val TERMUX_API = AppRef("Termux:API", "com.termux.api")
    val HAIL = AppRef("Hail", "com.aistra.hail")
    val SHELTER = AppRef("Shelter", "net.typeblog.shelter")
    val ACTIVITY_LAUNCHER = AppRef("Activity Launcher", "de.szalkowski.activitylauncher")
    val PCAPDROID = AppRef("PCAPdroid", "com.emanuelef.remote_capture")
    val RETHINK = AppRef("RethinkDNS", "com.celzero.bravedns")
    val NETGUARD = AppRef("NetGuard", "eu.faircode.netguard")
    val WIFI_ANALYZER = AppRef("WiFiAnalyzer", "com.vrem.wifianalyzer")
    val NETWORK_SURVEY = AppRef("Network Survey", "com.craxiom.networksurvey")
    val TOWER_COLLECTOR = AppRef("Tower Collector", "info.zamojski.soft.towercollector")
    val TRACKER_CONTROL = AppRef("TrackerControl", "net.kollnig.missioncontrol.fdroid")
    val CPU_INFO = AppRef("CPU Info", "com.kgurgul.cpuinfo")
    val GPSTEST = AppRef("GPSTest", "com.android.gpstest.osmdroid")
    val PHYPHOX = AppRef("phyphox", "de.rwth_aachen.phyphox")
    val EXODUS = AppRef("Exodus", "org.eu.exodus_privacy.exodusprivacy")
    val SHIZUKU = AppRef("Shizuku", "moe.shizuku.privileged.api")

    val ALL: List<AppRef> = listOf(
        APP_MANAGER, TERMUX, TERMUX_API, HAIL, SHELTER, ACTIVITY_LAUNCHER, PCAPDROID, RETHINK,
        NETGUARD, WIFI_ANALYZER, NETWORK_SURVEY, TOWER_COLLECTOR, TRACKER_CONTROL, CPU_INFO,
        GPSTEST, PHYPHOX, EXODUS, SHIZUKU,
    )
}

/** The twelve tiles from the Fold Console mockup. Order here is display order. */
object TileCatalog {
    val ALL: List<TileDef> = listOf(
        TileDef("towers", "Cell towers", Category.RADIO, listOf(Apps.NETWORK_SURVEY, Apps.TOWER_COLLECTOR),
            listOf("Serving cell: [ID]", "Signal: [RSRP] dBm")),
        TileDef("wifi", "Wi-Fi scan", Category.RADIO, listOf(Apps.WIFI_ANALYZER),
            listOf("Networks seen: [n]", "Busiest channel: [ch]")),
        TileDef("gps", "GPS fix", Category.RADIO, listOf(Apps.GPSTEST),
            listOf("Satellites used: [n]", "Accuracy: [m]")),
        TileDef("traffic", "Live traffic", Category.NETWORK, listOf(Apps.PCAPDROID),
            listOf("Top talker: [app]", "Rate: [KB/s]")),
        TileDef("firewall", "Firewall and DNS", Category.NETWORK, listOf(Apps.RETHINK, Apps.NETGUARD),
            listOf("Blocked today: [n]", "DNS: [resolver]")),
        TileDef("trackers", "Trackers", Category.NETWORK, listOf(Apps.TRACKER_CONTROL),
            listOf("Trackers blocked: [n]", "Worst app: [app]")),
        TileDef("frozen", "Frozen apps", Category.CONTROL, listOf(Apps.HAIL),
            listOf("Frozen: [n]", "Last frozen: [app]")),
        TileDef("perms", "App permissions", Category.CONTROL, listOf(Apps.APP_MANAGER),
            listOf("Risky grants: [n]", "Last change: [app]")),
        TileDef("shizuku", "Shizuku", Category.CONTROL, listOf(Apps.SHIZUKU, Apps.TERMUX),
            listOf("Service: [running]", "ADB: [paired]")),
        TileDef("cpu", "CPU and heat", Category.DEVICE, listOf(Apps.CPU_INFO),
            listOf("Load: [%]", "Temp: [C]")),
        TileDef("sensors", "Sensors", Category.DEVICE, listOf(Apps.PHYPHOX),
            listOf("Active sensor: [name]", "Reading: [value]")),
        TileDef("privacy", "App audit", Category.DEVICE, listOf(Apps.EXODUS),
            listOf("Apps scanned: [n]", "Most trackers: [app]")),
    )

    private val byId = ALL.associateBy { it.id }

    operator fun get(id: String): TileDef? = byId[id]
    val ids: List<String> get() = ALL.map { it.id }
}
