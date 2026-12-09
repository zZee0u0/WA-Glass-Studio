package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.StudioUiState
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.ThemePresets
import com.example.themeengine.WallpaperKind
import com.example.themeengine.toComposeColor
import com.example.ui.components.ColorPickerRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.WallpaperSurfaceLayer

@Composable
fun WallpaperAndEmojiHubScreen(
  uiState: StudioUiState,
  onSelectSubStudio: (String) -> Unit,
  onSetEditorDark: (Boolean) -> Unit,
  onUpdateMode: (Boolean, (ModeThemeConfig) -> ModeThemeConfig) -> Unit,
  onUploadWallpaper: (Boolean, Uri) -> Unit,
  onExportWallpaper: () -> Unit,
  onRecentEmojiUsed: (String) -> Unit,
  onToggleQuickReactions: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().padding(horizontal = 14.dp)) {
    Spacer(Modifier.height(8.dp))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = uiState.selectedSubStudio == "WALLPAPER",
        onClick = { onSelectSubStudio("WALLPAPER") },
        shape = SegmentedButtonDefaults.itemShape(0, 2),
        icon = { Icon(Icons.Filled.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("substudio_wallpaper"),
      ) {
        Text("Wallpaper Studio")
      }
      SegmentedButton(
        selected = uiState.selectedSubStudio == "EMOJI",
        onClick = { onSelectSubStudio("EMOJI") },
        shape = SegmentedButtonDefaults.itemShape(1, 2),
        icon = { Icon(Icons.Filled.EmojiEmotions, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("substudio_emoji"),
      ) {
        Text("Apple Emoji Studio")
      }
    }

    Spacer(Modifier.height(8.dp))

    if (uiState.selectedSubStudio == "WALLPAPER") {
      WallpaperStudioContent(
        uiState = uiState,
        onSetEditorDark = onSetEditorDark,
        onUpdateMode = onUpdateMode,
        onUploadWallpaper = onUploadWallpaper,
        onExportWallpaper = onExportWallpaper,
      )
    } else {
      EmojiStudioScreen(
        uiState = uiState,
        onEmojiUsed = onRecentEmojiUsed,
        onToggleQuickReactions = onToggleQuickReactions,
      )
    }
  }
}

@Composable
private fun WallpaperStudioContent(
  uiState: StudioUiState,
  onSetEditorDark: (Boolean) -> Unit,
  onUpdateMode: (Boolean, (ModeThemeConfig) -> ModeThemeConfig) -> Unit,
  onUploadWallpaper: (Boolean, Uri) -> Unit,
  onExportWallpaper: () -> Unit,
) {
  val isDarkTarget = uiState.editorTargetIsDark
  val mode = uiState.activeEditorModeConfig
  val wp = mode.wallpaper

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri -> uri?.let { onUploadWallpaper(isDarkTarget, it) } },
    )

  var cropAspectRatio by remember(wp.cropAspectLabel) {
    mutableStateOf(
      when (wp.cropAspectLabel) {
        "4:5 Compact" -> 4f / 5f
        "1:1 Square" -> 1f
        else -> 16f / 10f
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !isDarkTarget,
          onClick = { onSetEditorDark(false) },
          shape = SegmentedButtonDefaults.itemShape(0, 2),
          icon = { Icon(Icons.Filled.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
        ) { Text("Light Wallpaper") }
        SegmentedButton(
          selected = isDarkTarget,
          onClick = { onSetEditorDark(true) },
          shape = SegmentedButtonDefaults.itemShape(1, 2),
          icon = { Icon(Icons.Filled.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
        ) { Text("Dark Wallpaper") }
      }
    }

    // Live Chat Wallpaper Preview
    item {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(cropAspectRatio)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(22.dp)),
      ) {
        WallpaperSurfaceLayer(wallpaper = wp, modifier = Modifier.fillMaxSize())
        Column(
          modifier = Modifier.fillMaxSize().padding(14.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            color = mode.header.backgroundColor.toComposeColor().copy(alpha = 0.8f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "${if (isDarkTarget) "Dark" else "Light"} Chat Preview • ${wp.cropAspectLabel}",
              color = mode.header.textColor.toComposeColor(),
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
              modifier =
                Modifier
                  .clip(mode.incomingBubble.shape.toComposeShape(15f))
                  .background(mode.incomingBubble.backgroundColor.toComposeColor())
                  .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Text("How does this wallpaper look?", color = mode.incomingBubble.textColor.toComposeColor(), fontSize = 13.sp)
            }
            Box(
              modifier =
                Modifier
                  .align(Alignment.End)
                  .clip(mode.outgoingBubble.shape.toComposeShape(15f))
                  .background(mode.outgoingBubble.backgroundColor.toComposeColor())
                  .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Text("Crisp & readable! 💚", color = mode.outgoingBubble.textColor.toComposeColor(), fontSize = 13.sp)
            }
          }
        }
      }
    }

    // Wallpaper Kind Picker
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Background Style", style = MaterialTheme.typography.titleSmall)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WallpaperKind.entries.forEach { kind ->
              FilterChip(
                selected = wp.kind == kind,
                onClick = {
                  onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(kind = kind)) }
                },
                modifier = Modifier.testTag("wp_kind_${kind.name.lowercase()}"),
                label = { Text(kind.label, fontSize = 12.sp) },
              )
            }
          }

          if (wp.kind == WallpaperKind.GLASS) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = wp.drawableKey == "liquid_emerald",
                onClick = {
                  onUpdateMode(isDarkTarget) {
                    it.copy(wallpaper = it.wallpaper.copy(drawableKey = "liquid_emerald"))
                  }
                },
                label = { Text("Liquid Emerald Art") },
              )
              FilterChip(
                selected = wp.drawableKey == "obsidian_prism",
                onClick = {
                  onUpdateMode(isDarkTarget) {
                    it.copy(wallpaper = it.wallpaper.copy(drawableKey = "obsidian_prism"))
                  }
                },
                label = { Text("Obsidian Prism Art") },
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              modifier = Modifier.weight(1f).testTag("wp_upload_btn"),
            ) {
              Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Upload Image")
            }
            OutlinedButton(
              onClick = {
                val defaultWp = ThemePresets.defaultTheme().modeConfig(isDarkTarget).wallpaper
                onUpdateMode(isDarkTarget) { it.copy(wallpaper = defaultWp) }
              },
              modifier = Modifier.testTag("wp_reset_btn"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Reset")
            }
          }
        }
      }
    }

    // Color & Crop / Transform Adjustments
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Colors, Crop & Optics", style = MaterialTheme.typography.titleSmall)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("9:16 Chat" to (16f / 10f), "4:5 Compact" to (4f / 5f), "1:1 Square" to 1f).forEach { (label, ratio) ->
              FilterChip(
                selected = wp.cropAspectLabel == label,
                onClick = {
                  cropAspectRatio = ratio
                  onUpdateMode(isDarkTarget) {
                    it.copy(wallpaper = it.wallpaper.copy(cropAspectLabel = label))
                  }
                },
                label = { Text(label, fontSize = 11.5.sp) },
              )
            }
          }
          ColorPickerRow("Primary Tone", wp.primaryColor, { c ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(primaryColor = c)) }
          }, "wp_color1")
          ColorPickerRow("Secondary Tone", wp.secondaryColor, { c ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(secondaryColor = c)) }
          }, "wp_color2")
          ColorPickerRow("Overlay Tint", wp.tertiaryColor, { c ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(tertiaryColor = c)) }
          }, "wp_color3")

          LabeledSlider("Scale", wp.scale, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(scale = v)) }
          }, valueRange = 0.6f..2.6f, valueLabel = String.format("%.2fx", wp.scale))
          LabeledSlider("Horizontal Position", wp.offsetX, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(offsetX = v)) }
          }, valueRange = -1f..1f, valueLabel = "${(wp.offsetX * 100).toInt()}%")
          LabeledSlider("Vertical Position", wp.offsetY, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(offsetY = v)) }
          }, valueRange = -1f..1f, valueLabel = "${(wp.offsetY * 100).toInt()}%")
          LabeledSlider("Blur Intensity", wp.blurIntensity, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(blurIntensity = v)) }
          })
          LabeledSlider("Brightness", wp.brightness, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(brightness = v)) }
          }, valueRange = 0.5f..1.5f, valueLabel = "${(wp.brightness * 100).toInt()}%")
          LabeledSlider("Contrast", wp.contrast, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(contrast = v)) }
          }, valueRange = 0.6f..1.5f, valueLabel = "${(wp.contrast * 100).toInt()}%")
          LabeledSlider("Overlay Opacity", wp.overlayOpacity, { v ->
            onUpdateMode(isDarkTarget) { it.copy(wallpaper = it.wallpaper.copy(overlayOpacity = v)) }
          }, valueRange = 0f..0.85f)
        }
      }
    }

    // Export Action & Technical Transparency
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onExportWallpaper,
            modifier = Modifier.fillMaxWidth().testTag("wp_export_png_btn"),
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Export Wallpaper as PNG")
          }
          Text(
            text = "Transparency: Exporting saves or shares a standalone PNG image. Apply it manually inside official WhatsApp > Settings > Chats > Wallpaper.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item { Spacer(Modifier.height(10.dp)) }
  }
}
