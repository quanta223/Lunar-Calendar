package com.example.lunar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.lunar.engine.AstronomicalEngine
import com.example.lunar.model.DayDetail
import com.example.lunar.model.MoonPhaseEvent
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.AdaptiveLayoutInfo
import com.example.lunar.ui.LocalCardContainerAlpha
import com.example.lunar.ui.LunarUiState
import com.example.lunar.ui.components.MiniMoonGlyph
import com.example.lunar.ui.components.MoonPhaseCanvas
import com.example.ui.theme.LocalLunarStrings
import kotlin.math.roundToInt

@Composable
fun MoonTrackerScreen(
  state: LunarUiState,
  adaptiveInfo: AdaptiveLayoutInfo,
  onScrubOffset: (Int) -> Unit,
  onSelectDateInCalendar: (SimpleDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val offsetDays = state.selectedDate.daysUntil(state.moonScrubDate).toInt().coerceIn(-15, 15)
  var sliderValue by remember(state.selectedDate, offsetDays) {
    mutableFloatStateOf(offsetDays.toFloat())
  }

  when {
    adaptiveInfo.isTabletopPosture -> {
      val topHeight = adaptiveInfo.topPaneMaxHeightDp ?: (adaptiveInfo.windowHeightDp * 0.48f)
      Column(modifier = modifier.fillMaxSize()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = (topHeight - 40.dp).coerceAtLeast(210.dp))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 4.dp)
        ) {
          MoonObservatoryHeroCard(
            detail = state.moonScrubDetail,
            offsetDays = offsetDays,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onOpenInCalendar = { onSelectDateInCalendar(state.moonScrubDate) }
          )
        }
        Spacer(modifier = Modifier.height(adaptiveInfo.hingeVerticalGapDp))
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          MoonCycleScrubberCard(
            sliderValue = sliderValue,
            scrubDate = state.moonScrubDate,
            onValueChange = { raw ->
              sliderValue = raw
              onScrubOffset(raw.roundToInt())
            },
            onReset = {
              sliderValue = 0f
              onScrubOffset(0)
            }
          )
          UpcomingPhasesCard(
            events = state.upcomingPhases,
            onSelectEventDate = onSelectDateInCalendar
          )
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }

    adaptiveInfo.isTwoPane -> {
      Row(
        modifier = modifier
          .fillMaxSize()
          .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(adaptiveInfo.hingeHorizontalGapDp)
      ) {
        Column(
          modifier = Modifier
            .weight(adaptiveInfo.leftPaneWidthFraction.coerceIn(0.45f, 0.58f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          MoonObservatoryHeroCard(
            detail = state.moonScrubDetail,
            offsetDays = offsetDays,
            isUltraCompact = false,
            onOpenInCalendar = { onSelectDateInCalendar(state.moonScrubDate) }
          )
          MoonCycleScrubberCard(
            sliderValue = sliderValue,
            scrubDate = state.moonScrubDate,
            onValueChange = { raw ->
              sliderValue = raw
              onScrubOffset(raw.roundToInt())
            },
            onReset = {
              sliderValue = 0f
              onScrubOffset(0)
            }
          )
          Spacer(modifier = Modifier.height(16.dp))
        }

        Column(
          modifier = Modifier
            .weight(1f - adaptiveInfo.leftPaneWidthFraction.coerceIn(0.45f, 0.58f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          UpcomingPhasesCard(
            events = state.upcomingPhases,
            onSelectEventDate = onSelectDateInCalendar
          )
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }

    else -> {
      Column(
        modifier = modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Column(
          modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          MoonObservatoryHeroCard(
            detail = state.moonScrubDetail,
            offsetDays = offsetDays,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onOpenInCalendar = { onSelectDateInCalendar(state.moonScrubDate) }
          )
          MoonCycleScrubberCard(
            sliderValue = sliderValue,
            scrubDate = state.moonScrubDate,
            onValueChange = { raw ->
              sliderValue = raw
              onScrubOffset(raw.roundToInt())
            },
            onReset = {
              sliderValue = 0f
              onScrubOffset(0)
            }
          )
          UpcomingPhasesCard(
            events = state.upcomingPhases,
            onSelectEventDate = onSelectDateInCalendar
          )
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun MoonObservatoryHeroCard(
  detail: DayDetail,
  offsetDays: Int,
  isUltraCompact: Boolean,
  onOpenInCalendar: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  val moon = detail.moonPhase
  val phaseName = strings.moonPhaseDisplayName(moon.phaseType)
  val formattedDate = strings.formatGregorianDisplay(
    detail.gregorianDate.year,
    detail.gregorianDate.month,
    detail.gregorianDate.day
  )
  val formattedShort = strings.formatGregorianShort(
    detail.gregorianDate.year,
    detail.gregorianDate.month,
    detail.gregorianDate.day
  )

  Card(
    shape = MaterialTheme.shapes.extraLarge,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha))
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (isUltraCompact) 182.dp else 210.dp)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_celestial_banner),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color(0x660B1020),
                  Color(0xBB0B1020),
                  Color(0xEE0B1020)
                )
              )
            )
        )

        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(if (isUltraCompact) 14.dp else 18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(if (isUltraCompact) 12.dp else 18.dp)
        ) {
          MoonPhaseCanvas(
            cycleFraction = moon.cycleFraction,
            phaseLabel = phaseName,
            modifier = Modifier.size(if (isUltraCompact) 92.dp else 134.dp)
          )

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = phaseName,
              style = if (isUltraCompact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineLarge,
              color = Color(0xFFEEF1F8)
            )
            Text(
              text = strings.illuminatedFormat.format(moon.illuminationPercent),
              style = MaterialTheme.typography.titleMedium,
              color = Color(0xFFE8C67D)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "$formattedDate${if (offsetDays != 0) " (${if (offsetDays > 0) "+$offsetDays" else "$offsetDays"}d)" else ""}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFD0D8EE)
            )
            Text(
              text = detail.lunarDate.fullDisplay,
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFFA0B7EA)
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          MetricTile(
            label = strings.synodicAgeLabel,
            value = "%.1f / %.1f d".format(moon.ageDays, AstronomicalEngine.SYNODIC_MONTH),
            modifier = Modifier.weight(1f)
          )
          MetricTile(
            label = strings.cycleDirectionLabel,
            value = if (moon.isWaxing) strings.waxingText else strings.waningText,
            modifier = Modifier.weight(1f)
          )
          MetricTile(
            label = strings.distanceLabel,
            value = "%,d km".format(moon.distanceKm),
            modifier = Modifier.weight(1f)
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = strings.lunationProgressLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "${(moon.cycleFraction * 100).roundToInt()}%",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary
            )
          }
          LinearProgressIndicator(
            progress = { moon.cycleFraction.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
          )
        }

        if (offsetDays != 0) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            TextButton(
              onClick = onOpenInCalendar,
              modifier = Modifier.testTag("open_scrubbed_date_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.openInCalendarShort.format(formattedShort))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetricTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}

@Composable
private fun MoonCycleScrubberCard(
  sliderValue: Float,
  scrubDate: SimpleDate,
  onValueChange: (Float) -> Unit,
  onReset: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.NightsStay,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = strings.scrubCycleTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        if (sliderValue.roundToInt() != 0) {
          TextButton(onClick = onReset) {
            Text(strings.resetLabel)
          }
        }
      }

      Slider(
        value = sliderValue,
        onValueChange = onValueChange,
        valueRange = -15f..15f,
        steps = 29,
        colors = SliderDefaults.colors(
          thumbColor = MaterialTheme.colorScheme.primary,
          activeTrackColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.testTag("moon_cycle_slider")
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(strings.minus15Days, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
          text = strings.formatGregorianShort(scrubDate.year, scrubDate.month, scrubDate.day),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary
        )
        Text(strings.plus15Days, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun UpcomingPhasesCard(
  events: List<MoonPhaseEvent>,
  onSelectEventDate: (SimpleDate) -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = strings.upcomingPhasesTitle,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = strings.upcomingPhasesSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      events.forEach { event ->
        val cycleFrac = when (event.phaseType) {
          MoonPhaseType.NEW_MOON -> 0.0
          MoonPhaseType.FIRST_QUARTER -> 0.25
          MoonPhaseType.FULL_MOON -> 0.5
          MoonPhaseType.LAST_QUARTER -> 0.75
          else -> 0.5
        }
        Surface(
          onClick = { onSelectEventDate(event.date) },
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("upcoming_phase_${event.date.formatIso()}")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            MiniMoonGlyph(
              cycleFraction = cycleFrac,
              modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.moonPhaseDisplayName(event.phaseType),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${strings.weekdaysShort[event.date.dayOfWeekIndex]}, ${strings.formatGregorianShort(event.date.year, event.date.month, event.date.day)} · ${event.timeFormatted}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(
                text = when (event.daysAway) {
                  0 -> strings.todayButton
                  1 -> strings.tomorrowLabel
                  else -> strings.inDaysFormat.format(event.daysAway)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }
        }
      }
    }
  }
}
