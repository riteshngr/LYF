package com.lifequest.app.presentation.hero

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.domain.usecases.RpgProgressionEngine
import com.lifequest.app.presentation.components.AnimatedXpProgressBar
import com.lifequest.app.presentation.components.AvatarBadge
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.PillChip
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader
import com.lifequest.app.presentation.components.StreakBadge
import com.lifequest.app.presentation.components.XpBadge
import java.time.LocalTime

@Composable
fun HeroScreen(
    onCreateTaskClick: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HeroViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateTaskClick,
                containerColor = LifeQuestColors.PurplePrimary,
                contentColor = LifeQuestColors.TextPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Quest")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PlayerHeader(
                    username = state.user.username,
                    avatarIndex = state.user.avatarIndex,
                    level = state.user.level,
                    onNotificationsClick = onNavigateToSettings,
                    onSettingsClick = onNavigateToSettings
                )
            }

            item {
                CharacterCard(
                    level = state.user.level,
                    rankTitle = state.rankTitle,
                    currentXp = state.user.currentXp,
                    xpForNext = state.xpForNextLevel,
                    totalXp = state.user.totalXp,
                    progress = state.levelProgress,
                    gold = state.user.gold
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickHubTile(
                        icon = Icons.Rounded.Repeat,
                        label = "Habits",
                        accent = LifeQuestColors.NeonGreen,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToHabits
                    )
                    QuickHubTile(
                        icon = Icons.Rounded.CardGiftcard,
                        label = "Rewards",
                        accent = LifeQuestColors.GoldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToRewards
                    )
                    QuickHubTile(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Trophies",
                        accent = LifeQuestColors.PurpleLight,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToAchievements
                    )
                }
            }

            item {
                StreakCard(
                    currentStreak = state.user.currentStreak,
                    bestStreak = state.user.bestStreak,
                    weeklyActivity = state.weeklyActivity
                )
            }

            if (state.attributes.isNotEmpty()) {
                item {
                    SectionHeader(title = "Character Attributes")
                }
                item {
                    AttributesGrid(attributes = state.attributes)
                }
            }

            item {
                SectionHeader(
                    title = "Today's Quests",
                    actionLabel = "All Quests",
                    onActionClick = onNavigateToTasks
                )
            }

            if (state.todayPendingTasks.isEmpty() && state.todayCompletedTasks.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.TaskAlt,
                        title = "No quests for today",
                        subtitle = "Create a quest to start earning XP, Gold, and skill levels.",
                        actionLabel = "Add Quest",
                        onAction = onCreateTaskClick
                    )
                }
            } else {
                items(state.todayPendingTasks, key = { "p_${it.id}" }) { task ->
                    HeroQuestRow(
                        task = task,
                        onToggle = { viewModel.completeTask(task.id) }
                    )
                }
                if (state.todayCompletedTasks.isNotEmpty()) {
                    item {
                        Text(
                            text = "Completed Today (${state.todayCompletedTasks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = LifeQuestColors.TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(state.todayCompletedTasks, key = { "c_${it.id}" }) { task ->
                        HeroQuestRow(
                            task = task,
                            onToggle = { viewModel.undoTask(task.id) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun PlayerHeader(
    username: String,
    avatarIndex: Int,
    level: Int,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good Morning,"
        hour < 17 -> "Good Afternoon,"
        else -> "Good Evening,"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarBadge(avatarIndex = avatarIndex, level = level, size = 50.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodySmall,
                    color = LifeQuestColors.TextSecondary
                )
                Text(
                    text = username,
                    style = MaterialTheme.typography.titleLarge,
                    color = LifeQuestColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Row {
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Reminders",
                    tint = LifeQuestColors.TextSecondary
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = LifeQuestColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CharacterCard(
    level: Int,
    rankTitle: String,
    currentXp: Int,
    xpForNext: Int,
    totalXp: Long,
    progress: Float,
    gold: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        LifeQuestColors.CardSurfaceAlt,
                        LifeQuestColors.CardSurface
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        LifeQuestColors.PurplePrimary.copy(alpha = 0.6f),
                        LifeQuestColors.CardBorder
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Level $level",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LifeQuestColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        PillChip(label = rankTitle, color = LifeQuestColors.PurpleLight)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Total Earned: $totalXp XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = LifeQuestColors.TextSecondary
                    )
                }
                GoldBadge(gold = gold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "XP Progress",
                    style = MaterialTheme.typography.labelMedium,
                    color = LifeQuestColors.TextSecondary
                )
                Text(
                    text = "$currentXp / $xpForNext XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = LifeQuestColors.NeonGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedXpProgressBar(progress = progress, height = 11.dp)
        }
    }
}

@Composable
private fun QuickHubTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    QuestCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 12.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = LifeQuestColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StreakCard(
    currentStreak: Int,
    bestStreak: Int,
    weeklyActivity: List<DayActivityItem>
) {
    QuestCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = LifeQuestColors.FlameOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "$currentStreak-Day Streak",
                        style = MaterialTheme.typography.titleMedium,
                        color = LifeQuestColors.TextPrimary
                    )
                    Text(
                        text = "Best Streak: $bestStreak days",
                        style = MaterialTheme.typography.bodySmall,
                        color = LifeQuestColors.TextSecondary
                    )
                }
            }
            StreakBadge(streakDays = currentStreak)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weeklyActivity.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = day.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.isToday) LifeQuestColors.PurpleLight else LifeQuestColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    day.isActive -> LifeQuestColors.NeonGreen.copy(alpha = 0.22f)
                                    day.isToday -> LifeQuestColors.PurpleGlow
                                    else -> LifeQuestColors.CardSurfaceAlt
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    day.isActive -> LifeQuestColors.NeonGreen
                                    day.isToday -> LifeQuestColors.PurplePrimary
                                    else -> LifeQuestColors.CardBorder
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day.isActive) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = LifeQuestColors.FlameOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributesGrid(attributes: List<SkillEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        attributes.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { skill ->
                    val needed = RpgProgressionEngine.skillXpRequiredForLevel(skill.level)
                    val progress = (skill.currentXp.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
                    val accent = Color(skill.colorHex)
                    QuestCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = LifeQuestColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lv.${skill.level}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedXpProgressBar(
                            progress = progress,
                            height = 7.dp,
                            startColor = accent,
                            endColor = accent.copy(alpha = 0.7f)
                        )
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeroQuestRow(
    task: TaskEntity,
    onToggle: () -> Unit
) {
    QuestCard(
        onClick = onToggle,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (task.isCompleted) "Undo" else "Complete",
                tint = if (task.isCompleted) LifeQuestColors.NeonGreen else LifeQuestColors.PurpleLight,
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onToggle)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.isCompleted) LifeQuestColors.TextMuted else LifeQuestColors.TextPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = LifeQuestColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                XpBadge(xp = task.xpReward)
                GoldBadge(gold = task.goldReward, prefix = "+")
            }
        }
    }
}
