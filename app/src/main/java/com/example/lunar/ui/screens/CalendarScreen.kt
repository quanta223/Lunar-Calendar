package com.example.lunar.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.CalendarGridCell
import com.example.lunar.model.DayDetail
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.AdaptiveLayoutInfo
import com.example.lunar.ui.LocalCardContainerAlpha
import com.example.lunar.ui.LunarUiState
import com.example.lunar.ui.components.MiniMoonGlyph
import com.example.lunar.ui.components.MoonPhaseCanvas
import com.example.ui.theme.LocalLunarExtendedColors
import com.example.ui.theme.LocalLunarStrings

@Composable
fun CalendarScreen(
  state: LunarUiState,
  adaptiveInfo: AdaptiveLayoutInfo,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToMonthYear: (Int, Int) -> Unit,
  onSelectDate: (SimpleDate) -> Unit,
  onJumpToToday: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMonthYearDialog by remember { mutableStateOf(false) }

  if (showMonthYearDialog) {
    MonthYearPickerDialog(
      initialYear = state.displayedYear,
      initialMonth = state.displayedMonth,
      onDismiss = { showMonthYearDialog = false },
      onConfirm = { y, m ->
        showMonthYearDialog = false
        onJumpToMonthYear(y, m)
      }
    )
  }

  when {
    adaptiveInfo.isTabletopPosture -> {
      val topHeight = adaptiveInfo.topPaneMaxHeightDp ?: (adaptiveInfo.windowHeightDp * 0.52f)
      Column(modifier = modifier.fillMaxSize()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = (topHeight - 40.dp).coerceAtLeast(240.dp))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 4.dp)
        ) {
          CalendarMonthHeader(
            state = state,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onOpenPicker = { showMonthYearDialog = true },
            onJumpToToday = onJumpToToday
          )
          Spacer(modifier = Modifier.height(6.dp))
          CalendarGridCard(
            cells = state.monthGrid,
            selectedDate = state.selectedDate,
            isCompactCell = true,
            onSelectDate = onSelectDate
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
          DayDetailSection(detail = state.selectedDayDetail, isUltraCompact = adaptiveInfo.isUltraCompact)
          Spacer(modifier = Modifier.height(20.dp))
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
            .weight(adaptiveInfo.leftPaneWidthFraction.coerceIn(0.45f, 0.60f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
        ) {
          CalendarMonthHeader(
            state = state,
            isUltraCompact = false,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onOpenPicker = { showMonthYearDialog = true },
            onJumpToToday = onJumpToToday
          )
          Spacer(modifier = Modifier.height(10.dp))
          CalendarGridCard(
            cells = state.monthGrid,
            selectedDate = state.selectedDate,
            isCompactCell = adaptiveInfo.isCompactHeight,
            onSelectDate = onSelectDate
          )
          Spacer(modifier = Modifier.height(16.dp))
        }

        Column(
          modifier = Modifier
            .weight(1f - adaptiveInfo.leftPaneWidthFraction.coerceIn(0.45f, 0.60f))
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
        ) {
          DayDetailSection(detail = state.selectedDayDetail, isUltraCompact = false)
          Spacer(modifier = Modifier.height(20.dp))
        }
      }
    }

    else -> {
      Column(
        modifier = modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          CalendarMonthHeader(
            state = state,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onOpenPicker = { showMonthYearDialog = true },
            onJumpToToday = onJumpToToday
          )
          Spacer(modifier = Modifier.height(10.dp))
          CalendarGridCard(
            cells = state.monthGrid,
            selectedDate = state.selectedDate,
            isCompactCell = adaptiveInfo.isUltraCompact || adaptiveInfo.isCompactHeight,
            onSelectDate = onSelectDate
          )
          Spacer(modifier = Modifier.height(14.dp))
          DayDetailSection(detail = state.selectedDayDetail, isUltraCompact = adaptiveInfo.isUltraCompact)
          Spacer(modifier = Modifier.height(20.dp))
        }
      }
    }
  }
}

@Composable
private fun CalendarMonthHeader(
  state: LunarUiState,
  isUltraCompact: Boolean,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onOpenPicker: () -> Unit,
  onJumpToToday: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val firstLunar = state.monthGrid.firstOrNull { it.isCurrentMonth }?.lunarDate
  val lastLunar = state.monthGrid.lastOrNull { it.isCurrentMonth }?.lunarDate
  val lunarSpanSubtitle = remember(firstLunar, lastLunar, strings.isVietnamese) {
    if (firstLunar == null || lastLunar == null) ""
    else if (strings.isVietnamese) {
      if (firstLunar.month == lastLunar.month && firstLunar.isLeapMonth == lastLunar.isLeapMonth) {
        "${firstLunar.monthNameLocalized} · Năm ${firstLunar.yearGanZhi} (${firstLunar.zodiacLocalized})"
      } else {
        "${firstLunar.monthNameLocalized} – ${lastLunar.monthNameLocalized} · ${lastLunar.yearGanZhi}"
      }
    } else {
      if (firstLunar.month == lastLunar.month && firstLunar.isLeapMonth == lastLunar.isLeapMonth) {
        "${firstLunar.monthNameLocalized} (${firstLunar.monthShortLabel}) · ${firstLunar.yearGanZhiSecondary} ${firstLunar.zodiacLocalized}"
      } else {
        "${firstLunar.monthShortLabel}–${lastLunar.monthShortLabel} · ${lastLunar.yearGanZhiSecondary} Year of the ${lastLunar.zodiacLocalized}"
      }
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Surface(
      onClick = onOpenPicker,
      color = Color.Transparent,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier
        .weight(1f)
        .minimumInteractiveComponentSize()
        .testTag("month_year_picker_button")
    ) {
      Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "${strings.monthsFull[state.displayedMonth - 1]} ${state.displayedYear}",
            style = if (isUltraCompact) {
              MaterialTheme.typography.titleLarge
            } else {
              MaterialTheme.typography.headlineLarge
            },
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = strings.chooseMonthYearDesc,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
          )
        }
        Text(
          text = lunarSpanSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (!state.isTodaySelected || !state.isShowingTodayMonth) {
        FilledTonalButton(
          onClick = onJumpToToday,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("jump_to_today_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Today,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(strings.todayButton, style = MaterialTheme.typography.labelLarge)
        }
      }

      IconButton(
        onClick = onPreviousMonth,
        modifier = Modifier.testTag("prev_month_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = strings.previousMonthDesc,
          modifier = Modifier.size(24.dp)
        )
      }

      IconButton(
        onClick = onNextMonth,
        modifier = Modifier.testTag("next_month_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = strings.nextMonthDesc,
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}

@Composable
private fun CalendarGridCard(
  cells: List<CalendarGridCell>,
  selectedDate: SimpleDate,
  isCompactCell: Boolean,
  onSelectDate: (SimpleDate) -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isCompactCell) 8.dp else 12.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = if (isCompactCell) 4.dp else 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
      ) {
        strings.weekdaysShort.forEachIndexed { idx, label ->
          val isWeekend = idx == 0 || idx == 6
          Text(
            text = label,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = if (isWeekend) {
              MaterialTheme.colorScheme.tertiary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            }
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (week in 0 until 6) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            for (col in 0 until 7) {
              val cell = cells.getOrNull(week * 7 + col)
              if (cell != null) {
                DayGridCell(
                  cell = cell,
                  isSelected = cell.date == selectedDate,
                  isCompactCell = isCompactCell,
                  onClick = { onSelectDate(cell.date) },
                  modifier = Modifier.weight(1f)
                )
              } else {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DayGridCell(
  cell: CalendarGridCell,
  isSelected: Boolean,
  isCompactCell: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isNewOrFullOrQuarter = cell.lunarDate.day == 1 ||
    cell.lunarDate.day == 15 ||
    cell.moonPhase.phaseType == MoonPhaseType.FIRST_QUARTER ||
    cell.moonPhase.phaseType == MoonPhaseType.LAST_QUARTER

  val containerColor = when {
    isSelected -> MaterialTheme.colorScheme.primaryContainer
    cell.isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    else -> Color.Transparent
  }

  val borderStroke = when {
    isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    cell.isToday -> BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
    else -> null
  }

  val alpha = if (cell.isCurrentMonth) 1f else 0.38f

  val subLabel = when {
    cell.primaryFestival != null -> cell.primaryFestival.cellTag
    cell.solarTerm != null -> cell.solarTerm.badge
    else -> cell.lunarDate.shortCellLabel
  }

  val subLabelColor = when {
    cell.primaryFestival != null -> MaterialTheme.colorScheme.tertiary
    cell.solarTerm != null -> MaterialTheme.colorScheme.primary
    cell.lunarDate.day == 1 -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
  }.copy(alpha = alpha)

  Surface(
    onClick = onClick,
    color = containerColor,
    shape = RoundedCornerShape(12.dp),
    border = borderStroke,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .height(if (isCompactCell) 48.dp else 54.dp)
      .testTag("day_cell_${cell.date.formatIso()}")
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 2.dp, vertical = 4.dp)
    ) {
      if (isNewOrFullOrQuarter && cell.isCurrentMonth) {
        MiniMoonGlyph(
          cycleFraction = cell.moonPhase.cycleFraction,
          modifier = Modifier
            .size(9.dp)
            .align(Alignment.TopEnd)
        )
      }

      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = cell.date.day.toString(),
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = if (cell.isToday || isSelected) FontWeight.Bold else FontWeight.Medium
          ),
          color = when {
            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
            cell.isToday -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
          }
        )
        Text(
          text = subLabel,
          style = MaterialTheme.typography.labelSmall,
          color = subLabelColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayDetailSection(
  detail: DayDetail,
  isUltraCompact: Boolean = false,
) {
  val ext = LocalLunarExtendedColors.current
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current

  AnimatedContent(
    targetState = detail,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "DayDetailTransition"
  ) { d ->
    val phaseName = strings.moonPhaseDisplayName(d.moonPhase.phaseType)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f * cardAlpha),
                  MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
                )
              )
            )
            .padding(if (isUltraCompact) 14.dp else 18.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isUltraCompact) 12.dp else 16.dp)
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              MoonPhaseCanvas(
                cycleFraction = d.moonPhase.cycleFraction,
                phaseLabel = phaseName,
                modifier = Modifier.size(if (isUltraCompact) 62.dp else 80.dp)
              )
              Text(
                text = strings.litShortFormat.format(d.moonPhase.illuminationPercent),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
              )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = strings.formatWeekdayAndDate(
                    d.gregorianDate.dayOfWeekIndex,
                    d.gregorianDate.year,
                    d.gregorianDate.month,
                    d.gregorianDate.day
                  ),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (d.isToday) {
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                  ) {
                    Text(
                      text = strings.todayBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                  }
                }
              }

              Text(
                text = d.lunarDate.fullDisplay,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
              )

              Text(
                text = d.lunarDate.subtitleDisplay,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
              )

              Spacer(modifier = Modifier.height(2.dp))

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                val zodiacText = if (strings.isVietnamese) {
                  "Mệnh ${d.lunarDate.element} · Con ${d.lunarDate.zodiacLocalized}"
                } else {
                  "${d.lunarDate.element} ${d.lunarDate.zodiacLocalized} (${d.lunarDate.zodiac.hanzi})"
                }
                MetadataBadge(
                  text = zodiacText,
                  containerColor = MaterialTheme.colorScheme.secondaryContainer,
                  contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                MetadataBadge(
                  text = "$phaseName · ${strings.dayCountLabel.format(d.moonPhase.ageDays.toInt() + 1)}",
                  containerColor = MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      d.festivals.forEach { festival ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (strings.isVietnamese) festival.name else "${festival.name} · ${festival.badge}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
              )
              Text(
                text = festival.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f)
              )
            }
          }
        }
      }

      d.solarTerm?.let { term ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.WbSunny,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (strings.isVietnamese) {
                  "${strings.solarTermPrefix}: ${term.name}"
                } else {
                  "${strings.solarTermPrefix}: ${term.name} (${term.badge})"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
              Text(
                text = "${term.season} · ${term.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
              )
            }
          }
        }
      }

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
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (strings.isVietnamese) {
                  "${strings.dailyAlmanacTitle} · ${d.almanac.dayOfficer}"
                } else {
                  strings.dailyAlmanacTitle
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = d.almanac.officerMeaning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = if (d.almanac.isAuspiciousDay) {
                ext.auspiciousAccent.copy(alpha = 0.16f)
              } else {
                MaterialTheme.colorScheme.surfaceVariant
              },
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(
                text = d.almanac.dayOfficerBadge,
                style = MaterialTheme.typography.labelLarge,
                color = if (d.almanac.isAuspiciousDay) {
                  ext.auspiciousAccent
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircleOutline,
                  contentDescription = null,
                  tint = ext.auspiciousAccent,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = strings.auspiciousLabel,
                  style = MaterialTheme.typography.labelLarge,
                  color = ext.auspiciousAccent
                )
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                d.almanac.auspicious.forEach { act ->
                  MetadataBadge(
                    text = act,
                    containerColor = ext.auspiciousAccent.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.DoNotDisturbOn,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = strings.avoidLabel,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.tertiary
                )
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                d.almanac.avoid.forEach { act ->
                  MetadataBadge(
                    text = act,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.Explore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = "${strings.luckyDirectionPrefix}: ${d.almanac.luckyDirection}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Text(
              text = "${strings.clashZodiacPrefix}: ${d.almanac.clashZodiac}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetadataBadge(
  text: String,
  containerColor: Color,
  contentColor: Color,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(8.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@Composable
private fun MonthYearPickerDialog(
  initialYear: Int,
  initialMonth: Int,
  onDismiss: () -> Unit,
  onConfirm: (Int, Int) -> Unit,
) {
  val strings = LocalLunarStrings.current
  var pickedYear by remember { mutableIntStateOf(initialYear) }
  var pickedMonth by remember { mutableIntStateOf(initialMonth) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.CalendarMonth,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary
      )
    },
    title = {
      Text(
        text = strings.jumpDialogTitle,
        style = MaterialTheme.typography.headlineMedium
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          IconButton(
            onClick = { if (pickedYear > LunarCalendarEngine.MIN_YEAR) pickedYear-- },
            enabled = pickedYear > LunarCalendarEngine.MIN_YEAR
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = null,
              modifier = Modifier.size(24.dp)
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = pickedYear.toString(),
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = "${LunarCalendarEngine.MIN_YEAR} – ${LunarCalendarEngine.MAX_YEAR}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          IconButton(
            onClick = { if (pickedYear < LunarCalendarEngine.MAX_YEAR) pickedYear++ },
            enabled = pickedYear < LunarCalendarEngine.MAX_YEAR
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              modifier = Modifier.size(24.dp)
            )
          }
        }

        LazyVerticalGrid(
          columns = GridCells.Fixed(3),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.height(216.dp)
        ) {
          items((1..12).toList()) { monthIdx ->
            val selected = monthIdx == pickedMonth
            Surface(
              onClick = { pickedMonth = monthIdx },
              shape = RoundedCornerShape(12.dp),
              color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
              },
              border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(48.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = strings.monthsShort[monthIdx - 1],
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  }
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      FilledTonalButton(onClick = { onConfirm(pickedYear, pickedMonth) }) {
        Text(strings.jumpDialogConfirm)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(strings.jumpDialogCancel)
      }
    }
  )
}
