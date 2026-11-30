package com.lifequest.app.presentation.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.data.entities.AchievementEntity
import com.lifequest.app.presentation.components.AnimatedXpProgressBar
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader
import com.lifequest.app.presentation.components.XpBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        topBar = {
            TopAppBar(
                title = { Text("Achievements", color = LifeQuestColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = LifeQuestColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LifeQuestColors.BgCharcoal)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            if (state.unlocked.isNotEmpty()) {
                item { SectionHeader(title = "Unlocked (${state.unlocked.size})") }
                items(state.unlocked, key = { "u_${it.id}" }) { ach ->
                    AchievementCard(ach = ach)
                }
            }
            if (state.locked.isNotEmpty()) {
                item { SectionHeader(title = "Locked (${state.locked.size})") }
                items(state.locked, key = { "l_${it.id}" }) { ach ->
                    AchievementCard(ach = ach)
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(ach: AchievementEntity) {
    val progress = (ach.currentProgress.toFloat() / ach.targetProgress.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    QuestCard(
        borderColor = if (ach.isUnlocked) LifeQuestColors.GoldPrimary.copy(alpha = 0.6f) else LifeQuestColors.CardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (ach.isUnlocked) LifeQuestColors.GoldGlow else LifeQuestColors.CardSurfaceAlt)
                    .border(
                        1.dp,
                        if (ach.isUnlocked) LifeQuestColors.GoldPrimary else LifeQuestColors.CardBorder,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (ach.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (ach.isUnlocked) LifeQuestColors.GoldPrimary else LifeQuestColors.TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ach.title, style = MaterialTheme.typography.titleMedium, color = LifeQuestColors.TextPrimary)
                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.TextSecondary)
                ach.unlockedAtMillis?.let {
                    Text(
                        text = "Unlocked ${DateUtils.formatShortDate(it)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LifeQuestColors.GoldLight
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                XpBadge(xp = ach.xpReward)
                GoldBadge(gold = ach.goldReward, prefix = "+")
            }
            Text(
                text = "${ach.currentProgress} / ${ach.targetProgress}",
                style = MaterialTheme.typography.labelMedium,
                color = if (ach.isUnlocked) LifeQuestColors.NeonGreen else LifeQuestColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        AnimatedXpProgressBar(
            progress = if (ach.isUnlocked) 1f else progress,
            height = 7.dp,
            startColor = if (ach.isUnlocked) LifeQuestColors.GoldPrimary else LifeQuestColors.PurplePrimary,
            endColor = if (ach.isUnlocked) LifeQuestColors.NeonGreen else LifeQuestColors.PurpleLight
        )
    }
}
