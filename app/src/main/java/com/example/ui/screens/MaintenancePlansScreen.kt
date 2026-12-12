package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CareTier
import com.example.ui.components.CanopyProgressRing
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.ImpactBackIconButton
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatRupees
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.viewmodel.ImpactForestUiState

@Composable
fun MaintenancePlansScreen(
    uiState: ImpactForestUiState,
    onBack: () -> Unit,
    onSelectCareTier: (Int) -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val tiers = CareTier.entries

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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Minimal White Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ImpactBackIconButton(onClick = onBack)
                        Text(
                            text = "Care Plans",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (uiState.profile.autoRenewMaintenance) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            impactColors.flameSoft
                        },
                    ) {
                        Text(
                            text = if (uiState.profile.autoRenewMaintenance) "Auto-Renew" else "Paused",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.profile.autoRenewMaintenance) {
                                impactColors.featherGreenText
                            } else {
                                impactColors.flameText
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // 2. Clean Active Care Summary Card with Survival Ring
            item {
                DuoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp),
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
                                text = "${uiState.maintenanceGroups} CARE GROUPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = impactColors.skyBlueText,
                            )
                            Text(
                                text = "${formatRupees(uiState.monthlyMaintenanceCost)}/mo",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Next ranger visit · 01 Jan 2027",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        CanopyProgressRing(
                            progress = 0.986f,
                            centerTitle = "98.6%",
                            centerSubtitle = "ALIVE",
                            size = 82.dp,
                            strokeWidth = 8.dp,
                            ringColor = impactColors.skyBlue,
                        )
                    }
                }
            }

            // 3. Care Tier 2x2 Selector (Clean Light Selection State)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Care Level",
                        subtitle = "Per 20-tree group · Lifts sapling survival above 98%",
                    )
                    tiers.chunked(2).forEach { rowTiers ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowTiers.forEach { tier ->
                                val isSelected = uiState.profile.maintenanceTierRate == tier.ratePerGroup
                                DuoCard(
                                    onClick = { onSelectCareTier(tier.ratePerGroup) },
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    borderColor = if (isSelected) impactColors.featherGreen else impactColors.cardBorder,
                                    lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                                    cornerRadius = 16.dp,
                                    lipHeight = 3.dp,
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("care_tier_${tier.ratePerGroup}"),
                                ) {
                                    Text(
                                        text = if (isSelected) "${tier.label} · On" else tier.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${formatRupees(tier.ratePerGroup)}/mo",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = tier.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Regional Zone Health Bars
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Zone Health")
                    DuoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                            uiState.maintenanceZones.forEach { zone ->
                                val fillColor = when (zone.accentKind) {
                                    "blue" -> impactColors.skyBlue
                                    "gold" -> impactColors.gold
                                    "purple" -> impactColors.purple
                                    else -> impactColors.featherGreen
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = zone.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${zone.healthyCount}/${zone.totalCount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    DuoProgressBar(
                                        progress = zone.healthyCount.toFloat() / zone.totalCount.toFloat(),
                                        fillColor = fillColor,
                                        height = 9.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Ranger Field Log
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Ranger Log")
                    DuoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        uiState.maintenanceLogs.forEachIndexed { idx, log ->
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
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = impactColors.featherGreen,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = log.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = log.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = log.status,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = impactColors.featherGreenText,
                                )
                            }
                            if (idx < uiState.maintenanceLogs.lastIndex) {
                                HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}
