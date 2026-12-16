package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyQuest
import com.example.data.model.SponsorshipEventEntity
import com.example.data.model.StitchImages
import com.example.ui.components.CanopyProgressRing
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.ForestJourneyPath
import com.example.ui.components.HotlinkImage
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.WeeklyStreakRail
import com.example.ui.components.formatIndianNumber
import com.example.ui.components.formatRupees
import com.example.ui.navigation.ImpactRoutes
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@Composable
fun HomeDashboardScreen(
    uiState: ImpactForestUiState,
    onNavigate: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onClaimQuest: (DailyQuest) -> Unit,
    onDismissMessage: () -> Unit,
) {
    val impactColors = LocalImpactColors.current

    ResponsiveScreenContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Minimal Authentic Duolingo Top Status Bar (White Canvas, Crisp Icons)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onNavigate(ImpactRoutes.PROFILE) }
                            .testTag("header_avatar"),
                    ) {
                        HotlinkImage(
                            url = StitchImages.AVATAR_VASU,
                            contentDescription = "Vasu Dev profile",
                            fallbackRes = R.drawable.img_forest_mascot,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, impactColors.featherGreen, CircleShape),
                        )
                        Text(
                            text = "Hi, ${uiState.profile.firstName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = impactColors.flame,
                                modifier = Modifier.size(19.dp),
                            )
                            Text(
                                text = "${uiState.profile.streakDays}",
                                style = MaterialTheme.typography.titleMedium,
                                color = impactColors.flameText,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigate(ImpactRoutes.REWARDS) }
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = "Forest Points",
                                tint = impactColors.skyBlue,
                                modifier = Modifier.size(19.dp),
                            )
                            Text(
                                text = formatIndianNumber(uiState.profile.forestPoints),
                                style = MaterialTheme.typography.titleMedium,
                                color = impactColors.skyBlueText,
                            )
                        }

                        ThemeToggleButton(
                            isDarkTheme = uiState.isDarkTheme,
                            onToggle = onToggleTheme,
                        )
                    }
                }
            }

            // Status Feedback Banner (if quest claimed)
            if (uiState.statusBannerMessage != null) {
                item {
                    AnimatedVisibility(visible = true) {
                        DuoCard(
                            containerColor = impactColors.goldSoft,
                            borderColor = impactColors.gold,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = uiState.statusBannerMessage,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = impactColors.onAccentContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = onDismissMessage,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss",
                                        tint = impactColors.onAccentContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Clean Minimal Forest Summary Card + Direct Primary CTA (Zero Overlap Bugs!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DuoCard(
                        onClick = { onNavigate(ImpactRoutes.MY_FOREST) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = impactColors.cardBorder,
                        lipColor = impactColors.cardLip,
                        lipHeight = 3.dp,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("view_my_forest_button"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "VASU'S FOREST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = impactColors.featherGreenText,
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = formatIndianNumber(uiState.profile.totalTrees),
                                        style = MaterialTheme.typography.displayLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "trees",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 5.dp),
                                    )
                                }
                                Text(
                                    text = "${uiState.estimatedCo2Tonnes} CO₂/yr · 98.6% alive",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "Open Forest Map",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = impactColors.skyBlueText,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = impactColors.skyBlueText,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }

                            CanopyProgressRing(
                                progress = uiState.monthlyGoalProgressPercent / 100f,
                                centerTitle = "${uiState.monthlyGoalProgressPercent}%",
                                centerSubtitle = "GOAL",
                                size = 84.dp,
                                strokeWidth = 8.dp,
                                ringColor = impactColors.featherGreen,
                            )
                        }
                    }

                    DuoButton(
                        onClick = { onNavigate(ImpactRoutes.ADD_TREES) },
                        containerColor = impactColors.featherGreen,
                        lipColor = impactColors.featherGreenDark,
                        contentColor = PureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_add_trees_cta"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PLANT TREES",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // 3. Bug-Free Duolingo Milestone Path
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Canopy Trail",
                        subtitle = "${(200 - uiState.profile.totalTrees).coerceAtLeast(0)} trees to Sanctuary milestone",
                    )
                    DuoCard(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ForestJourneyPath(
                            totalTrees = uiState.profile.totalTrees,
                            onNodeClick = { onNavigate(ImpactRoutes.ADD_TREES) },
                        )
                    }
                }
            }

            // 4. Clean 7-Day Streak Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "${uiState.profile.streakDays}-Day Streak",
                        subtitle = "Complete today's goal to keep it glowing",
                    )
                    DuoCard(
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        WeeklyStreakRail(streakDays = uiState.profile.streakDays)
                    }
                }
            }

            // 5. Minimal Daily Quests
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Daily Quests",
                        trailingActionLabel = "Shop",
                        onTrailingClick = { onNavigate(ImpactRoutes.REWARDS) },
                    )
                    DuoCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                            uiState.dailyQuests.forEachIndexed { idx, quest ->
                                val isReady = quest.current >= quest.target && !quest.isClaimed
                                val barColor = when (idx) {
                                    0 -> impactColors.flame
                                    1 -> impactColors.featherGreen
                                    else -> impactColors.skyBlue
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = quest.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        when {
                                            quest.isClaimed -> {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Claimed",
                                                    tint = impactColors.featherGreen,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                            isReady -> {
                                                DuoButton(
                                                    onClick = { onClaimQuest(quest) },
                                                    containerColor = impactColors.gold,
                                                    lipColor = impactColors.goldDark,
                                                    contentColor = DeepForestGreen,
                                                    lipHeight = 2.5.dp,
                                                    cornerRadius = 11.dp,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier
                                                        .width(96.dp)
                                                        .testTag("claim_quest_${quest.id}"),
                                                ) {
                                                    Text(
                                                        text = "+${quest.rewardPoints} PTS",
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                            else -> {
                                                Text(
                                                    text = "${quest.current}/${quest.target}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                    DuoProgressBar(
                                        progress = quest.current.toFloat() / quest.target.toFloat(),
                                        fillColor = barColor,
                                        height = 10.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Clean 2x2 Shortcut Tiles (Force · Green Card · Forest Shop · Care Plans)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DuoCard(
                            onClick = { onNavigate(ImpactRoutes.FORCE) },
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_card_force"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = impactColors.flameText,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Force",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (uiState.signedPetitionsCount > 0) {
                                    "${uiState.signedPetitionsCount} signed · Petitions"
                                } else {
                                    "Eco petitions · +50 pts"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        DuoCard(
                            onClick = { onNavigate(ImpactRoutes.GREENFOREST_CARD) },
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_card_greenforest"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CreditCard,
                                contentDescription = null,
                                tint = impactColors.featherGreenText,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Green Card",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = uiState.profile.cardTierName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DuoCard(
                            onClick = { onNavigate(ImpactRoutes.REWARDS) },
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_card_rewards"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Redeem,
                                contentDescription = null,
                                tint = impactColors.goldText,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Forest Shop",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${formatIndianNumber(uiState.profile.forestPoints)} pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        DuoCard(
                            onClick = { onNavigate(ImpactRoutes.MAINTENANCE_PLANS) },
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_maintenance_groups"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Spa,
                                contentDescription = null,
                                tint = impactColors.skyBlueText,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Care Plans",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${uiState.maintenanceGroups} groups · 98.6%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 7. Minimal Recent Activity (Top 3)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Recent Activity")
                    DuoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        val recent = uiState.events.take(3)
                        recent.forEachIndexed { idx, event ->
                            MinimalActivityRow(event = event)
                            if (idx < recent.lastIndex) {
                                HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalActivityRow(event: SponsorshipEventEntity) {
    val impactColors = LocalImpactColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (event.isTreePlanting) impactColors.featherGreen else impactColors.skyBlue),
            )
            Column {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = if (event.amountRupees > 0) formatRupees(event.amountRupees) else "Free",
            style = MaterialTheme.typography.titleMedium,
            color = if (event.isTreePlanting) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
