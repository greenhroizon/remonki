package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GreenCardTier
import com.example.ui.components.BrushedGoldEmvChip
import com.example.ui.components.CardTopographicFoilOverlay
import com.example.ui.components.DuoCard
import com.example.ui.components.ImpactBackIconButton
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatIndianNumber
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.DeepForestShadow
import com.example.ui.theme.Emerald
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.MonoMdTextStyle
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@Composable
fun GreenForestCardScreen(
    uiState: ImpactForestUiState,
    onBack: () -> Unit,
    onSelectCardTier: (String) -> Unit,
    onViewAllRewards: () -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val activeTier = GreenCardTier.entries.firstOrNull {
        it.title == uiState.profile.cardTierName
    } ?: GreenCardTier.GUARDIAN
    var showQrPassDialog by rememberSaveable { mutableStateOf(false) }

    val cardGradient = when (activeTier) {
        GreenCardTier.STARTER -> listOf(Color(0xFF0C4A6E), Color(0xFF0369A1), Color(0xFF0284C7))
        GreenCardTier.GUARDIAN -> listOf(Color(0xFF0A2417), Color(0xFF12452A), Emerald)
        GreenCardTier.ELITE -> listOf(Color(0xFF1E1B2E), Color(0xFF3A2C5E), Color(0xFF5A438A))
    }
    val cardAccent = when (activeTier) {
        GreenCardTier.STARTER -> Color(0xFFBAE6FD)
        GreenCardTier.GUARDIAN -> impactColors.gold
        GreenCardTier.ELITE -> Color(0xFFFDE68A)
    }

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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ImpactBackIconButton(onClick = onBack)
                    Text(
                        text = "GreenForest Card",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // 2. Hero Metallic Card (Dark jewel popping cleanly off crisp white!)
            item {
                DuoCard(
                    containerColor = DeepForestGreen,
                    borderColor = cardAccent.copy(alpha = 0.65f),
                    lipColor = DeepForestShadow,
                    cornerRadius = 22.dp,
                    lipHeight = 4.dp,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 212.dp)
                            .background(Brush.linearGradient(colors = cardGradient)),
                    ) {
                        CardTopographicFoilOverlay(
                            accentTint = cardAccent,
                            modifier = Modifier.matchParentSize(),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 212.dp)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Forest,
                                        contentDescription = null,
                                        tint = cardAccent,
                                        modifier = Modifier.size(19.dp),
                                    )
                                    Text(
                                        text = "IMPACTFOREST",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite.copy(alpha = 0.92f),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = cardAccent,
                                ) {
                                    Text(
                                        text = activeTier.title.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepForestGreen,
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .testTag("card_tier_badge"),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BrushedGoldEmvChip()
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.65f),
                                    )
                                    Text(
                                        text = "${formatIndianNumber(uiState.profile.forestPoints)} pts",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = cardAccent,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "IF · VD · 8492 · 2026",
                                        style = MonoMdTextStyle,
                                        color = PureWhite.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = uiState.profile.userName.uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                    )
                                }
                                Surface(
                                    onClick = { showQrPassDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = PureWhite.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                                    modifier = Modifier.testTag("card_qr_button"),
                                ) {
                                    Box(modifier = Modifier.padding(7.dp)) {
                                        Icon(
                                            imageVector = Icons.Filled.QrCode2,
                                            contentDescription = "Show QR pass",
                                            tint = PureWhite,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Clean Tier Switcher
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Tiers",
                        subtitle = activeTier.description,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GreenCardTier.entries.forEach { tier ->
                            val isSelected = tier == activeTier
                            DuoCard(
                                onClick = { onSelectCardTier(tier.title) },
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                borderColor = if (isSelected) impactColors.featherGreen else impactColors.cardBorder,
                                lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                                cornerRadius = 15.dp,
                                lipHeight = 3.dp,
                                contentPadding = PaddingValues(11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("card_tier_pill_${tier.name.lowercase()}"),
                            ) {
                                Text(
                                    text = tier.title.replace(" ", "\n"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isSelected) "Active" else tier.requirement,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Minimal Perks List
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Perks",
                        trailingActionLabel = "Forest Shop",
                        onTrailingClick = onViewAllRewards,
                    )
                    DuoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        CleanBenefitRow(
                            icon = Icons.Filled.Savings,
                            tint = impactColors.featherGreenText,
                            title = "${activeTier.cashbackText} Partner Cashback",
                            subtitle = "Credited as Forest Points",
                            status = "Active",
                        )
                        HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                        CleanBenefitRow(
                            icon = Icons.Filled.LocalMall,
                            tint = impactColors.skyBlueText,
                            title = "Eco-Gear Discounts",
                            subtitle = "Up to 25% off partner stores",
                            status = "Unlocked",
                        )
                        HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                        CleanBenefitRow(
                            icon = Icons.Filled.Park,
                            tint = impactColors.goldText,
                            title = "Bonus Tree Credit",
                            subtitle = "1 free sapling per 500 pts",
                            status = "Active",
                        )
                        HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                        CleanBenefitRow(
                            icon = Icons.Filled.Bolt,
                            tint = impactColors.flameText,
                            title = "2× Weekend Boost",
                            subtitle = "Double points on Sat–Sun",
                            status = "Active",
                        )
                        HorizontalDivider(color = impactColors.cardBorder.copy(alpha = 0.7f))
                        CleanBenefitRow(
                            icon = Icons.Filled.WorkspacePremium,
                            tint = impactColors.purpleText,
                            title = "CO₂ Impact Certificate",
                            subtitle = "Quarterly verified badge",
                            status = "Ready",
                            modifier = Modifier.testTag("card_view_all_rewards"),
                            onClick = onViewAllRewards,
                        )
                    }
                }
            }
        }
    }

    if (showQrPassDialog) {
        AlertDialog(
            onDismissRequest = { showQrPassDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = null,
                    tint = impactColors.featherGreenText,
                    modifier = Modifier.size(50.dp),
                )
            },
            title = { Text("Vasu's Member Pass") },
            text = {
                Text(
                    "Member ID: IF-VD-8492-2026\nCardholder: ${uiState.profile.userName}\nTier: ${activeTier.title}\nBalance: ${formatIndianNumber(uiState.profile.forestPoints)} pts",
                )
            },
            confirmButton = {
                TextButton(onClick = { showQrPassDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun CleanBenefitRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    status: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
        )
    }
}
