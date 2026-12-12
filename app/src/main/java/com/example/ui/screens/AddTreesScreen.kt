package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.TreeSpeciesChoice
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.ImpactBackIconButton
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatIndianNumber
import com.example.ui.components.formatRupees
import com.example.ui.navigation.ImpactRoutes
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.MonoMdTextStyle
import com.example.ui.theme.PureWhite

private val PRESET_QUANTITIES = listOf(1, 5, 10, 20, 50, 100)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTreesScreen(
    onBack: () -> Unit,
    onConfirmPlanting: (quantity: Int, species: TreeSpeciesChoice, targetRoute: String) -> Unit,
) {
    val impactColors = LocalImpactColors.current
    var quantityText by rememberSaveable { mutableStateOf("40") }
    var selectedSpeciesName by rememberSaveable { mutableStateOf(TreeSpeciesChoice.NEEM.name) }
    var showCheckoutSheet by rememberSaveable { mutableStateOf(false) }

    val selectedSpecies = TreeSpeciesChoice.valueOf(selectedSpeciesName)
    val quantity = (quantityText.toIntOrNull() ?: 1).coerceIn(1, 10000)
    val totalAmount = quantity * 25
    val maintenanceGroups = (quantity + 19) / 20
    val co2Kg = quantity * selectedSpecies.co2PerYearKg
    val pointsEarned = quantity * 20

    fun setQty(newQty: Int) {
        quantityText = newQty.coerceIn(1, 10000).toString()
    }

    ResponsiveScreenContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Minimal White Header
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
                        text = "Plant Trees",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "₹25 / tree",
                        style = MaterialTheme.typography.labelMedium,
                        color = impactColors.featherGreenText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            // Species Picker (Authentic Duolingo Light-Selected Pill Style)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Native Species",
                    subtitle = "Geo-tagged sapling matched to Indian reserve",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TreeSpeciesChoice.entries.forEach { species ->
                        val isSelected = species == selectedSpecies
                        DuoCard(
                            onClick = { selectedSpeciesName = species.name },
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            borderColor = if (isSelected) impactColors.featherGreen else impactColors.cardBorder,
                            lipColor = if (isSelected) impactColors.featherGreenDark else impactColors.cardLip,
                            cornerRadius = 16.dp,
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .width(132.dp)
                                .testTag("species_${species.name.lowercase()}"),
                        ) {
                            Text(
                                text = species.commonName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) impactColors.featherGreenText else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = species.regionTag,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Clean Quantity Counter + Presets
            DuoCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DuoButton(
                        onClick = { setQty(quantity - 1) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        lipColor = impactColors.cardLip,
                        borderColor = impactColors.cardBorder,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        lipHeight = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("qty_minus_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease quantity",
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BasicTextField(
                            value = quantityText,
                            onValueChange = { raw ->
                                quantityText = raw.filter { it.isDigit() }.take(5)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.displayLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            cursorBrush = SolidColor(impactColors.featherGreen),
                            modifier = Modifier
                                .width(120.dp)
                                .testTag("tree_qty_input"),
                        )
                        Text(
                            text = "${selectedSpecies.commonName} ${if (quantity == 1) "sapling" else "saplings"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    DuoButton(
                        onClick = { setQty(quantity + 1) },
                        containerColor = impactColors.featherGreen,
                        lipColor = impactColors.featherGreenDark,
                        contentColor = PureWhite,
                        lipHeight = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("qty_plus_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase quantity",
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRESET_QUANTITIES.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { preset ->
                                val isSelected = quantity == preset
                                DuoButton(
                                    onClick = { setQty(preset) },
                                    containerColor = if (isSelected) impactColors.skyBlue else MaterialTheme.colorScheme.surface,
                                    lipColor = if (isSelected) impactColors.skyBlueDark else impactColors.cardLip,
                                    borderColor = if (isSelected) null else impactColors.cardBorder,
                                    contentColor = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                    lipHeight = 3.dp,
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(vertical = 9.dp, horizontal = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("preset_$preset"),
                                ) {
                                    Text(
                                        text = "$preset",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Minimal Sponsorship Summary
            DuoCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp),
            ) {
                ReceiptRow("Calculation", "${formatIndianNumber(quantity)} × ₹25", mono = true)
                ReceiptRow("Care groups", "$maintenanceGroups (20/group)")
                ReceiptRow("CO₂ offset", "~${formatIndianNumber(co2Kg)} kg/yr", valueColor = impactColors.featherGreenText)
                ReceiptRow("Points earned", "+${formatIndianNumber(pointsEarned)} pts", valueColor = impactColors.goldText)

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = impactColors.cardBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = formatRupees(totalAmount),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DuoButton(
                    onClick = { showCheckoutSheet = true },
                    containerColor = impactColors.featherGreen,
                    lipColor = impactColors.featherGreenDark,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_trees_continue_button"),
                ) {
                    Text(
                        text = "PLANT ${formatIndianNumber(quantity)} ${if (quantity == 1) "TREE" else "TREES"} · ${formatRupees(totalAmount)}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "Demo checkout · Instant streak +1",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showCheckoutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = impactColors.featherGreen,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Confirm planting",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        onClick = { showCheckoutSheet = false },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp),
                        shape = CircleShape,
                        color = impactColors.surfaceContainerLow,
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

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.5.dp, impactColors.featherGreen),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = impactColors.goldText,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "${formatIndianNumber(quantity)} ${selectedSpecies.commonName} trees (${formatRupees(totalAmount)}) earns +${formatIndianNumber(pointsEarned)} Forest Points.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DuoButton(
                        onClick = {
                            showCheckoutSheet = false
                            onConfirmPlanting(quantity, selectedSpecies, ImpactRoutes.MAINTENANCE_PLANS)
                        },
                        containerColor = impactColors.featherGreen,
                        lipColor = impactColors.featherGreenDark,
                        contentColor = PureWhite,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_set_maintenance_button"),
                    ) {
                        Text(
                            text = "SET CARE",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    DuoButton(
                        onClick = {
                            showCheckoutSheet = false
                            onConfirmPlanting(quantity, selectedSpecies, ImpactRoutes.MY_FOREST)
                        },
                        containerColor = impactColors.skyBlue,
                        lipColor = impactColors.skyBlueDark,
                        contentColor = PureWhite,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_view_forest_button"),
                    ) {
                        Text(
                            text = "VIEW MAP",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    mono: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (mono) MonoMdTextStyle else MaterialTheme.typography.titleMedium,
            color = valueColor,
        )
    }
}
