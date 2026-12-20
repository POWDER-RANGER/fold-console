package dev.powderranger.foldconsole

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.powderranger.foldconsole.core.AppRef
import dev.powderranger.foldconsole.core.Category
import dev.powderranger.foldconsole.core.ConsoleState
import dev.powderranger.foldconsole.core.Skins
import dev.powderranger.foldconsole.core.Snapshot
import dev.powderranger.foldconsole.core.TileDef
import dev.powderranger.foldconsole.core.TimelineEvent
import dev.powderranger.foldconsole.core.TimelineRecorder
import dev.powderranger.foldconsole.data.AppStatus
import dev.powderranger.foldconsole.data.PollResult
import dev.powderranger.foldconsole.data.Prefs

/** Holds screen state for Compose. All mutation happens on the main thread. */
class ConsoleController(private val prefs: Prefs) {
    var state by mutableStateOf(prefs.load())
        private set
    var snapshot by mutableStateOf(Snapshot())
        private set
    var apps by mutableStateOf<Map<String, AppStatus>>(emptyMap())
        private set
    var timeline by mutableStateOf<List<TimelineEvent>>(emptyList())
        private set

    private val recorder = TimelineRecorder()

    private fun update(s: ConsoleState) {
        state = s
        prefs.save(s)
    }

    fun pickPreset(id: String) = update(state.withPreset(id))
    fun pickTab(name: String) = update(state.withTab(name))
    fun toggleCustom(tileId: String) = update(state.toggleCustom(tileId))

    fun cycleSkin() {
        val all = Skins.ALL
        val next = all[(all.indexOfFirst { it.id == state.skinId } + 1).mod(all.size)]
        update(state.copy(skinId = next.id))
    }

    fun onPoll(result: PollResult) {
        snapshot = result.snapshot
        apps = result.apps
        recorder.observe(result.snapshot, System.currentTimeMillis())
        timeline = recorder.events()
    }

    fun log(category: Category, text: String) {
        recorder.record(System.currentTimeMillis(), category, text)
        timeline = recorder.events()
    }

    /** The app a tile's Open and Stop act on: the first one installed, else the first listed. */
    fun targetApp(tile: TileDef): AppRef =
        tile.apps.firstOrNull { apps[it.packageId] != null && apps[it.packageId] != AppStatus.NOT_INSTALLED }
            ?: tile.apps.first()

    fun statusOf(app: AppRef): AppStatus = apps[app.packageId] ?: AppStatus.NOT_INSTALLED
}
