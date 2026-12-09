package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simulator.SimulatorScreen
import com.example.themeengine.toComposeColor
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.SavedThemesScreen
import com.example.ui.screens.StudioSettingsScreen
import com.example.ui.screens.ThemeEditorScreen
import com.example.ui.screens.WallpaperAndEmojiHubScreen
import com.example.ui.simulator.LivePreviewScreen
import com.example.ui.theme.WaGlassStudioTheme

class MainActivity : ComponentActivity() {
  private val viewModel: StudioViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      LaunchedEffect(systemDark) { viewModel.updateSystemDark(systemDark) }

      val snackbarHostState = remember { SnackbarHostState() }
      LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
          snackbarHostState.showSnackbar(msg)
        }
      }

      WaGlassStudioTheme(darkTheme = uiState.effectiveDarkMode) {
        StudioAppScaffold(
          uiState = uiState,
          viewModel = viewModel,
          snackbarHostState = snackbarHostState,
        )
      }
    }
  }
}

@Composable
fun StudioAppScaffold(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  snackbarHostState: SnackbarHostState,
) {
  // Handle back navigation gracefully across simulator sub-screens & top-level studio tabs
  BackHandler(
    enabled =
      uiState.currentTab != StudioDestination.HOME ||
        (uiState.currentTab == StudioDestination.PREVIEW &&
          uiState.simulatorScreen != SimulatorScreen.CHATS),
  ) {
    if (uiState.currentTab == StudioDestination.PREVIEW &&
      (uiState.simulatorScreen == SimulatorScreen.CHAT_DETAIL ||
        uiState.simulatorScreen == SimulatorScreen.GROUP_CHAT ||
        uiState.simulatorScreen == SimulatorScreen.CONTACTS)
    ) {
      viewModel.setSimulatorScreen(SimulatorScreen.CHATS)
    } else {
      viewModel.navigateTo(StudioDestination.HOME)
    }
  }

  val mode = uiState.activeModeConfig

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background),
  ) {
    val isWideScreen = maxWidth >= 600.dp

    if (isWideScreen) {
      Row(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        NavigationRail(
          containerColor = mode.navigation.glass.surfaceTintHex.toComposeColor().copy(alpha = 0.85f),
          modifier = Modifier.fillMaxHeight(),
        ) {
          StudioDestination.entries.forEach { dest ->
            val icon =
              when (dest) {
                StudioDestination.HOME -> Icons.Filled.Home
                StudioDestination.EDITOR -> Icons.Filled.Palette
                StudioDestination.PREVIEW -> Icons.Filled.PhoneIphone
                StudioDestination.WALLPAPER -> Icons.Filled.Wallpaper
                StudioDestination.SAVED -> Icons.Filled.Bookmark
                StudioDestination.SETTINGS -> Icons.Filled.Settings
              }
            NavigationRailItem(
              selected = uiState.currentTab == dest,
              onClick = { viewModel.navigateTo(dest) },
              icon = { Icon(icon, contentDescription = dest.label) },
              label = { Text(dest.label) },
            )
          }
        }

        Scaffold(
          snackbarHost = { SnackbarHost(snackbarHostState) },
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          modifier = Modifier.weight(1f).fillMaxHeight(),
        ) { innerPadding ->
          Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
          ) {
            StudioContentRouter(
              uiState = uiState,
              viewModel = viewModel,
              modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
            )
          }
        }
      }
    } else {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          LiquidGlassFloatingNavBar(
            currentTab = uiState.currentTab,
            onSelectTab = viewModel::navigateTo,
            glass = mode.navigation.glass,
            barShape = mode.navigation.barShape,
            indicatorShape = mode.navigation.indicatorShape,
            iconColor = mode.navigation.iconColor.toComposeColor(),
            activeIconColor = mode.navigation.activeIconColor.toComposeColor(),
            selectedIndicatorColor = mode.navigation.selectedIndicatorColor.toComposeColor(),
            reducedMotion = uiState.reducedMotion,
          )
        },
      ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          StudioContentRouter(
            uiState = uiState,
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@Composable
private fun StudioContentRouter(
  uiState: StudioUiState,
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  when (uiState.currentTab) {
    StudioDestination.HOME ->
      HomeDashboardScreen(
        uiState = uiState,
        onNavigate = viewModel::navigateTo,
        onOpenEmojiStudio = {
          viewModel.selectSubStudio("EMOJI")
          viewModel.navigateTo(StudioDestination.WALLPAPER)
        },
        onSelectAppearance = viewModel::setAppearanceMode,
        onApplyPreset = viewModel::applyPreset,
        onLoadSavedTheme = viewModel::loadSavedTheme,
        modifier = modifier,
      )
    StudioDestination.EDITOR ->
      ThemeEditorScreen(
        uiState = uiState,
        onSelectCategory = viewModel::selectEditorCategory,
        onSetEditorDark = viewModel::setEditorTargetIsDark,
        onUpdateMode = viewModel::updateActiveThemeMode,
        onSaveThemeAs = viewModel::saveCurrentThemeAs,
        onResetToPreset = viewModel::resetPreviewToPreset,
        modifier = modifier,
      )
    StudioDestination.PREVIEW ->
      LivePreviewScreen(
        uiState = uiState,
        onSelectSimScreen = viewModel::setSimulatorScreen,
        onToggleLightDark = {
          val next =
            if (uiState.effectiveDarkMode) com.example.themeengine.AppearanceMode.LIGHT
            else com.example.themeengine.AppearanceMode.DARK
          viewModel.setAppearanceMode(next)
        },
        onResetPreview = viewModel::resetPreviewToPreset,
        onOpenChat = viewModel::openChatInSimulator,
        onSendMessage = viewModel::sendSimulatedMessage,
        onSendAttachment = viewModel::sendSimulatedAttachment,
        onToggleTyping = viewModel::toggleSimTypingPreview,
        onAddContact = viewModel::addSimulatedContact,
        onRecentEmojiUsed = { emoji -> viewModel.updateEmojiConfig(recentEmoji = emoji) },
        modifier = modifier,
      )
    StudioDestination.WALLPAPER ->
      WallpaperAndEmojiHubScreen(
        uiState = uiState,
        onSelectSubStudio = viewModel::selectSubStudio,
        onSetEditorDark = viewModel::setEditorTargetIsDark,
        onUpdateMode = viewModel::updateActiveThemeMode,
        onUploadWallpaper = viewModel::setUploadedWallpaper,
        onExportWallpaper = viewModel::exportWallpaperShare,
        onRecentEmojiUsed = { emoji -> viewModel.updateEmojiConfig(recentEmoji = emoji) },
        onToggleQuickReactions = { show -> viewModel.updateEmojiConfig(showQuickReactions = show) },
        modifier = modifier,
      )
    StudioDestination.SAVED ->
      SavedThemesScreen(
        uiState = uiState,
        onSaveCurrentAs = viewModel::saveCurrentThemeAs,
        onSaveAsNewCopy = viewModel::saveAsNewCopy,
        onApplySaved = viewModel::loadSavedTheme,
        onPreviewSaved = {
          viewModel.loadSavedTheme(it)
          viewModel.navigateTo(StudioDestination.PREVIEW)
        },
        onRenameSaved = viewModel::renameSavedTheme,
        onDuplicateSaved = viewModel::duplicateSavedTheme,
        onDeleteSaved = viewModel::deleteSavedTheme,
        onImportJson = viewModel::importThemeJson,
        onExportWallpaper = viewModel::exportWallpaperShare,
        onExportPreviewImage = viewModel::exportPreviewShare,
        onExportThemeJson = viewModel::exportThemeJsonShare,
        onExportPresetBackup = viewModel::exportPresetBackupShare,
        modifier = modifier,
      )
    StudioDestination.SETTINGS ->
      StudioSettingsScreen(
        uiState = uiState,
        onSelectAppearance = viewModel::setAppearanceMode,
        onToggleReducedMotion = viewModel::setReducedMotion,
        onResetTheme = viewModel::resetPreviewToPreset,
        modifier = modifier,
      )
  }
}
