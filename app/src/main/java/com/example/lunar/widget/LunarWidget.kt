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
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.LocalizedStrings
import com.example.lunar.ui.LunarStringsProvider
import com.example.lunar.wallpaper.HolidayWallpaperMatch
import com.example.lunar.wallpaper.HolidayWallpaperMatcher
import com.example.lunar.wallpaper.WallpaperPreferencesRepository
import kotlin.math.roundToInt

class LunarWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = LunarWidget()
}

class LunarWidget : GlanceAppWidget() {

  override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

  override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_BUCKETS)

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val repo = WallpaperPreferencesRepository(context.applicationContext)
    val language = runCatching { repo.getAppLanguage() }.getOrNull()
    val isVi = language?.isVietnameseActive()
      ?: java.util.Locale.getDefault().language.equals("vi", ignoreCase = true)

    val today = SimpleDate.today()
    val detail = LunarCalendarEngine.getDayDetail(today, today, isVi)
    val strings = LunarStringsProvider.get(isVi)
    val upcomingMatch = HolidayWallpaperMatcher.findUpcomingHolidayMatches(today, limit = 1).firstOrNull()

    // Decode/render shared moon phase bitmap once before provideContent across all size buckets
    val moonBitmap = WidgetMoonRenderer.renderMoonBitmap(
      illuminationFraction = detail.moonPhase.illuminationFraction,
      isWaxing = detail.moonPhase.isWaxing,
      sizePx = 88
    )

    provideContent {
      val revision = currentState<Preferences>()[KEY_REVISION] ?: 0
      val size = LocalSize.current
      GlanceTheme {
        LunarWidgetContent(
          detail = detail,
          strings = strings,
          upcomingMatch = upcomingMatch,
          moonBitmap = moonBitmap,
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
  detail: DayDetail,
  strings: LocalizedStrings,
  upcomingMatch: HolidayWallpaperMatch?,
  moonBitmap: Bitmap,
  size: DpSize,
  @Suppress("UNUSED_PARAMETER") revision: Int,
) {
  val cardBackground = ColorProvider(
    day = Color(0xFFFBF8F1),
    night = Color(0xFF121B31)
  )
  val cardSurfaceAccent = ColorProvider(
    day = Color(0xFFEFE6D2),
    night = Color(0xFF1B2744)
  )
  val primaryText = ColorProvider(
    day = Color(0xFF1C2333),
    night = Color(0xFFF5F1E6)
  )
  val secondaryText = ColorProvider(
    day = Color(0xFF5A6378),
    night = Color(0xFFB5C0D8)
  )
  val lunarGold = ColorProvider(
    day = Color(0xFF9C6B14),
    night = Color(0xFFE8C67D)
  )
  val festivalCoral = ColorProvider(
    day = Color(0xFFB83A33),
    night = Color(0xFFFF8D85)
  )
  val auspiciousTeal = ColorProvider(
    day = Color(0xFF237059),
    night = Color(0xFF7AD6B7)
  )

  val isLarge = size.height >= 180.dp && size.width >= 240.dp
  val isMedium = !isLarge && size.width >= 210.dp

  val gregorianShort = strings.formatGregorianShort(
    detail.gregorianDate.year,
    detail.gregorianDate.month,
    detail.gregorianDate.day
  )
  val weekdayShort = strings.weekdaysShort[detail.gregorianDate.dayOfWeekIndex]
  val weekdayFull = strings.weekdaysFull[detail.gregorianDate.dayOfWeekIndex]
  val moonName = strings.moonPhaseDisplayName(detail.moonPhase.phaseType)
  val litText = strings.litShortFormat.format(detail.moonPhase.illuminationPercent)
  val festival = detail.festivals.firstOrNull()
  val solarTerm = detail.solarTerm

  val lunarDateNumeric = if (detail.lunarDate.isLeapMonth) {
    "${detail.lunarDate.day}/${detail.lunarDate.month}*"
  } else {
    "${detail.lunarDate.day}/${detail.lunarDate.month}"
  }

  Column(
    modifier = GlanceModifier
      .fillMaxSize()
      .cornerRadius(22.dp)
      .background(cardBackground)
      .clickable(actionStartActivity<MainActivity>())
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
              text = strings.appTitle,
              style = TextStyle(
                color = lunarGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
            Text(
              text = "$weekdayFull, $gregorianShort",
              style = TextStyle(
                color = secondaryText,
                fontSize = 12.sp
              ),
              maxLines = 1
            )
          }
          WidgetRefreshButton(tint = secondaryText, contentDescription = strings.widgetRefreshDesc)
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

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
              text = "${detail.lunarDate.dayNameLocalized} · ${detail.lunarDate.monthNameLocalized}",
              style = TextStyle(
                color = primaryText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
              text = "${detail.lunarDate.yearGanZhi} (${detail.lunarDate.zodiacLocalized})",
              style = TextStyle(
                color = lunarGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
              ),
              maxLines = 1
            )
            Text(
              text = "${detail.lunarDate.dayGanZhi} · ${detail.lunarDate.monthGanZhi}",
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

        Spacer(modifier = GlanceModifier.height(10.dp))

        Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
          if (festival != null) {
            Text(
              text = "• ${festival.name}",
              style = TextStyle(
                color = festivalCoral,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
          } else if (solarTerm != null) {
            Text(
              text = "• ${strings.solarTermPrefix}: ${solarTerm.name}",
              style = TextStyle(
                color = auspiciousTeal,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
          } else {
            Text(
              text = "${detail.almanac.dayOfficer} · $moonName",
              style = TextStyle(
                color = primaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
              ),
              maxLines = 1
            )
          }

          Spacer(modifier = GlanceModifier.height(3.dp))
          Text(
            text = "${strings.auspiciousLabel}: ${detail.almanac.auspicious.take(2).joinToString(", ")}",
            style = TextStyle(
              color = secondaryText,
              fontSize = 11.sp
            ),
            maxLines = 1
          )
          if (upcomingMatch != null) {
            Spacer(modifier = GlanceModifier.height(2.dp))
            val nextDate = strings.formatGregorianShort(
              upcomingMatch.date.year,
              upcomingMatch.date.month,
              upcomingMatch.date.day
            )
            Text(
              text = "$nextDate · ${upcomingMatch.localizedReason(strings.isVietnamese)}",
              style = TextStyle(
                color = secondaryText,
                fontSize = 11.sp
              ),
              maxLines = 1
            )
          }
        }
      }

      isMedium -> {
        Row(
          modifier = GlanceModifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "$weekdayShort, $gregorianShort",
            style = TextStyle(
              color = secondaryText,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
          )
          WidgetRefreshButton(tint = secondaryText, contentDescription = strings.widgetRefreshDesc)
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        Row(
          modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
              text = "${detail.lunarDate.dayNameLocalized} · ${detail.lunarDate.monthNameLocalized}",
              style = TextStyle(
                color = primaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
              ),
              maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
              text = "${detail.lunarDate.yearGanZhi} · ${detail.lunarDate.dayGanZhi}",
              style = TextStyle(
                color = lunarGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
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
                fontSize = 10.sp
              ),
              maxLines = 1
            )
          }
        }

        val highlightText = when {
          festival != null -> festival.name
          solarTerm != null -> "${strings.solarTermPrefix}: ${solarTerm.name}"
          else -> "${detail.almanac.dayOfficer} · $moonName"
        }
        val highlightColor = when {
          festival != null -> festivalCoral
          solarTerm != null -> auspiciousTeal
          else -> secondaryText
        }
        Text(
          text = highlightText,
          style = TextStyle(
            color = highlightColor,
            fontSize = 11.sp,
            fontWeight = if (festival != null || solarTerm != null) FontWeight.Bold else FontWeight.Normal
          ),
          maxLines = 1
        )
      }

      else -> {
        Row(
          modifier = GlanceModifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "$weekdayShort ${detail.gregorianDate.day}/${detail.gregorianDate.month}",
            style = TextStyle(
              color = secondaryText,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
          )
          Image(
            provider = ImageProvider(moonBitmap),
            contentDescription = moonName,
            contentScale = ContentScale.Fit,
            modifier = GlanceModifier.size(26.dp)
          )
        }

        Spacer(modifier = GlanceModifier.defaultWeight())

        Text(
          text = lunarDateNumeric,
          style = TextStyle(
            color = primaryText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
          ),
          maxLines = 1
        )
        Text(
          text = detail.lunarDate.yearGanZhi,
          style = TextStyle(
            color = lunarGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
          ),
          maxLines = 1
        )
        Text(
          text = festival?.cellTag ?: solarTerm?.badge ?: litText,
          style = TextStyle(
            color = if (festival != null) festivalCoral else secondaryText,
            fontSize = 11.sp,
            fontWeight = if (festival != null) FontWeight.Bold else FontWeight.Normal
          ),
          maxLines = 1
        )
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
