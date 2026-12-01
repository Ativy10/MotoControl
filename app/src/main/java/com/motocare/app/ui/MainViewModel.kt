package com.motocare.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.Alerta
import com.motocare.app.data.AppDatabase
import com.motocare.app.data.Cambio
import com.motocare.app.data.CatMarca
import com.motocare.app.data.CatModelo
import com.motocare.app.data.Consumible
import com.motocare.app.data.Moto
import com.motocare.app.data.Prefs
import com.motocare.app.data.Recordatorio
import com.motocare.app.data.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(AppDatabase.get(app))
    private val prefs = Prefs(app)

    val onboarded: Boolean get() = prefs.onboarded

    private val _nombre = MutableStateFlow(prefs.nombre)
    val nombre: StateFlow<String> = _nombre

    private val seleccion = MutableStateFlow(prefs.motoSeleccionada)

    /** null mientras carga; lista vacía si todavía no hay motos. */
    val motos: StateFlow<List<Moto>?> =
        repo.motos.map<List<Moto>, List<Moto>?> { it }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val motoActual: StateFlow<Moto?> =
        combine(motos, seleccion) { lista, sel ->
            lista?.let { l -> l.firstOrNull { it.id == sel } ?: l.firstOrNull() }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val alertas: StateFlow<List<Alerta>> =
        repo.alertas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val marcas: Flow<List<CatMarca>> = repo.marcas
    fun modelos(marcaId: Long): Flow<List<CatModelo>> = repo.modelos(marcaId)
    fun consumibles(motoId: Long): Flow<List<Consumible>> = repo.consumibles(motoId)
    fun consumible(id: Long): Flow<Consumible?> = repo.consumible(id)
    fun historial(motoId: Long): Flow<List<Cambio>> = repo.historial(motoId)
    fun recordatorios(motoId: Long): Flow<List<Recordatorio>> = repo.recordatorios(motoId)

    fun completarBienvenida(nombre: String) {
        prefs.nombre = nombre.trim()
        prefs.onboarded = true
        _nombre.value = prefs.nombre
    }

    fun guardarNombre(nombre: String) {
        prefs.nombre = nombre.trim()
        _nombre.value = prefs.nombre
    }

    fun seleccionar(id: Long) {
        prefs.motoSeleccionada = id
        seleccion.value = id
    }

    fun agregarMoto(
        marca: String, modelo: String, anio: Int, cilindraje: String,
        km: Int, kmSemana: Int, foto: String?, tipo: String?, listo: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = repo.agregarMoto(marca, modelo, anio, cilindraje, km, kmSemana, foto, tipo)
            seleccionar(id)
            listo(id)
        }
    }

    fun editarMoto(moto: Moto, listo: () -> Unit) {
        viewModelScope.launch {
            repo.actualizarMoto(moto)
            listo()
        }
    }

    fun borrarMoto(id: Long) {
        viewModelScope.launch { repo.borrarMoto(id) }
    }

    fun actualizarKm(id: Long, km: Int, sem: Int) {
        viewModelScope.launch { repo.actualizarKm(id, km, sem) }
    }

    fun guardarConfiguracion(motoId: Long, items: List<Consumible>, listo: () -> Unit) {
        viewModelScope.launch {
            repo.guardarConfiguracion(motoId, items)
            listo()
        }
    }

    fun registrarCambio(c: Consumible, km: Int, fecha: Long, marca: String, referencia: String, listo: () -> Unit) {
        viewModelScope.launch {
            repo.registrarCambio(c, km, fecha, marca, referencia)
            listo()
        }
    }

    fun cambiarFrecuencia(c: Consumible, km: Int) {
        viewModelScope.launch { repo.actualizarConsumible(c.copy(frecuenciaKm = km)) }
    }

    fun restaurarFrecuencia(c: Consumible) {
        viewModelScope.launch { repo.actualizarConsumible(c.copy(frecuenciaKm = c.frecuenciaBaseKm)) }
    }

    fun ajustarKm(c: Consumible, delta: Int) {
        viewModelScope.launch { repo.actualizarConsumible(c.copy(kmAjuste = c.kmAjuste + delta)) }
    }

    fun restaurarAjuste(c: Consumible) {
        viewModelScope.launch { repo.actualizarConsumible(c.copy(kmAjuste = 0)) }
    }

    fun mostrarEnMenu(c: Consumible, visible: Boolean) {
        viewModelScope.launch { repo.actualizarConsumible(c.copy(visible = visible)) }
    }

    fun guardarRecordatorio(motoId: Long, tipo: String, expedicion: Long?, vigencia: Long?) {
        viewModelScope.launch { repo.guardarRecordatorio(motoId, tipo, expedicion, vigencia) }
    }

    /** Copia la foto elegida a la carpeta privada de la app para no depender de permisos externos. */
    suspend fun copiarFoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = getApplication<Application>()
            val destino = File(ctx.filesDir, "moto_${System.currentTimeMillis()}.jpg")
            ctx.contentResolver.openInputStream(uri)!!.use { entrada ->
                destino.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            destino.absolutePath
        }.getOrNull()
    }

    fun exportarA(uri: Uri, fin: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val json = repo.exportar(_nombre.value)
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)!!.use { it.write(json.toByteArray()) }
                }
            }.isSuccess
            fin(ok)
        }
    }

    fun importarDe(uri: Uri, fin: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val json = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
                }
                val nombreGuardado = repo.importar(json)
                if (nombreGuardado.isNotBlank()) guardarNombre(nombreGuardado)
                seleccionar(-1L)
            }.isSuccess
            fin(ok)
        }
    }
}
