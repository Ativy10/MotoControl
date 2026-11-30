package com.motocare.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Moto::class, Consumible::class, Cambio::class, Recordatorio::class, CatMarca::class, CatModelo::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun motos(): MotoDao
    abstract fun consumibles(): ConsumibleDao
    abstract fun cambios(): CambioDao
    abstract fun recordatorios(): RecordatorioDao
    abstract fun catalogo(): CatalogoDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "motocare.db")
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            Catalogo.sembrar(db)
                        }
                    })
                    .build()
                    .also { instancia = it }
            }
    }
}
