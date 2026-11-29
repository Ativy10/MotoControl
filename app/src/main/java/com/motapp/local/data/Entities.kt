package com.motapp.local.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "motorcycles")
data class MotorcycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val reference: String,
    val year: Int?,
    val currentKm: Int,
    val weeklyKm: Int,
    val isSelected: Boolean = true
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
    val type: String,
    val iconKey: String? = null,
    val isPrincipal: Boolean = false,
    val changeFrequencyKm: Int? = null,
    val lastChangeKm: Int? = null,
    val lastChangeDate: String? = null,
    val lastBrand: String? = null,
    val lastReference: String? = null,
    val isReview: Boolean = false
)

@Entity(
    tableName = "maintenance_records",
    foreignKeys = [ForeignKey(entity = ConsumableEntity::class, parentColumns = ["id"], childColumns = ["consumableId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("consumableId")]
)
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val consumableId: Long,
    val date: String,
    val odometerKm: Int,
    val brand: String? = null,
    val reference: String? = null,
    val notes: String? = null,
    val recordType: String = "CHANGE"
)
