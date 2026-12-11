package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class OrderStage(val label: String, val shortLabel: String, val stepIndex: Int) {
    SURVEI("Survei Lokasi", "Survei", 0),
    POTONG("Potong Bahan", "Potong", 1),
    LAS("Las & Rakit", "Las", 2),
    PASANG("Pemasangan", "Pasang", 3),
    SELESAI("Selesai", "Selesai", 4);

    fun nextStageOrNull(): OrderStage? = when (this) {
        SURVEI -> POTONG
        POTONG -> LAS
        LAS -> PASANG
        PASANG -> SELESAI
        SELESAI -> null
    }

    companion object {
        fun fromRaw(raw: String): OrderStage =
            entries.firstOrNull { it.name == raw } ?: SURVEI
    }
}

enum class WorkerRole(val label: String) {
    SURVEI("Tim Survei"),
    POTONG("Potong Bahan"),
    LAS("Tukang Las"),
    PASANG("Tim Pasang"),
    MANDOR("Mandor Bengkel");

    companion object {
        fun fromRaw(raw: String): WorkerRole =
            entries.firstOrNull { it.name == raw } ?: LAS
    }
}

enum class PayScheme(val label: String) {
    HARIAN("Harian"),
    BORONGAN("Borongan");

    companion object {
        fun fromRaw(raw: String): PayScheme =
            entries.firstOrNull { it.name == raw } ?: HARIAN
    }
}

enum class MaterialCategory(val label: String) {
    BESI_HOLLOW("Besi Hollow"),
    REL("Rel & UNP"),
    RODA("Roda & Bearing"),
    CAT("Cat & Thinner"),
    DAUN_PLAT("Daun Plat"),
    KUNCI_AKSESORIS("Kunci & Aksesoris"),
    LAINNYA("Lainnya");

    companion object {
        fun fromRaw(raw: String): MaterialCategory =
            entries.firstOrNull { it.name == raw } ?: LAINNYA
    }
}

enum class PayrollEntryType(val label: String) {
    UPAH_HARIAN("Upah Harian"),
    UPAH_BORONGAN("Upah Borongan"),
    KASBON("Kasbon"),
    BAYAR_KASBON("Kembalikan Kasbon (Tunai)");

    companion object {
        fun fromRaw(raw: String): PayrollEntryType =
            entries.firstOrNull { it.name == raw } ?: UPAH_HARIAN
    }
}

enum class FinanceType(val label: String) {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    companion object {
        fun fromRaw(raw: String): FinanceType =
            entries.firstOrNull { it.name == raw } ?: PEMASUKAN
    }
}

enum class FinanceCategory(val label: String, val type: FinanceType) {
    // Pemasukan
    DP_PELANGGAN("DP Pelanggan", FinanceType.PEMASUKAN),
    PEMBAYARAN_PEKERJAAN("Pembayaran Pekerjaan", FinanceType.PEMASUKAN),
    PELUNASAN_ORDER("Pelunasan Order", FinanceType.PEMASUKAN),
    PENJUALAN_BAHAN("Penjualan Bahan", FinanceType.PEMASUKAN),
    PEMASUKAN_LAINNYA("Pemasukan Lainnya", FinanceType.PEMASUKAN),

    // Pengeluaran
    PEMBELIAN_BAHAN("Pembelian Bahan", FinanceType.PENGELUARAN),
    TRANSPORTASI_BENSIN("Transportasi & Bensin", FinanceType.PENGELUARAN),
    LISTRIK_AIR("Listrik & Air", FinanceType.PENGELUARAN),
    KONSUMSI_PEGAWAI("Konsumsi Pegawai", FinanceType.PENGELUARAN),
    OPERASIONAL_BENGKEL("Operasional Bengkel", FinanceType.PENGELUARAN),
    UPAH_PEGAWAI("Upah Pegawai", FinanceType.PENGELUARAN),
    BIAYA_LAINNYA("Biaya Lainnya", FinanceType.PENGELUARAN);

    companion object {
        fun fromRaw(raw: String): FinanceCategory =
            entries.firstOrNull { it.name == raw } ?: PEMASUKAN_LAINNYA

        fun incomeCategories(): List<FinanceCategory> =
            entries.filter { it.type == FinanceType.PEMASUKAN }

        fun expenseCategories(): List<FinanceCategory> =
            entries.filter { it.type == FinanceType.PENGELUARAN }
    }
}

enum class PaymentMethod(val label: String) {
    TUNAI("Tunai"),
    TRANSFER_BANK("Transfer Bank"),
    QRIS("QRIS"),
    LAINNYA("Lainnya");

    companion object {
        fun fromRaw(raw: String): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: TUNAI
    }
}

enum class ReportPeriod(val label: String) {
    HARIAN("Harian"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan"),
    TAHUNAN("Tahunan")
}

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val role: String = WorkerRole.LAS.name,
    val phone: String = "",
    val payScheme: String = PayScheme.HARIAN.name,
    val baseRate: Long = 150000L,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val roleEnum: WorkerRole get() = WorkerRole.fromRaw(role)
    val paySchemeEnum: PayScheme get() = PayScheme.fromRaw(payScheme)
}

@Entity(tableName = "work_orders")
data class WorkOrder(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val orderCode: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val stage: String = OrderStage.SURVEI.name,
    val assigneeId: String = "",
    val assigneeName: String = "Tim Bengkel",
    val projectLeadId: String = "",
    val projectLeadName: String = "",
    val teamWorkerIds: String = "",
    val teamWorkerNames: String = "",
    val targetDate: String = "",
    val widthCm: Double = 0.0,
    val heightCm: Double = 0.0,
    val gateModel: String = "Standar 0.5mm",
    val railType: String = "Rel Tanam",
    val openingSide: String = "Tengah (2 Arah)",
    val surveyNotes: String = "",
    val locationPhotoBase64: String? = null,
    val latestProgressNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val stageEnum: OrderStage get() = OrderStage.fromRaw(stage)
    val areaSqMeters: Double get() = (widthCm / 100.0) * (heightCm / 100.0)
    // Pemegang proyek = pemberi job / pemimpin kerjaan (bukan pegawai bengkel), hanya berupa nama.
    val effectiveLeadName: String get() = projectLeadName.trim()
    val leadDisplay: String get() = effectiveLeadName.ifBlank { "-" }

    // Tim pekerja = pegawai bengkel yang mengerjakan. assigneeId hanya fallback data lama.
    val teamWorkerIdList: List<String>
        get() = teamWorkerIds.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOfNotNull(assigneeId.takeIf { it.isNotBlank() }) }
    val teamWorkerNameList: List<String>
        get() = teamWorkerNames.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty {
                listOfNotNull(
                    assigneeName.takeIf { assigneeId.isNotBlank() && it.isNotBlank() && it != "Tim Bengkel" }
                )
            }
    val locationPhotos: List<String>
        get() = com.example.util.PhotoEncodingHelper.decodePhotoList(locationPhotoBase64)

    fun involvesWorker(workerId: String): Boolean =
        workerId.isNotBlank() && teamWorkerIdList.contains(workerId)
}

@Entity(tableName = "progress_reports")
data class ProgressReport(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val orderId: String = "",
    val orderTitle: String = "",
    val workerName: String = "",
    val stage: String = OrderStage.SURVEI.name,
    val note: String = "",
    val photoBase64: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val stageEnum: OrderStage get() = OrderStage.fromRaw(stage)
    val photos: List<String>
        get() = com.example.util.PhotoEncodingHelper.decodePhotoList(photoBase64)
}

@Entity(tableName = "materials")
data class MaterialItem(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = MaterialCategory.BESI_HOLLOW.name,
    val quantity: Double = 0.0,
    val minThreshold: Double = 5.0,
    val unit: String = "batang",
    val storageLocation: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: MaterialCategory get() = MaterialCategory.fromRaw(category)
    val lowStock: Boolean get() = quantity <= minThreshold
}

@Entity(tableName = "payroll_entries")
data class PayrollEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val workerId: String = "",
    val workerName: String = "",
    val entryType: String = PayrollEntryType.UPAH_HARIAN.name,
    val amount: Long = 0L,
    val quantityLabel: String = "",
    val orderId: String = "",
    val orderRefTitle: String = "",
    val note: String = "",
    val settled: Boolean = false,
    val dateLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val typeEnum: PayrollEntryType get() = PayrollEntryType.fromRaw(entryType)
}

@Entity(tableName = "finance_transactions")
data class FinanceTransaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String = FinanceType.PEMASUKAN.name,
    val category: String = FinanceCategory.DP_PELANGGAN.name,
    val amount: Long = 0L,
    val transactionDateMillis: Long = System.currentTimeMillis(),
    val paymentMethod: String = PaymentMethod.TUNAI.name,
    val orderId: String = "",
    val orderCode: String = "",
    val orderTitle: String = "",
    val materialId: String = "",
    val materialName: String = "",
    val linkedPayrollId: String = "",
    val note: String = "",
    val proofPhotoBase64: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val typeEnum: FinanceType get() = FinanceType.fromRaw(type)
    val categoryEnum: FinanceCategory get() = FinanceCategory.fromRaw(category)
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
}

data class WorkerPayrollSummary(
    val worker: Worker,
    val totalEarned: Long,
    val totalKasbon: Long,
    val totalKasbonRepaid: Long,
    val netTakeHome: Long,
    val unsettledCount: Int,
    val activeAssignedOrderCount: Int = 0
) {
    val activeKasbonBalance: Long get() = (totalKasbon - totalKasbonRepaid).coerceAtLeast(0L)
}

data class ProjectFinanceSummary(
    val order: WorkOrder,
    val customerPayments: Long,
    val materialCosts: Long,
    val laborCosts: Long,
    val operationalCosts: Long
) {
    val totalCosts: Long get() = materialCosts + laborCosts + operationalCosts
    val profit: Long get() = customerPayments - totalCosts
    val transactionCount: Int get() = 0 // derived separately if needed
}

data class ExpenseCategoryBreakdown(
    val category: FinanceCategory,
    val amount: Long,
    val percentage: Float
)

data class FinanceChartBar(
    val label: String,
    val income: Long,
    val expense: Long
)

data class GateBackupSnapshot(
    val workers: List<Worker>,
    val workOrders: List<WorkOrder>,
    val progressReports: List<ProgressReport>,
    val materials: List<MaterialItem>,
    val payrollEntries: List<PayrollEntry>,
    val financeTransactions: List<FinanceTransaction>
)
