package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OrderStage
import com.example.model.WorkOrder
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GateCard
import com.example.ui.components.MiniStageProgressBar
import com.example.ui.components.StageBadge
import com.example.ui.theme.GateBackground
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateDanger
import com.example.ui.theme.GateDangerSoft
import com.example.ui.theme.GateDangerText
import com.example.ui.theme.GateDarkGreen
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateEmeraldSoft
import com.example.ui.theme.GateSurfaceVariant
import com.example.ui.theme.GateTextPrimary
import com.example.ui.theme.GateTextSecondary
import com.example.ui.theme.GateWarningSoft
import com.example.ui.theme.GateWarningText
import com.example.ui.theme.GateWhite
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.FormatUtils
import com.example.viewmodel.GateWorkspaceData

@Composable
fun DashboardScreen(
    data: GateWorkspaceData,
    isMutating: Boolean,
    onOpenOrderDetail: (String) -> Unit,
    onQuickUpdateProgress: (WorkOrder) -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToPayroll: () -> Unit,
    onCreateOrderClick: () -> Unit,
    onSeedSampleData: () -> Unit
) {
    val activeOrders = data.activeOrders
    val featuredOrder = activeOrders.firstOrNull()
    val latestReport = data.progressReports.firstOrNull()
    val lowStock = data.lowStockMaterials
    val totalActiveKasbon = data.workerPayrollSummaries.sumOf { it.activeKasbonBalance }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GateBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimalist Hero Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_workshop_banner),
                        contentDescription = "Foto bengkel GATE",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Clean solid soft scrim — avoids heavy multi-stop gradients
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(GateCharcoal.copy(alpha = 0.56f))
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = GateCharcoal.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_splash_logo),
                                        contentDescription = "Logo Gate",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .padding(7.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("Gate")
                                            withStyle(SpanStyle(color = GateEmerald)) {
                                                append(".")
                                            }
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = GateWhite
                                    )
                                    Text(
                                        text = "Created by oel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GateWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = GateCharcoal.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Semangat Guys",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GateWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }

                                Button(
                                    onClick = onCreateOrderClick,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GateEmerald,
                                        contentColor = GateCharcoal
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("dashboard_add_order_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Order Baru", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Low-Stock Alert Banner (animated smooth appearance)
        item {
            AnimatedVisibility(
                visible = lowStock.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                GateCard(
                    containerColor = GateDangerSoft,
                    borderColor = GateDanger.copy(alpha = 0.28f),
                    onClick = onNavigateToStock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("low_stock_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GateDanger.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Stok menipis",
                                tint = GateDanger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lowStock.size} Bahan Stok Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = GateDangerText
                            )
                            Text(
                                text = lowStock.take(2).joinToString(", ") {
                                    "${it.name} (${FormatUtils.formatQuantity(it.quantity)} ${it.unit})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = GateDangerText.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Cek stok",
                            tint = GateDanger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Clean 2x2 Summary Metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Order Aktif",
                        value = activeOrders.size.toString(),
                        subtitle = "${activeOrders.count { it.stageEnum == OrderStage.SURVEI }} tahap survei",
                        iconTint = GateDarkGreen,
                        iconBg = GateEmeraldSoft,
                        icon = Icons.Rounded.Straighten,
                        onClick = onNavigateToOrders,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Proses Bengkel",
                        value = activeOrders.count {
                            it.stageEnum == OrderStage.POTONG || it.stageEnum == OrderStage.LAS
                        }.toString(),
                        subtitle = "${activeOrders.count { it.stageEnum == OrderStage.PASANG }} siap pasang",
                        iconTint = GateWarningText,
                        iconBg = GateWarningSoft,
                        icon = Icons.Rounded.Build,
                        onClick = onNavigateToOrders,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Stok Menipis",
                        value = lowStock.size.toString(),
                        subtitle = "dari ${data.materials.size} jenis bahan",
                        iconTint = if (lowStock.isNotEmpty()) GateDanger else GateDarkGreen,
                        iconBg = if (lowStock.isNotEmpty()) GateDangerSoft else GateEmeraldSoft,
                        icon = Icons.Rounded.Inventory2,
                        onClick = onNavigateToStock,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Kasbon Aktif",
                        value = FormatUtils.formatRupiah(totalActiveKasbon),
                        subtitle = "${data.workers.size} pegawai aktif",
                        iconTint = GateTextPrimary,
                        iconBg = GateSurfaceVariant,
                        icon = Icons.Rounded.Payments,
                        onClick = onNavigateToPayroll,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (data.workOrders.isEmpty() && data.materials.isEmpty() && data.workers.isEmpty()) {
            item {
                EmptyWorkshopState(
                    title = "Workspace Siap Digunakan",
                    subtitle = "Buat order Folding Gate pertama atau muat satu contoh data untuk mencoba survei, stok, dan upah.",
                    actionLabel = if (isMutating) "Memuat..." else "Muat 1 Contoh Data",
                    onAction = { if (!isMutating) onSeedSampleData() },
                    secondaryLabel = "Buat Order Pertama",
                    onSecondary = onCreateOrderClick
                )
            }
        } else {
            // Single Featured Active Work Order
            item {
                SectionHeaderRow(
                    title = "Pekerjaan Aktif Terbaru",
                    actionLabel = if (activeOrders.size > 1) "Lihat Semua (${activeOrders.size})" else "Lihat Semua",
                    onAction = onNavigateToOrders
                )
            }

            if (featuredOrder == null) {
                item {
                    GateCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Semua order sudah selesai.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GateTextSecondary
                            )
                            Button(
                                onClick = onCreateOrderClick,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Tambah Order")
                            }
                        }
                    }
                }
            } else {
                item(key = featuredOrder.id) {
                    FeaturedOrderCard(
                        order = featuredOrder,
                        onOpenDetail = { onOpenOrderDetail(featuredOrder.id) },
                        onQuickUpdateProgress = { onQuickUpdateProgress(featuredOrder) }
                    )
                }
            }

            // Single Latest Progress Report
            if (latestReport != null) {
                item {
                    SectionHeaderRow(
                        title = "Laporan Progres Terkini",
                        actionLabel = "Buka Order",
                        onAction = { onOpenOrderDetail(latestReport.orderId) }
                    )
                }
                item(key = latestReport.id) {
                    GateCard(
                        onClick = { onOpenOrderDetail(latestReport.orderId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (latestReport.photoBase64 != null) {
                                Base64PhotoThumbnail(
                                    base64 = latestReport.photoBase64,
                                    contentDescription = "Foto progres ${latestReport.orderTitle}",
                                    modifier = Modifier.size(64.dp),
                                    onClick = {
                                        previewPhoto = latestReport.photoBase64 to "${latestReport.stageEnum.label} • ${latestReport.orderTitle}"
                                    }
                                )
                                Spacer(Modifier.width(14.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = latestReport.orderTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    StageBadge(stage = latestReport.stageEnum)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = latestReport.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GateTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${latestReport.workerName} • ${FormatUtils.formatTimestamp(latestReport.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GateDarkGreen
                                )
                            }
                        }
                    }
                }
            }

            if (data.workers.isEmpty() || data.materials.isEmpty()) {
                item {
                    FilledTonalButton(
                        onClick = onSeedSampleData,
                        enabled = !isMutating,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Lengkapi Contoh Pegawai & Stok")
                    }
                }
            }
        }
    }

    previewPhoto?.let { (b64, title) ->
        FullScreenPhotoDialog(
            base64 = b64,
            title = title,
            onDismiss = { previewPhoto = null }
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = GateTextPrimary
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = GateDarkGreen,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onAction() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    iconTint: Color,
    iconBg: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GateCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = GateTextSecondary
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = GateTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GateTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedOrderCard(
    order: WorkOrder,
    onOpenDetail: () -> Unit,
    onQuickUpdateProgress: () -> Unit
) {
    GateCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenDetail
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = GateEmeraldSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = order.orderCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GateDarkGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = GateTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                StageBadge(stage = order.stageEnum)
            }

            Spacer(Modifier.height(12.dp))
            MiniStageProgressBar(currentStage = order.stageEnum)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = GateTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = order.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GateTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GateBackground,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = FormatUtils.formatDimensionCm(order.widthCm, order.heightCm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = GateTextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = GateDarkGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = order.assigneeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = GateDarkGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text("Detail & Ukuran", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onQuickUpdateProgress,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Update Progres", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
