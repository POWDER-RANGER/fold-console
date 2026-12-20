package dev.powderranger.foldconsole.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogTest {
    @Test fun twelveTilesWithUniqueIds() {
        assertEquals(12, TileCatalog.ALL.size)
        assertEquals(12, TileCatalog.ids.toSet().size)
    }

    @Test fun eighteenAppsWithUniquePackages() {
        assertEquals(18, Apps.ALL.size)
        assertEquals(18, Apps.ALL.map { it.packageId }.toSet().size)
        Apps.ALL.forEach { assertTrue(it.packageId.matches(Regex("[a-zA-Z][\\w]*(\\.[a-zA-Z_][\\w]*)+")), it.packageId) }
    }

    @Test fun everyTileAppIsInTheAppList() {
        val known = Apps.ALL.toSet()
        TileCatalog.ALL.forEach { t ->
            assertTrue(t.apps.isNotEmpty(), t.id)
            t.apps.forEach { assertTrue(it in known, "${t.id} -> ${it.name}") }
        }
    }

    @Test fun everyTileHasTwoPlaceholderRows() {
        TileCatalog.ALL.forEach { assertEquals(2, it.placeholderRows.size, it.id) }
    }

    @Test fun everyCategoryHasTiles() {
        Category.entries.forEach { c -> assertTrue(TileCatalog.ALL.any { it.category == c }, c.name) }
    }
}
