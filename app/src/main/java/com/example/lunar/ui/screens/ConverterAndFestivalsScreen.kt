package com.example.lunar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.FestivalOccurrence
import com.example.lunar.model.SimpleDate
import com.example.lunar.model.SolarTermOccurrence
import com.example.lunar.ui.AdaptiveLayoutInfo
import com.example.lunar.ui.AlmanacDirectoryFilter
import com.example.lunar.ui.ConverterDirection
import com.example.lunar.ui.LocalCardContainerAlpha
import com.example.lunar.ui.LunarUiState
import com.example.lunar.ui.components.MoonPhaseCanvas
import com.example.ui.theme.LocalLunarStrings

@Composable
fun ConverterAndFestivalsScreen(
  state: LunarUiState,
  adaptiveInfo: AdaptiveLayoutInfo,
  onSetDirection: (ConverterDirection) -> Unit,
  onUpdateSolarInput: (Int, Int, Int) -> Unit,
  onUpdateLunarInput: (Int, Int, Int, Boolean) -> Unit,
  onSetDirectoryFilter: (AlmanacDirectoryFilter) -> Unit,
  onChangeDirectoryYear: (Int) -> Unit,
  onOpenInCalendar: (SimpleDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  when {
    adaptiveInfo.isTabletopPosture -> {
      val topHeight = adaptiveInfo.topPaneMaxHeightDp ?: (adaptiveInfo.windowHeightDp * 0.48f)
      Column(modifier = modifier.fillMaxSize()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = (topHeight - 40.dp).coerceAtLeast(220.dp))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 4.dp)
        ) {
          DateConverterCard(
            state = state,
            onSetDirection = onSetDirection,
            onUpdateSolarInput = onUpdateSolarInput,
            onUpdateLunarInput = onUpdateLunarInput,
            onOpenInCalendar = onOpenInCalendar
          )
        }
        Spacer(modifier = Modifier.height(adaptiveInfo.hingeVerticalGapDp))
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 6.dp)
        ) {
          AnnualDirectoryCard(
            state = state,
            onSetFilter = onSetDirectoryFilter,
            onChangeYear = onChangeDirectoryYear,
            onSelectDate = onOpenInCalendar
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
            .weight(adaptiveInfo.leftPaneWidthFraction.coerceIn(0.42f, 0.58f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          DateConverterCard(
            state = state,
            onSetDirection = onSetDirection,
            onUpdateSolarInput = onUpdateSolarInput,
            onUpdateLunarInput = onUpdateLunarInput,
            onOpenInCalendar = onOpenInCalendar
          )
          Spacer(modifier = Modifier.height(16.dp))
        }

        Column(
          modifier = Modifier
            .weight(1f - adaptiveInfo.leftPaneWidthFraction.coerceIn(0.42f, 0.58f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          AnnualDirectoryCard(
            state = state,
            onSetFilter = onSetDirectoryFilter,
            onChangeYear = onChangeDirectoryYear,
            onSelectDate = onOpenInCalendar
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
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          DateConverterCard(
            state = state,
            onSetDirection = onSetDirection,
            onUpdateSolarInput = onUpdateSolarInput,
            onUpdateLunarInput = onUpdateLunarInput,
            onOpenInCalendar = onOpenInCalendar
          )
          AnnualDirectoryCard(
            state = state,
            onSetFilter = onSetDirectoryFilter,
            onChangeYear = onChangeDirectoryYear,
            onSelectDate = onOpenInCalendar
          )
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun DateConverterCard(
  state: LunarUiState,
  onSetDirection: (ConverterDirection) -> Unit,
  onUpdateSolarInput: (Int, Int, Int) -> Unit,
  onUpdateLunarInput: (Int, Int, Int, Boolean) -> Unit,
  onOpenInCalendar: (SimpleDate) -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.SwapHoriz,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
        Text(
          text = strings.converterTitle,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ConverterDirection.entries.forEach { dir ->
          val label = if (dir == ConverterDirection.SOLAR_TO_LUNAR) {
            strings.solarToLunar
          } else {
            strings.lunarToSolar
          }
          FilterChip(
            selected = state.converterDirection == dir,
            onClick = { onSetDirection(dir) },
            label = { Text(label) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("converter_dir_${dir.name.lowercase()}")
          )
        }
      }

      if (state.converterDirection == ConverterDirection.SOLAR_TO_LUNAR) {
        val s = state.solarInput
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          StepperField(
            label = strings.yearLabel,
            value = s.year.toString(),
            onDecrement = { onUpdateSolarInput(s.year - 1, s.month, s.day) },
            onIncrement = { onUpdateSolarInput(s.year + 1, s.month, s.day) },
            canDecrement = s.year > LunarCalendarEngine.MIN_YEAR,
            canIncrement = s.year < LunarCalendarEngine.MAX_YEAR,
            modifier = Modifier.weight(1.1f),
            tagPrefix = "solar_year"
          )
          StepperField(
            label = strings.monthLabel,
            value = strings.monthsShort[s.month - 1],
            onDecrement = { onUpdateSolarInput(s.year, (s.month - 2 + 12) % 12 + 1, s.day) },
            onIncrement = { onUpdateSolarInput(s.year, s.month % 12 + 1, s.day) },
            canDecrement = true,
            canIncrement = true,
            modifier = Modifier.weight(1f),
            tagPrefix = "solar_month"
          )
          StepperField(
            label = strings.dayLabel,
            value = s.day.toString(),
            onDecrement = {
              val maxD = SimpleDate.daysInMonth(s.year, s.month)
              onUpdateSolarInput(s.year, s.month, if (s.day > 1) s.day - 1 else maxD)
            },
            onIncrement = {
              val maxD = SimpleDate.daysInMonth(s.year, s.month)
              onUpdateSolarInput(s.year, s.month, if (s.day < maxD) s.day + 1 else 1)
            },
            canDecrement = true,
            canIncrement = true,
            modifier = Modifier.weight(0.9f),
            tagPrefix = "solar_day"
          )
        }

        val res = state.solarConvertedDetail
        val moonName = strings.moonPhaseDisplayName(res.moonPhase.phaseType)
        val secondary = if (strings.isVietnamese) {
          "${res.lunarDate.yearGanZhiSecondary} · Mệnh ${res.lunarDate.element} · Con ${res.lunarDate.zodiacLocalized}"
        } else {
          "${res.lunarDate.yearGanZhiSecondary} · ${res.lunarDate.element} ${res.lunarDate.zodiacLocalized}"
        }
        ConverterResultBox(
          primaryTitle = res.lunarDate.fullDisplay,
          secondaryText = secondary,
          moonCycleFraction = res.moonPhase.cycleFraction,
          moonLabel = "$moonName (${res.moonPhase.illuminationPercent}%)",
          targetDate = res.gregorianDate,
          onOpenInCalendar = onOpenInCalendar
        )
      } else {
        val leapMonthForYear = LunarCalendarEngine.leapMonthOfYear(state.lunarInputYear)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          StepperField(
            label = strings.lunarYearLabel,
            value = state.lunarInputYear.toString(),
            onDecrement = {
              onUpdateLunarInput(
                state.lunarInputYear - 1,
                state.lunarInputMonth,
                state.lunarInputDay,
                state.lunarInputIsLeap
              )
            },
            onIncrement = {
              onUpdateLunarInput(
                state.lunarInputYear + 1,
                state.lunarInputMonth,
                state.lunarInputDay,
                state.lunarInputIsLeap
              )
            },
            canDecrement = state.lunarInputYear > LunarCalendarEngine.MIN_YEAR,
            canIncrement = state.lunarInputYear < LunarCalendarEngine.MAX_YEAR,
            modifier = Modifier.weight(1.1f),
            tagPrefix = "lunar_year"
          )
          StepperField(
            label = strings.monthLabel,
            value = "${state.lunarInputMonth}",
            onDecrement = {
              val nextM = if (state.lunarInputMonth > 1) state.lunarInputMonth - 1 else 12
              onUpdateLunarInput(state.lunarInputYear, nextM, state.lunarInputDay, false)
            },
            onIncrement = {
              val nextM = if (state.lunarInputMonth < 12) state.lunarInputMonth + 1 else 1
              onUpdateLunarInput(state.lunarInputYear, nextM, state.lunarInputDay, false)
            },
            canDecrement = true,
            canIncrement = true,
            modifier = Modifier.weight(0.95f),
            tagPrefix = "lunar_month"
          )
          StepperField(
            label = strings.dayLabel,
            value = "${state.lunarInputDay}",
            onDecrement = {
              val maxD = if (state.lunarInputIsLeap) {
                LunarCalendarEngine.leapMonthDays(state.lunarInputYear)
              } else {
                LunarCalendarEngine.monthDays(state.lunarInputYear, state.lunarInputMonth)
              }
              val nextD = if (state.lunarInputDay > 1) state.lunarInputDay - 1 else maxD
              onUpdateLunarInput(
                state.lunarInputYear,
                state.lunarInputMonth,
                nextD,
                state.lunarInputIsLeap
              )
            },
            onIncrement = {
              val maxD = if (state.lunarInputIsLeap) {
                LunarCalendarEngine.leapMonthDays(state.lunarInputYear)
              } else {
                LunarCalendarEngine.monthDays(state.lunarInputYear, state.lunarInputMonth)
              }
              val nextD = if (state.lunarInputDay < maxD) state.lunarInputDay + 1 else 1
              onUpdateLunarInput(
                state.lunarInputYear,
                state.lunarInputMonth,
                nextD,
                state.lunarInputIsLeap
              )
            },
            canDecrement = true,
            canIncrement = true,
            modifier = Modifier.weight(0.95f),
            tagPrefix = "lunar_day"
          )
        }

        if (leapMonthForYear == state.lunarInputMonth) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "${strings.leapMonthTogglePrefix} (${state.lunarInputMonth}/${state.lunarInputYear})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary
            )
            Switch(
              checked = state.lunarInputIsLeap,
              onCheckedChange = { checked ->
                onUpdateLunarInput(
                  state.lunarInputYear,
                  state.lunarInputMonth,
                  state.lunarInputDay,
                  checked
                )
              },
              modifier = Modifier.testTag("lunar_leap_switch")
            )
          }
        } else if (leapMonthForYear > 0) {
          Text(
            text = strings.leapMonthNoteFormat.format(state.lunarInputYear, leapMonthForYear),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        val detail = state.lunarConvertedDetail
        if (detail != null) {
          val moonName = strings.moonPhaseDisplayName(detail.moonPhase.phaseType)
          val secondary = if (strings.isVietnamese) {
            "${detail.lunarDate.fullDisplay} · ${detail.lunarDate.yearGanZhiSecondary}"
          } else {
            "${detail.lunarDate.fullDisplay} · ${detail.lunarDate.element} ${detail.lunarDate.zodiacLocalized}"
          }
          ConverterResultBox(
            primaryTitle = strings.formatWeekdayFullAndDisplay(
              detail.gregorianDate.dayOfWeekIndex,
              detail.gregorianDate.year,
              detail.gregorianDate.month,
              detail.gregorianDate.day
            ),
            secondaryText = secondary,
            moonCycleFraction = detail.moonPhase.cycleFraction,
            moonLabel = "$moonName (${detail.moonPhase.illuminationPercent}%)",
            targetDate = detail.gregorianDate,
            onOpenInCalendar = onOpenInCalendar
          )
        }
      }
    }
  }
}

@Composable
private fun StepperField(
  label: String,
  value: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  canDecrement: Boolean,
  canIncrement: Boolean,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        IconButton(
          onClick = onDecrement,
          enabled = canDecrement,
          modifier = Modifier.testTag("${tagPrefix}_dec")
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(
          onClick = onIncrement,
          enabled = canIncrement,
          modifier = Modifier.testTag("${tagPrefix}_inc")
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ConverterResultBox(
  primaryTitle: String,
  secondaryText: String,
  moonCycleFraction: Double,
  moonLabel: String,
  targetDate: SimpleDate,
  onOpenInCalendar: (SimpleDate) -> Unit,
) {
  val strings = LocalLunarStrings.current
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        MoonPhaseCanvas(
          cycleFraction = moonCycleFraction,
          phaseLabel = moonLabel,
          modifier = Modifier.size(52.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = primaryTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
          )
          Text(
            text = secondaryText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
          )
          Text(
            text = moonLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
      ) {
        FilledTonalButton(
          onClick = { onOpenInCalendar(targetDate) },
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("converter_open_in_calendar")
        ) {
          Text(strings.viewOnCalendar)
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun AnnualDirectoryCard(
  state: LunarUiState,
  onSetFilter: (AlmanacDirectoryFilter) -> Unit,
  onChangeYear: (Int) -> Unit,
  onSelectDate: (SimpleDate) -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = strings.annualDirectoryTitle,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { onChangeYear(-1) },
            enabled = state.directoryYear > LunarCalendarEngine.MIN_YEAR
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = null,
              modifier = Modifier.size(22.dp)
            )
          }
          Text(
            text = state.directoryYear.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
          )
          IconButton(
            onClick = { onChangeYear(1) },
            enabled = state.directoryYear < LunarCalendarEngine.MAX_YEAR
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AlmanacDirectoryFilter.entries.forEach { filter ->
          val label = if (filter == AlmanacDirectoryFilter.FESTIVALS) {
            strings.festivalsFilter
          } else {
            strings.solarTermsFilter
          }
          FilterChip(
            selected = state.directoryFilter == filter,
            onClick = { onSetFilter(filter) },
            label = { Text(label) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("directory_filter_${filter.name.lowercase()}")
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      if (state.directoryFilter == AlmanacDirectoryFilter.FESTIVALS) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          state.yearFestivals.forEach { occ ->
            FestivalRowItem(occ = occ, onClick = { onSelectDate(occ.gregorianDate) })
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          state.yearSolarTerms.forEach { termOcc ->
            SolarTermRowItem(occ = termOcc, onClick = { onSelectDate(termOcc.date) })
          }
        }
      }
    }
  }
}

@Composable
private fun FestivalRowItem(
  occ: FestivalOccurrence,
  onClick: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val solarShort = strings.formatGregorianShort(
    occ.gregorianDate.year,
    occ.gregorianDate.month,
    occ.gregorianDate.day
  )
  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .testTag("festival_row_${occ.gregorianDate.formatIso()}")
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (occ.festival.isMajor) {
          MaterialTheme.colorScheme.tertiaryContainer
        } else {
          MaterialTheme.colorScheme.secondaryContainer
        }
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = occ.festival.badge,
            style = MaterialTheme.typography.labelLarge,
            color = if (occ.festival.isMajor) {
              MaterialTheme.colorScheme.onTertiaryContainer
            } else {
              MaterialTheme.colorScheme.onSecondaryContainer
            }
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = occ.festival.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "$solarShort · ${occ.lunarDate.fullDisplay}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = occ.festival.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun SolarTermRowItem(
  occ: SolarTermOccurrence,
  onClick: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val solarShort = strings.formatGregorianShort(occ.date.year, occ.date.month, occ.date.day)
  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .testTag("solar_term_row_${occ.date.formatIso()}")
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer
      ) {
        Text(
          text = occ.solarTerm.badge,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = occ.solarTerm.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = solarShort,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
          )
        }
        Text(
          text = "${occ.solarTerm.season} · ${occ.solarTerm.description}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
