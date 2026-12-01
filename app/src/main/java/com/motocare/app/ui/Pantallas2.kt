@file:OptIn(ExperimentalMaterial3Api::class)

package com.motocare.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.motocare.app.data.CatModelo
import com.motocare.app.data.Calc
import com.motocare.app.data.Consumible
import com.motocare.app.data.Fechas
import com.motocare.app.data.Moto
import com.motocare.app.data.Textos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private const val OTRA_MARCA = "Otra marca…"
private const val OTRO_MODELO = "Otro modelo…"

@Composable
fun AgregarMotoScreen(vm: MainViewModel, nav: NavController) {
    val marcas by vm.marcas.collectAsState(initial = emptyList())
    var paso by remember { mutableIntStateOf(1) }
    var marcaSel by remember { mutableStateOf("") }
    var otraMarca by remember { mutableStateOf("") }
    var modeloSel by remember { mutableStateOf("") }
    var otroModelo by remember { mutableStateOf("") }
    var cilindraje by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf<Int?>(null) }
    var tipo by remember { mutableStateOf("CALLE") }
    var km by remember { mutableStateOf("") }
    var semana by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val marcaObj = marcas.firstOrNull { it.nombre == marcaSel }
    val flujoModelos: Flow<List<CatModelo>> = remember(marcaObj?.id) {
        if (marcaObj != null) vm.modelos(marcaObj.id) else flowOf(emptyList<CatModelo>())
    }
    val modelos by flujoModelos.collectAsState(initial = emptyList())

    val esOtraMarca = marcaSel == OTRA_MARCA
    val marcaFinal = if (esOtraMarca) otraMarca.trim() else marcaSel
    val pideModeloManual = esOtraMarca || modeloSel == OTRO_MODELO
    val modeloFinal = if (pideModeloManual) otroModelo.trim() else modeloSel
    val paso1Valido = marcaFinal.isNotBlank() && modeloFinal.isNotBlank() && cilindraje.isNotBlank() && anio != null
    val paso2Valido = km.isNotBlank() && semana.isNotBlank()
    val anioActual = remember { java.time.Year.now().value }

    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { foto = vm.copiarFoto(uri) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperior("Nueva moto", onBack = { if (paso == 2) paso = 1 else nav.popBackStack() })
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Paso $paso de 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

            if (paso == 1) {
                Selector("Marca", marcaSel, marcas.map { it.nombre } + OTRA_MARCA, { it }) { n ->
                    marcaSel = n
                    modeloSel = ""
                    otroModelo = ""
                    cilindraje = ""
                    tipo = "CALLE"
                }
                if (esOtraMarca) {
                    OutlinedTextField(
                        value = otraMarca, onValueChange = { otraMarca = it.take(30) },
                        label = { Text("Nombre de la marca") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
                if (marcaSel.isNotBlank() && !esOtraMarca) {
                    Selector("Modelo", modeloSel, modelos.map { it.nombre } + OTRO_MODELO, { it }) { n ->
                        modeloSel = n
                        cilindraje = modelos.firstOrNull { it.nombre == n }?.cilindraje ?: ""
                        if (n != OTRO_MODELO) tipo = Siluetas.tipoDe(n)
                    }
                }
                if (pideModeloManual && marcaSel.isNotBlank()) {
                    OutlinedTextField(
                        value = otroModelo, onValueChange = { otroModelo = it.take(30) },
                        label = { Text("Nombre del modelo") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
                if (marcaSel.isNotBlank() && (modeloSel.isNotBlank() || esOtraMarca)) {
                    Selector(
                        "Cilindraje (define las frecuencias iniciales)",
                        if (cilindraje.isBlank()) "" else Textos.cilindraje(cilindraje),
                        listOf("BAJO", "MEDIO", "ALTO"),
                        { Textos.cilindraje(it) }
                    ) { cilindraje = it }
                }
                Selector("Año", anio?.toString() ?: "", (anioActual + 1 downTo 1980).toList(), { it.toString() }) { anio = it }

                if (marcaSel.isNotBlank()) {
                    Selector("Tipo de moto (define la silueta)", Siluetas.nombre(tipo), Siluetas.tipos, { Siluetas.nombre(it) }) { tipo = it }
                    Tarjeta {
                        SiluetaMoto(tipo, Modifier.fillMaxWidth().height(120.dp), MaterialTheme.colorScheme.primary)
                    }
                }

                Button(onClick = { paso = 2 }, enabled = paso1Valido, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Continuar", fontWeight = FontWeight.Bold)
                }
            } else {
                Text("$marcaFinal $modeloFinal · ${anio ?: ""}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                CampoNumero("Kilometraje actual (km)", km) { km = it }
                CampoNumero("Kilómetros que recorres por semana (km)", semana) { semana = it }

                OutlinedButton(
                    onClick = { selectorFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (foto == null) "Agregar foto (opcional)" else "Cambiar foto") }
                if (foto != null) {
                    FotoMoto(foto, tipo, Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.medium))
                }

                Button(
                    onClick = {
                        vm.agregarMoto(
                            marcaFinal, modeloFinal, anio ?: anioActual, cilindraje,
                            km.toIntOrNull() ?: 0, semana.toIntOrNull() ?: 0, foto, tipo
                        ) { id ->
                            nav.navigate("configurar/$id") { popUpTo("agregar") { inclusive = true } }
                        }
                    },
                    enabled = paso2Valido,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Registrar moto", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun ConfigurarScreen(vm: MainViewModel, nav: NavController, motoId: Long) {
    val motos by vm.motos.collectAsState()
    val moto = motos?.firstOrNull { it.id == motoId }
    val consumibles by remember(motoId) { vm.consumibles(motoId) }.collectAsState(initial = emptyList())
    val kms = remember { mutableStateMapOf<Long, String>() }
    val fechas = remember { mutableStateMapOf<Long, Long?>() }

    fun irAInicio() {
        nav.navigate("home") { popUpTo("home") { inclusive = true } }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Últimos cambios", onBack = { nav.popBackStack() }) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { irAInicio() }) { Text("Omitir por ahora") }
                    Box(Modifier.weight(1f))
                    Button(onClick = {
                        val tope = moto?.kmActual ?: Int.MAX_VALUE
                        val actualizados = consumibles.map { c ->
                            val k = (kms[c.id]?.toIntOrNull() ?: c.kmUltimoCambio).coerceIn(0, tope)
                            c.copy(kmUltimoCambio = k, fechaUltimoCambio = fechas[c.id] ?: c.fechaUltimoCambio)
                        }
                        vm.guardarConfiguracion(motoId, actualizados) { irAInicio() }
                    }) { Text("Guardar", fontWeight = FontWeight.Bold) }
                }
            }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Indica a qué kilometraje y en qué fecha hiciste el último cambio de cada consumible. " +
                        "Si no lo recuerdas, deja el kilometraje actual: la barra empezará llena.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(consumibles, key = { it.id }) { c ->
                Tarjeta("${c.icono}  ${c.nombre}") {
                    CampoNumero("Km del último cambio", kms[c.id] ?: c.kmUltimoCambio.toString()) { kms[c.id] = it }
                    CampoFecha("Fecha del último cambio", fechas[c.id] ?: c.fechaUltimoCambio) { fechas[c.id] = it }
                }
            }
        }
    }
}

@Composable
fun ConsumibleScreen(vm: MainViewModel, id: Long, onBack: () -> Unit) {
    val actual by remember(id) { vm.consumible(id) }.collectAsState(initial = null)
    val motos by vm.motos.collectAsState()
    val c = actual
    val moto = c?.let { x -> motos?.firstOrNull { it.id == x.motoId } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(c?.nombre ?: "Consumible", onBack = onBack) }
    ) { pad ->
        if (c == null || moto == null) {
            Box(Modifier.fillMaxSize().padding(pad), Alignment.Center) { CircularProgressIndicator() }
        } else {
            DetalleConsumible(vm, c, moto, onBack, Modifier.padding(pad))
        }
    }
}

@Composable
private fun DetalleConsumible(vm: MainViewModel, c: Consumible, moto: Moto, onBack: () -> Unit, modifier: Modifier) {
    val porcentaje = Calc.porcentaje(c, moto.kmActual)
    val restantes = Calc.restantes(c, moto.kmActual)
    val color = colorDeConsumible(c, moto.kmActual)
    val esRevision = c.tipo == "REVISION"

    var kmCambio by remember(c.id) { mutableStateOf(moto.kmActual.toString()) }
    var fechaCambio by remember(c.id) { mutableStateOf<Long?>(Fechas.hoy()) }
    var marca by remember(c.id) { mutableStateOf("") }
    var referencia by remember(c.id) { mutableStateOf("") }
    var frecuencia by remember(c.frecuenciaKm) { mutableStateOf(c.frecuenciaKm.toString()) }
    var ajuste by remember(c.id) { mutableStateOf("") }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoConsumible(c.nombre, c.icono, Modifier.size(48.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(if (esRevision) "Revisión" else "Cambio", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        if (restantes > 0) "Restan ${Textos.km(restantes)}" else "Pasado por ${Textos.km(-restantes)}",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                    )
                }
                Text("$porcentaje%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
            }
            MedidorSegmentado(porcentaje, color)
            Text(
                "Último registro: ${Textos.km(c.kmUltimoCambio)} · ${Fechas.texto(c.fechaUltimoCambio)}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Tarjeta(if (esRevision) "Registrar revisión" else "Registrar cambio") {
            CampoNumero("Kilometraje del ${if (esRevision) "trabajo" else "cambio"} (km)", kmCambio) { kmCambio = it }
            CampoFecha("Fecha", fechaCambio) { fechaCambio = it }
            OutlinedTextField(value = marca, onValueChange = { marca = it.take(40) }, label = { Text("Marca del repuesto (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = referencia, onValueChange = { referencia = it.take(60) }, label = { Text("Referencia o nota (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    vm.registrarCambio(c, kmCambio.toIntOrNull() ?: moto.kmActual, fechaCambio ?: Fechas.hoy(), marca.trim(), referencia.trim()) { onBack() }
                },
                enabled = kmCambio.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text(if (esRevision) "Registrar revisión" else "Registrar cambio", fontWeight = FontWeight.Bold) }
        }

        Tarjeta("Frecuencia") {
            CampoNumero("Cada cuántos km (km)", frecuencia) { frecuencia = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.cambiarFrecuencia(c, frecuencia.toIntOrNull() ?: c.frecuenciaKm) },
                    enabled = (frecuencia.toIntOrNull() ?: 0) > 0 && frecuencia.toIntOrNull() != c.frecuenciaKm
                ) { Text("Guardar frecuencia") }
                if (c.frecuenciaKm != c.frecuenciaBaseKm) {
                    OutlinedButton(onClick = { vm.restaurarFrecuencia(c) }) { Text("Restaurar ${Textos.km(c.frecuenciaBaseKm)}") }
                }
            }
        }

        Tarjeta("Ajustar kilómetros") {
            Text(
                "Suma kilómetros si usas la moto con carga o en condiciones exigentes; réstalos si quieres alargar el ciclo.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (c.kmAjuste != 0) {
                Text("Ajuste actual: ${if (c.kmAjuste > 0) "+" else "-"}${Textos.km(kotlin.math.abs(c.kmAjuste))}", fontWeight = FontWeight.Bold)
            }
            CampoNumero("Kilómetros a ajustar (km)", ajuste) { ajuste = it }
            val valor = ajuste.toIntOrNull() ?: 0
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.ajustarKm(c, valor); ajuste = "" }, enabled = valor > 0) { Text("Sumar") }
                OutlinedButton(onClick = { vm.ajustarKm(c, -valor); ajuste = "" }, enabled = valor > 0) { Text("Restar") }
                if (c.kmAjuste != 0) TextButton(onClick = { vm.restaurarAjuste(c) }) { Text("Quitar ajuste") }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------------------------------------------------------------- Editar moto

@Composable
fun EditarMotoScreen(vm: MainViewModel, nav: NavController, motoId: Long) {
    val motos by vm.motos.collectAsState()
    val moto = motos?.firstOrNull { it.id == motoId }
    if (moto == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { BarraSuperior("Editar moto", onBack = { nav.popBackStack() }) }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), Alignment.Center) { CircularProgressIndicator() }
        }
    } else {
        FormularioEditar(vm, nav, moto)
    }
}

@Composable
private fun FormularioEditar(vm: MainViewModel, nav: NavController, moto: Moto) {
    val marcas by vm.marcas.collectAsState(initial = emptyList())
    var marcaSel by remember(moto.id) { mutableStateOf(moto.marca) }
    var otraMarca by remember(moto.id) { mutableStateOf("") }
    var modeloSel by remember(moto.id) { mutableStateOf(moto.modelo) }
    var otroModelo by remember(moto.id) { mutableStateOf("") }
    var cilindraje by remember(moto.id) { mutableStateOf(moto.cilindraje) }
    var anio by remember(moto.id) { mutableStateOf<Int?>(moto.anio) }
    var tipo by remember(moto.id) { mutableStateOf(Siluetas.tipoMoto(moto)) }
    var km by remember(moto.id) { mutableStateOf(moto.kmActual.toString()) }
    var semana by remember(moto.id) { mutableStateOf(moto.kmPorSemana.toString()) }
    var foto by remember(moto.id) { mutableStateOf(moto.foto) }
    val scope = rememberCoroutineScope()

    val marcaObj = marcas.firstOrNull { it.nombre.equals(marcaSel, ignoreCase = true) }
    val flujoModelos: Flow<List<CatModelo>> = remember(marcaObj?.id) {
        if (marcaObj != null) vm.modelos(marcaObj.id) else flowOf(emptyList<CatModelo>())
    }
    val modelos by flujoModelos.collectAsState(initial = emptyList())

    val esOtraMarca = marcaSel == OTRA_MARCA
    val marcaFinal = if (esOtraMarca) otraMarca.trim() else marcaSel
    val pideModeloManual = esOtraMarca || modeloSel == OTRO_MODELO
    val modeloFinal = if (pideModeloManual) otroModelo.trim() else modeloSel
    val valido = marcaFinal.isNotBlank() && modeloFinal.isNotBlank() && cilindraje.isNotBlank() &&
        anio != null && km.isNotBlank() && semana.isNotBlank()
    val anioActual = remember { java.time.Year.now().value }

    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { foto = vm.copiarFoto(uri) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Editar moto", onBack = { nav.popBackStack() }) }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Selector("Marca", marcaSel, marcas.map { it.nombre } + OTRA_MARCA, { it }) { n ->
                marcaSel = n
                modeloSel = ""
                otroModelo = ""
            }
            if (esOtraMarca) {
                OutlinedTextField(
                    value = otraMarca, onValueChange = { otraMarca = it.take(30) },
                    label = { Text("Nombre de la marca") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }
            if (!esOtraMarca) {
                Selector("Modelo", modeloSel, modelos.map { it.nombre } + OTRO_MODELO, { it }) { n ->
                    modeloSel = n
                    if (n != OTRO_MODELO) {
                        val registrado = modelos.firstOrNull { it.nombre == n }
                        if (registrado != null) cilindraje = registrado.cilindraje
                        tipo = Siluetas.tipoDe(n)
                    }
                }
            }
            if (pideModeloManual) {
                OutlinedTextField(
                    value = otroModelo, onValueChange = { otroModelo = it.take(30) },
                    label = { Text("Nombre del modelo") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }

            Selector("Cilindraje", Textos.cilindraje(cilindraje), listOf("BAJO", "MEDIO", "ALTO"), { Textos.cilindraje(it) }) { cilindraje = it }
            Text(
                "Si cambias el cilindraje, se recalculan las frecuencias que no hayas personalizado.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Selector("Año", anio?.toString() ?: "", (anioActual + 1 downTo 1980).toList(), { it.toString() }) { anio = it }

            Selector("Tipo de moto (define la silueta)", Siluetas.nombre(tipo), Siluetas.tipos, { Siluetas.nombre(it) }) { tipo = it }
            Tarjeta {
                SiluetaMoto(tipo, Modifier.fillMaxWidth().height(120.dp), MaterialTheme.colorScheme.primary)
            }

            CampoNumero("Kilometraje actual (km)", km) { km = it }
            CampoNumero("Kilómetros que recorres por semana (km)", semana) { semana = it }

            OutlinedButton(
                onClick = { selectorFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (foto == null) "Agregar foto (opcional)" else "Cambiar foto") }
            if (foto != null) {
                FotoMoto(foto, tipo, Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.medium))
                TextButton(onClick = { foto = null }) { Text("Quitar foto y usar la silueta") }
            }

            Button(
                onClick = {
                    vm.editarMoto(
                        moto.copy(
                            marca = marcaFinal, modelo = modeloFinal, anio = anio ?: moto.anio,
                            cilindraje = cilindraje, kmActual = km.toIntOrNull() ?: moto.kmActual,
                            kmPorSemana = semana.toIntOrNull() ?: moto.kmPorSemana, foto = foto, tipo = tipo
                        )
                    ) { nav.popBackStack() }
                },
                enabled = valido,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Guardar cambios", fontWeight = FontWeight.Bold) }
        }
    }
}
