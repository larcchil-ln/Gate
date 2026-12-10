package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GateRepository
import com.example.model.ExpenseCategoryBreakdown
import com.example.model.FinanceCategory
import com.example.model.FinanceChartBar
import com.example.model.FinanceTransaction
import com.example.model.FinanceType
import com.example.model.GateBackupSnapshot
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.model.OrderStage
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.ProgressReport
import com.example.model.ProjectFinanceSummary
import com.example.model.ReportPeriod
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerPayrollSummary
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class GateWorkspaceData(
    val workers: List<Worker> = emptyList(),
    val workOrders: List<WorkOrder> = emptyList(),
    val progressReports: List<ProgressReport> = emptyList(),
    val materials: List<MaterialItem> = emptyList(),
    val payrollEntries: List<PayrollEntry> = emptyList(),
    val financeTransactions: List<FinanceTransaction> = emptyList()
) {
    val activeOrders: List<WorkOrder>
        get() = workOrders.filter { it.stageEnum != OrderStage.SELESAI }

    val lowStockMaterials: List<MaterialItem>
        get() = materials.filter { it.lowStock }

    val workerPayrollSummaries: List<WorkerPayrollSummary>
        get() = workers.map { worker ->
            val entries = payrollEntries.filter { it.workerId == worker.id }
            val earned = entries
                .filter { !it.settled && (it.typeEnum == PayrollEntryType.UPAH_HARIAN || it.typeEnum == PayrollEntryType.UPAH_BORONGAN) }
                .sumOf { it.amount }
            val kasbon = entries
                .filter { !it.settled && it.typeEnum == PayrollEntryType.KASBON }
                .sumOf { it.amount }
            val repaid = entries
                .filter { !it.settled && it.typeEnum == PayrollEntryType.BAYAR_KASBON }
                .sumOf { it.amount }
            val activeKasbon = (kasbon - repaid).coerceAtLeast(0L)
            val activeLeadCount = activeOrders.count { it.effectiveLeadId == worker.id }
            val activeAssignedCount = activeOrders.count { it.involvesWorker(worker.id) }
            WorkerPayrollSummary(
                worker = worker,
                totalEarned = earned,
                totalKasbon = kasbon,
                totalKasbonRepaid = repaid,
                netTakeHome = earned - activeKasbon,
                unsettledCount = entries.count { !it.settled },
                activeLeadProjectCount = activeLeadCount,
                activeAssignedOrderCount = activeAssignedCount
            )
        }

    val totalFinanceIncome: Long
        get() = financeTransactions
            .filter { it.typeEnum == FinanceType.PEMASUKAN }
            .sumOf { it.amount }

    val totalFinanceExpense: Long
        get() = financeTransactions
            .filter { it.typeEnum == FinanceType.PENGELUARAN }
            .sumOf { it.amount }

    val cashBalance: Long
        get() = totalFinanceIncome - totalFinanceExpense

    val netProfit: Long
        get() = totalFinanceIncome - totalFinanceExpense

    val projectFinanceSummaries: List<ProjectFinanceSummary>
        get() = workOrders.map { order ->
            val orderTxs = financeTransactions.filter { it.orderId == order.id }
            val customerPayments = orderTxs
                .filter { it.typeEnum == FinanceType.PEMASUKAN }
                .sumOf { it.amount }
            val materialCosts = orderTxs
                .filter { it.typeEnum == FinanceType.PENGELUARAN && it.categoryEnum == FinanceCategory.PEMBELIAN_BAHAN }
                .sumOf { it.amount }
            val laborCosts = orderTxs
                .filter { it.typeEnum == FinanceType.PENGELUARAN && it.categoryEnum == FinanceCategory.UPAH_PEGAWAI }
                .sumOf { it.amount }
            val operationalCosts = orderTxs
                .filter {
                    it.typeEnum == FinanceType.PENGELUARAN &&
                        it.categoryEnum != FinanceCategory.PEMBELIAN_BAHAN &&
                        it.categoryEnum != FinanceCategory.UPAH_PEGAWAI
                }
                .sumOf { it.amount }
            ProjectFinanceSummary(
                order = order,
                customerPayments = customerPayments,
                materialCosts = materialCosts,
                laborCosts = laborCosts,
                operationalCosts = operationalCosts
            )
        }

    fun recent6MonthsChartBars(): List<FinanceChartBar> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, -5)

        return (0 until 6).map { idx ->
            val start = cal.timeInMillis
            val label = FormatUtils.formatMonthYear(start)
            val nextCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            val end = nextCal.timeInMillis
            val inRange = financeTransactions.filter { it.transactionDateMillis in start until end }
            val bar = FinanceChartBar(
                label = label,
                income = inRange.filter { it.typeEnum == FinanceType.PEMASUKAN }.sumOf { it.amount },
                expense = inRange.filter { it.typeEnum == FinanceType.PENGELUARAN }.sumOf { it.amount }
            )
            cal.add(Calendar.MONTH, 1)
            bar
        }
    }

    fun recent7DaysChartBars(): List<FinanceChartBar> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -6)

        return (0 until 7).map {
            val start = cal.timeInMillis
            val label = FormatUtils.formatDayMonth(start)
            val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val end = nextCal.timeInMillis
            val inRange = financeTransactions.filter { it.transactionDateMillis in start until end }
            val bar = FinanceChartBar(
                label = label,
                income = inRange.filter { it.typeEnum == FinanceType.PEMASUKAN }.sumOf { it.amount },
                expense = inRange.filter { it.typeEnum == FinanceType.PENGELUARAN }.sumOf { it.amount }
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            bar
        }
    }

    fun filterTransactionsByPeriod(period: ReportPeriod, offsetPeriods: Int): Pair<String, List<FinanceTransaction>> {
        val startCal = Calendar.getInstance()
        startCal.set(Calendar.HOUR_OF_DAY, 0)
        startCal.set(Calendar.MINUTE, 0)
        startCal.set(Calendar.SECOND, 0)
        startCal.set(Calendar.MILLISECOND, 0)

        val endCal = startCal.clone() as Calendar

        when (period) {
            ReportPeriod.HARIAN -> {
                startCal.add(Calendar.DAY_OF_YEAR, offsetPeriods)
                endCal.timeInMillis = startCal.timeInMillis
                endCal.add(Calendar.DAY_OF_YEAR, 1)
            }
            ReportPeriod.MINGGUAN -> {
                startCal.firstDayOfWeek = Calendar.MONDAY
                startCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                startCal.add(Calendar.WEEK_OF_YEAR, offsetPeriods)
                endCal.timeInMillis = startCal.timeInMillis
                endCal.add(Calendar.WEEK_OF_YEAR, 1)
            }
            ReportPeriod.BULANAN -> {
                startCal.set(Calendar.DAY_OF_MONTH, 1)
                startCal.add(Calendar.MONTH, offsetPeriods)
                endCal.timeInMillis = startCal.timeInMillis
                endCal.add(Calendar.MONTH, 1)
            }
            ReportPeriod.TAHUNAN -> {
                startCal.set(Calendar.DAY_OF_YEAR, 1)
                startCal.add(Calendar.YEAR, offsetPeriods)
                endCal.timeInMillis = startCal.timeInMillis
                endCal.add(Calendar.YEAR, 1)
            }
        }

        val startMillis = startCal.timeInMillis
        val endMillis = endCal.timeInMillis
        val label = when (period) {
            ReportPeriod.HARIAN -> FormatUtils.formatDateMillis(startMillis)
            ReportPeriod.MINGGUAN -> "${FormatUtils.formatDayMonth(startMillis)} - ${FormatUtils.formatDayMonth(endMillis - 1L)}"
            ReportPeriod.BULANAN -> FormatUtils.formatMonthYear(startMillis)
            ReportPeriod.TAHUNAN -> startCal.get(Calendar.YEAR).toString()
        }
        val list = financeTransactions.filter { it.transactionDateMillis in startMillis until endMillis }
        return label to list
    }

    fun topExpenseCategories(list: List<FinanceTransaction>): List<ExpenseCategoryBreakdown> {
        val expenses = list.filter { it.typeEnum == FinanceType.PENGELUARAN }
        val total = expenses.sumOf { it.amount }.coerceAtLeast(1L)
        return expenses
            .groupBy { it.categoryEnum }
            .map { (cat, items) ->
                val sum = items.sumOf { it.amount }
                ExpenseCategoryBreakdown(
                    category = cat,
                    amount = sum,
                    percentage = (sum.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                )
            }
            .sortedByDescending { it.amount }
    }
}

class GateViewModel(
    private val repository: GateRepository
) : ViewModel() {

    private val coreCombined = combine(
        repository.observeWorkers(),
        repository.observeWorkOrders(),
        repository.observeProgressReports(),
        repository.observeMaterials(),
        repository.observePayrollEntries()
    ) { workers, orders, reports, materials, payrolls ->
        GateWorkspaceData(
            workers = workers,
            workOrders = orders,
            progressReports = reports,
            materials = materials.sortedWith(
                compareByDescending<MaterialItem> { it.lowStock }.thenBy { it.name }
            ),
            payrollEntries = payrolls
        )
    }

    val workspaceState: StateFlow<GateWorkspaceData> = combine(
        coreCombined,
        repository.observeFinanceTransactions()
    ) { core, finances ->
        core.copy(financeTransactions = finances)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = GateWorkspaceData()
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _selectedStageFilter = MutableStateFlow<OrderStage?>(null)
    val selectedStageFilter: StateFlow<OrderStage?> = _selectedStageFilter.asStateFlow()

    private val _selectedWorkerFilterId = MutableStateFlow<String?>(null)
    val selectedWorkerFilterId: StateFlow<String?> = _selectedWorkerFilterId.asStateFlow()

    private val _orderSearchQuery = MutableStateFlow("")
    val orderSearchQuery: StateFlow<String> = _orderSearchQuery.asStateFlow()

    private val _selectedMaterialCategory = MutableStateFlow<MaterialCategory?>(null)
    val selectedMaterialCategory: StateFlow<MaterialCategory?> = _selectedMaterialCategory.asStateFlow()

    private val _selectedPayrollWorkerId = MutableStateFlow<String?>(null)
    val selectedPayrollWorkerId: StateFlow<String?> = _selectedPayrollWorkerId.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(message: String) {
        _statusMessage.value = message
    }

    fun setStageFilter(stage: OrderStage?) {
        _selectedStageFilter.value = stage
    }

    fun setWorkerFilter(workerId: String?) {
        _selectedWorkerFilterId.value = workerId
    }

    fun setOrderSearchQuery(query: String) {
        _orderSearchQuery.value = query
    }

    fun setMaterialCategory(category: MaterialCategory?) {
        _selectedMaterialCategory.value = category
    }

    fun setPayrollWorkerFilter(workerId: String?) {
        _selectedPayrollWorkerId.value = workerId
    }

    fun createWorkOrder(order: WorkOrder, onSuccess: () -> Unit = {}) {
        runMutation("Order baru tersimpan", onSuccess) {
            repository.createWorkOrder(order).map { }
        }
    }

    fun updateWorkOrder(order: WorkOrder, onSuccess: () -> Unit = {}) {
        runMutation("Detail order diperbarui", onSuccess) {
            repository.updateWorkOrder(order)
        }
    }

    fun updateSurveyMeasurements(
        order: WorkOrder,
        widthCm: Double,
        heightCm: Double,
        gateModel: String,
        railType: String,
        openingSide: String,
        surveyNotes: String,
        locationPhotoBase64: String?,
        onSuccess: () -> Unit = {}
    ) {
        runMutation("Catatan ukuran survei tersimpan", onSuccess) {
            repository.updateSurveyMeasurements(
                order = order,
                widthCm = widthCm,
                heightCm = heightCm,
                gateModel = gateModel,
                railType = railType,
                openingSide = openingSide,
                surveyNotes = surveyNotes,
                locationPhotoBase64 = locationPhotoBase64
            )
        }
    }

    fun submitProgressReport(
        order: WorkOrder,
        newStage: OrderStage,
        workerName: String,
        note: String,
        photoBase64: String?,
        onSuccess: () -> Unit = {}
    ) {
        runMutation("Laporan progres tersimpan", onSuccess) {
            repository.submitProgressReport(order, newStage, workerName, note, photoBase64)
        }
    }

    fun deleteWorkOrder(orderId: String, onSuccess: () -> Unit = {}) {
        runMutation("Order dihapus", onSuccess) {
            repository.deleteWorkOrder(orderId)
        }
    }

    fun saveWorker(worker: Worker, onSaved: (Worker) -> Unit = {}) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.saveWorker(worker)
            _isMutating.value = false
            if (result.isSuccess) {
                _statusMessage.value = "Data pegawai tersimpan"
                onSaved(result.getOrThrow())
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan pegawai."
            }
        }
    }

    fun deleteWorker(workerId: String) {
        runMutation("Pegawai dihapus") {
            repository.deleteWorker(workerId)
        }
    }

    fun saveMaterial(item: MaterialItem, onSuccess: () -> Unit = {}) {
        runMutation("Stok bahan tersimpan", onSuccess) {
            repository.saveMaterial(item).map { }
        }
    }

    fun adjustMaterialQuantity(item: MaterialItem, delta: Double) {
        val nextQty = (item.quantity + delta).coerceAtLeast(0.0)
        viewModelScope.launch {
            val result = repository.adjustMaterialQuantity(item.id, nextQty)
            if (result.isFailure) {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui stok"
            }
        }
    }

    fun deleteMaterial(materialId: String) {
        runMutation("Bahan dihapus dari daftar stok") {
            repository.deleteMaterial(materialId)
        }
    }

    fun addPayrollEntry(entry: PayrollEntry, onSuccess: () -> Unit = {}) {
        runMutation("Catatan upah/kasbon tersimpan", onSuccess) {
            repository.addPayrollEntry(entry).map { }
        }
    }

    fun settlePayrollEntry(entryId: String) {
        runMutation("Status ditandai Lunas & tercatat di Keuangan") {
            repository.settlePayrollEntry(entryId)
        }
    }

    fun deletePayrollEntry(entryId: String) {
        runMutation("Catatan upah dihapus") {
            repository.deletePayrollEntry(entryId)
        }
    }

    fun saveFinanceTransaction(
        tx: FinanceTransaction,
        stockDeltaForMaterial: Double = 0.0,
        onSuccess: () -> Unit = {}
    ) {
        val msg = if (tx.id.isBlank()) "Transaksi keuangan tersimpan" else "Transaksi keuangan diperbarui"
        runMutation(msg, onSuccess) {
            repository.saveFinanceTransaction(tx, stockDeltaForMaterial).map { }
        }
    }

    fun deleteFinanceTransaction(transactionId: String) {
        runMutation("Transaksi keuangan dihapus") {
            repository.deleteFinanceTransaction(transactionId)
        }
    }

    suspend fun buildBackupSnapshot(): Result<GateBackupSnapshot> =
        repository.createBackupSnapshot()

    fun restoreBackupSnapshot(snapshot: GateBackupSnapshot, onSuccess: () -> Unit = {}) {
        runMutation("Backup berhasil dipulihkan", onSuccess) {
            repository.restoreBackupSnapshot(snapshot)
        }
    }

    fun seedStarterData() {
        runMutation("Contoh data bengkel dimuat") {
            repository.seedStarterWorkshopData()
        }
    }

    private fun runMutation(
        successMsg: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = block()
            _isMutating.value = false
            if (result.isSuccess) {
                _statusMessage.value = successMsg
                onSuccess()
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Operasi gagal."
            }
        }
    }
}
