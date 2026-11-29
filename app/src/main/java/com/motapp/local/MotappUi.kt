package com.motapp.local

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motapp.local.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val MotappDark = Color(0xFF333333)
private val MotappHeader = Color(0xFF686868)
private val MotappGreen = Color(0xFF3B8E42)
private val MotappBlue = Color(0xFF169BD5)
private val MotappGrey = Color(0xFFD8D8D8)
private val MotappYellow = Color(0xFFEAAE04)
private val MotappRed = Color(0xFFD9534F)
private val MotappPurple = Color(0xFF7E4C9E)

@Composable
fun MotappTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = MotappGreen, secondary = MotappBlue, background = Color(0xFFF5F5F5), surface = Color.White, error = MotappRed),
        typography = Typography(defaultFontFamily = FontFamily.SansSerif),
        content = content
    )
}

private enum class MainTab(val label: String) {
    MOTO("Mi moto"), PROFILE("Mi perfil"), WORKSHOPS("Talleres"), EXPLORE("Explorar"), TUTORIALS("Tutoriales"),
    HISTORY("Hoja de vida"), REMINDERS("Recordatorios"), ALERTS("Notificaciones")
}

private val starterCatalog = listOf(
    "Aceite de motor" to "Consumible",
    "Filtro de aceite" to "Consumible",
    "Filtro de aire" to "Consumible",
    "Bujía" to "Consumible",
    "Kit de arrastre" to "Consumible",
    "Pastillas de freno delanteras" to "Consumible",
    "Pastillas de freno traseras" to "Consumible",
    "Líquido de frenos" to "Consumible",
    "Refrigerante" to "Consumible",
    "Batería" to "Consumible",
    "Neumático delantero" to "Consumible",
    "Neumático trasero" to "Consumible",
    "Aceite de suspensión" to "Consumible",
    "Revisión general" to "Revisión",
    "Revisión de frenos" to "Revisión",
    "Revisión de transmisión" to "Revisión"
)

@Composable
fun MotappApp(dao: MotappDao) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("motapp-local", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val motorcycles by dao.observeMotorcycles().collectAsState(initial = emptyList())
    val workshops by dao.observeWorkshops().collectAsState(initial = emptyList())
    var selectedMotorcycleId by rememberSaveable { mutableLongStateOf(prefs.getLong("selected_motorcycle_id", -1L)) }
    LaunchedEffect(motorcycles) {
        if (motorcycles.isNotEmpty() && motorcycles.none { it.id == selectedMotorcycleId }) {
            selectedMotorcycleId = motorcycles.first().id
            prefs.edit().putLong("selected_motorcycle_id", selectedMotorcycleId).apply()
        }
    }
    val motorcycle = motorcycles.firstOrNull { it.id == selectedMotorcycleId }
    val consumables by remember(motorcycle?.id) { motorcycle?.let { dao.observeConsumables(it.id) } ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val history by remember(motorcycle?.id) { motorcycle?.let { dao.observeHistory(it.id) } ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val reminders by remember(motorcycle?.id) { motorcycle?.let { dao.observeReminders(it.id) } ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())

    var tab by rememberSaveable { mutableStateOf(MainTab.MOTO) }
    var showMotorcycleEditor by remember { mutableStateOf(false) }
    var editingMotorcycle by remember { mutableStateOf<MotorcycleEntity?>(null) }
    var deletingMotorcycle by remember { mutableStateOf<MotorcycleEntity?>(null) }
    var showConsumableEditor by remember { mutableStateOf(false) }
    var editingConsumable by remember { mutableStateOf<ConsumableEntity?>(null) }
    var showReminderEditor by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var showWorkshopEditor by remember { mutableStateOf(false) }
    var editingWorkshop by remember { mutableStateOf<WorkshopEntity?>(null) }
    var showServiceEditor by remember { mutableStateOf(false) }
    var showMileageEditor by remember { mutableStateOf(false) }
    var showMainMenuEditor by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) scope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { BackupManager.export(context, uri, dao) } }
            message = if (result.isSuccess) "Respaldo exportado correctamente" else "No se pudo exportar: ${result.exceptionOrNull()?.message}"
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) pendingImportUri = uri
    }
    val historyExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        val currentMoto = motorcycle
        val currentHistory = history
        if (uri != null && currentMoto != null) scope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { BackupManager.exportHistory(context, uri, currentMoto, currentHistory) } }
            message = if (result.isSuccess) "Hoja de vida exportada como CSV" else "No se pudo exportar: ${result.exceptionOrNull()?.message}"
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        topBar = {
            MotappTopBar(
                title = when (tab) {
                    MainTab.MOTO -> "Mi moto"
                    MainTab.PROFILE -> "Mi perfil"
                    MainTab.HISTORY -> "Hoja de vida"
                    MainTab.REMINDERS -> "Recordatorios"
                    MainTab.WORKSHOPS -> "Talleres"
                    MainTab.EXPLORE -> "Explorar"
                    MainTab.TUTORIALS -> "Tutoriales"
                    MainTab.ALERTS -> "Notificaciones"
                },
                onAlerts = { tab = MainTab.ALERTS },
                alertCount = countAlerts(motorcycle, consumables, reminders)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf(MainTab.MOTO, MainTab.PROFILE, MainTab.WORKSHOPS, MainTab.EXPLORE, MainTab.TUTORIALS).forEach { item ->
                    NavigationBarItem(
                        selected = tab == item || (item == MainTab.PROFILE && tab in listOf(MainTab.HISTORY, MainTab.REMINDERS, MainTab.ALERTS)),
                        onClick = { tab = item },
                        icon = {
                            Icon(when (item) {
                                MainTab.MOTO -> Icons.Default.TwoWheeler
                                MainTab.PROFILE -> Icons.Default.Person
                                MainTab.WORKSHOPS -> Icons.Default.Build
                                MainTab.EXPLORE -> Icons.Default.Info
                                else -> Icons.Default.Settings
                            }, contentDescription = null)
                        },
                        label = { Text(item.label, fontSize = 10.sp, maxLines = 1) },
                        alwaysShowLabel = true
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = remember { SnackbarHostState() }) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                MainTab.MOTO -> DashboardScreen(
                    motorcycle = motorcycle,
                    motorcycles = motorcycles,
                    consumables = consumables,
                    onSelectMotorcycle = { selectedMotorcycleId = it; prefs.edit().putLong("selected_motorcycle_id", it).apply() },
                    onAddMotorcycle = { editingMotorcycle = null; showMotorcycleEditor = true },
                    onEditMotorcycle = { editingMotorcycle = it; showMotorcycleEditor = true },
                    onEditMileage = { showMileageEditor = true },
                    onAddConsumable = { editingConsumable = null; showConsumableEditor = true },
                    onEditConsumable = { editingConsumable = it; showConsumableEditor = true },
                    onNotifications = { tab = MainTab.ALERTS },
                    onHistory = { tab = MainTab.HISTORY },
                    onReminders = { tab = MainTab.REMINDERS }
                )
                MainTab.HISTORY -> HistoryScreen(motorcycle, history) { if (motorcycle != null) historyExportLauncher.launch("hoja-de-vida-${motorcycle.reference}-${LocalDate.now()}.csv") }
                MainTab.REMINDERS -> RemindersScreen(
                    motorcycle, reminders,
                    onAdd = { editingReminder = null; showReminderEditor = true },
                    onEdit = { editingReminder = it; showReminderEditor = true },
                    onDelete = { scope.launch { dao.deleteReminder(it) } }
                )
                MainTab.WORKSHOPS -> WorkshopsScreen(
                    workshops,
                    onAdd = { editingWorkshop = null; showWorkshopEditor = true },
                    onEdit = { editingWorkshop = it; showWorkshopEditor = true },
                    onDelete = { scope.launch { dao.deleteWorkshop(it) } },
                    onService = { if (motorcycle == null) message = "Primero registra una motocicleta" else if (workshops.isEmpty()) message = "Primero registra un taller" else showServiceEditor = true }
                )
                MainTab.PROFILE -> MoreScreen(
                    motorcycles = motorcycles,
                    selectedMotorcycleId = selectedMotorcycleId,
                    onSelectMotorcycle = { selectedMotorcycleId = it; prefs.edit().putLong("selected_motorcycle_id", it).apply() },
                    onAddMoto = { editingMotorcycle = null; showMotorcycleEditor = true },
                    onEditMoto = { editingMotorcycle = it; showMotorcycleEditor = true },
                    onDeleteMoto = { deletingMotorcycle = it },
                    onHistory = { tab = MainTab.HISTORY },
                    onReminders = { tab = MainTab.REMINDERS },
                    onMenu = { showMainMenuEditor = true },
                    onExport = { exportLauncher.launch("motapp-respaldo-${LocalDate.now()}.json") },
                    onImport = { importLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
                    onTerms = { showTerms = true }
                )
                MainTab.EXPLORE -> ExploreScreen(onOpenWorkshops = { tab = MainTab.WORKSHOPS }, onOpenMoto = { tab = MainTab.MOTO })
                MainTab.TUTORIALS -> TutorialsScreen()
                MainTab.ALERTS -> AlertsScreen(motorcycle, consumables, reminders, onOpenConsumable = { editingConsumable = it; showConsumableEditor = true }, onOpenReminder = { tab = MainTab.REMINDERS; editingReminder = it; showReminderEditor = true })
            }
        }
    }

    if (showMotorcycleEditor) MotorcycleEditorDialog(
        item = editingMotorcycle,
        onDismiss = { showMotorcycleEditor = false },
        onSave = { item ->
            scope.launch {
                if (item.id == 0L) {
                    val id = dao.insertMotorcycle(item)
                    selectedMotorcycleId = id
                    prefs.edit().putLong("selected_motorcycle_id", id).apply()
                } else dao.updateMotorcycle(item)
                showMotorcycleEditor = false
                message = "Motocicleta guardada"
            }
        },
        onDelete = { item -> deletingMotorcycle = item; showMotorcycleEditor = false }
    )
    if (pendingImportUri != null) AlertDialog(
        onDismissRequest = { pendingImportUri = null },
        title = { Text("Restaurar copia de seguridad") },
        text = { Text("Esta operación reemplazará todas las motocicletas, consumibles, registros, recordatorios y talleres guardados actualmente. Exporta primero una copia si deseas conservarlos. ¿Deseas continuar?") },
        confirmButton = { TextButton(onClick = {
            val uri = pendingImportUri!!
            pendingImportUri = null
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { BackupManager.import(context, uri, AppDatabase.get(context)) } }
                if (result.isSuccess) {
                    val refreshed = withContext(Dispatchers.IO) { dao.allMotorcycles() }
                    selectedMotorcycleId = refreshed.firstOrNull()?.id ?: -1L
                    prefs.edit().putLong("selected_motorcycle_id", selectedMotorcycleId).apply()
                    message = "Respaldo restaurado correctamente."
                } else message = "No se pudo restaurar: ${result.exceptionOrNull()?.message}"
            }
        }) { Text("Reemplazar datos", color = MotappRed) } },
        dismissButton = { TextButton(onClick = { pendingImportUri = null }) { Text("Cancelar") } }
    )
    if (deletingMotorcycle != null) AlertDialog(
        onDismissRequest = { deletingMotorcycle = null },
        title = { Text("Eliminar motocicleta") },
        text = { Text("Se eliminarán también sus consumibles, historial y recordatorios. Esta operación no se puede deshacer.") },
        confirmButton = { TextButton(onClick = {
            val target = deletingMotorcycle!!
            scope.launch { dao.deleteMotorcycle(target); if (selectedMotorcycleId == target.id) selectedMotorcycleId = -1L; prefs.edit().putLong("selected_motorcycle_id", selectedMotorcycleId).apply() }
            deletingMotorcycle = null
        }) { Text("Eliminar", color = MotappRed) } },
        dismissButton = { TextButton(onClick = { deletingMotorcycle = null }) { Text("Cancelar") } }
    )
    if (showMileageEditor && motorcycle != null) MileageEditorDialog(motorcycle, onDismiss = { showMileageEditor = false }, onSave = { km, average ->
        scope.launch { dao.updateMotorcycle(motorcycle.copy(currentKm = km, weeklyAverageKm = average)); showMileageEditor = false; message = "Kilometraje actualizado" }
    })
    if (showConsumableEditor && motorcycle != null) ConsumableEditorDialog(
        item = editingConsumable,
        motorcycle = motorcycle,
        onDismiss = { showConsumableEditor = false },
        onSave = { item, eventType ->
            scope.launch {
                val id = if (item.id == 0L) dao.insertConsumable(item) else { dao.updateConsumable(item); item.id }
                if (eventType != null) {
                    dao.insertHistory(HistoryEventEntity(motorcycleId = motorcycle.id, consumableId = id, eventType = eventType, name = item.name, date = item.lastChangeDate, odometerKm = item.lastChangeKm, brand = item.brand, reference = item.reference, notes = item.notes))
                    if (item.lastChangeKm > motorcycle.currentKm) dao.updateMotorcycle(motorcycle.copy(currentKm = item.lastChangeKm))
                }
                showConsumableEditor = false
                message = if (eventType == null) "Consumible guardado" else "$eventType registrado"
            }
        },
        onDelete = { item -> scope.launch { dao.deleteConsumable(item); showConsumableEditor = false; message = "Consumible eliminado" } }
    )
    if (showReminderEditor && motorcycle != null) ReminderEditorDialog(editingReminder, motorcycle, onDismiss = { showReminderEditor = false }, onSave = { item ->
        scope.launch { if (item.id == 0L) dao.insertReminder(item) else dao.updateReminder(item); showReminderEditor = false; message = "Recordatorio guardado" }
    })
    if (showWorkshopEditor) WorkshopEditorDialog(editingWorkshop, onDismiss = { showWorkshopEditor = false }, onSave = { item ->
        scope.launch { if (item.id == 0L) dao.insertWorkshop(item) else dao.updateWorkshop(item); showWorkshopEditor = false; message = "Taller guardado" }
    })
    if (showServiceEditor && motorcycle != null) ServiceEditorDialog(motorcycle, workshops, onDismiss = { showServiceEditor = false }, onSave = { event ->
        scope.launch { dao.insertHistory(event); if (event.odometerKm > motorcycle.currentKm) dao.updateMotorcycle(motorcycle.copy(currentKm = event.odometerKm)); showServiceEditor = false; message = "Servicio registrado en la hoja de vida" }
    })
    if (showMainMenuEditor) MainMenuEditorDialog(consumables, onDismiss = { showMainMenuEditor = false }, onSave = { changed ->
        scope.launch { changed.forEach { dao.updateConsumable(it) }; showMainMenuEditor = false }
    })
    if (showTerms) AlertDialog(onDismissRequest = { showTerms = false }, title = { Text("Privacidad y uso local") }, text = { Text("Motapp Local almacena los datos de tus motocicletas en este dispositivo. No requiere cuenta ni envía tus registros a un servidor. Exporta una copia de seguridad periódicamente. Al desinstalar la aplicación, los datos locales pueden perderse si no has exportado una copia.") }, confirmButton = { TextButton(onClick = { showTerms = false }) { Text("Aceptar") } })
    if (message.isNotBlank()) AlertDialog(onDismissRequest = { message = "" }, title = { Text("Motapp Local") }, text = { Text(message) }, confirmButton = { TextButton(onClick = { message = "" }) { Text("Aceptar") } })
}

@Composable
private fun MotappTopBar(title: String, onAlerts: () -> Unit, alertCount: Int) {
    Surface(color = MotappHeader, shadowElevation = 3.dp) {
        Row(Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = Color.White, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("MOTAPP", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 17.sp)
                Text(title.uppercase(), color = Color.White.copy(alpha = .82f), fontSize = 9.sp, letterSpacing = 1.1.sp)
            }
            Box {
                IconButton(onClick = onAlerts) { Icon(Icons.Default.Notifications, null, tint = Color.White) }
                if (alertCount > 0) Surface(Modifier.align(Alignment.TopEnd).size(18.dp), shape = CircleShape, color = MotappRed) {
                    Box(contentAlignment = Alignment.Center) { Text(alertCount.coerceAtMost(99).toString(), fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    motorcycle: MotorcycleEntity?, motorcycles: List<MotorcycleEntity>, consumables: List<ConsumableEntity>,
    onSelectMotorcycle: (Long) -> Unit, onAddMotorcycle: () -> Unit, onEditMotorcycle: (MotorcycleEntity) -> Unit,
    onEditMileage: () -> Unit, onAddConsumable: () -> Unit, onEditConsumable: (ConsumableEntity) -> Unit,
    onNotifications: () -> Unit, onHistory: () -> Unit, onReminders: () -> Unit
) {
    var showMotoMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        if (motorcycle == null) {
            EmptyState("Registra tu motocicleta", "Comienza ingresando los datos de tu moto y su kilometraje actual.", "Ingresar moto", onAddMotorcycle)
            return@Column
        }
        Surface(color = Color.Black, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp), modifier = Modifier.fillMaxWidth()) {
            Box {
                TextButton(onClick = { showMotoMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▼  ${motorcycle.reference.ifBlank { "Mi motocicleta" }}  ▼", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("${motorcycle.brand} · ${motorcycle.year}", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                DropdownMenu(expanded = showMotoMenu, onDismissRequest = { showMotoMenu = false }) {
                    motorcycles.forEach { moto -> DropdownMenuItem(text = { Text("${moto.brand} ${moto.reference} (${moto.year})") }, onClick = { onSelectMotorcycle(moto.id); showMotoMenu = false }) }
                    Divider()
                    DropdownMenuItem(text = { Text("+ Ingresar otra moto") }, onClick = { showMotoMenu = false; onAddMotorcycle() })
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Kilometraje actual", "${motorcycle.currentKm} km", Modifier.weight(1f), onEditMileage)
            MetricCard("Kilómetros por semana", "${motorcycle.weeklyAverageKm} km", Modifier.weight(1f), onEditMileage)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { onEditMotorcycle(motorcycle) }) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Editar moto") }
            TextButton(onClick = onEditMileage) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Editar km") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Mis consumibles", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MotappDark)
            TextButton(onClick = onAddConsumable) { Icon(Icons.Default.Add, null); Text("Añadir") }
        }
        val visible = if (consumables.any { it.isPrimary }) consumables.filter { it.isPrimary } else consumables
        if (visible.isEmpty()) {
            EmptyState("Aún no tienes consumibles", "Añade elementos de mantenimiento y configura su frecuencia para comenzar a seguirlos.", "Configurar consumibles", onAddConsumable)
        } else {
            visible.forEach { item -> ConsumableProgressCard(item, motorcycle.currentKm) { onEditConsumable(item) } }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f)) { Icon(Icons.Default.History, null); Spacer(Modifier.width(4.dp)); Text("Hoja de vida") }
            OutlinedButton(onClick = onReminders, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Notifications, null); Spacer(Modifier.width(4.dp)); Text("Recordatorios") }
        }
        OutlinedButton(onClick = onNotifications, modifier = Modifier.fillMaxWidth()) { Text("Ver notificaciones y alertas") }
        Text("Los intervalos predeterminados no están disponibles en el APK original; configura la frecuencia indicada por el fabricante de tu motocicleta o el manual del componente.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.padding(top = 8.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MotappGrey), shape = RoundedCornerShape(3.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 11.sp, color = MotappDark, fontWeight = FontWeight.Bold)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.Black)
            Text("Editar", fontSize = 10.sp, color = MotappBlue)
        }
    }
}

@Composable
private fun ConsumableProgressCard(item: ConsumableEntity, currentKm: Long, onClick: () -> Unit) {
    val used = (currentKm - item.lastChangeKm).coerceAtLeast(0)
    val remaining = item.frequencyKm + item.adjustmentKm - used
    val percentage = if (item.frequencyKm > 0) (remaining.toDouble() / item.frequencyKm * 100.0).coerceIn(0.0, 100.0) else 0.0
    val barColor = when {
        item.type == "Revisión" -> MotappPurple
        item.frequencyKm <= 0 -> Color.LightGray
        percentage >= 67.0 -> MotappGreen
        percentage >= 33.0 -> MotappYellow
        else -> MotappRed
    }
    Card(Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFE0E0E0)), shape = RoundedCornerShape(5.dp)) {
        Column(Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = barColor.copy(alpha = .13f), shape = CircleShape, modifier = Modifier.size(37.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(if (item.type == "Revisión") "✓" else "⚙", fontSize = 19.sp, color = barColor, fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, color = MotappDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.type + if (item.isPrimary) " · Principal" else "", color = Color.Gray, fontSize = 10.sp)
                }
                Text(if (item.frequencyKm > 0) "${percentage.toInt()}%" else "Configurar", color = barColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.height(9.dp))
            LinearProgressIndicator(progress = { (percentage / 100.0).toFloat() }, modifier = Modifier.fillMaxWidth().height(7.dp), color = barColor, trackColor = Color(0xFFEAEAEA))
            Spacer(Modifier.height(5.dp))
            when {
                item.frequencyKm <= 0 -> Text("Frecuencia sin configurar · Toca para ajustar", fontSize = 11.sp, color = Color.Gray)
                percentage <= 10.0 -> Text(if (remaining < 0) "Superó el intervalo en ${-remaining} km" else "Restan $remaining km · Requiere atención", fontSize = 11.sp, color = MotappRed, fontWeight = FontWeight.SemiBold)
                else -> Text("Restan $remaining km · Último registro: ${item.lastChangeDate.ifBlank { "Sin fecha" }}", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun HistoryScreen(motorcycle: MotorcycleEntity?, history: List<HistoryEventEntity>, onExport: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        if (motorcycle == null) { EmptyState("Sin motocicleta", "Registra una moto para crear su hoja de vida.", null, {}); return@Column }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${motorcycle.brand} ${motorcycle.reference}", fontWeight = FontWeight.Bold, color = MotappDark)
                Text("Hoja de vida · ${motorcycle.year}", color = Color.Gray, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onExport, enabled = history.isNotEmpty()) { Icon(Icons.Default.Save, null); Text("CSV") }
        }
        Spacer(Modifier.height(12.dp))
        if (history.isEmpty()) EmptyState("No hay registros", "Los cambios, revisiones y servicios que registres aparecerán aquí.", null, {})
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Row(Modifier.fillMaxWidth().background(MotappGrey).padding(9.dp)) { Text("Fecha", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("Consumo / operación", Modifier.weight(1.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("Km", Modifier.weight(.6f), fontWeight = FontWeight.Bold, fontSize = 12.sp) } }
            items(history, key = { it.id }) { event ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(event.date, Modifier.weight(1f), fontSize = 12.sp)
                            Text(event.eventType, color = if (event.eventType == "Revisión") MotappPurple else MotappGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Text(event.name, fontWeight = FontWeight.Bold)
                        Text("${event.odometerKm} km${if (event.brand.isNotBlank()) " · ${event.brand}" else ""}${if (event.reference.isNotBlank()) " · ${event.reference}" else ""}", fontSize = 12.sp, color = Color.Gray)
                        if (event.workshopName.isNotBlank()) Text("Taller: ${event.workshopName}", fontSize = 12.sp)
                        if (event.notes.isNotBlank()) Text(event.notes, fontSize = 12.sp)
                        if (event.cost > 0) Text("Costo: ${event.cost}", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersScreen(motorcycle: MotorcycleEntity?, reminders: List<ReminderEntity>, onAdd: () -> Unit, onEdit: (ReminderEntity) -> Unit, onDelete: (ReminderEntity) -> Unit) {
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Recordatorios", fontSize = 19.sp, fontWeight = FontWeight.Bold); Text(motorcycle?.reference ?: "Selecciona una motocicleta", color = Color.Gray, fontSize = 12.sp) }
            Button(onClick = onAdd, enabled = motorcycle != null) { Icon(Icons.Default.Add, null); Text("Nuevo") }
        }
        Spacer(Modifier.height(12.dp))
        if (motorcycle == null || reminders.isEmpty()) EmptyState("Sin recordatorios", "Crea avisos por fecha de expedición o vencimiento para documentos y tareas de tu moto.", null, {})
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reminders, key = { it.id }) { reminder ->
                val days = daysUntil(reminder.dueDate)
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(reminder.title, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            Text(if (days == null) "Fecha inválida" else when { days < 0 -> "Vencido"; days == 0L -> "Hoy"; days <= 15 -> "$days días"; else -> reminder.dueDate }, color = if (days != null && days <= 15) MotappRed else MotappGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text("Expedición: ${reminder.issueDate} · Vencimiento: ${reminder.dueDate}", fontSize = 12.sp, color = Color.Gray)
                        if (reminder.notes.isNotBlank()) Text(reminder.notes, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { onEdit(reminder) }) { Icon(Icons.Default.Edit, null); Text("Editar") }
                            TextButton(onClick = { onDelete(reminder) }) { Icon(Icons.Default.Delete, null, tint = MotappRed); Text("Eliminar", color = MotappRed) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopsScreen(workshops: List<WorkshopEntity>, onAdd: () -> Unit, onEdit: (WorkshopEntity) -> Unit, onDelete: (WorkshopEntity) -> Unit, onService: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Talleres ingresados", fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Directorio guardado en este dispositivo", fontSize = 12.sp, color = Color.Gray) }
            Button(onClick = onAdd) { Icon(Icons.Default.Add, null); Text("Ingresar") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onService, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Build, null); Spacer(Modifier.width(6.dp)); Text("Registrar servicio / cambio de taller") }
        Spacer(Modifier.height(10.dp))
        if (workshops.isEmpty()) EmptyState("No hay talleres guardados", "Añade el nombre y ciudad de los talleres que utilizas. El directorio comunitario original era remoto.", null, {})
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(workshops, key = { it.id }) { workshop ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(13.dp)) {
                        Text(workshop.name, fontWeight = FontWeight.Bold)
                        Text(workshop.city + if (workshop.address.isNotBlank()) " · ${workshop.address}" else "", color = Color.Gray, fontSize = 12.sp)
                        if (workshop.phone.isNotBlank()) Text("Tel. ${workshop.phone}", fontSize = 12.sp)
                        if (workshop.notes.isNotBlank()) Text(workshop.notes, fontSize = 12.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onEdit(workshop) }) { Text("Editar") }
                            TextButton(onClick = { onDelete(workshop) }) { Text("Eliminar", color = MotappRed) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreScreen(
    motorcycles: List<MotorcycleEntity>, selectedMotorcycleId: Long,
    onSelectMotorcycle: (Long) -> Unit, onAddMoto: () -> Unit, onEditMoto: (MotorcycleEntity) -> Unit, onDeleteMoto: (MotorcycleEntity) -> Unit,
    onHistory: () -> Unit, onReminders: () -> Unit, onMenu: () -> Unit, onExport: () -> Unit, onImport: () -> Unit, onTerms: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("Mi perfil", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Datos de tus motocicletas y configuración local", fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Mis motos", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Button(onClick = onAddMoto) { Icon(Icons.Default.Add, null); Text("Ingresar moto") }
        }
        if (motorcycles.isEmpty()) Text("Todavía no has registrado motocicletas.", color = Color.Gray, fontSize = 12.sp)
        motorcycles.forEach { moto ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${moto.brand} ${moto.reference}", fontWeight = FontWeight.Bold)
                            Text("${moto.year} · ${moto.currentKm} km", color = Color.Gray, fontSize = 11.sp)
                        }
                        if (moto.id == selectedMotorcycleId) Text("ACTIVA", color = MotappGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (moto.id != selectedMotorcycleId) TextButton(onClick = { onSelectMotorcycle(moto.id) }) { Text("Seleccionar") }
                        TextButton(onClick = { onEditMoto(moto) }) { Icon(Icons.Default.Edit, null); Text("Editar") }
                        TextButton(onClick = { onDeleteMoto(moto) }) { Icon(Icons.Default.Delete, null, tint = MotappRed); Text("Eliminar", color = MotappRed) }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        MenuAction("Hoja de vida", "Cambios, revisiones y servicios de la motocicleta activa", Icons.Default.History, onHistory)
        MenuAction("Recordatorios", "Fechas de expedición y vencimientos", Icons.Default.Notifications, onReminders)
        MenuAction("Modifica tu menú principal", "Elige qué consumibles aparecen en el panel", Icons.Default.Tune, onMenu)
        Divider(Modifier.padding(vertical = 8.dp))
        Text("Datos y privacidad", fontWeight = FontWeight.Bold)
        MenuAction("Exportar copia de seguridad", "Guarda motos, consumibles, historial, talleres y recordatorios en JSON", Icons.Default.Save, onExport)
        MenuAction("Restaurar copia de seguridad", "Reemplaza los datos de este dispositivo por el contenido del archivo", Icons.Default.History, onImport)
        MenuAction("Privacidad y uso local", "Cómo se almacenan tus datos", Icons.Default.Person, onTerms)
        Spacer(Modifier.height(16.dp))
        Text("Motapp Local 1.0.0", color = Color.Gray, fontSize = 11.sp)
        Text("Reconstrucción local independiente. No conectada a los servidores de Motapp Bikers.", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun ExploreScreen(onOpenWorkshops: () -> Unit, onOpenMoto: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("Explorar", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Contenido disponible sin conexión", color = Color.Gray, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        MenuAction("Mis consumibles", "Consulta los elementos de mantenimiento configurados para tu motocicleta", Icons.Default.Tune, onOpenMoto)
        MenuAction("Mis talleres", "Accede al directorio personal de talleres guardados en este dispositivo", Icons.Default.Build, onOpenWorkshops)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("Contenido comunitario", fontWeight = FontWeight.Bold)
                Text("La sección Explorar original recibía parte de su información desde servicios remotos. En esta versión local no se simulan recomendaciones ni directorios que no estén disponibles en el APK.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun TutorialsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("Tutoriales", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Guía local de uso de Motapp Local", color = Color.Gray, fontSize = 12.sp)
        val topics = listOf(
            "1. Registrar tu motocicleta" to "En Mi perfil pulsa Ingresar moto. Completa marca, referencia, año, tipo, cilindraje y kilometraje actual y promedio semanal.",
            "2. Configurar consumibles" to "En Mi moto pulsa Añadir. Elige una sugerencia o escribe el nombre. Ingresa la frecuencia correcta y el último cambio conocido.",
            "3. Registrar cambios y revisiones" to "Abre el consumible y registra la fecha, kilometraje, marca y referencia. Cada operación queda como una línea independiente de la hoja de vida.",
            "4. Configurar alertas" to "Los consumibles con 10 % o menos y los recordatorios dentro de 15 días aparecen en Notificaciones. Permite las notificaciones de Android para recibir avisos periódicos.",
            "5. Respaldar tus datos" to "En Mi perfil exporta una copia JSON. Para recuperar la información, usa Restaurar copia de seguridad; esta acción reemplaza los datos existentes.",
            "6. Frecuencias y cálculos" to "Configura las frecuencias según el manual de tu motocicleta o el fabricante del componente. Los intervalos de la aplicación son locales y no equivalen a una recomendación oficial del fabricante."
        )
        topics.forEach { (title, description) ->
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(14.dp)) { Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(5.dp)); Text(description, color = Color.Gray, fontSize = 12.sp) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
            Column(Modifier.padding(14.dp)) { Text("Videos de Motapp Bikers", fontWeight = FontWeight.Bold); Text("Los videos de tutoriales originales se descargaban desde el servicio remoto y no forman parte de los recursos locales del APK. Por eso no se agregan videos ficticios.", color = Color.Gray, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun MenuAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MotappGreen, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = Color.Gray, fontSize = 11.sp) }
            Text("›", color = Color.Gray, fontSize = 25.sp)
        }
    }
}

@Composable
private fun AlertsScreen(motorcycle: MotorcycleEntity?, consumables: List<ConsumableEntity>, reminders: List<ReminderEntity>, onOpenConsumable: (ConsumableEntity) -> Unit, onOpenReminder: (ReminderEntity) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("Notificaciones", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Alertas locales de mantenimiento y vencimientos", color = Color.Gray, fontSize = 12.sp)
        val expiring = consumables.filter { item -> item.frequencyKm > 0 && progressPercent(item, motorcycle?.currentKm ?: 0L) <= 10.0 }
        val due = reminders.filter { it.active && (daysUntil(it.dueDate) ?: Long.MAX_VALUE) <= 15 }
        if (expiring.isEmpty() && due.isEmpty()) EmptyState("No tienes alertas pendientes", "Las alertas aparecen cuando un consumible llega al 10 % o menos, o un recordatorio vence dentro de 15 días.", null, {})
        expiring.forEach { item -> Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpenConsumable(item) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(13.dp)) { Text("Mantenimiento pendiente", color = MotappRed, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(item.name, fontWeight = FontWeight.Bold); Text("Toca para revisar el consumible", fontSize = 12.sp, color = Color.Gray) }
        } }
        due.forEach { item -> Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpenReminder(item) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(13.dp)) { Text("Recordatorio próximo o vencido", color = MotappRed, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(item.title, fontWeight = FontWeight.Bold); Text("Vencimiento: ${item.dueDate}", fontSize = 12.sp, color = Color.Gray) }
        } }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String, action: String?, onAction: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(5.dp)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.TwoWheeler, null, tint = MotappGreen, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 7.dp))
            if (action != null) Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun MotorcycleEditorDialog(item: MotorcycleEntity?, onDismiss: () -> Unit, onSave: (MotorcycleEntity) -> Unit, onDelete: (MotorcycleEntity) -> Unit) {
    var brand by remember(item?.id) { mutableStateOf(item?.brand ?: "") }
    var reference by remember(item?.id) { mutableStateOf(item?.reference ?: "") }
    var year by remember(item?.id) { mutableStateOf(item?.year?.takeIf { it > 0 }?.toString() ?: LocalDate.now().year.toString()) }
    var type by remember(item?.id) { mutableStateOf(item?.type ?: "Street") }
    var displacement by remember(item?.id) { mutableStateOf(item?.displacement ?: "") }
    var currentKm by remember(item?.id) { mutableStateOf(item?.currentKm?.toString() ?: "0") }
    var averageKm by remember(item?.id) { mutableStateOf(item?.weeklyAverageKm?.toString() ?: "0") }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Selecciona los datos de tu moto" else "Editar motocicleta") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FormField("Marca", brand, { brand = it })
                FormField("Referencia / modelo", reference, { reference = it })
                FormField("Año", year, { year = it }, KeyboardType.Number)
                FormField("Tipo (Street, Scooter, Enduro...)", type, { type = it })
                FormField("Cilindraje", displacement, { displacement = it }, KeyboardType.Text)
                FormField("Kilometraje actual", currentKm, { currentKm = it }, KeyboardType.Number)
                FormField("Kilometraje promedio por semana", averageKm, { averageKm = it }, KeyboardType.Number)
                Text("El catálogo remoto de marcas/modelos no está disponible sin conexión. Estos datos se pueden escribir manualmente.", fontSize = 11.sp, color = Color.Gray)
            }
        },
        confirmButton = { TextButton(onClick = {
            val ref = reference.trim(); val y = year.toIntOrNull(); val km = currentKm.toLongOrNull(); val avg = averageKm.toLongOrNull()
            if (ref.isNotBlank() && y != null && km != null && avg != null && km >= 0 && avg >= 0) onSave(MotorcycleEntity(item?.id ?: 0L, brand.trim(), ref, y, type.trim(), displacement.trim(), km, avg, item?.createdAt ?: System.currentTimeMillis()))
        }) { Text("Guardar") } },
        dismissButton = { Row {
            if (item != null) TextButton(onClick = { confirmDelete = true }) { Text("Eliminar", color = MotappRed) }
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        } }
    )
    if (confirmDelete && item != null) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Eliminar motocicleta") }, text = { Text("Se eliminarán también sus consumibles, registros y recordatorios.") }, confirmButton = { TextButton(onClick = { onDelete(item); confirmDelete = false }) { Text("Eliminar", color = MotappRed) } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } })
}

@Composable
private fun MileageEditorDialog(item: MotorcycleEntity, onDismiss: () -> Unit, onSave: (Long, Long) -> Unit) {
    var km by remember(item.id) { mutableStateOf(item.currentKm.toString()) }
    var average by remember(item.id) { mutableStateOf(item.weeklyAverageKm.toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Actualizar kilometraje") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField("Kilometraje actual (km)", km, { km = it }, KeyboardType.Number)
            FormField("Kilometraje promedio por semana (km)", average, { average = it }, KeyboardType.Number)
        }
    }, confirmButton = { TextButton(onClick = { val k = km.toLongOrNull(); val a = average.toLongOrNull(); if (k != null && a != null && k >= 0 && a >= 0) onSave(k, a) }) { Text("Actualizar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun ConsumableEditorDialog(item: ConsumableEntity?, motorcycle: MotorcycleEntity, onDismiss: () -> Unit, onSave: (ConsumableEntity, String?) -> Unit, onDelete: (ConsumableEntity) -> Unit) {
    var name by remember(item?.id) { mutableStateOf(item?.name ?: "") }
    var type by remember(item?.id) { mutableStateOf(item?.type ?: "Consumible") }
    var category by remember(item?.id) { mutableStateOf(item?.category ?: "Mantenimiento") }
    var frequency by remember(item?.id) { mutableStateOf(item?.frequencyKm?.toString() ?: "0") }
    var lastKm by remember(item?.id) { mutableStateOf(item?.lastChangeKm?.takeIf { item != null }?.toString() ?: motorcycle.currentKm.toString()) }
    var lastDate by remember(item?.id) { mutableStateOf(item?.lastChangeDate?.ifBlank { LocalDate.now().toString() } ?: LocalDate.now().toString()) }
    var brand by remember(item?.id) { mutableStateOf(item?.brand ?: "") }
    var reference by remember(item?.id) { mutableStateOf(item?.reference ?: "") }
    var plusKm by remember(item?.id) { mutableStateOf("") }
    var minusKm by remember(item?.id) { mutableStateOf("") }
    var primary by remember(item?.id) { mutableStateOf(item?.isPrimary ?: false) }
    var notes by remember(item?.id) { mutableStateOf(item?.notes ?: "") }
    var showCatalog by remember { mutableStateOf(item == null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val parsedFrequency = frequency.toLongOrNull()
    val freqLong = parsedFrequency ?: 0L
    val parsedLastKm = lastKm.toLongOrNull()
    val currentLastKm = parsedLastKm ?: motorcycle.currentKm
    val adjustmentInputsValid = (plusKm.isBlank() || plusKm.toLongOrNull() != null) && (minusKm.isBlank() || minusKm.toLongOrNull() != null)
    val adjustment = (item?.adjustmentKm ?: 0L) + (plusKm.toLongOrNull() ?: 0L) - (minusKm.toLongOrNull() ?: 0L)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Añadir consumible" else item.name) },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (showCatalog) {
                    Text("Sugerencias de catálogo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        starterCatalog.forEach { (suggestion, suggestedType) ->
                            TextButton(onClick = { name = suggestion; type = suggestedType; showCatalog = false }) { Text("+ $suggestion", color = MotappDark, fontSize = 12.sp) }
                        }
                    }
                    Divider()
                }
                FormField("Nombre del consumible", name, { name = it })
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    FilterChip(selected = type == "Consumible", onClick = { type = "Consumible" }, label = { Text("Consumible") })
                    FilterChip(selected = type == "Revisión", onClick = { type = "Revisión" }, label = { Text("Revisión") })
                }
                FormField("Categoría", category, { category = it })
                FormField("Frecuencia de cambio (km)", frequency, { frequency = it }, KeyboardType.Number)
                FormField("Kilometraje de último cambio", lastKm, { lastKm = it }, KeyboardType.Number)
                FormField("Fecha de último cambio (AAAA-MM-DD)", lastDate, { lastDate = it })
                FormField("Marca", brand, { brand = it })
                FormField("Referencia", reference, { reference = it })
                FormField("Adicionar kilómetros", plusKm, { plusKm = it }, KeyboardType.Number)
                FormField("Restar kilómetros", minusKm, { minusKm = it }, KeyboardType.Number)
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = primary, onCheckedChange = { primary = it }); Text("Mostrar como principal en Mi moto") }
                FormField("Notas", notes, { notes = it }, singleLine = false)
                if (freqLong <= 0) Text("Frecuencia sin configurar. No se calculará el porcentaje hasta ingresar un intervalo válido.", color = MotappRed, fontSize = 11.sp)
                Text("La frecuencia y su fórmula local son configurables; el valor predeterminado del servidor original no está incluido en el APK.", color = Color.Gray, fontSize = 10.sp)
            }
        },
        confirmButton = { Column(horizontalAlignment = Alignment.End) {
            TextButton(onClick = {
                if (name.isNotBlank() && parsedFrequency != null && freqLong >= 0 && parsedLastKm != null && currentLastKm >= 0 && validDate(lastDate) && adjustmentInputsValid && adjustment >= -freqLong) {
                    val newItem = ConsumableEntity(item?.id ?: 0L, motorcycle.id, name.trim(), category.trim(), type, freqLong, item?.standardFrequencyKm ?: freqLong, adjustment, currentLastKm, lastDate.trim(), brand.trim(), reference.trim(), primary, notes.trim())
                    onSave(newItem, null)
                }
            }) { Text("Guardar datos") }
            TextButton(onClick = {
                if (name.isNotBlank() && parsedFrequency != null && freqLong >= 0 && parsedLastKm != null && currentLastKm >= 0 && validDate(lastDate) && adjustmentInputsValid) {
                    val newItem = ConsumableEntity(item?.id ?: 0L, motorcycle.id, name.trim(), category.trim(), type, freqLong, item?.standardFrequencyKm ?: freqLong, 0L, currentLastKm, lastDate.trim(), brand.trim(), reference.trim(), primary, notes.trim())
                    onSave(newItem, "Cambio")
                }
            }) { Text("Registrar cambio") }
            if (type == "Revisión") TextButton(onClick = {
                if (name.isNotBlank() && parsedFrequency != null && freqLong >= 0 && parsedLastKm != null && currentLastKm >= 0 && validDate(lastDate) && adjustmentInputsValid) {
                    val newItem = ConsumableEntity(item?.id ?: 0L, motorcycle.id, name.trim(), category.trim(), type, freqLong, item?.standardFrequencyKm ?: freqLong, 0L, currentLastKm, lastDate.trim(), brand.trim(), reference.trim(), primary, notes.trim())
                    onSave(newItem, "Revisión")
                }
            }) { Text("Registrar revisión", color = MotappPurple) }
            if (item != null) TextButton(onClick = { onSave(item.copy(frequencyKm = item.standardFrequencyKm, adjustmentKm = 0L), null) }) { Text("Restaurar frecuencia") }
        } },
        dismissButton = { Row {
            if (item != null) TextButton(onClick = { confirmDelete = true }) { Text("Eliminar", color = MotappRed) }
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        } }
    )
    if (confirmDelete && item != null) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Eliminar consumible") }, text = { Text("Se conservarán los eventos históricos, pero dejarán de estar asociados al consumible.") }, confirmButton = { TextButton(onClick = { onDelete(item); confirmDelete = false }) { Text("Eliminar", color = MotappRed) } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } })
}

@Composable
private fun ReminderEditorDialog(item: ReminderEntity?, motorcycle: MotorcycleEntity, onDismiss: () -> Unit, onSave: (ReminderEntity) -> Unit) {
    var title by remember(item?.id) { mutableStateOf(item?.title ?: "") }
    var issue by remember(item?.id) { mutableStateOf(item?.issueDate ?: LocalDate.now().toString()) }
    var due by remember(item?.id) { mutableStateOf(item?.dueDate ?: LocalDate.now().plusMonths(1).toString()) }
    var notes by remember(item?.id) { mutableStateOf(item?.notes ?: "") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (item == null) "Nuevo recordatorio" else "Editar recordatorio") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FormField("Nombre del recordatorio", title, { title = it })
            FormField("Fecha de expedición (AAAA-MM-DD)", issue, { issue = it })
            FormField("Fecha de vencimiento (AAAA-MM-DD)", due, { due = it })
            FormField("Notas", notes, { notes = it }, singleLine = false)
        }
    }, confirmButton = { TextButton(onClick = { if (title.isNotBlank() && validDate(issue) && validDate(due)) onSave(ReminderEntity(item?.id ?: 0L, motorcycle.id, title.trim(), issue.trim(), due.trim(), notes.trim(), true)) }) { Text("Guardar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun WorkshopEditorDialog(item: WorkshopEntity?, onDismiss: () -> Unit, onSave: (WorkshopEntity) -> Unit) {
    var name by remember(item?.id) { mutableStateOf(item?.name ?: "") }
    var city by remember(item?.id) { mutableStateOf(item?.city ?: "") }
    var phone by remember(item?.id) { mutableStateOf(item?.phone ?: "") }
    var address by remember(item?.id) { mutableStateOf(item?.address ?: "") }
    var notes by remember(item?.id) { mutableStateOf(item?.notes ?: "") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (item == null) "Ingresar taller" else "Editar taller") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FormField("Nombre del taller", name, { name = it })
            FormField("Ciudad", city, { city = it })
            FormField("Teléfono", phone, { phone = it }, KeyboardType.Phone)
            FormField("Dirección", address, { address = it })
            FormField("Notas", notes, { notes = it }, singleLine = false)
        }
    }, confirmButton = { TextButton(onClick = { if (name.isNotBlank() && city.isNotBlank()) onSave(WorkshopEntity(item?.id ?: 0L, name.trim(), city.trim(), phone.trim(), address.trim(), notes.trim())) }) { Text("Añadir") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun ServiceEditorDialog(motorcycle: MotorcycleEntity, workshops: List<WorkshopEntity>, onDismiss: () -> Unit, onSave: (HistoryEventEntity) -> Unit) {
    var description by remember { mutableStateOf("Servicio de mantenimiento") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var km by remember { mutableStateOf(motorcycle.currentKm.toString()) }
    var workshopId by remember { mutableLongStateOf(workshops.firstOrNull()?.id ?: -1L) }
    var notes by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val workshop = workshops.firstOrNull { it.id == workshopId }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Registrar servicio") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FormField("Descripción del servicio", description, { description = it })
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(workshop?.name ?: "Seleccionar taller") }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) { workshops.forEach { DropdownMenuItem(text = { Text(it.name) }, onClick = { workshopId = it.id; expanded = false }) } }
            }
            FormField("Fecha (AAAA-MM-DD)", date, { date = it })
            FormField("Kilometraje", km, { km = it }, KeyboardType.Number)
            FormField("Costo", cost, { cost = it }, KeyboardType.Decimal)
            FormField("Notas", notes, { notes = it }, singleLine = false)
        }
    }, confirmButton = { TextButton(onClick = {
        val odometer = km.toLongOrNull()
        if (description.isNotBlank() && validDate(date) && odometer != null && odometer >= 0) onSave(HistoryEventEntity(motorcycleId = motorcycle.id, eventType = "Servicio de taller", name = description.trim(), date = date.trim(), odometerKm = odometer, workshopName = workshop?.let { "${it.name} · ${it.city}" } ?: "", notes = notes.trim(), cost = cost.toDoubleOrNull() ?: 0.0))
    }) { Text("Registrar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun MainMenuEditorDialog(items: List<ConsumableEntity>, onDismiss: () -> Unit, onSave: (List<ConsumableEntity>) -> Unit) {
    val selected = remember(items) { mutableStateMapOf<Long, Boolean>().apply { items.forEach { put(it.id, it.isPrimary) } } }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Modifica tu menú principal") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
            Text("Selecciona los consumibles que quieres mostrar en Mi moto. Si no seleccionas ninguno, se mostrarán todos.", fontSize = 12.sp, color = Color.Gray)
            items.forEach { item -> Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = selected[item.id] ?: false, onCheckedChange = { selected[item.id] = it }); Text(item.name, Modifier.weight(1f)) } }
        }
    }, confirmButton = { TextButton(onClick = { onSave(items.map { it.copy(isPrimary = selected[it.id] ?: false) }) }) { Text("Guardar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun FormField(label: String, value: String, onChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text, singleLine: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label, fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(), singleLine = singleLine, keyboardOptions = KeyboardOptions(keyboardType = keyboardType), textStyle = LocalTextStyle.current.copy(fontSize = 14.sp))
}

private fun progressPercent(item: ConsumableEntity, currentKm: Long): Double {
    if (item.frequencyKm <= 0) return 100.0
    val remaining = item.frequencyKm + item.adjustmentKm - (currentKm - item.lastChangeKm)
    return (remaining.toDouble() / item.frequencyKm.toDouble() * 100.0).coerceIn(0.0, 100.0)
}

private fun countAlerts(motorcycle: MotorcycleEntity?, items: List<ConsumableEntity>, reminders: List<ReminderEntity>): Int {
    val consumables = if (motorcycle == null) 0 else items.count { it.frequencyKm > 0 && progressPercent(it, motorcycle.currentKm) <= 10.0 }
    val due = reminders.count { it.active && (daysUntil(it.dueDate) ?: Long.MAX_VALUE) <= 15 }
    return consumables + due
}

private fun validDate(value: String): Boolean = runCatching { LocalDate.parse(value.trim()); true }.getOrDefault(false)
private fun daysUntil(value: String): Long? = runCatching { ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(value)) }.getOrNull()
