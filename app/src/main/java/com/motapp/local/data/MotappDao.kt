package com.motapp.local.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MotappDao {
    @Query("SELECT * FROM motorcycles ORDER BY id") fun observeMotorcycles(): Flow<List<MotorcycleEntity>>
    @Query("SELECT * FROM motorcycles WHERE isSelected = 1 LIMIT 1") fun observeSelectedMotorcycle(): Flow<MotorcycleEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMotorcycle(item: MotorcycleEntity): Long
    @Query("UPDATE motorcycles SET isSelected = 0") suspend fun clearSelectedMotorcycle()
    @Query("UPDATE motorcycles SET isSelected = 1 WHERE id = :id") suspend fun selectMotorcycle(id: Long)
    @Query("UPDATE motorcycles SET currentKm = :km WHERE id = :id") suspend fun updateCurrentKm(id: Long, km: Int)
    @Query("SELECT * FROM consumables WHERE motorcycleId = :motorcycleId ORDER BY id") fun observeConsumables(motorcycleId: Long): Flow<List<ConsumableEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertConsumable(item: ConsumableEntity): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMaintenanceRecord(item: MaintenanceRecordEntity): Long
    @Query("SELECT * FROM maintenance_records WHERE consumableId = :consumableId ORDER BY odometerKm DESC, id DESC") fun observeHistory(consumableId: Long): Flow<List<MaintenanceRecordEntity>>
}
