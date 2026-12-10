package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PayScheme
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerPayrollSummary
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.GateCard
import com.example.ui.components.GateEmeraldTopHeader
import com.example.ui.components.GatePillTab
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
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
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPayScheme by remember { mutableStateOf<PayScheme?>(null) }

    val filteredSummaries = remember(summaries, selectedPayScheme, searchQuery) {
        val q = searchQuery.trim().lowercase()
        summaries.filter { s ->
            val matchScheme = selectedPayScheme == null || s.worker.paySchemeEnum == selectedPayScheme
            val matchQ = q.isEmpty() ||
                s.worker.name.lowercase().contains(q) ||
                s.worker.roleEnum.label.lowercase().contains(q)
            matchScheme && matchQ
        }
    }

    val filteredEntries = remember(entries, selectedWorkerId, searchQuery) {
        val q = searchQuery.trim().lowercase()
        entries.filter { entry ->
            val matchWorker = selectedWorkerId == null || entry.workerId == selectedWorkerId
            val matchQ = q.isEmpty() ||
                entry.workerName.lowercase().contains(q) ||
                entry.note.lowercase().contains(q) ||
                entry.orderRefTitle.lowercase().contains(q)
            matchWorker && matchQ
        }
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
                    containerColor = if (colors.isOledDark) GateEmerald else GateForestMid,
                    contentColor = if (colors.isOledDark) GateCharcoal else GateWhite,
                    shape = RoundedCornerShape(99.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Catat Upah / Kasbon", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("fab_add_payroll")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            GateEmeraldTopHeader(
                title = "Upah & Kasbon",
                subtitle = "Rekap gaji harian, borongan & potongan pinjaman",
                badgeText = "${workers.size} Pegawai",
                actions = {
                    IconButton(onClick = { showAddWorkerDialog = true }) {
                        Icon(
                            Icons.Rounded.PersonAdd,
                            contentDescription = "Pegawai Baru",
                            tint = GateWhite
                        )
                    }
                    if (workers.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                payrollInitialType = PayrollEntryType.UPAH_HARIAN
                                showAddPayrollDialog = true
                            }
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Catat Upah",
                                tint = GateWhite
                            )
                        }
                    }
                },
                bottomContent = if (workers.isNotEmpty()) {
                    {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari nama pegawai, proyek, atau catatan...") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = colors.accentGreen
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.surface,
                                unfocusedContainerColor = colors.surface,
                                focusedBorderColor = GateEmerald,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else null
            )

            if (workers.isEmpty()) {
                EmptyWorkshopState(
                    title = "Belum Ada Data Pegawai",
                    subtitle = "Daftarkan pegawai survei, tukang potong, tukang las, atau tim pasang beserta tarif harian atau borongan.",
                    actionLabel = "Tambah Pegawai",
                    onAction = { showAddWorkerDialog = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Scheme Pill Tabs matching Reference Screen 4
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GatePillTab(
                                label = "Semua (${workers.size})",
                                selected = selectedPayScheme == null,
                                onClick = { selectedPayScheme = null },
                                modifier = Modifier.weight(1f)
                            )
                            GatePillTab(
                                label = "Harian (${workers.count { it.paySchemeEnum == PayScheme.HARIAN }})",
                                selected = selectedPayScheme == PayScheme.HARIAN,
                                onClick = { selectedPayScheme = PayScheme.HARIAN },
                                modifier = Modifier.weight(1f)
                            )
                            GatePillTab(
                                label = "Borongan (${workers.count { it.paySchemeEnum == PayScheme.BORONGAN }})",
                                selected = selectedPayScheme == PayScheme.BORONGAN,
                                onClick = { selectedPayScheme = PayScheme.BORONGAN },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 2x2 Summary KPI Cards matching Reference Screen 4
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PayrollStatTile(
                                    label = "Total Upah",
                                    value = FormatUtils.formatRupiah(totalEarned),
                                    valueColor = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                PayrollStatTile(
                                    label = "Sisa Kasbon",
                                    value = FormatUtils.formatRupiah(totalActiveKasbon),
                                    valueColor = colors.danger,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PayrollStatTile(
                                    label = "Gaji Bersih",
                                    value = FormatUtils.formatRupiah(totalNetPayable),
                                    valueColor = colors.accentGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                PayrollStatTile(
                                    label = "Jumlah Pekerja",
                                    value = workers.size.toString(),
                                    valueColor = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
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

                    // Daftar Pekerja Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daftar Pekerja (${filteredSummaries.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            if (selectedWorkerId != null) {
                                TextButton(onClick = { onSelectWorker(null) }) {
                                    Text("Tampilkan Semua", color = colors.accentGreen)
                                }
                            }
                        }
                    }

                    items(filteredSummaries, key = { it.worker.id }) { summary ->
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
private fun PayrollStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    GateCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.emeraldSoft,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = worker.name,
                            tint = colors.accentGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = worker.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${worker.roleEnum.label} • ${worker.paySchemeEnum.label} (${FormatUtils.formatRupiah(worker.baseRate)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.activeLeadProjectCount > 0 || summary.activeAssignedOrderCount > 0) {
                        Spacer(Modifier.height(5.dp))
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
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatRupiah(summary.netTakeHome),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.accentGreen
                    )
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${worker.name}", tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${worker.name}", tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Upah:", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        FormatUtils.formatRupiah(summary.totalEarned),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Kasbon:", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        FormatUtils.formatRupiah(summary.activeKasbonBalance),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (summary.activeKasbonBalance > 0) colors.danger else colors.textPrimary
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
