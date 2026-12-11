package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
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
import com.example.model.FinanceChartBar
import com.example.model.OrderStage
import com.example.model.WorkOrder
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GateCard
import com.example.ui.components.GateEmeraldGradientCard
import com.example.ui.components.MiniStageProgressBar
import com.example.ui.components.StageBadge
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils
import com.example.util.LocalAdminProfile
import com.example.viewmodel.GateWorkspaceData
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max

@Composable
fun DashboardScreen(
    data: GateWorkspaceData,
    isMutating: Boolean,
    adminProfile: LocalAdminProfile,
    customWallpaperBitmap: ImageBitmap?,
    onOpenSettings: () -> Unit,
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

    var hideBalance by rememberSaveable { mutableStateOf(false) }
    var use7DayChart by rememberSaveable { mutableStateOf(true) }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }

    val chartBars = remember(data.financeTransactions, use7DayChart) {
        if (use7DayChart) data.recent7DaysChartBars() else data.recent6MonthsChartBars()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Immersive Workshop Photo Header + Overlapping Emerald Gradient Cash Card
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Workshop photo hero backdrop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(258.dp)
                ) {
                    if (customWallpaperBitmap != null) {
                        Image(
                            bitmap = customWallpaperBitmap,
                            contentDescription = "Wallpaper beranda GATE",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_default_wallpaper),
                            contentDescription = "Foto bengkel GATE",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        GateForestDark.copy(alpha = 0.74f),
                                        GateForestMid.copy(alpha = 0.58f),
                                        colors.background.copy(alpha = 0.94f)
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Top Bar: Logo + Title + Theme Switcher & Low-Stock Bell
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = GateForestDark.copy(alpha = 0.88f),
                                        shape = RoundedCornerShape(13.dp),
                                        border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.2f))
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_splash_logo),
                                            contentDescription = "Logo Gate",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .padding(6.dp)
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
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GateWhite
                                        )
                                        Text(
                                            text = "Management Folding Gate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GateWhite.copy(alpha = 0.86f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (lowStock.isNotEmpty()) {
                                        Surface(
                                            onClick = onNavigateToStock,
                                            color = GateCharcoal.copy(alpha = 0.72f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.16f)),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Notifications,
                                                    contentDescription = "Notifikasi stok menipis",
                                                    tint = GateWhite,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(8.dp)
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.danger)
                                                )
                                            }
                                        }
                                    }
                                    BannerSettingsButton(onClick = onOpenSettings)
                                }
                            }

                            // Greeting + Indonesian Time-of-Day Icon + Auto Marquee Subtext + Quick Order CTA
                            val timeBadge = remember { resolveIndonesiaTimeBadge() }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Welcome ${adminProfile.name}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = GateWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(
                                            imageVector = timeBadge.icon,
                                            contentDescription = timeBadge.label,
                                            tint = timeBadge.tint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Pantau order bengkel, stok bahan, upah pegawai, dan kas harian.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GateWhite.copy(alpha = 0.86f),
                                        maxLines = 1,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .basicMarquee(iterations = Int.MAX_VALUE)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(
                                    onClick = onCreateOrderClick,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GateEmerald,
                                        contentColor = GateCharcoal
                                    ),
                                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp),
                                    modifier = Modifier.testTag("dashboard_add_order_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Order Baru", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // Overlapping Emerald Gradient Cash & Business Summary Card
                GateEmeraldGradientCard(
                    onClick = onNavigateToFinance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 178.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "UANG KAS SAAT INI",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = GateWhite.copy(alpha = 0.88f)
                                )
                                IconButton(
                                    onClick = { hideBalance = !hideBalance },
                                    modifier = Modifier
                                        .size(26.dp)
                                        .testTag("dashboard_toggle_balance_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (hideBalance) "Tampilkan saldo" else "Sembunyikan saldo",
                                        tint = GateWhite.copy(alpha = 0.88f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Surface(
                                color = GateWhite.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "${data.financeTransactions.size} transaksi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GateWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (hideBalance) "Rp ••••••••" else FormatUtils.formatRupiah(data.cashBalance),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = GateWhite
                        )

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = GateWhite.copy(alpha = 0.16f))
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (data.netProfit >= 0L) "Laba Bersih (Untung)" else "Selisih (Rugi)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GateWhite.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = if (hideBalance) "Rp ••••••" else FormatUtils.formatRupiah(data.netProfit),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (data.netProfit >= 0L) GateEmerald else Color(0xFFFF8F98),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Total Proyek",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GateWhite.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "${data.workOrders.size} order",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = GateWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Quick Menu Shortcuts matching reference
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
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
                    tint = colors.accentGreen,
                    bg = colors.emeraldSoft,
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
                        .padding(horizontal = 18.dp)
                        .testTag("low_stock_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.danger.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Stok menipis",
                                tint = colors.danger,
                                modifier = Modifier.size(20.dp)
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

        // Aktivitas Hari Ini Unified Summary Card (matching Reference Screen 1)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = "Aktivitas Hari Ini",
                    actionLabel = "Lihat Semua ›",
                    onAction = onNavigateToOrders
                )

                GateCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .clickable { onNavigateToOrders() },
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Order Aktif",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Text(
                                text = activeOrders.size.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${activeOrders.count { it.stageEnum == OrderStage.SURVEI }} menunggu survei • ${activeOrders.count { it.stageEnum == OrderStage.POTONG || it.stageEnum == OrderStage.LAS }} dikerjakan",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 14.dp),
                            color = colors.outline
                        )

                        Column(
                            modifier = Modifier.weight(1.25f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.clickable { onNavigateToFinance() }) {
                                Text(
                                    text = "Pemasukan Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = FormatUtils.formatRupiah(data.totalFinanceIncome),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.accentGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onNavigateToPayroll() }
                                ) {
                                    Text(
                                        text = "Kasbon Aktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        text = FormatUtils.formatCompactRupiah(totalActiveKasbon),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (totalActiveKasbon > 0L) colors.danger else colors.textPrimary,
                                        maxLines = 1
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .clickable { onNavigateToStock() }
                                ) {
                                    Text(
                                        text = "Stok Menipis",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        text = "${lowStock.size} item",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (lowStock.isNotEmpty()) colors.danger else colors.accentGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grafik Keuangan Card matching Reference Screen 1
        item {
            DashboardFinanceChartCard(
                bars = chartBars,
                use7Day = use7DayChart,
                onTogglePeriod = { use7DayChart = !use7DayChart },
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        if (data.workOrders.isEmpty() && data.materials.isEmpty() && data.workers.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    EmptyWorkshopState(
                        title = "Workspace Siap Digunakan",
                        subtitle = "Buat order Folding Gate pertama atau muat satu contoh data untuk mencoba survei, stok, dan upah.",
                        actionLabel = if (isMutating) "Memuat..." else "Muat 1 Contoh Data",
                        onAction = { if (!isMutating) onSeedSampleData() },
                        secondaryLabel = "Buat Order Pertama",
                        onSecondary = onCreateOrderClick
                    )
                }
            }
        } else {
            // Single Featured Active Work Order
            item {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    SectionHeaderRow(
                        title = "Pekerjaan Aktif Terbaru",
                        actionLabel = if (activeOrders.size > 1) "Lihat Semua (${activeOrders.size})" else "Lihat Semua",
                        onAction = onNavigateToOrders
                    )
                }
            }

            if (featuredOrder == null) {
                item {
                    GateCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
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
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        FeaturedOrderCard(
                            order = featuredOrder,
                            onOpenDetail = { onOpenOrderDetail(featuredOrder.id) },
                            onQuickUpdateProgress = { onQuickUpdateProgress(featuredOrder) }
                        )
                    }
                }
            }

            // Single Latest Progress Report
            if (latestReport != null) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        SectionHeaderRow(
                            title = "Laporan Progres Terkini",
                            actionLabel = "Buka Order",
                            onAction = { onOpenOrderDetail(latestReport.orderId) }
                        )
                    }
                }
                item(key = latestReport.id) {
                    val reportPhotos = latestReport.photos
                    GateCard(
                        onClick = { onOpenOrderDetail(latestReport.orderId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Lengkapi Contoh Pegawai & Stok")
                    }
                }
            }
        }

        // Sleek Workshop Bottom Promo Card matching Reference Screen 1
        item {
            Card(
                onClick = onNavigateToFinance,
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isOledDark) 0.dp else 3.dp),
                border = BorderStroke(1.dp, if (colors.isOledDark) colors.outline else GateForestMid.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(92.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_workshop_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        GateForestDark.copy(alpha = 0.90f),
                                        GateForestMid.copy(alpha = 0.78f),
                                        GateForestDark.copy(alpha = 0.88f)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bengkel Makin Lancar",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GateWhite
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Dengan GATE, semua order, stok, upah, dan keuangan dalam satu genggaman.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GateWhite.copy(alpha = 0.84f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                color = GateWhite.copy(alpha = 0.16f),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Buka Keuangan",
                                        tint = GateWhite
                                    )
                                }
                            }
                        }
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
private fun DashboardFinanceChartCard(
    bars: List<FinanceChartBar>,
    use7Day: Boolean,
    onTogglePeriod: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    val maxVal = remember(bars) {
        max(1L, bars.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
    }

    GateCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Grafik Keuangan",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Surface(
                    onClick = onTogglePeriod,
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Text(
                        text = if (use7Day) "7 Hari Terakhir ▾" else "6 Bulan Terakhir ▾",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.accentGreen)
                    )
                    Text(
                        text = "Pemasukan",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colors.danger)
                    )
                    Text(
                        text = "Pengeluaran",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .height(124.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = FormatUtils.formatCompactRupiah(maxVal).replace("Rp ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = FormatUtils.formatCompactRupiah(maxVal / 2L).replace("Rp ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(124.dp)
                ) {
                    for (g in 0..2) {
                        val y = size.height * (g / 2f)
                        drawLine(
                            color = colors.outline,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.4f
                        )
                    }

                    val groupCount = bars.size.coerceAtLeast(1)
                    val groupWidth = size.width / groupCount
                    val barWidth = (groupWidth * 0.28f).coerceAtMost(24f)
                    val gap = 4f

                    bars.forEachIndexed { idx, item ->
                        val centerX = idx * groupWidth + groupWidth / 2f
                        val incomeRatio = (item.income.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val expenseRatio = (item.expense.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val incomeH = if (item.income > 0L) (size.height * incomeRatio).coerceAtLeast(6f) else 2f
                        val expenseH = if (item.expense > 0L) (size.height * expenseRatio).coerceAtLeast(6f) else 2f

                        drawRoundRect(
                            color = if (item.income > 0L) colors.accentGreen else colors.outline.copy(alpha = 0.6f),
                            topLeft = Offset(centerX - barWidth - gap / 2f, size.height - incomeH),
                            size = Size(barWidth, incomeH),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawRoundRect(
                            color = if (item.expense > 0L) colors.danger else colors.outline.copy(alpha = 0.45f),
                            topLeft = Offset(centerX + gap / 2f, size.height - expenseH),
                            size = Size(barWidth, expenseH),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp)
            ) {
                bars.forEach { item ->
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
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
                .padding(vertical = 13.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(21.dp)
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

private data class TimeOfDayBadge(
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

private fun resolveIndonesiaTimeBadge(): TimeOfDayBadge {
    val wibCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"))
    val hour = wibCal.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..10 -> TimeOfDayBadge("Pagi", Icons.Rounded.WbSunny, Color(0xFFFFD54F))
        in 11..14 -> TimeOfDayBadge("Siang", Icons.Rounded.LightMode, Color(0xFFFFCA28))
        in 15..17 -> TimeOfDayBadge("Sore", Icons.Rounded.WbTwilight, Color(0xFFFFAB40))
        else -> TimeOfDayBadge("Malam", Icons.Rounded.NightsStay, Color(0xFFB3E5FC))
    }
}

@Composable
private fun BannerSettingsButton(
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = GateForestDark.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.22f)),
        modifier = Modifier
            .size(44.dp)
            .minimumInteractiveComponentSize()
            .testTag("dashboard_settings_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Pengaturan Aplikasi",
                tint = GateWhite,
                modifier = Modifier.size(21.dp)
            )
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
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                    text = order.address.ifBlank { "Alamat belum diisi" },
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
                        text = "Pemegang: ${order.leadDisplay}",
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
                                runCatching { context.startActivity(intent) }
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
