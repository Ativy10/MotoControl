@file:OptIn(ExperimentalMaterial3Api::class)

package com.motocare.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motocare.app.data.Alerta
import com.motocare.app.data.Cambio
import com.motocare.app.data.Fechas
import com.motocare.app.data.Moto
import com.motocare.app.data.Recordatorio
import com.motocare.app.data.Textos
import java.time.LocalDate

// ---------------------------------------------------------------- Historial

@Composable
fun HistorialScreen(vm: MainViewModel, motoId: Long, onBack: () -> Unit) {
    val cambios by remember(motoId) { vm.historial(motoId) }.collectAsState(initial = emptyList())
    val motos by vm.motos.collectAsState()
    val moto = motos?.firstOrNull { it.id == motoId }
    val ctx = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperior("Historial", onBack = onBack, acciones = {
                if (cambios.isNotEmpty()) {
                    IconButton(onClick = { compartirHistorial(ctx, moto, cambios) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Compartir hoja de vida")
                    }
                }
            })
        }
    ) { pad ->
        if (cambios.isEmpty()) {
            EstadoVacio("📋", "Aún no hay registros", "Cuando registres un cambio o una revisión, aparecerá aquí.", modifier = Modifier.padding(pad))
        } else {
            LazyColumn(
                Modifier.padding(pad).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cambios, key = { it.id }) { c -> FilaCambio(c) }
            }
        }
    }
}

@Composable
private fun FilaCambio(c: Cambio) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(c.nombre, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (c.tipo == "REVISION") "Revisión" else "Cambio",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (c.tipo == "REVISION") Colores.Revision else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text("${Fechas.texto(c.fecha)} · ${Textos.km(c.km)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val detalle = listOf(c.marca, c.referencia).filter { it.isNotBlank() }.joinToString(" · ")
            if (detalle.isNotBlank()) Text(detalle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun compartirHistorial(ctx: Context, moto: Moto?, cambios: List<Cambio>) {
    val sb = StringBuilder()
    sb.appendLine("Hoja de vida · ${moto?.marca ?: ""} ${moto?.modelo ?: ""} ${moto?.anio ?: ""}".trim())
    if (moto != null) sb.appendLine("Kilometraje actual: ${Textos.km(moto.kmActual)}")
    sb.appendLine()
    for (c in cambios) {
        val extra = listOf(c.marca, c.referencia).filter { it.isNotBlank() }.joinToString(", ")
        sb.appendLine("${Fechas.texto(c.fecha)} · ${Textos.km(c.km)} · ${c.nombre}" + if (extra.isNotBlank()) " ($extra)" else "")
    }
    val intento = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    ctx.startActivity(Intent.createChooser(intento, "Compartir hoja de vida"))
}

// ------------------------------------------------------------ Recordatorios

@Composable
fun RecordatoriosScreen(vm: MainViewModel, motoId: Long, onBack: () -> Unit) {
    val recs by remember(motoId) { vm.recordatorios(motoId) }.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Recordatorios", onBack = onBack) }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listOf("SOAT", "SEGURO", "TECNOMECANICA"), key = { it }) { tipo ->
                TarjetaRecordatorio(tipo, recs.firstOrNull { it.tipo == tipo }) { exp, vig ->
                    vm.guardarRecordatorio(motoId, tipo, exp, vig)
                }
            }
        }
    }
}

@Composable
private fun TarjetaRecordatorio(tipo: String, actual: Recordatorio?, onGuardar: (Long?, Long?) -> Unit) {
    var expedicion by remember(actual) { mutableStateOf(actual?.expedicion) }
    var vigencia by remember(actual) { mutableStateOf(actual?.vigencia) }
    val dias = actual?.vigencia?.let { Fechas.diasHasta(it) }

    Tarjeta(Textos.recordatorio(tipo)) {
        if (dias != null) {
            val (texto, color) = when {
                dias < 0 -> "Vencido hace ${-dias} días" to Colores.Rojo
                dias == 0L -> "Vence hoy" to Colores.Rojo
                dias <= 30 -> "Vence en $dias días" to Colores.Ambar
                else -> "Vigente · vence en $dias días" to Colores.Verde
            }
            Text(texto, color = color, fontWeight = FontWeight.Bold)
        }
        CampoFecha("Fecha de expedición", expedicion) { expedicion = it }
        CampoFecha("Fecha de vencimiento", vigencia) { vigencia = it }
        Button(
            onClick = { onGuardar(expedicion, vigencia) },
            enabled = vigencia != null && (expedicion != actual?.expedicion || vigencia != actual?.vigencia),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) { Text("Guardar ${Textos.recordatorio(tipo)}", fontWeight = FontWeight.Bold) }
    }
}

// ----------------------------------------------------------- Notificaciones

@Composable
fun NotificacionesScreen(vm: MainViewModel, onBack: () -> Unit) {
    val alertas by vm.alertas.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Notificaciones", onBack = onBack) }
    ) { pad ->
        if (alertas.isEmpty()) {
            EstadoVacio("✅", "Todo en orden", "No hay cambios pendientes ni documentos por vencer.", modifier = Modifier.padding(pad))
        } else {
            LazyColumn(
                Modifier.padding(pad).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(alertas, key = { it.key }) { a -> FilaAlerta(a) }
            }
        }
    }
}

@Composable
private fun FilaAlerta(a: Alerta) {
    val color = if (a.critica) Colores.Rojo else Colores.Ambar
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(10.dp).background(color, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(a.titulo, fontWeight = FontWeight.Bold)
                Text(a.detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ----------------------------------------------------------- Menú principal

@Composable
fun MenuPrincipalScreen(vm: MainViewModel, motoId: Long, onBack: () -> Unit) {
    val consumibles by remember(motoId) { vm.consumibles(motoId) }.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Menú principal", onBack = onBack) }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item {
                Text(
                    "Elige qué consumibles se muestran en la pantalla Mi moto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(consumibles, key = { it.id }) { c ->
                ListItem(
                    headlineContent = { Text(c.nombre) },
                    leadingContent = { Text(c.icono) },
                    trailingContent = { Switch(checked = c.visible, onCheckedChange = { vm.mostrarEnMenu(c, it) }) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
        }
    }
}

// ------------------------------------------------------------------ Respaldo

@Composable
fun RespaldoScreen(vm: MainViewModel, onBack: () -> Unit) {
    var mensaje by remember { mutableStateOf<String?>(null) }
    var porImportar by remember { mutableStateOf<Uri?>(null) }

    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportarA(uri) { ok ->
            mensaje = if (ok) "Respaldo guardado correctamente." else "No se pudo guardar el respaldo."
        }
    }
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) porImportar = uri
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Respaldo y restauración", onBack = onBack) }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Tarjeta("Guardar respaldo") {
                Text(
                    "Crea un archivo con tus motos, historial y recordatorios. Guárdalo en tu nube, correo o computador: es la única copia de seguridad que existe, porque MotoCare no usa servidores.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { exportar.launch("motocare-respaldo-${LocalDate.now()}.json") },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Crear respaldo", fontWeight = FontWeight.Bold) }
            }
            Tarjeta("Restaurar respaldo") {
                Text(
                    "Reemplaza todos los datos actuales por los de un archivo de respaldo. Las fotos de las motos no se incluyen en el archivo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = { importar.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Elegir archivo", fontWeight = FontWeight.Bold) }
            }
            if (mensaje != null) {
                Text(mensaje ?: "", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }

    val uri = porImportar
    if (uri != null) {
        AlertDialog(
            onDismissRequest = { porImportar = null },
            title = { Text("¿Restaurar este respaldo?") },
            text = { Text("Se reemplazarán todos los datos que tienes ahora en la app. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    porImportar = null
                    vm.importarDe(uri) { ok ->
                        mensaje = if (ok) "Respaldo restaurado correctamente." else "El archivo no es un respaldo válido de MotoCare."
                    }
                }) { Text("Restaurar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porImportar = null }) { Text("Cancelar") } }
        )
    }
}

// ------------------------------------------------------------------ Privacidad

@Composable
fun TerminosScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Privacidad y avisos", onBack = onBack) }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Tarjeta("Tus datos son tuyos") {
                Text("MotoCare guarda todo (motos, kilometrajes, historial y recordatorios) únicamente en la memoria de este teléfono. La app no tiene cuentas, no usa Internet y no envía información a ningún servidor ni a terceros.")
            }
            Tarjeta("Copias de seguridad") {
                Text("Si desinstalas la app o cambias de teléfono sin haber creado un respaldo, los datos se pierden. Crea respaldos de vez en cuando desde Mi perfil.")
            }
            Tarjeta("Valores de referencia") {
                Text("Las frecuencias de mantenimiento que trae la app son generales. Cada moto es distinta: ajústalas según el manual del fabricante o la recomendación de tu mecánico. MotoCare es una ayuda para llevar el control y no reemplaza una revisión técnica.")
            }
            Tarjeta("Notificaciones") {
                Text("Los avisos de cambios pendientes y documentos por vencer se generan en tu teléfono, una vez al día. Puedes desactivarlos desde los ajustes de Android.")
            }
        }
    }
}
