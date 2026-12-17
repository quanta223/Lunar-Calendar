package com.example.lunar.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.R
import com.example.lunar.model.DayDetail
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.random.Random

/**
 * Renders preview bitmaps and decodes custom user photos safely for the in-app Lunar Wallpaper
 * studio and backdrop renderer.
 */
object WallpaperRenderer {

  fun decodeCustomPhotoBitmap(file: File?, maxEdgePx: Int = 1600): Bitmap? {
    val validFile = file?.takeIf { it.exists() } ?: return null
    return try {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(validFile.absolutePath, opts)
      if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
      opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, maxEdgePx, maxEdgePx)
      opts.inJustDecodeBounds = false
      BitmapFactory.decodeFile(validFile.absolutePath, opts)
    } catch (_: Throwable) {
      null
    }
  }

  fun renderPreviewBitmap(
    context: Context,
    theme: WallpaperTheme,
    detail: DayDetail,
    showMoonOverlay: Boolean,
    isVietnamese: Boolean,
    customPhotoFile: File?,
    width: Int = 540,
    height: Int = 1080,
  ): Bitmap = renderBitmap(
    context = context,
    theme = theme,
    detail = detail,
    showMoonOverlay = showMoonOverlay,
    isVietnamese = isVietnamese,
    customPhotoFile = customPhotoFile,
    width = width,
    height = height
  )

  /**
   * Renders a compact RGB_565 backdrop bitmap (~135 KB) for the home screen widget matching
   * the user's active in-app wallpaper and readability scrim intensity.
   */
  fun renderWidgetBackdropBitmap(
    context: Context,
    theme: WallpaperTheme,
    visibility: WallpaperVisibility,
    customPhotoFile: File?,
    width: Int = 260,
    height: Int = 260,
  ): Bitmap {
    val safeW = width.coerceIn(120, 320)
    val safeH = height.coerceIn(120, 320)
    val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.RGB_565)
    val canvas = Canvas(bitmap)

    when (theme) {
      WallpaperTheme.OBSERVATORY -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_observatory, safeW, safeH)
      WallpaperTheme.LUNAR_NEW_YEAR -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_tet, safeW, safeH)
      WallpaperTheme.MID_AUTUMN -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_midautumn, safeW, safeH)
      WallpaperTheme.SPRING_BLOSSOM -> drawProceduralSpring(canvas, safeW, safeH)
      WallpaperTheme.SUMMER_SOLSTICE -> drawProceduralSummer(canvas, safeW, safeH)
      WallpaperTheme.WINTER_SOLSTICE -> drawProceduralWinter(canvas, safeW, safeH)
      WallpaperTheme.CUSTOM_PHOTO -> {
        val loaded = customPhotoFile?.takeIf { it.exists() }?.let { file ->
          decodeSampledFileCenterCrop(file, canvas, safeW, safeH)
        } ?: false
        if (!loaded) {
          drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_observatory, safeW, safeH)
        }
      }
    }

    val scrimAlpha = (visibility.darkScrimAlpha * 0.85f).coerceIn(0.28f, 0.78f)
    val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = android.graphics.Color.argb((scrimAlpha * 255f).toInt(), 9, 14, 28)
    }
    canvas.drawRect(0f, 0f, safeW.toFloat(), safeH.toFloat(), scrimPaint)
    return bitmap
  }

  private fun renderBitmap(
    context: Context,
    theme: WallpaperTheme,
    detail: DayDetail,
    showMoonOverlay: Boolean,
    isVietnamese: Boolean,
    customPhotoFile: File?,
    width: Int,
    height: Int,
  ): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    when (theme) {
      WallpaperTheme.OBSERVATORY -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_observatory, width, height)
      WallpaperTheme.LUNAR_NEW_YEAR -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_tet, width, height)
      WallpaperTheme.MID_AUTUMN -> drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_midautumn, width, height)
      WallpaperTheme.SPRING_BLOSSOM -> drawProceduralSpring(canvas, width, height)
      WallpaperTheme.SUMMER_SOLSTICE -> drawProceduralSummer(canvas, width, height)
      WallpaperTheme.WINTER_SOLSTICE -> drawProceduralWinter(canvas, width, height)
      WallpaperTheme.CUSTOM_PHOTO -> {
        val loaded = customPhotoFile?.takeIf { it.exists() }?.let { file ->
          decodeSampledFileCenterCrop(file, canvas, width, height)
        } ?: false
        if (!loaded) {
          drawDrawableCenterCrop(context, canvas, R.drawable.img_wp_observatory, width, height)
        }
      }
    }

    if (showMoonOverlay) {
      drawLunarOverlayBadge(canvas, width, height, detail, isVietnamese)
    }

    return bitmap
  }

  private fun drawDrawableCenterCrop(
    context: Context,
    canvas: Canvas,
    resId: Int,
    width: Int,
    height: Int,
  ) {
    val opts = BitmapFactory.Options().apply {
      inJustDecodeBounds = true
      inScaled = false
    }
    BitmapFactory.decodeResource(context.resources, resId, opts)
    opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, width, height)
    opts.inJustDecodeBounds = false
    opts.inScaled = false
    val src = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return
    drawCenterCroppedBitmap(canvas, src, width, height)
    src.recycle()
  }

  private fun decodeSampledFileCenterCrop(
    file: File,
    canvas: Canvas,
    width: Int,
    height: Int,
  ): Boolean {
    return try {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(file.absolutePath, opts)
      if (opts.outWidth <= 0 || opts.outHeight <= 0) return false
      opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, width, height)
      opts.inJustDecodeBounds = false
      val src = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return false
      drawCenterCroppedBitmap(canvas, src, width, height)
      src.recycle()
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun drawCenterCroppedBitmap(
    canvas: Canvas,
    src: Bitmap,
    dstW: Int,
    dstH: Int,
  ) {
    val srcAspect = src.width.toFloat() / src.height.toFloat()
    val dstAspect = dstW.toFloat() / dstH.toFloat()
    val srcRect = if (srcAspect > dstAspect) {
      val cropW = (src.height * dstAspect).toInt()
      val left = (src.width - cropW) / 2
      Rect(left, 0, left + cropW, src.height)
    } else {
      val cropH = (src.width / dstAspect).toInt()
      val top = (src.height - cropH) / 2
      Rect(0, top, src.width, top + cropH)
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(src, srcRect, Rect(0, 0, dstW, dstH), paint)
  }

  private fun drawProceduralSpring(canvas: Canvas, w: Int, h: Int) {
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        0f, 0f, 0f, h.toFloat(),
        intArrayOf(0xFF0E2926.toInt(), 0xFF1A433B.toInt(), 0xFF2D5E4E.toInt(), 0xFFDAB79E.toInt()),
        floatArrayOf(0f, 0.42f, 0.74f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    drawStars(canvas, w, h * 0.55f, seed = 310, count = 65, color = 0x88FFF6DC.toInt())

    val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        w * 0.5f, h * 0.34f, w * 0.55f,
        intArrayOf(0x55FFE6B8, 0x00FFE6B8),
        null,
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawCircle(w * 0.5f, h * 0.34f, w * 0.55f, glow)

    drawMountainRange(canvas, w, h, baseRatio = 0.74f, color = 0xAA17362E.toInt(), seed = 12)
    drawMountainRange(canvas, w, h, baseRatio = 0.83f, color = 0xFF0B201C.toInt(), seed = 29)

    val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rng = Random(88)
    repeat(32) {
      val px = rng.nextFloat() * w
      val py = rng.nextFloat() * h * 0.78f
      val r = w * (0.008f + rng.nextFloat() * 0.011f)
      petalPaint.color = if (it % 2 == 0) 0xAAFFD1DC.toInt() else 0xAAFFE39A.toInt()
      canvas.save()
      canvas.translate(px, py)
      canvas.rotate(rng.nextFloat() * 360f)
      canvas.drawOval(RectF(-r, -r * 0.55f, r, r * 0.55f), petalPaint)
      canvas.restore()
    }
  }

  private fun drawProceduralSummer(canvas: Canvas, w: Int, h: Int) {
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        0f, 0f, 0f, h.toFloat(),
        intArrayOf(0xFF15193B.toInt(), 0xFF3E285C.toInt(), 0xFFA74B58.toInt(), 0xFFE8A45C.toInt()),
        floatArrayOf(0f, 0.38f, 0.72f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    drawStars(canvas, w, h * 0.48f, seed = 505, count = 75, color = 0x99FFF5DC.toInt())

    val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        w * 0.5f, h * 0.46f, w * 0.42f,
        intArrayOf(0x99FFD57A.toInt(), 0x33F28C5A, 0x00F28C5A),
        floatArrayOf(0f, 0.48f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawCircle(w * 0.5f, h * 0.46f, w * 0.42f, sunPaint)

    drawMountainRange(canvas, w, h, baseRatio = 0.73f, color = 0xBB3A223E.toInt(), seed = 44)
    drawMountainRange(canvas, w, h, baseRatio = 0.84f, color = 0xFF151226.toInt(), seed = 77)
  }

  private fun drawProceduralWinter(canvas: Canvas, w: Int, h: Int) {
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        0f, 0f, 0f, h.toFloat(),
        intArrayOf(0xFF060B18.toInt(), 0xFF0C1D3A.toInt(), 0xFF153459.toInt(), 0xFF1E4C6A.toInt()),
        floatArrayOf(0f, 0.4f, 0.75f, 1f),
        Shader.TileMode.CLAMP
      )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val auroraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(
        0f, h * 0.2f, w.toFloat(), h * 0.52f,
        intArrayOf(0x0033C4B3, 0x4442D9C8, 0x3370A5FF, 0x0033C4B3),
        null,
        Shader.TileMode.CLAMP
      )
    }
    val auroraPath = Path().apply {
      moveTo(0f, h * 0.34f)
      cubicTo(w * 0.3f, h * 0.22f, w * 0.65f, h * 0.46f, w.toFloat(), h * 0.28f)
      lineTo(w.toFloat(), h * 0.50f)
      cubicTo(w * 0.65f, h * 0.62f, w * 0.3f, h * 0.40f, 0f, h * 0.48f)
      close()
    }
    canvas.drawPath(auroraPath, auroraPaint)

    drawStars(canvas, w, h * 0.68f, seed = 909, count = 110, color = 0xCCEEF5FF.toInt())
    drawMountainRange(canvas, w, h, baseRatio = 0.76f, color = 0xAA0B1C32.toInt(), seed = 51)
    drawMountainRange(canvas, w, h, baseRatio = 0.85f, color = 0xFF060E1C.toInt(), seed = 63)
  }

  private fun drawStars(canvas: Canvas, w: Int, maxY: Float, seed: Int, count: Int, color: Int) {
    val rng = Random(seed)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    repeat(count) {
      val sx = rng.nextFloat() * w
      val sy = rng.nextFloat() * maxY
      val sr = w * (0.0014f + rng.nextFloat() * 0.0024f)
      paint.alpha = (90 + rng.nextInt(165)).coerceIn(0, 255)
      canvas.drawCircle(sx, sy, sr, paint)
    }
  }

  private fun drawMountainRange(
    canvas: Canvas,
    w: Int,
    h: Int,
    baseRatio: Float,
    color: Int,
    seed: Int,
  ) {
    val rng = Random(seed)
    val path = Path()
    val baseY = h * baseRatio
    path.moveTo(0f, h.toFloat())
    path.lineTo(0f, baseY)
    val steps = 8
    val stepW = w.toFloat() / steps
    for (i in 1..steps) {
      val peakOffset = (rng.nextFloat() - 0.5f) * h * 0.09f
      path.lineTo(i * stepW, baseY + peakOffset)
    }
    path.lineTo(w.toFloat(), h.toFloat())
    path.close()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.drawPath(path, paint)
  }

  private fun drawLunarOverlayBadge(
    canvas: Canvas,
    w: Int,
    h: Int,
    detail: DayDetail,
    isVietnamese: Boolean,
  ) {
    val cardW = w * 0.84f
    val cardH = h * 0.12f
    val left = (w - cardW) / 2f
    val top = h * 0.76f
    val rect = RectF(left, top, left + cardW, top + cardH)
    val corner = cardH * 0.28f

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0xAA0B1020.toInt()
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0x66E8C67D
      style = Paint.Style.STROKE
      strokeWidth = (w * 0.0025f).coerceAtLeast(1.5f)
    }
    canvas.drawRoundRect(rect, corner, corner, bgPaint)
    canvas.drawRoundRect(rect, corner, corner, borderPaint)

    val moonRadius = cardH * 0.27f
    val moonCx = left + cardH * 0.48f
    val moonCy = top + cardH * 0.50f
    drawAndroidCanvasMoon(canvas, moonCx, moonCy, moonRadius, detail.moonPhase.cycleFraction)

    val textLeft = moonCx + moonRadius + cardH * 0.20f
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0xFFF7E7BE.toInt()
      textSize = w * 0.036f
      typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0xFFD4DDF4.toInt()
      textSize = w * 0.025f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    val primaryLine = detail.lunarDate.fullDisplay
    val festival = detail.festivals.firstOrNull()
    val secondaryLine = when {
      festival != null -> festival.name
      isVietnamese -> "${detail.lunarDate.yearGanZhiSecondary} · Sáng ${detail.moonPhase.illuminationPercent}%"
      else -> "${detail.lunarDate.yearGanZhi} (${detail.lunarDate.zodiacLocalized}) · ${detail.moonPhase.illuminationPercent}% lit"
    }

    canvas.drawText(primaryLine, textLeft, top + cardH * 0.44f, titlePaint)
    canvas.drawText(secondaryLine, textLeft, top + cardH * 0.74f, subPaint)
  }

  private fun drawAndroidCanvasMoon(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    cycleFraction: Double,
  ) {
    val norm = ((cycleFraction % 1.0) + 1.0) % 1.0
    val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A233D.toInt() }
    val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF6E7BE.toInt() }
    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0x66F6E7BE
      style = Paint.Style.STROKE
      strokeWidth = (r * 0.08f).coerceAtLeast(1f)
    }

    canvas.drawCircle(cx, cy, r, darkPaint)
    if (norm < 0.02 || norm > 0.98) {
      canvas.drawCircle(cx, cy, r, rimPaint)
      return
    }
    if (abs(norm - 0.5) < 0.02) {
      canvas.drawCircle(cx, cy, r, litPaint)
      return
    }

    val cosP = cos(norm * 2.0 * PI).toFloat()
    val termRx = (abs(cosP) * r).coerceAtLeast(0.5f)
    val oval = RectF(cx - r, cy - r, cx + r, cy + r)
    val termOval = RectF(cx - termRx, cy - r, cx + termRx, cy + r)
    val path = Path()
    if (norm < 0.5) {
      path.arcTo(oval, -90f, 180f, true)
      path.arcTo(termOval, 90f, if (norm < 0.25) -180f else 180f, false)
    } else {
      path.arcTo(oval, 90f, 180f, true)
      path.arcTo(termOval, -90f, if (norm < 0.75) 180f else -180f, false)
    }
    path.close()
    canvas.drawPath(path, litPaint)
    canvas.drawCircle(cx, cy, r, rimPaint)
  }

  private fun calculateInSampleSize(srcW: Int, srcH: Int, reqW: Int, reqH: Int): Int {
    var inSampleSize = 1
    if (srcH > reqH || srcW > reqW) {
      val halfH = srcH / 2
      val halfW = srcW / 2
      while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
        inSampleSize *= 2
      }
    }
    return inSampleSize
  }
}
