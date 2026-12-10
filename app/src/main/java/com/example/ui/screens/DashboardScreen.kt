package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.MiniStageProgressBar
import com.example.ui.components.StageBadge
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.GateBrightGreen
import com.example.ui.theme.GateObsidian
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StageLasColor
import com.example.ui.theme.StagePasangColor
import com.example.ui.theme.StageSurveiColor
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
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Fresh Hero Banner with user's compressed workshop photo & updated copy
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_workshop_banner),
                    contentDescription = "Foto bengkel GATE",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    GateObsidian.copy(alpha = 0.88f),
                                    GateObsidian.copy(alpha = 0.56f),
                                    GateObsidian.copy(alpha = 0.28f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_splash_logo),
                                    contentDescription = "Logo Gate",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .padding(6.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        append("Gate")
                                        withStyle(SpanStyle(color = GateBrightGreen)) {
                                            append(".")
                                        }
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Created by oel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = GateBrightGreen.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, GateBrightGreen.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = GateBrightGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Semangat Guys",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Button(
                                onClick = onCreateOrderClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GateBrightGreen,
                                    contentColor = GateObsidian
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("dashboard_add_order_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Order Baru",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Filled.Build,
                    label = "Daftar Order",
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Filled.Inventory2,
                    label = "Stok Bahan",
                    onClick = onNavigateToStock,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Filled.Payments,
                    label = "Upah & Kasbon",
                    onClick = onNavigateToPayroll,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Low-Stock Alert Banner
        if (lowStock.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToStock() }
                        .testTag("low_stock_alert_banner"),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AlertCrimson.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Stok menipis",
                                tint = AlertCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lowStock.size} Bahan Stok Menipis!",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = lowStock.take(2).joinToString(", ") {
                                    "${it.name} (${FormatUtils.formatQuantity(it.quantity)} ${it.unit})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Cek stok",
                            tint = AlertCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // KPI Summary Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Order Aktif",
                    value = activeOrders.size.toString(),
                    subtitle = "${activeOrders.count { it.stageEnum == OrderStage.SURVEI }} tahap survei",
                    accentColor = StageSurveiColor,
                    icon = Icons.Filled.Straighten,
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Proses Bengkel",
                    value = activeOrders.count {
                        it.stageEnum == OrderStage.POTONG || it.stageEnum == OrderStage.LAS
                    }.toString(),
                    subtitle = "${activeOrders.count { it.stageEnum == OrderStage.PASANG }} siap pasang",
                    accentColor = StageLasColor,
                    icon = Icons.Filled.Build,
                    onClick = onNavigateToOrders,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Stok Kritis",
                    value = lowStock.size.toString(),
                    subtitle = "dari ${data.materials.size} jenis bahan",
                    accentColor = if (lowStock.isNotEmpty()) AlertCrimson else StagePasangColor,
                    icon = Icons.Filled.Inventory2,
                    onClick = onNavigateToStock,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Kasbon Aktif",
                    value = FormatUtils.formatRupiah(totalActiveKasbon),
                    subtitle = "${data.workers.size} pegawai aktif",
                    accentColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.Filled.Payments,
                    onClick = onNavigateToPayroll,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (data.workOrders.isEmpty() && data.materials.isEmpty() && data.workers.isEmpty()) {
            item {
                EmptyWorkshopState(
                    title = "Workspace Bengkel Siap Dipakai",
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
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Semua order sudah selesai.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = onCreateOrderClick) {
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
                    Spacer(Modifier.height(2.dp))
                    SectionHeaderRow(
                        title = "Laporan Progres Terkini",
                        actionLabel = "Buka Order",
                        onAction = { onOpenOrderDetail(latestReport.orderId) }
                    )
                }
                item(key = latestReport.id) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrderDetail(latestReport.orderId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                Spacer(Modifier.width(12.dp))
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
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = latestReport.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${latestReport.workerName} • ${FormatUtils.formatTimestamp(latestReport.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Lengkapi Contoh Data Pegawai & Stok")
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
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onAction() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.38f))
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = order.orderCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                StageBadge(stage = order.stageEnum)
            }

            Spacer(Modifier.height(10.dp))
            MiniStageProgressBar(currentStage = order.stageEnum)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = order.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = FormatUtils.formatDimensionCm(order.widthCm, order.heightCm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = order.assigneeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text("Ukuran & Detail", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onQuickUpdateProgress,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Update Progres", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
