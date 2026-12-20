package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WifiChannelsTest {
    @Test fun bands() {
        assertEquals(1, WifiChannels.fromFrequency(2412))
        assertEquals(6, WifiChannels.fromFrequency(2437))
        assertEquals(14, WifiChannels.fromFrequency(2484))
        assertEquals(36, WifiChannels.fromFrequency(5180))
        assertEquals(149, WifiChannels.fromFrequency(5745))
        assertEquals(1, WifiChannels.fromFrequency(5955))
        assertNull(WifiChannels.fromFrequency(900))
    }

    @Test fun busiestPicksMostCrowdedThenLowest() {
        assertEquals(6, WifiChannels.busiest(listOf(2437, 2437, 2412, 5180)))
        assertEquals(1, WifiChannels.busiest(listOf(2412, 2437)))
        assertNull(WifiChannels.busiest(emptyList()))
    }
}
