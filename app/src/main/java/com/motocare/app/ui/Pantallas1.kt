@file:OptIn(ExperimentalMaterial3Api::class)

package com.motocare.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as itemsGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.motocare.app.data.Moto
import com.motocare.app.data.Textos

@Composable
fun BienvenidaScreen(vm: MainViewModel, onContinuar: () -> Unit) {
    // Esta pantalla siempre se ve en oscuro, como el tablero de una moto
    MotoCareTheme(oscuro = true) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            var nombre by remember { mutableStateOf("") }
            Column(
                Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LogoMotoCare(112.dp)
                Spacer(Modifier.height(24.dp))
                Text("MotoCare", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    "El mantenimiento de tu moto, siempre al día. Todo se guarda solo en tu teléfono, sin cuenta ni Internet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(40) },
                    label = { Text("¿Cómo te llamas? (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        vm.completarBienvenida(nombre)
                        onContinuar()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Comenzar", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun HomeScreen(vm: MainViewModel, nav: NavController) {
    val motos by vm.motos.collectAsState()
    val moto by vm.motoActual.collectAsState()
    val alertas by vm.alertas.collectAsState()
    val lista = motos
    val m = moto

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperior("MotoCare", acciones = {
                IconButton(onClick = { nav.navigate("notificaciones") }) {
                    BadgedBox(badge = { if (alertas.isNotEmpty()) Badge { Text("${alertas.size}") } }) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones")
                    }
                }
            })
        },
        bottomBar = { BarraInferior("home") { nav.irTab(it) } }
    ) { pad ->
        when {
            lista == null -> Box(Modifier.fillMaxSize().padding(pad), Alignment.Center) { CircularProgressIndicator() }
            m == null -> EstadoVacio(
                emoji = "🏍",
                titulo = "Agrega tu primera moto",
                texto = "Registra tu moto y MotoCare te avisa cuándo toca cada cambio.",
                accion = "Ingresar moto",
                modifier = Modifier.padding(pad)
            ) { nav.navigate("agregar") }
            else -> PanelMoto(vm, nav, m, lista, Modifier.padding(pad))
        }
    }
}

@Composable
private fun PanelMoto(vm: MainViewModel, nav: NavController, m: Moto, motos: List<Moto>, modifier: Modifier) {
    val consumibles by remember(m.id) { vm.consumibles(m.id) }.collectAsState(initial = emptyList())
    var verTodos by remember { mutableStateOf(false) }
    var dialogoKm by remember { mutableStateOf(false) }
    val visibles = consumibles.filter { verTodos || it.visible }
    val fondoTablero = if (isSystemInDarkTheme()) Colores.Asfalto else Colores.Tinta
    val gris = Color(0xFFA7B0BE)

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (motos.size > 1) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    motos.forEach { x ->
                        FilterChip(
                            selected = x.id == m.id,
                            onClick = { vm.seleccionar(x.id) },
                            label = { Text("${x.marca} ${x.modelo}") }
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = fondoTablero)
            ) {
                FotoMoto(m.foto, Siluetas.tipoMoto(m), Modifier.fillMaxWidth().height(150.dp))
                Column(Modifier.padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${m.marca} ${m.modelo} · ${m.anio}",
                            color = Color.White, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { nav.navigate("editar/${m.id}") }) {
                            Text("Editar moto", color = Color(0xFF8CA6FF), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Kilometraje actual", color = gris, style = MaterialTheme.typography.labelMedium)
                            Text(Textos.km(m.kmActual), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(0.8f)) {
                            Text("Por semana", color = gris, style = MaterialTheme.typography.labelMedium)
                            Text(Textos.km(m.kmPorSemana), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { dialogoKm = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Actualizar kilometraje", tint = Color.White)
                        }
                    }
                }
            }
        }

        if (!m.configurada) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Carga tus últimos cambios", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            "Mientras no lo hagas, todos los anillos aparecen llenos aunque tu moto ya tenga kilómetros encima.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Button(onClick = { nav.navigate("configurar/${m.id}") }) { Text("Configurar ahora") }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Mis componentes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { verTodos = !verTodos }) { Text(if (verTodos) "Solo principales" else "Ver todos") }
            }
        }

        itemsGrid(visibles, key = { it.id }) { c ->
            AnilloConsumible(c, m.kmActual) { nav.navigate("consumible/${c.id}") }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { nav.navigate("historial/${m.id}") }, modifier = Modifier.weight(1f)) { Text("Historial", maxLines = 1) }
                OutlinedButton(onClick = { nav.navigate("recordatorios/${m.id}") }, modifier = Modifier.weight(1f)) { Text("Recordatorios", maxLines = 1) }
                OutlinedButton(onClick = { nav.navigate("menu/${m.id}") }, modifier = Modifier.weight(1f)) { Text("Menú", maxLines = 1) }
            }
        }
    }

    if (dialogoKm) {
        var km by remember { mutableStateOf(m.kmActual.toString()) }
        var semana by remember { mutableStateOf(m.kmPorSemana.toString()) }
        AlertDialog(
            onDismissRequest = { dialogoKm = false },
            title = { Text("Actualizar kilometraje") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CampoNumero("Kilometraje actual (km)", km) { km = it }
                    CampoNumero("Kilómetros por semana (km)", semana) { semana = it }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.actualizarKm(m.id, km.toIntOrNull() ?: m.kmActual, semana.toIntOrNull() ?: m.kmPorSemana)
                    dialogoKm = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { dialogoKm = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun PerfilScreen(vm: MainViewModel, nav: NavController) {
    val nombre by vm.nombre.collectAsState()
    val motos by vm.motos.collectAsState()
    val actual by vm.motoActual.collectAsState()
    var editarNombre by remember { mutableStateOf(false) }
    var porBorrar by remember { mutableStateOf<Moto?>(null) }
    val m = actual

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior("Mi perfil") },
        bottomBar = { BarraInferior("profile") { nav.irTab(it) } }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(52.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                nombre.take(1).uppercase().ifBlank { "M" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nombre.ifBlank { "Motociclista" }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tus datos se guardan solo en este teléfono",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editarNombre = true }) { Icon(Icons.Filled.Edit, contentDescription = "Editar nombre") }
                    }
                }
            }

            item { Text("Mis motos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

            items(motos.orEmpty(), key = { it.id }) { x ->
                val enUso = m?.id == x.id
                Card(
                    onClick = { vm.seleccionar(x.id) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().then(
                        if (enUso) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium) else Modifier
                    )
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        FotoMoto(x.foto, Siluetas.tipoMoto(x), Modifier.size(56.dp).clip(MaterialTheme.shapes.small))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${x.marca} ${x.modelo}", fontWeight = FontWeight.Bold)
                            Text(
                                "${x.anio} · ${Textos.km(x.kmActual)}" + if (enUso) " · en uso" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { nav.navigate("editar/${x.id}") }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar moto", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { porBorrar = x }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar moto", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item {
                Button(onClick = { nav.navigate("agregar") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ingresar moto", fontWeight = FontWeight.Bold)
                }
            }

            item { Text("Herramientas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        if (m != null) {
                            FilaHerramienta("Historial de cambios", Icons.Filled.List) { nav.navigate("historial/${m.id}") }
                            HorizontalDivider()
                            FilaHerramienta("Recordatorios (SOAT, seguro, tecnomecánica)", Icons.Filled.Notifications) { nav.navigate("recordatorios/${m.id}") }
                            HorizontalDivider()
                        }
                        FilaHerramienta("Respaldo y restauración", Icons.Filled.Settings) { nav.navigate("respaldo") }
                        HorizontalDivider()
                        FilaHerramienta("Privacidad y avisos", Icons.Filled.Lock) { nav.navigate("terminos") }
                    }
                }
            }
        }
    }

    if (editarNombre) {
        var texto by remember { mutableStateOf(nombre) }
        AlertDialog(
            onDismissRequest = { editarNombre = false },
            title = { Text("Tu nombre") },
            text = { OutlinedTextField(value = texto, onValueChange = { texto = it.take(40) }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    vm.guardarNombre(texto)
                    editarNombre = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editarNombre = false }) { Text("Cancelar") } }
        )
    }

    val borrar = porBorrar
    if (borrar != null) {
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("Eliminar ${borrar.marca} ${borrar.modelo}") },
            text = { Text("Se borrarán también su historial, consumibles y recordatorios. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.borrarMoto(borrar.id)
                    porBorrar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porBorrar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FilaHerramienta(texto: String, icono: ImageVector, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(texto) },
        leadingContent = { Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}
