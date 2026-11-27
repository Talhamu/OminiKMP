package com.fitfat.user.features.home.view

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.ui.theme.Omni
import org.jetbrains.compose.resources.*
import omini.shared.generated.resources.*
import com.fitfat.user.features.home.model.*
import com.fitfat.user.features.home.viewmodel.*
import com.fitfat.user.ui.components.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role

@Composable
fun HomeScreen(vm: HomeViewModel, wide: Boolean, listState: LazyListState, viewAll: () -> Unit, logout: () -> Unit, open: (String) -> Unit) {
    val state = vm.state
    var info by remember { mutableStateOf<StringResource?>(null) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(state = listState, contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item(key = "header", contentType = "header") { Header(state, wide, vm::changePeriod, { info = it }, logout) }
            if (state.failed && state.history != null) item(key = "refresh-error", contentType = "error") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(stringResource(Res.string.refresh_failed), 13, Modifier.weight(1f), Omni.muted)
                    TextButton({ vm.load() }) { Text(stringResource(Res.string.retry)) }
                }
            }
            val history = state.history
            if (history == null) {
                item { if (state.failed) {
                    Label(stringResource(Res.string.load_failed), 16)
                    TextButton({ vm.load() }) { Text(stringResource(Res.string.retry)) }
                } else CircularProgressIndicator() }
            } else {
                item(key = "metrics", contentType = "metrics") { FilterContent(state) { Metrics(it, wide) } }
                item(key = "filters", contentType = "filters") {
                    Row(Modifier.widthIn(max = if (wide) 390.dp else Dp.Infinity).fillMaxWidth().panel().padding(5.dp)) {
                        SessionFilter.entries.forEach { filter ->
                            val active = filter == state.requestedFilter
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                                .background(if (active) Omni.blue else Color.Transparent)
                                .selectable(active, role = Role.Tab) { vm.changeFilter(filter) }
                                .heightIn(min = 42.dp), contentAlignment = Alignment.Center) {
                                Label(stringResource(filter.label), if (wide) 17 else 14,
                                    color = if (active) Color.Black else Color.White,
                                    weight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
                item(key = "chart", contentType = "chart") {
                    FilterContent(state) { snapshot ->
                        ImpactChart(snapshot.chronological, snapshot.presentation.chartStep, wide, vm::select)
                    }
                }
                item(key = "recent-heading", contentType = "heading") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Label(stringResource(Res.string.recent), if (wide) 25 else 21,
                            Modifier.weight(1f).padding(vertical = 10.dp), weight = FontWeight.Bold)
                        if (state.newestFirst.isNotEmpty()) {
                            TextButton(onClick = viewAll) { Text(stringResource(Res.string.view_all)) }
                        }
                    }
                }
                item(key = "recent", contentType = "recent") {
                    FilterContent(state) { snapshot ->
                        // This section is bounded to three rows. Full histories use lazy lists.
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (snapshot.chronological.isEmpty()) {
                                EmptyState(Res.drawable.clipboard, Res.string.empty_recent, null, 140)
                            }
                            snapshot.recent.forEach { session -> key(session.id) { SessionRow(session, wide, open) } }
                        }
                    }
                }
            }
        }
        val showProgress by produceState(false, state.refreshing) {
            value = false
            if (state.refreshing) {
                kotlinx.coroutines.delay(250)
                value = true
            }
        }
        if (showProgress && state.history != null) {
            LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp).align(Alignment.TopCenter))
        }
    }
    state.selected?.let { SessionDialog(it, wide, { vm.select(null) }, { vm.select(null); open(it.id) }) }
    info?.let { message -> AlertDialog(onDismissRequest = { info = null },
        text = { Text(stringResource(message)) },
        confirmButton = { TextButton({ info = null }) { Text(stringResource(Res.string.close)) } }) }
}

@Composable
private fun FilterContent(state: HomeState, content: @Composable (HomeState) -> Unit) {
    // Request progress and dialog selection do not replace the displayed dashboard.
    val displayed = remember(state.presentation, state.period, state.filter) {
        state.copy(selectedId = null, requestedPeriod = state.period,
            requestedFilter = state.filter, refreshing = false, failed = false)
    }
    AnimatedContent(
        targetState = displayed,
        contentKey = { it.period to it.filter },
        transitionSpec = { (fadeIn(tween(300)) togetherWith fadeOut(tween(300))).using(null) },
        label = "history-filter",
    ) { displayed -> content(displayed) }
}

@Composable
private fun Header(state: HomeState, wide: Boolean, change: (Period) -> Unit, info: (StringResource) -> Unit, logout: () -> Unit) {
    var more by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Label(stringResource(Res.string.brand), if (wide) 28 else 23,
                Modifier.align(if (wide) Alignment.Center else Alignment.CenterStart).padding(start = 6.dp),
                weight = FontWeight.Black, italic = true)
            Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ info(Res.string.device_status) }, Modifier.background(Omni.surface, RoundedCornerShape(50))) {
                    Glyph(Res.drawable.bluetooth, 20, Omni.blue, stringResource(Res.string.device))
                }
                Box {
                    IconButton({ more = true }) { Glyph(Res.drawable.more_icon, 21, description = stringResource(Res.string.more)) }
                    val shape = RoundedCornerShape(20.dp)
                    DropdownMenu(
                        expanded = more,
                        onDismissRequest = { more = false },
                        shape = shape,
                        containerColor = Omni.glassSurface,
                        border = BorderStroke(1.dp, Omni.glassRim),
                        modifier = Modifier.widthIn(min = 140.dp).background(Omni.glassSheen, shape),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp)
                                .clickable(role = Role.Button) {
                                    more = false
                                    logout()
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Label(stringResource(Res.string.logout), 15, color = Omni.destructive)
                        }
                    }
                }
            }
        }
        if (!wide) Label(stringResource(Res.string.title), 28, weight = FontWeight.Black, italic = true)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                if (wide) Label(stringResource(Res.string.title), 36, weight = FontWeight.Black, italic = true)
                Label(stringResource(Res.string.subtitle), if (wide) 19 else 14, color = Omni.muted)
            }
            Column(horizontalAlignment = Alignment.End) {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    Row(Modifier.panel(30).clickable { expanded = true }.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Glyph(Res.drawable.calendar, 16)
                        Label(stringResource(state.requestedPeriod.label), if (wide) 18 else 14)
                        Glyph(Res.drawable.down, 12)
                    }
                    PeriodDropdown(
                        expanded = expanded,
                        onDismiss = { expanded = false },
                        onSelect = { period ->
                            expanded = false
                            change(period)
                        },
                    )
                }
                state.history?.let { Label(it.dateRange(), if (wide) 18 else 14, Modifier.padding(top = 4.dp), Omni.muted) }
            }
        }
    }
}
