package com.fitfat.user.features.home.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.home.viewmodel.HomeState
import com.fitfat.user.ui.components.Label
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SessionListScreen(state: HomeState, wide: Boolean, back: () -> Unit, open: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        TextButton(onClick = back) { Text(stringResource(Res.string.back)) }
        Label(stringResource(state.filter.label), if (wide) 30 else 24, weight = FontWeight.Bold)
        Label(stringResource(state.period.label), 15, Modifier.padding(vertical = 6.dp), color = Omni.muted)
        LazyColumn(contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.newestFirst.isEmpty()) item {
                EmptyState(Res.drawable.clipboard, Res.string.empty_recent, null, 140)
            }
            items(state.newestFirst, key = { it.id }) { SessionRow(it, wide, open) }
        }
    }
}
