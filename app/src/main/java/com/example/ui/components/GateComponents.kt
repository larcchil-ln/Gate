package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.GateBackground
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateDarkGreen
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateEmeraldSoft
import com.example.ui.theme.GateOutline
import com.example.ui.theme.GateSurfaceVariant
import com.example.ui.theme.GateTextSecondary
import com.example.ui.theme.GateWarningSoft
import com.example.ui.theme.GateWarningText
import com.example.ui.theme.GateWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper

/**
 * Standard GATE minimalist white card with subtle shadow and crisp hairline border.
 */
@Composable
fun GateCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GateOutline,
    containerColor: Color = GateWhite,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) modifier.clickable { onClick() } else modifier
    Card(
        modifier = cardModifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

fun stageColor(stage: OrderStage): Color = when (stage) {
    OrderStage.SURVEI -> GateTextSecondary
    OrderStage.POTONG -> GateWarningText
    OrderStage.LAS -> GateWarningText
    OrderStage.PASANG -> GateDarkGreen
    OrderStage.SELESAI -> GateDarkGreen
}

fun stageContainerColor(stage: OrderStage): Color = when (stage) {
    OrderStage.SURVEI -> GateSurfaceVariant
    OrderStage.POTONG -> GateWarningSoft
    OrderStage.LAS -> GateWarningSoft
    OrderStage.PASANG -> GateEmeraldSoft
    OrderStage.SELESAI -> GateEmeraldSoft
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
    val stages = OrderStage.entries
    val activeFill = when (currentStage) {
        OrderStage.SURVEI -> GateTextSecondary
        OrderStage.POTONG, OrderStage.LAS -> GateWarningText
        OrderStage.PASANG, OrderStage.SELESAI -> GateEmerald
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
                    .background(if (reached) activeFill else GateOutline)
            )
        }
    }
}

@Composable
fun StagePipelineStepper(currentStage: OrderStage, modifier: Modifier = Modifier) {
    val stages = OrderStage.entries
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { index, stage ->
            val isCompleted = index < currentStage.stepIndex
            val isCurrent = index == currentStage.stepIndex
            val nodeBg = when {
                isCurrent -> GateEmerald
                isCompleted -> GateDarkGreen
                else -> GateSurfaceVariant
            }
            val nodeFg = when {
                isCurrent -> GateCharcoal
                isCompleted -> GateWhite
                else -> GateTextSecondary
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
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
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = nodeFg
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stage.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) GateDarkGreen else GateTextSecondary,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
    modifier: Modifier = Modifier
) {
    GateCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SKETSA UKURAN BENGKEL",
                    style = MaterialTheme.typography.labelMedium,
                    color = GateTextSecondary
                )
                Text(
                    text = FormatUtils.formatDimensionCm(widthCm, heightCm),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = GateDarkGreen
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GateBackground)
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padLeft = 28f
                    val padTop = 24f
                    val padRight = 18f
                    val padBottom = 22f
                    val gateW = (size.width - padLeft - padRight).coerceAtLeast(60f)
                    val gateH = (size.height - padTop - padBottom).coerceAtLeast(40f)

                    // Top dimension line (Lebar)
                    drawLine(
                        color = GateDarkGreen,
                        start = Offset(padLeft, 10f),
                        end = Offset(padLeft + gateW, 10f),
                        strokeWidth = 3f
                    )
                    drawLine(GateDarkGreen, Offset(padLeft, 4f), Offset(padLeft, 16f), strokeWidth = 3f)
                    drawLine(GateDarkGreen, Offset(padLeft + gateW, 4f), Offset(padLeft + gateW, 16f), strokeWidth = 3f)

                    // Left dimension line (Tinggi)
                    drawLine(
                        color = GateDarkGreen,
                        start = Offset(12f, padTop),
                        end = Offset(12f, padTop + gateH),
                        strokeWidth = 3f
                    )
                    drawLine(GateDarkGreen, Offset(6f, padTop), Offset(18f, padTop), strokeWidth = 3f)
                    drawLine(GateDarkGreen, Offset(6f, padTop + gateH), Offset(18f, padTop + gateH), strokeWidth = 3f)

                    // Outer frame
                    drawRect(
                        color = GateCharcoal,
                        topLeft = Offset(padLeft, padTop),
                        size = Size(gateW, gateH),
                        style = Stroke(width = 4.5f)
                    )

                    // Bottom rail
                    drawLine(
                        color = GateCharcoal,
                        start = Offset(padLeft - 8f, padTop + gateH + 4f),
                        end = Offset(padLeft + gateW + 8f, padTop + gateH + 4f),
                        strokeWidth = 6f
                    )

                    // Vertical folding slats + cross lattice
                    val slatCount = 8
                    val stepX = gateW / slatCount
                    for (i in 1 until slatCount) {
                        val x = padLeft + i * stepX
                        drawLine(
                            color = GateCharcoal.copy(alpha = 0.55f),
                            start = Offset(x, padTop),
                            end = Offset(x, padTop + gateH),
                            strokeWidth = 2f
                        )
                    }

                    // Diagonal scissor lattice
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    for (i in 0 until slatCount) {
                        val x1 = padLeft + i * stepX
                        val x2 = x1 + stepX
                        drawLine(
                            color = GateTextSecondary.copy(alpha = 0.65f),
                            start = Offset(x1, padTop + gateH * 0.18f),
                            end = Offset(x2, padTop + gateH * 0.42f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = GateTextSecondary.copy(alpha = 0.65f),
                            start = Offset(x2, padTop + gateH * 0.18f),
                            end = Offset(x1, padTop + gateH * 0.42f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = GateTextSecondary.copy(alpha = 0.65f),
                            start = Offset(x1, padTop + gateH * 0.62f),
                            end = Offset(x2, padTop + gateH * 0.86f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = GateTextSecondary.copy(alpha = 0.65f),
                            start = Offset(x2, padTop + gateH * 0.62f),
                            end = Offset(x1, padTop + gateH * 0.86f),
                            strokeWidth = 2f
                        )
                    }

                    // Center split dashed line if 2-way opening
                    if (openingSide.contains("Tengah", ignoreCase = true)) {
                        val midX = padLeft + gateW / 2f
                        drawLine(
                            color = GateEmerald,
                            start = Offset(midX, padTop - 4f),
                            end = Offset(midX, padTop + gateH + 4f),
                            strokeWidth = 3f,
                            pathEffect = dash
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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
private fun SpecTagChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = GateBackground,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = GateTextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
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
            color = GateSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Photo,
                    contentDescription = contentDescription,
                    tint = GateTextSecondary,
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
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = GateTextSecondary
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
