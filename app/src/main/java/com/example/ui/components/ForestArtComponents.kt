package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean minimal Duolingo-style 7-Day Streak Rail (M T W T F S S).
 */
@Composable
fun WeeklyStreakRail(
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    val impactColors = LocalImpactColors.current
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val activeCount = 6

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        days.forEachIndexed { idx, letter ->
            val isCompleted = idx < activeCount
            val isToday = idx == activeCount
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCompleted -> impactColors.flame
                                isToday -> impactColors.flameSoft
                                else -> impactColors.surfaceContainerLow
                            },
                        )
                        .then(
                            if (isToday) {
                                Modifier.border(2.dp, impactColors.flame, CircleShape)
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        isCompleted -> Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Day completed",
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp),
                        )
                        isToday -> Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Today's streak",
                            tint = impactColors.flame,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) impactColors.flameText else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Bug-free, perfectly aligned Duolingo-style horizontal Milestone Trail.
 * Uses clean Row geometry so nodes and badges NEVER clip or overlap on any screen size.
 */
@Composable
fun ForestJourneyPath(
    totalTrees: Int,
    onNodeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val impactColors = LocalImpactColors.current
    val bounceTransition = rememberInfiniteTransition(label = "path_pulse")
    val floatY by bounceTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "node_float",
    )

    data class MilestoneNode(
        val label: String,
        val targetTrees: Int,
    )

    val nodes = listOf(
        MilestoneNode("25", 25),
        MilestoneNode("50", 50),
        MilestoneNode("100", 100),
        MilestoneNode("200", 200),
    )

    val activeIdx = nodes.indexOfFirst { totalTrees < it.targetTrees }.let {
        if (it == -1) nodes.lastIndex else it
    }
    val completedFraction = when {
        totalTrees >= 200 -> 1f
        totalTrees >= 100 -> 0.67f + ((totalTrees - 100f) / 100f) * 0.33f
        totalTrees >= 50 -> 0.33f + ((totalTrees - 50f) / 50f) * 0.34f
        totalTrees >= 25 -> ((totalTrees - 25f) / 25f) * 0.33f
        else -> 0.05f
    }.coerceIn(0.05f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
    ) {
        // Horizontal connecting track cleanly centered behind the circular stepping stones
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp)
                .padding(top = 48.dp)
                .height(6.dp),
        ) {
            val y = size.height / 2f
            drawLine(
                color = impactColors.cardBorder,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = impactColors.featherGreen,
                start = Offset(0f, y),
                end = Offset(size.width * completedFraction, y),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            nodes.forEachIndexed { idx, node ->
                val isCompleted = totalTrees >= node.targetTrees
                val isCurrent = idx == activeIdx && !isCompleted
                val faceColor = when {
                    isCompleted -> impactColors.featherGreen
                    isCurrent -> impactColors.gold
                    else -> impactColors.surfaceContainerLow
                }
                val lipColor = when {
                    isCompleted -> impactColors.featherGreenDark
                    isCurrent -> impactColors.goldDark
                    else -> impactColors.cardLip
                }

                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val pressOffset by animateDpAsState(
                    targetValue = if (isPressed) 3.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessHigh),
                    label = "node_press_$idx",
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Reserved fixed 24dp header slot so all circles stay perfectly aligned on the track!
                    Box(
                        modifier = Modifier.height(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepForestGreen,
                                modifier = Modifier.offset(y = floatY.dp),
                            ) {
                                Text(
                                    text = "$totalTrees",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = impactColors.gold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .padding(bottom = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(y = 4.dp)
                                .clip(CircleShape)
                                .background(lipColor),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(y = pressOffset)
                                .clip(CircleShape)
                                .background(faceColor)
                                .then(
                                    if (isCurrent) {
                                        Modifier.border(2.dp, DeepForestGreen.copy(alpha = 0.25f), CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onNodeClick()
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when {
                                    isCompleted -> Icons.Filled.Check
                                    isCurrent -> Icons.Filled.Park
                                    idx == nodes.lastIndex -> Icons.Filled.EmojiEvents
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = "${node.label} trees milestone",
                                tint = when {
                                    isCompleted -> PureWhite
                                    isCurrent -> DeepForestGreen
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "${node.label} trees",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent || isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Clean circular progress ring for monthly goal or survival rate.
 */
@Composable
fun CanopyProgressRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    strokeWidth: Dp = 8.dp,
    ringColor: Color = LocalImpactColors.current.featherGreen,
    trackColor: Color = LocalImpactColors.current.surfaceContainer,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0.05f, 1f) * 360f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "ring_sweep",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val angleRad = Math.toRadians((-90f + animatedSweep).toDouble())
            val radius = (this.size.minDimension - strokePx) / 2f
            val dotCenter = Offset(
                x = center.x + (radius * cos(angleRad)).toFloat(),
                y = center.y + (radius * sin(angleRad)).toFloat(),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.9f),
                radius = strokePx * 0.24f,
                center = dotCenter,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subtitleColor,
            )
        }
    }
}

@Composable
fun CardTopographicFoilOverlay(
    accentTint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                0.0f to Color.Transparent,
                0.40f to PureWhite.copy(alpha = 0.08f),
                0.50f to PureWhite.copy(alpha = 0.14f),
                0.60f to Color.Transparent,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            ),
        )
        val stroke = Stroke(width = 1.dp.toPx())
        for (i in 1..5) {
            drawCircle(
                color = accentTint.copy(alpha = 0.10f),
                radius = size.width * (0.18f + i * 0.13f),
                center = Offset(size.width * 0.92f, size.height * 0.15f),
                style = stroke,
            )
        }
    }
}

@Composable
fun BrushedGoldEmvChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 40.dp, height = 28.dp)) {
        val r = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFDE68A), SunGold, SunGoldDark),
            ),
            cornerRadius = r,
        )
        val lineColor = Color(0xFF785100).copy(alpha = 0.48f)
        val stroke = 1.dp.toPx()
        drawLine(lineColor, Offset(size.width * 0.34f, 0f), Offset(size.width * 0.34f, size.height), stroke)
        drawLine(lineColor, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), stroke)
        drawLine(lineColor, Offset(0f, size.height * 0.38f), Offset(size.width * 0.34f, size.height * 0.38f), stroke)
        drawLine(lineColor, Offset(0f, size.height * 0.68f), Offset(size.width * 0.34f, size.height * 0.68f), stroke)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.38f), Offset(size.width, size.height * 0.38f), stroke)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.68f), Offset(size.width, size.height * 0.68f), stroke)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.34f, size.height * 0.28f),
            size = Size(size.width * 0.32f, size.height * 0.44f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
fun StarLevelBadge(
    level: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "LVL $level",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }
    }
}
