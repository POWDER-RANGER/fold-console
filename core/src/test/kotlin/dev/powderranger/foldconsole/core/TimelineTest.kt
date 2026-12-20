package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals

class TimelineTest {
    @Test fun firstSnapshotLogsStartOnly() {
        val t = TimelineRecorder()
        t.observe(Snapshot(), 1)
        assertEquals(listOf("Console started"), t.events().map { it.text })
    }

    @Test fun steadyPhoneStaysQuiet() {
        val t = TimelineRecorder()
        val s = Snapshot(locationGranted = true, cell = CellReading("LTE", "1", -90, null), vpnActive = true, trafficKBps = 3.0)
        repeat(10) { t.observe(s, it.toLong()) }
        assertEquals(1, t.events().size)
    }

    @Test fun changesAreRecordedNewestFirst() {
        val t = TimelineRecorder()
        val base = Snapshot(locationGranted = true, cell = CellReading("LTE", "1", -90, null), vpnActive = false,
            trafficKBps = 1.0, shizuku = ShizukuState.NOT_RUNNING, thermalStatus = "none", batteryTempC = 30.0)
        t.observe(base, 1)
        t.observe(base.copy(cell = CellReading("LTE", "2", -80, null)), 2)
        t.observe(base.copy(cell = CellReading("LTE", "2", -80, null), vpnActive = true), 3)
        t.observe(base.copy(cell = CellReading("LTE", "2", -80, null), vpnActive = true, trafficKBps = 900.0,
            shizuku = ShizukuState.READY, thermalStatus = "moderate", batteryTempC = 41.0, gnss = GnssReading(6, 20, 5f)), 4)
        val texts = t.events().map { it.text }
        assertEquals("Console started", texts.last())
        assertEquals("Serving cell changed to LTE 2", texts[texts.size - 2])
        assertEquals("VPN firewall turned on", texts[texts.size - 3])
        val last = t.events().filter { it.atMillis == 4L }.map { it.text }.toSet()
        assertEquals(setOf("GPS fix acquired, 6 satellites", "Traffic spike, 900 KB/s", "Shizuku ready",
            "Thermal status moderate", "Battery hot, 41 C"), last)
    }

    @Test fun spikeOnlyLogsOnRisingEdge() {
        val t = TimelineRecorder()
        t.observe(Snapshot(trafficKBps = 1.0), 1)
        t.observe(Snapshot(trafficKBps = 600.0), 2)
        t.observe(Snapshot(trafficKBps = 700.0), 3)
        assertEquals(1, t.events().count { it.text.startsWith("Traffic spike") })
    }

    @Test fun capacityIsEnforced() {
        val t = TimelineRecorder(capacity = 5)
        repeat(20) { t.record(it.toLong(), Category.CONTROL, "e$it") }
        assertEquals(listOf("e19", "e18", "e17", "e16", "e15"), t.events().map { it.text })
    }
}
