package com.example.lunar.wallpaper

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import com.example.lunar.ui.AppLanguage
import java.io.File

private val Context.wallpaperDataStore by preferencesDataStore(name = "lunar_wallpaper_prefs")

class WallpaperPreferencesRepository(private val context: Context) {

  private object Keys {
    val SELECTED_THEME = stringPreferencesKey("selected_theme")
    val ACTIVE_APP_THEME = stringPreferencesKey("active_app_theme")
    val VISIBILITY = stringPreferencesKey("wallpaper_visibility")
    val AUTO_CHANGE_HOLIDAY = booleanPreferencesKey("auto_change_holiday")
    val SHOW_MOON_OVERLAY = booleanPreferencesKey("show_moon_overlay")
    val LAST_AUTO_APPLIED_DATE = stringPreferencesKey("last_auto_applied_date")
    val HAS_CUSTOM_PHOTO = booleanPreferencesKey("has_custom_photo")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
  }

  val customPhotoFile: File
    get() = File(context.filesDir, "custom_lunar_wallpaper.jpg")

  val settingsFlow: Flow<WallpaperSettings> = context.wallpaperDataStore.data.map { prefs ->
    WallpaperSettings(
      selectedTheme = WallpaperTheme.fromId(prefs[Keys.SELECTED_THEME]),
      activeAppTheme = WallpaperTheme.fromIdOrNull(prefs[Keys.ACTIVE_APP_THEME]),
      visibility = WallpaperVisibility.fromId(prefs[Keys.VISIBILITY]),
      hasCustomPhoto = prefs[Keys.HAS_CUSTOM_PHOTO] == true && customPhotoFile.exists(),
      autoChangeOnHoliday = prefs[Keys.AUTO_CHANGE_HOLIDAY] ?: false,
      showMoonOverlay = prefs[Keys.SHOW_MOON_OVERLAY] ?: true,
      lastAutoAppliedDateIso = prefs[Keys.LAST_AUTO_APPLIED_DATE]
    )
  }

  suspend fun getCurrentSettings(): WallpaperSettings = settingsFlow.first()

  suspend fun getAppLanguage(): AppLanguage {
    val savedName = context.wallpaperDataStore.data.first()[Keys.APP_LANGUAGE]
    return AppLanguage.entries.firstOrNull { it.name == savedName } ?: AppLanguage.VIETNAMESE
  }

  suspend fun setAppLanguage(language: AppLanguage) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.APP_LANGUAGE] = language.name
    }
  }

  suspend fun setSelectedTheme(theme: WallpaperTheme) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.SELECTED_THEME] = theme.id
    }
  }

  suspend fun setVisibility(visibility: WallpaperVisibility) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.VISIBILITY] = visibility.id
    }
  }

  suspend fun setAutoChangeOnHoliday(enabled: Boolean) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.AUTO_CHANGE_HOLIDAY] = enabled
    }
  }

  suspend fun setShowMoonOverlay(enabled: Boolean) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.SHOW_MOON_OVERLAY] = enabled
    }
  }

  suspend fun recordApplied(theme: WallpaperTheme, dateIso: String, isAuto: Boolean) {
    context.wallpaperDataStore.edit { prefs ->
      prefs[Keys.SELECTED_THEME] = theme.id
      prefs[Keys.ACTIVE_APP_THEME] = theme.id
      if (isAuto) {
        prefs[Keys.LAST_AUTO_APPLIED_DATE] = dateIso
      }
    }
  }

  suspend fun clearActiveWallpaper() {
    context.wallpaperDataStore.edit { prefs ->
      prefs.remove(Keys.ACTIVE_APP_THEME)
    }
  }

  suspend fun saveCustomPhotoFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
    try {
      context.contentResolver.openInputStream(uri)?.use { input ->
        customPhotoFile.outputStream().use { output ->
          input.copyTo(output)
        }
      } ?: return@withContext false

      context.wallpaperDataStore.edit { prefs ->
        prefs[Keys.HAS_CUSTOM_PHOTO] = true
        prefs[Keys.SELECTED_THEME] = WallpaperTheme.CUSTOM_PHOTO.id
      }
      true
    } catch (_: Exception) {
      false
    }
  }
}
