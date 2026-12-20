package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkinTest {
    @Test fun idsAreUniqueAndDefaultIsRegistered() {
        assertEquals(Skins.ALL.size, Skins.ALL.map { it.id }.toSet().size)
        assertTrue(Skins.DEFAULT in Skins.ALL)
        assertEquals(Skins.DEFAULT, Skins.byId("does-not-exist"))
    }

    @Test fun nightMatchesTheMockup() {
        assertEquals(0xFF0E1116, Skins.NIGHT.colors.background)
        assertEquals(0xFF5AA9F2, Skins.NIGHT.colors.accent)
    }

    /** WCAG AA: 4.5:1 for text, 3:1 for accents and category marks. Every skin must pass. */
    @Test fun everySkinIsReadable() {
        Skins.ALL.forEach { skin ->
            val c = skin.colors
            for (bg in listOf(c.background, c.surface, c.surfaceRaised)) {
                check(skin, "textPrimary", c.textPrimary, bg, 4.5)
                check(skin, "textSecondary", c.textSecondary, bg, 4.5)
                check(skin, "textMono", c.textMono, bg, 4.5)
                check(skin, "warn", c.warn, bg, 4.5)
                check(skin, "accent", c.accent, bg, 3.0)
                Category.entries.forEach { check(skin, "category $it", c.forCategory(it), bg, 3.0) }
            }
            check(skin, "textPrimary on accentContainer", c.textPrimary, c.accentContainer, 4.5)
        }
    }

    @Test fun densityKeepsUsableSpacing() {
        Density.entries.forEach { assertTrue(it.paddingDp >= 8f && it.gapDp >= 6f) }
    }

    private fun check(skin: Skin, what: String, fg: Long, bg: Long, min: Double) {
        val r = Contrast.ratio(fg, bg)
        assertTrue(r >= min, "${skin.id}: $what contrast ${"%.2f".format(r)} < $min on ${bg.toString(16)}")
    }

    @Test fun contrastMath() {
        assertEquals(21.0, Contrast.ratio(0xFF000000, 0xFFFFFFFF), 0.01)
        assertEquals(1.0, Contrast.ratio(0xFF777777, 0xFF777777), 0.001)
    }
}
