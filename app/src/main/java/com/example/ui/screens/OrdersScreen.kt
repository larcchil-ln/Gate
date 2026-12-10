package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OrderStage
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.MiniStageProgressBar
import com.example.ui.components.StageBadge
import com.example.ui.theme.JetBrainsMonoFamily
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
    val filteredOrders = remember(orders, searchQuery, selectedStage, selectedWorkerId) {
        orders.filter { order ->
            val matchesStage = selectedStage == null || order.stageEnum == selectedStage
            val matchesWorker = selectedWorkerId == null || order.assigneeId == selectedWorkerId
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                order.customerName.contains(q, ignoreCase = true) ||
                order.orderCode.contains(q, ignoreCase = true) ||
                order.address.contains(q, ignoreCase = true) ||
                order.assigneeName.contains(q, ignoreCase = true)
            matchesStage && matchesWorker && matchesQuery
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateOrderClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Order Baru") },
                modifier = Modifier.testTag("fab_add_order")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari pelanggan, alamat, atau kode...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().testTag("orders_search_input")
                )

                if (workers.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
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
                                        Icons.Filled.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(worker.name) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("order_card_${order.orderCode}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = order.orderCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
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

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Alamat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = order.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Straighten,
                            contentDescription = "Ukuran",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = FormatUtils.formatDimensionCm(order.widthCm, order.heightCm),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.gateModel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Pegawai",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = order.assigneeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (order.targetDate.isNotBlank()) {
                        Text(
                            text = " • Target ${order.targetDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (order.locationPhotoBase64 != null) {
                    Base64PhotoThumbnail(
                        base64 = order.locationPhotoBase64,
                        contentDescription = "Foto survei ${order.customerName}",
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            if (order.latestProgressNote.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Progres: ${order.latestProgressNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
