package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.StudioUiState
import com.example.themeengine.ThemeJsonCodec
import com.example.themeengine.WhatsAppThemeConfig
import com.example.themeengine.toComposeColor

@Composable
fun SavedThemesScreen(
  uiState: StudioUiState,
  onSaveCurrentAs: (String) -> Unit,
  onSaveAsNewCopy: (String) -> Unit,
  onApplySaved: (WhatsAppThemeConfig) -> Unit,
  onPreviewSaved: (WhatsAppThemeConfig) -> Unit,
  onRenameSaved: (String, String) -> Unit,
  onDuplicateSaved: (WhatsAppThemeConfig) -> Unit,
  onDeleteSaved: (WhatsAppThemeConfig) -> Unit,
  onImportJson: (String) -> Boolean,
  onExportWallpaper: () -> Unit,
  onExportPreviewImage: () -> Unit,
  onExportThemeJson: (WhatsAppThemeConfig) -> Unit,
  onExportPresetBackup: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  var showSaveDialog by remember { mutableStateOf(false) }
  var showImportDialog by remember { mutableStateOf(false) }
  var renameTarget by remember { mutableStateOf<WhatsAppThemeConfig?>(null) }
  var deleteTarget by remember { mutableStateOf<WhatsAppThemeConfig?>(null) }

  val jsonFilePicker =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
      onResult = { uri ->
        uri?.let {
          val text =
            runCatching {
              context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            }.getOrNull()
          if (text != null) {
            onImportJson(text)
          }
        }
      },
    )

  LazyColumn(
    modifier = modifier.fillMaxSize().padding(horizontal = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Saved Themes & Exports", style = MaterialTheme.typography.headlineSmall)
          Text(
            "${uiState.savedThemes.size} themes stored locally on device",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Button(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("saved_save_current_btn")) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Save New")
        }
      }
    }

    // Export & Import Center
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Export & Import Center", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "All exports generate real files for sharing or local backup. JSON configs are for WA Glass Studio backups and cannot be imported into official WhatsApp.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onExportWallpaper,
              modifier = Modifier.weight(1f).testTag("export_wallpaper_btn"),
            ) {
              Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Wallpaper PNG", fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = onExportPreviewImage,
              modifier = Modifier.weight(1f).testTag("export_preview_btn"),
            ) {
              Icon(Icons.Filled.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Preview PNG", fontSize = 12.sp)
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { onExportThemeJson(uiState.activeTheme) },
              modifier = Modifier.weight(1f).testTag("export_json_btn"),
            ) {
              Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Theme JSON", fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = onExportPresetBackup,
              modifier = Modifier.weight(1f).testTag("export_backup_btn"),
            ) {
              Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Studio Backup", fontSize = 12.sp)
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { showImportDialog = true },
              modifier = Modifier.weight(1f).testTag("import_paste_json_btn"),
            ) {
              Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Paste JSON", fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = { jsonFilePicker.launch(arrayOf("application/json", "text/plain")) },
              modifier = Modifier.weight(1f).testTag("import_file_json_btn"),
            ) {
              Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Open JSON File", fontSize = 12.sp)
            }
          }
          TextButton(
            onClick = {
              clipboard.setText(AnnotatedString(ThemeJsonCodec.encode(uiState.activeTheme)))
            },
          ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text("Copy Active Theme JSON to Clipboard")
          }
        }
      }
    }

    if (uiState.savedThemes.isEmpty()) {
      item {
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("No saved themes yet", style = MaterialTheme.typography.titleMedium)
            Text("Tap 'Save New' above to store your current customization.", style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    } else {
      items(uiState.savedThemes, key = { it.id }) { theme ->
        val isActive = uiState.activeTheme.id == theme.id
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                width = if (isActive) 2.dp else 1.dp,
                color =
                  if (isActive) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(18.dp),
              )
              .testTag("saved_theme_card_${theme.id}"),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(theme.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                  theme.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(theme.lightMode.global.accentColor.toComposeColor()))
                Box(Modifier.size(16.dp).clip(CircleShape).background(theme.lightMode.outgoingBubble.backgroundColor.toComposeColor()))
                Box(Modifier.size(16.dp).clip(CircleShape).background(theme.darkMode.global.backgroundColor.toComposeColor()))
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                  onClick = { onApplySaved(theme) },
                  modifier = Modifier.testTag("saved_apply_${theme.id}"),
                ) {
                  Text(if (isActive) "Active" else "Apply", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { onPreviewSaved(theme) }) {
                  Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(3.dp))
                  Text("Preview", fontSize = 12.sp)
                }
              }
              Row {
                IconButton(onClick = { renameTarget = theme }) {
                  Icon(Icons.Filled.Edit, contentDescription = "Rename ${theme.name}")
                }
                IconButton(onClick = { onDuplicateSaved(theme) }) {
                  Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate ${theme.name}")
                }
                IconButton(onClick = { onExportThemeJson(theme) }) {
                  Icon(Icons.Filled.IosShare, contentDescription = "Export ${theme.name}")
                }
                IconButton(onClick = { deleteTarget = theme }) {
                  Icon(Icons.Filled.Delete, contentDescription = "Delete ${theme.name}", tint = MaterialTheme.colorScheme.error)
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(10.dp)) }
  }

  if (showSaveDialog) {
    var name by remember { mutableStateOf("${uiState.activeTheme.name} Custom") }
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Theme Copy") },
      text = {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Theme Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        TextButton(onClick = {
          onSaveAsNewCopy(name)
          showSaveDialog = false
        }) { Text("Save Copy") }
      },
      dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } },
    )
  }

  renameTarget?.let { target ->
    var newName by remember(target.id) { mutableStateOf(target.name) }
    AlertDialog(
      onDismissRequest = { renameTarget = null },
      title = { Text("Rename Theme") },
      text = {
        OutlinedTextField(
          value = newName,
          onValueChange = { newName = it },
          label = { Text("New Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        TextButton(onClick = {
          onRenameSaved(target.id, newName)
          renameTarget = null
        }) { Text("Rename") }
      },
      dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } },
    )
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text("Delete '${target.name}'?") },
      text = { Text("This permanently deletes this saved theme from local storage. Unrelated themes are untouched.") },
      confirmButton = {
        TextButton(onClick = {
          onDeleteSaved(target)
          deleteTarget = null
        }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
      },
      dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
    )
  }

  if (showImportDialog) {
    var jsonInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showImportDialog = false },
      title = { Text("Import Theme JSON") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Paste a valid WA Glass Studio theme JSON configuration (schemaVersion: 1).")
          OutlinedTextField(
            value = jsonInput,
            onValueChange = { jsonInput = it },
            label = { Text("Theme JSON") },
            minLines = 5,
            maxLines = 9,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = {
          if (onImportJson(jsonInput)) {
            showImportDialog = false
          }
        }) { Text("Validate & Import") }
      },
      dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } },
    )
  }
}
