package com.example.lunar.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.lunar.model.DayDetail
import com.example.lunar.wallpaper.WallpaperRenderer
import com.example.lunar.wallpaper.WallpaperTheme
import com.example.lunar.wallpaper.WallpaperVisibility
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalLunarStrings
import java.io.File
import kotlin.random.Random

@Composable
fun AppWallpaperBackdrop(
  activeTheme: WallpaperTheme?,
  visibility: WallpaperVisibility,
  themeMode: AppThemeMode,
  showMoonOverlay: Boolean,
  dayDetail: DayDetail,
  customPhotoFile: File?,
  customPhotoRevision: Int,
  modifier: Modifier = Modifier,
) {
  val isDarkTheme = when (themeMode) {
    AppThemeMode.NIGHT -> true
    AppThemeMode.PARCHMENT -> false
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Crossfade(
      targetState = activeTheme,
      animationSpec = tween(durationMillis = 450),
      label = "AppWallpaperCrossfade"
    ) { theme ->
      if (theme != null) {
        Box(modifier = Modifier.fillMaxSize()) {
          when (theme) {
            WallpaperTheme.OBSERVATORY -> Image(
              painter = painterResource(id = R.drawable.img_wp_observatory),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
            WallpaperTheme.LUNAR_NEW_YEAR -> Image(
              painter = painterResource(id = R.drawable.img_wp_tet),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
            WallpaperTheme.MID_AUTUMN -> Image(
              painter = painterResource(id = R.drawable.img_wp_midautumn),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
            WallpaperTheme.SPRING_BLOSSOM -> ProceduralSpringCanvas(Modifier.fillMaxSize())
            WallpaperTheme.SUMMER_SOLSTICE -> ProceduralSummerCanvas(Modifier.fillMaxSize())
            WallpaperTheme.WINTER_SOLSTICE -> ProceduralWinterCanvas(Modifier.fillMaxSize())
            WallpaperTheme.CUSTOM_PHOTO -> {
              val customBitmap = remember(customPhotoFile?.absolutePath, customPhotoRevision) {
                WallpaperRenderer.decodeCustomPhotoBitmap(customPhotoFile)
              }
              if (customBitmap != null) {
                Image(
                  bitmap = customBitmap.asImageBitmap(),
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              } else {
                Image(
                  painter = painterResource(id = R.drawable.img_wp_observatory),
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
            }
          }

          if (showMoonOverlay) {
            val strings = LocalLunarStrings.current
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 72.dp, end = 16.dp)
            ) {
              MoonPhaseCanvas(
                cycleFraction = dayDetail.moonPhase.cycleFraction,
                phaseLabel = strings.moonPhaseDisplayName(dayDetail.moonPhase.phaseType),
                modifier = Modifier.size(64.dp)
              )
            }
          }

          val scrimAlpha = if (isDarkTheme) visibility.darkScrimAlpha else visibility.lightScrimAlpha
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background.copy(alpha = scrimAlpha))
          )
        }
      }
    }
  }
}

@Composable
private fun ProceduralSpringCanvas(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(
        0f to Color(0xFF0E2926),
        0.42f to Color(0xFF1A433B),
        0.74f to Color(0xFF2D5E4E),
        1f to Color(0xFFDAB79E)
      )
    )
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(Color(0x55FFE6B8), Color.Transparent),
        center = Offset(w * 0.5f, h * 0.34f),
        radius = w.coerceAtLeast(h) * 0.45f
      )
    )
    val rng = Random(88)
    repeat(32) { idx ->
      val px = rng.nextFloat() * w
      val py = rng.nextFloat() * h * 0.8f
      val r = (w.coerceAtMost(h) * (0.008f + rng.nextFloat() * 0.011f)).coerceAtLeast(4f)
      val color = if (idx % 2 == 0) Color(0xAAFFD1DC) else Color(0xAAFFE39A)
      rotate(degrees = rng.nextFloat() * 360f, pivot = Offset(px, py)) {
        drawOval(
          color = color,
          topLeft = Offset(px - r, py - r * 0.55f),
          size = Size(r * 2f, r * 1.1f)
        )
      }
    }
  }
}

@Composable
private fun ProceduralSummerCanvas(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(
        0f to Color(0xFF15193B),
        0.38f to Color(0xFF3E285C),
        0.72f to Color(0xFFA74B58),
        1f to Color(0xFFE8A45C)
      )
    )
    drawRect(
      brush = Brush.radialGradient(
        colors = listOf(Color(0x99FFD57A), Color(0x33F28C5A), Color.Transparent),
        center = Offset(w * 0.5f, h * 0.44f),
        radius = w.coerceAtLeast(h) * 0.42f
      )
    )
  }
}

@Composable
private fun ProceduralWinterCanvas(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(
        0f to Color(0xFF060B18),
        0.4f to Color(0xFF0C1D3A),
        0.75f to Color(0xFF153459),
        1f to Color(0xFF1E4C6A)
      )
    )
    val auroraPath = Path().apply {
      moveTo(0f, h * 0.34f)
      cubicTo(w * 0.3f, h * 0.22f, w * 0.65f, h * 0.46f, w, h * 0.28f)
      lineTo(w, h * 0.50f)
      cubicTo(w * 0.65f, h * 0.62f, w * 0.3f, h * 0.40f, 0f, h * 0.48f)
      close()
    }
    drawPath(
      path = auroraPath,
      brush = Brush.horizontalGradient(
        colors = listOf(
          Color(0x0033C4B3),
          Color(0x4442D9C8),
          Color(0x3370A5FF),
          Color(0x0033C4B3)
        )
      )
    )
    val rng = Random(909)
    repeat(90) {
      val sx = rng.nextFloat() * w
      val sy = rng.nextFloat() * h * 0.7f
      val sr = (w.coerceAtMost(h) * (0.0014f + rng.nextFloat() * 0.0022f)).coerceAtLeast(1.5f)
      drawCircle(
        color = Color(0xCCEEF5FF).copy(alpha = 0.35f + rng.nextFloat() * 0.65f),
        radius = sr,
        center = Offset(sx, sy)
      )
    }
  }
}
