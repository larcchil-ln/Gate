package com.example.data

import com.example.model.FinanceCategory
import com.example.model.FinanceTransaction
import com.example.model.FinanceType
import com.example.model.GateBackupSnapshot
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.model.OrderStage
import com.example.model.PayScheme
import com.example.model.PaymentMethod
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
    fun observeFinanceTransactions(): Flow<List<FinanceTransaction>> = dao.observeFinanceTransactions()

    suspend fun saveWorker(worker: Worker): Result<Worker> = safeRun {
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
        entity
    }

    suspend fun deleteWorker(workerId: String): Result<Unit> = safeRun {
        dao.deleteWorkerById(workerId)
    }

    suspend fun createWorkOrder(order: WorkOrder): Result<String> = safeRun {
        val cleanCustomer = order.customerName.trim().take(80)
        val cleanAddress = order.address.trim().take(200)
        require(cleanCustomer.isNotEmpty()) { "Nama pelanggan atau proyek wajib diisi." }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val code = order.orderCode.trim().ifEmpty {
            "FG-${(now % 900 + 100)}"
        }.take(24)

        // Pemegang proyek hanya nama (pemberi job), tidak terhubung ke data pegawai.
        val leadName = order.projectLeadName.trim().take(60)
        val teamIds = order.teamWorkerIds.trim()
        val teamNames = order.teamWorkerNames.trim()
        val resolvedAssigneeName = teamNames.ifEmpty { "Tim Bengkel" }.take(60)

        val entity = order.copy(
            id = id,
            orderCode = code,
            customerName = cleanCustomer,
            customerPhone = order.customerPhone.trim().take(25),
            address = cleanAddress,
            stage = OrderStage.fromRaw(order.stage).name,
            assigneeId = "",
            assigneeName = resolvedAssigneeName,
            projectLeadId = "",
            projectLeadName = leadName,
            teamWorkerIds = teamIds,
            teamWorkerNames = teamNames,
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

        // Pemegang proyek hanya nama (pemberi job), tidak terhubung ke data pegawai.
        val leadName = order.projectLeadName.trim().take(60)
        val teamIds = order.teamWorkerIds.trim()
        val teamNames = order.teamWorkerNames.trim()
        val resolvedAssigneeName = teamNames.ifEmpty { "Tim Bengkel" }.take(60)

        dao.upsertWorkOrder(
            order.copy(
                orderCode = order.orderCode.trim().ifEmpty { "FG-001" }.take(24),
                customerName = cleanCustomer,
                customerPhone = order.customerPhone.trim().take(25),
                address = cleanAddress,
                stage = OrderStage.fromRaw(order.stage).name,
                assigneeId = "",
                assigneeName = resolvedAssigneeName,
                projectLeadId = "",
                projectLeadName = leadName,
                teamWorkerIds = teamIds,
                teamWorkerNames = teamNames,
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
        val entryType = PayrollEntryType.fromRaw(entry.entryType)
        val cleanEntry = entry.copy(
            id = id,
            entryType = entryType.name,
            amount = entry.amount.coerceIn(1L, 1_000_000_000L),
            createdAt = now,
            updatedAt = now
        )
        dao.insertPayrollEntry(cleanEntry)

        // Sync cash-movement payroll types automatically (KASBON = cash out, BAYAR_KASBON = cash in)
        // Guarded by linkedPayrollId uniqueness to avoid duplicate finance transactions.
        if (entryType == PayrollEntryType.KASBON && dao.getFinanceByLinkedPayrollId(id) == null) {
            val linkedOrder = if (entry.orderId.isNotBlank()) dao.getWorkOrderById(entry.orderId) else null
            dao.upsertFinanceTransaction(
                FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PENGELUARAN.name,
                    category = FinanceCategory.UPAH_PEGAWAI.name,
                    amount = cleanEntry.amount,
                    transactionDateMillis = now,
                    paymentMethod = PaymentMethod.TUNAI.name,
                    orderId = linkedOrder?.id ?: "",
                    orderCode = linkedOrder?.orderCode ?: "",
                    orderTitle = linkedOrder?.customerName ?: entry.orderRefTitle,
                    linkedPayrollId = id,
                    note = "Kasbon ${entry.workerName}${if (entry.note.isNotBlank()) ": ${entry.note}" else ""}",
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else if (entryType == PayrollEntryType.BAYAR_KASBON && dao.getFinanceByLinkedPayrollId(id) == null) {
            dao.upsertFinanceTransaction(
                FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PEMASUKAN.name,
                    category = FinanceCategory.PEMASUKAN_LAINNYA.name,
                    amount = cleanEntry.amount,
                    transactionDateMillis = now,
                    paymentMethod = PaymentMethod.TUNAI.name,
                    linkedPayrollId = id,
                    note = "Pengembalian kasbon ${entry.workerName}${if (entry.note.isNotBlank()) ": ${entry.note}" else ""}",
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        id
    }

    suspend fun settlePayrollEntry(entryId: String): Result<Unit> = safeRun {
        val entry = dao.getPayrollEntryById(entryId) ?: return@safeRun
        if (entry.settled) return@safeRun

        val entryType = entry.typeEnum
        val isWage = entryType == PayrollEntryType.UPAH_HARIAN || entryType == PayrollEntryType.UPAH_BORONGAN

        var financeTx: FinanceTransaction? = null
        var kasbonDeduction: PayrollEntry? = null
        var alsoSettleIds: List<String> = emptyList()

        if (isWage && dao.getFinanceByLinkedPayrollId(entryId) == null) {
            val now = System.currentTimeMillis()

            // Kasbon yang uangnya sudah diserahkan lebih dulu (sudah tercatat sebagai pengeluaran kas)
            // dipotong dari upah ini, sehingga kas hanya berkurang sebesar sisa yang dibayarkan sekarang.
            val open = dao.getUnsettledPayrollByWorker(entry.workerId)
            val kasbonEntries = open.filter { it.typeEnum == PayrollEntryType.KASBON }
            val repaidEntries = open.filter { it.typeEnum == PayrollEntryType.BAYAR_KASBON }
            val outstanding = (kasbonEntries.sumOf { it.amount } - repaidEntries.sumOf { it.amount })
                .coerceAtLeast(0L)
            val deduction = minOf(outstanding, entry.amount)
            val cashOut = entry.amount - deduction

            if (deduction > 0L) {
                val fullyCleared = outstanding - deduction == 0L
                kasbonDeduction = PayrollEntry(
                    id = UUID.randomUUID().toString(),
                    workerId = entry.workerId,
                    workerName = entry.workerName,
                    entryType = PayrollEntryType.BAYAR_KASBON.name,
                    amount = deduction,
                    quantityLabel = "Dipotong dari upah",
                    orderId = entry.orderId,
                    orderRefTitle = entry.orderRefTitle,
                    note = "Potong kasbon dari ${entry.quantityLabel.ifBlank { "upah" }}",
                    settled = fullyCleared,
                    dateLabel = com.example.util.FormatUtils.formatDateMillis(now),
                    createdAt = now,
                    updatedAt = now
                )
                if (fullyCleared) {
                    alsoSettleIds = (kasbonEntries + repaidEntries).map { it.id }
                }
            }

            if (cashOut > 0L) {
                val linkedOrder = if (entry.orderId.isNotBlank()) dao.getWorkOrderById(entry.orderId) else null
                val deductionNote = if (deduction > 0L) {
                    " • dipotong kasbon ${com.example.util.FormatUtils.formatRupiah(deduction)}"
                } else ""
                financeTx = FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PENGELUARAN.name,
                    category = FinanceCategory.UPAH_PEGAWAI.name,
                    amount = cashOut,
                    transactionDateMillis = now,
                    paymentMethod = PaymentMethod.TUNAI.name,
                    orderId = linkedOrder?.id ?: entry.orderId,
                    orderCode = linkedOrder?.orderCode ?: "",
                    orderTitle = linkedOrder?.customerName ?: entry.orderRefTitle,
                    linkedPayrollId = entry.id,
                    note = "Upah ${entry.workerName} (${entry.quantityLabel})$deductionNote",
                    createdAt = now,
                    updatedAt = now
                )
            }
        }
        dao.settlePayrollAndSyncFinance(entryId, financeTx, kasbonDeduction, alsoSettleIds)
    }

    suspend fun deletePayrollEntry(entryId: String): Result<Unit> = safeRun {
        dao.deletePayrollAndLinkedFinance(entryId)
    }

    suspend fun saveFinanceTransaction(
        tx: FinanceTransaction,
        stockDeltaForMaterial: Double = 0.0
    ): Result<String> = safeRun {
        require(tx.amount > 0L) { "Nominal transaksi harus lebih dari Rp 0." }
        val now = System.currentTimeMillis()
        val id = tx.id.ifBlank { UUID.randomUUID().toString() }
        val category = FinanceCategory.fromRaw(tx.category)
        val resolvedType = category.type

        val linkedOrder = if (tx.orderId.isNotBlank()) dao.getWorkOrderById(tx.orderId) else null
        val linkedMat = if (tx.materialId.isNotBlank()) dao.getMaterialById(tx.materialId) else null

        val cleanTx = tx.copy(
            id = id,
            type = resolvedType.name,
            category = category.name,
            amount = tx.amount.coerceIn(1L, 100_000_000_000L),
            transactionDateMillis = tx.transactionDateMillis.takeIf { it > 0L } ?: now,
            paymentMethod = PaymentMethod.fromRaw(tx.paymentMethod).name,
            orderId = linkedOrder?.id ?: tx.orderId,
            orderCode = linkedOrder?.orderCode ?: tx.orderCode,
            orderTitle = linkedOrder?.customerName ?: tx.orderTitle,
            materialId = linkedMat?.id ?: tx.materialId,
            materialName = linkedMat?.name ?: tx.materialName,
            note = tx.note.trim().take(400),
            createdAt = if (tx.id.isBlank()) now else tx.createdAt,
            updatedAt = now
        )

        // Apply material stock delta ONLY on newly created material sale/purchase if requested
        val deltaToApply = if (tx.id.isBlank() && !cleanTx.materialId.isBlank()) {
            stockDeltaForMaterial
        } else {
            0.0
        }
        dao.saveFinanceAndAdjustStock(cleanTx, cleanTx.materialId.ifBlank { null }, deltaToApply)
        id
    }

    suspend fun deleteFinanceTransaction(transactionId: String): Result<Unit> = safeRun {
        dao.deleteFinanceTransactionById(transactionId)
    }

    suspend fun createBackupSnapshot(): Result<GateBackupSnapshot> = safeRun {
        GateBackupSnapshot(
            workers = dao.getAllWorkersOnce(),
            workOrders = dao.getAllWorkOrdersOnce(),
            progressReports = dao.getAllProgressReportsOnce(),
            materials = dao.getAllMaterialsOnce(),
            payrollEntries = dao.getAllPayrollEntriesOnce(),
            financeTransactions = dao.getAllFinanceTransactionsOnce()
        )
    }

    suspend fun restoreBackupSnapshot(snapshot: GateBackupSnapshot): Result<Unit> = safeRun {
        dao.restoreSnapshot(snapshot)
    }

    suspend fun seedStarterWorkshopData(): Result<Unit> = safeRun {
        val now = System.currentTimeMillis()
        val w1 = Worker(
            id = UUID.randomUUID().toString(),
            name = "Pak Budi Santoso",
            role = WorkerRole.LAS.name,
            phone = "0812-8830-1122",
            payScheme = PayScheme.HARIAN.name,
            baseRate = 180000L,
            createdAt = now,
            updatedAt = now
        )
        val w2 = Worker(
            id = UUID.randomUUID().toString(),
            name = "Mas Andi Wijaya",
            role = WorkerRole.PASANG.name,
            phone = "0857-2211-9045",
            payScheme = PayScheme.BORONGAN.name,
            baseRate = 95000L,
            createdAt = now,
            updatedAt = now
        )
        dao.insertWorkers(listOf(w1, w2))

        val sampleOrder = WorkOrder(
            id = UUID.randomUUID().toString(),
            orderCode = "FG-201",
            customerName = "Ruko Ibu Sari",
            customerPhone = "0812-9001-3344",
            address = "Jl. Raya Kalimalang No. 88, Bekasi Timur",
            stage = OrderStage.LAS.name,
            assigneeName = "${w1.name}, ${w2.name}",
            projectLeadName = "Ibu Sari",
            teamWorkerIds = "${w1.id},${w2.id}",
            teamWorkerNames = "${w1.name}, ${w2.name}",
            targetDate = "14 Des 2026",
            widthCm = 360.0,
            heightCm = 265.0,
            gateModel = "Super 0.8mm",
            railType = "Rel Tanam",
            openingSide = "Tengah (2 Arah)",
            surveyNotes = "Lantai keramik, perlu bobok 3 cm untuk rel tanam. Ruang tumpuk kiri-kanan masing-masing 32 cm.",
            latestProgressNote = "Rangka silangan kiri-kanan selesai dilas. Lanjut pasang daun plat besok pagi.",
            createdAt = now - 2000,
            updatedAt = now - 2000
        )
        dao.insertWorkOrders(listOf(sampleOrder))

        dao.insertProgressReports(
            listOf(
                ProgressReport(
                    id = UUID.randomUUID().toString(),
                    orderId = sampleOrder.id,
                    orderTitle = sampleOrder.customerName,
                    workerName = w1.name,
                    stage = OrderStage.LAS.name,
                    note = "Rangka silangan kiri-kanan selesai dilas rapi dan uji buka-tutup lancar.",
                    createdAt = now - 1000,
                    updatedAt = now - 1000
                )
            )
        )

        val hollow = MaterialItem(
            id = UUID.randomUUID().toString(),
            name = "Hollow 4x4 Galvanis 1.4mm",
            category = MaterialCategory.BESI_HOLLOW.name,
            quantity = 4.0,
            minThreshold = 8.0,
            unit = "batang",
            storageLocation = "Rak Besi A1",
            createdAt = now,
            updatedAt = now
        )
        dao.insertMaterials(
            listOf(
                hollow,
                MaterialItem(id = UUID.randomUUID().toString(), name = "UNP 40 Rel Bawah", category = MaterialCategory.REL.name, quantity = 14.0, minThreshold = 6.0, unit = "batang", storageLocation = "Rak Rel B2", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Roda Bearing Super 60mm", category = MaterialCategory.RODA.name, quantity = 10.0, minThreshold = 15.0, unit = "pcs", storageLocation = "Loker Sparepart 1", createdAt = now, updatedAt = now),
                MaterialItem(id = UUID.randomUUID().toString(), name = "Cat Epoxy Abu-Abu 5Kg", category = MaterialCategory.CAT.name, quantity = 5.0, minThreshold = 3.0, unit = "kaleng", storageLocation = "Gudang Cat", createdAt = now, updatedAt = now)
            )
        )

        val pWage = PayrollEntry(
            id = UUID.randomUUID().toString(),
            workerId = w1.id,
            workerName = w1.name,
            entryType = PayrollEntryType.UPAH_HARIAN.name,
            amount = 900000L,
            quantityLabel = "5 hari × Rp 180.000",
            orderId = sampleOrder.id,
            orderRefTitle = sampleOrder.customerName,
            note = "Upah mingguan bengkel",
            settled = false,
            dateLabel = "10 Des 2026",
            createdAt = now - 2000,
            updatedAt = now - 2000
        )
        val pKasbon = PayrollEntry(
            id = UUID.randomUUID().toString(),
            workerId = w1.id,
            workerName = w1.name,
            entryType = PayrollEntryType.KASBON.name,
            amount = 250000L,
            quantityLabel = "Kasbon tunai",
            orderId = "",
            orderRefTitle = "",
            note = "Keperluan keluarga",
            settled = false,
            dateLabel = "08 Des 2026",
            createdAt = now - 1000,
            updatedAt = now - 1000
        )
        dao.insertPayrollEntries(listOf(pWage, pKasbon))

        dao.insertFinanceTransactions(
            listOf(
                FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PEMASUKAN.name,
                    category = FinanceCategory.DP_PELANGGAN.name,
                    amount = 3500000L,
                    transactionDateMillis = now - 86_400_000L,
                    paymentMethod = PaymentMethod.TRANSFER_BANK.name,
                    orderId = sampleOrder.id,
                    orderCode = sampleOrder.orderCode,
                    orderTitle = sampleOrder.customerName,
                    note = "DP 50% pekerjaan folding gate Ruko Ibu Sari",
                    createdAt = now - 3000,
                    updatedAt = now - 3000
                ),
                FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PENGELUARAN.name,
                    category = FinanceCategory.PEMBELIAN_BAHAN.name,
                    amount = 1450000L,
                    transactionDateMillis = now - 43_200_000L,
                    paymentMethod = PaymentMethod.TUNAI.name,
                    orderId = sampleOrder.id,
                    orderCode = sampleOrder.orderCode,
                    orderTitle = sampleOrder.customerName,
                    materialId = hollow.id,
                    materialName = hollow.name,
                    note = "Belanja hollow, plat & cat epoxy proyek FG-201",
                    createdAt = now - 2000,
                    updatedAt = now - 2000
                ),
                FinanceTransaction(
                    id = UUID.randomUUID().toString(),
                    type = FinanceType.PENGELUARAN.name,
                    category = FinanceCategory.UPAH_PEGAWAI.name,
                    amount = pKasbon.amount,
                    transactionDateMillis = now - 21_600_000L,
                    paymentMethod = PaymentMethod.TUNAI.name,
                    linkedPayrollId = pKasbon.id,
                    note = "Kasbon ${pKasbon.workerName}: ${pKasbon.note}",
                    createdAt = now - 1000,
                    updatedAt = now - 1000
                )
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
