package com.example.lunar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLunarExtendedColors
import com.example.ui.theme.LocalLunarStrings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/**
 * Renders an astronomically accurate lunar disc on Canvas for any [cycleFraction] in [0.0, 1.0].
 * 0.0 = New Moon, 0.25 = First Quarter (right half lit), 0.5 = Full Moon, 0.75 = Last Quarter (left half lit).
 */
@Composable
fun MoonPhaseCanvas(
  cycleFraction: Double,
  phaseLabel: String,
  modifier: Modifier = Modifier,
  showHalo: Boolean = true,
) {
  val ext = LocalLunarExtendedColors.current
  val strings = LocalLunarStrings.current
  val litColor = ext.moonDiscLit
  val darkColor = ext.moonDiscDark
  val haloColor = ext.moonHalo

  Canvas(
    modifier = modifier.semantics {
      contentDescription = strings.moonIllustrationDescFormat.format(phaseLabel)
    }
  ) {
    val diameter = size.minDimension
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = if (showHalo) diameter * 0.37f else diameter * 0.45f

    if (showHalo) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(haloColor, haloColor.copy(alpha = 0.08f), Color.Transparent),
          center = center,
          radius = diameter * 0.5f
        ),
        radius = diameter * 0.5f,
        center = center
      )
    }

    drawLunarDisc(
      center = center,
      radius = radius,
      cycleFraction = cycleFraction,
      litColor = litColor,
      darkColor = darkColor,
      drawCraters = radius > 14f
    )
  }
}

@Composable
fun MiniMoonGlyph(
  cycleFraction: Double,
  modifier: Modifier = Modifier.size(12.dp),
) {
  val ext = LocalLunarExtendedColors.current
  Canvas(modifier = modifier) {
    val radius = size.minDimension * 0.44f
    val center = Offset(size.width / 2f, size.height / 2f)
    drawLunarDisc(
      center = center,
      radius = radius,
      cycleFraction = cycleFraction,
      litColor = ext.moonDiscLit,
      darkColor = ext.moonDiscDark,
      drawCraters = false
    )
  }
}

private fun DrawScope.drawLunarDisc(
  center: Offset,
  radius: Float,
  cycleFraction: Double,
  litColor: Color,
  darkColor: Color,
  drawCraters: Boolean,
) {
  val normalized = ((cycleFraction % 1.0) + 1.0) % 1.0
  val phaseAngle = normalized * 2.0 * PI

  // 1. Base dark lunar sphere
  drawCircle(
    color = darkColor,
    radius = radius,
    center = center
  )

  // 2. Lit portion using exact limb + terminator ellipse geometry
  // cos(phaseAngle): +1 at New Moon, 0 at Quarters, -1 at Full Moon
  val cosP = cos(phaseAngle).toFloat()
  val isWaxing = normalized < 0.5
  val litPath = Path()

  val ovalRect = Rect(
    left = center.x - radius,
    top = center.y - radius,
    right = center.x + radius,
    bottom = center.y + radius
  )

  // Terminator horizontal semi-axis rx = |cosP| * radius
  val terminatorRx = abs(cosP) * radius
  val termRect = Rect(
    left = center.x - terminatorRx.coerceAtLeast(0.5f),
    top = center.y - radius,
    right = center.x + terminatorRx.coerceAtLeast(0.5f),
    bottom = center.y + radius
  )

  if (normalized < 0.015 || normalized > 0.985) {
    // New moon: subtle rim only
    drawCircle(
      color = litColor.copy(alpha = 0.28f),
      radius = radius,
      center = center,
      style = Stroke(width = (radius * 0.07f).coerceAtLeast(1f))
    )
    return
  }

  if (abs(normalized - 0.5) < 0.015) {
    // Full moon
    drawCircle(
      color = litColor,
      radius = radius,
      center = center
    )
  } else {
    if (isWaxing) {
      // Right limb is lit: arc from -90 deg (top) clockwise +180 deg to +90 deg (bottom)
      litPath.arcTo(ovalRect, -90f, 180f, forceMoveTo = true)
      if (normalized < 0.25) {
        // Waxing Crescent: terminator curves right (from bottom +90 up -180 to top -90)
        litPath.arcTo(termRect, 90f, -180f, forceMoveTo = false)
      } else {
        // Waxing Gibbous: terminator curves left (from bottom +90 clockwise +180 to top -90)
        litPath.arcTo(termRect, 90f, 180f, forceMoveTo = false)
      }
      litPath.close()
    } else {
      // Waning: left limb is lit: arc from +90 deg (bottom) clockwise +180 deg to -90 deg (top)
      litPath.arcTo(ovalRect, 90f, 180f, forceMoveTo = true)
      if (normalized < 0.75) {
        // Waning Gibbous: terminator curves right (from top -90 clockwise +180 to bottom +90)
        litPath.arcTo(termRect, -90f, 180f, forceMoveTo = false)
      } else {
        // Waning Crescent: terminator curves left (from top -90 counter-clockwise -180 to bottom +90)
        litPath.arcTo(termRect, -90f, -180f, forceMoveTo = false)
      }
      litPath.close()
    }

    drawPath(path = litPath, color = litColor)
  }

  // Subtle lunar maria craters on large moon discs
  if (drawCraters) {
    val mareColor = darkColor.copy(alpha = 0.14f)
    drawCircle(
      color = mareColor,
      radius = radius * 0.21f,
      center = Offset(center.x - radius * 0.24f, center.y - radius * 0.18f)
    )
    drawCircle(
      color = mareColor,
      radius = radius * 0.15f,
      center = Offset(center.x + radius * 0.22f, center.y - radius * 0.25f)
    )
    drawCircle(
      color = mareColor,
      radius = radius * 0.18f,
      center = Offset(center.x + radius * 0.12f, center.y + radius * 0.22f)
    )
    drawCircle(
      color = mareColor,
      radius = radius * 0.10f,
      center = Offset(center.x - radius * 0.34f, center.y + radius * 0.24f)
    )
  }

  // Delicate outer orbital rim
  drawCircle(
    color = litColor.copy(alpha = 0.30f),
    radius = radius,
    center = center,
    style = Stroke(width = (radius * 0.035f).coerceAtLeast(0.8f))
  )
}
