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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollEntry(entry: PayrollEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayrollEntries(entries: List<PayrollEntry>)

    @Query("UPDATE payroll_entries SET settled = 1, updatedAt = :updatedAt WHERE id = :entryId")
    suspend fun markPayrollSettled(entryId: String, updatedAt: Long)

    @Query("DELETE FROM payroll_entries WHERE id = :entryId")
    suspend fun deletePayrollEntryById(entryId: String)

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
}

@Database(
    entities = [
        Worker::class,
        WorkOrder::class,
        ProgressReport::class,
        MaterialItem::class,
        PayrollEntry::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GateDatabase : RoomDatabase() {
    abstract fun gateDao(): GateDao

    companion object {
        @Volatile
        private var INSTANCE: GateDatabase? = null

        fun getInstance(context: Context): GateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GateDatabase::class.java,
                    "gate_workshop_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
