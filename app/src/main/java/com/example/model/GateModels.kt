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
    BAYAR_KASBON("Potong/Bayar Kasbon");

    companion object {
        fun fromRaw(raw: String): PayrollEntryType =
            entries.firstOrNull { it.name == raw } ?: UPAH_HARIAN
    }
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
    val orderRefTitle: String = "",
    val note: String = "",
    val settled: Boolean = false,
    val dateLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val typeEnum: PayrollEntryType get() = PayrollEntryType.fromRaw(entryType)
}

data class WorkerPayrollSummary(
    val worker: Worker,
    val totalEarned: Long,
    val totalKasbon: Long,
    val totalKasbonRepaid: Long,
    val netTakeHome: Long,
    val unsettledCount: Int
) {
    val activeKasbonBalance: Long get() = (totalKasbon - totalKasbonRepaid).coerceAtLeast(0L)
}
