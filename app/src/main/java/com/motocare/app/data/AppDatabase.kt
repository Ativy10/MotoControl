package com.motocare.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Versión 2: se agrega el tipo de moto (para mostrar su silueta). Conserva todos los datos. */
private val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE motos ADD COLUMN tipo TEXT")
    }
}

@Database(
    entities = [Moto::class, Consumible::class, Cambio::class, Recordatorio::class, CatMarca::class, CatModelo::class],
    version = 2,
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
                    .addMigrations(MIGRACION_1_2)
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
