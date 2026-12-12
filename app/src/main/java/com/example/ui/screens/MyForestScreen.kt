package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.TreeFilter
import com.example.data.model.TreeRecordEntity
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.RealForestMap
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatIndianNumber
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.MonoMdTextStyle
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyForestScreen(
    uiState: ImpactForestUiState,
    onSelectTree: (TreeRecordEntity?) -> Unit,
    onSelectFilter: (TreeFilter) -> Unit,
    onManageMaintenance: () -> Unit,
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. Minimal Header + Crisp Inline Metrics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${uiState.profile.firstName}'s Forest",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${formatIndianNumber(uiState.profile.totalTrees)} trees",
                            style = MaterialTheme.typography.titleMedium,
                            color = impactColors.featherGreenText,
                        )
                    }
                    Text(
                        text = "98.6% survival · ${uiState.estimatedCo2Tonnes} CO₂/yr · Pinch or drag map to explore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 2. Realistic Interactive Pannable & Zoomable Forest Map (Terrain + Satellite)
            item {
                RealForestMap(
                    trees = uiState.trees,
                    selectedTree = uiState.selectedTree,
                    onSelectTree = { onSelectTree(it) },
                )
            }

            // 3. Clean Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TreeFilter.entries.forEach { filter ->
                        val isSelected = uiState.selectedTreeFilter == filter
                        DuoButton(
                            onClick = { onSelectFilter(filter) },
                            containerColor = if (isSelected) impactColors.featherGreen else MaterialTheme.colorScheme.surface,
                            lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                            borderColor = if (isSelected) null else impactColors.cardBorder,
                            contentColor = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                            lipHeight = 3.dp,
                            cornerRadius = 13.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("forest_filter_${filter.name.lowercase()}"),
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            // 4. Tree Collection Header
            item {
                SectionHeader(
                    title = "Planted Trees",
                    subtitle = "${uiState.trees.size} geo-tagged records",
                )
            }

            // 5. Minimal Tree Record Cards
            itemsIndexed(uiState.trees, key = { _, item -> item.uid }) { index, tree ->
                val statusColor = when (tree.statusBadge.lowercase()) {
                    "thriving" -> impactColors.featherGreenText
                    "verified" -> impactColors.skyBlueText
                    else -> impactColors.goldText
                }

                DuoCard(
                    onClick = { onSelectTree(tree) },
                    lipHeight = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tree_card_$index"),
                    contentPadding = PaddingValues(15.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tree.species,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${tree.code} · ${tree.locationLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = tree.statusBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DuoProgressBar(
                            progress = tree.healthPercent / 100f,
                            fillColor = impactColors.featherGreen,
                            height = 7.dp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${tree.healthPercent}% · ${tree.heightMeters}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Illustrative demo reserve coordinates & sapling records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    val selectedTree = uiState.selectedTree
    if (selectedTree != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onSelectTree(null) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedTree.code,
                            style = MonoMdTextStyle,
                            color = impactColors.featherGreenText,
                        )
                        Text(
                            text = selectedTree.species,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        onClick = { onSelectTree(null) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp),
                        shape = CircleShape,
                        color = impactColors.surfaceContainerLow,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close tree details",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(impactColors.surfaceContainerLow)
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DetailCell(
                                label = "Status",
                                value = selectedTree.detailStatus,
                                valueColor = impactColors.featherGreenText,
                                modifier = Modifier.weight(1f),
                            )
                            DetailCell(
                                label = "Height & Health",
                                value = "${selectedTree.heightMeters} · ${selectedTree.healthPercent}%",
                                valueColor = impactColors.skyBlueText,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        HorizontalDivider(color = impactColors.cardBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DetailCell(
                                label = "Planted",
                                value = selectedTree.plantingDate,
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            DetailCell(
                                label = "Reserve Zone",
                                value = selectedTree.locationLabel,
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                DuoButton(
                    onClick = {
                        onSelectTree(null)
                        onManageMaintenance()
                    },
                    containerColor = impactColors.featherGreen,
                    lipColor = impactColors.featherGreenDark,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manage_maintenance_button"),
                ) {
                    Text(
                        text = "MANAGE CARE PLAN",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
        )
    }
}
