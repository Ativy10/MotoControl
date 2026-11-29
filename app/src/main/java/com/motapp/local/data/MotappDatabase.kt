package com.motapp.local.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MotorcycleEntity::class, ConsumableEntity::class, MaintenanceRecordEntity::class], version = 1, exportSchema = true)
abstract class MotappDatabase : RoomDatabase() {
    abstract fun dao(): MotappDao
    companion object {
        @Volatile private var INSTANCE: MotappDatabase? = null
        fun get(context: Context): MotappDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, MotappDatabase::class.java, "motapp-local.db").build().also { INSTANCE = it }
        }
    }
}
