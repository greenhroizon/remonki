package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ForcePetition
import com.example.data.model.PetitionCategory
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoProgressBar
import com.example.ui.components.ImpactBackIconButton
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatIndianNumber
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ImpactForestUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForceScreen(
    uiState: ImpactForestUiState,
    onBack: () -> Unit,
    onSelectCategory: (PetitionCategory) -> Unit,
    onSignPetition: (ForcePetition, String) -> Unit,
    onCreatePetition: (
        title: String,
        targetDecisionMaker: String,
        summary: String,
        category: PetitionCategory,
        goalCount: Int,
        location: String,
    ) -> Unit,
    onDismissMessage: () -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val context = LocalContext.current
    var activePetitionId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateSheet by rememberSaveable { mutableStateOf(false) }

    val activePetition = uiState.forcePetitions.firstOrNull { it.id == activePetitionId }

    fun sharePetition(petition: ForcePetition) {
        val shareText = buildString {
            append("Sign this environmental petition on ImpactForest Force:\n\n")
            append("${petition.title}\n")
            append("To: ${petition.targetDecisionMaker}\n")
            append("${formatIndianNumber(petition.signatureCount)} of ${formatIndianNumber(petition.goalCount)} signatures collected.\n")
            append("Join ${uiState.profile.userName} and add your voice!")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, petition.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share petition"))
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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. Minimal Top Bar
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
                        Column {
                            Text(
                                text = "Force",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Environmental petitions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${uiState.signedPetitionsCount} Signed",
                            style = MaterialTheme.typography.labelMedium,
                            color = impactColors.featherGreenText,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("force_signed_badge"),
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

            // 2. Clean Movement Summary + Start a Petition CTA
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
                                text = "PEOPLE POWER FOR NATURE",
                                style = MaterialTheme.typography.labelSmall,
                                color = impactColors.flameText,
                            )
                            Text(
                                text = formatIndianNumber(uiState.totalForceSignatures),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Verified voices · +50 pts per signature",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(impactColors.flameSoft)
                                .border(1.5.dp, impactColors.flame.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = "Force campaigns",
                                tint = impactColors.flame,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    DuoButton(
                        onClick = { showCreateSheet = true },
                        containerColor = impactColors.featherGreen,
                        lipColor = impactColors.featherGreenDark,
                        contentColor = PureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_petition_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "START A PETITION",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // 3. Category Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PetitionCategory.entries.forEach { category ->
                        val isSelected = uiState.selectedPetitionCategory == category
                        DuoButton(
                            onClick = { onSelectCategory(category) },
                            containerColor = if (isSelected) impactColors.featherGreen else MaterialTheme.colorScheme.surface,
                            lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                            borderColor = if (isSelected) null else impactColors.cardBorder,
                            contentColor = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                            lipHeight = 3.dp,
                            cornerRadius = 13.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("force_cat_${category.name.lowercase()}"),
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            // 4. Active Campaigns Header
            item {
                SectionHeader(
                    title = "Active Campaigns",
                    subtitle = "${uiState.forcePetitions.size} eco petitions open for signatures",
                )
            }

            // 5. Campaign Cards
            items(uiState.forcePetitions, key = { it.id }) { petition ->
                ForcePetitionCard(
                    petition = petition,
                    onOpenDetail = { activePetitionId = petition.id },
                    onQuickSign = { onSignPetition(petition, "") },
                    onShare = { sharePetition(petition) },
                )
            }

            item {
                Text(
                    text = "Illustrative demo environmental campaigns for community advocacy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (activePetition != null) {
        PetitionDetailSheet(
            petition = activePetition,
            signerName = uiState.profile.userName,
            onDismiss = { activePetitionId = null },
            onSign = { comment ->
                onSignPetition(activePetition, comment)
            },
            onShare = { sharePetition(activePetition) },
        )
    }

    if (showCreateSheet) {
        StartPetitionSheet(
            onDismiss = { showCreateSheet = false },
            onSubmit = { title, target, summary, category, goal, location ->
                onCreatePetition(title, target, summary, category, goal, location)
                showCreateSheet = false
            },
        )
    }
}

@Composable
private fun ForcePetitionCard(
    petition: ForcePetition,
    onOpenDetail: () -> Unit,
    onQuickSign: () -> Unit,
    onShare: () -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val progress = (petition.signatureCount.toFloat() / petition.goalCount.toFloat()).coerceIn(0.04f, 1f)
    val remaining = (petition.goalCount - petition.signatureCount).coerceAtLeast(0)

    DuoCard(
        onClick = onOpenDetail,
        lipHeight = 3.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("petition_card_${petition.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = impactColors.surfaceContainerLow,
                ) {
                    Text(
                        text = petition.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                if (petition.highlightTag != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (petition.isUserCreated) {
                            impactColors.skyBlueSoft
                        } else {
                            impactColors.flameSoft
                        },
                    ) {
                        Text(
                            text = petition.highlightTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (petition.isUserCreated) {
                                impactColors.skyBlueText
                            } else {
                                impactColors.flameText
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (petition.isSigned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Signed",
                        tint = impactColors.featherGreen,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Signed",
                        style = MaterialTheme.typography.labelSmall,
                        color = impactColors.featherGreenText,
                    )
                }
            } else {
                Text(
                    text = "+${petition.rewardPoints} pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = impactColors.goldText,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = petition.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Petition to ${petition.targetDecisionMaker}",
            style = MaterialTheme.typography.bodySmall,
            color = impactColors.skyBlueText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = petition.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(12.dp))

        DuoProgressBar(
            progress = progress,
            fillColor = if (petition.isSigned) impactColors.featherGreen else impactColors.flame,
            height = 9.dp,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${formatIndianNumber(petition.signatureCount)} signed",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (remaining > 0) "${formatIndianNumber(remaining)} to ${formatIndianNumber(petition.goalCount)}" else "Goal reached!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DuoButton(
                onClick = {
                    if (petition.isSigned) onOpenDetail() else onQuickSign()
                },
                containerColor = if (petition.isSigned) MaterialTheme.colorScheme.primaryContainer else impactColors.featherGreen,
                lipColor = if (petition.isSigned) impactColors.cardLip else impactColors.featherGreenDark,
                borderColor = if (petition.isSigned) impactColors.featherGreen else null,
                contentColor = if (petition.isSigned) MaterialTheme.colorScheme.onPrimaryContainer else PureWhite,
                lipHeight = 3.dp,
                cornerRadius = 13.dp,
                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("sign_petition_${petition.id}"),
            ) {
                Icon(
                    imageVector = if (petition.isSigned) Icons.Filled.CheckCircle else Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (petition.isSigned) "SIGNED · VIEW" else "SIGN PETITION",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Surface(
                onClick = onShare,
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, impactColors.cardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .testTag("share_petition_${petition.id}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share petition",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PetitionDetailSheet(
    petition: ForcePetition,
    signerName: String,
    onDismiss: () -> Unit,
    onSign: (String) -> Unit,
    onShare: () -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by rememberSaveable(petition.id) { mutableStateOf(petition.userComment) }
    val progress = (petition.signatureCount.toFloat() / petition.goalCount.toFloat()).coerceIn(0.04f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = petition.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = impactColors.flameText,
                    )
                    Text(
                        text = petition.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = impactColors.surfaceContainerLow,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close petition details",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = impactColors.skyBlueText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = petition.organizer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = petition.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = impactColors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${formatIndianNumber(petition.signatureCount)} signed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Goal: ${formatIndianNumber(petition.goalCount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DuoProgressBar(
                        progress = progress,
                        fillColor = if (petition.isSigned) impactColors.featherGreen else impactColors.flame,
                        height = 10.dp,
                    )
                    Text(
                        text = "Decision-maker: ${petition.targetDecisionMaker}",
                        style = MaterialTheme.typography.bodySmall,
                        color = impactColors.skyBlueText,
                    )
                }
            }

            Text(
                text = petition.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, impactColors.featherGreen),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "WHY THIS MATTERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = impactColors.featherGreenText,
                    )
                    Text(
                        text = petition.impactNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            HorizontalDivider(color = impactColors.cardBorder)

            if (petition.isSigned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = impactColors.featherGreen,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "Signed by $signerName",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (petition.userComment.isNotBlank()) {
                            Text(
                                text = "\"${petition.userComment}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                DuoButton(
                    onClick = onShare,
                    containerColor = impactColors.skyBlue,
                    lipColor = impactColors.skyBlueDark,
                    contentColor = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SHARE WITH FRIENDS",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                Text(
                    text = "Signing as $signerName",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it.take(180) },
                    label = { Text("Add a short reason (optional)") },
                    placeholder = { Text("I'm signing because forests protect our future...") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("petition_comment_input"),
                )
                DuoButton(
                    onClick = { onSign(commentText) },
                    containerColor = impactColors.featherGreen,
                    lipColor = impactColors.featherGreenDark,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_sign_petition_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SIGN PETITION · +${petition.rewardPoints} PTS",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartPetitionSheet(
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        targetDecisionMaker: String,
        summary: String,
        category: PetitionCategory,
        goalCount: Int,
        location: String,
    ) -> Unit,
) {
    val impactColors = LocalImpactColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var summary by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf(PetitionCategory.FORESTS.name) }
    var selectedGoal by rememberSaveable { mutableIntStateOf(5000) }

    val selectedCategory = PetitionCategory.valueOf(selectedCategoryName)
    val goalPresets = listOf(1000, 5000, 10000, 25000)
    val canSubmit = title.trim().length >= 5 && summary.trim().length >= 10

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Start a Petition",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = impactColors.surfaceContainerLow,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(90) },
                label = { Text("Campaign Title") },
                placeholder = { Text("e.g., Save Green Park Old-Growth Trees") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_petition_title"),
            )

            OutlinedTextField(
                value = target,
                onValueChange = { target = it.take(70) },
                label = { Text("Decision-Maker (Target)") },
                placeholder = { Text("e.g., City Municipal Corporation") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it.take(40) },
                label = { Text("City or Region") },
                placeholder = { Text("e.g., Bengaluru, KA") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Cause Category",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PetitionCategory.entries.filter { it != PetitionCategory.ALL }.forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else impactColors.surfaceContainerLow)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) impactColors.featherGreen else impactColors.cardBorder,
                                shape = RoundedCornerShape(11.dp),
                            )
                            .clickable { selectedCategoryName = cat.name }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Text(
                text = "Signature Goal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                goalPresets.forEach { goal ->
                    val isSelected = goal == selectedGoal
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isSelected) impactColors.skyBlue else impactColors.surfaceContainerLow)
                            .clickable { selectedGoal = goal }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${goal / 1000}k",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it.take(320) },
                label = { Text("Why does this campaign matter?") },
                placeholder = { Text("Explain the environmental issue and what action you want...") },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_petition_summary"),
            )

            DuoButton(
                onClick = {
                    onSubmit(title, target, summary, selectedCategory, selectedGoal, location)
                },
                enabled = canSubmit,
                containerColor = impactColors.featherGreen,
                lipColor = impactColors.featherGreenDark,
                contentColor = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_petition_button"),
            ) {
                Text(
                    text = "LAUNCH PETITION · +100 PTS",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
