package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConsoleStateTest {
    private fun ids(s: ConsoleState) = s.visibleTiles().map { it.id }

    @Test fun presetsMatchTheMockup() {
        val s = ConsoleState()
        assertEquals(listOf("towers", "wifi", "gps", "traffic"), ids(s.withPreset("recon")))
        assertEquals(listOf("firewall", "trackers", "frozen", "perms"), ids(s.withPreset("lockdown")))
        assertEquals(listOf("gps", "sensors", "cpu", "towers"), ids(s.withPreset("field")))
        assertEquals(Presets.DEFAULT_CUSTOM, ids(s.withPreset("custom")))
    }

    @Test fun presetsOnlyReferenceKnownTiles() {
        Presets.ALL.forEach { p -> p.tileIds?.forEach { assertTrue(TileCatalog[it] != null, "${p.id}:$it") } }
    }

    @Test fun tabFiltersByCategory() {
        val s = ConsoleState().withPreset("recon").withTab("Radio")
        assertEquals(listOf("towers", "wifi", "gps"), ids(s))
        assertEquals(listOf("traffic"), ids(s.withTab("Network")))
        assertTrue(ids(s.withTab("Control")).isEmpty())
    }

    @Test fun unknownPresetAndTabFallBack() {
        val s = ConsoleState().withPreset("nope").withTab("nope")
        assertEquals("recon", s.presetId)
        assertEquals("All", s.tabName)
    }

    @Test fun customToggleAddsRemovesAndIgnoresUnknown() {
        var s = ConsoleState(customIds = emptyList()).withPreset("custom")
        s = s.toggleCustom("cpu").toggleCustom("wifi").toggleCustom("bogus")
        assertEquals(listOf("cpu", "wifi"), ids(s))
        s = s.toggleCustom("cpu")
        assertEquals(listOf("wifi"), ids(s))
    }

    @Test fun customCanHoldAllTwelve() {
        var s = ConsoleState(customIds = emptyList()).withPreset("custom")
        TileCatalog.ids.forEach { s = s.toggleCustom(it) }
        assertEquals(12, s.visibleTiles().size)
    }

    @Test fun codecRoundTripsAndCleans() {
        assertEquals(listOf("cpu", "gps"), CustomSelectionCodec.decode(CustomSelectionCodec.encode(listOf("cpu", "gps"))))
        assertEquals(listOf("cpu", "gps"), CustomSelectionCodec.decode(" cpu,gps,cpu,old_tile,"))
        assertEquals(emptyList(), CustomSelectionCodec.decode(""))
        assertEquals(Presets.DEFAULT_CUSTOM, CustomSelectionCodec.decode(null))
    }
}
