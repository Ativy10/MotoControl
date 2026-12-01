package com.motocare.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MotoDao {
    @Query("SELECT * FROM motos ORDER BY id")
    fun todas(): Flow<List<Moto>>

    @Query("SELECT * FROM motos ORDER BY id")
    suspend fun todasList(): List<Moto>

    @Query("SELECT * FROM motos WHERE id = :id")
    suspend fun obtener(id: Long): Moto?

    @Insert
    suspend fun insertar(m: Moto): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(l: List<Moto>)

    @Update
    suspend fun actualizar(m: Moto)

    @Query("DELETE FROM motos WHERE id = :id")
    suspend fun borrar(id: Long)

    @Query("DELETE FROM motos")
    suspend fun borrarTodas()

    @Query("UPDATE motos SET kmActual = :km, kmPorSemana = :sem WHERE id = :id")
    suspend fun actualizarKm(id: Long, km: Int, sem: Int)

    @Query("UPDATE motos SET configurada = 1 WHERE id = :id")
    suspend fun marcarConfigurada(id: Long)
}

@Dao
interface ConsumibleDao {
    @Query("SELECT * FROM consumibles WHERE motoId = :motoId ORDER BY id")
    fun porMoto(motoId: Long): Flow<List<Consumible>>

    @Query("SELECT * FROM consumibles WHERE id = :id")
    fun porId(id: Long): Flow<Consumible?>

    @Query("SELECT * FROM consumibles")
    fun todosFlow(): Flow<List<Consumible>>

    @Query("SELECT * FROM consumibles")
    suspend fun todos(): List<Consumible>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(l: List<Consumible>)

    @Update
    suspend fun actualizar(c: Consumible)
}

@Dao
interface CambioDao {
    @Query("SELECT * FROM cambios WHERE motoId = :motoId ORDER BY fecha DESC, id DESC")
    fun porMoto(motoId: Long): Flow<List<Cambio>>

    @Query("SELECT * FROM cambios")
    suspend fun todos(): List<Cambio>

    @Insert
    suspend fun insertar(c: Cambio)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(l: List<Cambio>)
}

@Dao
interface RecordatorioDao {
    @Query("SELECT * FROM recordatorios WHERE motoId = :motoId")
    fun porMoto(motoId: Long): Flow<List<Recordatorio>>

    @Query("SELECT * FROM recordatorios")
    fun todosFlow(): Flow<List<Recordatorio>>

    @Query("SELECT * FROM recordatorios")
    suspend fun todos(): List<Recordatorio>

    // El índice único (motoId, tipo) hace que REPLACE funcione como "guardar o actualizar"
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(r: Recordatorio)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(l: List<Recordatorio>)
}

@Dao
interface CatalogoDao {
    @Query("SELECT * FROM catalogo_marcas ORDER BY nombre COLLATE NOCASE")
    fun marcas(): Flow<List<CatMarca>>

    @Query("SELECT * FROM catalogo_modelos WHERE marcaId = :marcaId ORDER BY nombre COLLATE NOCASE")
    fun modelos(marcaId: Long): Flow<List<CatModelo>>

    @Query("SELECT id FROM catalogo_marcas WHERE nombre = :nombre COLLATE NOCASE LIMIT 1")
    suspend fun idMarca(nombre: String): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarMarca(m: CatMarca): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarModelo(m: CatModelo): Long

    @Query("SELECT * FROM catalogo_marcas")
    suspend fun todasMarcas(): List<CatMarca>

    @Query("SELECT * FROM catalogo_modelos")
    suspend fun todosModelos(): List<CatModelo>

    @Query("DELETE FROM catalogo_marcas")
    suspend fun borrarMarcas()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMarcas(l: List<CatMarca>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarModelos(l: List<CatModelo>)
}
