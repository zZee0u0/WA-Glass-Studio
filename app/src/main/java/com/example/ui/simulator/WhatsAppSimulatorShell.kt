package com.example.ui.simulator

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.StudioUiState
import com.example.simulator.AttachmentPreviewType
import com.example.simulator.SimulatorScreen
import com.example.themeengine.AppearanceMode
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.toComposeColor
import com.example.ui.components.LiquidGlassSurface

@Composable
fun LivePreviewScreen(
  uiState: StudioUiState,
  onSelectSimScreen: (SimulatorScreen) -> Unit,
  onToggleLightDark: () -> Unit,
  onResetPreview: () -> Unit,
  onOpenChat: (String) -> Unit,
  onSendMessage: (String) -> Unit,
  onSendAttachment: (AttachmentPreviewType, String) -> Unit,
  onToggleTyping: () -> Unit,
  onAddContact: (String, String, String) -> Unit,
  onRecentEmojiUsed: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val mode = uiState.activeModeConfig
  val isDark = uiState.effectiveDarkMode

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Simulator Toolbar
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Interactive Simulator", style = MaterialTheme.typography.titleMedium)
        Text(
          text = "Preview only • ${uiState.activeTheme.name} (${if (isDark) "Dark" else "Light"})",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onToggleLightDark,
          modifier = Modifier.testTag("sim_toggle_mode"),
        ) {
          Icon(
            imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = "Toggle Light or Dark preview",
          )
        }
        TextButton(
          onClick = onResetPreview,
          modifier = Modifier.testTag("sim_reset_preview"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Reset")
        }
      }
    }

    // Screen Selector Chips
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SimulatorScreen.entries.forEach { screen ->
        FilterChip(
          selected = uiState.simulatorScreen == screen,
          onClick = { onSelectSimScreen(screen) },
          modifier = Modifier.testTag("sim_tab_${screen.name.lowercase()}"),
          label = { Text(screen.label, fontSize = 12.sp) },
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Simulated iPhone WhatsApp Frame
    Box(
      modifier =
        Modifier
          .weight(1f)
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .padding(bottom = 8.dp)
          .clip(RoundedCornerShape(30.dp))
          .border(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            shape = RoundedCornerShape(30.dp),
          )
          .background(mode.global.backgroundColor.toComposeColor()),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Simulated WhatsApp Screen Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          when (uiState.simulatorScreen) {
            SimulatorScreen.CHATS ->
              SimChatsScreen(
                mode = mode,
                chats = uiState.simulatorChats,
                onOpenChat = onOpenChat,
                onOpenContacts = { onSelectSimScreen(SimulatorScreen.CONTACTS) },
              )
            SimulatorScreen.CHAT_DETAIL -> {
              val singleChat =
                uiState.simulatorChats.firstOrNull { !it.isGroup && it.id == uiState.activeSimChatId }
                  ?: uiState.simulatorChats.first { !it.isGroup }
              SimConversationScreen(
                mode = mode,
                thread = singleChat,
                isGroup = false,
                isTyping = uiState.isSimTyping,
                recentEmojis = uiState.activeTheme.emojiStudio.recentEmojis,
                showQuickReactions = uiState.activeTheme.emojiStudio.showQuickReactions,
                onBack = { onSelectSimScreen(SimulatorScreen.CHATS) },
                onSendMessage = onSendMessage,
                onSendAttachment = onSendAttachment,
                onToggleTyping = onToggleTyping,
                onEmojiUsed = onRecentEmojiUsed,
              )
            }
            SimulatorScreen.GROUP_CHAT -> {
              val groupChat =
                uiState.simulatorChats.firstOrNull { it.isGroup && it.id == uiState.activeSimChatId }
                  ?: uiState.simulatorChats.first { it.isGroup }
              SimConversationScreen(
                mode = mode,
                thread = groupChat,
                isGroup = true,
                isTyping = uiState.isSimTyping,
                recentEmojis = uiState.activeTheme.emojiStudio.recentEmojis,
                showQuickReactions = uiState.activeTheme.emojiStudio.showQuickReactions,
                onBack = { onSelectSimScreen(SimulatorScreen.CHATS) },
                onSendMessage = onSendMessage,
                onSendAttachment = onSendAttachment,
                onToggleTyping = onToggleTyping,
                onEmojiUsed = onRecentEmojiUsed,
              )
            }
            SimulatorScreen.UPDATES -> SimUpdatesScreen(mode = mode)
            SimulatorScreen.CALLS -> SimCallsScreen(mode = mode)
            SimulatorScreen.CONTACTS ->
              SimContactsScreen(
                mode = mode,
                contacts = uiState.simContacts,
                onBack = { onSelectSimScreen(SimulatorScreen.CHATS) },
                onAddContact = onAddContact,
              )
            SimulatorScreen.COMMUNITIES -> SimCommunitiesScreen(mode = mode)
            SimulatorScreen.SETTINGS -> SimSettingsScreen(mode = mode)
          }
        }

        // Simulated iOS 26 WhatsApp Floating Bottom Tab Bar (hidden inside active chat thread just like iOS WhatsApp)
        val showWaTabBar =
          uiState.simulatorScreen != SimulatorScreen.CHAT_DETAIL &&
            uiState.simulatorScreen != SimulatorScreen.GROUP_CHAT
        AnimatedVisibility(visible = showWaTabBar) {
          SimWhatsAppBottomNav(
            mode = mode,
            currentScreen = uiState.simulatorScreen,
            onSelect = onSelectSimScreen,
          )
        }
      }
    }
  }
}

@Composable
private fun SimWhatsAppBottomNav(
  mode: ModeThemeConfig,
  currentScreen: SimulatorScreen,
  onSelect: (SimulatorScreen) -> Unit,
) {
  val nav = mode.navigation
  val items =
    listOf(
      Triple(SimulatorScreen.UPDATES, "Updates", Icons.Filled.DonutLarge),
      Triple(SimulatorScreen.CALLS, "Calls", Icons.Filled.Call),
      Triple(SimulatorScreen.COMMUNITIES, "Communities", Icons.Filled.Groups),
      Triple(SimulatorScreen.CHATS, "Chats", Icons.Filled.ChatBubble),
      Triple(SimulatorScreen.SETTINGS, "Settings", Icons.Filled.Settings),
    )
  Box(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      glass = nav.glass,
      shape = nav.barShape.toComposeShape(nav.glass.cornerRadiusDp),
      elevation = nav.elevationDp.dp,
      modifier = Modifier.fillMaxWidth().testTag("sim_wa_nav_bar"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEach { (screen, label, icon) ->
          val active = currentScreen == screen
          val tint = if (active) nav.activeIconColor.toComposeColor() else nav.iconColor.toComposeColor()
          val bg = if (active) nav.selectedIndicatorColor.toComposeColor() else Color.Transparent
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(nav.indicatorShape.toComposeShape(14f))
                .background(bg)
                .clickable { onSelect(screen) }
                .padding(vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
            Text(
              text = label,
              color = tint,
              fontSize = 9.5.sp,
              fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
