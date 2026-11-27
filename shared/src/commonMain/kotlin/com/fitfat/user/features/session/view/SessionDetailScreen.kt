package com.fitfat.user.features.session.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.fitfat.user.features.session.model.*
import com.fitfat.user.features.session.viewmodel.*
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.components.head.rememberHeadCameraState
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SessionDetailScreen(vm: SessionDetailViewModel, wide: Boolean, back: () -> Unit, deleted: () -> Unit,
                                 backLabel: StringResource = Res.string.home, openImpact: (String) -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val state = vm.state
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val header: @Composable () -> Unit = {
            Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                Row(Modifier.align(Alignment.CenterStart).clickable(onClick = back).heightIn(min = 44.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.rotate(180f)) { Glyph(Res.drawable.next, 16, Omni.blue) }
                    Label(stringResource(backLabel), if (wide) 20 else 16, color = Omni.blue)
                }
                Label(stringResource(Res.string.brand), if (wide) 27 else 23, Modifier.align(Alignment.Center),
                    weight = FontWeight.Black, italic = true)
                if (state is DetailState.Ready) IconButton({ confirmDelete = true }, Modifier.align(Alignment.CenterEnd)) {
                    Glyph(Res.drawable.delete_session, 22, Omni.destructive, stringResource(Res.string.delete_session))
                }
            }
        }
        if (state !is DetailState.Ready) header()
        when (state) {
            DetailState.Loading -> Label(stringResource(Res.string.loading), 16)
            DetailState.Missing -> Label(stringResource(Res.string.session_missing), 16)
            DetailState.Error -> {
                Label(stringResource(Res.string.detail_failed), 16)
                TextButton(vm::load) { Text(stringResource(Res.string.retry)) }
            }
            DetailState.Deleted -> LaunchedEffect(Unit) { deleted() }
            is DetailState.Ready -> DetailBody(state.data, wide, header, openImpact)
        }
    }
    if (confirmDelete && state is DetailState.Ready) {
        AlertDialog(onDismissRequest = { if (!vm.deleting) confirmDelete = false },
            title = { Text(stringResource(Res.string.delete_session)) },
            text = { Text(if (vm.deleteFailed) stringResource(Res.string.delete_failed) else
                stringResource(Res.string.delete_prompt, state.data.detail.session.name)) },
            confirmButton = { TextButton(vm::delete, enabled = !vm.deleting) {
                Text(stringResource(Res.string.delete_action), color = Omni.destructive)
            } }, dismissButton = { TextButton({ confirmDelete = false }, enabled = !vm.deleting) {
                Text(stringResource(Res.string.cancel_action))
            } })
    }
}

@Composable
internal fun ColumnScope.DetailBody(data: SessionPresentation, wide: Boolean, header: @Composable () -> Unit, openImpact: (String) -> Unit) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    var groupRange by rememberSaveable { mutableStateOf<IntArray?>(null) }
    val detail = data.detail
    val camera = rememberHeadCameraState(data.directions)
    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)) {
        item(key = "navigation", contentType = "navigation") { header() }
        item(key = "heading", contentType = "heading") { SessionHeading(detail, wide) }
        item(key = "stats", contentType = "stats") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { SessionStats(data, wide) }
        }
        item(key = "timeline", contentType = "timeline") {
            ImpactTimeline(data, wide) { group ->
                if (group.size == 1) openImpact(group.first().id)
                else groupRange = intArrayOf(group.first().severity.ordinal,
                    group.first().offsetSeconds, group.last().offsetSeconds)
            }
        }
        item(key = "impacts", contentType = "impacts") {
            ImpactList(data, wide, select = { openImpact(it.id) }, all = { showAll = true })
        }
        item(key = "locations", contentType = "locations") { ImpactLocations(data, wide, camera) }
    }

    when {
        showAll || groupRange != null -> {
            val impacts by produceState(if (showAll) data.newest else emptyList(), data, groupRange, showAll) {
                value = if (showAll) data.newest else withContext(Dispatchers.Default) {
                    val range = groupRange ?: return@withContext emptyList()
                    data.bySeverity[Severity.entries[range[0]]].orEmpty()
                        .filter { it.offsetSeconds in range[1]..range[2] }.asReversed()
                }
            }
            DetailDialog(stringResource(Res.string.impact_list), { groupRange = null; showAll = false }) {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    items(impacts, key = { it.id }) { impact ->
                        ImpactRow(detail, impact, false) {
                            groupRange = null
                            showAll = false
                            openImpact(impact.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailDialog(title: String, close: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = close, properties = androidx.compose.ui.window.DialogProperties()) {
        Column(Modifier.widthIn(max = 540.dp).fillMaxWidth().panel().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label(title, 20, Modifier.weight(1f), weight = FontWeight.Bold)
                TextButton(close) { Text(stringResource(Res.string.close)) }
            }
            content()
        }
    }
}
