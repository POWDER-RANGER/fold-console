package dev.powderranger.foldconsole.data

import android.content.Context
import dev.powderranger.foldconsole.core.ConsoleState
import dev.powderranger.foldconsole.core.CustomSelectionCodec
import dev.powderranger.foldconsole.core.Presets
import dev.powderranger.foldconsole.core.Skins
import dev.powderranger.foldconsole.core.Tab

/** Saves the user's layout, tab, Custom picks and skin on the phone only. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("fold_console", Context.MODE_PRIVATE)

    fun load(): ConsoleState = ConsoleState(
        presetId = Presets.byId(sp.getString(KEY_PRESET, null)).id,
        tabName = Tab.byName(sp.getString(KEY_TAB, null)).name,
        customIds = CustomSelectionCodec.decode(sp.getString(KEY_CUSTOM, null)),
        skinId = Skins.byId(sp.getString(KEY_SKIN, null)).id,
    )

    fun save(s: ConsoleState) {
        sp.edit()
            .putString(KEY_PRESET, s.presetId)
            .putString(KEY_TAB, s.tabName)
            .putString(KEY_CUSTOM, CustomSelectionCodec.encode(s.customIds))
            .putString(KEY_SKIN, s.skinId)
            .apply()
    }

    private companion object {
        const val KEY_PRESET = "preset"
        const val KEY_TAB = "tab"
        const val KEY_CUSTOM = "custom"
        const val KEY_SKIN = "skin"
    }
}
