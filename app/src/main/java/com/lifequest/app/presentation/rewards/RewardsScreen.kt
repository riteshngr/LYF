package com.lifequest.app.presentation.rewards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.core.utils.DateUtils
import com.lifequest.app.presentation.components.EmptyStateView
import com.lifequest.app.presentation.components.GoldBadge
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(
    onBack: () -> Unit,
    viewModel: RewardsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        topBar = {
            TopAppBar(
                title = { Text("Rewards Shop", color = LifeQuestColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = LifeQuestColors.TextPrimary)
                    }
                },
                actions = {
                    GoldBadge(gold = state.goldBalance, modifier = Modifier.padding(end = 14.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LifeQuestColors.BgCharcoal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = LifeQuestColors.GoldPrimary,
                contentColor = LifeQuestColors.BgCharcoal,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Reward")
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
                QuestCard(borderColor = LifeQuestColors.GoldPrimary.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Available Gold", style = MaterialTheme.typography.titleMedium, color = LifeQuestColors.TextPrimary)
                            Text("Spend your hard-earned Gold on real-life treats.", style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.TextSecondary)
                        }
                        GoldBadge(gold = state.goldBalance)
                    }
                }
            }

            item { SectionHeader(title = "Your Rewards") }

            if (state.rewards.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.CardGiftcard,
                        title = "No rewards yet",
                        subtitle = "Add custom rewards like a movie night or coffee treat.",
                        actionLabel = "Add Reward",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(state.rewards, key = { it.id }) { reward ->
                    val canAfford = state.goldBalance >= reward.goldCost
                    QuestCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reward.title, style = MaterialTheme.typography.titleMedium, color = LifeQuestColors.TextPrimary)
                                if (reward.description.isNotBlank()) {
                                    Text(reward.description, style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.TextSecondary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                GoldBadge(gold = reward.goldCost)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.redeemReward(reward) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LifeQuestColors.GoldPrimary,
                                    contentColor = LifeQuestColors.BgCharcoal,
                                    disabledContainerColor = LifeQuestColors.CardSurfaceAlt,
                                    disabledContentColor = LifeQuestColors.TextMuted
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Redeem", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.deleteReward(reward) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = LifeQuestColors.TextMuted)
                            }
                        }
                    }
                }
            }

            if (state.redemptions.isNotEmpty()) {
                item { SectionHeader(title = "Redemption History") }
                items(state.redemptions, key = { "red_${it.id}" }) { red ->
                    QuestCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(red.rewardTitle, style = MaterialTheme.typography.titleSmall, color = LifeQuestColors.TextPrimary)
                                Text(
                                    DateUtils.formatDateTime(red.redeemedAtMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LifeQuestColors.TextSecondary
                                )
                            }
                            GoldBadge(gold = red.goldSpent, prefix = "-")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateRewardDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, desc, cost ->
                viewModel.createReward(title, desc, cost)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateRewardDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var costText by remember { mutableStateOf("100") }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LifeQuestColors.BgElevated,
        title = { Text("New Custom Reward", color = LifeQuestColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = { Text("Reward Title *") },
                    isError = titleError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Gold Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costText.toIntOrNull() ?: 100
                    if (title.isBlank()) titleError = true
                    else onCreate(title, description, cost.coerceAtLeast(1))
                },
                colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.GoldPrimary)
            ) {
                Text("Create", color = LifeQuestColors.BgCharcoal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = LifeQuestColors.TextSecondary)
            }
        }
    )
}
