package com.motapp.local.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "motorcycles")
data class MotorcycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val reference: String,
    val year: Int,
    val type: String,
    val displacement: String,
    val currentKm: Long,
    val weeklyAverageKm: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "consumables",
    foreignKeys = [ForeignKey(entity = MotorcycleEntity::class, parentColumns = ["id"], childColumns = ["motorcycleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("motorcycleId")]
)
data class ConsumableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motorcycleId: Long,
    val name: String,
    val category: String = "Mantenimiento",
    val type: String = "Consumible",
    val frequencyKm: Long = 0,
    val standardFrequencyKm: Long = 0,
    val adjustmentKm: Long = 0,
    val lastChangeKm: Long = 0,
    val lastChangeDate: String = "",
    val brand: String = "",
    val reference: String = "",
    val isPrimary: Boolean = false,
    val notes: String = ""
)

@Entity(
    tableName = "history_events",
    foreignKeys = [
        ForeignKey(entity = MotorcycleEntity::class, parentColumns = ["id"], childColumns = ["motorcycleId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ConsumableEntity::class, parentColumns = ["id"], childColumns = ["consumableId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("motorcycleId"), Index("consumableId")]
)
data class HistoryEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motorcycleId: Long,
    val consumableId: Long? = null,
    val eventType: String,
    val name: String,
    val date: String,
    val odometerKm: Long,
    val brand: String = "",
    val reference: String = "",
    val workshopName: String = "",
    val notes: String = "",
    val cost: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reminders",
    foreignKeys = [ForeignKey(entity = MotorcycleEntity::class, parentColumns = ["id"], childColumns = ["motorcycleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("motorcycleId")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motorcycleId: Long,
    val title: String,
    val issueDate: String,
    val dueDate: String,
    val notes: String = "",
    val active: Boolean = true
)

@Entity(tableName = "workshops")
data class WorkshopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val city: String,
    val phone: String = "",
    val address: String = "",
    val notes: String = ""
)

@Dao
interface MotappDao {
    @Query("SELECT * FROM motorcycles ORDER BY id DESC") fun observeMotorcycles(): Flow<List<MotorcycleEntity>>
    @Query("SELECT * FROM motorcycles ORDER BY id DESC") suspend fun allMotorcycles(): List<MotorcycleEntity>
    @Insert suspend fun insertMotorcycle(item: MotorcycleEntity): Long
    @Update suspend fun updateMotorcycle(item: MotorcycleEntity)
    @Delete suspend fun deleteMotorcycle(item: MotorcycleEntity)

    @Query("SELECT * FROM consumables WHERE motorcycleId = :motorcycleId ORDER BY name COLLATE NOCASE") fun observeConsumables(motorcycleId: Long): Flow<List<ConsumableEntity>>
    @Query("SELECT * FROM consumables ORDER BY id") suspend fun allConsumables(): List<ConsumableEntity>
    @Insert suspend fun insertConsumable(item: ConsumableEntity): Long
    @Insert suspend fun insertConsumables(items: List<ConsumableEntity>)
    @Update suspend fun updateConsumable(item: ConsumableEntity)
    @Delete suspend fun deleteConsumable(item: ConsumableEntity)

    @Query("SELECT * FROM history_events WHERE motorcycleId = :motorcycleId ORDER BY date DESC, createdAt DESC") fun observeHistory(motorcycleId: Long): Flow<List<HistoryEventEntity>>
    @Query("SELECT * FROM history_events ORDER BY id") suspend fun allHistory(): List<HistoryEventEntity>
    @Insert suspend fun insertHistory(item: HistoryEventEntity): Long

    @Query("SELECT * FROM reminders WHERE motorcycleId = :motorcycleId ORDER BY dueDate") fun observeReminders(motorcycleId: Long): Flow<List<ReminderEntity>>
    @Query("SELECT * FROM reminders ORDER BY id") suspend fun allReminders(): List<ReminderEntity>
    @Insert suspend fun insertReminder(item: ReminderEntity): Long
    @Update suspend fun updateReminder(item: ReminderEntity)
    @Delete suspend fun deleteReminder(item: ReminderEntity)

    @Query("SELECT * FROM workshops ORDER BY name COLLATE NOCASE") fun observeWorkshops(): Flow<List<WorkshopEntity>>
    @Query("SELECT * FROM workshops ORDER BY id") suspend fun allWorkshops(): List<WorkshopEntity>
    @Insert suspend fun insertWorkshop(item: WorkshopEntity): Long
    @Update suspend fun updateWorkshop(item: WorkshopEntity)
    @Delete suspend fun deleteWorkshop(item: WorkshopEntity)

    @Query("DELETE FROM history_events") suspend fun clearHistory()
    @Query("DELETE FROM reminders") suspend fun clearReminders()
    @Query("DELETE FROM consumables") suspend fun clearConsumables()
    @Query("DELETE FROM workshops") suspend fun clearWorkshops()
    @Query("DELETE FROM motorcycles") suspend fun clearMotorcycles()
}

@Database(
    entities = [MotorcycleEntity::class, ConsumableEntity::class, HistoryEventEntity::class, ReminderEntity::class, WorkshopEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): MotappDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "motapp-local.db").build().also { INSTANCE = it }
        }
    }
}
