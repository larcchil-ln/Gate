package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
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
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StageLasColor
import com.example.ui.theme.StagePasangColor
import com.example.ui.theme.StagePotongColor
import com.example.ui.theme.StageSelesaiColor
import com.example.ui.theme.StageSurveiColor
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper

fun stageColor(stage: OrderStage): Color = when (stage) {
    OrderStage.SURVEI -> StageSurveiColor
    OrderStage.POTONG -> StagePotongColor
    OrderStage.LAS -> StageLasColor
    OrderStage.PASANG -> StagePasangColor
    OrderStage.SELESAI -> StageSelesaiColor
}

fun stageIcon(stage: OrderStage): ImageVector = when (stage) {
    OrderStage.SURVEI -> Icons.Filled.Straighten
    OrderStage.POTONG -> Icons.Filled.ContentCut
    OrderStage.LAS -> Icons.Filled.Build
    OrderStage.PASANG -> Icons.Filled.Construction
    OrderStage.SELESAI -> Icons.Filled.CheckCircle
}

@Composable
fun StageBadge(stage: OrderStage, modifier: Modifier = Modifier) {
    val color = stageColor(stage)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = stageIcon(stage),
                contentDescription = stage.label,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stage.shortLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MiniStageProgressBar(currentStage: OrderStage, modifier: Modifier = Modifier) {
    val stages = OrderStage.entries
    val activeColor = stageColor(currentStage)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEach { stage ->
            val reached = stage.stepIndex <= currentStage.stepIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        if (reached) activeColor
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    )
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
            val activeColor = stageColor(stage)
            val nodeColor = when {
                isCurrent -> activeColor
                isCompleted -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent || isCompleted) nodeColor else Color.Transparent
                        )
                        .let {
                            if (!isCurrent && !isCompleted) {
                                it.background(MaterialTheme.colorScheme.surfaceVariant)
                            } else it
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stage.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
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
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SKETSA UKURAN BENGKEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary
                )
                Text(
                    text = FormatUtils.formatDimensionCm(widthCm, heightCm),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(surfaceVariant.copy(alpha = 0.45f))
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
                        color = accent,
                        start = Offset(padLeft, 10f),
                        end = Offset(padLeft + gateW, 10f),
                        strokeWidth = 3f
                    )
                    drawLine(accent, Offset(padLeft, 4f), Offset(padLeft, 16f), strokeWidth = 3f)
                    drawLine(accent, Offset(padLeft + gateW, 4f), Offset(padLeft + gateW, 16f), strokeWidth = 3f)

                    // Left dimension line (Tinggi)
                    drawLine(
                        color = accent,
                        start = Offset(12f, padTop),
                        end = Offset(12f, padTop + gateH),
                        strokeWidth = 3f
                    )
                    drawLine(accent, Offset(6f, padTop), Offset(18f, padTop), strokeWidth = 3f)
                    drawLine(accent, Offset(6f, padTop + gateH), Offset(18f, padTop + gateH), strokeWidth = 3f)

                    // Outer frame
                    drawRect(
                        color = primary,
                        topLeft = Offset(padLeft, padTop),
                        size = Size(gateW, gateH),
                        style = Stroke(width = 5f)
                    )

                    // Bottom rail
                    drawLine(
                        color = primary,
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
                            color = primary.copy(alpha = 0.7f),
                            start = Offset(x, padTop),
                            end = Offset(x, padTop + gateH),
                            strokeWidth = 2.5f
                        )
                    }

                    // Diagonal scissor lattice (top & bottom bands)
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    for (i in 0 until slatCount) {
                        val x1 = padLeft + i * stepX
                        val x2 = x1 + stepX
                        drawLine(
                            color = accent.copy(alpha = 0.75f),
                            start = Offset(x1, padTop + gateH * 0.18f),
                            end = Offset(x2, padTop + gateH * 0.42f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = accent.copy(alpha = 0.75f),
                            start = Offset(x2, padTop + gateH * 0.18f),
                            end = Offset(x1, padTop + gateH * 0.42f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = accent.copy(alpha = 0.75f),
                            start = Offset(x1, padTop + gateH * 0.62f),
                            end = Offset(x2, padTop + gateH * 0.86f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = accent.copy(alpha = 0.75f),
                            start = Offset(x2, padTop + gateH * 0.62f),
                            end = Offset(x1, padTop + gateH * 0.86f),
                            strokeWidth = 2f
                        )
                    }

                    // Center split dashed line if 2-way opening
                    if (openingSide.contains("Tengah", ignoreCase = true)) {
                        val midX = padLeft + gateW / 2f
                        drawLine(
                            color = Color(0xFF0F766E),
                            start = Offset(midX, padTop - 4f),
                            end = Offset(midX, padTop + gateH + 4f),
                            strokeWidth = 3f,
                            pathEffect = dash
                        )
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
private fun SpecTagChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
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
                .clip(RoundedCornerShape(10.dp))
                .let { if (onClick != null) it.clickable { onClick() } else it }
        )
    } else {
        Surface(
            modifier = modifier.clip(RoundedCornerShape(10.dp)),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Photo,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
            color = Color.Black.copy(alpha = 0.92f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup foto",
                            tint = Color.White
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
                .height(170.dp)
                .clip(MaterialTheme.shapes.large)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onSecondary) {
                Text(secondaryLabel)
            }
        }
    }
}
