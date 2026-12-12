package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeaderboardScope
import com.example.data.model.StitchImages
import com.example.ui.components.DuoCard
import com.example.ui.components.HotlinkImage
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.formatIndianNumber
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@Composable
fun LeaderboardScreen(
    uiState: ImpactForestUiState,
    onSelectScope: (LeaderboardScope) -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val first = uiState.podium.getOrNull(0)
    val second = uiState.podium.getOrNull(1)
    val third = uiState.podium.getOrNull(2)

    ResponsiveScreenContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. Minimal League Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.leaderboardScope.leagueTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Top 10 advance · 3 days left",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "League Trophy",
                        tint = impactColors.gold,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            // 2. Clean Minimal Segmented Scope Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(impactColors.surfaceContainerLow)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LeaderboardScope.entries.forEach { scope ->
                        val isSelected = uiState.leaderboardScope == scope
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.5.dp, impactColors.cardBorder, RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onSelectScope(scope) }
                                .padding(vertical = 8.dp)
                                .testTag("lb_tab_${scope.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = scope.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 3. Clean Stepped Duolingo Podium on Light Surface
            if (first != null && second != null && third != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        LightPodiumColumn(
                            entry = second,
                            pedestalHeight = 68.dp,
                            ringColor = Color(0xFF94A3B8),
                            pedestalBg = impactColors.surfaceContainerLow,
                            rankColor = MaterialTheme.colorScheme.onSurface,
                            avatarSize = 52.dp,
                            modifier = Modifier.weight(1f),
                        )
                        LightPodiumColumn(
                            entry = first,
                            pedestalHeight = 94.dp,
                            ringColor = impactColors.gold,
                            pedestalBg = impactColors.gold,
                            rankColor = DeepForestGreen,
                            avatarSize = 62.dp,
                            isChampion = true,
                            modifier = Modifier.weight(1.1f),
                        )
                        LightPodiumColumn(
                            entry = third,
                            pedestalHeight = 56.dp,
                            ringColor = impactColors.flame,
                            pedestalBg = impactColors.flameSoft,
                            rankColor = impactColors.flameText,
                            avatarSize = 50.dp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 4. Vasu Dev Rank Card
            item {
                DuoCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = impactColors.featherGreen,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = uiState.leaderboardScope.userRank,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("your_rank_text"),
                            )
                            HotlinkImage(
                                url = StitchImages.AVATAR_VASU,
                                contentDescription = "Vasu Dev avatar",
                                fallbackRes = R.drawable.img_forest_mascot,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, impactColors.featherGreen, CircleShape),
                            )
                            Column {
                                Text(
                                    text = "You · ${uiState.profile.userName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = "${formatIndianNumber(uiState.profile.totalTrees)} trees · ${uiState.profile.streakDays}d streak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = impactColors.featherGreenText,
                                )
                            }
                        }
                        Text(
                            text = "${formatIndianNumber(uiState.profile.forestPoints)} pts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // 5. Ranked League List
            item {
                DuoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(impactColors.surfaceContainerLow)
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowUpward,
                            contentDescription = null,
                            tint = impactColors.featherGreenText,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "PROMOTION ZONE · TOP 10",
                            style = MaterialTheme.typography.labelSmall,
                            color = impactColors.featherGreenText,
                        )
                    }

                    uiState.rankedList.forEachIndexed { index, entry ->
                        RankedLeaderRow(entry = entry)
                        if (entry.rank == 10 && index < uiState.rankedList.lastIndex) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(impactColors.flameSoft)
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "SAFE ZONE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = impactColors.flameText,
                                )
                            }
                        } else if (index < uiState.rankedList.lastIndex) {
                            HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LightPodiumColumn(
    entry: LeaderboardEntry,
    pedestalHeight: Dp,
    ringColor: Color,
    pedestalBg: Color,
    rankColor: Color,
    avatarSize: Dp,
    isChampion: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isChampion) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "First place",
                tint = ringColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
        }
        HotlinkImage(
            url = entry.avatarUrl,
            contentDescription = entry.name,
            fallbackRes = R.drawable.img_forest_mascot,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .border(3.dp, ringColor, CircleShape),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = entry.shortName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "${entry.livingTrees} trees",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(pedestalBg)
                .border(1.5.dp, ringColor.copy(alpha = 0.45f), RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = rankColor,
                )
                Text(
                    text = formatIndianNumber(entry.points),
                    style = MaterialTheme.typography.labelSmall,
                    color = rankColor.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun RankedLeaderRow(entry: LeaderboardEntry) {
    val impactColors = LocalImpactColors.current
    val badgeIcon = when (entry.badgeType) {
        "eco" -> Icons.Filled.Eco
        "military_tech" -> Icons.Filled.MilitaryTech
        else -> Icons.Filled.Verified
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (entry.isCurrentUser) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                } else {
                    Color.Transparent
                },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = "${entry.rank}",
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.isCurrentUser) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center,
            )
            HotlinkImage(
                url = entry.avatarUrl,
                contentDescription = entry.name,
                fallbackRes = R.drawable.img_forest_mascot,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        if (entry.isCurrentUser) impactColors.featherGreen else impactColors.cardBorder,
                        CircleShape,
                    ),
            )
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = impactColors.skyBlueText,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${entry.livingTrees} trees",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = impactColors.flame,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${entry.streakDays}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = impactColors.flameText,
                        )
                    }
                }
            }
        }
        Text(
            text = "${formatIndianNumber(entry.points)} pts",
            style = MaterialTheme.typography.titleMedium,
            color = if (entry.isCurrentUser) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurface,
        )
    }
}
