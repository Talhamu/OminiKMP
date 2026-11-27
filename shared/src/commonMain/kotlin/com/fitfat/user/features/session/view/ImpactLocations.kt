package com.fitfat.user.features.session.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitfat.user.features.session.viewmodel.SessionPresentation
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.components.head.ImpactHead
import com.fitfat.user.ui.components.head.HeadCameraState
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImpactLocations(data: SessionPresentation, wide: Boolean, camera: HeadCameraState) {
    Column(Modifier.fillMaxWidth().panel().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Label(stringResource(Res.string.impact_locations), if (wide) 23 else 20, weight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ImpactHead(data.directions, Modifier.size(if (wide) 112.dp else 106.dp), showResetButton = false, camera = camera)
            VerticalDivider(Modifier.height(76.dp), color = Omni.border)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                val zone = data.topZone
                if (zone != null) Label(stringResource(Res.string.most_recorded, stringResource(zone.label)), 14, color = Omni.muted)
                else Label(stringResource(Res.string.no_impacts), 14, color = Omni.muted)
                Row(Modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                    Label(stringResource(Res.string.view_map), if (wide) 16 else 14, color = Omni.blue)
                    Glyph(Res.drawable.next, 14, Omni.blue)
                }
            }
        }
    }
}
