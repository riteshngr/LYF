package com.lifequest.app.presentation.tasks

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.core.utils.SubtaskSerializer
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.domain.models.RecurrenceType
import com.lifequest.app.domain.models.SubtaskItem
import com.lifequest.app.domain.models.TaskDifficulty
import com.lifequest.app.domain.models.TaskPriority
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.PillChip
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.XpBadge
import java.util.UUID

@Composable
fun TasksScreen(
    openCreatorOnLaunch: Boolean = false,
    onCreatorConsumed: () -> Unit = {},
    viewModel: TasksViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showEditor by remember(openCreatorOnLaunch) {
        if (openCreatorOnLaunch) {
            onCreatorConsumed()
            mutableStateOf(true)
        } else {
            mutableStateOf(false)
        }
    }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    showEditor = true
                },
                containerColor = LifeQuestColors.PurplePrimary,
                contentColor = LifeQuestColors.TextPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New Quest")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Quests",
                style = MaterialTheme.typography.headlineMedium,
                color = LifeQuestColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search quests...", color = LifeQuestColors.TextMuted) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = LifeQuestColors.TextSecondary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LifeQuestColors.PurplePrimary,
                    unfocusedBorderColor = LifeQuestColors.CardBorder,
                    focusedContainerColor = LifeQuestColors.CardSurface,
                    unfocusedContainerColor = LifeQuestColors.CardSurface,
                    focusedTextColor = LifeQuestColors.TextPrimary,
                    unfocusedTextColor = LifeQuestColors.TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TaskFilter.entries) { filter ->
                    val selected = state.filter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LifeQuestColors.PurplePrimary,
                            selectedLabelColor = LifeQuestColors.TextPrimary,
                            containerColor = LifeQuestColors.CardSurface,
                            labelColor = LifeQuestColors.TextSecondary
                        )
                    )
                }
            }

            if (state.categories.size > 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    items(state.categories) { cat ->
                        val selected = state.selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setCategory(cat) },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LifeQuestColors.CardSurfaceAlt,
                                selectedLabelColor = LifeQuestColors.NeonGreen,
                                containerColor = LifeQuestColors.BgElevated,
                                labelColor = LifeQuestColors.TextMuted
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.tasks.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.TaskAlt,
                    title = "No matching quests",
                    subtitle = "Tap + to create a new quest and earn XP & Gold.",
                    actionLabel = "Create Quest",
                    onAction = {
                        editingTask = null
                        showEditor = true
                    }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            skills = state.skills,
                            onToggleComplete = {
                                if (task.isCompleted) viewModel.undoTask(task.id)
                                else viewModel.completeTask(task.id)
                            },
                            onToggleSubtask = { subId -> viewModel.toggleSubtask(task, subId) },
                            onEdit = {
                                editingTask = task
                                showEditor = true
                            },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorSheet(
            initialTask = editingTask,
            skills = state.skills,
            onDismiss = { showEditor = false },
            onSave = { task ->
                viewModel.saveTask(task)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskItemCard(
    task: TaskEntity,
    skills: List<SkillEntity>,
    onToggleComplete: () -> Unit,
    onToggleSubtask: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val subtasks = remember(task.subtasksSerialized) {
        SubtaskSerializer.deserialize(task.subtasksSerialized)
    }
    val skillMap = remember(skills) { skills.associateBy { it.id } }
    val linkedSkills = remember(task.skillIdsCsv, skillMap) {
        SubtaskSerializer.parseCsvIds(task.skillIdsCsv).mapNotNull { skillMap[it] }
    }
    val difficulty = runCatching { TaskDifficulty.valueOf(task.difficulty) }.getOrDefault(TaskDifficulty.MEDIUM)
    val priority = runCatching { TaskPriority.valueOf(task.priority) }.getOrDefault(TaskPriority.MEDIUM)
    val isOverdue = !task.isCompleted && DateUtils.isOverdue(task.dueDateMillis)

    QuestCard(
        borderColor = if (isOverdue) LifeQuestColors.DangerRed.copy(alpha = 0.6f) else LifeQuestColors.CardBorder,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = "Toggle completion",
                tint = if (task.isCompleted) LifeQuestColors.NeonGreen else LifeQuestColors.PurpleLight,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
                    .clickable(onClick = onToggleComplete)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isCompleted) LifeQuestColors.TextMuted else LifeQuestColors.TextPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = LifeQuestColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    XpBadge(xp = task.xpReward)
                    GoldBadge(gold = task.goldReward, prefix = "+")
                    PillChip(
                        label = difficulty.label,
                        color = when (difficulty) {
                            TaskDifficulty.EASY -> LifeQuestColors.NeonGreen
                            TaskDifficulty.MEDIUM -> LifeQuestColors.InfoCyan
                            TaskDifficulty.HARD -> LifeQuestColors.WarningAmber
                            TaskDifficulty.EPIC -> LifeQuestColors.PurpleLight
                        }
                    )
                    if (priority == TaskPriority.HIGH || priority == TaskPriority.CRITICAL) {
                        PillChip(
                            label = priority.label,
                            color = LifeQuestColors.DangerRed
                        )
                    }
                    task.dueDateMillis?.let { due ->
                        PillChip(
                            label = DateUtils.formatShortDate(due),
                            color = if (isOverdue) LifeQuestColors.DangerRed else LifeQuestColors.TextSecondary
                        )
                    }
                    if (task.recurrence != "NONE") {
                        PillChip(label = task.recurrence.lowercase().replaceFirstChar { it.uppercase() }, color = LifeQuestColors.InfoCyan)
                    }
                    linkedSkills.forEach { sk ->
                        PillChip(label = sk.name, color = Color(sk.colorHex))
                    }
                }

                if (subtasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    subtasks.forEach { sub ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSubtask(sub.id) }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = sub.isDone,
                                onCheckedChange = { onToggleSubtask(sub.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = LifeQuestColors.NeonGreen,
                                    uncheckedColor = LifeQuestColors.TextMuted
                                ),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sub.isDone) LifeQuestColors.TextMuted else LifeQuestColors.TextSecondary,
                                textDecoration = if (sub.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit",
                        tint = LifeQuestColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = LifeQuestColors.DangerRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    initialTask: TaskEntity?,
    skills: List<SkillEntity>,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var titleError by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf(initialTask?.description ?: "") }
    var notes by remember { mutableStateOf(initialTask?.notes ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: "General") }
    var difficulty by remember {
        mutableStateOf(
            runCatching { TaskDifficulty.valueOf(initialTask?.difficulty ?: "MEDIUM") }
                .getOrDefault(TaskDifficulty.MEDIUM)
        )
    }
    var priority by remember {
        mutableStateOf(
            runCatching { TaskPriority.valueOf(initialTask?.priority ?: "MEDIUM") }
                .getOrDefault(TaskPriority.MEDIUM)
        )
    }
    var recurrence by remember {
        mutableStateOf(
            runCatching { RecurrenceType.valueOf(initialTask?.recurrence ?: "NONE") }
                .getOrDefault(RecurrenceType.NONE)
        )
    }
    var xpText by remember { mutableStateOf((initialTask?.xpReward ?: difficulty.defaultXp).toString()) }
    var goldText by remember { mutableStateOf((initialTask?.goldReward ?: difficulty.defaultGold).toString()) }
    var dueDateMillis by remember { mutableStateOf<Long?>(initialTask?.dueDateMillis ?: DateUtils.startOfDayMillis()) }
    var enableReminder by remember { mutableStateOf(initialTask?.reminderMillis != null) }

    val selectedSkillIds = remember {
        mutableStateListOf<Long>().apply {
            if (initialTask != null) {
                addAll(SubtaskSerializer.parseCsvIds(initialTask.skillIdsCsv))
            }
        }
    }
    val subtasks = remember {
        mutableStateListOf<SubtaskItem>().apply {
            if (initialTask != null) {
                addAll(SubtaskSerializer.deserialize(initialTask.subtasksSerialized))
            }
        }
    }
    var newSubtaskTitle by remember { mutableStateOf("") }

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
            Text(
                text = if (initialTask == null) "Create New Quest" else "Edit Quest",
                style = MaterialTheme.typography.headlineSmall,
                color = LifeQuestColors.TextPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) titleError = false
                },
                label = { Text("Quest Title *") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("Please enter a quest title", color = LifeQuestColors.DangerRed) }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Difficulty", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = difficulty == diff,
                        onClick = {
                            difficulty = diff
                            xpText = diff.defaultXp.toString()
                            goldText = diff.defaultGold.toString()
                        },
                        label = { Text(diff.label) }
                    )
                }
            }

            Text("Priority", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { prio ->
                    FilterChip(
                        selected = priority == prio,
                        onClick = { priority = prio },
                        label = { Text(prio.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = xpText,
                    onValueChange = { xpText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("XP Reward") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = goldText,
                    onValueChange = { goldText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Gold Reward") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Due Date", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            val today = DateUtils.today()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    "Today" to DateUtils.localDateToEpochMillis(today),
                    "Tomorrow" to DateUtils.localDateToEpochMillis(today.plusDays(1)),
                    "In 3 Days" to DateUtils.localDateToEpochMillis(today.plusDays(3)),
                    "Next Week" to DateUtils.localDateToEpochMillis(today.plusWeeks(1)),
                    "No Due Date" to null
                )
                options.forEach { (label, millis) ->
                    val selected = dueDateMillis == millis
                    FilterChip(
                        selected = selected,
                        onClick = { dueDateMillis = millis },
                        leadingIcon = {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        label = { Text(label) }
                    )
                }
            }

            Text("Recurrence", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecurrenceType.entries.forEach { rec ->
                    FilterChip(
                        selected = recurrence == rec,
                        onClick = { recurrence = rec },
                        leadingIcon = {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        label = { Text(rec.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = LifeQuestColors.PurpleLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enable Quest Reminder", color = LifeQuestColors.TextPrimary)
                }
                Switch(
                    checked = enableReminder,
                    onCheckedChange = { enableReminder = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = LifeQuestColors.PurplePrimary)
                )
            }

            if (skills.isNotEmpty()) {
                Text("Associated Skills", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    skills.forEach { skill ->
                        val isSelected = selectedSkillIds.contains(skill.id)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedSkillIds.remove(skill.id)
                                else selectedSkillIds.add(skill.id)
                            },
                            label = { Text(skill.name) }
                        )
                    }
                }
            }

            Text("Subtasks", style = MaterialTheme.typography.labelLarge, color = LifeQuestColors.TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newSubtaskTitle,
                    onValueChange = { newSubtaskTitle = it },
                    placeholder = { Text("Add a step...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (newSubtaskTitle.isNotBlank()) {
                            subtasks.add(SubtaskItem(id = UUID.randomUUID().toString(), title = newSubtaskTitle.trim()))
                            newSubtaskTitle = ""
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LifeQuestColors.PurplePrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Subtask", tint = Color.White)
                }
            }
            subtasks.forEachIndexed { idx, sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(LifeQuestColors.CardSurface)
                        .border(1.dp, LifeQuestColors.CardBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(sub.title, color = LifeQuestColors.TextPrimary, modifier = Modifier.weight(1f))
                    IconButton(onClick = { subtasks.removeAt(idx) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = LifeQuestColors.TextMuted)
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }
                    val xp = xpText.toIntOrNull()?.coerceAtLeast(1) ?: difficulty.defaultXp
                    val gold = goldText.toIntOrNull()?.coerceAtLeast(0) ?: difficulty.defaultGold
                    val reminderTime = if (enableReminder) {
                        val base = dueDateMillis ?: System.currentTimeMillis()
                        maxOf(base + 9 * 3600_000L, System.currentTimeMillis() + 60_000L)
                    } else null

                    val task = (initialTask ?: TaskEntity(title = "")).copy(
                        title = title.trim(),
                        description = description.trim(),
                        notes = notes.trim(),
                        category = category.trim().ifEmpty { "General" },
                        difficulty = difficulty.name,
                        priority = priority.name,
                        recurrence = recurrence.name,
                        xpReward = xp,
                        goldReward = gold,
                        dueDateMillis = dueDateMillis,
                        reminderMillis = reminderTime,
                        skillIdsCsv = SubtaskSerializer.toCsvIds(selectedSkillIds),
                        subtasksSerialized = SubtaskSerializer.serialize(subtasks)
                    )
                    onSave(task)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.PurplePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (initialTask == null) "Save Quest" else "Update Quest",
                    style = MaterialTheme.typography.titleMedium,
                    color = LifeQuestColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
