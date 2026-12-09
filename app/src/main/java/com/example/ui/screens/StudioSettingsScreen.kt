package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.StudioUiState
import com.example.themeengine.AppearanceMode

@Composable
fun StudioSettingsScreen(
  uiState: StudioUiState,
  onSelectAppearance: (AppearanceMode) -> Unit,
  onToggleReducedMotion: (Boolean) -> Unit,
  onResetTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().padding(horizontal = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Spacer(Modifier.height(8.dp))
      Text("Studio Settings", style = MaterialTheme.typography.headlineSmall)
      Text(
        "Appearance, accessibility & technical transparency",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Appearance Mode", style = MaterialTheme.typography.titleMedium)
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AppearanceMode.entries.forEachIndexed { idx, mode ->
              SegmentedButton(
                selected = uiState.appearanceMode == mode,
                onClick = { onSelectAppearance(mode) },
                shape = SegmentedButtonDefaults.itemShape(idx, AppearanceMode.entries.size),
                modifier = Modifier.testTag("settings_mode_${mode.name.lowercase()}"),
              ) { Text(mode.label, fontSize = 12.sp) }
            }
          }
          HorizontalDivider()
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Reduced Motion", style = MaterialTheme.typography.titleSmall)
              Text(
                "Minimizes spring transitions across navigation and panels.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = uiState.reducedMotion,
              onCheckedChange = onToggleReducedMotion,
              modifier = Modifier.testTag("settings_reduced_motion"),
            )
          }
        }
      }
    }

    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Technical Transparency", style = MaterialTheme.typography.titleMedium)
          }
          TransparencyItem("Editable Theme Configurations", "Every color, glass preset, wallpaper, and component shape is editable and stored locally.")
          TransparencyItem("Interactive WhatsApp Simulator", "Chats, Group Chats, Updates, Calls, Contacts, Communities, and Settings are studio simulations.")
          TransparencyItem("Genuine Exportable Assets", "Export custom Wallpaper PNGs, Theme Preview PNGs, and schema-validated JSON backups.")
          TransparencyItem("Official WhatsApp Compatibility", "Exported Wallpaper PNGs can be applied manually in official WhatsApp > Settings > Chats > Wallpaper. No automatic injection or root modification is ever attempted.")
        }
      }
    }

    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Reset Active Workspace", style = MaterialTheme.typography.titleMedium)
          OutlinedButton(
            onClick = onResetTheme,
            modifier = Modifier.fillMaxWidth().testTag("settings_reset_theme"),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset Active Theme to Source Preset")
          }
        }
      }
    }

    item { Spacer(Modifier.height(10.dp)) }
  }
}

@Composable
private fun TransparencyItem(title: String, body: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp).size(16.dp))
    Column {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
