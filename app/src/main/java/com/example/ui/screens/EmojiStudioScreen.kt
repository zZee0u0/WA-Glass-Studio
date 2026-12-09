package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.StudioUiState
import com.example.themeengine.toComposeColor

private enum class EmojiCategory(val label: String) {
  SMILEYS("Smileys"),
  PEOPLE("People"),
  ANIMALS("Animals"),
  FOOD("Food"),
  TRAVEL("Travel"),
  ACTIVITIES("Activities"),
  OBJECTS("Objects"),
  SYMBOLS("Symbols"),
  FLAGS("Flags"),
}

private data class EmojiItem(val char: String, val name: String, val category: EmojiCategory)

private val studioEmojiCatalog =
  listOf(
    EmojiItem("😀", "grinning smile happy", EmojiCategory.SMILEYS),
    EmojiItem("🥹", "holding back tears proud", EmojiCategory.SMILEYS),
    EmojiItem("😂", "joy laugh", EmojiCategory.SMILEYS),
    EmojiItem("🥰", "smiling hearts love", EmojiCategory.SMILEYS),
    EmojiItem("😎", "cool sunglasses", EmojiCategory.SMILEYS),
    EmojiItem("🤩", "star struck", EmojiCategory.SMILEYS),
    EmojiItem("🥳", "party celebration", EmojiCategory.SMILEYS),
    EmojiItem("🫠", "melting face", EmojiCategory.SMILEYS),
    EmojiItem("🫶", "heart hands", EmojiCategory.PEOPLE),
    EmojiItem("👏", "clap applause", EmojiCategory.PEOPLE),
    EmojiItem("🙌", "raising hands", EmojiCategory.PEOPLE),
    EmojiItem("🤝", "handshake deal", EmojiCategory.PEOPLE),
    EmojiItem("👋", "wave hello", EmojiCategory.PEOPLE),
    EmojiItem("✨", "sparkles magic", EmojiCategory.SYMBOLS),
    EmojiItem("🐶", "dog puppy", EmojiCategory.ANIMALS),
    EmojiItem("🐱", "cat kitty", EmojiCategory.ANIMALS),
    EmojiItem("🦋", "butterfly", EmojiCategory.ANIMALS),
    EmojiItem("🌿", "herb leaf green", EmojiCategory.ANIMALS),
    EmojiItem("🪷", "lotus flower", EmojiCategory.ANIMALS),
    EmojiItem("🥐", "croissant pastry", EmojiCategory.FOOD),
    EmojiItem("☕", "coffee espresso", EmojiCategory.FOOD),
    EmojiItem(" matcha 🍵", "tea matcha", EmojiCategory.FOOD).copy(char = "🍵"),
    EmojiItem("🥑", "avocado", EmojiCategory.FOOD),
    EmojiItem("🍓", "strawberry", EmojiCategory.FOOD),
    EmojiItem("✈️", "airplane travel", EmojiCategory.TRAVEL),
    EmojiItem("🏝️", "island beach", EmojiCategory.TRAVEL),
    EmojiItem("🏔️", "mountain", EmojiCategory.TRAVEL),
    EmojiItem("🚗", "car drive", EmojiCategory.TRAVEL),
    EmojiItem("🚀", "rocket launch", EmojiCategory.TRAVEL),
    EmojiItem("🎧", "headphones music", EmojiCategory.ACTIVITIES),
    EmojiItem("🎨", "palette art", EmojiCategory.ACTIVITIES),
    EmojiItem("⚽", "soccer ball", EmojiCategory.ACTIVITIES),
    EmojiItem("🎮", "gaming controller", EmojiCategory.ACTIVITIES),
    EmojiItem("🏆", "trophy win", EmojiCategory.ACTIVITIES),
    EmojiItem("📱", "iphone phone", EmojiCategory.OBJECTS),
    EmojiItem("🫧", "bubbles liquid glass", EmojiCategory.OBJECTS),
    EmojiItem("💎", "gem crystal", EmojiCategory.OBJECTS),
    EmojiItem("📷", "camera photo", EmojiCategory.OBJECTS),
    EmojiItem("💡", "lightbulb idea", EmojiCategory.OBJECTS),
    EmojiItem("💚", "green heart whatsapp", EmojiCategory.SYMBOLS),
    EmojiItem("🤍", "white heart", EmojiCategory.SYMBOLS),
    EmojiItem("🔥", "fire hot", EmojiCategory.SYMBOLS),
    EmojiItem("✅", "check verified", EmojiCategory.SYMBOLS),
    EmojiItem("💎", "diamond", EmojiCategory.SYMBOLS),
    EmojiItem("🇺🇸", "usa united states flag", EmojiCategory.FLAGS),
    EmojiItem("🇮🇩", "indonesia flag", EmojiCategory.FLAGS),
    EmojiItem("🇯🇵", "japan flag", EmojiCategory.FLAGS),
    EmojiItem("🇬🇧", "uk united kingdom flag", EmojiCategory.FLAGS),
    EmojiItem("🇸🇬", "singapore flag", EmojiCategory.FLAGS),
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmojiStudioScreen(
  uiState: StudioUiState,
  onEmojiUsed: (String) -> Unit,
  onToggleQuickReactions: (Boolean) -> Unit,
) {
  val mode = uiState.activeModeConfig
  var selectedCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedPreviewEmoji by remember { mutableStateOf("🫧") }
  var showFontGuide by remember { mutableStateOf(false) }

  val filtered =
    remember(selectedCategory, searchQuery) {
      if (searchQuery.isNotBlank()) {
        studioEmojiCatalog.filter {
          it.name.contains(searchQuery, ignoreCase = true) || it.char.contains(searchQuery)
        }
      } else {
        studioEmojiCatalog.filter { it.category == selectedCategory }
      }
    }

  val frequentEmojis = remember { listOf("💚", "🫧", "✨", "😂", "🫶", "🔥") }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Live Simulator Emoji Preview Card
    item {
      Surface(
        color = mode.global.backgroundColor.toComposeColor(),
        shape = RoundedCornerShape(20.dp),
        modifier =
          Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "Simulator Emoji Preview (Contact, Status & Bubble)",
            style = MaterialTheme.typography.titleSmall,
            color = mode.global.primaryTextColor.toComposeColor(),
          )
          // Sample contact & status row
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier =
                Modifier
                  .size(40.dp)
                  .border(2.dp, mode.statusUpdates.ringColor.toComposeColor(), CircleShape)
                  .padding(3.dp)
                  .clip(CircleShape)
                  .background(mode.global.accentColor.toComposeColor().copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Text(selectedPreviewEmoji, fontSize = 18.sp)
            }
            Column {
              Text(
                text = "Maya Lin $selectedPreviewEmoji",
                color = mode.chatList.contactNameColor.toComposeColor(),
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "Status: Testing iOS 26 Liquid Glass $selectedPreviewEmoji",
                color = mode.chatList.messagePreviewColor.toComposeColor(),
                fontSize = 12.sp,
              )
            }
          }

          // Sample bubble + reaction
          Box(
            modifier =
              Modifier
                .align(Alignment.End)
                .clip(mode.outgoingBubble.shape.toComposeShape(16f))
                .background(mode.outgoingBubble.backgroundColor.toComposeColor())
                .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text(
              text = "Tap any emoji below to preview! $selectedPreviewEmoji",
              color = mode.outgoingBubble.textColor.toComposeColor(),
              fontSize = 14.sp,
            )
          }
          if (uiState.activeTheme.emojiStudio.showQuickReactions) {
            Surface(
              shape = CircleShape,
              color = mode.incomingBubble.backgroundColor.toComposeColor(),
              modifier = Modifier.align(Alignment.End),
            ) {
              Text(selectedPreviewEmoji, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
            }
          }
        }
      }
    }

    // Search & Quick Reaction Toggle
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          label = { Text("Search emoji by name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("emoji_search_field"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Show Emoji Reaction Badges in Simulator", style = MaterialTheme.typography.bodyMedium)
          Switch(
            checked = uiState.activeTheme.emojiStudio.showQuickReactions,
            onCheckedChange = onToggleQuickReactions,
          )
        }
      }
    }

    // Recent & Frequent Strips
    item {
      Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Recent & Frequently Used", style = MaterialTheme.typography.titleSmall)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            (uiState.activeTheme.emojiStudio.recentEmojis + frequentEmojis).distinct().forEach { em ->
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                      selectedPreviewEmoji = em
                      onEmojiUsed(em)
                    },
                contentAlignment = Alignment.Center,
              ) {
                Text(em, fontSize = 22.sp)
              }
            }
          }
        }
      }
    }

    // Categories & Grid
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          EmojiCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat && searchQuery.isBlank(),
              onClick = {
                searchQuery = ""
                selectedCategory = cat
              },
              label = { Text(cat.label, fontSize = 12.sp) },
            )
          }
        }

        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp)) {
          FlowRow(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            filtered.forEach { item ->
              Box(
                modifier =
                  Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                      if (selectedPreviewEmoji == item.char) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    )
                    .clickable {
                      selectedPreviewEmoji = item.char
                      onEmojiUsed(item.char)
                    },
                contentAlignment = Alignment.Center,
              ) {
                Text(item.char, fontSize = 24.sp)
              }
            }
          }
        }
      }
    }

    // Technical Honesty / System Emoji Guide
    item {
      Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("System Emoji Font Limitation", style = MaterialTheme.typography.titleSmall)
          }
          Text(
            text = "A standalone Android app cannot overwrite your device's system emoji font or redistribute proprietary Apple emoji font files. Emojis here render using your device's system emoji renderer inside the WhatsApp simulator.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedButton(onClick = { showFontGuide = true }) {
            Text("View Compatible Android Font Guide")
          }
        }
      }
    }

    item { Spacer(Modifier.height(10.dp)) }
  }

  if (showFontGuide) {
    AlertDialog(
      onDismissRequest = { showFontGuide = false },
      title = { Text("Android Emoji Rendering Guide") },
      text = {
        Text(
          "1. Official WhatsApp on Android uses its own built-in emoji asset set or the Android OS NotoColorEmoji font.\n\n" +
            "2. Some OEM devices (e.g., Samsung One UI / Xiaomi MIUI Themes) allow installing licensed third-party font packs via system Theme Stores without root.\n\n" +
            "3. WA Glass Studio never performs root modifications or system file injection.",
        )
      },
      confirmButton = { TextButton(onClick = { showFontGuide = false }) { Text("Got It") } },
    )
  }
}
