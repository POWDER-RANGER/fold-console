package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TileRowsTest {
    private fun rows(id: String, s: Snapshot) = TileRows.rowsFor(TileCatalog[id]!!, s)

    @Test fun everyTileProducesRowsForAnEmptySnapshot() {
        TileCatalog.ALL.forEach { assertTrue(TileRows.rowsFor(it, Snapshot()).isNotEmpty(), it.id) }
    }

    @Test fun radioTilesAskForPermissionFirst() {
        listOf("towers", "wifi", "gps").forEach {
            assertEquals(RowKind.NEEDS_PERMISSION, rows(it, Snapshot(locationGranted = false)).single().kind, it)
        }
    }

    @Test fun liveCellReading() {
        val r = rows("towers", Snapshot(locationGranted = true, cell = CellReading("LTE", "123456", -97, "Carrier")))
        assertEquals("Serving cell: LTE 123456", r[0].text)
        assertEquals("Signal: -97 dBm, Carrier", r[1].text)
        assertTrue(r.all { it.kind == RowKind.LIVE })
    }

    @Test fun gpsShowsUsedOfVisible() {
        val r = rows("gps", Snapshot(locationGranted = true, gnss = GnssReading(9, 31, 4.6f)))
        assertEquals("Satellites used: 9 of 31", r[0].text)
        assertEquals("Accuracy: 4 m", r[1].text)
    }

    @Test fun appOnlyDataIsMarkedPlaceholderAndNamesTheApp() {
        val r = rows("trackers", Snapshot())
        assertTrue(r.all { it.kind == RowKind.PLACEHOLDER })
        assertTrue(r[0].text.contains("TrackerControl"))
    }

    @Test fun trafficAndFirewallMixLiveAndPlaceholder() {
        val t = rows("traffic", Snapshot(trafficKBps = 12.34))
        assertEquals("Rate: 12.3 KB/s (whole phone)", t[0].text)
        assertEquals(RowKind.PLACEHOLDER, t[1].kind)
        val f = rows("firewall", Snapshot(vpnActive = true, privateDns = "dns.example"))
        assertEquals("VPN firewall: on", f[0].text)
        assertEquals("Private DNS: dns.example", f[1].text)
    }

    @Test fun glanceLines() {
        val s = Snapshot(locationGranted = true, cell = CellReading("NR", "77", -88, null), vpnActive = false,
            shizuku = ShizukuState.READY, frozenConsoleApps = 2)
        assertEquals("Cell 77, -88 dBm", Glance.radio(s))
        assertEquals("Firewall off", Glance.network(s))
        assertEquals("Shizuku ready, 2 frozen", Glance.control(s))
    }
}
