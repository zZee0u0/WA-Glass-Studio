package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.StudioDestination
import com.example.StudioUiState
import com.example.themeengine.AppearanceMode
import com.example.themeengine.ThemePresets
import com.example.themeengine.WhatsAppThemeConfig
import com.example.themeengine.toComposeColor
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.WallpaperSurfaceLayer

@Composable
fun HomeDashboardScreen(
  uiState: StudioUiState,
  onNavigate: (StudioDestination) -> Unit,
  onOpenEmojiStudio: () -> Unit,
  onSelectAppearance: (AppearanceMode) -> Unit,
  onApplyPreset: (WhatsAppThemeConfig) -> Unit,
  onLoadSavedTheme: (WhatsAppThemeConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  val mode = uiState.activeModeConfig
  val isDark = uiState.effectiveDarkMode

  LazyColumn(
    modifier = modifier.fillMaxSize().padding(horizontal = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Hero Header Card with App Logo & Welcome
    item {
      Spacer(Modifier.height(8.dp))
      LiquidGlassSurface(
        glass = mode.navigation.glass,
        shape = mode.previewCardShape.toComposeShape(24f),
        modifier = Modifier.fillMaxWidth().testTag("home_hero_card"),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
              painter = painterResource(id = R.drawable.ic_launcher_art_1796805250827),
              contentDescription = "WA Glass Studio Logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "WhatsApp iOS 26",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Liquid Glass Theme Studio",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Text(
            text = "Design frosted navigation bars, isolated bubble geometry, and custom wallpapers in an interactive WhatsApp iOS simulator.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "Standalone Studio & Simulator • Does not automatically modify official WhatsApp.",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    // Active Theme & Appearance Mode Switcher
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Active Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(uiState.activeTheme.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
              color = mode.global.accentColor.toComposeColor().copy(alpha = 0.16f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = if (isDark) "Dark Active" else "Light Active",
                color = mode.global.accentColor.toComposeColor(),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AppearanceMode.entries.forEachIndexed { idx, option ->
              val icon =
                when (option) {
                  AppearanceMode.LIGHT -> Icons.Filled.LightMode
                  AppearanceMode.DARK -> Icons.Filled.DarkMode
                  AppearanceMode.SYSTEM -> Icons.Filled.SettingsBrightness
                }
              SegmentedButton(
                selected = uiState.appearanceMode == option,
                onClick = { onSelectAppearance(option) },
                shape = SegmentedButtonDefaults.itemShape(idx, AppearanceMode.entries.size),
                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("home_mode_${option.name.lowercase()}"),
              ) {
                Text(option.label, fontSize = 12.sp)
              }
            }
          }

          // Dual Light vs Dark Preview Summary
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModeSummaryMiniCard(
              label = "Light Mode",
              bg = uiState.activeTheme.lightMode.global.backgroundColor.toComposeColor(),
              inBubble = uiState.activeTheme.lightMode.incomingBubble.backgroundColor.toComposeColor(),
              outBubble = uiState.activeTheme.lightMode.outgoingBubble.backgroundColor.toComposeColor(),
              textColor = uiState.activeTheme.lightMode.global.primaryTextColor.toComposeColor(),
              modifier = Modifier.weight(1f),
            )
            ModeSummaryMiniCard(
              label = "Dark Mode",
              bg = uiState.activeTheme.darkMode.global.backgroundColor.toComposeColor(),
              inBubble = uiState.activeTheme.darkMode.incomingBubble.backgroundColor.toComposeColor(),
              outBubble = uiState.activeTheme.darkMode.outgoingBubble.backgroundColor.toComposeColor(),
              textColor = uiState.activeTheme.darkMode.global.primaryTextColor.toComposeColor(),
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Small Live WhatsApp-style Interface Preview Widget
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Live Chat Preview", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "Open Full Simulator →",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { onNavigate(StudioDestination.PREVIEW) },
          )
        }

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(176.dp)
              .clip(mode.previewCardShape.toComposeShape(22f))
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), mode.previewCardShape.toComposeShape(22f))
              .clickable { onNavigate(StudioDestination.PREVIEW) }
              .testTag("home_mini_wa_preview"),
        ) {
          WallpaperSurfaceLayer(wallpaper = mode.wallpaper, modifier = Modifier.fillMaxSize())
          Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            LiquidGlassSurface(
              glass = mode.header.glass,
              shape = RoundedCornerShape(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(
                    modifier =
                      Modifier
                        .size(26.dp)
                        .clip(mode.header.avatarShape.toComposeShape(8f))
                        .background(mode.global.accentColor.toComposeColor()),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text("ML", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  }
                  Text("Maya Lin ✨", color = mode.header.textColor.toComposeColor(), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Text("online", color = mode.global.accentColor.toComposeColor(), fontSize = 11.sp)
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Box(
                modifier =
                  Modifier
                    .clip(mode.incomingBubble.shape.toComposeShape(14f))
                    .background(mode.incomingBubble.backgroundColor.toComposeColor())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Text("Liquid Glass looks so smooth 🫧", color = mode.incomingBubble.textColor.toComposeColor(), fontSize = 12.sp)
              }
              Box(
                modifier =
                  Modifier
                    .align(Alignment.End)
                    .clip(mode.outgoingBubble.shape.toComposeShape(14f))
                    .background(mode.outgoingBubble.backgroundColor.toComposeColor())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Text("Customizing every token now! 💚", color = mode.outgoingBubble.textColor.toComposeColor(), fontSize = 12.sp)
              }
            }
          }
        }
      }
    }

    // Quick Access Grid
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Studio Tools", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickAccessTile(
            title = "Theme Editor",
            subtitle = "Colors, glass & shapes",
            icon = Icons.Filled.Palette,
            accent = mode.global.accentColor.toComposeColor(),
            onClick = { onNavigate(StudioDestination.EDITOR) },
            modifier = Modifier.weight(1f).testTag("home_quick_editor"),
          )
          QuickAccessTile(
            title = "Live Preview",
            subtitle = "8 interactive screens",
            icon = Icons.Filled.PhoneIphone,
            accent = Color(0xFF2D7FF9),
            onClick = { onNavigate(StudioDestination.PREVIEW) },
            modifier = Modifier.weight(1f).testTag("home_quick_preview"),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickAccessTile(
            title = "Wallpaper Studio",
            subtitle = "Art, upload & PNG export",
            icon = Icons.Filled.Wallpaper,
            accent = Color(0xFF16A085),
            onClick = { onNavigate(StudioDestination.WALLPAPER) },
            modifier = Modifier.weight(1f).testTag("home_quick_wallpaper"),
          )
          QuickAccessTile(
            title = "Emoji Studio",
            subtitle = "Reactions & previews",
            icon = Icons.Filled.EmojiEmotions,
            accent = Color(0xFFE67E22),
            onClick = onOpenEmojiStudio,
            modifier = Modifier.weight(1f).testTag("home_quick_emoji"),
          )
        }
      }
    }

    // Built-in 7 Presets Carousel
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("iOS 26 Liquid Glass Presets", style = MaterialTheme.typography.titleMedium)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThemePresets.allPresets.forEach { preset ->
            val selected = uiState.activeTheme.sourcePresetId == preset.id
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              modifier =
                Modifier
                  .width(196.dp)
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(18.dp),
                  )
                  .clickable { onApplyPreset(preset) }
                  .testTag("preset_card_${preset.id}"),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier =
                      Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(preset.lightMode.global.accentColor.toComposeColor()),
                  )
                  Box(
                    modifier =
                      Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(preset.lightMode.outgoingBubble.backgroundColor.toComposeColor()),
                  )
                  Box(
                    modifier =
                      Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(preset.darkMode.global.backgroundColor.toComposeColor()),
                  )
                }
                Text(preset.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(preset.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }

    // Recently Edited / Saved Themes Quick Access
    if (uiState.savedThemes.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Saved & Recent Themes", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Manage All →",
              color = MaterialTheme.colorScheme.primary,
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.clickable { onNavigate(StudioDestination.SAVED) },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            uiState.savedThemes.take(5).forEach { saved ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier =
                  Modifier
                    .width(175.dp)
                    .clickable { onLoadSavedTheme(saved) },
              ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Icon(Icons.Filled.Bookmark, contentDescription = null, tint = saved.lightMode.global.accentColor.toComposeColor())
                  Column {
                    Text(saved.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Tap to apply", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(10.dp)) }
  }
}

@Composable
private fun ModeSummaryMiniCard(
  label: String,
  bg: Color,
  inBubble: Color,
  outBubble: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(bg)
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(label, color = textColor, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    Box(
      modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(inBubble).padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Text("Hi", color = textColor, fontSize = 10.sp)
    }
    Box(
      modifier = Modifier.align(Alignment.End).clip(RoundedCornerShape(8.dp)).background(outBubble).padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Text("Hey ✓✓", color = textColor, fontSize = 10.sp)
    }
  }
}

@Composable
private fun QuickAccessTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier =
          Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
      }
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
