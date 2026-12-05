@file:OptIn(ExperimentalMaterial3Api::class)

package com.motocare.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.motocare.app.data.Calc
import com.motocare.app.data.Consumible
import com.motocare.app.data.Estado
import com.motocare.app.data.Fechas
import com.motocare.app.data.Textos
import java.io.File
import kotlin.math.roundToInt

@Composable
fun BarraSuperior(
    titulo: String,
    onBack: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
fun BarraInferior(actual: String, onIr: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = actual == "home",
            onClick = { onIr("home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Mi moto") }
        )
        NavigationBarItem(
            selected = actual == "profile",
            onClick = { onIr("profile") },
            icon = { Icon(Icons.Filled.Person, contentDescription = null) },
            label = { Text("Mi perfil") }
        )
    }
}

/** Logo propio: rueda con chulo, dibujado en el lienzo. */
@Composable
fun LogoMotoCare(tam: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(tam)) {
        val k = size.width / 60f
        fun p(x: Float, y: Float) = Offset((x - 24f) * k, (y - 24f) * k)
        drawCircle(
            color = Color(0xFF2F5BFF),
            radius = 25f * k,
            center = p(54f, 54f),
            style = Stroke(width = 7f * k)
        )
        val chulo = Path().apply {
            moveTo(p(42f, 55f).x, p(42f, 55f).y)
            lineTo(p(51f, 64f).x, p(51f, 64f).y)
            lineTo(p(67f, 45f).x, p(67f, 45f).y)
        }
        drawPath(chulo, Color.White, style = Stroke(width = 7f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Medidor de 20 segmentos, como el indicador de un tablero. */
@Composable
fun MedidorSegmentado(porcentaje: Int, color: Color, modifier: Modifier = Modifier) {
    val total = 20
    val llenos = (porcentaje / 100f * total).roundToInt()
    Row(
        modifier.fillMaxWidth().height(10.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (i < llenos) color else MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

fun colorDeConsumible(c: Consumible, kmActual: Int): Color {
    if (c.tipo == "REVISION") return Colores.Revision
    return when (Calc.estado(Calc.porcentaje(c, kmActual))) {
        Estado.ROJO -> Colores.Rojo
        Estado.AMARILLO -> Colores.Ambar
        Estado.VERDE -> Colores.Verde
    }
}

@Composable
fun BarraConsumible(c: Consumible, kmActual: Int, onClick: () -> Unit) {
    val p = Calc.porcentaje(c, kmActual)
    val restantes = Calc.restantes(c, kmActual)
    val color = colorDeConsumible(c, kmActual)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(color.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(c.icono, fontSize = 20.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.nombre, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (restantes > 0) "Restan ${Textos.km(restantes)}" else "Pasado por ${Textos.km(-restantes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("$p%", fontWeight = FontWeight.Bold, color = color, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            MedidorSegmentado(p, color)
        }
    }
}

@Composable
fun Tarjeta(titulo: String? = null, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (titulo != null) Text(titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

@Composable
fun CampoNumero(etiqueta: String, valor: String, modifier: Modifier = Modifier, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = { s -> onCambio(s.filter { it.isDigit() }.take(7)) },
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CampoFecha(etiqueta: String, valor: Long?, modifier: Modifier = Modifier, onCambio: (Long?) -> Unit) {
    var abrir by remember { mutableStateOf(false) }

    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = Fechas.texto(valor),
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { abrir = true })
    }

    if (abrir) {
        val estado = rememberDatePickerState(initialSelectedDateMillis = valor ?: Fechas.hoy())
        DatePickerDialog(
            onDismissRequest = { abrir = false },
            confirmButton = {
                TextButton(onClick = {
                    onCambio(estado.selectedDateMillis)
                    abrir = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abrir = false }) { Text("Cancelar") } }
        ) { DatePicker(state = estado) }
    }
}

@Composable
fun <T> Selector(
    etiqueta: String,
    seleccion: String,
    opciones: List<T>,
    texto: (T) -> String,
    modifier: Modifier = Modifier,
    onElegir: (T) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }, modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = seleccion,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(texto(opcion)) },
                    onClick = {
                        onElegir(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
fun SiluetaMoto(tipo: String?, modifier: Modifier = Modifier, tinte: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Image(
        painter = painterResource(Siluetas.recurso(tipo)),
        contentDescription = null,
        /** colorFilter = ColorFilter.tint(tinte), */ 
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

/** Foto de la moto; si no hay foto, se muestra la silueta de su tipo. */
@Composable
fun FotoMoto(ruta: String?, tipo: String?, modifier: Modifier = Modifier) {
    val archivo = remember(ruta) { ruta?.let { File(it) }?.takeIf { it.exists() } }
    if (archivo != null) {
        AsyncImage(model = archivo, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            SiluetaMoto(tipo, Modifier.fillMaxSize().padding(12.dp))
        }
    }
}

@Composable
fun IconoConsumible(nombre: String, emoji: String, modifier: Modifier = Modifier) {
    val id = Iconos.recurso(nombre)
    if (id != null) {
        Image(painter = painterResource(id), contentDescription = null, modifier = modifier)
    } else {
        Box(modifier, contentAlignment = Alignment.Center) { Text(emoji, fontSize = 22.sp) }
    }
}

/** Tarjeta de la cuadrícula "Mis componentes": anillo de desgaste con el ícono en el centro. */
@Composable
fun AnilloConsumible(c: Consumible, kmActual: Int, onClick: () -> Unit) {
    val p = Calc.porcentaje(c, kmActual)
    val color = colorDeConsumible(c, kmActual)
    val pista = MaterialTheme.colorScheme.surfaceVariant

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val trazo = 8.dp.toPx()
                    val lado = size.minDimension - trazo
                    val esquina = Offset(trazo / 2f, trazo / 2f)
                    drawArc(
                        color = pista, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                        topLeft = esquina, size = Size(lado, lado), style = Stroke(trazo)
                    )
                    if (p > 0) {
                        drawArc(
                            color = color, startAngle = -90f, sweepAngle = 360f * p / 100f, useCenter = false,
                            topLeft = esquina, size = Size(lado, lado), style = Stroke(trazo, cap = StrokeCap.Round)
                        )
                    }
                }
                IconoConsumible(c.nombre, c.icono, Modifier.size(40.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text("$p%", fontWeight = FontWeight.Bold, color = color, style = MaterialTheme.typography.titleSmall)
            Text(
                c.nombre,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EstadoVacio(
    emoji: String,
    titulo: String,
    texto: String,
    accion: String? = null,
    modifier: Modifier = Modifier,
    onAccion: () -> Unit = {}
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (accion != null) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onAccion) { Text(accion) }
        }
    }
}
