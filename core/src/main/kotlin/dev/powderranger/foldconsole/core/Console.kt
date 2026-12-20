package dev.powderranger.foldconsole.core

/** A named layout. [tileIds] is null for Custom, whose tiles come from the user's picks. */
data class Preset(val id: String, val name: String, val tileIds: List<String>?) {
    val isCustom: Boolean get() = tileIds == null
}

object Presets {
    val RECON = Preset("recon", "Recon", listOf("towers", "wifi", "gps", "traffic"))
    val LOCKDOWN = Preset("lockdown", "Lockdown", listOf("firewall", "trackers", "frozen", "perms"))
    val FIELD = Preset("field", "Field", listOf("gps", "sensors", "cpu", "towers"))
    val CUSTOM = Preset("custom", "Custom", null)

    val ALL: List<Preset> = listOf(RECON, LOCKDOWN, FIELD, CUSTOM)
    val DEFAULT_CUSTOM: List<String> = listOf("towers", "firewall", "gps", "cpu")

    fun byId(id: String?): Preset = ALL.firstOrNull { it.id == id } ?: RECON
}

/** A tab filters the current layout by category. [category] null means All. */
data class Tab(val name: String, val category: Category?) {
    companion object {
        val ALL_TAB = Tab("All", null)
        val ALL: List<Tab> = listOf(ALL_TAB) + Category.entries.map { Tab(it.label, it) }
        fun byName(name: String?): Tab = ALL.firstOrNull { it.name == name } ?: ALL_TAB
    }
}

/** Everything the user chose that survives a restart. */
data class ConsoleState(
    val presetId: String = Presets.RECON.id,
    val tabName: String = Tab.ALL_TAB.name,
    val customIds: List<String> = Presets.DEFAULT_CUSTOM,
    val skinId: String = Skins.DEFAULT.id,
) {
    val preset: Preset get() = Presets.byId(presetId)
    val tab: Tab get() = Tab.byName(tabName)

    /** Tile IDs in the active layout, in catalog order for presets and pick order for Custom. */
    val layoutIds: List<String>
        get() = preset.tileIds ?: customIds.filter { TileCatalog[it] != null }

    /** Tiles to draw: the active layout filtered by the active tab. */
    fun visibleTiles(): List<TileDef> {
        val cat = tab.category
        return layoutIds.mapNotNull { TileCatalog[it] }.filter { cat == null || it.category == cat }
    }

    fun withPreset(id: String) = copy(presetId = Presets.byId(id).id)
    fun withTab(name: String) = copy(tabName = Tab.byName(name).name)

    /** Adds the tile to Custom if absent, removes it if present. Unknown IDs are ignored. */
    fun toggleCustom(tileId: String): ConsoleState {
        if (TileCatalog[tileId] == null) return this
        return copy(customIds = if (tileId in customIds) customIds - tileId else customIds + tileId)
    }
}

/** Plain-text encoding for the Custom pick list, safe for SharedPreferences. */
object CustomSelectionCodec {
    fun encode(ids: List<String>): String = ids.joinToString(",")

    /** Drops unknown and duplicate IDs so an old or hand-edited value cannot break the layout. */
    fun decode(raw: String?): List<String> {
        if (raw == null) return Presets.DEFAULT_CUSTOM
        if (raw.isBlank()) return emptyList()
        return raw.split(',').map { it.trim() }.filter { TileCatalog[it] != null }.distinct()
    }
}
