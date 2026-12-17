package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.lunar.ui.LocalizedStrings
import com.example.lunar.ui.LunarStringsProvider

enum class AppThemeMode(val labelEn: String, val labelVi: String) {
  SYSTEM("Auto", "Tự động"),
  NIGHT("Night Sky", "Đêm Sao"),
  PARCHMENT("Parchment", "Giấy Dó")
}

@Immutable
data class LunarExtendedColors(
  val auspiciousAccent: Color,
  val isNightTheme: Boolean,
  val moonDiscLit: Color,
  val moonDiscDark: Color,
  val moonHalo: Color,
)

val LocalLunarExtendedColors = staticCompositionLocalOf {
  LunarExtendedColors(
    auspiciousAccent = JadeAuspiciousDark,
    isNightTheme = true,
    moonDiscLit = Color(0xFFF6E7BD),
    moonDiscDark = Color(0xFF19223B),
    moonHalo = Color(0x44E8C67D),
  )
}

val LocalLunarStrings = staticCompositionLocalOf {
  LunarStringsProvider.get(isVietnamese = false)
}

private val NightColorScheme = darkColorScheme(
  primary = MoonGold,
  onPrimary = MoonGoldDarkText,
  primaryContainer = MoonGoldContainer,
  onPrimaryContainer = MoonGoldOnContainer,
  secondary = StarlightBlue,
  onSecondary = StarlightDarkText,
  secondaryContainer = StarlightContainer,
  onSecondaryContainer = StarlightOnContainer,
  tertiary = CinnabarBright,
  onTertiary = CinnabarDarkText,
  tertiaryContainer = CinnabarDarkContainer,
  onTertiaryContainer = CinnabarOnDarkContainer,
  background = NightSkyBackground,
  onBackground = NightOnBackground,
  surface = NightObservatorySurface,
  onSurface = NightOnBackground,
  surfaceVariant = NightSlateContainer,
  onSurfaceVariant = NightOnSurfaceVariant,
  surfaceContainerLowest = NightSkyBackground,
  surfaceContainerLow = NightObservatorySurface,
  surfaceContainer = NightSlateContainer,
  surfaceContainerHigh = NightSlateHigh,
  outline = NightOutline,
  outlineVariant = NightOutlineSubtle,
)

private val ParchmentColorScheme = lightColorScheme(
  primary = BurnishedGold,
  onPrimary = Color.White,
  primaryContainer = BurnishedGoldContainer,
  onPrimaryContainer = BurnishedGoldOnContainer,
  secondary = IndigoInk,
  onSecondary = Color.White,
  secondaryContainer = IndigoInkContainer,
  onSecondaryContainer = IndigoInkOnContainer,
  tertiary = CinnabarStamp,
  onTertiary = Color.White,
  tertiaryContainer = CinnabarLightContainer,
  onTertiaryContainer = CinnabarOnLightContainer,
  background = ParchmentBackground,
  onBackground = LightOnBackground,
  surface = ParchmentSurface,
  onSurface = LightOnBackground,
  surfaceVariant = ParchmentSurfaceHigh,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = ParchmentBackground,
  surfaceContainer = ParchmentSurface,
  surfaceContainerHigh = ParchmentSurfaceHigh,
  outline = LightOutline,
  outlineVariant = LightOutlineSubtle,
)

val LunarShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LunarCalendarTheme(
  themeMode: AppThemeMode = AppThemeMode.NIGHT,
  isVietnamese: Boolean = false,
  content: @Composable () -> Unit,
) {
  val useDark = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.NIGHT -> true
    AppThemeMode.PARCHMENT -> false
  }

  val colorScheme = if (useDark) NightColorScheme else ParchmentColorScheme
  val extendedColors = if (useDark) {
    LunarExtendedColors(
      auspiciousAccent = JadeAuspiciousDark,
      isNightTheme = true,
      moonDiscLit = Color(0xFFF6E7BE),
      moonDiscDark = Color(0xFF1A233D),
      moonHalo = Color(0x45E8C67D),
    )
  } else {
    LunarExtendedColors(
      auspiciousAccent = JadeAuspiciousLight,
      isNightTheme = false,
      moonDiscLit = Color(0xFFF4D58D),
      moonDiscDark = Color(0xFF283553),
      moonHalo = Color(0x388C6214),
    )
  }

  val strings = remember(isVietnamese) { LunarStringsProvider.get(isVietnamese) }
  val typography = remember(isVietnamese) { buildLunarTypography(isVietnamese) }

  CompositionLocalProvider(
    LocalLunarExtendedColors provides extendedColors,
    LocalLunarStrings provides strings
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = LunarShapes,
      content = content
    )
  }
}
