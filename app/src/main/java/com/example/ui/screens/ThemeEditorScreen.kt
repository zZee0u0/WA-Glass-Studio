package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.EditorCategory
import com.example.StudioUiState
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.toComposeColor
import com.example.ui.components.ColorPickerRow
import com.example.ui.components.ComponentShapeSelector
import com.example.ui.components.GlassMaterialInspector
import com.example.ui.components.LabeledSlider
import com.example.ui.components.LiquidGlassSurface

@Composable
fun ThemeEditorScreen(
  uiState: StudioUiState,
  onSelectCategory: (EditorCategory) -> Unit,
  onSetEditorDark: (Boolean) -> Unit,
  onUpdateMode: (Boolean, (ModeThemeConfig) -> ModeThemeConfig) -> Unit,
  onSaveThemeAs: (String) -> Unit,
  onResetToPreset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDarkTarget = uiState.editorTargetIsDark
  val mode = uiState.activeEditorModeConfig
  var showSaveDialog by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().padding(horizontal = 14.dp)) {
    // Top Header + Save/Reset
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Theme Editor", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "${uiState.activeTheme.name} • ${if (isDarkTarget) "Dark" else "Light"} Config",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = onResetToPreset, modifier = Modifier.testTag("editor_reset_btn")) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Reset")
        }
        Button(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("editor_save_btn")) {
          Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Save")
        }
      }
    }

    // Isolated Light vs Dark Editor Switch
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = !isDarkTarget,
        onClick = { onSetEditorDark(false) },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        icon = { Icon(Icons.Filled.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("editor_mode_light"),
      ) {
        Text("Light Mode")
      }
      SegmentedButton(
        selected = isDarkTarget,
        onClick = { onSetEditorDark(true) },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        icon = { Icon(Icons.Filled.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("editor_mode_dark"),
      ) {
        Text("Dark Mode")
      }
    }

    Spacer(Modifier.height(8.dp))

    // Live Mini Preview Strip reflecting isolated ModeThemeConfig immediately
    EditorLiveMiniPreview(mode = mode, isDark = isDarkTarget)

    Spacer(Modifier.height(8.dp))

    // Category Tabs
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EditorCategory.entries.forEach { cat ->
        FilterChip(
          selected = uiState.selectedEditorCategory == cat,
          onClick = { onSelectCategory(cat) },
          modifier = Modifier.testTag("editor_cat_${cat.name.lowercase()}"),
          label = { Text(cat.title, fontSize = 12.sp) },
        )
      }
    }

    Spacer(Modifier.height(8.dp))

    // Category Controls Body
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = uiState.selectedEditorCategory.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      when (uiState.selectedEditorCategory) {
        EditorCategory.GLOBAL -> {
          item {
            EditorCard {
              ColorPickerRow("Background Color", mode.global.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(backgroundColor = c)) }
              }, "global_bg")
              ColorPickerRow("Surface Color", mode.global.surfaceColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(surfaceColor = c)) }
              }, "global_surface")
              ColorPickerRow("Primary Text Color", mode.global.primaryTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(primaryTextColor = c)) }
              }, "global_primary_text")
              ColorPickerRow("Secondary Text Color", mode.global.secondaryTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(secondaryTextColor = c)) }
              }, "global_secondary_text")
              ColorPickerRow("Accent Color", mode.global.accentColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(accentColor = c)) }
              }, "global_accent")
              ColorPickerRow("Divider Color", mode.global.dividerColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(global = it.global.copy(dividerColor = c)) }
              }, "global_divider")
              HorizontalDivider(Modifier.padding(vertical = 6.dp))
              ComponentShapeSelector(
                title = "Dashboard Preview Card Shape (Isolated)",
                selected = mode.previewCardShape,
                onSelect = { s -> onUpdateMode(isDarkTarget) { it.copy(previewCardShape = s) } },
                tagPrefix = "preview_card",
              )
            }
          }
        }

        EditorCategory.CHAT_LIST -> {
          item {
            EditorCard {
              ColorPickerRow("Chat List Background", mode.chatList.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(backgroundColor = c)) }
              }, "chatlist_bg")
              ColorPickerRow("Contact Name Color", mode.chatList.contactNameColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(contactNameColor = c)) }
              }, "chatlist_name")
              ColorPickerRow("Message Preview Color", mode.chatList.messagePreviewColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(messagePreviewColor = c)) }
              }, "chatlist_preview")
              ColorPickerRow("Timestamp Color", mode.chatList.timestampColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(timestampColor = c)) }
              }, "chatlist_time")
              ColorPickerRow("Unread Badge Color", mode.chatList.unreadBadgeColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(unreadBadgeColor = c)) }
              }, "chatlist_badge")
              ColorPickerRow("Unread Badge Text", mode.chatList.unreadBadgeTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(unreadBadgeTextColor = c)) }
              }, "chatlist_badge_text")
              ColorPickerRow("Selected Chat Background", mode.chatList.selectedChatBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(selectedChatBackgroundColor = c)) }
              }, "chatlist_selected_bg")
              LabeledSlider(
                label = "Avatar Size",
                value = mode.chatList.avatarSizeDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(avatarSizeDp = v)) } },
                valueRange = 36f..68f,
                valueLabel = "${mode.chatList.avatarSizeDp.toInt()} dp",
              )
              LabeledSlider(
                label = "Row Spacing",
                value = mode.chatList.rowSpacingDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(rowSpacingDp = v)) } },
                valueRange = 0f..18f,
                valueLabel = "${mode.chatList.rowSpacingDp.toInt()} dp",
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Show Row Dividers", style = MaterialTheme.typography.bodyLarge)
                Switch(
                  checked = mode.chatList.showDividers,
                  onCheckedChange = { show -> onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(showDividers = show)) } },
                )
              }
              ComponentShapeSelector("Avatar Shape", mode.chatList.avatarShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(avatarShape = s)) }
              }, "chatlist_avatar")
              ComponentShapeSelector("Chat Row Card Shape", mode.chatList.rowCardShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(rowCardShape = s)) }
              }, "chatlist_row")
              ComponentShapeSelector("Unread Badge Shape", mode.chatList.unreadBadgeShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(chatList = it.chatList.copy(unreadBadgeShape = s)) }
              }, "chatlist_badge")
            }
          }
        }

        EditorCategory.CHAT_BUBBLES -> {
          item {
            EditorCard(title = "Incoming Message Bubble (Independent)") {
              ColorPickerRow("Incoming Background", mode.incomingBubble.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(backgroundColor = c)) }
              }, "in_bubble_bg")
              ColorPickerRow("Incoming Text", mode.incomingBubble.textColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(textColor = c)) }
              }, "in_bubble_text")
              ColorPickerRow("Incoming Timestamp", mode.incomingBubble.timestampColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(timestampColor = c)) }
              }, "in_bubble_time")
              ColorPickerRow("Incoming Border", mode.incomingBubble.borderColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(borderColor = c)) }
              }, "in_bubble_border")
              LabeledSlider(
                label = "Incoming Border Width",
                value = mode.incomingBubble.borderWidthDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(borderWidthDp = v)) } },
                valueRange = 0f..3f,
                valueLabel = String.format("%.1f dp", mode.incomingBubble.borderWidthDp),
              )
              LabeledSlider("Incoming Shadow", mode.incomingBubble.shadowIntensity, { v ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(shadowIntensity = v)) }
              })
              ComponentShapeSelector("Incoming Bubble Shape", mode.incomingBubble.shape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(incomingBubble = it.incomingBubble.copy(shape = s)) }
              }, "incoming_bubble")
            }
          }
          item {
            EditorCard(title = "Outgoing Message Bubble (Independent)") {
              ColorPickerRow("Outgoing Background", mode.outgoingBubble.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(backgroundColor = c)) }
              }, "out_bubble_bg")
              ColorPickerRow("Outgoing Text", mode.outgoingBubble.textColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(textColor = c)) }
              }, "out_bubble_text")
              ColorPickerRow("Outgoing Timestamp", mode.outgoingBubble.timestampColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(timestampColor = c)) }
              }, "out_bubble_time")
              ColorPickerRow("Read Receipt Color", mode.outgoingBubble.readReceiptColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(readReceiptColor = c)) }
              }, "out_bubble_receipt")
              ColorPickerRow("Outgoing Border", mode.outgoingBubble.borderColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(borderColor = c)) }
              }, "out_bubble_border")
              LabeledSlider(
                label = "Outgoing Border Width",
                value = mode.outgoingBubble.borderWidthDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(borderWidthDp = v)) } },
                valueRange = 0f..3f,
                valueLabel = String.format("%.1f dp", mode.outgoingBubble.borderWidthDp),
              )
              LabeledSlider("Outgoing Shadow", mode.outgoingBubble.shadowIntensity, { v ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(shadowIntensity = v)) }
              })
              ComponentShapeSelector("Outgoing Bubble Shape", mode.outgoingBubble.shape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(outgoingBubble = it.outgoingBubble.copy(shape = s)) }
              }, "outgoing_bubble")
            }
          }
        }

        EditorCategory.COMPOSER -> {
          item {
            EditorCard {
              ColorPickerRow("Composer Background", mode.composer.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(backgroundColor = c)) }
              }, "comp_bg")
              ColorPickerRow("Input Text Color", mode.composer.inputTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(inputTextColor = c)) }
              }, "comp_input")
              ColorPickerRow("Placeholder Color", mode.composer.placeholderColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(placeholderColor = c)) }
              }, "comp_ph")
              ColorPickerRow("Attachment Icon", mode.composer.attachmentIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(attachmentIconColor = c)) }
              }, "comp_attach")
              ColorPickerRow("Camera Icon", mode.composer.cameraIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(cameraIconColor = c)) }
              }, "comp_cam")
              ColorPickerRow("Microphone Icon", mode.composer.micIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(micIconColor = c)) }
              }, "comp_mic")
              ColorPickerRow("Composer Border", mode.composer.borderColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(borderColor = c)) }
              }, "comp_border")
              LabeledSlider("Composer Shadow", mode.composer.shadowIntensity, { v ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(shadowIntensity = v)) }
              })
              ComponentShapeSelector("Composer Shape", mode.composer.shape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(shape = s)) }
              }, "composer")
            }
          }
          item {
            GlassMaterialInspector(
              title = "Composer Glass Material",
              glass = mode.composer.glass,
              isDark = isDarkTarget,
              onUpdate = { g -> onUpdateMode(isDarkTarget) { it.copy(composer = it.composer.copy(glass = g)) } },
            )
          }
        }

        EditorCategory.NAVIGATION -> {
          item {
            EditorCard {
              ColorPickerRow("Navigation Background", mode.navigation.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(backgroundColor = c)) }
              }, "nav_bg")
              ColorPickerRow("Icon Color", mode.navigation.iconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(iconColor = c)) }
              }, "nav_icon")
              ColorPickerRow("Active Icon Color", mode.navigation.activeIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(activeIconColor = c)) }
              }, "nav_active_icon")
              ColorPickerRow("Selected Indicator", mode.navigation.selectedIndicatorColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(selectedIndicatorColor = c)) }
              }, "nav_indicator")
              LabeledSlider(
                label = "Navigation Elevation",
                value = mode.navigation.elevationDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(elevationDp = v)) } },
                valueRange = 0f..28f,
                valueLabel = "${mode.navigation.elevationDp.toInt()} dp",
              )
              ComponentShapeSelector("Navigation Bar Shape", mode.navigation.barShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(barShape = s)) }
              }, "nav_bar")
              ComponentShapeSelector("Selected Indicator Shape", mode.navigation.indicatorShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(indicatorShape = s)) }
              }, "nav_indicator")
            }
          }
          item {
            GlassMaterialInspector(
              title = "Navigation Glass Material",
              glass = mode.navigation.glass,
              isDark = isDarkTarget,
              onUpdate = { g -> onUpdateMode(isDarkTarget) { it.copy(navigation = it.navigation.copy(glass = g)) } },
            )
          }
        }

        EditorCategory.HEADER -> {
          item {
            EditorCard {
              ColorPickerRow("Header Background", mode.header.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(backgroundColor = c)) }
              }, "hdr_bg")
              ColorPickerRow("Header Text", mode.header.textColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(textColor = c)) }
              }, "hdr_text")
              ColorPickerRow("Back Icon", mode.header.backIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(backIconColor = c)) }
              }, "hdr_back")
              ColorPickerRow("Action Icons", mode.header.actionIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(actionIconColor = c)) }
              }, "hdr_actions")
              ComponentShapeSelector("Header Bar Shape", mode.header.shape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(shape = s)) }
              }, "header_bar")
              ComponentShapeSelector("Header Avatar Shape", mode.header.avatarShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(avatarShape = s)) }
              }, "header_avatar")
            }
          }
          item {
            GlassMaterialInspector(
              title = "Header Glass Material",
              glass = mode.header.glass,
              isDark = isDarkTarget,
              onUpdate = { g -> onUpdateMode(isDarkTarget) { it.copy(header = it.header.copy(glass = g)) } },
            )
          }
        }

        EditorCategory.CONTROLS -> {
          item {
            EditorCard(title = "Independent Controls & Shapes") {
              ColorPickerRow("Primary Button", mode.controls.primaryButtonColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(primaryButtonColor = c)) }
              }, "ctrl_pri")
              ComponentShapeSelector("Primary Button Shape", mode.controls.primaryButtonShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(primaryButtonShape = s)) }
              }, "ctrl_primary_btn")

              HorizontalDivider()
              ColorPickerRow("Secondary Button", mode.controls.secondaryButtonColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(secondaryButtonColor = c)) }
              }, "ctrl_sec")
              ComponentShapeSelector("Secondary Button Shape", mode.controls.secondaryButtonShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(secondaryButtonShape = s)) }
              }, "ctrl_secondary_btn")

              HorizontalDivider()
              ColorPickerRow("Floating Action Button", mode.controls.fabColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(fabColor = c)) }
              }, "ctrl_fab")
              ComponentShapeSelector("FAB Shape", mode.controls.fabShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(fabShape = s)) }
              }, "ctrl_fab")

              HorizontalDivider()
              ColorPickerRow("Icon Button Background", mode.controls.iconButtonColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(iconButtonColor = c)) }
              }, "ctrl_icon_btn")
              ComponentShapeSelector("Icon Button Shape", mode.controls.iconButtonShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(iconButtonShape = s)) }
              }, "ctrl_icon_btn")

              HorizontalDivider()
              ColorPickerRow("Toggle Active Color", mode.controls.toggleActiveColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(toggleActiveColor = c)) }
              }, "ctrl_toggle")
              ComponentShapeSelector("Toggle Shape", mode.controls.toggleShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(toggleShape = s)) }
              }, "ctrl_toggle")

              HorizontalDivider()
              ColorPickerRow("Search Bar Background", mode.controls.searchBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(searchBackgroundColor = c)) }
              }, "ctrl_search_bg")
              ColorPickerRow("Search Text / Icon", mode.controls.searchTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(searchTextColor = c)) }
              }, "ctrl_search_text")
              ComponentShapeSelector("Search Bar Shape", mode.controls.searchBarShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(searchBarShape = s)) }
              }, "ctrl_search")

              HorizontalDivider()
              ColorPickerRow("Selection Highlight", mode.controls.selectionColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(selectionColor = c)) }
              }, "ctrl_sel")
              ComponentShapeSelector("Selection Control Shape", mode.controls.selectionControlShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(controls = it.controls.copy(selectionControlShape = s)) }
              }, "ctrl_selection")
            }
          }
        }

        EditorCategory.SETTINGS_PAGE -> {
          item {
            EditorCard {
              ColorPickerRow("Settings Background", mode.settingsPage.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(backgroundColor = c)) }
              }, "set_bg")
              ColorPickerRow("Section Background", mode.settingsPage.sectionBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(sectionBackgroundColor = c)) }
              }, "set_sec_bg")
              ColorPickerRow("Row Background", mode.settingsPage.rowBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(rowBackgroundColor = c)) }
              }, "set_row_bg")
              ColorPickerRow("Profile Card Background", mode.settingsPage.profileCardBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(profileCardBackgroundColor = c)) }
              }, "set_prof_bg")
              ColorPickerRow("Icons Color", mode.settingsPage.iconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(iconColor = c)) }
              }, "set_icon")
              ColorPickerRow("Titles Color", mode.settingsPage.titleColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(titleColor = c)) }
              }, "set_title")
              ColorPickerRow("Descriptions Color", mode.settingsPage.descriptionColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(descriptionColor = c)) }
              }, "set_desc")
              ColorPickerRow("Dividers Color", mode.settingsPage.dividerColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(dividerColor = c)) }
              }, "set_div")
              LabeledSlider(
                label = "Section Corner Radius",
                value = mode.settingsPage.sectionCornerRadiusDp,
                onValueChange = { v -> onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(sectionCornerRadiusDp = v)) } },
                valueRange = 0f..32f,
                valueLabel = "${mode.settingsPage.sectionCornerRadiusDp.toInt()} dp",
              )
              ComponentShapeSelector("Section Card Shape", mode.settingsPage.sectionShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(sectionShape = s)) }
              }, "settings_section")
              ComponentShapeSelector("Profile Card Shape", mode.settingsPage.profileCardShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(settingsPage = it.settingsPage.copy(profileCardShape = s)) }
              }, "settings_profile")
            }
          }
        }

        EditorCategory.STATUS_UPDATES -> {
          item {
            EditorCard {
              ColorPickerRow("Status Ring (Unviewed)", mode.statusUpdates.ringColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(ringColor = c)) }
              }, "st_ring")
              ColorPickerRow("Status Ring (Viewed)", mode.statusUpdates.viewedRingColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(viewedRingColor = c)) }
              }, "st_viewed")
              ColorPickerRow("Updates Background", mode.statusUpdates.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(backgroundColor = c)) }
              }, "st_bg")
              ColorPickerRow("Channel Card Background", mode.statusUpdates.channelCardBackgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(channelCardBackgroundColor = c)) }
              }, "st_channel_bg")
              ColorPickerRow("Text Color", mode.statusUpdates.textColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(textColor = c)) }
              }, "st_text")
              ColorPickerRow("Icon Color", mode.statusUpdates.iconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(iconColor = c)) }
              }, "st_icon")
              ColorPickerRow("Unread Indicator", mode.statusUpdates.unreadIndicatorColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(unreadIndicatorColor = c)) }
              }, "st_unread")
              ComponentShapeSelector("Status Ring Shape", mode.statusUpdates.ringShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(ringShape = s)) }
              }, "status_ring")
              ComponentShapeSelector("Channel Card Shape", mode.statusUpdates.channelCardShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(statusUpdates = it.statusUpdates.copy(channelCardShape = s)) }
              }, "channel_card")
            }
          }
        }

        EditorCategory.CALLS -> {
          item {
            EditorCard {
              ColorPickerRow("Call List Background", mode.calls.backgroundColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(backgroundColor = c)) }
              }, "call_bg")
              ColorPickerRow("Incoming Call Icon", mode.calls.incomingIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(incomingIconColor = c)) }
              }, "call_in")
              ColorPickerRow("Outgoing Call Icon", mode.calls.outgoingIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(outgoingIconColor = c)) }
              }, "call_out")
              ColorPickerRow("Missed Call Indicator", mode.calls.missedIndicatorColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(missedIndicatorColor = c)) }
              }, "call_missed")
              ColorPickerRow("Call Button Background", mode.calls.callButtonColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(callButtonColor = c)) }
              }, "call_btn_bg")
              ColorPickerRow("Call Button Icon", mode.calls.callButtonIconColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(callButtonIconColor = c)) }
              }, "call_btn_icon")
              ColorPickerRow("Contact Name Color", mode.calls.contactTextColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(contactTextColor = c)) }
              }, "call_contact")
              ColorPickerRow("Video Call Control", mode.calls.videoControlColor, { c ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(videoControlColor = c)) }
              }, "call_video")
              ComponentShapeSelector("Call Button Shape", mode.calls.callButtonShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(callButtonShape = s)) }
              }, "call_btn")
              ComponentShapeSelector("Call Row Shape", mode.calls.rowShape, { s ->
                onUpdateMode(isDarkTarget) { it.copy(calls = it.calls.copy(rowShape = s)) }
              }, "call_row")
            }
          }
        }
      }

      item { Spacer(Modifier.height(10.dp)) }
    }
  }

  if (showSaveDialog) {
    var name by remember { mutableStateOf(uiState.activeTheme.name) }
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Theme Configuration") },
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
          onSaveThemeAs(name)
          showSaveDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun EditorLiveMiniPreview(mode: ModeThemeConfig, isDark: Boolean) {
  Surface(
    color = mode.global.backgroundColor.toComposeColor(),
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Search control preview
        Row(
          modifier =
            Modifier
              .weight(1f)
              .clip(mode.controls.searchBarShape.toComposeShape(12f))
              .background(mode.controls.searchBackgroundColor.toComposeColor())
              .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = mode.controls.searchTextColor.toComposeColor(),
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Search", color = mode.controls.searchTextColor.toComposeColor(), fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (isDark) "DARK" else "LIGHT",
          color = mode.global.accentColor.toComposeColor(),
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      // Incoming vs Outgoing independent shapes
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier
              .shadow((mode.incomingBubble.shadowIntensity * 8f).dp, mode.incomingBubble.shape.toComposeShape(14f))
              .clip(mode.incomingBubble.shape.toComposeShape(14f))
              .background(mode.incomingBubble.backgroundColor.toComposeColor())
              .border(
                mode.incomingBubble.borderWidthDp.dp,
                mode.incomingBubble.borderColor.toComposeColor(),
                mode.incomingBubble.shape.toComposeShape(14f),
              )
              .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Text("Incoming bubble", color = mode.incomingBubble.textColor.toComposeColor(), fontSize = 12.sp)
        }
        Box(
          modifier =
            Modifier
              .shadow((mode.outgoingBubble.shadowIntensity * 8f).dp, mode.outgoingBubble.shape.toComposeShape(14f))
              .clip(mode.outgoingBubble.shape.toComposeShape(14f))
              .background(mode.outgoingBubble.backgroundColor.toComposeColor())
              .border(
                mode.outgoingBubble.borderWidthDp.dp,
                mode.outgoingBubble.borderColor.toComposeColor(),
                mode.outgoingBubble.shape.toComposeShape(14f),
              )
              .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Text("Outgoing ✓✓", color = mode.outgoingBubble.textColor.toComposeColor(), fontSize = 12.sp)
        }
      }

      // Mini Liquid Glass Nav Bar preview
      LiquidGlassSurface(
        glass = mode.navigation.glass,
        shape = mode.navigation.barShape.toComposeShape(mode.navigation.glass.cornerRadiusDp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Chats", color = mode.navigation.activeIconColor.toComposeColor(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text("Updates", color = mode.navigation.iconColor.toComposeColor(), fontSize = 11.sp)
          Text("Calls", color = mode.navigation.iconColor.toComposeColor(), fontSize = 11.sp)
          Text("Settings", color = mode.navigation.iconColor.toComposeColor(), fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
private fun EditorCard(
  title: String? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (title != null) {
        Text(title, style = MaterialTheme.typography.titleSmall)
      }
      content()
    }
  }
}
