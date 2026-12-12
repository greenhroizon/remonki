package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StitchImages
import com.example.data.model.TreeRecordEntity
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LocalImpactColors
import com.example.ui.theme.MonoMdTextStyle
import com.example.ui.theme.PureWhite
import kotlin.math.roundToInt

enum class ForestMapLayer(val label: String) {
    TERRAIN("Terrain"),
    SATELLITE("Satellite"),
}

private data class CanopyCluster(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val shade: Int,
)

private val CANOPY_CLUSTERS = listOf(
    CanopyCluster(0.10f, 0.18f, 18f, 0),
    CanopyCluster(0.15f, 0.24f, 14f, 1),
    CanopyCluster(0.08f, 0.30f, 12f, 2),
    CanopyCluster(0.24f, 0.22f, 20f, 1),
    CanopyCluster(0.29f, 0.16f, 15f, 0),
    CanopyCluster(0.32f, 0.28f, 13f, 2),
    CanopyCluster(0.42f, 0.18f, 16f, 0),
    CanopyCluster(0.55f, 0.22f, 22f, 1),
    CanopyCluster(0.61f, 0.17f, 15f, 2),
    CanopyCluster(0.66f, 0.26f, 17f, 0),
    CanopyCluster(0.78f, 0.20f, 21f, 1),
    CanopyCluster(0.84f, 0.28f, 16f, 0),
    CanopyCluster(0.90f, 0.22f, 14f, 2),
    CanopyCluster(0.14f, 0.56f, 19f, 1),
    CanopyCluster(0.20f, 0.64f, 15f, 0),
    CanopyCluster(0.28f, 0.54f, 17f, 2),
    CanopyCluster(0.46f, 0.44f, 20f, 1),
    CanopyCluster(0.52f, 0.50f, 16f, 0),
    CanopyCluster(0.72f, 0.56f, 22f, 2),
    CanopyCluster(0.79f, 0.62f, 17f, 1),
    CanopyCluster(0.86f, 0.52f, 15f, 0),
    CanopyCluster(0.18f, 0.82f, 18f, 0),
    CanopyCluster(0.35f, 0.78f, 21f, 1),
    CanopyCluster(0.43f, 0.84f, 14f, 2),
    CanopyCluster(0.64f, 0.80f, 19f, 1),
    CanopyCluster(0.73f, 0.85f, 15f, 0),
    CanopyCluster(0.88f, 0.78f, 18f, 2),
)

/**
 * Interactive, realistic cartographic + satellite Forest Map with pinch-to-zoom, smooth pan,
 * topographic elevation contours, river/trail geometry, clustered forest canopies,
 * GPS coordinates, dynamic metric scale bar, and live pulsing pin selection.
 */
@Composable
fun RealForestMap(
    trees: List<TreeRecordEntity>,
    selectedTree: TreeRecordEntity?,
    onSelectTree: (TreeRecordEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val impactColors = LocalImpactColors.current
    val density = LocalDensity.current

    var mapLayer by remember { mutableStateOf(ForestMapLayer.TERRAIN) }
    var targetScale by remember { mutableFloatStateOf(1.08f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "map_zoom",
    )

    val pulseTransition = rememberInfiniteTransition(label = "pin_sonar")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_radius",
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_alpha",
    )

    val activeTree = selectedTree ?: trees.firstOrNull()
    val liveLat = 28.4595 - (offsetY / 4200f) + ((activeTree?.pinOffsetYFraction ?: 0.5f) - 0.5f) * 0.14
    val liveLng = 77.0266 - (offsetX / 4200f) + ((activeTree?.pinOffsetXFraction ?: 0.5f) - 0.5f) * 0.18
    val scaleLabel = when {
        scale >= 2.0f -> "100 m"
        scale >= 1.4f -> "250 m"
        else -> "500 m"
    }

    val isDark = impactColors.isDark
    val mapChromeBg = if (isDark) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    } else {
        PureWhite.copy(alpha = 0.94f)
    }
    val mapChromeFg = if (isDark) MaterialTheme.colorScheme.onSurface else DeepForestGreen

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(2.dp, impactColors.cardBorder, RoundedCornerShape(24.dp))
            .background(if (isDark) Color(0xFF182722) else Color(0xFFE7EFE0)),
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Pannable & Zoomable Map Viewport
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (targetScale * zoom).coerceIn(1f, 2.5f)
                        targetScale = nextScale
                        val maxPanX = (widthPx * (nextScale - 1f)) / 2f + widthPx * 0.12f
                        val maxPanY = (heightPx * (nextScale - 1f)) / 2f + heightPx * 0.12f
                        offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                        offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                    }
                },
        ) {
            // Base Layer: Realistic Terrain Cartography OR Real Satellite Imagery
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    },
            ) {
                if (mapLayer == ForestMapLayer.SATELLITE) {
                    HotlinkImage(
                        url = StitchImages.FOREST_MAP_CANOPY,
                        contentDescription = "Satellite forest canopy view",
                        fallbackRes = R.drawable.img_forest_canopy_1796912526067,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    SatelliteParcelOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    CartographicTerrainCanvas(
                        isDark = isDark,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Crisp Geo-Anchored Tree Zone Pins (Scale-stable so labels stay razor sharp!)
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f
            trees.take(7).forEachIndexed { idx, tree ->
                val isSelected = activeTree?.uid == tree.uid
                val rawX = widthPx * tree.pinOffsetXFraction.coerceIn(0.12f, 0.88f)
                val rawY = heightPx * tree.pinOffsetYFraction.coerceIn(0.18f, 0.80f)
                val screenX = centerX + (rawX - centerX) * scale + offsetX
                val screenY = centerY + (rawY - centerY) * scale + offsetY

                if (screenX in -40f..(widthPx + 40f) && screenY in -40f..(heightPx + 40f)) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (screenX - 42.dp.toPx()).roundToInt(),
                                    y = (screenY - 22.dp.toPx()).roundToInt(),
                                )
                            }
                            .testTag("tree_pin_${tree.shortPin}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Pulsing GPS Sonar Ring for Selected Tree
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size((32f * pulseRadius).dp)
                                    .clip(CircleShape)
                                    .background(impactColors.featherGreen.copy(alpha = pulseAlpha)),
                            )
                        }

                        // Realistic Map Pin Pill + Anchor Dot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTree(tree)
                            },
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) DeepForestGreen else PureWhite,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected) impactColors.gold else impactColors.featherGreenDark,
                                ),
                                shadowElevation = if (isSelected) 8.dp else 4.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Park,
                                        contentDescription = null,
                                        tint = if (isSelected) impactColors.gold else impactColors.featherGreenDark,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = tree.shortPin,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) PureWhite else DeepForestGreen,
                                    )
                                }
                            }
                            // Pin pointer dot anchored to ground
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) impactColors.gold else impactColors.featherGreenDark)
                                    .border(1.5.dp, PureWhite, CircleShape),
                            )
                        }
                    }
                }
            }
        }

        // Top-Left Live GPS Telemetry Chip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = mapChromeBg,
            border = BorderStroke(1.dp, impactColors.cardBorder),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(impactColors.featherGreen),
                )
                Text(
                    text = String.format("%.3f° N, %.3f° E", liveLat, liveLng),
                    style = MonoMdTextStyle,
                    color = mapChromeFg,
                )
            }
        }

        // Top-Right Layer Switcher + Compass
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    mapLayer = if (mapLayer == ForestMapLayer.TERRAIN) {
                        ForestMapLayer.SATELLITE
                    } else {
                        ForestMapLayer.TERRAIN
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = mapChromeBg,
                border = BorderStroke(1.dp, impactColors.cardBorder),
                shadowElevation = 3.dp,
                modifier = Modifier.testTag("map_layer_toggle"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = "Switch map layer",
                        tint = mapChromeFg,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (mapLayer == ForestMapLayer.TERRAIN) "Satellite" else "Terrain",
                        style = MaterialTheme.typography.labelSmall,
                        color = mapChromeFg,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = mapChromeBg,
                border = BorderStroke(1.dp, impactColors.cardBorder),
                shadowElevation = 3.dp,
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "North compass",
                        tint = impactColors.flame,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Bottom-Left Authentic Cartographic Metric Scale Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(mapChromeBg)
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = scaleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = mapChromeFg,
            )
            Canvas(modifier = Modifier.width(54.dp).height(6.dp)) {
                val c = mapChromeFg
                val s = 1.5.dp.toPx()
                drawLine(c, Offset(0f, size.height), Offset(size.width, size.height), s)
                drawLine(c, Offset(0f, 0f), Offset(0f, size.height), s)
                drawLine(c, Offset(size.width / 2f, size.height * 0.45f), Offset(size.width / 2f, size.height), s)
                drawLine(c, Offset(size.width, 0f), Offset(size.width, size.height), s)
            }
        }

        // Bottom-Right Tactile Map Controls (+ / - / Recenter)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MapControlButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Zoom in",
                bgColor = mapChromeBg,
                fgColor = mapChromeFg,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    targetScale = (targetScale + 0.35f).coerceAtMost(2.5f)
                },
            )
            MapControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Zoom out",
                bgColor = mapChromeBg,
                fgColor = mapChromeFg,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    targetScale = (targetScale - 0.35f).coerceAtLeast(1f)
                    if (targetScale <= 1.05f) {
                        offsetX = 0f
                        offsetY = 0f
                    }
                },
            )
            MapControlButton(
                icon = Icons.Filled.MyLocation,
                contentDescription = "Recenter forest map",
                bgColor = mapChromeBg,
                fgColor = mapChromeFg,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    targetScale = 1.08f
                    offsetX = 0f
                    offsetY = 0f
                },
            )
        }
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    bgColor: Color,
    fgColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, LocalImpactColors.current.cardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.size(34.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fgColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Rich realistic vector cartography mimicking Apple Maps / Google Maps Terrain:
 * elevation hills, organic woodland reserves, topographic contour lines, winding river + creek,
 * dashed forest ranger trails, subtle lat/lng grid, and shaded multi-tone canopy tree clusters.
 */
@Composable
private fun CartographicTerrainCanvas(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Base valley terrain tone (Sunlit White Mode vs Nocturnal Slate-Pine Dark Mode)
        drawRect(
            brush = Brush.linearGradient(
                0f to if (isDark) Color(0xFF1A2A27) else Color(0xFFEFF4E8),
                0.5f to if (isDark) Color(0xFF162420) else Color(0xFFE5EEDB),
                1f to if (isDark) Color(0xFF121E1B) else Color(0xFFDCE8D0),
            ),
        )

        // 2. Subtle Lat/Lon Graticule Grid
        val gridColor = if (isDark) Color(0xFF5D7F70).copy(alpha = 0.22f) else Color(0xFF9FB594).copy(alpha = 0.22f)
        val gridStroke = 0.75.dp.toPx()
        for (i in 1..5) {
            val gx = w * (i / 6f)
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), gridStroke)
        }
        for (j in 1..4) {
            val gy = h * (j / 5f)
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), gridStroke)
        }

        // 3. Large Organic Woodland Reserve Polygons (Shaded Terrain Relief)
        val westReserve = Path().apply {
            moveTo(-w * 0.05f, h * 0.08f)
            cubicTo(w * 0.25f, h * 0.02f, w * 0.44f, h * 0.14f, w * 0.36f, h * 0.42f)
            cubicTo(w * 0.30f, h * 0.62f, w * 0.18f, h * 0.72f, -w * 0.05f, h * 0.68f)
            close()
        }
        drawPath(westReserve, color = if (isDark) Color(0xFF213A2E) else Color(0xFFCDE3BC))

        val eastReserve = Path().apply {
            moveTo(w * 0.56f, -h * 0.05f)
            cubicTo(w * 0.82f, h * 0.04f, w * 1.05f, h * 0.22f, w * 1.05f, h * 0.58f)
            cubicTo(w * 0.85f, h * 0.68f, w * 0.66f, h * 0.56f, w * 0.58f, h * 0.36f)
            cubicTo(w * 0.50f, h * 0.18f, w * 0.48f, h * 0.04f, w * 0.56f, -h * 0.05f)
            close()
        }
        drawPath(eastReserve, color = if (isDark) Color(0xFF1D3529) else Color(0xFFC4DDB1))

        val southCanopy = Path().apply {
            moveTo(w * 0.22f, h * 0.74f)
            cubicTo(w * 0.45f, h * 0.66f, w * 0.74f, h * 0.72f, w * 0.96f, h * 0.86f)
            lineTo(w * 0.96f, h * 1.08f)
            lineTo(w * 0.12f, h * 1.08f)
            close()
        }
        drawPath(southCanopy, color = if (isDark) Color(0xFF1F382C) else Color(0xFFC9E0B7))

        // 4. Genuine Topographic Elevation Contour Lines
        val contourStroke = Stroke(width = 1.dp.toPx())
        val contourColor = if (isDark) Color(0xFF4D7261).copy(alpha = 0.45f) else Color(0xFF9AB48D).copy(alpha = 0.52f)
        for (i in 1..4) {
            drawOval(
                color = contourColor,
                topLeft = Offset(w * (0.04f + i * 0.03f), h * (0.06f + i * 0.035f)),
                size = androidx.compose.ui.geometry.Size(w * (0.42f - i * 0.06f), h * (0.34f - i * 0.05f)),
                style = contourStroke,
            )
            drawOval(
                color = contourColor,
                topLeft = Offset(w * (0.56f + i * 0.03f), h * (0.10f + i * 0.04f)),
                size = androidx.compose.ui.geometry.Size(w * (0.44f - i * 0.06f), h * (0.40f - i * 0.06f)),
                style = contourStroke,
            )
        }

        // 5. Winding River & Forest Stream
        val riverPath = Path().apply {
            moveTo(w * 0.48f, -h * 0.05f)
            cubicTo(w * 0.44f, h * 0.24f, w * 0.58f, h * 0.40f, w * 0.46f, h * 0.64f)
            cubicTo(w * 0.36f, h * 0.82f, w * 0.52f, h * 0.92f, w * 0.48f, h * 1.06f)
        }
        drawPath(
            path = riverPath,
            color = if (isDark) Color(0xFF1B4B66) else Color(0xFF83C5E5),
            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path = riverPath,
            color = if (isDark) Color(0xFF286C8F) else Color(0xFFAADDF5),
            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val creekPath = Path().apply {
            moveTo(w * 0.02f, h * 0.46f)
            cubicTo(w * 0.20f, h * 0.44f, w * 0.34f, h * 0.56f, w * 0.49f, h * 0.54f)
        }
        drawPath(
            path = creekPath,
            color = if (isDark) Color(0xFF256485) else Color(0xFF9CD4F0),
            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round),
        )

        // 6. Dashed Ranger Footpaths / Access Trails
        val trailPath = Path().apply {
            moveTo(w * 0.08f, h * 0.78f)
            cubicTo(w * 0.26f, h * 0.66f, w * 0.56f, h * 0.64f, w * 0.88f, h * 0.44f)
        }
        drawPath(
            path = trailPath,
            color = if (isDark) Color(0xFF8D8268).copy(alpha = 0.65f) else Color(0xFFCDB98E),
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
            ),
        )

        val northTrail = Path().apply {
            moveTo(w * 0.16f, h * 0.20f)
            cubicTo(w * 0.40f, h * 0.32f, w * 0.65f, h * 0.24f, w * 0.84f, h * 0.22f)
        }
        drawPath(
            path = northTrail,
            color = if (isDark) Color(0xFF7D745C).copy(alpha = 0.6f) else Color(0xFFD5C49E),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 8f)),
            ),
        )

        // 7. Geo-Tagged Planting Zone Boundary Polygons (GIS Parcel Highlights)
        val parcelStroke = Stroke(
            width = 1.6.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
        )
        val parcelFill = if (isDark) Color(0xFF58CC02).copy(alpha = 0.14f) else Color(0xFF58CC02).copy(alpha = 0.12f)
        val parcelEdge = if (isDark) Color(0xFF7BE028).copy(alpha = 0.65f) else Color(0xFF3E8E04).copy(alpha = 0.55f)
        val parcelA = Path().apply {
            moveTo(w * 0.14f, h * 0.22f)
            lineTo(w * 0.34f, h * 0.20f)
            lineTo(w * 0.36f, h * 0.40f)
            lineTo(w * 0.16f, h * 0.38f)
            close()
        }
        drawPath(parcelA, color = parcelFill)
        drawPath(parcelA, color = parcelEdge, style = parcelStroke)

        val parcelB = Path().apply {
            moveTo(w * 0.60f, h * 0.42f)
            lineTo(w * 0.84f, h * 0.40f)
            lineTo(w * 0.86f, h * 0.68f)
            lineTo(w * 0.62f, h * 0.66f)
            close()
        }
        drawPath(parcelB, color = parcelFill)
        drawPath(parcelB, color = parcelEdge, style = parcelStroke)

        // 8. Shaded Realistic Tree Canopy Clusters
        val canopyColors = if (isDark) {
            listOf(Color(0xFF2E5C3E), Color(0xFF254D34), Color(0xFF396E4B))
        } else {
            listOf(Color(0xFF6DA655), Color(0xFF579244), Color(0xFF7CB862))
        }
        val canopyHighlight = if (isDark) Color(0xFF5A9C6B).copy(alpha = 0.35f) else Color(0xFFA5D985).copy(alpha = 0.45f)
        CANOPY_CLUSTERS.forEach { cluster ->
            val cx = w * cluster.x
            val cy = h * cluster.y
            val r = cluster.radiusDp.dp.toPx()
            drawCircle(
                color = Color(0xFF0A160E).copy(alpha = if (isDark) 0.32f else 0.14f),
                radius = r,
                center = Offset(cx + 2.5.dp.toPx(), cy + 3.dp.toPx()),
            )
            drawCircle(
                color = canopyColors[cluster.shade].copy(alpha = if (isDark) 0.78f else 0.62f),
                radius = r,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = canopyHighlight,
                radius = r * 0.55f,
                center = Offset(cx - r * 0.18f, cy - r * 0.18f),
            )
        }
    }
}

/**
 * GIS Parcel outlines and coordinate grid drawn over real aerial satellite canopy imagery.
 */
@Composable
private fun SatelliteParcelOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Subtle dark scrim for pin legibility
        drawRect(color = DeepForestGreen.copy(alpha = 0.22f))

        // Crisp GIS Coordinate Grid
        val gridColor = PureWhite.copy(alpha = 0.14f)
        val gridStroke = 0.8.dp.toPx()
        for (i in 1..5) {
            drawLine(gridColor, Offset(w * (i / 6f), 0f), Offset(w * (i / 6f), h), gridStroke)
        }
        for (j in 1..4) {
            drawLine(gridColor, Offset(0f, h * (j / 5f)), Offset(w, h * (j / 5f)), gridStroke)
        }

        // Translucent GIS Reserve Parcel Boundaries
        val parcelStroke = Stroke(
            width = 1.8.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
        )
        val parcelA = Path().apply {
            moveTo(w * 0.14f, h * 0.22f)
            lineTo(w * 0.36f, h * 0.20f)
            lineTo(w * 0.38f, h * 0.42f)
            lineTo(w * 0.15f, h * 0.40f)
            close()
        }
        drawPath(parcelA, color = Color(0xFF58CC02).copy(alpha = 0.16f))
        drawPath(parcelA, color = Color(0xFFD7FFB8).copy(alpha = 0.85f), style = parcelStroke)

        val parcelB = Path().apply {
            moveTo(w * 0.58f, h * 0.42f)
            lineTo(w * 0.85f, h * 0.40f)
            lineTo(w * 0.87f, h * 0.68f)
            lineTo(w * 0.60f, h * 0.66f)
            close()
        }
        drawPath(parcelB, color = Color(0xFF58CC02).copy(alpha = 0.16f))
        drawPath(parcelB, color = Color(0xFFD7FFB8).copy(alpha = 0.85f), style = parcelStroke)
    }
}
