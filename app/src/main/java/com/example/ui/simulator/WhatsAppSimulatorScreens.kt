package com.example.ui.simulator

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.AttachmentPreviewType
import com.example.simulator.CallDirection
import com.example.simulator.SimCallEntry
import com.example.simulator.SimChatThread
import com.example.simulator.SimContact
import com.example.simulator.SimMessage
import com.example.simulator.SimStatusUpdate
import com.example.simulator.SimulatorSeedData
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.toComposeColor
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.WallpaperSurfaceLayer

@Composable
fun SimChatsScreen(
  mode: ModeThemeConfig,
  chats: List<SimChatThread>,
  onOpenChat: (String) -> Unit,
  onOpenContacts: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedChatId by remember { mutableStateOf<String?>(null) }
  val filtered =
    remember(chats, searchQuery) {
      if (searchQuery.isBlank()) chats
      else
        chats.filter {
          it.title.contains(searchQuery, ignoreCase = true) ||
            it.lastMessage.contains(searchQuery, ignoreCase = true)
        }
    }

  Box(modifier = Modifier.fillMaxSize().background(mode.chatList.backgroundColor.toComposeColor())) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header
      LiquidGlassSurface(
        glass = mode.header.glass,
        shape = mode.header.shape.toComposeShape(14f),
        modifier = Modifier.fillMaxWidth().testTag("sim_chats_header"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier =
                Modifier
                  .size(34.dp)
                  .clip(mode.header.avatarShape.toComposeShape(10f))
                  .background(mode.global.accentColor.toComposeColor()),
              contentAlignment = Alignment.Center,
            ) {
              Text("ME", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Column {
              Text(
                text = "Chats",
                color = mode.header.textColor.toComposeColor(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "SIMULATED PREVIEW",
                color = mode.global.secondaryTextColor.toComposeColor(),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
              modifier =
                Modifier
                  .size(36.dp)
                  .clip(mode.controls.iconButtonShape.toComposeShape(10f))
                  .background(mode.controls.iconButtonColor.toComposeColor())
                  .clickable { },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Filled.CameraAlt,
                contentDescription = "Camera preview",
                tint = mode.header.actionIconColor.toComposeColor(),
                modifier = Modifier.size(18.dp),
              )
            }
            Box(
              modifier =
                Modifier
                  .size(36.dp)
                  .clip(mode.controls.iconButtonShape.toComposeShape(10f))
                  .background(mode.controls.iconButtonColor.toComposeColor())
                  .clickable { onOpenContacts() },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Filled.Add,
                contentDescription = "New simulated chat",
                tint = mode.header.actionIconColor.toComposeColor(),
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }
      }

      // Search Field (uses controls.searchBarShape independently!)
      Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(mode.controls.searchBarShape.toComposeShape(14f))
              .background(mode.controls.searchBackgroundColor.toComposeColor())
              .padding(horizontal = 14.dp, vertical = 10.dp)
              .testTag("sim_search_bar"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Filled.Search,
            contentDescription = "Search chats",
            tint = mode.controls.searchTextColor.toComposeColor(),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
              Text(
                text = "Ask or Search Chats...",
                color = mode.controls.searchTextColor.toComposeColor(),
                fontSize = 14.sp,
              )
            }
            BasicTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              singleLine = true,
              textStyle = TextStyle(color = mode.global.primaryTextColor.toComposeColor(), fontSize = 14.sp),
              cursorBrush = SolidColor(mode.global.accentColor.toComposeColor()),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(mode.chatList.rowSpacingDp.dp),
      ) {
        items(filtered, key = { it.id }) { chat ->
          val isSelected = selectedChatId == chat.id
          val rowBg =
            if (isSelected) mode.chatList.selectedChatBackgroundColor.toComposeColor()
            else Color.Transparent
          Column {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(mode.chatList.rowCardShape.toComposeShape(14f))
                  .background(rowBg)
                  .clickable {
                    selectedChatId = chat.id
                    onOpenChat(chat.id)
                  }
                  .padding(horizontal = 8.dp, vertical = 8.dp)
                  .testTag("sim_chat_row_${chat.id}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(mode.chatList.avatarSizeDp.dp)
                    .clip(mode.chatList.avatarShape.toComposeShape(14f))
                    .background(chat.avatarTintHex.toComposeColor()),
                contentAlignment = Alignment.Center,
              ) {
                if (chat.isGroup) {
                  Icon(Icons.Filled.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                } else {
                  Text(chat.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = chat.title,
                    color = mode.chatList.contactNameColor.toComposeColor(),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = chat.timestamp,
                    color =
                      if (chat.unreadCount > 0) mode.chatList.unreadBadgeColor.toComposeColor()
                      else mode.chatList.timestampColor.toComposeColor(),
                    fontSize = 11.5.sp,
                  )
                }
                Spacer(Modifier.height(3.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = chat.lastMessage,
                    color = mode.chatList.messagePreviewColor.toComposeColor(),
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    if (chat.isMuted) {
                      Icon(
                        Icons.Filled.VolumeOff,
                        contentDescription = "Muted",
                        tint = mode.chatList.timestampColor.toComposeColor(),
                        modifier = Modifier.size(14.dp),
                      )
                    }
                    if (chat.isPinned) {
                      Icon(
                        Icons.Filled.PushPin,
                        contentDescription = "Pinned",
                        tint = mode.chatList.timestampColor.toComposeColor(),
                        modifier = Modifier.size(14.dp),
                      )
                    }
                    if (chat.unreadCount > 0) {
                      Box(
                        modifier =
                          Modifier
                            .clip(mode.chatList.unreadBadgeShape.toComposeShape(8f))
                            .background(mode.chatList.unreadBadgeColor.toComposeColor())
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = chat.unreadCount.toString(),
                          color = mode.chatList.unreadBadgeTextColor.toComposeColor(),
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                    }
                  }
                }
              }
            }
            if (mode.chatList.showDividers) {
              HorizontalDivider(
                color = mode.global.dividerColor.toComposeColor(),
                modifier = Modifier.padding(start = 68.dp),
              )
            }
          }
        }
      }
    }

    // Floating Action Button (uses controls.fabShape independently!)
    Box(
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(16.dp)
          .size(52.dp)
          .shadow(8.dp, mode.controls.fabShape.toComposeShape(16f))
          .clip(mode.controls.fabShape.toComposeShape(16f))
          .background(mode.controls.fabColor.toComposeColor())
          .clickable { onOpenContacts() }
          .testTag("sim_chats_fab"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        Icons.Filled.Add,
        contentDescription = "New Chat",
        tint = mode.controls.fabIconColor.toComposeColor(),
      )
    }
  }
}

@Composable
fun SimConversationScreen(
  mode: ModeThemeConfig,
  thread: SimChatThread,
  isGroup: Boolean,
  isTyping: Boolean,
  recentEmojis: List<String>,
  showQuickReactions: Boolean,
  onBack: () -> Unit,
  onSendMessage: (String) -> Unit,
  onSendAttachment: (AttachmentPreviewType, String) -> Unit,
  onToggleTyping: () -> Unit,
  onEmojiUsed: (String) -> Unit,
) {
  var draftText by remember { mutableStateOf("") }
  var showEmojiBar by remember { mutableStateOf(false) }
  var showAttachSheet by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()

  LaunchedEffect(thread.messages.size) {
    if (thread.messages.isNotEmpty()) {
      listState.animateScrollToItem(thread.messages.size - 1)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Active Wallpaper Background Layer
    WallpaperSurfaceLayer(wallpaper = mode.wallpaper, modifier = Modifier.fillMaxSize())

    Column(modifier = Modifier.fillMaxSize()) {
      // Conversation Liquid Glass Header
      LiquidGlassSurface(
        glass = mode.header.glass,
        shape = mode.header.shape.toComposeShape(14f),
        modifier = Modifier.fillMaxWidth().testTag("sim_conversation_header"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Chats",
              tint = mode.header.backIconColor.toComposeColor(),
            )
          }
          Box(
            modifier =
              Modifier
                .size(38.dp)
                .clip(mode.header.avatarShape.toComposeShape(10f))
                .background(thread.avatarTintHex.toComposeColor()),
            contentAlignment = Alignment.Center,
          ) {
            Text(thread.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f).clickable { onToggleTyping() }) {
            Text(
              text = thread.title,
              color = mode.header.textColor.toComposeColor(),
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isTyping) "typing..." else "${thread.onlineStatus} • tap to toggle typing",
              color =
                if (isTyping) mode.global.accentColor.toComposeColor()
                else mode.global.secondaryTextColor.toComposeColor(),
              fontSize = 11.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(onClick = { }, modifier = Modifier.size(38.dp)) {
            Icon(
              Icons.Filled.Videocam,
              contentDescription = "Video call preview",
              tint = mode.header.actionIconColor.toComposeColor(),
              modifier = Modifier.size(21.dp),
            )
          }
          IconButton(onClick = { }, modifier = Modifier.size(38.dp)) {
            Icon(
              Icons.Filled.Call,
              contentDescription = "Voice call preview",
              tint = mode.header.actionIconColor.toComposeColor(),
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      // Messages List
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Surface(
              color = mode.navigation.glass.surfaceTintHex.toComposeColor().copy(alpha = 0.72f),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "Today • Simulated Conversation",
                color = mode.global.secondaryTextColor.toComposeColor(),
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }
          }
        }
        items(thread.messages, key = { it.id }) { msg ->
          SimMessageBubbleItem(
            msg = msg,
            mode = mode,
            showSenderName = isGroup && !msg.isOutgoing,
            showQuickReactions = showQuickReactions,
          )
        }
        if (isTyping) {
          item {
            val inCfg = mode.incomingBubble
            Box(
              modifier =
                Modifier
                  .clip(inCfg.shape.toComposeShape(16f))
                  .background(inCfg.backgroundColor.toComposeColor())
                  .border(
                    inCfg.borderWidthDp.dp,
                    inCfg.borderColor.toComposeColor(),
                    inCfg.shape.toComposeShape(16f),
                  )
                  .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text("•••", color = inCfg.timestampColor.toComposeColor(), fontWeight = FontWeight.Bold)
            }
          }
        }
        item { Spacer(Modifier.height(4.dp)) }
      }

      // Quick Emoji Strip when toggled
      if (showEmojiBar) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(mode.composer.backgroundColor.toComposeColor().copy(alpha = 0.92f))
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          recentEmojis.forEach { emoji ->
            Text(
              text = emoji,
              fontSize = 22.sp,
              modifier =
                Modifier.clickable {
                  draftText += emoji
                  onEmojiUsed(emoji)
                },
            )
          }
        }
      }

      // Attachment Quick Actions
      if (showAttachSheet) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(mode.composer.backgroundColor.toComposeColor().copy(alpha = 0.94f))
              .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          TextButton(onClick = {
            onSendAttachment(AttachmentPreviewType.IMAGE, "Shared photo preview 📷")
            showAttachSheet = false
          }) {
            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Photo")
          }
          TextButton(onClick = {
            onSendAttachment(AttachmentPreviewType.AUDIO, "Voice message (0:14)")
            showAttachSheet = false
          }) {
            Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Audio")
          }
        }
      }

      // Liquid Glass Message Composer
      Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)) {
        val comp = mode.composer
        val compShape = comp.shape.toComposeShape(comp.glass.cornerRadiusDp)
        LiquidGlassSurface(
          glass = comp.glass.copy(surfaceTintHex = comp.backgroundColor),
          shape = compShape,
          elevation = (comp.shadowIntensity * 16f).dp,
          modifier =
            Modifier
              .fillMaxWidth()
              .border(comp.borderWidthDp.dp, comp.borderColor.toComposeColor(), compShape)
              .testTag("sim_composer_bar"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { showAttachSheet = !showAttachSheet }, modifier = Modifier.size(38.dp)) {
              Icon(
                Icons.Filled.Add,
                contentDescription = "Attachments",
                tint = comp.attachmentIconColor.toComposeColor(),
              )
            }
            Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
              if (draftText.isEmpty()) {
                Text("Message", color = comp.placeholderColor.toComposeColor(), fontSize = 14.5.sp)
              }
              BasicTextField(
                value = draftText,
                onValueChange = { draftText = it },
                textStyle = TextStyle(color = comp.inputTextColor.toComposeColor(), fontSize = 14.5.sp),
                cursorBrush = SolidColor(mode.global.accentColor.toComposeColor()),
                modifier = Modifier.fillMaxWidth().testTag("sim_composer_input"),
              )
            }
            IconButton(onClick = { showEmojiBar = !showEmojiBar }, modifier = Modifier.size(36.dp)) {
              Icon(
                Icons.Filled.EmojiEmotions,
                contentDescription = "Emoji picker",
                tint = comp.cameraIconColor.toComposeColor(),
                modifier = Modifier.size(20.dp),
              )
            }
            if (draftText.isBlank()) {
              IconButton(
                onClick = { onSendAttachment(AttachmentPreviewType.IMAGE, "Snapshot preview 📸") },
                modifier = Modifier.size(36.dp),
              ) {
                Icon(
                  Icons.Filled.CameraAlt,
                  contentDescription = "Camera",
                  tint = comp.cameraIconColor.toComposeColor(),
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = { onSendAttachment(AttachmentPreviewType.AUDIO, "Voice note (0:08)") },
                modifier = Modifier.size(36.dp),
              ) {
                Icon(
                  Icons.Filled.Mic,
                  contentDescription = "Voice message",
                  tint = comp.micIconColor.toComposeColor(),
                  modifier = Modifier.size(20.dp),
                )
              }
            } else {
              Box(
                modifier =
                  Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(mode.global.accentColor.toComposeColor())
                    .clickable {
                      onSendMessage(draftText)
                      draftText = ""
                    }
                    .testTag("sim_send_button"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send simulated message",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SimMessageBubbleItem(
  msg: SimMessage,
  mode: ModeThemeConfig,
  showSenderName: Boolean,
  showQuickReactions: Boolean,
) {
  val isOut = msg.isOutgoing
  val bubbleShape =
    if (isOut) mode.outgoingBubble.shape.toComposeShape(17f)
    else mode.incomingBubble.shape.toComposeShape(17f)
  val bgColor =
    if (isOut) mode.outgoingBubble.backgroundColor.toComposeColor()
    else mode.incomingBubble.backgroundColor.toComposeColor()
  val textColor =
    if (isOut) mode.outgoingBubble.textColor.toComposeColor()
    else mode.incomingBubble.textColor.toComposeColor()
  val timeColor =
    if (isOut) mode.outgoingBubble.timestampColor.toComposeColor()
    else mode.incomingBubble.timestampColor.toComposeColor()
  val borderColor =
    if (isOut) mode.outgoingBubble.borderColor.toComposeColor()
    else mode.incomingBubble.borderColor.toComposeColor()
  val borderWidth =
    if (isOut) mode.outgoingBubble.borderWidthDp.dp else mode.incomingBubble.borderWidthDp.dp
  val shadowDp =
    if (isOut) (mode.outgoingBubble.shadowIntensity * 12f).dp
    else (mode.incomingBubble.shadowIntensity * 12f).dp

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isOut) Alignment.End else Alignment.Start,
  ) {
    Box(
      modifier =
        Modifier
          .widthIn(max = 290.dp)
          .shadow(shadowDp, bubbleShape, clip = false)
          .clip(bubbleShape)
          .background(bgColor)
          .border(borderWidth, borderColor, bubbleShape)
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag(if (isOut) "sim_outgoing_bubble" else "sim_incoming_bubble"),
    ) {
      Column {
        if (showSenderName) {
          Text(
            text = msg.senderName,
            color = mode.global.accentColor.toComposeColor(),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(Modifier.height(2.dp))
        }
        if (msg.replyToSender != null && msg.replyToSnippet != null) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.08f))
                .padding(horizontal = 8.dp, vertical = 5.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .width(3.dp)
                  .height(28.dp)
                  .background(mode.global.accentColor.toComposeColor(), RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(7.dp))
            Column {
              Text(
                msg.replyToSender,
                color = mode.global.accentColor.toComposeColor(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                msg.replyToSnippet,
                color = textColor.copy(alpha = 0.78f),
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(Modifier.height(5.dp))
        }
        when (msg.attachmentType) {
          AttachmentPreviewType.IMAGE -> {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(110.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(mode.global.accentColor.toComposeColor().copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  Icons.Filled.Image,
                  contentDescription = "Photo attachment placeholder",
                  tint = mode.global.accentColor.toComposeColor(),
                  modifier = Modifier.size(30.dp),
                )
                Text("Image Attachment Preview", color = textColor, fontSize = 11.5.sp)
              }
            }
            Spacer(Modifier.height(5.dp))
          }
          AttachmentPreviewType.AUDIO -> {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(mode.global.accentColor.toComposeColor()),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Audio", tint = Color.White, modifier = Modifier.size(18.dp))
              }
              Icon(
                Icons.Filled.GraphicEq,
                contentDescription = "Audio waveform",
                tint = textColor.copy(alpha = 0.75f),
                modifier = Modifier.weight(1f).height(22.dp),
              )
              Text("0:14", color = timeColor, fontSize = 11.sp)
            }
          }
          AttachmentPreviewType.NONE -> Unit
        }

        Text(text = msg.text, color = textColor, fontSize = 14.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(2.dp))
        Row(
          modifier = Modifier.align(Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(text = msg.timestamp, color = timeColor, fontSize = 10.5.sp)
          if (isOut) {
            Icon(
              imageVector = if (msg.isRead) Icons.Filled.DoneAll else Icons.Filled.Check,
              contentDescription = "Read receipt",
              tint =
                if (msg.isRead) mode.outgoingBubble.readReceiptColor.toComposeColor()
                else timeColor,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
    if (showQuickReactions && msg.reactionEmoji != null) {
      Surface(
        shape = CircleShape,
        color = mode.incomingBubble.backgroundColor.toComposeColor(),
        tonalElevation = 2.dp,
        modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp),
      ) {
        Text(msg.reactionEmoji, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
      }
    }
  }
}

@Composable
fun SimUpdatesScreen(mode: ModeThemeConfig) {
  val st = mode.statusUpdates
  var activeStatus by remember { mutableStateOf<SimStatusUpdate?>(null) }
  var followedIds by remember { mutableStateOf(setOf("ch1")) }

  Column(modifier = Modifier.fillMaxSize().background(st.backgroundColor.toComposeColor())) {
    LiquidGlassSurface(glass = mode.header.glass, shape = mode.header.shape.toComposeShape(14f)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Updates", color = mode.header.textColor.toComposeColor(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Icon(Icons.Filled.Search, contentDescription = "Search updates", tint = mode.header.actionIconColor.toComposeColor())
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        Spacer(Modifier.height(6.dp))
        Text("Status", color = st.textColor.toComposeColor(), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SimulatorSeedData.statuses.forEach { item ->
            val ringCol = if (item.isViewed) st.viewedRingColor.toComposeColor() else st.ringColor.toComposeColor()
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.clickable { activeStatus = item },
            ) {
              Box(
                modifier =
                  Modifier
                    .size(58.dp)
                    .border(2.5.dp, ringCol, st.ringShape.toComposeShape(16f))
                    .padding(4.dp)
                    .clip(st.ringShape.toComposeShape(14f))
                    .background(st.iconColor.toComposeColor().copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(item.initials, color = st.textColor.toComposeColor(), fontWeight = FontWeight.Bold)
              }
              Spacer(Modifier.height(4.dp))
              Text(item.name.take(9), color = st.textColor.toComposeColor(), fontSize = 11.sp, maxLines = 1)
            }
          }
        }
      }

      item {
        Spacer(Modifier.height(6.dp))
        Text("Channels", color = st.textColor.toComposeColor(), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
      }

      items(SimulatorSeedData.channels, key = { it.id }) { ch ->
        val isFollowing = ch.id in followedIds
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(st.channelCardShape.toComposeShape(16f))
              .background(st.channelCardBackgroundColor.toComposeColor())
              .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(st.iconColor.toComposeColor().copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Filled.Verified, contentDescription = null, tint = st.iconColor.toComposeColor())
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(ch.name, color = st.textColor.toComposeColor(), fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
              if (ch.unreadCount > 0) {
                Box(
                  modifier =
                    Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(st.unreadIndicatorColor.toComposeColor()),
                )
              }
            }
            Text(ch.latestPost, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(ch.followers, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 11.sp)
          }
          TextButton(onClick = {
            followedIds = if (isFollowing) followedIds - ch.id else followedIds + ch.id
          }) {
            Text(if (isFollowing) "Following" else "Follow", color = st.iconColor.toComposeColor())
          }
        }
      }
      item { Spacer(Modifier.height(8.dp)) }
    }
  }

  activeStatus?.let { status ->
    AlertDialog(
      onDismissRequest = { activeStatus = null },
      title = { Text("${status.name} • ${status.timeAgo}") },
      text = { Text(status.caption) },
      confirmButton = { TextButton(onClick = { activeStatus = null }) { Text("Close") } },
    )
  }
}

@Composable
fun SimCallsScreen(mode: ModeThemeConfig) {
  val calls = mode.calls
  var activeCall by remember { mutableStateOf<SimCallEntry?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(calls.backgroundColor.toComposeColor())) {
    LiquidGlassSurface(glass = mode.header.glass, shape = mode.header.shape.toComposeShape(14f)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Calls", color = mode.header.textColor.toComposeColor(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Icon(Icons.Filled.Call, contentDescription = "Calls", tint = mode.header.actionIconColor.toComposeColor())
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(SimulatorSeedData.calls, key = { it.id }) { entry ->
        val dirIcon =
          when (entry.direction) {
            CallDirection.INCOMING -> Icons.Filled.CallReceived
            CallDirection.OUTGOING -> Icons.Filled.CallMade
            CallDirection.MISSED -> Icons.Filled.CallMissed
          }
        val dirColor =
          when (entry.direction) {
            CallDirection.INCOMING -> calls.incomingIconColor.toComposeColor()
            CallDirection.OUTGOING -> calls.outgoingIconColor.toComposeColor()
            CallDirection.MISSED -> calls.missedIndicatorColor.toComposeColor()
          }
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(calls.rowShape.toComposeShape(14f))
              .background(mode.global.surfaceColor.toComposeColor().copy(alpha = 0.65f))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(dirColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
          ) {
            Text(entry.initials, color = calls.contactTextColor.toComposeColor(), fontWeight = FontWeight.Bold)
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              entry.name,
              color =
                if (entry.direction == CallDirection.MISSED) calls.missedIndicatorColor.toComposeColor()
                else calls.contactTextColor.toComposeColor(),
              fontWeight = FontWeight.SemiBold,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Icon(dirIcon, contentDescription = null, tint = dirColor, modifier = Modifier.size(14.dp))
              Text(entry.timestamp, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 12.sp)
            }
          }
          Box(
            modifier =
              Modifier
                .size(38.dp)
                .clip(calls.callButtonShape.toComposeShape(12f))
                .background(calls.callButtonColor.toComposeColor())
                .clickable { activeCall = entry },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (entry.isVideo) Icons.Filled.Videocam else Icons.Filled.Call,
              contentDescription = "Start simulated call",
              tint = if (entry.isVideo) calls.videoControlColor.toComposeColor() else calls.callButtonIconColor.toComposeColor(),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }

  activeCall?.let { call ->
    AlertDialog(
      onDismissRequest = { activeCall = null },
      title = { Text("Simulated ${if (call.isVideo) "Video" else "Voice"} Call") },
      text = { Text("Previewing call UI theme with ${call.name}. No real call is placed.") },
      confirmButton = { TextButton(onClick = { activeCall = null }) { Text("End Preview") } },
    )
  }
}

@Composable
fun SimContactsScreen(
  mode: ModeThemeConfig,
  contacts: List<SimContact>,
  onBack: () -> Unit,
  onAddContact: (String, String, String) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var showNewContactDialog by remember { mutableStateOf(false) }

  val filtered =
    remember(contacts, query) {
      if (query.isBlank()) contacts
      else contacts.filter { it.name.contains(query, ignoreCase = true) || it.about.contains(query, ignoreCase = true) }
    }

  Column(modifier = Modifier.fillMaxSize().background(mode.global.backgroundColor.toComposeColor())) {
    LiquidGlassSurface(glass = mode.header.glass, shape = mode.header.shape.toComposeShape(14f)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mode.header.backIconColor.toComposeColor())
        }
        Column(modifier = Modifier.weight(1f)) {
          Text("Select Contact", color = mode.header.textColor.toComposeColor(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
          Text("${contacts.size} simulated contacts", color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 11.5.sp)
        }
        IconButton(onClick = { showNewContactDialog = true }) {
          Icon(Icons.Filled.PersonAdd, contentDescription = "New Contact", tint = mode.header.actionIconColor.toComposeColor())
        }
      }
    }

    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(12.dp)
          .clip(mode.controls.searchBarShape.toComposeShape(14f))
          .background(mode.controls.searchBackgroundColor.toComposeColor())
          .padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Filled.Search, contentDescription = null, tint = mode.controls.searchTextColor.toComposeColor(), modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Box(modifier = Modifier.weight(1f)) {
        if (query.isEmpty()) Text("Search contacts...", color = mode.controls.searchTextColor.toComposeColor(), fontSize = 13.5.sp)
        BasicTextField(
          value = query,
          onValueChange = { query = it },
          singleLine = true,
          textStyle = TextStyle(color = mode.global.primaryTextColor.toComposeColor(), fontSize = 13.5.sp),
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(filtered, key = { it.id }) { contact ->
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(mode.chatList.rowCardShape.toComposeShape(14f))
              .padding(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .size(44.dp)
                .clip(mode.chatList.avatarShape.toComposeShape(12f))
                .background(mode.global.accentColor.toComposeColor().copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Text(contact.initials, color = mode.global.accentColor.toComposeColor(), fontWeight = FontWeight.Bold)
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(contact.name, color = mode.global.primaryTextColor.toComposeColor(), fontWeight = FontWeight.SemiBold)
            Text(contact.about, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }
  }

  if (showNewContactDialog) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showNewContactDialog = false },
      title = { Text("New Contact Preview") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
          OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (simulated)") }, singleLine = true)
          OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("About") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          onAddContact(name, phone, about)
          showNewContactDialog = false
        }) { Text("Add") }
      },
      dismissButton = { TextButton(onClick = { showNewContactDialog = false }) { Text("Cancel") } },
    )
  }
}

@Composable
fun SimCommunitiesScreen(mode: ModeThemeConfig) {
  Column(modifier = Modifier.fillMaxSize().background(mode.global.backgroundColor.toComposeColor())) {
    LiquidGlassSurface(glass = mode.header.glass, shape = mode.header.shape.toComposeShape(14f)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Communities", color = mode.header.textColor.toComposeColor(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Icon(Icons.Filled.Group, contentDescription = null, tint = mode.header.actionIconColor.toComposeColor())
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(SimulatorSeedData.communities, key = { it.id }) { comm ->
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(mode.settingsPage.sectionShape.toComposeShape(mode.settingsPage.sectionCornerRadiusDp))
              .background(mode.settingsPage.sectionBackgroundColor.toComposeColor())
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier =
                Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(mode.global.accentColor.toComposeColor().copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Group, contentDescription = null, tint = mode.global.accentColor.toComposeColor())
            }
            Column {
              Text(comm.name, color = mode.global.primaryTextColor.toComposeColor(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
              Text(comm.memberCount, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 12.sp)
            }
          }
          Text(
            text = comm.announcement,
            color = mode.global.primaryTextColor.toComposeColor(),
            fontSize = 13.sp,
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(mode.global.accentColor.toComposeColor().copy(alpha = 0.1f))
                .padding(10.dp),
          )
          comm.groups.forEach { grp ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Box(
                modifier = Modifier.size(8.dp).clip(CircleShape).background(mode.global.accentColor.toComposeColor()),
              )
              Text(grp, color = mode.global.secondaryTextColor.toComposeColor(), fontSize = 13.sp)
            }
          }
        }
      }
    }
  }
}

@Composable
fun SimSettingsScreen(mode: ModeThemeConfig) {
  val sp = mode.settingsPage
  var detailTopic by remember { mutableStateOf<String?>(null) }

  val rows: List<Triple<String, String, ImageVector>> =
    listOf(
      Triple("Account", "Security notifications, passkeys, email", Icons.Filled.Key),
      Triple("Privacy", "Last seen, profile photo, disappearing messages", Icons.Filled.Lock),
      Triple("Chats", "Theme preview, wallpapers, chat history", Icons.Filled.Image),
      Triple("Notifications", "Message, group & call tones", Icons.Filled.Notifications),
      Triple("Storage and data", "Network usage, auto-download", Icons.Filled.Storage),
      Triple("Accessibility", "Increase contrast, animation", Icons.Filled.AccessibilityNew),
      Triple("App language", "English (device's language)", Icons.Filled.Language),
      Triple("Help", "Help center, contact us, privacy policy", Icons.Filled.HelpOutline),
    )

  Column(modifier = Modifier.fillMaxSize().background(sp.backgroundColor.toComposeColor())) {
    LiquidGlassSurface(glass = mode.header.glass, shape = mode.header.shape.toComposeShape(14f)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Settings", color = mode.header.textColor.toComposeColor(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(sp.profileCardShape.toComposeShape(sp.sectionCornerRadiusDp))
              .background(sp.profileCardBackgroundColor.toComposeColor())
              .clickable { detailTopic = "Profile Preview" }
              .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.size(54.dp).clip(CircleShape).background(sp.iconColor.toComposeColor()),
            contentAlignment = Alignment.Center,
          ) {
            Text("YO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
          }
          Spacer(Modifier.width(14.dp))
          Column {
            Text("Studio Designer", color = sp.titleColor.toComposeColor(), fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Designing iOS 26 Liquid Glass themes ✨", color = sp.descriptionColor.toComposeColor(), fontSize = 13.sp)
          }
        }
      }

      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(sp.sectionShape.toComposeShape(sp.sectionCornerRadiusDp))
              .background(sp.sectionBackgroundColor.toComposeColor()),
        ) {
          rows.forEachIndexed { idx, (title, desc, icon) ->
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .background(sp.rowBackgroundColor.toComposeColor())
                  .clickable { detailTopic = title }
                  .padding(horizontal = 14.dp, vertical = 11.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(icon, contentDescription = null, tint = sp.iconColor.toComposeColor(), modifier = Modifier.size(21.dp))
              Spacer(Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(title, color = sp.titleColor.toComposeColor(), fontWeight = FontWeight.Medium, fontSize = 14.5.sp)
                Text(desc, color = sp.descriptionColor.toComposeColor(), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
            if (idx < rows.lastIndex) {
              HorizontalDivider(color = sp.dividerColor.toComposeColor(), modifier = Modifier.padding(start = 49.dp))
            }
          }
        }
      }
    }
  }

  detailTopic?.let { topic ->
    AlertDialog(
      onDismissRequest = { detailTopic = null },
      title = { Text("Simulated: $topic") },
      text = { Text("This demonstrates how your custom Settings section colors, dividers, icons, and corner shapes look inside WhatsApp iOS 26.") },
      confirmButton = { TextButton(onClick = { detailTopic = null }) { Text("Done") } },
    )
  }
}
