package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.FinanceTransaction
import com.example.model.GateBackupSnapshot
import com.example.model.MaterialItem
import com.example.model.PayrollEntry
import com.example.model.ProgressReport
import com.example.model.WorkOrder
import com.example.model.Worker
import kotlinx.coroutines.flow.Flow

@Dao
interface GateDao {
    @Query("SELECT * FROM workers ORDER BY name ASC")
    fun observeWorkers(): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorker(worker: Worker)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkers(workers: List<Worker>)

    @Query("DELETE FROM workers WHERE id = :workerId")
    suspend fun deleteWorkerById(workerId: String)

    @Query("SELECT * FROM work_orders ORDER BY updatedAt DESC")
    fun observeWorkOrders(): Flow<List<WorkOrder>>

    @Query("SELECT * FROM work_orders WHERE id = :orderId LIMIT 1")
    suspend fun getWorkOrderById(orderId: String): WorkOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkOrder(order: WorkOrder)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkOrders(orders: List<WorkOrder>)

    @Query("DELETE FROM work_orders WHERE id = :orderId")
    suspend fun deleteWorkOrderById(orderId: String)

    @Query("SELECT * FROM progress_reports ORDER BY createdAt DESC")
    fun observeProgressReports(): Flow<List<ProgressReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressReport(report: ProgressReport)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressReports(reports: List<ProgressReport>)

    @Query("DELETE FROM progress_reports WHERE orderId = :orderId")
    suspend fun deleteReportsForOrder(orderId: String)

    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun observeMaterials(): Flow<List<MaterialItem>>

    @Query("SELECT * FROM materials WHERE id = :materialId LIMIT 1")
    suspend fun getMaterialById(materialId: String): MaterialItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaterial(item: MaterialItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(items: List<MaterialItem>)

    @Query("UPDATE materials SET quantity = :quantity, updatedAt = :updatedAt WHERE id = :materialId")
    suspend fun updateMaterialQuantity(materialId: String, quantity: Double, updatedAt: Long)

    @Query("DELETE FROM materials WHERE id = :materialId")
    suspend fun deleteMaterialById(materialId: String)

    @Query("SELECT * FROM payroll_entries ORDER BY createdAt DESC")
    fun observePayrollEntries(): Flow<List<PayrollEntry>>

    @Query("SELECT * FROM payroll_entries WHERE id = :entryId LIMIT 1")
    suspend fun getPayrollEntryById(entryId: String): PayrollEntry?

    @Query("SELECT * FROM payroll_entries WHERE workerId = :workerId AND settled = 0")
    suspend fun getUnsettledPayrollByWorker(workerId: String): List<PayrollEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollEntry(entry: PayrollEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollEntries(entries: List<PayrollEntry>)

    @Query("UPDATE payroll_entries SET settled = 1, updatedAt = :updatedAt WHERE id = :entryId")
    suspend fun markPayrollSettled(entryId: String, updatedAt: Long)

    @Query("DELETE FROM payroll_entries WHERE id = :entryId")
    suspend fun deletePayrollEntryById(entryId: String)

    // Finance DAO
    @Query("SELECT * FROM finance_transactions ORDER BY transactionDateMillis DESC, createdAt DESC")
    fun observeFinanceTransactions(): Flow<List<FinanceTransaction>>

    @Query("SELECT * FROM finance_transactions WHERE linkedPayrollId = :payrollId LIMIT 1")
    suspend fun getFinanceByLinkedPayrollId(payrollId: String): FinanceTransaction?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFinanceTransaction(transaction: FinanceTransaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceTransactions(transactions: List<FinanceTransaction>)

    @Query("DELETE FROM finance_transactions WHERE id = :transactionId")
    suspend fun deleteFinanceTransactionById(transactionId: String)

    @Query("DELETE FROM finance_transactions WHERE linkedPayrollId = :payrollId")
    suspend fun deleteFinanceByLinkedPayrollId(payrollId: String)

    // Snapshot & Restore
    @Query("SELECT * FROM workers")
    suspend fun getAllWorkersOnce(): List<Worker>

    @Query("SELECT * FROM work_orders")
    suspend fun getAllWorkOrdersOnce(): List<WorkOrder>

    @Query("SELECT * FROM progress_reports")
    suspend fun getAllProgressReportsOnce(): List<ProgressReport>

    @Query("SELECT * FROM materials")
    suspend fun getAllMaterialsOnce(): List<MaterialItem>

    @Query("SELECT * FROM payroll_entries")
    suspend fun getAllPayrollEntriesOnce(): List<PayrollEntry>

    @Query("SELECT * FROM finance_transactions")
    suspend fun getAllFinanceTransactionsOnce(): List<FinanceTransaction>

    @Query("DELETE FROM workers")
    suspend fun clearWorkers()

    @Query("DELETE FROM work_orders")
    suspend fun clearWorkOrders()

    @Query("DELETE FROM progress_reports")
    suspend fun clearProgressReports()

    @Query("DELETE FROM materials")
    suspend fun clearMaterials()

    @Query("DELETE FROM payroll_entries")
    suspend fun clearPayrollEntries()

    @Query("DELETE FROM finance_transactions")
    suspend fun clearFinanceTransactions()

    @Transaction
    suspend fun submitProgressAndAdvanceOrder(
        order: WorkOrder,
        report: ProgressReport
    ) {
        insertProgressReport(report)
        upsertWorkOrder(order)
    }

    @Transaction
    suspend fun deleteOrderWithReports(orderId: String) {
        deleteReportsForOrder(orderId)
        deleteWorkOrderById(orderId)
    }

    @Transaction
    suspend fun saveFinanceAndAdjustStock(
        tx: FinanceTransaction,
        materialId: String?,
        stockDelta: Double
    ) {
        upsertFinanceTransaction(tx)
        if (!materialId.isNullOrBlank() && stockDelta != 0.0) {
            val mat = getMaterialById(materialId)
            if (mat != null) {
                val nextQty = (mat.quantity + stockDelta).coerceAtLeast(0.0)
                updateMaterialQuantity(materialId, nextQty, System.currentTimeMillis())
            }
        }
    }

    @Transaction
    suspend fun settlePayrollAndSyncFinance(
        entryId: String,
        financeTx: FinanceTransaction?,
        kasbonDeduction: PayrollEntry?,
        alsoSettleIds: List<String>
    ) {
        val now = System.currentTimeMillis()
        markPayrollSettled(entryId, now)
        // Potongan kasbon dari upah: catatan non-tunai (tidak membuat transaksi kas).
        if (kasbonDeduction != null) insertPayrollEntry(kasbonDeduction)
        alsoSettleIds.forEach { markPayrollSettled(it, now) }
        if (financeTx != null && getFinanceByLinkedPayrollId(entryId) == null) {
            upsertFinanceTransaction(financeTx)
        }
    }

    @Transaction
    suspend fun deletePayrollAndLinkedFinance(entryId: String) {
        deleteFinanceByLinkedPayrollId(entryId)
        deletePayrollEntryById(entryId)
    }

    @Transaction
    suspend fun restoreSnapshot(snapshot: GateBackupSnapshot) {
        clearFinanceTransactions()
        clearPayrollEntries()
        clearProgressReports()
        clearWorkOrders()
        clearMaterials()
        clearWorkers()

        if (snapshot.workers.isNotEmpty()) insertWorkers(snapshot.workers)
        if (snapshot.workOrders.isNotEmpty()) insertWorkOrders(snapshot.workOrders)
        if (snapshot.progressReports.isNotEmpty()) insertProgressReports(snapshot.progressReports)
        if (snapshot.materials.isNotEmpty()) insertMaterials(snapshot.materials)
        if (snapshot.payrollEntries.isNotEmpty()) insertPayrollEntries(snapshot.payrollEntries)
        if (snapshot.financeTransactions.isNotEmpty()) insertFinanceTransactions(snapshot.financeTransactions)
    }
}

@Database(
    entities = [
        Worker::class,
        WorkOrder::class,
        ProgressReport::class,
        MaterialItem::class,
        PayrollEntry::class,
        FinanceTransaction::class
    ],
    version = 3,
    exportSchema = false
)
abstract class GateDatabase : RoomDatabase() {
    abstract fun gateDao(): GateDao

    companion object {
        @Volatile
        private var INSTANCE: GateDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payroll_entries ADD COLUMN orderId TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS finance_transactions (
                        id TEXT NOT NULL PRIMARY KEY,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        transactionDateMillis INTEGER NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        orderId TEXT NOT NULL,
                        orderCode TEXT NOT NULL,
                        orderTitle TEXT NOT NULL,
                        materialId TEXT NOT NULL,
                        materialName TEXT NOT NULL,
                        linkedPayrollId TEXT NOT NULL,
                        note TEXT NOT NULL,
                        proofPhotoBase64 TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE work_orders ADD COLUMN projectLeadId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE work_orders ADD COLUMN projectLeadName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE work_orders ADD COLUMN teamWorkerIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE work_orders ADD COLUMN teamWorkerNames TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): GateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GateDatabase::class.java,
                    "gate_workshop_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
