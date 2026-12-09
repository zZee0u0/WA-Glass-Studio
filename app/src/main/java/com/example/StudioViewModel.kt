package com.example

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExportManager
import com.example.data.StudioDatabase
import com.example.data.StudioRepository
import com.example.simulator.AttachmentPreviewType
import com.example.simulator.SimChatThread
import com.example.simulator.SimContact
import com.example.simulator.SimMessage
import com.example.simulator.SimulatorScreen
import com.example.simulator.SimulatorSeedData
import com.example.themeengine.AppearanceMode
import com.example.themeengine.ModeThemeConfig
import com.example.themeengine.ThemeJsonCodec
import com.example.themeengine.ThemePresets
import com.example.themeengine.WhatsAppThemeConfig
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StudioDestination(val label: String) {
  HOME("Home"),
  EDITOR("Editor"),
  PREVIEW("Preview"),
  WALLPAPER("Wallpaper"),
  SAVED("Saved"),
  SETTINGS("Settings"),
}

enum class EditorCategory(val title: String, val subtitle: String) {
  GLOBAL("Global Appearance", "Light/Dark palette, background, text, accent & dividers"),
  CHAT_LIST("Chat List", "Rows, contact names, timestamps, badges & avatars"),
  CHAT_BUBBLES("Chat Bubbles", "Independent incoming & outgoing bubbles, receipts & shapes"),
  COMPOSER("Chat Composer", "Input bar, glass intensity, mic, camera & attachment icons"),
  NAVIGATION("Navigation Bar", "Floating glass bar, preset, blur, active indicator & shape"),
  HEADER("Header", "Top bar glass, title, back button, actions & avatar shape"),
  CONTROLS("Buttons & Controls", "Primary, secondary, FAB, search bar, toggles & selections"),
  SETTINGS_PAGE("Settings Page", "Profile card, grouped sections, rows, icons & radius"),
  STATUS_UPDATES("Status & Updates", "Status rings, viewed states, channel cards & indicators"),
  CALLS("Calls", "Call icons, missed indicators, call buttons & row shape"),
}

data class StudioUiState(
  val currentTab: StudioDestination = StudioDestination.HOME,
  val activeTheme: WhatsAppThemeConfig = ThemePresets.defaultTheme(),
  val appearanceMode: AppearanceMode = AppearanceMode.LIGHT,
  val systemIsDark: Boolean = false,
  val savedThemes: List<WhatsAppThemeConfig> = emptyList(),
  val recentThemeIds: List<String> = emptyList(),
  val reducedMotion: Boolean = false,
  val selectedEditorCategory: EditorCategory = EditorCategory.GLOBAL,
  val editorTargetIsDark: Boolean = false,
  val simulatorScreen: SimulatorScreen = SimulatorScreen.CHATS,
  val simulatorChats: List<SimChatThread> = SimulatorSeedData.initialChats,
  val activeSimChatId: String = "chat_maya",
  val simContacts: List<SimContact> = SimulatorSeedData.contacts,
  val isSimTyping: Boolean = false,
  val selectedSubStudio: String = "WALLPAPER", // WALLPAPER or EMOJI inside Wallpaper Studio tab
) {
  val effectiveDarkMode: Boolean
    get() =
      when (appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> systemIsDark
      }

  val activeModeConfig: ModeThemeConfig
    get() = activeTheme.modeConfig(effectiveDarkMode)

  val activeEditorModeConfig: ModeThemeConfig
    get() = activeTheme.modeConfig(editorTargetIsDark)

  val activeSimChat: SimChatThread
    get() = simulatorChats.firstOrNull { it.id == activeSimChatId } ?: simulatorChats.first()
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {
  private val db = StudioDatabase.getInstance(application)
  private val repository = StudioRepository(application, db.savedThemeDao())

  private val _navState = MutableStateFlow(StudioDestination.HOME)
  private val _systemIsDark = MutableStateFlow(false)
  private val _editorCategory = MutableStateFlow(EditorCategory.GLOBAL)
  private val _editorTargetIsDark = MutableStateFlow(false)
  private val _simScreen = MutableStateFlow(SimulatorScreen.CHATS)
  private val _simChats = MutableStateFlow(SimulatorSeedData.initialChats)
  private val _activeSimChatId = MutableStateFlow("chat_maya")
  private val _simContacts = MutableStateFlow(SimulatorSeedData.contacts)
  private val _isSimTyping = MutableStateFlow(false)
  private val _subStudio = MutableStateFlow("WALLPAPER")

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents = _snackbarEvents.asSharedFlow()

  val uiState: StateFlow<StudioUiState> =
    combine(
      _navState,
      repository.activeThemeFlow,
      repository.appearanceModeFlow,
      _systemIsDark,
      repository.savedThemesFlow,
      repository.recentThemeIdsFlow,
      repository.reducedMotionFlow,
      _editorCategory,
      _editorTargetIsDark,
      _simScreen,
      _simChats,
      _activeSimChatId,
      _simContacts,
      _isSimTyping,
      _subStudio,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      StudioUiState(
        currentTab = values[0] as StudioDestination,
        activeTheme = values[1] as WhatsAppThemeConfig,
        appearanceMode = values[2] as AppearanceMode,
        systemIsDark = values[3] as Boolean,
        savedThemes = values[4] as List<WhatsAppThemeConfig>,
        recentThemeIds = values[5] as List<String>,
        reducedMotion = values[6] as Boolean,
        selectedEditorCategory = values[7] as EditorCategory,
        editorTargetIsDark = values[8] as Boolean,
        simulatorScreen = values[9] as SimulatorScreen,
        simulatorChats = values[10] as List<SimChatThread>,
        activeSimChatId = values[11] as String,
        simContacts = values[12] as List<SimContact>,
        isSimTyping = values[13] as Boolean,
        selectedSubStudio = values[14] as String,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = StudioUiState(),
    )

  init {
    viewModelScope.launch {
      val currentSaved = repository.savedThemesFlow.first()
      repository.ensureStarterThemesSeeded(currentSaved.size)
    }
  }

  fun updateSystemDark(isDark: Boolean) {
    _systemIsDark.value = isDark
  }

  fun navigateTo(destination: StudioDestination) {
    _navState.value = destination
  }

  fun selectSubStudio(mode: String) {
    _subStudio.value = mode
  }

  fun setAppearanceMode(mode: AppearanceMode) {
    viewModelScope.launch {
      repository.setAppearanceMode(mode)
      when (mode) {
        AppearanceMode.LIGHT -> _editorTargetIsDark.value = false
        AppearanceMode.DARK -> _editorTargetIsDark.value = true
        AppearanceMode.SYSTEM -> _editorTargetIsDark.value = _systemIsDark.value
      }
    }
  }

  fun setEditorTargetIsDark(isDark: Boolean) {
    _editorTargetIsDark.value = isDark
  }

  fun selectEditorCategory(category: EditorCategory) {
    _editorCategory.value = category
  }

  fun setSimulatorScreen(screen: SimulatorScreen) {
    _simScreen.value = screen
  }

  fun openChatInSimulator(chatId: String) {
    _activeSimChatId.value = chatId
    val chat = _simChats.value.firstOrNull { it.id == chatId }
    _simScreen.value = if (chat?.isGroup == true) SimulatorScreen.GROUP_CHAT else SimulatorScreen.CHAT_DETAIL
    _simChats.update { list ->
      list.map { if (it.id == chatId) it.copy(unreadCount = 0) else it }
    }
  }

  fun sendSimulatedMessage(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    val targetId = _activeSimChatId.value
    val msg =
      SimMessage(
        id = "msg_${System.currentTimeMillis()}",
        senderName = "You",
        isOutgoing = true,
        text = clean,
        timestamp = "Now",
        isRead = true,
      )
    _simChats.update { list ->
      list.map { thread ->
        if (thread.id == targetId) {
          thread.copy(
            lastMessage = clean,
            timestamp = "Now",
            messages = thread.messages + msg,
          )
        } else {
          thread
        }
      }
    }
  }

  fun sendSimulatedAttachment(type: AttachmentPreviewType, caption: String) {
    val targetId = _activeSimChatId.value
    val msg =
      SimMessage(
        id = "msg_${System.currentTimeMillis()}",
        senderName = "You",
        isOutgoing = true,
        text = caption,
        timestamp = "Now",
        attachmentType = type,
      )
    _simChats.update { list ->
      list.map { thread ->
        if (thread.id == targetId) {
          thread.copy(lastMessage = caption, timestamp = "Now", messages = thread.messages + msg)
        } else thread
      }
    }
  }

  fun toggleSimTypingPreview() {
    _isSimTyping.update { !it }
  }

  fun addSimulatedContact(name: String, phone: String, about: String) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    val initials =
      cleanName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
        .ifEmpty { "WA" }
    val newContact =
      SimContact(
        id = "ct_${System.currentTimeMillis()}",
        name = cleanName,
        initials = initials,
        about = about.ifBlank { "Hey there! I am using simulated WhatsApp." },
        phone = phone.ifBlank { "+1 (415) 555-0100" },
      )
    _simContacts.update { listOf(newContact) + it }
    _snackbarEvents.tryEmit("Added simulated contact '$cleanName'")
  }

  fun updateActiveThemeMode(isDark: Boolean, transform: (ModeThemeConfig) -> ModeThemeConfig) {
    val current = uiState.value.activeTheme
    val updated = current.updateMode(isDark, transform)
    viewModelScope.launch { repository.saveActiveDraft(updated) }
  }

  fun updateEmojiConfig(recentEmoji: String? = null, showQuickReactions: Boolean? = null) {
    val current = uiState.value.activeTheme
    val updatedRecents =
      if (recentEmoji != null) {
        (listOf(recentEmoji) + current.emojiStudio.recentEmojis.filterNot { it == recentEmoji }).take(12)
      } else {
        current.emojiStudio.recentEmojis
      }
    val updated =
      current.copy(
        emojiStudio =
          current.emojiStudio.copy(
            recentEmojis = updatedRecents,
            showQuickReactions = showQuickReactions ?: current.emojiStudio.showQuickReactions,
          ),
        updatedAt = System.currentTimeMillis(),
      )
    viewModelScope.launch { repository.saveActiveDraft(updated) }
  }

  fun applyPreset(preset: WhatsAppThemeConfig) {
    viewModelScope.launch {
      val applied = preset.copy(updatedAt = System.currentTimeMillis())
      repository.saveActiveDraft(applied)
      _snackbarEvents.tryEmit("Applied '${preset.name}' to studio preview")
    }
  }

  fun resetPreviewToPreset() {
    val sourceId = uiState.value.activeTheme.sourcePresetId
    val preset = sourceId?.let { ThemePresets.findById(it) } ?: ThemePresets.defaultTheme()
    applyPreset(preset)
  }

  fun saveCurrentThemeAs(name: String) {
    val clean = name.trim()
    if (clean.isEmpty()) {
      _snackbarEvents.tryEmit("Please enter a theme name.")
      return
    }
    viewModelScope.launch {
      val current = uiState.value.activeTheme
      val newId =
        if (current.id.startsWith("saved_") || current.id.startsWith("theme_")) current.id
        else "theme_${System.currentTimeMillis()}"
      val toSave = current.copy(id = newId, name = clean)
      repository.saveTheme(toSave)
      _snackbarEvents.tryEmit("Saved '$clean' to Saved Themes")
    }
  }

  fun saveAsNewCopy(name: String) {
    val clean = name.trim().ifEmpty { "${uiState.value.activeTheme.name} Custom" }
    viewModelScope.launch {
      val copy =
        uiState.value.activeTheme.copy(
          id = "theme_${System.currentTimeMillis()}_${(100..999).random()}",
          name = clean,
        )
      repository.saveTheme(copy)
      _snackbarEvents.tryEmit("Saved new theme '$clean'")
    }
  }

  fun loadSavedTheme(theme: WhatsAppThemeConfig) {
    viewModelScope.launch {
      repository.saveActiveDraft(theme, activeSavedId = theme.id)
      _snackbarEvents.tryEmit("Loaded '${theme.name}'")
    }
  }

  fun renameSavedTheme(id: String, newName: String) {
    if (newName.isBlank()) return
    viewModelScope.launch {
      repository.renameSavedTheme(id, newName.trim())
      if (uiState.value.activeTheme.id == id) {
        repository.saveActiveDraft(uiState.value.activeTheme.copy(name = newName.trim()))
      }
      _snackbarEvents.tryEmit("Renamed theme to '${newName.trim()}'")
    }
  }

  fun duplicateSavedTheme(theme: WhatsAppThemeConfig) {
    viewModelScope.launch {
      val copy = repository.duplicateSavedTheme(theme)
      _snackbarEvents.tryEmit("Duplicated as '${copy.name}'")
    }
  }

  fun deleteSavedTheme(theme: WhatsAppThemeConfig) {
    viewModelScope.launch {
      repository.deleteSavedTheme(theme.id)
      _snackbarEvents.tryEmit("Deleted '${theme.name}'")
    }
  }

  fun importThemeJson(rawJson: String): Boolean {
    val result = ThemeJsonCodec.decode(rawJson)
    return result.fold(
      onSuccess = { imported ->
        val savedCopy =
          imported.copy(
            id = "theme_${System.currentTimeMillis()}_${(100..999).random()}",
            updatedAt = System.currentTimeMillis(),
          )
        viewModelScope.launch {
          repository.saveTheme(savedCopy)
          _snackbarEvents.tryEmit("Imported '${savedCopy.name}' successfully")
        }
        true
      },
      onFailure = { err ->
        _snackbarEvents.tryEmit("Import rejected: ${err.message ?: "Invalid theme JSON"}")
        false
      },
    )
  }

  fun setReducedMotion(enabled: Boolean) {
    viewModelScope.launch { repository.setReducedMotion(enabled) }
  }

  fun setUploadedWallpaper(isDark: Boolean, uri: Uri) {
    val context = getApplication<Application>()
    viewModelScope.launch {
      // Persist a local copy into filesDir/wallpapers so URI survives app restarts safely
      val copiedPath =
        runCatching {
          val dir = java.io.File(context.filesDir, "wallpapers").apply { mkdirs() }
          val file = java.io.File(dir, "wp_${if (isDark) "dark" else "light"}_${System.currentTimeMillis()}.jpg")
          context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
          }
          Uri.fromFile(file).toString()
        }.getOrElse { uri.toString() }

      updateActiveThemeMode(isDark) { mode ->
        mode.copy(
          wallpaper =
            mode.wallpaper.copy(
              kind = com.example.themeengine.WallpaperKind.UPLOADED_IMAGE,
              uploadedImageUri = copiedPath,
            ),
        )
      }
      _snackbarEvents.tryEmit("Uploaded wallpaper to ${if (isDark) "Dark" else "Light"} Mode")
    }
  }

  fun exportWallpaperShare() {
    val context = getApplication<Application>()
    val state = uiState.value
    viewModelScope.launch {
      val bmp = ExportManager.renderWallpaperBitmap(context, state.activeModeConfig.wallpaper)
      val file =
        ExportManager.writeBitmapToCache(
          context,
          bmp,
          "wa_glass_wallpaper_${if (state.effectiveDarkMode) "dark" else "light"}.png",
        )
      bmp.recycle()
      ExportManager.shareExportedFile(context, file, "image/png", "Share Exported Wallpaper")
    }
  }

  fun exportPreviewShare() {
    val context = getApplication<Application>()
    val state = uiState.value
    viewModelScope.launch {
      val bmp =
        ExportManager.renderThemePreviewBitmap(
          context,
          state.activeTheme,
          state.effectiveDarkMode,
        )
      val file = ExportManager.writeBitmapToCache(context, bmp, "wa_glass_theme_preview.png")
      bmp.recycle()
      ExportManager.shareExportedFile(context, file, "image/png", "Share Theme Preview Image")
    }
  }

  fun exportThemeJsonShare(theme: WhatsAppThemeConfig = uiState.value.activeTheme) {
    val context = getApplication<Application>()
    viewModelScope.launch {
      val json = ThemeJsonCodec.encode(theme)
      val safeName = theme.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "theme" }
      val file = ExportManager.writeTextToCache(context, json, "${safeName}_wa_glass_theme.json")
      ExportManager.shareExportedFile(context, file, "application/json", "Export Theme JSON")
    }
  }

  fun exportPresetBackupShare() {
    val context = getApplication<Application>()
    val state = uiState.value
    viewModelScope.launch {
      val backup = ExportManager.createPresetBackupBundleJson(state.savedThemes, state.activeTheme)
      val file = ExportManager.writeTextToCache(context, backup, "wa_glass_studio_backup.json")
      ExportManager.shareExportedFile(context, file, "application/json", "Export Studio Backup")
    }
  }
}
