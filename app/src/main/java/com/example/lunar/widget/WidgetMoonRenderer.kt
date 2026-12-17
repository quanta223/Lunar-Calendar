package com.example.lunar.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs

object WidgetMoonRenderer {
  /**
   * Renders a compact, crisp lunar phase bitmap (96x96 px max, ~36 KB) for home screen widgets.
   * Shared across all responsive Glance sizes to keep RemoteViews memory usage minimal.
   */
  fun renderMoonBitmap(
    illuminationFraction: Double,
    isWaxing: Boolean,
    sizePx: Int = 88,
  ): Bitmap {
    val safeSize = sizePx.coerceIn(48, 128)
    val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = safeSize / 2f
    val cy = safeSize / 2f
    val radius = safeSize * 0.34f

    // Subtle celestial glow behind the lunar disc
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        cx,
        cy,
        radius * 1.45f,
        intArrayOf(
          Color.argb(95, 245, 210, 120),
          Color.argb(30, 245, 210, 120),
          Color.TRANSPARENT
        ),
        floatArrayOf(0.5f, 0.8f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawCircle(cx, cy, radius * 1.45f, glowPaint)

    // Unlit lunar disc base
    val darkDiscPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(30, 38, 62)
    }
    canvas.drawCircle(cx, cy, radius, darkDiscPaint)

    val f = illuminationFraction.coerceIn(0.0, 1.0).toFloat()
    if (f > 0.015f) {
      val litPath = buildLitMoonPath(cx, cy, radius, f, isWaxing)
      val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
          cx - radius * 0.25f,
          cy - radius * 0.25f,
          radius * 1.3f,
          Color.rgb(255, 246, 214),
          Color.rgb(227, 189, 108),
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawPath(litPath, litPaint)

      // Faint lunar maria texture
      val craterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(36, 118, 98, 62)
      }
      canvas.save()
      canvas.clipPath(litPath)
      canvas.drawCircle(cx - radius * 0.22f, cy - radius * 0.16f, radius * 0.22f, craterPaint)
      canvas.drawCircle(cx + radius * 0.20f, cy + radius * 0.20f, radius * 0.26f, craterPaint)
      canvas.drawCircle(cx - radius * 0.08f, cy + radius * 0.34f, radius * 0.14f, craterPaint)
      canvas.restore()
    }

    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = safeSize * 0.022f
      color = Color.argb(140, 244, 216, 146)
    }
    canvas.drawCircle(cx, cy, radius, rimPaint)

    return bitmap
  }

  private fun buildLitMoonPath(
    cx: Float,
    cy: Float,
    r: Float,
    fraction: Float,
    isWaxing: Boolean,
  ): Path {
    val path = Path()
    val oval = RectF(cx - r, cy - r, cx + r, cy + r)
    val k = (1f - 2f * fraction).coerceIn(-1f, 1f)
    val rx = abs(k) * r
    val termOval = RectF(cx - rx, cy - r, cx + rx, cy + r)

    if (isWaxing) {
      path.addArc(oval, -90f, 180f)
      if (rx < 0.6f) {
        path.lineTo(cx, cy - r)
      } else if (k >= 0f) {
        path.arcTo(termOval, 90f, -180f, false)
      } else {
        path.arcTo(termOval, 90f, 180f, false)
      }
    } else {
      path.addArc(oval, 90f, 180f)
      if (rx < 0.6f) {
        path.lineTo(cx, cy + r)
      } else if (k >= 0f) {
        path.arcTo(termOval, -90f, -180f, false)
      } else {
        path.arcTo(termOval, -90f, 180f, false)
      }
    }
    path.close()
    return path
  }
}
