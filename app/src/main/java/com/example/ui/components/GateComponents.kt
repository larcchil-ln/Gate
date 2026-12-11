package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.OrderStage
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestBright
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper
import kotlin.math.roundToInt

/**
 * Standard GATE minimalist card with soft shadow, rounded corners, and crisp hairline border.
 */
@Composable
fun GateCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = GateThemeColors.current
    val shape = RoundedCornerShape(20.dp)
    val resolvedContainer = containerColor ?: colors.surface
    // Garis tepi sangat tipis & lembut supaya kartu terlihat bersih dan profesional.
    val resolvedBorder = borderColor ?: colors.outline.copy(alpha = if (colors.isOledDark) 0.55f else 0.35f)
    val shadowModifier = if (colors.isOledDark) {
        modifier
    } else {
        modifier.shadow(
            elevation = 6.dp,
            shape = shape,
            ambientColor = GateForestDark.copy(alpha = 0.08f),
            spotColor = GateForestDark.copy(alpha = 0.12f)
        )
    }
    val cardColors = CardDefaults.cardColors(containerColor = resolvedContainer)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    val cardBorder = BorderStroke(1.dp, resolvedBorder)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = shadowModifier,
            shape = shape,
            colors = cardColors,
            elevation = cardElevation,
            border = cardBorder
        ) {
            Column(content = content)
        }
    } else {
        Card(
            modifier = shadowModifier,
            shape = shape,
            colors = cardColors,
            elevation = cardElevation,
            border = cardBorder
        ) {
            Column(content = content)
        }
    }
}

/**
 * Rich Forest-Emerald gradient card for balance, payroll, and project summaries.
 */
@Composable
fun GateEmeraldGradientCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = GateThemeColors.current
    val shape = MaterialTheme.shapes.large
    val brush = if (colors.isOledDark) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF0A3A26), Color(0xFF062317), Color(0xFF0B2E20)),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(GateForestBright, GateForestMid, GateForestDark),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (colors.isOledDark) 0.dp else 10.dp,
                shape = shape,
                ambientColor = GateForestMid.copy(alpha = 0.35f),
                spotColor = GateForestDark.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(brush)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        // Subtle radial glow inside top-right corner
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(GateEmerald.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(720f, 40f),
                        radius = 480f
                    )
                )
        )
        Surface(
            color = Color.Transparent,
            shape = shape,
            border = BorderStroke(1.dp, GateWhite.copy(alpha = if (colors.isOledDark) 0.14f else 0.18f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

/**
 * Unified top emerald header bar matching the reference design across Order, Stok, Upah, Keuangan, and Detail.
 */
@Composable
fun GateEmeraldTopHeader(
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val colors = GateThemeColors.current
    val headerBrush = Brush.linearGradient(
        colors = listOf(colors.headerStart, colors.headerEnd),
        start = Offset(0f, 0f),
        end = Offset(900f, 400f)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (navigationIcon != null) 8.dp else 18.dp,
                    end = 14.dp,
                    top = 10.dp,
                    bottom = if (bottomContent != null) 14.dp else 14.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (navigationIcon != null) {
                        navigationIcon()
                        Spacer(Modifier.width(4.dp))
                    } else {
                        Surface(
                            color = GateWhite.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.16f))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_splash_logo),
                                contentDescription = "Logo GATE",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .padding(5.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = GateWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!badgeText.isNullOrBlank()) {
                                Surface(
                                    color = GateEmerald.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, GateEmerald.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = GateEmerald,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = GateWhite.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    content = actions
                )
            }
            if (bottomContent != null) {
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier.padding(start = if (navigationIcon != null) 10.dp else 0.dp),
                    content = bottomContent
                )
            }
        }
    }
}

/**
 * Reusable pill-shaped segmented tab button matching the reference capsule tabs.
 */
@Composable
fun GatePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    val bg = if (selected) colors.accentGreen else colors.surface
    val fg = if (selected) GateWhite else colors.textSecondary
    val border = if (selected) colors.accentGreen else colors.outline
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/**
 * Clean, human-friendly screen header with status bar awareness for top-level modules.
 */
@Composable
fun GateScreenHeader(
    title: String,
    subtitle: String,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.size(10.dp))
            Surface(
                color = colors.emeraldSoft,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.emeraldBorder)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.accentGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun stageColor(stage: OrderStage): Color {
    val colors = GateThemeColors.current
    return when (stage) {
        OrderStage.SURVEI -> colors.textSecondary
        OrderStage.POTONG -> colors.warningText
        OrderStage.LAS -> colors.warningText
        OrderStage.PASANG -> colors.accentGreen
        OrderStage.SELESAI -> colors.accentGreen
    }
}

@Composable
fun stageContainerColor(stage: OrderStage): Color {
    val colors = GateThemeColors.current
    return when (stage) {
        OrderStage.SURVEI -> colors.surfaceVariant
        OrderStage.POTONG -> colors.warningSoft
        OrderStage.LAS -> colors.warningSoft
        OrderStage.PASANG -> colors.emeraldSoft
        OrderStage.SELESAI -> colors.emeraldSoft
    }
}

fun stageIcon(stage: OrderStage): ImageVector = when (stage) {
    OrderStage.SURVEI -> Icons.Rounded.Straighten
    OrderStage.POTONG -> Icons.Rounded.ContentCut
    OrderStage.LAS -> Icons.Rounded.Build
    OrderStage.PASANG -> Icons.Rounded.Construction
    OrderStage.SELESAI -> Icons.Rounded.CheckCircle
}

@Composable
fun StageBadge(stage: OrderStage, modifier: Modifier = Modifier) {
    val fg = stageColor(stage)
    val bg = stageContainerColor(stage)
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = stageIcon(stage),
                contentDescription = stage.label,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stage.shortLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MiniStageProgressBar(currentStage: OrderStage, modifier: Modifier = Modifier) {
    val colors = GateThemeColors.current
    val stages = OrderStage.entries
    val activeFill = when (currentStage) {
        OrderStage.SURVEI -> colors.textSecondary
        OrderStage.POTONG, OrderStage.LAS -> colors.warningText
        OrderStage.PASANG, OrderStage.SELESAI -> colors.emerald
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEach { stage ->
            val reached = stage.stepIndex <= currentStage.stepIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (reached) activeFill else colors.outline)
            )
        }
    }
}

@Composable
fun StagePipelineStepper(currentStage: OrderStage, modifier: Modifier = Modifier) {
    val colors = GateThemeColors.current
    val stages = OrderStage.entries
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, stage ->
                val isCompleted = index < currentStage.stepIndex
                val isCurrent = index == currentStage.stepIndex
                val nodeBg = when {
                    isCurrent -> colors.emerald
                    isCompleted -> colors.accentGreen
                    else -> colors.surfaceVariant
                }
                val nodeFg = when {
                    isCurrent -> GateCharcoal
                    isCompleted -> if (colors.isOledDark) GateCharcoal else GateWhite
                    else -> colors.textSecondary
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(
                                        when {
                                            index == 0 -> Color.Transparent
                                            index <= currentStage.stepIndex -> colors.accentGreen
                                            else -> colors.outline
                                        }
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(
                                        when {
                                            index == stages.lastIndex -> Color.Transparent
                                            index < currentStage.stepIndex -> colors.accentGreen
                                            else -> colors.outline
                                        }
                                    )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(nodeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = nodeFg,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = nodeFg
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stage.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent) colors.accentGreen else colors.textSecondary,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GateBlueprintDiagram(
    widthCm: Double,
    heightCm: Double,
    gateModel: String,
    openingSide: String,
    railType: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    var isFolded by remember { mutableStateOf(false) }

    val safeW = if (widthCm > 0.0) widthCm else 300.0
    val safeH = if (heightCm > 0.0) heightCm else 240.0
    val targetRatio = (safeW / safeH).toFloat().coerceIn(0.8f, 2.4f)

    val animatedRatio by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "blueprint_aspect_ratio"
    )
    val foldProgress by animateFloatAsState(
        targetValue = if (isFolded) 0.72f else 0f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "blueprint_fold_progress"
    )

    val slatCount = remember(safeW) {
        (safeW / 38.0).roundToInt().coerceIn(5, 16)
    }
    val isHangingRail = railType.contains("Gantung", ignoreCase = true)
    val isRecessedRail = railType.contains("Tanam", ignoreCase = true)
    val isHarmonikas = gateModel.contains("Harmonik", ignoreCase = true)
    val isHeavy = gateModel.contains("Heavy", ignoreCase = true) || gateModel.contains("1.2", ignoreCase = true)

    val widthLabel = if (widthCm > 0.0) "L: ${FormatUtils.formatQuantity(widthCm)} cm" else "L: - cm"
    val heightLabel = if (heightCm > 0.0) "T: ${FormatUtils.formatQuantity(heightCm)} cm" else "T: - cm"

    GateCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(if (compact) 12.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sketsa Ukuran Bengkel",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (isFolded) "Simulasi pintu terlipat ($openingSide)" else "$slatCount daun • Proporsi realtime",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { isFolded = !isFolded },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.emeraldSoft,
                        contentColor = colors.accentGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isFolded) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isFolded) "Tutup" else "Simulasi",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 142.dp else 188.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.background)
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle CAD dot matrix background
                    val gridStep = 22f
                    var gx = 10f
                    while (gx < size.width) {
                        var gy = 10f
                        while (gy < size.height) {
                            drawCircle(
                                color = colors.outline.copy(alpha = 0.55f),
                                radius = 1.4f,
                                center = Offset(gx, gy)
                            )
                            gy += gridStep
                        }
                        gx += gridStep
                    }

                    val padLeft = 46f
                    val padTop = 26f
                    val padRight = 18f
                    val padBottom = 22f
                    val availW = (size.width - padLeft - padRight).coerceAtLeast(80f)
                    val availH = (size.height - padTop - padBottom).coerceAtLeast(50f)

                    var gateW = availW
                    var gateH = gateW / animatedRatio
                    if (gateH > availH) {
                        gateH = availH
                        gateW = (gateH * animatedRatio).coerceAtMost(availW)
                    }
                    val startX = padLeft + (availW - gateW) / 2f
                    val startY = padTop + (availH - gateH) / 2f

                    // Top dimension line (Lebar)
                    drawLine(
                        color = colors.accentGreen,
                        start = Offset(startX, startY - 12f),
                        end = Offset(startX + gateW, startY - 12f),
                        strokeWidth = 2.6f
                    )
                    drawLine(colors.accentGreen, Offset(startX, startY - 17f), Offset(startX, startY - 7f), strokeWidth = 2.6f)
                    drawLine(colors.accentGreen, Offset(startX + gateW, startY - 17f), Offset(startX + gateW, startY - 7f), strokeWidth = 2.6f)

                    // Left dimension line (Tinggi)
                    drawLine(
                        color = colors.accentGreen,
                        start = Offset(startX - 14f, startY),
                        end = Offset(startX - 14f, startY + gateH),
                        strokeWidth = 2.6f
                    )
                    drawLine(colors.accentGreen, Offset(startX - 19f, startY), Offset(startX - 9f, startY), strokeWidth = 2.6f)
                    drawLine(colors.accentGreen, Offset(startX - 19f, startY + gateH), Offset(startX - 9f, startY + gateH), strokeWidth = 2.6f)

                    val dimPaint = android.graphics.Paint().apply {
                        color = colors.accentGreen.toArgb()
                        textSize = if (compact) 22f else 24f
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        widthLabel,
                        startX + gateW / 2f,
                        (startY - 16f).coerceAtLeast(16f),
                        dimPaint
                    )
                    drawContext.canvas.nativeCanvas.save()
                    drawContext.canvas.nativeCanvas.rotate(-90f, startX - 22f, startY + gateH / 2f)
                    drawContext.canvas.nativeCanvas.drawText(
                        heightLabel,
                        startX - 22f,
                        startY + gateH / 2f + 6f,
                        dimPaint
                    )
                    drawContext.canvas.nativeCanvas.restore()

                    val frameStroke = if (isHeavy) 5.5f else 4f
                    drawRect(
                        color = colors.blueprintLine.copy(alpha = 0.85f),
                        topLeft = Offset(startX, startY),
                        size = Size(gateW, gateH),
                        style = Stroke(width = frameStroke)
                    )
                    if (isHeavy) {
                        drawRect(
                            color = colors.blueprintLine.copy(alpha = 0.35f),
                            topLeft = Offset(startX + 4f, startY + 4f),
                            size = Size((gateW - 8f).coerceAtLeast(10f), (gateH - 8f).coerceAtLeast(10f)),
                            style = Stroke(width = 1.8f)
                        )
                    }

                    if (isHangingRail) {
                        drawLine(
                            color = colors.emerald,
                            start = Offset(startX - 10f, startY - 3f),
                            end = Offset(startX + gateW + 10f, startY - 3f),
                            strokeWidth = 6.5f
                        )
                    } else if (isRecessedRail) {
                        drawLine(
                            color = colors.blueprintLine,
                            start = Offset(startX - 8f, startY + gateH + 4f),
                            end = Offset(startX + gateW + 8f, startY + gateH + 4f),
                            strokeWidth = 3.5f
                        )
                        drawLine(
                            color = colors.accentGreen,
                            start = Offset(startX - 8f, startY + gateH + 9f),
                            end = Offset(startX + gateW + 8f, startY + gateH + 9f),
                            strokeWidth = 2.5f
                        )
                    } else {
                        drawLine(
                            color = colors.blueprintLine,
                            start = Offset(startX - 8f, startY + gateH + 4f),
                            end = Offset(startX + gateW + 8f, startY + gateH + 4f),
                            strokeWidth = 6f
                        )
                    }

                    fun drawWing(wingLeft: Float, fullWidth: Float, slats: Int, anchorLeft: Boolean) {
                        val currentW = (fullWidth * (1f - foldProgress)).coerceAtLeast(fullWidth * 0.22f)
                        val wingStart = if (anchorLeft) wingLeft else (wingLeft + fullWidth - currentW)
                        val stepX = currentW / slats.coerceAtLeast(1)

                        drawRect(
                            color = colors.emerald.copy(alpha = 0.08f),
                            topLeft = Offset(wingStart, startY),
                            size = Size(currentW, gateH)
                        )

                        for (i in 0..slats) {
                            val x = wingStart + i * stepX
                            drawLine(
                                color = colors.blueprintLine.copy(alpha = 0.65f),
                                start = Offset(x, startY),
                                end = Offset(x, startY + gateH),
                                strokeWidth = if (i == 0 || i == slats) 3.2f else 2f
                            )
                            if (isHangingRail && i < slats) {
                                drawCircle(
                                    color = colors.emerald,
                                    radius = 3.2f,
                                    center = Offset(x + stepX / 2f, startY - 3f)
                                )
                            }
                        }

                        val rows = if (isHarmonikas) listOf(0.15f to 0.37f, 0.41f to 0.63f, 0.67f to 0.89f)
                        else listOf(0.18f to 0.42f, 0.60f to 0.84f)

                        for (i in 0 until slats) {
                            val x1 = wingStart + i * stepX
                            val x2 = x1 + stepX
                            rows.forEach { (rTop, rBot) ->
                                drawLine(
                                    color = colors.textSecondary.copy(alpha = 0.72f),
                                    start = Offset(x1, startY + gateH * rTop),
                                    end = Offset(x2, startY + gateH * rBot),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = colors.textSecondary.copy(alpha = 0.72f),
                                    start = Offset(x2, startY + gateH * rTop),
                                    end = Offset(x1, startY + gateH * rBot),
                                    strokeWidth = 2f
                                )
                            }
                        }
                    }

                    val dash = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), 0f)
                    when {
                        openingSide.contains("Tengah", ignoreCase = true) -> {
                            val halfSlats = (slatCount / 2).coerceAtLeast(3)
                            val halfW = gateW / 2f
                            drawWing(startX, halfW, halfSlats, anchorLeft = true)
                            drawWing(startX + halfW, halfW, halfSlats, anchorLeft = false)
                            val midX = startX + halfW
                            drawLine(
                                color = colors.emerald,
                                start = Offset(midX, startY - 4f),
                                end = Offset(midX, startY + gateH + 4f),
                                strokeWidth = 2.5f,
                                pathEffect = dash
                            )
                        }
                        openingSide.contains("Kanan", ignoreCase = true) -> {
                            drawWing(startX, gateW, slatCount, anchorLeft = false)
                        }
                        else -> {
                            drawWing(startX, gateW, slatCount, anchorLeft = true)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecTagChip(label = "Model", value = gateModel, modifier = Modifier.weight(1f))
                SpecTagChip(label = "Rel", value = railType, modifier = Modifier.weight(1f))
                SpecTagChip(label = "Bukaan", value = openingSide, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MultiPhotoGalleryRow(
    photos: List<String>,
    contentDescriptionPrefix: String,
    onPhotoClick: (index: Int, base64: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (photos.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        photos.forEachIndexed { idx, b64 ->
            Box(modifier = Modifier.size(if (photos.size == 1) 180.dp else 140.dp, 130.dp)) {
                Base64PhotoThumbnail(
                    base64 = b64,
                    contentDescription = "$contentDescriptionPrefix ${idx + 1}",
                    modifier = Modifier.fillMaxSize(),
                    onClick = { onPhotoClick(idx, b64) }
                )
                if (photos.size > 1) {
                    Surface(
                        color = GateCharcoal.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "Foto ${idx + 1}/${photos.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GateWhite,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTagChip(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = GateThemeColors.current
    Surface(
        modifier = modifier,
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun Base64PhotoThumbnail(
    base64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = GateThemeColors.current
    val bitmap = remember(base64) { PhotoEncodingHelper.decodeBase64ToImageBitmap(base64) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .let { if (onClick != null) it.clickable { onClick() } else it }
        )
    } else {
        Surface(
            modifier = modifier.clip(RoundedCornerShape(12.dp)),
            color = colors.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Photo,
                    contentDescription = contentDescription,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    base64: String,
    title: String,
    onDismiss: () -> Unit
) {
    val bitmap = remember(base64) { PhotoEncodingHelper.decodeBase64ToImageBitmap(base64) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = GateCharcoal
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GateWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup foto",
                            tint = GateWhite
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyWorkshopState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_blueprint),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(MaterialTheme.shapes.large)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = colors.textSecondary
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionLabel)
            }
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSecondary,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(secondaryLabel)
            }
        }
    }
}
