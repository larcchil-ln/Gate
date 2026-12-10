package com.example.data

import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.model.OrderStage
import com.example.model.PayScheme
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.ProgressReport
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GateRepository(private val dao: GateDao) {

    fun observeWorkers(): Flow<List<Worker>> = dao.observeWorkers()
    fun observeWorkOrders(): Flow<List<WorkOrder>> = dao.observeWorkOrders()
    fun observeProgressReports(): Flow<List<ProgressReport>> = dao.observeProgressReports()
    fun observeMaterials(): Flow<List<MaterialItem>> = dao.observeMaterials()
    fun observePayrollEntries(): Flow<List<PayrollEntry>> = dao.observePayrollEntries()

    suspend fun saveWorker(worker: Worker): Result<String> = safeRun {
        val cleanName = worker.name.trim().take(60)
        require(cleanName.isNotEmpty()) { "Nama pegawai wajib diisi." }
        val now = System.currentTimeMillis()
        val id = worker.id.ifBlank { UUID.randomUUID().toString() }
        val entity = worker.copy(
            id = id,
            name = cleanName,
            role = WorkerRole.fromRaw(worker.role).name,
            phone = worker.phone.trim().take(25),
            payScheme = PayScheme.fromRaw(worker.payScheme).name,
            baseRate = worker.baseRate.coerceIn(0L, 100_000_000L),
            createdAt = if (worker.id.isBlank()) now else worker.createdAt,
            updatedAt = now
        )
        dao.upsertWorker(entity)
        id
    }

    suspend fun deleteWorker(workerId: String): Result<Unit> = safeRun {
        dao.deleteWorkerById(workerId)
    }

    suspend fun createWorkOrder(order: WorkOrder): Result<String> = safeRun {
        val cleanCustomer = order.customerName.trim().take(80)
        val cleanAddress = order.address.trim().take(200)
        require(cleanCustomer.isNotEmpty()) { "Nama pelanggan atau proyek wajib diisi." }
        require(cleanAddress.isNotEmpty()) { "Alamat lokasi wajib diisi." }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val code = order.orderCode.trim().ifEmpty {
            "FG-${(now % 900 + 100)}"
        }.take(24)

        val entity = order.copy(
            id = id,
            orderCode = code,
            customerName = cleanCustomer,
            customerPhone = order.customerPhone.trim().take(25),
            address = cleanAddress,
            stage = OrderStage.fromRaw(order.stage).name,
            assigneeName = order.assigneeName.trim().ifEmpty { "Tim Bengkel" }.take(60),
            targetDate = order.targetDate.trim().take(30),
            widthCm = order.widthCm.coerceIn(0.0, 5000.0),
            heightCm = order.heightCm.coerceIn(0.0, 2000.0),
            gateModel = order.gateModel.trim().ifEmpty { "Standar 0.5mm" }.take(80),
            railType = order.railType.trim().ifEmpty { "Rel Tanam" }.take(50),
            openingSide = order.openingSide.trim().ifEmpty { "Tengah (2 Arah)" }.take(50),
            surveyNotes = order.surveyNotes.trim().take(500),
            latestProgressNote = order.latestProgressNote.trim().take(300),
            createdAt = now,
            updatedAt = now
        )
        dao.upsertWorkOrder(entity)
        id
    }

    suspend fun updateWorkOrder(order: WorkOrder): Result<Unit> = safeRun {
        val cleanCustomer = order.customerName.trim().take(80)
        val cleanAddress = order.address.trim().take(200)
        require(cleanCustomer.isNotEmpty()) { "Nama pelanggan wajib diisi." }
        require(cleanAddress.isNotEmpty()) { "Alamat wajib diisi." }

        dao.upsertWorkOrder(
            order.copy(
                orderCode = order.orderCode.trim().ifEmpty { "FG-001" }.take(24),
                customerName = cleanCustomer,
                customerPhone = order.customerPhone.trim().take(25),
                address = cleanAddress,
                stage = OrderStage.fromRaw(order.stage).name,
                assigneeName = order.assigneeName.trim().ifEmpty { "Tim Bengkel" }.take(60),
                targetDate = order.targetDate.trim().take(30),
                widthCm = order.widthCm.coerceIn(0.0, 5000.0),
                heightCm = order.heightCm.coerceIn(0.0, 2000.0),
                gateModel = order.gateModel.trim().ifEmpty { "Standar 0.5mm" }.take(80),
                railType = order.railType.trim().ifEmpty { "Rel Tanam" }.take(50),
                openingSide = order.openingSide.trim().ifEmpty { "Tengah (2 Arah)" }.take(50),
                surveyNotes = order.surveyNotes.trim().take(500),
                latestProgressNote = order.latestProgressNote.trim().take(300),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSurveyMeasurements(
        order: WorkOrder,
        widthCm: Double,
        heightCm: Double,
        gateModel: String,
        railType: String,
        openingSide: String,
        surveyNotes: String,
        locationPhotoBase64: String?
    ): Result<Unit> = safeRun {
        dao.upsertWorkOrder(
            order.copy(
                widthCm = widthCm.coerceIn(0.0, 5000.0),
                heightCm = heightCm.coerceIn(0.0, 2000.0),
                gateModel = gateModel.trim().ifEmpty { "Standar 0.5mm" }.take(80),
                railType = railType.trim().ifEmpty { "Rel Tanam" }.take(50),
                openingSide = openingSide.trim().ifEmpty { "Tengah (2 Arah)" }.take(50),
                surveyNotes = surveyNotes.trim().take(500),
                locationPhotoBase64 = locationPhotoBase64,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitProgressReport(
        order: WorkOrder,
        newStage: OrderStage,
        workerName: String,
        note: String,
        photoBase64: String?
    ): Result<Unit> = safeRun {
        val cleanNote = note.trim().take(500)
        require(cleanNote.isNotEmpty()) { "Catatan progres wajib diisi." }
        val cleanWorker = workerName.trim().ifEmpty { order.assigneeName }.ifEmpty { "Tim Bengkel" }.take(60)
        val now = System.currentTimeMillis()

        val report = ProgressReport(
            id = UUID.randomUUID().toString(),
            orderId = order.id,
            orderTitle = order.customerName,
            workerName = cleanWorker,
            stage = newStage.name,
            note = cleanNote,
            photoBase64 = photoBase64,
            createdAt = now,
            updatedAt = now
        )
        val updatedOrder = order.copy(
            stage = newStage.name,
            latestProgressNote = cleanNote.take(300),
            updatedAt = now
        )
        dao.submitProgressAndAdvanceOrder(updatedOrder, report)
    }

    suspend fun deleteWorkOrder(orderId: String): Result<Unit> = safeRun {
        dao.deleteOrderWithReports(orderId)
    }

    suspend fun saveMaterial(item: MaterialItem): Result<String> = safeRun {
        val cleanName = item.name.trim().take(80)
        val cleanUnit = item.unit.trim().take(24)
        require(cleanName.isNotEmpty()) { "Nama bahan wajib diisi." }
        require(cleanUnit.isNotEmpty()) { "Satuan wajib diisi." }

        val now = System.currentTimeMillis()
        val id = item.id.ifBlank { UUID.randomUUID().toString() }
        dao.upsertMaterial(
            item.copy(
                id = id,
                name = cleanName,
                category = MaterialCategory.fromRaw(item.category).name,
                quantity = item.quantity.coerceIn(0.0, 1_000_000.0),
                minThreshold = item.minThreshold.coerceIn(0.0, 100_000.0),
                unit = cleanUnit,
                storageLocation = item.storageLocation.trim().take(60),
                createdAt = if (item.id.isBlank()) now else item.createdAt,
                updatedAt = now
            )
        )
        id
    }

    suspend fun adjustMaterialQuantity(materialId: String, newQuantity: Double): Result<Unit> = safeRun {
        dao.updateMaterialQuantity(
            materialId = materialId,
            quantity = newQuantity.coerceIn(0.0, 1_000_000.0),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteMaterial(materialId: String): Result<Unit> = safeRun {
        dao.deleteMaterialById(materialId)
    }

    suspend fun addPayrollEntry(entry: PayrollEntry): Result<String> = safeRun {
        require(entry.workerId.isNotBlank()) { "Pilih pegawai terlebih dahulu." }
        require(entry.amount > 0L) { "Nominal harus lebih dari 0." }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertPayrollEntry(
            entry.copy(
                id = id,
                entryType = PayrollEntryType.fromRaw(entry.entryType).name,
                amount = entry.amount.coerceIn(1L, 1_000_000_000L),
                createdAt = now,
                updatedAt = now
            )
        )
        id
    }

    suspend fun settlePayrollEntry(entryId: String): Result<Unit> = safeRun {
        dao.markPayrollSettled(entryId, System.currentTimeMillis())
    }

    suspend fun deletePayrollEntry(entryId: String): Result<Unit> = safeRun {
        dao.deletePayrollEntryById(entryId)
    }

    suspend fun seedStarterWorkshopData(): Result<Unit> = safeRun {
        val now = System.currentTimeMillis()
        val w1 = Worker(id = UUID.randomUUID().toString(), name = "Pak Budi Santoso", role = WorkerRole.LAS.name, phone = "0812-8830-1122", payScheme = PayScheme.HARIAN.name, baseRate = 180000L, createdAt = now, updatedAt = now)
        val w2 = Worker(id = UUID.randomUUID().toString(), name = "Mas Andi Wijaya", role = WorkerRole.POTONG.name, phone = "0857-2211-9045", payScheme = PayScheme.BORONGAN.name, baseRate = 95000L, createdAt = now, updatedAt = now)
        val w3 = Worker(id = UUID.randomUUID().toString(), name = "Pak Hendra Kusuma", role = WorkerRole.PASANG.name, phone = "0813-4455-7788", payScheme = PayScheme.HARIAN.name, baseRate = 175000L, createdAt = now, updatedAt = now)
        dao.insertWorkers(listOf(w1, w2, w3))

        val o1 = WorkOrder(
            id = UUID.randomUUID().toString(),
            orderCode = "FG-201",
            customerName = "Ruko Ibu Sari",
            customerPhone = "0812-9001-3344",
            address = "Jl. Raya Kalimalang No. 88, Bekasi Timur",
            stage = OrderStage.SURVEI.name,
            assigneeId = w3.id,
            assigneeName = w3.name,
            targetDate = "12 Des 2026",
            widthCm = 360.0,
            heightCm = 265.0,
            gateModel = "Super 0.8mm",
            railType = "Rel Tanam",
            openingSide = "Tengah (2 Arah)",
            surveyNotes = "Lantai keramik, perlu bobok 3 cm untuk rel tanam. Ruang tumpuk kiri-kanan masing-masing 32 cm.",
            latestProgressNote = "Menunggu konfirmasi akhir warna cat dari pemilik.",
            createdAt = now - 4000,
            updatedAt = now - 4000
        )
        val o2 = WorkOrder(
            id = UUID.randomUUID().toString(),
            orderCode = "FG-202",
            customerName = "Toko Berkah Jaya",
            customerPhone = "0813-7766-1200",
            address = "Pasar Baru Blok C-14, Tangerang",
            stage = OrderStage.POTONG.name,
            assigneeId = w2.id,
            assigneeName = w2.name,
            targetDate = "13 Des 2026",
            widthCm = 420.0,
            heightCm = 280.0,
            gateModel = "Extra Heavy 1.2mm",
            railType = "Rel Siku Tempel",
            openingSide = "Kanan",
            surveyNotes = "Tembok kanan kolom beton kokoh, tinggi plint 8 cm. Pakai plat daun 1.2mm.",
            latestProgressNote = "Pemotongan UNP & silangan gunting selesai 70%.",
            createdAt = now - 3000,
            updatedAt = now - 3000
        )
        val o3 = WorkOrder(
            id = UUID.randomUUID().toString(),
            orderCode = "FG-203",
            customerName = "Gudang CV Mandiri",
            customerPhone = "0811-2233-4455",
            address = "Kawasan Industri Jababeka Tahap II",
            stage = OrderStage.LAS.name,
            assigneeId = w1.id,
            assigneeName = w1.name,
            targetDate = "14 Des 2026",
            widthCm = 540.0,
            heightCm = 310.0,
            gateModel = "Extra Heavy 1.2mm",
            railType = "Rel Tanam Heavy",
            openingSide = "Tengah (2 Arah)",
            surveyNotes = "Pintu tinggi 3.1m, wajib tambah engsel tengah & roda bearing double.",
            latestProgressNote = "Rangka silangan sedang dilas penuh & gerinda halus.",
            createdAt = now - 2000,
            updatedAt = now - 2000
        )
        val o4 = WorkOrder(
            id = UUID.randomUUID().toString(),
            orderCode = "FG-204",
            customerName = "Klinik Pratama Sehat",
            customerPhone = "0856-9876-5432",
            address = "Jl. Margonda Raya No. 210, Depok",
            stage = OrderStage.PASANG.name,
            assigneeId = w3.id,
            assigneeName = w3.name,
            targetDate = "11 Des 2026",
            widthCm = 310.0,
            heightCm = 245.0,
            gateModel = "Standar 0.5mm",
            railType = "Rel Tanam",
            openingSide = "Kiri",
            surveyNotes = "Cat epoxy abu-abu doff, kunci silinder dua sisi.",
            latestProgressNote = "Tim di lokasi pasang rel bawah dan penyetelan roda.",
            createdAt = now - 1000,
            updatedAt = now - 1000
        )
        dao.insertWorkOrders(listOf(o1, o2, o3, o4))

        dao.insertProgressReports(
            listOf(
                ProgressReport(
                    id = UUID.randomUUID().toString(),
                    orderId = o3.id,
                    orderTitle = o3.customerName,
                    workerName = w1.name,
                    stage = OrderStage.LAS.name,
                    note = "Rangka silangan kiri-kanan selesai dilas. Lanjut pasang daun plat besok pagi.",
                    createdAt = now - 2000,
                    updatedAt = now - 2000
                ),
                ProgressReport(
                    id = UUID.randomUUID().toString(),
                    orderId = o4.id,
                    orderTitle = o4.customerName,
                    workerName = w3.name,
                    stage = OrderStage.PASANG.name,
                    note = "Rel bawah sudah ditanam rata waterpass, pintu terpasang dan uji geser lancar.",
                    createdAt = now - 1000,
                    updatedAt = now - 1000
                )
            )
        )

        dao.insertMaterials(
            listOf(
                MaterialItem(id = UUID.randomUUID().toString(), name = "Hollow 4x4 Galvanis 1.4mm", category = MaterialCategory.BESI_HOLLOW.name, quantity = 4.0, minThreshold = 8.0, unit = "batang", storageLocation = "Rak Besi A1", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "UNP 40 Rel Bawah", category = MaterialCategory.REL.name, quantity = 14.0, minThreshold = 6.0, unit = "batang", storageLocation = "Rak Rel B2", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Roda Bearing Super 60mm", category = MaterialCategory.RODA.name, quantity = 10.0, minThreshold = 15.0, unit = "pcs", storageLocation = "Loker Sparepart 1", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Cat Epoxy Abu-Abu 5Kg", category = MaterialCategory.CAT.name, quantity = 2.0, minThreshold = 3.0, unit = "kaleng", storageLocation = "Gudang Cat", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Daun Plat Folding 0.8mm", category = MaterialCategory.DAUN_PLAT.name, quantity = 28.0, minThreshold = 10.0, unit = "lembar", storageLocation = "Rak Tengah", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Kunci Silinder Set", category = MaterialCategory.KUNCI_AKSESORIS.name, quantity = 12.0, minThreshold = 4.0, unit = "set", storageLocation = "Loker Sparepart 2", createdAt = now, updatedAt = now)
            )
        )

        dao.insertPayrollEntries(
            listOf(
                PayrollEntry(id = UUID.randomUUID().toString(), workerId = w1.id, workerName = w1.name, entryType = PayrollEntryType.UPAH_HARIAN.name, amount = 900000L, quantityLabel = "5 hari × Rp 180.000", orderRefTitle = "Gudang CV Mandiri", note = "Upah mingguan bengkel", settled = false, dateLabel = "10 Des 2026", createdAt = now - 3000, updatedAt = now - 3000),
                PayrollEntry(id = UUID.randomUUID().toString(), workerId = w1.id, workerName = w1.name, entryType = PayrollEntryType.KASBON.name, amount = 250000L, quantityLabel = "Kasbon tunai", orderRefTitle = "", note = "Keperluan keluarga", settled = false, dateLabel = "08 Des 2026", createdAt = now - 2000, updatedAt = now - 2000),
                PayrollEntry(id = UUID.randomUUID().toString(), workerId = w2.id, workerName = w2.name, entryType = PayrollEntryType.UPAH_BORONGAN.name, amount = 1117200L, quantityLabel = "11.76 m² × Rp 95.000", orderRefTitle = "Toko Berkah Jaya", note = "Borongan potong & rakit", settled = false, dateLabel = "10 Des 2026", createdAt = now - 1000, updatedAt = now - 1000),
                PayrollEntry(id = UUID.randomUUID().toString(), workerId = w3.id, workerName = w3.name, entryType = PayrollEntryType.UPAH_HARIAN.name, amount = 700000L, quantityLabel = "4 hari × Rp 175.000", orderRefTitle = "Klinik Pratama Sehat", note = "Survei & pemasangan lapangan", settled = false, dateLabel = "10 Des 2026", createdAt = now, updatedAt = now)
            )
        )
    }

    private inline fun <T> safeRun(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
