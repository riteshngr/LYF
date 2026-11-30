package com.lifequest.app.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lifequest.app.core.theme.LifeQuestColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QuestCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = LifeQuestColors.CardBorder,
    containerColor: Color = LifeQuestColors.CardSurface,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun AnimatedXpProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    startColor: Color = LifeQuestColors.PurplePrimary,
    endColor: Color = LifeQuestColors.NeonGreen,
    trackColor: Color = LifeQuestColors.CardSurfaceAlt
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "xp_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(startColor, endColor)
                    )
                )
        )
    }
}

@Composable
fun XpBadge(
    xp: Int,
    modifier: Modifier = Modifier,
    prefix: String = "+"
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LifeQuestColors.PurpleGlow)
            .border(1.dp, LifeQuestColors.PurplePrimary.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = LifeQuestColors.PurpleLight,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "$prefix$xp XP",
            style = MaterialTheme.typography.labelMedium,
            color = LifeQuestColors.PurpleLight,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GoldBadge(
    gold: Int,
    modifier: Modifier = Modifier,
    prefix: String = ""
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LifeQuestColors.GoldGlow)
            .border(1.dp, LifeQuestColors.GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = null,
            tint = LifeQuestColors.GoldPrimary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "$prefix$gold",
            style = MaterialTheme.typography.labelMedium,
            color = LifeQuestColors.GoldLight,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LifeQuestColors.FlameOrange.copy(alpha = 0.16f))
            .border(1.dp, LifeQuestColors.FlameOrange.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = LifeQuestColors.FlameOrange,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = "$streakDays d",
            style = MaterialTheme.typography.labelMedium,
            color = LifeQuestColors.FlameOrange,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PillChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = LifeQuestColors.TextPrimary,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = LifeQuestColors.PurpleLight
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    QuestCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(LifeQuestColors.PurpleGlow)
                    .border(1.dp, LifeQuestColors.PurplePrimary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LifeQuestColors.PurpleLight,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = LifeQuestColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LifeQuestColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LifeQuestColors.PurplePrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = actionLabel, color = LifeQuestColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
fun AvatarBadge(
    avatarIndex: Int,
    level: Int,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val gradients = listOf(
        listOf(LifeQuestColors.PurplePrimary, LifeQuestColors.InfoCyan),
        listOf(LifeQuestColors.NeonGreen, LifeQuestColors.InfoCyan),
        listOf(LifeQuestColors.GoldPrimary, LifeQuestColors.FlameOrange),
        listOf(LifeQuestColors.PurplePrimary, LifeQuestColors.GoldPrimary)
    )
    val palette = gradients[avatarIndex.mod(gradients.size)]
    val icons = listOf(
        Icons.Rounded.Shield,
        Icons.Rounded.AutoAwesome,
        Icons.Rounded.Bolt,
        Icons.Rounded.Star
    )
    val icon = icons[avatarIndex.mod(icons.size)]

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(palette))
                .border(2.dp, LifeQuestColors.GoldPrimary.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Hero Avatar",
                tint = LifeQuestColors.TextPrimary,
                modifier = Modifier.size(size * 0.52f)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(LifeQuestColors.BgCharcoal)
                .border(1.dp, LifeQuestColors.GoldPrimary, CircleShape)
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = "$level",
                style = MaterialTheme.typography.labelSmall,
                color = LifeQuestColors.GoldLight,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun LevelUpCelebrationDialog(
    newLevel: Int,
    rankTitle: String,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "level_up_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Dialog(onDismissRequest = onDismiss) {
        QuestCard(
            borderColor = LifeQuestColors.GoldPrimary,
            containerColor = LifeQuestColors.CardSurface,
            contentPadding = 24.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(110.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2.2f * pulse
                        for (i in 0 until 12) {
                            val angle = Math.toRadians((i * 30).toDouble())
                            val start = Offset(
                                center.x + (radius * 0.55f * cos(angle)).toFloat(),
                                center.y + (radius * 0.55f * sin(angle)).toFloat()
                            )
                            val end = Offset(
                                center.x + (radius * cos(angle)).toFloat(),
                                center.y + (radius * sin(angle)).toFloat()
                            )
                            drawLine(
                                color = LifeQuestColors.GoldPrimary.copy(alpha = 0.5f),
                                start = start,
                                end = end,
                                strokeWidth = 4f
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(LifeQuestColors.GoldPrimary, LifeQuestColors.PurplePrimary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$newLevel",
                            style = MaterialTheme.typography.displaySmall,
                            color = LifeQuestColors.TextPrimary,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "LEVEL UP!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = LifeQuestColors.GoldPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "You reached Level $newLevel",
                    style = MaterialTheme.typography.titleMedium,
                    color = LifeQuestColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                PillChip(
                    label = "Rank: $rankTitle",
                    color = LifeQuestColors.NeonGreen
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LifeQuestColors.PurplePrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Continue Quest",
                        color = LifeQuestColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
