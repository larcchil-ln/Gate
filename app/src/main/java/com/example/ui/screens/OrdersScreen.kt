package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OrderStage
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.GateCard
import com.example.ui.components.GateScreenHeader
import com.example.ui.components.MiniStageProgressBar
import com.example.ui.components.StageBadge
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils

@Composable
fun OrdersScreen(
    orders: List<WorkOrder>,
    workers: List<Worker>,
    searchQuery: String,
    selectedStage: OrderStage?,
    selectedWorkerId: String?,
    onSearchChange: (String) -> Unit,
    onStageSelect: (OrderStage?) -> Unit,
    onWorkerSelect: (String?) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onCreateOrderClick: () -> Unit
) {
    val colors = GateThemeColors.current
    val filteredOrders = remember(orders, searchQuery, selectedStage, selectedWorkerId) {
        orders.filter { order ->
            val matchesStage = selectedStage == null || order.stageEnum == selectedStage
            val matchesWorker = selectedWorkerId == null || order.involvesWorker(selectedWorkerId)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                order.customerName.contains(q, ignoreCase = true) ||
                order.orderCode.contains(q, ignoreCase = true) ||
                order.address.contains(q, ignoreCase = true) ||
                order.effectiveLeadName.contains(q, ignoreCase = true) ||
                order.teamWorkerNames.contains(q, ignoreCase = true) ||
                order.assigneeName.contains(q, ignoreCase = true)
            matchesStage && matchesWorker && matchesQuery
        }
    }

    Scaffold(
        containerColor = colors.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateOrderClick,
                containerColor = GateEmerald,
                contentColor = GateCharcoal,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Order Baru") },
                modifier = Modifier.testTag("fab_add_order")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                GateScreenHeader(
                    title = "Daftar Pekerjaan",
                    subtitle = "Pantau pemegang proyek, tim pekerja, ukuran pintu, dan progres order",
                    badgeText = "${orders.size} Order"
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari pelanggan, alamat, kode, atau pegawai...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("orders_search_input")
                )

                if (workers.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = selectedWorkerId == null,
                            onClick = { onWorkerSelect(null) },
                            label = { Text("Semua Pegawai") }
                        )
                        workers.forEach { worker ->
                            FilterChip(
                                selected = selectedWorkerId == worker.id,
                                onClick = {
                                    onWorkerSelect(if (selectedWorkerId == worker.id) null else worker.id)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(worker.name) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStage == null,
                        onClick = { onStageSelect(null) },
                        label = { Text("Semua Tahap (${orders.size})") }
                    )
                    OrderStage.entries.forEach { stage ->
                        val count = orders.count { it.stageEnum == stage }
                        FilterChip(
                            selected = selectedStage == stage,
                            onClick = {
                                onStageSelect(if (selectedStage == stage) null else stage)
                            },
                            label = { Text("${stage.shortLabel} ($count)") }
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                EmptyWorkshopState(
                    title = if (orders.isEmpty()) "Belum Ada Order Kerja" else "Tidak Ada Order yang Cocok",
                    subtitle = if (orders.isEmpty()) {
                        "Buat order Folding Gate pertama Anda untuk mencatat survei, pemotongan, pengelasan, dan pemasangan."
                    } else {
                        "Coba ubah filter pegawai, tahap pekerjaan, atau kata kunci pencarian."
                    },
                    actionLabel = "Buat Order Baru",
                    onAction = onCreateOrderClick,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        WorkOrderCard(
                            order = order,
                            onClick = { onOpenOrderDetail(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkOrderCard(
    order: WorkOrder,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val colors = GateThemeColors.current
    val waUrl = remember(order.customerPhone) { FormatUtils.formatWhatsAppUrl(order.customerPhone) }
    val teamNames = order.teamWorkerNameList
    val surveyPhotos = order.locationPhotos

    GateCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.orderCode}")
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
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
            Text(
                text = "Tahap ${order.stageEnum.stepIndex + 1}/5 • ${order.stageEnum.label}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textSecondary
            )
            Spacer(Modifier.height(6.dp))
            MiniStageProgressBar(currentStage = order.stageEnum)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Alamat",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp).padding(top = 2.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = order.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Straighten,
                            contentDescription = "Ukuran",
                            tint = colors.accentGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = FormatUtils.formatDimensionCm(order.widthCm, order.heightCm),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                    }
                }

                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.gateModel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        maxLines = 1
                    )
                }

                if (waUrl != null) {
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Chat,
                                contentDescription = "Hubungi WhatsApp",
                                tint = colors.accentGreen,
                                modifier = Modifier.size(13.dp)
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

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Pemegang Proyek",
                            tint = colors.accentGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Pemegang: ${order.effectiveLeadName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (order.targetDate.isNotBlank()) {
                            Text(
                                text = " • ${order.targetDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    if (teamNames.size > 1) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Group,
                                contentDescription = "Tim",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(14.dp)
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
                }

                val firstPhoto = surveyPhotos.firstOrNull()
                if (firstPhoto != null) {
                    Spacer(Modifier.width(8.dp))
                    Box {
                        Base64PhotoThumbnail(
                            base64 = firstPhoto,
                            contentDescription = "Foto survei ${order.customerName}",
                            modifier = Modifier.size(42.dp)
                        )
                        if (surveyPhotos.size > 1) {
                            Surface(
                                color = GateCharcoal.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(2.dp)
                            ) {
                                Text(
                                    text = "+${surveyPhotos.size - 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GateEmerald,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (order.latestProgressNote.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = order.latestProgressNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
