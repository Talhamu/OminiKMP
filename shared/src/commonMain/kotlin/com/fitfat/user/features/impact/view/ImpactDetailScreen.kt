package com.fitfat.user.features.impact.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.impact.viewmodel.*
import com.fitfat.user.features.session.view.color
import com.fitfat.user.features.session.view.label
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.components.head.rememberHeadCameraState
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImpactDetailScreen(vm: ImpactDetailViewModel, wide: Boolean, back: () -> Unit) {
    val state = vm.state
    val directions = remember(state) { listOfNotNull((state as? ImpactState.Ready)?.detail?.impact?.direction) }
    val camera = rememberHeadCameraState(directions)
    val list = rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize().imePadding(), state = list,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item("navigation", "navigation") {
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).clickable(onClick = back).heightIn(min = 44.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.rotate(180f)) { Glyph(Res.drawable.next, 16, Omni.blue) }
                    Text(stringResource(Res.string.session_back), color = Omni.blue,
                        fontSize = (if (wide) 20 else 16).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Label(stringResource(Res.string.brand), if (wide) 27 else 23,
                    weight = FontWeight.Black, italic = true)
                Spacer(Modifier.weight(1f))
            }
        }
        item("heading", "heading") {
            if (state is ImpactState.Ready) {
                if (wide) Row(verticalAlignment = Alignment.CenterVertically) {
                    ImpactTitle(Modifier.weight(1f), true)
                    SeverityBadge(state)
                } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImpactTitle(Modifier, false)
                    SeverityBadge(state)
                }
            } else ImpactTitle(Modifier, wide)
        }
        when (state) {
            ImpactState.Loading -> item("status") { Label(stringResource(Res.string.loading), 16) }
            ImpactState.Missing -> item("status") { Label(stringResource(Res.string.impact_missing), 16) }
            ImpactState.Failed -> item("status") {
                Column {
                    Label(stringResource(Res.string.impact_failed), 16)
                    TextButton(vm::load) { Text(stringResource(Res.string.retry)) }
                }
            }
            is ImpactState.Ready -> {
                if (wide) item("overview", "overview") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ImpactLocationCard(state.detail, Modifier.weight(.355f), true, camera)
                        Column(Modifier.weight(.645f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ImpactMetrics(state.detail, true)
                            ImpactSessionCard(state.detail, true)
                        }
                    }
                } else {
                    item("metrics", "metrics") { ImpactMetrics(state.detail, false) }
                    item("session", "session") { ImpactSessionCard(state.detail, false) }
                    item("location", "location") { ImpactLocationCard(state.detail, Modifier.fillMaxWidth(), false, camera) }
                }
                item("spike", "spike") { ImpactSpikeChart(state.spike, state.detail.impact.severity, wide) }
                item("notes", "notes") { ImpactNotes(vm, wide) }
                item("save", "save") { ImpactSaveButton(vm, wide) }
            }
        }
    }
}

@Composable
private fun ImpactTitle(modifier: Modifier, wide: Boolean) {
    Label(stringResource(Res.string.impact_details), if (wide) 36 else 28,
        modifier, weight = FontWeight.Black, italic = true)
}

@Composable
private fun SeverityBadge(state: ImpactState.Ready) {
    Row(Modifier.panel(12).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Dot(state.detail.impact.severity.color, 10)
        Label(stringResource(Res.string.impact_severity, stringResource(state.detail.impact.severity.label)), 14)
    }
}
