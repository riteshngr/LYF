package com.lifequest.app.presentation.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.core.utils.SubtaskSerializer
import com.lifequest.app.data.entities.HabitEntity
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.domain.models.HabitFrequency
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.PillChip
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.StreakBadge
import com.lifequest.app.presentation.components.XpBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onBack: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        topBar = {
            TopAppBar(
                title = { Text("Habit Tracker", color = LifeQuestColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = LifeQuestColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LifeQuestColors.BgCharcoal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showEditor = true },
                containerColor = LifeQuestColors.PurplePrimary,
                contentColor = LifeQuestColors.TextPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Habit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item {
                QuestCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("14-Day Consistency", style = MaterialTheme.typography.titleMedium, color = LifeQuestColors.TextPrimary)
                            Text("Keep your daily rituals alive", style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.TextSecondary)
                        }
                        Text(
                            text = "${state.overallCompletionRate}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LifeQuestColors.NeonGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (state.habits.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.Repeat,
                        title = "No habits yet",
                        subtitle = "Build daily or weekly habits to earn consistent XP and streaks.",
                        actionLabel = "Add Habit",
                        onAction = { showEditor = true }
                    )
                }
            } else {
                items(state.habits, key = { it.habit.id }) { item ->
                    val habit = item.habit
                    QuestCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (item.isCompletedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle Habit",
                                tint = if (item.isCompletedToday) LifeQuestColors.NeonGreen else LifeQuestColors.PurpleLight,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { viewModel.toggleHabitToday(habit.id) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LifeQuestColors.TextPrimary
                                )
                                if (habit.description.isNotBlank()) {
                                    Text(
                                        text = habit.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LifeQuestColors.TextSecondary
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteHabit(habit) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Habit",
                                    tint = LifeQuestColors.TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            XpBadge(xp = habit.xpReward)
                            GoldBadge(gold = habit.goldReward, prefix = "+")
                            StreakBadge(streakDays = habit.currentStreak)
                            PillChip(label = "${item.completionRatePercent}%", color = LifeQuestColors.InfoCyan)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Last 14 Days",
                            style = MaterialTheme.typography.labelSmall,
                            color = LifeQuestColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            item.last14DaysCompleted.forEach { done ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (done) LifeQuestColors.NeonGreen else LifeQuestColors.CardSurfaceAlt
                                        )
                                        .border(
                                            1.dp,
                                            if (done) LifeQuestColors.NeonGreen else LifeQuestColors.CardBorder,
                                            RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        HabitEditorSheet(
            skills = state.skills,
            onDismiss = { showEditor = false },
            onSave = { habit ->
                viewModel.saveHabit(habit)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HabitEditorSheet(
    skills: List<SkillEntity>,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf(HabitFrequency.DAILY) }
    val selectedDays = remember { mutableStateListOf(1, 2, 3, 4, 5, 6, 7) }
    val selectedSkillIds = remember { mutableStateListOf<Long>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LifeQuestColors.BgElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Create New Habit", style = MaterialTheme.typography.headlineSmall, color = LifeQuestColors.TextPrimary)
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) titleError = false
                },
                label = { Text("Habit Title *") },
                isError = titleError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Frequency", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitFrequency.entries.forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { frequency = freq },
                        label = { Text(freq.label) }
                    )
                }
            }

            if (frequency == HabitFrequency.CUSTOM) {
                val dayLabels = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayLabels.forEach { (dayNum, label) ->
                        val active = selectedDays.contains(dayNum)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (active) LifeQuestColors.PurplePrimary else LifeQuestColors.CardSurface)
                                .clickable {
                                    if (active) selectedDays.remove(dayNum) else selectedDays.add(dayNum)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = LifeQuestColors.TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (skills.isNotEmpty()) {
                Text("Linked Skills", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    skills.forEach { skill ->
                        val selected = selectedSkillIds.contains(skill.id)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedSkillIds.remove(skill.id)
                                else selectedSkillIds.add(skill.id)
                            },
                            label = { Text(skill.name) }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }
                    onSave(
                        HabitEntity(
                            title = title.trim(),
                            description = description.trim(),
                            frequency = frequency.name,
                            customDaysCsv = selectedDays.sorted().joinToString(","),
                            xpReward = 30,
                            goldReward = 15,
                            skillIdsCsv = SubtaskSerializer.toCsvIds(selectedSkillIds)
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.PurplePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Habit", color = LifeQuestColors.TextPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
