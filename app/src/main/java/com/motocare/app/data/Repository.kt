package com.motocare.app.data

import androidx.room.withTransaction
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Formato del archivo de respaldo (JSON). */
data class Respaldo(
    val version: Int = 1,
    val nombre: String = "",
    val motos: List<Moto> = emptyList(),
    val consumibles: List<Consumible> = emptyList(),
    val cambios: List<Cambio> = emptyList(),
    val recordatorios: List<Recordatorio> = emptyList(),
    val marcas: List<CatMarca> = emptyList(),
    val modelos: List<CatModelo> = emptyList()
)

class Repository(private val db: AppDatabase) {

    val motos: Flow<List<Moto>> = db.motos().todas()
    val marcas: Flow<List<CatMarca>> = db.catalogo().marcas()

    fun modelos(marcaId: Long): Flow<List<CatModelo>> = db.catalogo().modelos(marcaId)
    fun consumibles(motoId: Long): Flow<List<Consumible>> = db.consumibles().porMoto(motoId)
    fun consumible(id: Long): Flow<Consumible?> = db.consumibles().porId(id)
    fun historial(motoId: Long): Flow<List<Cambio>> = db.cambios().porMoto(motoId)
    fun recordatorios(motoId: Long): Flow<List<Recordatorio>> = db.recordatorios().porMoto(motoId)

    fun alertas(): Flow<List<Alerta>> = combine(
        db.motos().todas(),
        db.consumibles().todosFlow(),
        db.recordatorios().todosFlow()
    ) { m, c, r -> Alertas.calcular(m, c, r) }

    suspend fun agregarMoto(
        marca: String, modelo: String, anio: Int, cilindraje: String,
        km: Int, kmSemana: Int, foto: String?, tipo: String?
    ): Long = db.withTransaction {
        val id = db.motos().insertar(
            Moto(marca = marca, modelo = modelo, anio = anio, cilindraje = cilindraje, kmActual = km, kmPorSemana = kmSemana, foto = foto, tipo = tipo)
        )
        db.consumibles().insertarTodos(Plantillas.crear(id, cilindraje, km))
        // Si la marca o el modelo son nuevos, quedan guardados en el catálogo para la próxima vez
        val marcaId = db.catalogo().idMarca(marca) ?: db.catalogo().insertarMarca(CatMarca(nombre = marca))
        if (marcaId > 0) db.catalogo().insertarModelo(CatModelo(marcaId = marcaId, nombre = modelo, cilindraje = cilindraje))
        id
    }

    /** Edita los datos de una moto. Si cambia la categoría de cilindraje, ajusta las frecuencias que no se hayan personalizado. */
    suspend fun actualizarMoto(nueva: Moto) = db.withTransaction {
        val vieja = db.motos().obtener(nueva.id)
        if (vieja != null) {
            db.motos().actualizar(nueva.copy(configurada = vieja.configurada))
            val marcaId = db.catalogo().idMarca(nueva.marca) ?: db.catalogo().insertarMarca(CatMarca(nombre = nueva.marca))
            if (marcaId > 0) db.catalogo().insertarModelo(CatModelo(marcaId = marcaId, nombre = nueva.modelo, cilindraje = nueva.cilindraje))
            if (vieja.cilindraje != nueva.cilindraje) {
                for (c in db.consumibles().todos()) {
                    if (c.motoId != nueva.id || c.frecuenciaKm != c.frecuenciaBaseKm) continue
                    val f = Plantillas.frecuencia(c.nombre, nueva.cilindraje) ?: continue
                    db.consumibles().actualizar(c.copy(frecuenciaKm = f, frecuenciaBaseKm = f))
                }
            }
        }
    }

    suspend fun borrarMoto(id: Long) = db.motos().borrar(id)

    suspend fun actualizarKm(id: Long, km: Int, sem: Int) = db.motos().actualizarKm(id, km, sem)

    suspend fun guardarConfiguracion(motoId: Long, items: List<Consumible>) = db.withTransaction {
        items.forEach { db.consumibles().actualizar(it) }
        db.motos().marcarConfigurada(motoId)
    }

    suspend fun registrarCambio(c: Consumible, km: Int, fecha: Long, marca: String, referencia: String) = db.withTransaction {
        db.consumibles().actualizar(c.copy(kmUltimoCambio = km, fechaUltimoCambio = fecha, kmAjuste = 0))
        db.cambios().insertar(Cambio(motoId = c.motoId, nombre = c.nombre, tipo = c.tipo, km = km, fecha = fecha, marca = marca, referencia = referencia))
        val moto = db.motos().obtener(c.motoId)
        if (moto != null && km > moto.kmActual) db.motos().actualizarKm(moto.id, km, moto.kmPorSemana)
    }

    suspend fun actualizarConsumible(c: Consumible) = db.consumibles().actualizar(c)

    suspend fun guardarRecordatorio(motoId: Long, tipo: String, expedicion: Long?, vigencia: Long?) =
        db.recordatorios().guardar(Recordatorio(motoId = motoId, tipo = tipo, expedicion = expedicion, vigencia = vigencia))

    suspend fun exportar(nombre: String): String = Gson().toJson(
        Respaldo(
            nombre = nombre,
            motos = db.motos().todasList(),
            consumibles = db.consumibles().todos(),
            cambios = db.cambios().todos(),
            recordatorios = db.recordatorios().todos(),
            marcas = db.catalogo().todasMarcas(),
            modelos = db.catalogo().todosModelos()
        )
    )

    /** Reemplaza todos los datos actuales por los del archivo. Devuelve el nombre guardado en el respaldo. */
    suspend fun importar(json: String): String {
        val r = Gson().fromJson(json, Respaldo::class.java)
        require(r != null && r.version >= 1) { "Archivo de respaldo no válido" }
        db.withTransaction {
            db.motos().borrarTodas()          // borra también consumibles, cambios y recordatorios
            db.catalogo().borrarMarcas()      // borra también los modelos
            db.catalogo().insertarMarcas(r.marcas)
            db.catalogo().insertarModelos(r.modelos)
            db.motos().insertarTodas(r.motos)
            db.consumibles().insertarTodos(r.consumibles)
            db.cambios().insertarTodos(r.cambios)
            db.recordatorios().insertarTodos(r.recordatorios)
        }
        return r.nombre
    }
}
