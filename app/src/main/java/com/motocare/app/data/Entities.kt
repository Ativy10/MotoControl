package com.motocare.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "motos")
data class Moto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val cilindraje: String,          // BAJO | MEDIO | ALTO
    val kmActual: Int,
    val kmPorSemana: Int,
    val foto: String? = null,
    val configurada: Boolean = false, // true cuando el usuario ya cargó sus últimos cambios
    val tipo: String? = null         // CALLE | DEPORTIVA | SCOOTER | DOBLE_PROPOSITO | CUSTOM | AVENTURA
)

@Entity(
    tableName = "consumibles",
    foreignKeys = [ForeignKey(entity = Moto::class, parentColumns = ["id"], childColumns = ["motoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("motoId")]
)
data class Consumible(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motoId: Long,
    val nombre: String,
    val icono: String,
    val tipo: String,                // CAMBIO | REVISION
    val frecuenciaKm: Int,
    val frecuenciaBaseKm: Int,
    val kmUltimoCambio: Int,
    val fechaUltimoCambio: Long? = null,
    val kmAjuste: Int = 0,           // km sumados o restados manualmente al desgaste
    val visible: Boolean = true      // aparece en el menú principal
)

@Entity(
    tableName = "cambios",
    foreignKeys = [ForeignKey(entity = Moto::class, parentColumns = ["id"], childColumns = ["motoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("motoId")]
)
data class Cambio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motoId: Long,
    val nombre: String,
    val tipo: String,                // CAMBIO | REVISION
    val km: Int,
    val fecha: Long,
    val marca: String = "",
    val referencia: String = ""
)

@Entity(
    tableName = "recordatorios",
    foreignKeys = [ForeignKey(entity = Moto::class, parentColumns = ["id"], childColumns = ["motoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["motoId", "tipo"], unique = true)]
)
data class Recordatorio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val motoId: Long,
    val tipo: String,                // SOAT | SEGURO | TECNOMECANICA
    val expedicion: Long? = null,
    val vigencia: Long? = null
)

@Entity(tableName = "catalogo_marcas", indices = [Index(value = ["nombre"], unique = true)])
data class CatMarca(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String
)

@Entity(
    tableName = "catalogo_modelos",
    foreignKeys = [ForeignKey(entity = CatMarca::class, parentColumns = ["id"], childColumns = ["marcaId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["marcaId", "nombre"], unique = true)]
)
data class CatModelo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val marcaId: Long,
    val nombre: String,
    val cilindraje: String
)
