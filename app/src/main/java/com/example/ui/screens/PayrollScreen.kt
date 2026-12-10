package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerPayrollSummary
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StageSelesaiColor
import com.example.util.FormatUtils

@Composable
fun PayrollScreen(
    workers: List<Worker>,
    summaries: List<WorkerPayrollSummary>,
    entries: List<PayrollEntry>,
    orders: List<WorkOrder>,
    selectedWorkerId: String?,
    onSelectWorker: (String?) -> Unit,
    onSaveWorker: (Worker) -> Unit,
    onDeleteWorker: (String) -> Unit,
    onAddPayrollEntry: (PayrollEntry) -> Unit,
    onSettleEntry: (String) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var editingWorker by remember { mutableStateOf<Worker?>(null) }
    var showAddPayrollDialog by remember { mutableStateOf(false) }
    var payrollInitialType by remember { mutableStateOf(PayrollEntryType.UPAH_HARIAN) }

    val filteredEntries = remember(entries, selectedWorkerId) {
        if (selectedWorkerId == null) entries
        else entries.filter { it.workerId == selectedWorkerId }
    }

    val totalEarned = summaries.sumOf { it.totalEarned }
    val totalActiveKasbon = summaries.sumOf { it.activeKasbonBalance }
    val totalNetPayable = summaries.sumOf { it.netTakeHome }

    Scaffold(
        floatingActionButton = {
            if (workers.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        payrollInitialType = PayrollEntryType.UPAH_HARIAN
                        showAddPayrollDialog = true
                    },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Catat Upah / Kasbon") },
                    modifier = Modifier.testTag("fab_add_payroll")
                )
            }
        }
    ) { innerPadding ->
        if (workers.isEmpty()) {
            EmptyWorkshopState(
                title = "Belum Ada Data Pegawai",
                subtitle = "Daftarkan pegawai survei, tukang potong, tukang las, atau tim pasang beserta tarif harian atau borongan.",
                actionLabel = "Tambah Pegawai",
                onAction = { showAddWorkerDialog = true },
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary Banner
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "REKAP UPAH BERJALAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = FormatUtils.formatRupiah(totalNetPayable),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Upah Kotor",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = FormatUtils.formatRupiah(totalEarned),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Potongan Kasbon",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = FormatUtils.formatRupiah(totalActiveKasbon),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Actions Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddWorkerDialog = true },
                            modifier = Modifier.weight(1f).testTag("add_worker_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pegawai Baru")
                        }
                        FilledTonalButton(
                            onClick = {
                                payrollInitialType = PayrollEntryType.KASBON
                                showAddPayrollDialog = true
                            },
                            modifier = Modifier.weight(1f).testTag("quick_kasbon_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Catat Kasbon")
                        }
                    }
                }

                // Worker Summaries
                item {
                    Text(
                        text = "Rekap Per Pegawai (${summaries.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(summaries, key = { it.worker.id }) { summary ->
                    WorkerSummaryCard(
                        summary = summary,
                        isSelected = selectedWorkerId == summary.worker.id,
                        onSelect = {
                            onSelectWorker(if (selectedWorkerId == summary.worker.id) null else summary.worker.id)
                        },
                        onEdit = { editingWorker = summary.worker },
                        onDelete = { onDeleteWorker(summary.worker.id) }
                    )
                }

                // Ledger History Header + Filter Chips
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Riwayat Upah & Kasbon",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedWorkerId == null,
                            onClick = { onSelectWorker(null) },
                            label = { Text("Semua (${entries.size})") }
                        )
                        workers.forEach { w ->
                            FilterChip(
                                selected = selectedWorkerId == w.id,
                                onClick = {
                                    onSelectWorker(if (selectedWorkerId == w.id) null else w.id)
                                },
                                label = { Text(w.name) }
                            )
                        }
                    }
                }

                if (filteredEntries.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada transaksi upah atau kasbon untuk pilihan ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredEntries, key = { it.id }) { entry ->
                        PayrollEntryCard(
                            entry = entry,
                            onSettle = { onSettleEntry(entry.id) },
                            onDelete = { onDeleteEntry(entry.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddWorkerDialog) {
        AddEditWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onSave = {
                onSaveWorker(it)
                showAddWorkerDialog = false
            }
        )
    }

    editingWorker?.let { worker ->
        AddEditWorkerDialog(
            initialWorker = worker,
            onDismiss = { editingWorker = null },
            onSave = {
                onSaveWorker(it)
                editingWorker = null
            }
        )
    }

    if (showAddPayrollDialog) {
        AddPayrollEntryDialog(
            workers = workers,
            orders = orders,
            initialWorkerId = selectedWorkerId,
            initialType = payrollInitialType,
            onDismiss = { showAddPayrollDialog = false },
            onSave = {
                onAddPayrollEntry(it)
                showAddPayrollDialog = false
            }
        )
    }
}

@Composable
private fun WorkerSummaryCard(
    summary: WorkerPayrollSummary,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val worker = summary.worker
    Card(
        onClick = onSelect,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(worker.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${worker.roleEnum.label} • ${worker.paySchemeEnum.label} (${FormatUtils.formatRupiah(worker.baseRate)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${worker.name}", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus ${worker.name}", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Upah", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        FormatUtils.formatRupiah(summary.totalEarned),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold)
                    )
                }
                Column {
                    Text("Kasbon", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        FormatUtils.formatRupiah(summary.activeKasbonBalance),
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold),
                        color = if (summary.activeKasbonBalance > 0) AlertCrimson else MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Sisa Bersih", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        FormatUtils.formatRupiah(summary.netTakeHome),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PayrollEntryCard(
    entry: PayrollEntry,
    onSettle: () -> Unit,
    onDelete: () -> Unit
) {
    val isKasbon = entry.typeEnum == PayrollEntryType.KASBON
    val amountColor = when {
        entry.settled -> MaterialTheme.colorScheme.onSurfaceVariant
        isKasbon -> AlertCrimson
        else -> StageSelesaiColor
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = if (isKasbon) AlertCrimson.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = entry.typeEnum.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isKasbon) AlertCrimson else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.workerName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = (if (isKasbon) "-" else "+") + FormatUtils.formatRupiah(entry.amount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = amountColor
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = listOfNotNull(
                    entry.dateLabel.takeIf { it.isNotBlank() },
                    entry.quantityLabel.takeIf { it.isNotBlank() },
                    entry.orderRefTitle.takeIf { it.isNotBlank() }
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (entry.note.isNotBlank()) {
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.settled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Lunas",
                            tint = StageSelesaiColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Lunas / Sudah Dibayar",
                            style = MaterialTheme.typography.labelMedium,
                            color = StageSelesaiColor
                        )
                    }
                } else {
                    TextButton(onClick = onSettle, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tandai Lunas")
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus transaksi", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
