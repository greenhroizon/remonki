package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.RewardCategory
import com.example.data.model.RewardOffer
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.HotlinkImage
import com.example.ui.components.ImpactBackIconButton
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.formatIndianNumber
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@Composable
fun RewardsMarketplaceScreen(
    uiState: ImpactForestUiState,
    onBack: () -> Unit,
    onSelectCategory: (RewardCategory) -> Unit,
    onRedeemOffer: (RewardOffer) -> Unit,
    onOpenGreenForestCard: () -> Unit,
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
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
                            text = "Forest Shop",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("rewards_points_badge"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = impactColors.skyBlue,
                            modifier = Modifier.size(19.dp),
                        )
                        Text(
                            text = formatIndianNumber(uiState.profile.forestPoints),
                            style = MaterialTheme.typography.titleMedium,
                            color = impactColors.skyBlueText,
                        )
                    }
                }
            }

            // Status Feedback Banner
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
                                        contentDescription = "Dismiss notification",
                                        tint = impactColors.onAccentContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Compact 2x Quest Progress Card
            item {
                DuoCard(
                    contentPadding = PaddingValues(15.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "2× Points December Quest",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${uiState.monthlyGoalProgressPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = impactColors.goldText,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    DuoProgressBar(
                        progress = uiState.monthlyGoalProgressPercent / 100f,
                        fillColor = impactColors.gold,
                        height = 9.dp,
                    )
                }
            }

            // 3. Clean Category Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RewardCategory.entries.forEach { category ->
                        val isSelected = uiState.selectedRewardCategory == category
                        DuoButton(
                            onClick = { onSelectCategory(category) },
                            containerColor = if (isSelected) impactColors.featherGreen else MaterialTheme.colorScheme.surface,
                            lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                            borderColor = if (isSelected) null else impactColors.cardBorder,
                            contentColor = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                            lipHeight = 3.dp,
                            cornerRadius = 13.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("reward_cat_${category.name.lowercase()}"),
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            // 4. Clean 2-Column Offers Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.rewardOffers.chunked(2).forEach { rowOffers ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowOffers.forEach { offer ->
                                val isRedeemed = uiState.redeemedOfferIds.contains(offer.id)
                                MinimalRewardCard(
                                    offer = offer,
                                    isRedeemed = isRedeemed,
                                    onRedeem = { onRedeemOffer(offer) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowOffers.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 5. GreenForest Card Perk Row
            item {
                DuoCard(
                    onClick = onOpenGreenForestCard,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rewards_card_perk_strip"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CreditCard,
                                contentDescription = null,
                                tint = impactColors.featherGreenText,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "GreenForest Card Perks",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Extra 10% cashback · ${uiState.profile.cardTierName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Illustrative demo partner rewards.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MinimalRewardCard(
    offer: RewardOffer,
    isRedeemed: Boolean,
    onRedeem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val impactColors = LocalImpactColors.current

    DuoCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp),
        ) {
            HotlinkImage(
                url = offer.imageUrl,
                contentDescription = offer.title,
                fallbackRes = R.drawable.img_duo_forest_banner,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.5f to Color.Transparent,
                            1.0f to DeepForestGreen.copy(alpha = 0.6f),
                        ),
                    ),
            )
            Text(
                text = offer.tag,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 9.dp, vertical = 6.dp),
            )
        }

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = offer.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            DuoButton(
                onClick = onRedeem,
                enabled = !isRedeemed,
                containerColor = if (isRedeemed) impactColors.surfaceContainerLow else impactColors.featherGreen,
                lipColor = if (isRedeemed) impactColors.cardLip else impactColors.featherGreenDark,
                contentColor = if (isRedeemed) MaterialTheme.colorScheme.onSurfaceVariant else PureWhite,
                lipHeight = 3.dp,
                cornerRadius = 11.dp,
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("redeem_${offer.id}"),
            ) {
                Text(
                    text = if (isRedeemed) "UNLOCKED" else "${offer.pointsCost} PTS",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
