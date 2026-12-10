package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExpenseCategoryBreakdown
import com.example.model.FinanceCategory
import com.example.model.FinanceChartBar
import com.example.model.FinanceTransaction
import com.example.model.FinanceType
import com.example.model.GateBackupSnapshot
import com.example.model.ProjectFinanceSummary
import com.example.model.ReportPeriod
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GateCard
import com.example.ui.components.StageBadge
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.AdminPinManager
import com.example.util.FinanceExportHelper
import com.example.util.FormatUtils
import com.example.viewmodel.GateWorkspaceData
import kotlinx.coroutines.launch
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    data: GateWorkspaceData,
    onSaveTransaction: (FinanceTransaction, Double, () -> Unit) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onBuildBackupSnapshot: suspend () -> Result<GateBackupSnapshot>,
    onRestoreBackupSnapshot: (GateBackupSnapshot, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pinManager = remember(context) { AdminPinManager(context) }

    var hasPinConfigured by remember { mutableStateOf(pinManager.hasPin()) }
    var isAdminUnlocked by rememberSaveable { mutableStateOf(false) }

    if (!isAdminUnlocked) {
        AdminPinGateView(
            hasPin = hasPinConfigured,
            onSetupPin = { newPin ->
                if (pinManager.setPin(newPin)) {
                    hasPinConfigured = true
                    isAdminUnlocked = true
                    onShowMessage("PIN Admin aktif. Akses Keuangan terbuka.")
                    null
                } else {
                    "PIN harus terdiri dari 4–8 angka."
                }
            },
            onVerifyPin = { candidate ->
                if (pinManager.verifyPin(candidate)) {
                    isAdminUnlocked = true
                    null
                } else {
                    "PIN salah. Hanya Admin yang dapat mengakses Keuangan."
                }
            }
        )
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<FinanceTransaction?>(null) }
    var dialogInitialType by remember { mutableStateOf(FinanceType.PEMASUKAN) }
    var preselectedOrderId by remember { mutableStateOf<String?>(null) }
    var deletingTx by remember { mutableStateOf<FinanceTransaction?>(null) }
    var previewPhotoTx by remember { mutableStateOf<FinanceTransaction?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    // Transaction filters
    var txSearch by rememberSaveable { mutableStateOf("") }
    var txTypeFilter by remember { mutableStateOf<FinanceType?>(null) }
    var txCategoryFilter by remember { mutableStateOf<FinanceCategory?>(null) }

    // Report period filters
    var reportPeriod by remember { mutableStateOf(ReportPeriod.BULANAN) }
    var reportOffset by rememberSaveable { mutableIntStateOf(0) }

    val (periodLabel, periodTransactions) = remember(data.financeTransactions, reportPeriod, reportOffset) {
        data.filterTransactionsByPeriod(reportPeriod, reportOffset)
    }
    val periodIncome = remember(periodTransactions) {
        periodTransactions.filter { it.typeEnum == FinanceType.PEMASUKAN }.sumOf { it.amount }
    }
    val periodExpense = remember(periodTransactions) {
        periodTransactions.filter { it.typeEnum == FinanceType.PENGELUARAN }.sumOf { it.amount }
    }
    val topExpenses = remember(periodTransactions) {
        data.topExpenseCategories(periodTransactions)
    }

    // SAF Export & Backup Launchers (always mounted in composition)
    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val res = FinanceExportHelper.exportPdfReport(
                    context = context,
                    uri = uri,
                    period = reportPeriod,
                    periodLabel = periodLabel,
                    totalIncome = periodIncome,
                    totalExpense = periodExpense,
                    cashBalance = data.cashBalance,
                    transactions = periodTransactions,
                    projectSummaries = data.projectFinanceSummaries,
                    topExpenseCategories = topExpenses
                )
                onShowMessage(
                    if (res.isSuccess) "Laporan PDF berhasil diekspor."
                    else res.exceptionOrNull()?.localizedMessage ?: "Gagal mengekspor PDF."
                )
            }
        }
    }

    val excelExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val res = FinanceExportHelper.exportExcelXlsx(
                    context = context,
                    uri = uri,
                    period = reportPeriod,
                    periodLabel = periodLabel,
                    totalIncome = periodIncome,
                    totalExpense = periodExpense,
                    cashBalance = data.cashBalance,
                    transactions = periodTransactions,
                    projectSummaries = data.projectFinanceSummaries
                )
                onShowMessage(
                    if (res.isSuccess) "Laporan Excel (.xlsx) berhasil diekspor."
                    else res.exceptionOrNull()?.localizedMessage ?: "Gagal mengekspor Excel."
                )
            }
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val snapRes = onBuildBackupSnapshot()
                if (snapRes.isSuccess) {
                    val writeRes = FinanceExportHelper.exportBackupJson(context, uri, snapRes.getOrThrow())
                    onShowMessage(
                        if (writeRes.isSuccess) "Backup lengkap GATE (termasuk Keuangan) tersimpan."
                        else writeRes.exceptionOrNull()?.localizedMessage ?: "Gagal menulis file backup."
                    )
                } else {
                    onShowMessage(snapRes.exceptionOrNull()?.localizedMessage ?: "Gagal membuat snapshot backup.")
                }
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val parsed = FinanceExportHelper.parseBackupJson(context, uri)
                if (parsed.isSuccess) {
                    onRestoreBackupSnapshot(parsed.getOrThrow()) { }
                } else {
                    onShowMessage(parsed.exceptionOrNull()?.localizedMessage ?: "File backup tidak valid.")
                }
            }
        }
    }

    val openNewTx: (FinanceType, String?) -> Unit = { type, orderId ->
        editingTx = null
        dialogInitialType = type
        preselectedOrderId = orderId
        showAddEditDialog = true
    }

    val colors = GateThemeColors.current

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surface,
                    titleContentColor = colors.textPrimary
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Keuangan GATE",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Surface(
                            color = colors.emeraldSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showBackupDialog = true },
                        modifier = Modifier.testTag("finance_backup_action")
                    ) {
                        Icon(
                            Icons.Rounded.Backup,
                            contentDescription = "Backup & Pulihkan Data",
                            tint = colors.accentGreen
                        )
                    }
                    IconButton(
                        onClick = { showPinDialog = true },
                        modifier = Modifier.testTag("finance_pin_action")
                    ) {
                        Icon(
                            Icons.Rounded.Key,
                            contentDescription = "Ubah PIN Admin",
                            tint = colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            isAdminUnlocked = false
                            onShowMessage("Akses Keuangan dikunci.")
                        },
                        modifier = Modifier.testTag("finance_lock_action")
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "Kunci Akses Keuangan",
                            tint = colors.textSecondary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = { openNewTx(FinanceType.PEMASUKAN, null) },
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Catat Transaksi") },
                    modifier = Modifier.testTag("fab_add_finance")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
        ) {
            val subTabs = listOf("Ringkasan", "Transaksi", "Per Proyek", "Laporan")
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.surface,
                contentColor = colors.accentGreen,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color = GateEmerald
                    )
                }
            ) {
                subTabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        selectedContentColor = colors.accentGreen,
                        unselectedContentColor = colors.textSecondary,
                        text = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("finance_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> FinanceOverviewTab(
                    data = data,
                    onQuickAddIncome = { openNewTx(FinanceType.PEMASUKAN, null) },
                    onQuickAddExpense = { openNewTx(FinanceType.PENGELUARAN, null) },
                    onSeeAllTransactions = { selectedTab = 1 },
                    onEditTx = { tx ->
                        editingTx = tx
                        dialogInitialType = tx.typeEnum
                        preselectedOrderId = null
                        showAddEditDialog = true
                    },
                    onDeleteTx = { tx -> deletingTx = tx },
                    onViewPhoto = { tx -> previewPhotoTx = tx }
                )

                1 -> FinanceTransactionsTab(
                    transactions = data.financeTransactions,
                    searchQuery = txSearch,
                    typeFilter = txTypeFilter,
                    categoryFilter = txCategoryFilter,
                    onSearchChange = { txSearch = it },
                    onTypeFilterChange = { next ->
                        txTypeFilter = next
                        if (next != null && txCategoryFilter?.type != next) {
                            txCategoryFilter = null
                        }
                    },
                    onCategoryFilterChange = { txCategoryFilter = it },
                    onAddIncome = { openNewTx(FinanceType.PEMASUKAN, null) },
                    onAddExpense = { openNewTx(FinanceType.PENGELUARAN, null) },
                    onEditTx = { tx ->
                        editingTx = tx
                        dialogInitialType = tx.typeEnum
                        preselectedOrderId = null
                        showAddEditDialog = true
                    },
                    onDeleteTx = { tx -> deletingTx = tx },
                    onViewPhoto = { tx -> previewPhotoTx = tx }
                )

                2 -> FinanceProjectBreakdownTab(
                    summaries = data.projectFinanceSummaries,
                    onAddProjectTx = { orderId, type -> openNewTx(type, orderId) }
                )

                else -> FinanceReportsTab(
                    period = reportPeriod,
                    periodLabel = periodLabel,
                    periodIncome = periodIncome,
                    periodExpense = periodExpense,
                    cashBalance = data.cashBalance,
                    transactionCount = periodTransactions.size,
                    topExpenses = topExpenses,
                    onSelectPeriod = { nextPeriod ->
                        reportPeriod = nextPeriod
                        reportOffset = 0
                    },
                    onStepOffset = { delta -> reportOffset += delta },
                    onExportPdf = {
                        val safeName = "Laporan_Keuangan_GATE_${reportPeriod.label}_${System.currentTimeMillis() / 1000}.pdf"
                        pdfExportLauncher.launch(safeName)
                    },
                    onExportExcel = {
                        val safeName = "Laporan_Keuangan_GATE_${reportPeriod.label}_${System.currentTimeMillis() / 1000}.xlsx"
                        excelExportLauncher.launch(safeName)
                    },
                    onExportBackup = {
                        val safeName = "Backup_GATE_Lengkap_${System.currentTimeMillis() / 1000}.json"
                        backupExportLauncher.launch(safeName)
                    },
                    onRestoreBackup = {
                        backupRestoreLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                )
            }
        }
    }

    if (showAddEditDialog) {
        AddEditFinanceDialog(
            initialTx = editingTx,
            initialType = dialogInitialType,
            preselectedOrderId = preselectedOrderId,
            orders = data.workOrders,
            materials = data.materials,
            onDismiss = {
                showAddEditDialog = false
                editingTx = null
            },
            onSave = { tx, stockDelta ->
                onSaveTransaction(tx, stockDelta) {
                    showAddEditDialog = false
                    editingTx = null
                }
            }
        )
    }

    deletingTx?.let { target ->
        DeleteFinanceConfirmDialog(
            tx = target,
            onDismiss = { deletingTx = null },
            onConfirm = {
                onDeleteTransaction(target.id)
                deletingTx = null
            }
        )
    }

    previewPhotoTx?.proofPhotoBase64?.let { photoB64 ->
        FullScreenPhotoDialog(
            base64 = photoB64,
            title = "${previewPhotoTx?.categoryEnum?.label ?: "Bukti"} • ${FormatUtils.formatRupiah(previewPhotoTx?.amount ?: 0L)}",
            onDismiss = { previewPhotoTx = null }
        )
    }

    if (showPinDialog) {
        ChangeAdminPinDialog(
            pinManager = pinManager,
            onDismiss = { showPinDialog = false },
            onSuccess = { msg ->
                hasPinConfigured = pinManager.hasPin()
                showPinDialog = false
                onShowMessage(msg)
            }
        )
    }

    if (showBackupDialog) {
        FinanceBackupDialog(
            onDismiss = { showBackupDialog = false },
            onExportBackup = {
                val safeName = "Backup_GATE_Lengkap_${System.currentTimeMillis() / 1000}.json"
                backupExportLauncher.launch(safeName)
            },
            onImportBackup = {
                backupRestoreLauncher.launch(arrayOf("application/json", "*/*"))
            }
        )
    }
}

@Composable
private fun AdminPinGateView(
    hasPin: Boolean,
    onSetupPin: (String) -> String?,
    onVerifyPin: (String) -> String?
) {
    val colors = GateThemeColors.current
    var pinInput by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        GateCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceVariant,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasPin) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Akses Admin Keuangan",
                            tint = colors.emerald,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = if (hasPin) "Akses Keuangan Admin" else "Aktifkan PIN Admin Keuangan",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (hasPin) {
                        "Masukkan PIN Admin untuk melihat laporan kas, laba rugi, transaksi, dan ekspor data."
                    } else {
                        "Buat PIN Admin (4–8 angka) agar seluruh laporan keuangan GATE hanya dapat diakses oleh Admin."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw ->
                        pinInput = raw.filter { it.isDigit() }.take(8)
                        errorMessage = null
                    },
                    label = { Text(if (hasPin) "Masukkan PIN Admin" else "PIN Baru (4–8 angka)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                )

                if (!hasPin) {
                    OutlinedTextField(
                        value = confirmInput,
                        onValueChange = { raw ->
                            confirmInput = raw.filter { it.isDigit() }.take(8)
                            errorMessage = null
                        },
                        label = { Text("Ulangi PIN Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pin_confirm_input")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = {
                        errorMessage = if (hasPin) {
                            onVerifyPin(pinInput)
                        } else {
                            if (pinInput != confirmInput) {
                                "Konfirmasi PIN tidak cocok."
                            } else {
                                onSetupPin(pinInput)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_pin_submit_button")
                ) {
                    Text(
                        text = if (hasPin) "Buka Akses Admin" else "Simpan & Buka Keuangan",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!hasPin) {
                    TextButton(
                        onClick = {
                            errorMessage = onSetupPin("1234")
                        },
                        modifier = Modifier.testTag("admin_pin_quick_default")
                    ) {
                        Text("Gunakan PIN Standar (1234) • Bisa diubah kapan saja", color = colors.accentGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceOverviewTab(
    data: GateWorkspaceData,
    onQuickAddIncome: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onEditTx: (FinanceTransaction) -> Unit,
    onDeleteTx: (FinanceTransaction) -> Unit,
    onViewPhoto: (FinanceTransaction) -> Unit
) {
    val colors = GateThemeColors.current
    val chartBars = remember(data.financeTransactions) { data.recent6MonthsChartBars() }
    val recentTransactions = remember(data.financeTransactions) { data.financeTransactions.take(6) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Balance & Profit Card
        item {
            GateCard(
                containerColor = colors.heroCardBg,
                borderColor = colors.heroCardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UANG KAS SAAT INI",
                            style = MaterialTheme.typography.labelSmall,
                            color = GateWhite.copy(alpha = 0.72f)
                        )
                        Surface(
                            color = GateWhite.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${data.financeTransactions.size} transaksi",
                                style = MaterialTheme.typography.labelSmall,
                                color = GateWhite.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = FormatUtils.formatRupiah(data.cashBalance),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (data.cashBalance >= 0L) colors.emerald else colors.danger
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = GateWhite.copy(alpha = 0.12f))
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (data.netProfit >= 0L) "Laba Bersih (Untung)" else "Selisih (Rugi)",
                                style = MaterialTheme.typography.bodySmall,
                                color = GateWhite.copy(alpha = 0.7f)
                            )
                            Text(
                                text = FormatUtils.formatRupiah(data.netProfit),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (data.netProfit >= 0L) colors.emerald else colors.danger
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Proyek",
                                style = MaterialTheme.typography.bodySmall,
                                color = GateWhite.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${data.workOrders.size} order",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = GateWhite
                            )
                        }
                    }
                }
            }
        }

        // Pemasukan & Pengeluaran KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GateCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = colors.emeraldSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        contentDescription = null,
                                        tint = colors.accentGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Pemasukan",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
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
                }

                GateCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = colors.dangerSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        contentDescription = null,
                                        tint = colors.danger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Pengeluaran",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = FormatUtils.formatRupiah(data.totalFinanceExpense),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.danger,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Quick Add Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onQuickAddIncome,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("quick_add_income_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pemasukan")
                }
                OutlinedButton(
                    onClick = onQuickAddExpense,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.dangerText),
                    modifier = Modifier.weight(1f).testTag("quick_add_expense_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pengeluaran")
                }
            }
        }

        // Income vs Expense Bar Chart Card
        item {
            FinanceBarChartCard(bars = chartBars)
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Transaksi Terbaru",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                TextButton(onClick = onSeeAllTransactions) {
                    Text("Lihat Semua", color = colors.accentGreen)
                }
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                GateCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Belum ada transaksi keuangan tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentTransactions, key = { it.id }) { tx ->
                FinanceTransactionCard(
                    tx = tx,
                    onEdit = { onEditTx(tx) },
                    onDelete = { onDeleteTx(tx) },
                    onViewPhoto = { onViewPhoto(tx) }
                )
            }
        }
    }
}

@Composable
private fun FinanceBarChartCard(bars: List<FinanceChartBar>) {
    val colors = GateThemeColors.current
    val maxVal = remember(bars) {
        max(1L, bars.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
    }

    GateCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Grafik Pemasukan & Pengeluaran",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "6 bulan terakhir • Skala maks ${FormatUtils.formatCompactRupiah(maxVal)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ChartLegendItem(color = colors.emerald, label = "Pemasukan")
                ChartLegendItem(color = colors.danger, label = "Pengeluaran")
            }

            Spacer(Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp)
            ) {
                val gridLines = 3
                for (g in 0..gridLines) {
                    val y = size.height * (g.toFloat() / gridLines.toFloat())
                    drawLine(
                        color = colors.outline,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                }

                val groupCount = bars.size.coerceAtLeast(1)
                val groupWidth = size.width / groupCount
                val barWidth = (groupWidth * 0.28f).coerceAtMost(28f)
                val gapBetweenBars = 6f

                bars.forEachIndexed { idx, item ->
                    val centerX = idx * groupWidth + groupWidth / 2f
                    val incomeRatio = (item.income.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                    val expenseRatio = (item.expense.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)

                    val incomeH = if (item.income > 0L) (size.height * incomeRatio).coerceAtLeast(8f) else 0f
                    val expenseH = if (item.expense > 0L) (size.height * expenseRatio).coerceAtLeast(8f) else 0f

                    if (incomeH > 0f) {
                        drawRoundRect(
                            color = colors.emerald,
                            topLeft = Offset(centerX - barWidth - gapBetweenBars / 2f, size.height - incomeH),
                            size = Size(barWidth, incomeH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                    if (expenseH > 0f) {
                        drawRoundRect(
                            color = colors.danger,
                            topLeft = Offset(centerX + gapBetweenBars / 2f, size.height - expenseH),
                            size = Size(barWidth, expenseH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                bars.forEach { item ->
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(color: androidx.compose.ui.graphics.Color, label: String) {
    val colors = GateThemeColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun FinanceTransactionsTab(
    transactions: List<FinanceTransaction>,
    searchQuery: String,
    typeFilter: FinanceType?,
    categoryFilter: FinanceCategory?,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (FinanceType?) -> Unit,
    onCategoryFilterChange: (FinanceCategory?) -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onEditTx: (FinanceTransaction) -> Unit,
    onDeleteTx: (FinanceTransaction) -> Unit,
    onViewPhoto: (FinanceTransaction) -> Unit
) {
    val colors = GateThemeColors.current
    val filtered = remember(transactions, searchQuery, typeFilter, categoryFilter) {
        val q = searchQuery.trim().lowercase()
        transactions.filter { tx ->
            val matchType = typeFilter == null || tx.typeEnum == typeFilter
            val matchCat = categoryFilter == null || tx.categoryEnum == categoryFilter
            val matchQuery = q.isEmpty() ||
                tx.categoryEnum.label.lowercase().contains(q) ||
                tx.note.lowercase().contains(q) ||
                tx.orderCode.lowercase().contains(q) ||
                tx.orderTitle.lowercase().contains(q) ||
                tx.materialName.lowercase().contains(q)
            matchType && matchCat && matchQuery
        }
    }

    val categoryOptions = remember(typeFilter) {
        when (typeFilter) {
            FinanceType.PEMASUKAN -> FinanceCategory.incomeCategories()
            FinanceType.PENGELUARAN -> FinanceCategory.expenseCategories()
            null -> FinanceCategory.entries
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddIncome,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.emeraldSoft,
                        contentColor = colors.accentGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pemasukan")
                }
                FilledTonalButton(
                    onClick = onAddExpense,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.dangerSoft,
                        contentColor = colors.dangerText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pengeluaran")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari kategori, catatan, atau kode order...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                ),
                modifier = Modifier.fillMaxWidth().testTag("finance_search_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = typeFilter == null,
                        onClick = { onTypeFilterChange(null) },
                        label = { Text("Semua (${transactions.size})") }
                    )
                    FinanceType.entries.forEach { t ->
                        FilterChip(
                            selected = typeFilter == t,
                            onClick = { onTypeFilterChange(if (typeFilter == t) null else t) },
                            label = { Text(t.label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = categoryFilter == null,
                        onClick = { onCategoryFilterChange(null) },
                        label = { Text("Semua Kategori") }
                    )
                    categoryOptions.forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { onCategoryFilterChange(if (categoryFilter == cat) null else cat) },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GateCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada transaksi cocok",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Ubah filter atau catat pemasukan/pengeluaran baru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                FinanceTransactionCard(
                    tx = tx,
                    onEdit = { onEditTx(tx) },
                    onDelete = { onDeleteTx(tx) },
                    onViewPhoto = { onViewPhoto(tx) }
                )
            }
        }
    }
}

@Composable
private fun FinanceTransactionCard(
    tx: FinanceTransaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewPhoto: () -> Unit
) {
    val colors = GateThemeColors.current
    val isIncome = tx.typeEnum == FinanceType.PEMASUKAN
    val amountColor = if (isIncome) colors.accentGreen else colors.danger
    val badgeBg = if (isIncome) colors.emeraldSoft else colors.dangerSoft
    val badgeFg = if (isIncome) colors.accentGreen else colors.dangerText

    GateCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = tx.categoryEnum.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (tx.linkedPayrollId.isNotBlank()) {
                            Surface(color = colors.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Upah/Kasbon",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = listOfNotNull(
                            FormatUtils.formatDateMillis(tx.transactionDateMillis),
                            tx.paymentMethodEnum.label,
                            tx.orderCode.takeIf { it.isNotBlank() }?.let { "Order $it" }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                Text(
                    text = (if (isIncome) "+" else "-") + FormatUtils.formatRupiah(tx.amount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = amountColor
                )
            }

            if (tx.orderTitle.isNotBlank() || tx.materialName.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = listOfNotNull(
                        tx.orderTitle.takeIf { it.isNotBlank() }?.let { "Proyek: $it" },
                        tx.materialName.takeIf { it.isNotBlank() }?.let { "Bahan: $it" }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary
                )
            }

            if (tx.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tx.note,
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
                if (tx.proofPhotoBase64 != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Base64PhotoThumbnail(
                            base64 = tx.proofPhotoBase64,
                            contentDescription = "Bukti pembayaran atau nota",
                            modifier = Modifier.size(44.dp),
                            onClick = onViewPhoto
                        )
                        TextButton(onClick = onViewPhoto, contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text("Lihat Bukti", color = colors.accentGreen)
                        }
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Edit transaksi",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Hapus transaksi",
                            tint = colors.danger,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceProjectBreakdownTab(
    summaries: List<ProjectFinanceSummary>,
    onAddProjectTx: (orderId: String, type: FinanceType) -> Unit
) {
    val colors = GateThemeColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val totalProjIncome = summaries.sumOf { it.customerPayments }
            val totalProjCost = summaries.sumOf { it.totalCosts }
            val totalProjProfit = summaries.sumOf { it.profit }
            GateCard(
                containerColor = colors.heroCardBg,
                borderColor = colors.heroCardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "REKAP KEUANGAN PER PROYEK (${summaries.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = GateWhite.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Laba Proyek: ${FormatUtils.formatRupiah(totalProjProfit)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (totalProjProfit >= 0L) colors.emerald else colors.danger
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Masuk ${FormatUtils.formatRupiah(totalProjIncome)} • Biaya ${FormatUtils.formatRupiah(totalProjCost)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GateWhite.copy(alpha = 0.8f)
                    )
                }
            }
        }

        if (summaries.isEmpty()) {
            item {
                GateCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Belum ada Order / Proyek yang dibuat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(summaries, key = { it.order.id }) { proj ->
                val isProfit = proj.profit >= 0L
                GateCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${proj.order.orderCode} • ${proj.order.customerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = proj.order.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            StageBadge(stage = proj.order.stageEnum)
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = colors.outline)
                        Spacer(Modifier.height(10.dp))

                        ProjectMetricRow("Pembayaran Pelanggan", proj.customerPayments, colors.accentGreen)
                        ProjectMetricRow("Biaya Bahan", proj.materialCosts, colors.textPrimary)
                        ProjectMetricRow("Biaya Tenaga Kerja", proj.laborCosts, colors.textPrimary)
                        ProjectMetricRow("Biaya Operasional", proj.operationalCosts, colors.textPrimary)

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = colors.outline)
                        Spacer(Modifier.height(8.dp))

                        ProjectMetricRow("Total Biaya Proyek", proj.totalCosts, colors.danger)
                        ProjectMetricRow(
                            label = "Keuntungan Proyek",
                            amount = proj.profit,
                            valueColor = if (isProfit) colors.accentGreen else colors.danger,
                            bold = true
                        )

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onAddProjectTx(proj.order.id, FinanceType.PEMASUKAN) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = colors.emeraldSoft,
                                    contentColor = colors.accentGreen
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ Bayar/DP", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onAddProjectTx(proj.order.id, FinanceType.PENGELUARAN) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ Biaya", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectMetricRow(
    label: String,
    amount: Long,
    valueColor: androidx.compose.ui.graphics.Color,
    bold: Boolean = false
) {
    val colors = GateThemeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (bold) colors.textPrimary else colors.textSecondary
        )
        Text(
            text = FormatUtils.formatRupiah(amount),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
    }
}

@Composable
private fun FinanceReportsTab(
    period: ReportPeriod,
    periodLabel: String,
    periodIncome: Long,
    periodExpense: Long,
    cashBalance: Long,
    transactionCount: Int,
    topExpenses: List<ExpenseCategoryBreakdown>,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onStepOffset: (Int) -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    val colors = GateThemeColors.current
    val periodNet = periodIncome - periodExpense

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Selector
        item {
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Periode Laporan",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportPeriod.entries.forEach { p ->
                            FilterChip(
                                selected = period == p,
                                onClick = { onSelectPeriod(p) },
                                label = { Text(p.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onStepOffset(-1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Periode sebelumnya")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = periodLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "$transactionCount transaksi pada periode ini",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        IconButton(onClick = { onStepOffset(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Periode berikutnya")
                        }
                    }
                }
            }
        }

        // Arus Kas & Laba Rugi Card
        item {
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Arus Kas & Laba Rugi",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    ProjectMetricRow("Kas Masuk (Pemasukan)", periodIncome, colors.accentGreen)
                    ProjectMetricRow("Kas Keluar (Pengeluaran)", periodExpense, colors.danger)
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = colors.outline)
                    Spacer(Modifier.height(8.dp))
                    ProjectMetricRow(
                        label = if (periodNet >= 0L) "Laba Bersih Periode" else "Rugi Bersih Periode",
                        amount = periodNet,
                        valueColor = if (periodNet >= 0L) colors.accentGreen else colors.danger,
                        bold = true
                    )
                    ProjectMetricRow(
                        label = "Saldo Kas Kumulatif",
                        amount = cashBalance,
                        valueColor = colors.textPrimary
                    )
                }
            }
        }

        // Kategori Pengeluaran Terbesar
        item {
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Kategori Pengeluaran Terbesar",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    if (topExpenses.isEmpty()) {
                        Text(
                            text = "Belum ada pengeluaran pada periode $periodLabel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    } else {
                        topExpenses.forEach { item ->
                            val pct = (item.percentage * 100).toInt()
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.category.label} ($pct%)",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = FormatUtils.formatRupiah(item.amount),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = colors.danger
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { item.percentage },
                                    color = colors.warning,
                                    trackColor = colors.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Export PDF & Excel
        item {
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ekspor Laporan Offline",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Simpan laporan periode $periodLabel ke penyimpanan perangkat dalam format PDF atau Excel (.xlsx).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExportPdf,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GateEmerald,
                                contentColor = GateCharcoal
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor PDF")
                        }
                        OutlinedButton(
                            onClick = onExportExcel,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("export_excel_button")
                        ) {
                            Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Excel")
                        }
                    }
                }
            }
        }

        // Backup & Restore Card
        item {
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Backup & Pulihkan Data Lengkap",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Mencakup Order, Catatan Survei, Progres, Stok Bahan, Upah/Kasbon, serta seluruh Transaksi Keuangan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onExportBackup,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.emeraldSoft,
                                contentColor = colors.accentGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Backup JSON")
                        }
                        OutlinedButton(
                            onClick = onRestoreBackup,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        }
    }
}
