package com.lifequest.app.presentation.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.presentation.components.AnimatedXpProgressBar
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val displayPoints = remember(state.chartPoints, state.isUsingSampleTrend) {
        if (state.isUsingSampleTrend && state.chartPoints.isNotEmpty()) {
            val sampleXp = listOf(45, 90, 60, 120, 80, 150, 110)
            state.chartPoints.mapIndexed { idx, pt ->
                pt.copy(xp = sampleXp[idx % sampleXp.size])
            }
        } else {
            state.chartPoints
        }
    }

    val xpProducer = remember(displayPoints) {
        ChartEntryModelProducer(
            displayPoints.mapIndexed { idx, pt -> entryOf(idx.toFloat(), pt.xp.toFloat()) }
        )
    }

    val bottomFormatter = remember(displayPoints) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            displayPoints.getOrNull(value.toInt())?.label ?: ""
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LifeQuestColors.BgCharcoal),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.headlineMedium,
                color = LifeQuestColors.TextPrimary
            )
            Text(
                text = "Track your XP, Gold, habits, and skill mastery.",
                style = MaterialTheme.typography.bodySmall,
                color = LifeQuestColors.TextSecondary
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = { viewModel.setPeriod(period) },
                        label = { Text(period.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LifeQuestColors.PurplePrimary,
                            selectedLabelColor = LifeQuestColors.TextPrimary
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatKpiCard(
                    label = "Period XP",
                    value = "${state.totalXpInPeriod}",
                    accent = LifeQuestColors.PurpleLight,
                    modifier = Modifier.weight(1f)
                )
                StatKpiCard(
                    label = "Gold Earned",
                    value = "${state.totalGoldInPeriod}",
                    accent = LifeQuestColors.GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatKpiCard(
                    label = "Quests Done",
                    value = "${state.totalTasksCompleted}",
                    accent = LifeQuestColors.NeonGreen,
                    modifier = Modifier.weight(1f)
                )
                StatKpiCard(
                    label = "Habit Rate (7d)",
                    value = "${state.habitCompletionRate}%",
                    accent = LifeQuestColors.InfoCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            QuestCard {
                SectionHeader(title = "XP Progression (${state.period.label})")
                if (state.isUsingSampleTrend) {
                    Text(
                        text = "Showing sample trend until your first quest completion",
                        style = MaterialTheme.typography.labelSmall,
                        color = LifeQuestColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                ProvideChartStyle(m3ChartStyle(entityColors = listOf(LifeQuestColors.PurplePrimary))) {
                    Chart(
                        chart = columnChart(),
                        chartModelProducer = xpProducer,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(valueFormatter = bottomFormatter),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            }
        }

        item {
            QuestCard {
                SectionHeader(title = "Skill Development")
                Spacer(modifier = Modifier.height(10.dp))
                val maxXp = (state.skills.maxOfOrNull { it.totalXp } ?: 1L).coerceAtLeast(100L)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.skills.take(8).forEach { skill ->
                        val ratio = (skill.totalXp.toFloat() / maxXp.toFloat()).coerceIn(0.05f, 1f)
                        val accent = Color(skill.colorHex)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${skill.name} (Lv.${skill.level})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LifeQuestColors.TextPrimary
                                )
                                Text(
                                    text = "${skill.totalXp} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            AnimatedXpProgressBar(
                                progress = ratio,
                                height = 7.dp,
                                startColor = accent,
                                endColor = accent.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(70.dp)) }
    }
}

@Composable
private fun StatKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    QuestCard(modifier = modifier, contentPadding = 14.dp) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LifeQuestColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
