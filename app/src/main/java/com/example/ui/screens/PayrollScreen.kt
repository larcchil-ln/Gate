package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.GateCard
import com.example.ui.components.GateScreenHeader
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWarning
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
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
    val colors = GateThemeColors.current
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
        containerColor = colors.background,
        floatingActionButton = {
            if (workers.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        payrollInitialType = PayrollEntryType.UPAH_HARIAN
                        showAddPayrollDialog = true
                    },
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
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
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GateScreenHeader(
                        title = "Upah & Kasbon",
                        subtitle = "Rekap gaji harian, borongan, dan potongan pinjaman pegawai",
                        badgeText = "${workers.size} Pegawai"
                    )
                }

                // Sleek Hero Summary Banner
                item {
                    GateCard(
                        containerColor = colors.heroCardBg,
                        borderColor = colors.heroCardBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "TOTAL GAJI BERSIH SIAP BAYAR",
                                style = MaterialTheme.typography.labelSmall,
                                color = GateWhite.copy(alpha = 0.72f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = FormatUtils.formatRupiah(totalNetPayable),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = GateEmerald
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Dihitung otomatis: upah kotor dikurangi kasbon aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = GateWhite.copy(alpha = 0.65f)
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Upah Kotor",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GateWhite.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = FormatUtils.formatRupiah(totalEarned),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = GateWhite
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Potongan Kasbon",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GateWhite.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = FormatUtils.formatRupiah(totalActiveKasbon),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = GateWarning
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddWorkerDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("add_worker_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pegawai Baru")
                        }
                        FilledTonalButton(
                            onClick = {
                                payrollInitialType = PayrollEntryType.KASBON
                                showAddPayrollDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.emeraldSoft,
                                contentColor = colors.accentGreen
                            ),
                            modifier = Modifier.weight(1f).testTag("quick_kasbon_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Catat Kasbon")
                        }
                    }
                }

                // Worker Summaries
                item {
                    Text(
                        text = "Rekap Per Pegawai (${summaries.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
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
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Riwayat Upah & Kasbon",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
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
                        GateCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Belum ada transaksi upah atau kasbon untuk pilihan ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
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
    val colors = GateThemeColors.current
    val worker = summary.worker
    GateCard(
        onClick = onSelect,
        containerColor = if (isSelected) colors.emeraldSoft.copy(alpha = 0.7f) else colors.surface,
        borderColor = if (isSelected) colors.emerald else colors.outline,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(worker.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(
                        text = "${worker.roleEnum.label} • ${worker.paySchemeEnum.label} (${FormatUtils.formatRupiah(worker.baseRate)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.activeLeadProjectCount > 0 || summary.activeAssignedOrderCount > 0) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (summary.activeLeadProjectCount > 0) {
                                Surface(
                                    color = colors.emeraldSoft,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Pemegang ${summary.activeLeadProjectCount} Proyek",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.accentGreen,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (summary.activeAssignedOrderCount > 0) {
                                Surface(
                                    color = colors.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${summary.activeAssignedOrderCount} Order Aktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${worker.name}", tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${worker.name}", tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Upah", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        FormatUtils.formatRupiah(summary.totalEarned),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary
                    )
                }
                Column {
                    Text("Sisa Kasbon", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        FormatUtils.formatRupiah(summary.activeKasbonBalance),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (summary.activeKasbonBalance > 0) colors.danger else colors.textPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Gaji Bersih", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        FormatUtils.formatRupiah(summary.netTakeHome),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.accentGreen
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
    val colors = GateThemeColors.current
    val isKasbon = entry.typeEnum == PayrollEntryType.KASBON
    val amountColor = when {
        entry.settled -> colors.textSecondary
        isKasbon -> colors.danger
        else -> colors.accentGreen
    }

    GateCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = if (isKasbon) colors.dangerSoft else colors.emeraldSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = entry.typeEnum.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isKasbon) colors.dangerText else colors.accentGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.workerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = (if (isKasbon) "-" else "+") + FormatUtils.formatRupiah(entry.amount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = amountColor
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = listOfNotNull(
                    entry.dateLabel.takeIf { it.isNotBlank() },
                    entry.quantityLabel.takeIf { it.isNotBlank() },
                    entry.orderRefTitle.takeIf { it.isNotBlank() }
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            if (entry.note.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.settled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Lunas",
                            tint = colors.accentGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Lunas / Sudah Dibayar",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentGreen
                        )
                    }
                } else {
                    TextButton(onClick = onSettle, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.accentGreen, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Tandai Lunas", color = colors.accentGreen)
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus transaksi", tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}
