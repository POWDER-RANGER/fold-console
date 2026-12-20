package dev.powderranger.foldconsole.core

data class TimelineEvent(val atMillis: Long, val category: Category, val text: String)

/**
 * The shared timeline: one list of events from every tile, newest first.
 * [observe] compares each new snapshot with the last one and records only changes,
 * so a steady phone produces a quiet timeline.
 */
class TimelineRecorder(private val capacity: Int = 200) {
    private val events = ArrayDeque<TimelineEvent>()
    private var last: Snapshot? = null

    /** Newest first. */
    fun events(): List<TimelineEvent> = events.toList()

    fun record(atMillis: Long, category: Category, text: String) {
        events.addFirst(TimelineEvent(atMillis, category, text))
        while (events.size > capacity) events.removeLast()
    }

    fun observe(now: Snapshot, atMillis: Long) {
        val prev = last
        last = now
        if (prev == null) {
            record(atMillis, Category.DEVICE, "Console started")
            return
        }
        val cell = now.cell
        if (cell != null && cell.cellId != prev.cell?.cellId) {
            record(atMillis, Category.RADIO, "Serving cell changed to ${cell.rat} ${cell.cellId}")
        }
        val hadFix = (prev.gnss?.used ?: 0) > 0
        val hasFix = (now.gnss?.used ?: 0) > 0
        if (hasFix && !hadFix) record(atMillis, Category.RADIO, "GPS fix acquired, ${now.gnss!!.used} satellites")
        if (!hasFix && hadFix) record(atMillis, Category.RADIO, "GPS fix lost")

        if (now.vpnActive != null && prev.vpnActive != null && now.vpnActive != prev.vpnActive) {
            record(atMillis, Category.NETWORK, "VPN firewall turned " + if (now.vpnActive) "on" else "off")
        }
        if (now.privateDns != prev.privateDns && prev.trafficKBps != null) {
            record(atMillis, Category.NETWORK, "Private DNS now " + (now.privateDns ?: "off"))
        }
        val rate = now.trafficKBps
        val prevRate = prev.trafficKBps ?: 0.0
        if (rate != null && rate >= SPIKE_KBPS && prevRate < SPIKE_KBPS) {
            record(atMillis, Category.NETWORK, "Traffic spike, ${rate.toInt()} KB/s")
        }
        if (now.shizuku != null && prev.shizuku != null && now.shizuku != prev.shizuku) {
            record(atMillis, Category.CONTROL, "Shizuku ${now.shizuku.label}")
        }
        if (now.frozenConsoleApps != null && prev.frozenConsoleApps != null && now.frozenConsoleApps != prev.frozenConsoleApps) {
            record(atMillis, Category.CONTROL, "Frozen console apps: ${now.frozenConsoleApps}")
        }
        if (now.thermalStatus != null && prev.thermalStatus != null && now.thermalStatus != prev.thermalStatus) {
            record(atMillis, Category.DEVICE, "Thermal status ${now.thermalStatus}")
        }
        val temp = now.batteryTempC
        val prevTemp = prev.batteryTempC
        if (temp != null && prevTemp != null && temp >= HOT_C && prevTemp < HOT_C) {
            record(atMillis, Category.DEVICE, "Battery hot, ${temp.toInt()} C")
        }
    }

    companion object {
        const val SPIKE_KBPS = 500.0
        const val HOT_C = 40.0
    }
}
