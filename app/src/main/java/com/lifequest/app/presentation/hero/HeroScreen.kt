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
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.data.entities.SkillEntity
import com.lifequest.app.data.entities.TaskEntity
import com.lifequest.app.data.remote.AuthState
import com.lifequest.app.domain.usecases.RpgProgressionEngine
import com.lifequest.app.presentation.components.AnimatedXpProgressBar
import com.lifequest.app.presentation.components.AvatarBadge
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.RetroQuestBanner
import com.lifequest.app.presentation.components.SectionHeader
import com.lifequest.app.presentation.components.StreakBadge
import com.lifequest.app.presentation.components.XpBadge
import java.time.LocalTime

@Composable
fun HeroScreen(
    onCreateTaskClick: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: HeroViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showStreakDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateTaskClick,
                containerColor = LifeQuestColors.BluePrimary,
                contentColor = LifeQuestColors.TextPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Quest")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PlayerHeader(
                    username = state.user.username,
                    avatarIndex = state.user.avatarIndex,
                    level = state.user.level,
                    rankTitle = state.rankTitle,
                    currentStreak = state.user.currentStreak,
                    authState = state.authState,
                    onStreakClick = { showStreakDialog = true },
                    onLevelPillClick = onNavigateToSkills,
                    onCloudClick = onNavigateToAuth,
                    onNotificationsClick = onNavigateToSettings,
                    onSettingsClick = onNavigateToSettings
                )
            }

            item {
                RetroQuestBanner()
            }

            item {
                CharacterCard(
                    level = state.user.level,
                    rankTitle = state.rankTitle,
                    currentXp = state.user.currentXp,
                    xpForNext = state.xpForNextLevel,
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
                        icon = Icons.Rounded.Spa,
                        label = "Habits",
                        accent = LifeQuestColors.BlueLight,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToHabits
                    )
                    QuickHubTile(
                        icon = Icons.Rounded.CardGiftcard,
                        label = "Rewards",
                        accent = LifeQuestColors.BlueLight,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToRewards
                    )
                    QuickHubTile(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Trophies",
                        accent = LifeQuestColors.BlueLight,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToAchievements
                    )
                }
            }

            if (state.attributes.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Attributes",
                        actionLabel = "View Skills →",
                        onActionClick = onNavigateToSkills
                    )
                }
                item {
                    AttributesGrid(attributes = state.attributes)
                }
            }

            item {
                SectionHeader(
                    title = "Today's Quests",
                    actionLabel = "All Quests →",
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

    if (showStreakDialog) {
        StreakSummaryDialog(
            currentStreak = state.user.currentStreak,
            bestStreak = state.user.bestStreak,
            weeklyActivity = state.weeklyActivity,
            onDismiss = { showStreakDialog = false }
        )
    }
}

@Composable
private fun PlayerHeader(
    username: String,
    avatarIndex: Int,
    level: Int,
    rankTitle: String,
    currentStreak: Int,
    authState: AuthState,
    onStreakClick: () -> Unit,
    onLevelPillClick: () -> Unit,
    onCloudClick: () -> Unit,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            AvatarBadge(
                avatarIndex = avatarIndex,
                level = level,
                size = 46.dp,
                showLevelBadge = false
            )
            Spacer(modifier = Modifier.width(10.dp))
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
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(LifeQuestColors.CardSurface)
                        .border(1.dp, LifeQuestColors.CardBorder, RoundedCornerShape(50))
                        .clickable(onClick = onLevelPillClick)
                        .padding(horizontal = 9.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lv. $level • Rank $rankTitle",
                        style = MaterialTheme.typography.labelSmall,
                        color = LifeQuestColors.TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = LifeQuestColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            StreakBadge(
                streakDays = currentStreak,
                modifier = Modifier.clickable(onClick = onStreakClick)
            )
            IconButton(
                onClick = onCloudClick,
                modifier = Modifier.size(34.dp)
            ) {
                val (icon, tint) = when (authState) {
                    is AuthState.SignedIn -> Icons.Rounded.CloudDone to LifeQuestColors.NeonGreen
                    AuthState.SignedOut -> Icons.Rounded.CloudSync to LifeQuestColors.BlueLight
                    AuthState.NotConfigured -> Icons.Rounded.CloudOff to LifeQuestColors.GoldPrimary
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Google Cloud Sync",
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Reminders",
                    tint = LifeQuestColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = LifeQuestColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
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
    progress: Float,
    gold: Int
) {
    QuestCard(
        borderColor = LifeQuestColors.CardBorder,
        containerColor = LifeQuestColors.CardSurface,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LifeQuestColors.CardSurfaceAlt)
                        .border(1.dp, LifeQuestColors.CardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Rank Emblem",
                        tint = LifeQuestColors.InfoCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Level $level",
                        style = MaterialTheme.typography.titleLarge,
                        color = LifeQuestColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rank $rankTitle",
                        style = MaterialTheme.typography.bodySmall,
                        color = LifeQuestColors.TextSecondary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                GoldBadge(gold = gold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$currentXp / $xpForNext XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = LifeQuestColors.TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        AnimatedXpProgressBar(
            progress = progress,
            height = 8.dp,
            startColor = LifeQuestColors.BluePrimary,
            endColor = LifeQuestColors.InfoCyan,
            trackColor = LifeQuestColors.CardSurfaceAlt
        )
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
                    val attrIcon = attributeIconFor(skill.iconKey)
                    QuestCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = 11.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LifeQuestColors.CardSurfaceAlt)
                                    .border(1.dp, LifeQuestColors.CardBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = attrIcon,
                                    contentDescription = skill.name,
                                    tint = LifeQuestColors.InfoCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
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
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Lv. ${skill.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LifeQuestColors.TextSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedXpProgressBar(
                                    progress = progress,
                                    height = 5.dp,
                                    startColor = LifeQuestColors.InfoCyan,
                                    endColor = LifeQuestColors.InfoCyan,
                                    trackColor = LifeQuestColors.CardSurfaceAlt
                                )
                            }
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun attributeIconFor(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "fitness" -> Icons.Rounded.FitnessCenter
    "brain" -> Icons.Rounded.Psychology
    "shield" -> Icons.Rounded.TrackChanges
    "palette" -> Icons.Rounded.Palette
    "bolt" -> Icons.Rounded.Bolt
    "chat" -> Icons.Rounded.Forum
    else -> Icons.Rounded.Shield
}

private fun questIconFor(category: String): ImageVector = when (category.lowercase()) {
    "fitness", "health" -> Icons.AutoMirrored.Rounded.DirectionsRun
    "work", "study", "coding" -> Icons.Rounded.LaptopMac
    else -> Icons.AutoMirrored.Rounded.FormatListBulleted
}

@Composable
private fun HeroQuestRow(
    task: TaskEntity,
    onToggle: () -> Unit
) {
    QuestCard(
        onClick = onToggle,
        contentPadding = 13.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                contentDescription = if (task.isCompleted) "Undo" else "Complete",
                tint = if (task.isCompleted) LifeQuestColors.NeonGreen else LifeQuestColors.TextSecondary,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onToggle)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = questIconFor(task.category),
                contentDescription = null,
                tint = LifeQuestColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (task.isCompleted) LifeQuestColors.TextMuted else LifeQuestColors.TextPrimary,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                XpBadge(xp = task.xpReward)
                GoldBadge(gold = task.goldReward, prefix = "+")
            }
        }
    }
}

@Composable
private fun StreakSummaryDialog(
    currentStreak: Int,
    bestStreak: Int,
    weeklyActivity: List<DayActivityItem>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        QuestCard(
            borderColor = LifeQuestColors.BluePrimary,
            containerColor = LifeQuestColors.CardSurface,
            contentPadding = 18.dp
        ) {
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
                            color = LifeQuestColors.TextPrimary,
                            fontWeight = FontWeight.Bold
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
                            color = if (day.isToday) LifeQuestColors.BlueLight else LifeQuestColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        day.isActive -> LifeQuestColors.GreenSurface
                                        day.isToday -> LifeQuestColors.BlueSurface
                                        else -> LifeQuestColors.CardSurfaceAlt
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        day.isActive -> LifeQuestColors.NeonGreen
                                        day.isToday -> LifeQuestColors.BluePrimary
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

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = LifeQuestColors.BlueLight)
                }
            }
        }
    }
}
