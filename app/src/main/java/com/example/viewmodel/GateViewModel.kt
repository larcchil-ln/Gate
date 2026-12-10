package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GateRepository
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.model.OrderStage
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.ProgressReport
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerPayrollSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GateWorkspaceData(
    val workers: List<Worker> = emptyList(),
    val workOrders: List<WorkOrder> = emptyList(),
    val progressReports: List<ProgressReport> = emptyList(),
    val materials: List<MaterialItem> = emptyList(),
    val payrollEntries: List<PayrollEntry> = emptyList()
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
            WorkerPayrollSummary(
                worker = worker,
                totalEarned = earned,
                totalKasbon = kasbon,
                totalKasbonRepaid = repaid,
                netTakeHome = earned - activeKasbon,
                unsettledCount = entries.count { !it.settled }
            )
        }
}

class GateViewModel(
    private val repository: GateRepository
) : ViewModel() {

    val workspaceState: StateFlow<GateWorkspaceData> = combine(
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

    fun saveWorker(worker: Worker, onSuccess: () -> Unit = {}) {
        runMutation("Data pegawai tersimpan", onSuccess) {
            repository.saveWorker(worker).map { }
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
        runMutation("Status ditandai Lunas") {
            repository.settlePayrollEntry(entryId)
        }
    }

    fun deletePayrollEntry(entryId: String) {
        runMutation("Catatan upah dihapus") {
            repository.deletePayrollEntry(entryId)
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
