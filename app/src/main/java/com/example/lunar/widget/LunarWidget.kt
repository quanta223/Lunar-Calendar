package com.example.lunar.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.MainActivity
import com.example.R
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.DayDetail
import com.example.lunar.model.FestivalOccurrence
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.LocalizedStrings
import com.example.lunar.ui.LunarStringsProvider
import com.example.lunar.wallpaper.WallpaperPreferencesRepository
import com.example.lunar.wallpaper.WallpaperRenderer
import java.util.Locale

class LunarWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = LunarWidget()
}

class LunarWidget : GlanceAppWidget() {

  override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

  override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_BUCKETS)

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val appContext = context.applicationContext
    val repo = WallpaperPreferencesRepository(appContext)
    val language = runCatching { repo.getAppLanguage() }.getOrNull()
    val isVi = language?.isVietnameseActive() ?: true
    val settings = runCatching { repo.getCurrentSettings() }.getOrNull()

    val today = SimpleDate.today()
    val detail = LunarCalendarEngine.getDayDetail(today, today, isVi)
    val strings = LunarStringsProvider.get(isVi)
    val nextFestival = LunarCalendarEngine.findNextUpcomingFestival(today, isVi)

    // Render shared moon phase & optional wallpaper backdrop once before provideContent
    val moonBitmap = WidgetMoonRenderer.renderMoonBitmap(
      illuminationFraction = detail.moonPhase.illuminationFraction,
      isWaxing = detail.moonPhase.isWaxing,
      sizePx = 88
    )

    val activeTheme = settings?.activeAppTheme
    val backdropBitmap = activeTheme?.let { theme ->
      WallpaperRenderer.renderWidgetBackdropBitmap(
        context = appContext,
        theme = theme,
        visibility = settings.visibility,
        customPhotoFile = repo.customPhotoFile,
        width = 260,
        height = 260
      )
    }

    provideContent {
      val revision = currentState<Preferences>()[KEY_REVISION] ?: 0
      val size = LocalSize.current
      GlanceTheme {
        LunarWidgetContent(
          today = today,
          detail = detail,
          strings = strings,
          nextFestival = nextFestival,
          moonBitmap = moonBitmap,
          backdropBitmap = backdropBitmap,
          size = size,
          revision = revision
        )
      }
    }
  }

  override fun onCompositionError(
    context: Context,
    glanceId: GlanceId,
    appWidgetId: Int,
    throwable: Throwable,
  ) {
    val fallback = RemoteViews(context.packageName, R.layout.widget_lunar_initial)
    AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
  }

  companion object {
    val KEY_REVISION = intPreferencesKey("lunar_widget_revision")

    private val COMPACT_SIZE = DpSize(130.dp, 110.dp)
    private val MEDIUM_SIZE = DpSize(240.dp, 120.dp)
    private val LARGE_SIZE = DpSize(260.dp, 200.dp)

    private val RESPONSIVE_BUCKETS = setOf(
      COMPACT_SIZE,
      MEDIUM_SIZE,
      LARGE_SIZE
    )
  }
}

@Composable
private fun LunarWidgetContent(
  today: SimpleDate,
  detail: DayDetail,
  strings: LocalizedStrings,
  nextFestival: FestivalOccurrence?,
  moonBitmap: Bitmap,
  backdropBitmap: Bitmap?,
  size: DpSize,
  @Suppress("UNUSED_PARAMETER") revision: Int,
) {
  val hasWallpaper = backdropBitmap != null

  val cardBackground = ColorProvider(
    day = Color(0xFFFFFFFF),
    night = Color(0xFF121B31)
  )
  val cardSurfaceAccent = if (hasWallpaper) {
    ColorProvider(day = Color(0x550B1122), night = Color(0x660B1122))
  } else {
    ColorProvider(day = Color(0xFFF3EFE6), night = Color(0xFF1B2744))
  }
  val primaryText = if (hasWallpaper) {
    ColorProvider(day = Color(0xFFFDFBF7), night = Color(0xFFFDFBF7))
  } else {
    ColorProvider(day = Color(0xFF14223B), night = Color(0xFFF5F1E6))
  }
  val secondaryText = if (hasWallpaper) {
    ColorProvider(day = Color(0xFFD6E0F5), night = Color(0xFFD6E0F5))
  } else {
    ColorProvider(day = Color(0xFF47556E), night = Color(0xFFB5C0D8))
  }
  val lunarGold = if (hasWallpaper) {
    ColorProvider(day = Color(0xFFFFDF95), night = Color(0xFFFFDF95))
  } else {
    ColorProvider(day = Color(0xFF2B3E60), night = Color(0xFFE8C67D))
  }
  val festivalCoral = if (hasWallpaper) {
    ColorProvider(day = Color(0xFFFF967D), night = Color(0xFFFF967D))
  } else {
    ColorProvider(day = Color(0xFFE55335), night = Color(0xFFFF8D85))
  }

  val isLarge = size.height >= 180.dp && size.width >= 240.dp
  val isMedium = !isLarge && size.width >= 210.dp

  val locale = if (strings.isVietnamese) Locale("vi", "VN") else Locale.ENGLISH
  val weekdayUpper = strings.weekdaysFull[detail.gregorianDate.dayOfWeekIndex].uppercase(locale)
  val gregorianNumeric = if (strings.isVietnamese) {
    "${detail.gregorianDate.day}/${detail.gregorianDate.month}/${detail.gregorianDate.year}"
  } else {
    "${detail.gregorianDate.month}/${detail.gregorianDate.day}/${detail.gregorianDate.year}"
  }

  val lunarLineWithCanChi = if (strings.isVietnamese) {
    val leapText = if (detail.lunarDate.isLeapMonth) " Nhuận" else ""
    "${detail.lunarDate.day} Tháng ${detail.lunarDate.month}$leapText, ${detail.lunarDate.yearGanZhi}"
  } else {
    val leapText = if (detail.lunarDate.isLeapMonth) "Leap " else ""
    "${detail.lunarDate.day} $leapText${detail.lunarDate.monthNameLocalized}, ${detail.lunarDate.yearGanZhi}"
  }

  val moonName = strings.moonPhaseDisplayName(detail.moonPhase.phaseType)
  val litText = strings.litShortFormat.format(detail.moonPhase.illuminationPercent)
  val todayFestival = detail.festivals.firstOrNull()
  val solarTerm = detail.solarTerm

  val highlightLine = when {
    todayFestival != null -> todayFestival.name
    solarTerm != null -> if (strings.isVietnamese) "Tiết ${solarTerm.name}" else "${strings.solarTermPrefix}: ${solarTerm.name}"
    nextFestival != null -> {
      val daysAway = (nextFestival.gregorianDate.toEpochDay() - today.toEpochDay()).toInt()
      if (daysAway <= 0) {
        nextFestival.festival.name
      } else if (strings.isVietnamese) {
        "${nextFestival.festival.name} (${nextFestival.gregorianDate.day}/${nextFestival.gregorianDate.month})"
      } else {
        "${nextFestival.festival.name} (${nextFestival.gregorianDate.month}/${nextFestival.gregorianDate.day})"
      }
    }
    else -> "${detail.almanac.dayOfficer} · $moonName"
  }

  val rootModifier = GlanceModifier
    .fillMaxSize()
    .cornerRadius(26.dp)
    .let { mod ->
      if (backdropBitmap == null) mod.background(cardBackground) else mod
    }
    .clickable(actionStartActivity<MainActivity>())

  Box(modifier = rootModifier) {
    if (backdropBitmap != null) {
      Image(
        provider = ImageProvider(backdropBitmap),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = GlanceModifier.fillMaxSize().cornerRadius(26.dp)
      )
    }

    Column(
      modifier = GlanceModifier
        .fillMaxSize()
        .padding(if (isLarge) 14.dp else 12.dp)
    ) {
      when {
        isLarge -> {
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = weekdayUpper,
                style = TextStyle(
                  color = lunarGold,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
              Text(
                text = gregorianNumeric,
                style = TextStyle(
                  color = primaryText,
                  fontSize = 22.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
            }
            WidgetRefreshButton(tint = secondaryText, contentDescription = strings.widgetRefreshDesc)
          }

          Spacer(modifier = GlanceModifier.height(8.dp))

          Row(
            modifier = GlanceModifier
              .fillMaxWidth()
              .cornerRadius(16.dp)
              .background(cardSurfaceAccent)
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = lunarLineWithCanChi,
                style = TextStyle(
                  color = primaryText,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
              Spacer(modifier = GlanceModifier.height(2.dp))
              Text(
                text = if (strings.isVietnamese) {
                  "Ngày ${detail.lunarDate.dayGanZhi} · Tháng ${detail.lunarDate.monthGanZhi}"
                } else {
                  "${detail.lunarDate.dayGanZhi} · ${detail.lunarDate.monthGanZhi}"
                },
                style = TextStyle(
                  color = lunarGold,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Medium
                ),
                maxLines = 1
              )
              Text(
                text = "${detail.almanac.dayOfficer} · ${detail.almanac.dayOfficerBadge}",
                style = TextStyle(
                  color = secondaryText,
                  fontSize = 11.sp
                ),
                maxLines = 1
              )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Image(
                provider = ImageProvider(moonBitmap),
                contentDescription = moonName,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(44.dp)
              )
              Text(
                text = litText,
                style = TextStyle(
                  color = lunarGold,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium
                ),
                maxLines = 1
              )
            }
          }

          Spacer(modifier = GlanceModifier.height(8.dp))

          Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            Text(
              text = highlightLine,
              style = TextStyle(
                color = festivalCoral,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(3.dp))
            Text(
              text = "${strings.auspiciousLabel}: ${detail.almanac.auspicious.take(2).joinToString(", ")}",
              style = TextStyle(
                color = secondaryText,
                fontSize = 11.sp
              ),
              maxLines = 1
            )
            Text(
              text = "${strings.luckyDirectionPrefix}: ${detail.almanac.luckyDirection} · $moonName",
              style = TextStyle(
                color = secondaryText,
                fontSize = 11.sp
              ),
              maxLines = 1
            )
          }
        }

        isMedium -> {
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = GlanceModifier.defaultWeight(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = weekdayUpper,
                style = TextStyle(
                  color = primaryText,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
              Spacer(modifier = GlanceModifier.width(6.dp))
              Image(
                provider = ImageProvider(moonBitmap),
                contentDescription = moonName,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(16.dp)
              )
              Spacer(modifier = GlanceModifier.width(6.dp))
              Text(
                text = gregorianNumeric,
                style = TextStyle(
                  color = secondaryText,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium
                ),
                maxLines = 1
              )
            }
            WidgetRefreshButton(tint = secondaryText, contentDescription = strings.widgetRefreshDesc)
          }

          Row(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = lunarLineWithCanChi,
                style = TextStyle(
                  color = primaryText,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
              Spacer(modifier = GlanceModifier.height(2.dp))
              Text(
                text = if (strings.isVietnamese) {
                  "Ngày ${detail.lunarDate.dayGanZhi} · ${detail.almanac.dayOfficer} (${detail.almanac.dayOfficerBadge})"
                } else {
                  "${detail.lunarDate.dayGanZhi} · ${detail.almanac.dayOfficer}"
                },
                style = TextStyle(
                  color = secondaryText,
                  fontSize = 11.sp
                ),
                maxLines = 1
              )
              Spacer(modifier = GlanceModifier.height(3.dp))
              Text(
                text = highlightLine,
                style = TextStyle(
                  color = festivalCoral,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                ),
                maxLines = 1
              )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Image(
                provider = ImageProvider(moonBitmap),
                contentDescription = moonName,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(38.dp)
              )
              Text(
                text = litText,
                style = TextStyle(
                  color = lunarGold,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Medium
                ),
                maxLines = 1
              )
            }
          }
        }

        else -> {
          // Compact 2x2 inspired by screenshot: Uppercase weekday + moon dot, bold date, lunar + Can-Chi, festival in coral
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = weekdayUpper,
              style = TextStyle(
                color = primaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            Image(
              provider = ImageProvider(moonBitmap),
              contentDescription = moonName,
              contentScale = ContentScale.Fit,
              modifier = GlanceModifier.size(16.dp)
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
              text = "${detail.moonPhase.illuminationPercent}%",
              style = TextStyle(
                color = secondaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
              ),
              maxLines = 1
            )
          }

          Spacer(modifier = GlanceModifier.defaultWeight())

          Text(
            text = gregorianNumeric,
            style = TextStyle(
              color = primaryText,
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold
            ),
            maxLines = 1
          )

          Spacer(modifier = GlanceModifier.height(2.dp))

          Text(
            text = lunarLineWithCanChi,
            style = TextStyle(
              color = lunarGold,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium
            ),
            maxLines = 1
          )

          Spacer(modifier = GlanceModifier.height(3.dp))

          Text(
            text = highlightLine,
            style = TextStyle(
              color = festivalCoral,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            ),
            maxLines = 1
          )
        }
      }
    }
  }
}

@Composable
private fun WidgetRefreshButton(
  tint: androidx.glance.unit.ColorProvider,
  contentDescription: String,
) {
  Box(
    modifier = GlanceModifier
      .size(48.dp)
      .cornerRadius(24.dp)
      .clickable(actionRunCallback<RefreshLunarWidgetAction>()),
    contentAlignment = Alignment.Center
  ) {
    Image(
      provider = ImageProvider(R.drawable.ic_widget_refresh),
      contentDescription = contentDescription,
      colorFilter = ColorFilter.tint(tint),
      modifier = GlanceModifier.size(18.dp)
    )
  }
}

class RefreshLunarWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { prefs ->
      prefs[LunarWidget.KEY_REVISION] = (prefs[LunarWidget.KEY_REVISION] ?: 0) + 1
    }
    LunarWidget().update(context, glanceId)
  }
}

object LunarWidgetUpdater {
  suspend fun updateAll(context: Context) {
    runCatching {
      val manager = GlanceAppWidgetManager(context)
      val widget = LunarWidget()
      val glanceIds = manager.getGlanceIds(LunarWidget::class.java)
      for (glanceId in glanceIds) {
        updateAppWidgetState(context, glanceId) { prefs ->
          prefs[LunarWidget.KEY_REVISION] = (prefs[LunarWidget.KEY_REVISION] ?: 0) + 1
        }
        widget.update(context, glanceId)
      }
    }
  }

  fun isPinWidgetSupported(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appWidgetManager = AppWidgetManager.getInstance(context) ?: return false
    return runCatching { appWidgetManager.isRequestPinAppWidgetSupported }.getOrDefault(false)
  }

  fun requestPinWidget(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appWidgetManager = AppWidgetManager.getInstance(context) ?: return false
    return runCatching {
      if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
      val provider = ComponentName(context, LunarWidgetReceiver::class.java)
      appWidgetManager.requestPinAppWidget(provider, null, null)
    }.getOrDefault(false)
  }
}
