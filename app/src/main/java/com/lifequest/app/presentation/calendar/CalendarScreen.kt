package com.lifequest.app.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.PillChip
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader
import com.lifequest.app.presentation.components.XpBadge
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LifeQuestColors.BgCharcoal),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quest Calendar",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LifeQuestColors.TextPrimary
                )
                Row {
                    IconButton(onClick = { viewModel.shiftPeriod(-1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous", tint = LifeQuestColors.TextPrimary)
                    }
                    IconButton(onClick = { viewModel.shiftPeriod(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next", tint = LifeQuestColors.TextPrimary)
                    }
                }
            }
            Text(
                text = state.selectedDate.format(monthFormatter),
                style = MaterialTheme.typography.titleSmall,
                color = LifeQuestColors.PurpleLight
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalendarViewMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.viewMode == mode,
                        onClick = { viewModel.setViewMode(mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LifeQuestColors.PurplePrimary,
                            selectedLabelColor = LifeQuestColors.TextPrimary
                        )
                    )
                }
            }
        }

        item {
            when (state.viewMode) {
                CalendarViewMode.DAILY -> {
                    QuestCard(contentPadding = 14.dp) {
                        Text(
                            text = DateUtils.formatFullDate(state.selectedDate),
                            style = MaterialTheme.typography.titleLarge,
                            color = LifeQuestColors.TextPrimary
                        )
                        Text(
                            text = "${state.tasksForSelectedDate.size} quests â€¢ ${state.habitsForSelectedDate.size} habits scheduled",
                            style = MaterialTheme.typography.bodySmall,
                            color = LifeQuestColors.TextSecondary
                        )
                    }
                }
                CalendarViewMode.WEEKLY -> {
                    val monday = state.selectedDate.with(DayOfWeek.MONDAY)
                    val weekDays = (0L..6L).map { monday.plusDays(it) }
                    QuestCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weekDays.forEach { date ->
                                CalendarDayCell(
                                    date = date,
                                    isSelected = date == state.selectedDate,
                                    hasMarker = state.datesWithTasks.contains(date),
                                    onClick = { viewModel.selectDate(date) }
                                )
                            }
                        }
                    }
                }
                CalendarViewMode.MONTHLY -> {
                    val cells = viewModel.monthDays(state.selectedDate)
                    QuestCard(contentPadding = 12.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                    Text(d, style = MaterialTheme.typography.labelSmall, color = LifeQuestColors.TextMuted)
                                }
                            }
                            cells.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    for (i in 0 until 7) {
                                        val date = week.getOrNull(i)
                                        if (date == null) {
                                            Spacer(modifier = Modifier.size(36.dp))
                                        } else {
                                            CalendarDayCell(
                                                date = date,
                                                isSelected = date == state.selectedDate,
                                                hasMarker = state.datesWithTasks.contains(date),
                                                onClick = { viewModel.selectDate(date) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Quests on ${DateUtils.formatShortDate(state.selectedDate)}")
        }

        if (state.tasksForSelectedDate.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Clear schedule",
                    subtitle = "No quests due on this date."
                )
            }
        } else {
            items(state.tasksForSelectedDate, key = { "cal_t_${it.id}" }) { task ->
                QuestCard(onClick = { viewModel.toggleTask(task) }, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.isCompleted) LifeQuestColors.NeonGreen else LifeQuestColors.PurpleLight
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (task.isCompleted) LifeQuestColors.TextMuted else LifeQuestColors.TextPrimary,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        XpBadge(xp = task.xpReward)
                    }
                }
            }
        }

        if (state.habitsForSelectedDate.isNotEmpty()) {
            item { SectionHeader(title = "Habit Schedule") }
            items(state.habitsForSelectedDate, key = { "cal_h_${it.id}" }) { habit ->
                val done = state.completedHabitIdsOnDate.contains(habit.id)
                QuestCard(
                    onClick = { viewModel.toggleHabitIfToday(habit.id) },
                    contentPadding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (done) LifeQuestColors.NeonGreen else LifeQuestColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = LifeQuestColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        PillChip(label = habit.frequency.lowercase().replaceFirstChar { it.uppercase() }, color = LifeQuestColors.InfoCyan)
                    }
                }
            }
        }

        if (state.overdueTasks.isNotEmpty()) {
            item { SectionHeader(title = "Overdue (${state.overdueTasks.size})") }
            items(state.overdueTasks, key = { "cal_od_${it.id}" }) { task ->
                QuestCard(
                    borderColor = LifeQuestColors.DangerRed.copy(alpha = 0.5f),
                    onClick = { viewModel.toggleTask(task) },
                    contentPadding = 12.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = LifeQuestColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        task.dueDateMillis?.let {
                            PillChip(label = DateUtils.formatShortDate(it), color = LifeQuestColors.DangerRed)
                        }
                    }
                }
            }
        }

        if (state.upcomingTasks.isNotEmpty()) {
            item { SectionHeader(title = "Upcoming Quests") }
            items(state.upcomingTasks, key = { "cal_up_${it.id}" }) { task ->
                QuestCard(contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = LifeQuestColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        task.dueDateMillis?.let {
                            PillChip(label = DateUtils.formatShortDate(it), color = LifeQuestColors.PurpleLight)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(70.dp)) }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isSelected: Boolean,
    hasMarker: Boolean,
    onClick: () -> Unit
) {
    val isToday = date == DateUtils.today()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .background(
                when {
                    isSelected -> LifeQuestColors.PurplePrimary
                    isToday -> LifeQuestColors.PurpleGlow
                    else -> LifeQuestColors.BgCharcoal.copy(alpha = 0f)
                }
            )
            .border(
                width = if (isToday && !isSelected) 1.dp else 0.dp,
                color = if (isToday && !isSelected) LifeQuestColors.PurplePrimary else LifeQuestColors.BgCharcoal.copy(alpha = 0f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = LifeQuestColors.TextPrimary,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (hasMarker) LifeQuestColors.NeonGreen else LifeQuestColors.BgCharcoal.copy(alpha = 0f))
        )
    }
}
