package dev.powderranger.foldconsole.core

/** Wi-Fi frequency to channel math, kept here so it is unit tested. */
object WifiChannels {
    fun fromFrequency(mhz: Int): Int? = when (mhz) {
        2484 -> 14
        in 2412..2472 -> (mhz - 2407) / 5
        in 5160..5885 -> (mhz - 5000) / 5
        in 5955..7115 -> (mhz - 5950) / 5
        else -> null
    }

    /** Channel with the most networks on it. Ties go to the lower channel. Null when nothing maps. */
    fun busiest(frequencies: List<Int>): Int? =
        frequencies.mapNotNull { fromFrequency(it) }
            .groupingBy { it }.eachCount()
            .entries.sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
            .firstOrNull()?.key
}
