package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.themeengine.AppearanceMode
import com.example.themeengine.ThemeJsonCodec
import com.example.themeengine.ThemePresets
import com.example.themeengine.WhatsAppThemeConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "wa_glass_studio_prefs")

class StudioRepository(
  private val context: Context,
  private val savedThemeDao: SavedThemeDao,
) {
  private val activeThemeJsonKey = stringPreferencesKey("active_theme_json")
  private val appearanceModeKey = stringPreferencesKey("appearance_mode")
  private val activeSavedThemeIdKey = stringPreferencesKey("active_saved_theme_id")
  private val reducedMotionKey = booleanPreferencesKey("reduced_motion")
  private val recentThemeIdsKey = stringPreferencesKey("recent_theme_ids")

  val activeThemeFlow: Flow<WhatsAppThemeConfig> =
    context.studioDataStore.data.map { prefs ->
      val raw = prefs[activeThemeJsonKey]
      if (raw.isNullOrBlank()) {
        ThemePresets.defaultTheme()
      } else {
        ThemeJsonCodec.decode(raw).getOrElse { ThemePresets.defaultTheme() }
      }
    }

  val appearanceModeFlow: Flow<AppearanceMode> =
    context.studioDataStore.data.map { prefs ->
      val raw = prefs[appearanceModeKey] ?: AppearanceMode.LIGHT.name
      AppearanceMode.entries.firstOrNull { it.name == raw } ?: AppearanceMode.LIGHT
    }

  val activeSavedThemeIdFlow: Flow<String?> =
    context.studioDataStore.data.map { prefs -> prefs[activeSavedThemeIdKey] }

  val reducedMotionFlow: Flow<Boolean> =
    context.studioDataStore.data.map { prefs -> prefs[reducedMotionKey] ?: false }

  val recentThemeIdsFlow: Flow<List<String>> =
    context.studioDataStore.data.map { prefs ->
      prefs[recentThemeIdsKey]?.split(",")?.filter { it.isNotBlank() } ?: listOf("ios_26_classic_glass")
    }

  val savedThemesFlow: Flow<List<WhatsAppThemeConfig>> =
    savedThemeDao.observeAll().map { entities ->
      entities.mapNotNull { entity ->
        ThemeJsonCodec.decode(entity.themeJson).getOrNull()?.copy(
          id = entity.id,
          name = entity.name,
          updatedAt = entity.updatedAt,
        )
      }
    }

  suspend fun saveActiveDraft(theme: WhatsAppThemeConfig, activeSavedId: String? = null) {
    val encoded = ThemeJsonCodec.encode(theme)
    context.studioDataStore.edit { prefs ->
      prefs[activeThemeJsonKey] = encoded
      if (activeSavedId != null) {
        prefs[activeSavedThemeIdKey] = activeSavedId
      }
      val currentRecent = prefs[recentThemeIdsKey]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
      val updatedRecent = (listOf(theme.id) + currentRecent.filterNot { it == theme.id }).take(6)
      prefs[recentThemeIdsKey] = updatedRecent.joinToString(",")
    }
  }

  suspend fun setAppearanceMode(mode: AppearanceMode) {
    context.studioDataStore.edit { prefs -> prefs[appearanceModeKey] = mode.name }
  }

  suspend fun setReducedMotion(enabled: Boolean) {
    context.studioDataStore.edit { prefs -> prefs[reducedMotionKey] = enabled }
  }

  suspend fun saveTheme(theme: WhatsAppThemeConfig): WhatsAppThemeConfig {
    val cleanTheme = theme.copy(updatedAt = System.currentTimeMillis())
    val json = ThemeJsonCodec.encode(cleanTheme)
    savedThemeDao.upsert(
      SavedThemeEntity(
        id = cleanTheme.id,
        name = cleanTheme.name,
        description = cleanTheme.description,
        themeJson = json,
        sourcePresetId = cleanTheme.sourcePresetId,
        updatedAt = cleanTheme.updatedAt,
      ),
    )
    saveActiveDraft(cleanTheme, activeSavedId = cleanTheme.id)
    return cleanTheme
  }

  suspend fun renameSavedTheme(id: String, newName: String) {
    val existing = savedThemeDao.getById(id) ?: return
    val decoded = ThemeJsonCodec.decode(existing.themeJson).getOrNull() ?: return
    val updated = decoded.copy(name = newName.trim(), updatedAt = System.currentTimeMillis())
    savedThemeDao.rename(
      id = id,
      newName = updated.name,
      updatedJson = ThemeJsonCodec.encode(updated),
      updatedAt = updated.updatedAt,
    )
  }

  suspend fun duplicateSavedTheme(theme: WhatsAppThemeConfig): WhatsAppThemeConfig {
    val copyId = "theme_${System.currentTimeMillis()}_${(100..999).random()}"
    val copy =
      theme.copy(
        id = copyId,
        name = "${theme.name} Copy",
        updatedAt = System.currentTimeMillis(),
      )
    return saveTheme(copy)
  }

  suspend fun deleteSavedTheme(id: String) {
    savedThemeDao.deleteById(id)
    context.studioDataStore.edit { prefs ->
      if (prefs[activeSavedThemeIdKey] == id) {
        prefs.remove(activeSavedThemeIdKey)
      }
    }
  }

  suspend fun ensureStarterThemesSeeded(existingCount: Int) {
    if (existingCount == 0) {
      val starter = ThemePresets.ios26ClassicGlass().copy(
        id = "saved_starter_classic",
        name = "My Classic Glass",
      )
      val starterEmerald = ThemePresets.emeraldGlass().copy(
        id = "saved_starter_emerald",
        name = "Emerald Studio Draft",
      )
      savedThemeDao.upsert(
        SavedThemeEntity(
          id = starter.id,
          name = starter.name,
          description = starter.description,
          themeJson = ThemeJsonCodec.encode(starter),
          sourcePresetId = starter.sourcePresetId,
          updatedAt = System.currentTimeMillis(),
        ),
      )
      savedThemeDao.upsert(
        SavedThemeEntity(
          id = starterEmerald.id,
          name = starterEmerald.name,
          description = starterEmerald.description,
          themeJson = ThemeJsonCodec.encode(starterEmerald),
          sourcePresetId = starterEmerald.sourcePresetId,
          updatedAt = System.currentTimeMillis() - 60_000L,
        ),
      )
    }
  }
}
