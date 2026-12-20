package dev.powderranger.foldconsole.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.powderranger.foldconsole.ConsoleController
import dev.powderranger.foldconsole.core.AppRef
import dev.powderranger.foldconsole.core.Category
import dev.powderranger.foldconsole.core.Glance
import dev.powderranger.foldconsole.core.Presets
import dev.powderranger.foldconsole.core.Row as ReadoutRow
import dev.powderranger.foldconsole.core.RowKind
import dev.powderranger.foldconsole.core.ShizukuState
import dev.powderranger.foldconsole.core.Tab
import dev.powderranger.foldconsole.core.TileCatalog
import dev.powderranger.foldconsole.core.TileDef
import dev.powderranger.foldconsole.core.TileRows
import dev.powderranger.foldconsole.core.TimelineEvent
import dev.powderranger.foldconsole.data.AppStatus
import dev.powderranger.foldconsole.data.ShizukuBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** What the screen can ask the Activity to do. */
interface ConsoleActions {
    fun open(app: AppRef)
    fun shizuku(action: ShizukuBridge.Action, app: AppRef)
    fun requestLocation()
    fun requestShizuku()
}

/** Inner screen (600dp and wider) gets the two-pane console; the cover screen gets the glance. */
@Composable
fun ConsoleRoot(c: ConsoleController, actions: ConsoleActions) {
    BoxWithConstraints(Modifier.fillMaxSize().background(S.bg).safeDrawingPadding()) {
        var fullOnCover by rememberSaveable { mutableStateOf(false) }
        when {
            maxWidth >= 600.dp -> FullConsole(c, actions, twoPane = true)
            fullOnCover -> Column {
                TextButton(onClick = { fullOnCover = false }) { Text("Back to glance", color = S.accent) }
                FullConsole(c, actions, twoPane = false)
            }
            else -> CoverGlance(c, onFull = { fullOnCover = true })
        }
    }
}

@Composable
private fun Pill(label: String, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        Modifier
            .heightIn(min = 40.dp)
            .background(if (on) S.accentContainer else S.surface, shape)
            .border(S.borderW, if (on) S.accent else S.border, shape)
            .semantics { role = Role.Button; selected = on }
            .pressable(onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (on) S.text else S.text2, fontSize = S.bodySp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(c: ConsoleController) {
    val st = c.state
    Column(Modifier.fillMaxWidth().padding(horizontal = S.pad + 12.dp, vertical = S.pad)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Fold Console", color = S.text, fontSize = S.titleSp, fontWeight = FontWeight.SemiBold)
                Text("Layout: ${st.preset.name}", color = S.text2, fontSize = S.labelSp)
            }
            TextButton(onClick = c::cycleSkin) { Text("Skin: ${S.skin.name}", color = S.accent, fontSize = S.labelSp) }
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Presets.ALL.forEach { p -> Pill(p.name, st.presetId == p.id) { c.pickPreset(p.id) } }
        }
    }
    Divider()
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = S.pad + 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Tab.ALL.forEach { t ->
            val on = st.tabName == t.name
            Column(
                Modifier
                    .heightIn(min = 40.dp)
                    .semantics { role = Role.Tab; selected = on }
                    .pressable { c.pickTab(t.name) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(t.name, color = if (on) S.text else S.text2, fontSize = S.bodySp)
                Spacer(Modifier.height(4.dp))
                Box(Modifier.width(28.dp).height(2.dp).background(if (on) S.accent else Color.Transparent))
            }
        }
    }
    Divider()
}

@Composable
private fun Divider() = Box(Modifier.fillMaxWidth().height(S.borderW).background(S.border))

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullConsole(c: ConsoleController, actions: ConsoleActions, twoPane: Boolean) {
    val st = c.state
    val tiles = st.visibleTiles()
    Column(Modifier.fillMaxSize()) {
        Header(c)
        Row(Modifier.weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (twoPane) 2 else 1),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(S.pad + 8.dp),
                horizontalArrangement = Arrangement.spacedBy(S.gap),
                verticalArrangement = Arrangement.spacedBy(S.gap),
            ) {
                if (!c.snapshot.locationGranted) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Banner("Cell, Wi-Fi and GPS tiles need location permission. Nothing leaves the phone.",
                            "Allow location", actions::requestLocation)
                    }
                }
                if (st.preset.isCustom) {
                    item(span = { GridItemSpan(maxLineSpan) }) { CustomPicker(c) }
                }
                items(tiles, key = { it.id }) { TileCard(it, c, actions) }
                if (tiles.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("No tiles for this tab in this layout. Pick All, or switch layouts.",
                            color = S.text2, fontSize = S.bodySp)
                    }
                }
                if (!twoPane) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column { TimelinePane(c.timeline, Modifier.fillMaxWidth().heightIn(max = 480.dp)) }
                    }
                }
            }
            if (twoPane) {
                Box(Modifier.width(S.borderW).fillMaxHeight().background(S.border))
                TimelinePane(c.timeline, Modifier.width(320.dp).fillMaxHeight().padding(S.pad + 8.dp))
            }
        }
    }
}

@Composable
private fun Banner(text: String, button: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(S.raised, RoundedCornerShape(S.corner))
            .border(S.borderW, S.warn, RoundedCornerShape(S.corner)).padding(S.pad),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = S.text, fontSize = S.bodySp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        ConsoleButton(button, S.text, onClick = onClick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomPicker(c: ConsoleController) {
    Column(
        Modifier.fillMaxWidth().background(S.surface, RoundedCornerShape(S.corner))
            .border(S.borderW, S.border, RoundedCornerShape(S.corner)).padding(S.pad),
    ) {
        Text("Custom: pick the tiles you want. Mix any of them.", color = S.text2, fontSize = S.labelSp)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TileCatalog.ALL.forEach { t -> Pill(t.title, t.id in c.state.customIds) { c.toggleCustom(t.id) } }
        }
    }
}

@Composable
private fun ConsoleButton(label: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(S.buttonCorner),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = S.raised, contentColor = color,
            disabledContainerColor = S.surface, disabledContentColor = S.text2),
        border = androidx.compose.foundation.BorderStroke(S.borderW, S.border),
        modifier = Modifier.heightIn(min = 40.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) { Text(label, fontSize = S.bodySp) }
}

@Composable
private fun TileCard(tile: TileDef, c: ConsoleController, actions: ConsoleActions) {
    val target = c.targetApp(tile)
    val status = c.statusOf(target)
    val rows = TileRows.rowsFor(tile, c.snapshot)
    val shape = RoundedCornerShape(S.corner)
    Column(
        Modifier.fillMaxWidth().background(S.surface, shape).border(S.borderW, S.border, shape).padding(S.pad),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tile.title, color = S.text, fontSize = S.headingSp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(tile.category.label.uppercase(), color = S.cat(tile.category), fontSize = S.labelSp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { rows.forEach { ReadoutLine(it) } }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                when (status) {
                    AppStatus.NOT_INSTALLED -> "${target.name}: not installed"
                    AppStatus.FROZEN -> "via ${target.name} (frozen)"
                    AppStatus.INSTALLED -> "via ${tile.sourceLabel}"
                },
                color = if (status == AppStatus.NOT_INSTALLED) S.warn else S.text2,
                fontSize = S.labelSp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            ConsoleButton("Open", S.text, enabled = status == AppStatus.INSTALLED) { actions.open(target) }
            Spacer(Modifier.width(6.dp))
            if (tile.id == "shizuku") {
                if (c.snapshot.shizuku == ShizukuState.NO_PERMISSION) ConsoleButton("Grant", S.warn) { actions.requestShizuku() }
            } else {
                StopMenu(target, status, c.snapshot.shizuku == ShizukuState.READY, actions)
            }
        }
    }
}

@Composable
private fun StopMenu(app: AppRef, status: AppStatus, shizukuReady: Boolean, actions: ConsoleActions) {
    var open by remember { mutableStateOf(false) }
    Box {
        ConsoleButton("Stop", S.warn, enabled = status != AppStatus.NOT_INSTALLED) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (!shizukuReady) {
                DropdownMenuItem(text = { Text("Needs Shizuku: start it, then grant Fold Console") }, onClick = { open = false }, enabled = false)
            }
            ShizukuBridge.Action.entries.forEach { a ->
                val applies = when (a) {
                    ShizukuBridge.Action.FORCE_STOP -> status == AppStatus.INSTALLED
                    ShizukuBridge.Action.FREEZE -> status == AppStatus.INSTALLED
                    ShizukuBridge.Action.UNFREEZE -> status == AppStatus.FROZEN
                }
                DropdownMenuItem(
                    text = { Text("${a.label} ${app.name}") },
                    enabled = shizukuReady && applies,
                    onClick = { open = false; actions.shizuku(a, app) },
                )
            }
        }
    }
}

@Composable
private fun ReadoutLine(r: ReadoutRow) {
    val color = when (r.kind) {
        RowKind.LIVE -> S.mono
        RowKind.NEEDS_PERMISSION -> S.warn
        RowKind.PLACEHOLDER, RowKind.WAITING -> S.text2
    }
    Text(
        r.text, color = color, fontSize = S.monoSp, fontFamily = S.readoutFont,
        fontStyle = if (r.kind == RowKind.PLACEHOLDER) FontStyle.Italic else FontStyle.Normal,
    )
}

private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

@Composable
private fun TimelinePane(events: List<TimelineEvent>, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Shared timeline", color = S.text, fontSize = S.headingSp, fontWeight = FontWeight.SemiBold)
        Text("Events from every tile on one line, newest first. Only changes are logged.", color = S.text2, fontSize = S.labelSp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(events.take(100)) { e -> TimelineLine(e) }
        }
    }
}

@Composable
private fun TimelineLine(e: TimelineEvent) {
    Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
        Box(Modifier.width(2.dp).fillMaxHeight().background(S.cat(e.category)))
        Spacer(Modifier.width(10.dp))
        Text("${timeFmt.format(Date(e.atMillis))} ${e.category.label}: ${e.text}",
            color = S.mono, fontSize = S.labelSp, fontFamily = S.readoutFont)
    }
}

@Composable
private fun CoverGlance(c: ConsoleController, onFull: () -> Unit) {
    val s = c.snapshot
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.pad + 6.dp, vertical = S.pad + 12.dp),
        verticalArrangement = Arrangement.spacedBy(S.gap),
    ) {
        Text("Fold Console", color = S.text, fontSize = S.titleSp, fontWeight = FontWeight.SemiBold)
        Text("Quick glance. Open the phone for the full view.", color = S.text2, fontSize = S.labelSp)
        GlanceCard("RADIO", Category.RADIO, Glance.radio(s))
        GlanceCard("NETWORK", Category.NETWORK, Glance.network(s))
        GlanceCard("CONTROL", Category.CONTROL, Glance.control(s))
        val latest = c.timeline.firstOrNull()
        GlanceCard("LATEST EVENT", latest?.category ?: Category.DEVICE,
            latest?.let { "${timeFmt.format(Date(it.atMillis))} ${it.text}" } ?: "No events yet")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { ConsoleButton("Lockdown now", S.warn) { c.pickPreset(Presets.LOCKDOWN.id); onFull() } }
            Box(Modifier.weight(1f)) { ConsoleButton("Start recon", S.text) { c.pickPreset(Presets.RECON.id); onFull() } }
        }
        TextButton(onClick = onFull) { Text("Show all tiles here", color = S.accent) }
    }
}

@Composable
private fun GlanceCard(label: String, cat: Category, value: String) {
    val shape = RoundedCornerShape(S.corner)
    Column(
        Modifier.fillMaxWidth().background(S.surface, shape).border(S.borderW, S.border, shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, color = S.cat(cat), fontSize = S.labelSp)
        Text(value, color = S.text, fontSize = S.bodySp, fontFamily = S.readoutFont)
    }
}
