package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils
import com.example.viewmodel.GateWorkspaceData

@Composable
fun DashboardScreen(
    data: GateWorkspaceData,
    isMutating: Boolean,
    isOledDark: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onQuickUpdateProgress: (WorkOrder) -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToPayroll: () -> Unit,
    onNavigateToFinance: () -> Unit,
    onCreateOrderClick: () -> Unit,
    onSeedSampleData: () -> Unit
) {
    val colors = GateThemeColors.current
    val activeOrders = data.activeOrders
    val featuredOrder = activeOrders.firstOrNull()
    val latestReport = data.progressReports.firstOrNull()
    val lowStock = data.lowStockMaterials
    val totalActiveKasbon = data.workerPayrollSummaries.sumOf { it.activeKasbonBalance }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Premium Hero Banner with Theme Switcher on the right inside the banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isOledDark) 0.dp else 3.dp),
                border = if (colors.isOledDark) BorderStroke(1.dp, colors.outline) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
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
                                Brush.verticalGradient(
                                    colors = listOf(
                                        GateCharcoal.copy(alpha = 0.72f),
                                        GateCharcoal.copy(alpha = 0.56f),
                                        GateCharcoal.copy(alpha = 0.78f)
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = GateCharcoal.copy(alpha = 0.80f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.14f))
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_splash_logo),
                                            contentDescription = "Logo Gate",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(42.dp)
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
                                            color = GateWhite.copy(alpha = 0.84f)
                                        )
                                    }
                                }

                                BannerThemeSwitcher(
                                    isOledDark = isOledDark,
                                    onToggleTheme = onToggleTheme
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = GateCharcoal.copy(alpha = 0.76f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.12f))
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
                                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 10.dp),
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

        // Low-Stock Alert Banner
        item {
            AnimatedVisibility(
                visible = lowStock.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                GateCard(
                    containerColor = colors.dangerSoft,
                    borderColor = colors.danger.copy(alpha = 0.35f),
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.danger.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Stok menipis",
                                tint = colors.danger,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Perlu Belanja: ${lowStock.size} Bahan Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.dangerText
                            )
                            Text(
                                text = lowStock.take(2).joinToString(", ") {
                                    "${it.name} (sisa ${FormatUtils.formatQuantity(it.quantity)} ${it.unit})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.dangerText.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Cek stok",
                            tint = colors.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Intuitive Quick Menu Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Menu Cepat",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Order",
                        icon = Icons.Rounded.Build,
                        tint = colors.accentGreen,
                        bg = colors.emeraldSoft,
                        onClick = onNavigateToOrders,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Stok",
                        icon = Icons.Rounded.Inventory2,
                        tint = if (lowStock.isNotEmpty()) colors.danger else colors.accentGreen,
                        bg = if (lowStock.isNotEmpty()) colors.dangerSoft else colors.emeraldSoft,
                        onClick = onNavigateToStock,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Upah",
                        icon = Icons.Rounded.Payments,
                        tint = colors.warningText,
                        bg = colors.warningSoft,
                        onClick = onNavigateToPayroll,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Keuangan",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        tint = colors.accentGreen,
                        bg = colors.emeraldSoft,
                        onClick = onNavigateToFinance,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Clean 2x2 Summary Metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ringkasan Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Order Aktif",
                        value = activeOrders.size.toString(),
                        subtitle = "${activeOrders.count { it.stageEnum == OrderStage.SURVEI }} menunggu survei",
                        iconTint = colors.accentGreen,
                        iconBg = colors.emeraldSoft,
                        icon = Icons.Rounded.Straighten,
                        onClick = onNavigateToOrders,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Dikerjakan",
                        value = activeOrders.count {
                            it.stageEnum == OrderStage.POTONG || it.stageEnum == OrderStage.LAS
                        }.toString(),
                        subtitle = "${activeOrders.count { it.stageEnum == OrderStage.PASANG }} siap pasang",
                        iconTint = colors.warningText,
                        iconBg = colors.warningSoft,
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
                        iconTint = if (lowStock.isNotEmpty()) colors.danger else colors.accentGreen,
                        iconBg = if (lowStock.isNotEmpty()) colors.dangerSoft else colors.emeraldSoft,
                        icon = Icons.Rounded.Inventory2,
                        onClick = onNavigateToStock,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Kasbon Aktif",
                        value = FormatUtils.formatRupiah(totalActiveKasbon),
                        subtitle = "${data.workers.size} pegawai terdaftar",
                        iconTint = colors.textPrimary,
                        iconBg = colors.surfaceVariant,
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
                                text = "Semua order sudah selesai dikerjakan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = onCreateOrderClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GateEmerald,
                                    contentColor = GateCharcoal
                                ),
                                shape = RoundedCornerShape(12.dp)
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
                    val reportPhotos = latestReport.photos
                    GateCard(
                        onClick = { onOpenOrderDetail(latestReport.orderId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val firstPhoto = reportPhotos.firstOrNull()
                            if (firstPhoto != null) {
                                Box {
                                    Base64PhotoThumbnail(
                                        base64 = firstPhoto,
                                        contentDescription = "Foto progres ${latestReport.orderTitle}",
                                        modifier = Modifier.size(66.dp),
                                        onClick = {
                                            previewPhoto = firstPhoto to "${latestReport.stageEnum.label} • ${latestReport.orderTitle}"
                                        }
                                    )
                                    if (reportPhotos.size > 1) {
                                        Surface(
                                            color = GateCharcoal.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(3.dp)
                                        ) {
                                            Text(
                                                text = "+${reportPhotos.size - 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GateEmerald,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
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
                                        color = colors.textPrimary,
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
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Oleh ${latestReport.workerName} • ${FormatUtils.formatTimestamp(latestReport.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.accentGreen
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
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    GateCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BannerThemeSwitcher(
    isOledDark: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    Surface(
        color = GateCharcoal.copy(alpha = 0.82f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.16f))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isOledDark) GateEmerald else Color.Transparent)
                    .clickable { onToggleTheme(true) }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("theme_option_oled"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DarkMode,
                    contentDescription = "Tema Gelap OLED",
                    tint = if (isOledDark) GateCharcoal else GateWhite.copy(alpha = 0.82f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (!isOledDark) GateEmerald else Color.Transparent)
                    .clickable { onToggleTheme(false) }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("theme_option_light"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LightMode,
                    contentDescription = "Tema Putih",
                    tint = if (!isOledDark) GateCharcoal else GateWhite.copy(alpha = 0.82f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val colors = GateThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = colors.accentGreen,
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
    val colors = GateThemeColors.current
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
                    color = colors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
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
    val context = LocalContext.current
    val colors = GateThemeColors.current
    val waUrl = remember(order.customerPhone) { FormatUtils.formatWhatsAppUrl(order.customerPhone) }
    val teamNames = order.teamWorkerNameList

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
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = order.orderCode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.accentGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                StageBadge(stage = order.stageEnum)
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tahap ${order.stageEnum.stepIndex + 1} dari 5 • ${order.stageEnum.label}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.textSecondary
                )
                if (order.targetDate.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = order.targetDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            MiniStageProgressBar(currentStage = order.stageEnum)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = order.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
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
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = FormatUtils.formatDimensionCm(order.widthCm, order.heightCm),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = colors.accentGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Pemegang: ${order.effectiveLeadName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (waUrl != null) {
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                                context.startActivity(intent)
                            }
                            .testTag("dashboard_wa_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Chat,
                                contentDescription = "WhatsApp Pelanggan",
                                tint = colors.accentGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "WA",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentGreen
                            )
                        }
                    }
                }
            }

            if (teamNames.size > 1) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Tim (${teamNames.size}): ${teamNames.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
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
                    Text("Lihat Detail", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
