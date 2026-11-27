package com.fitfat.user.features.home.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.home.model.Period
import com.fitfat.user.ui.components.Label
import com.fitfat.user.ui.theme.Omni
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PeriodDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Period) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.widthIn(min = 190.dp, max = 230.dp),
        shape = RoundedCornerShape(26.dp),
        containerColor = Omni.periodMenuSurface,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, Omni.periodMenuBorder),
    ) {
        Period.entries.forEach { period ->
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .clickable(role = Role.Button) { onSelect(period) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Label(stringResource(period.label), 16)
            }
        }
    }
}
