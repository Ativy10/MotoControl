package com.motapp.local

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.motapp.local.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = MotappDatabase.get(this).dao()
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF1565C0), secondary = Color(0xFFFF8F00))) {
            val vm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(dao))
            DashboardScreen(vm)
        } }
    }
}

class DashboardViewModel(private val dao: MotappDao) : ViewModel() {
    val motorcycles = dao.observeMotorcycles().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val selected = dao.observeSelectedMotorcycle().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val consumables = selected.flatMapLatest { bike -> if (bike == null) flowOf(emptyList()) else dao.observeConsumables(bike.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addMotorcycle(brand: String, reference: String, year: Int?, km: Int) = viewModelScope.launch {
        dao.clearSelectedMotorcycle()
        dao.insertMotorcycle(MotorcycleEntity(brand = brand.trim(), reference = reference.trim(), year = year, currentKm = km, weeklyKm = 0))
    }
    fun select(id: Long) = viewModelScope.launch { dao.clearSelectedMotorcycle(); dao.selectMotorcycle(id) }
    fun updateKm(id: Long, km: Int) = viewModelScope.launch { dao.updateCurrentKm(id, km) }

    class Factory(private val dao: MotappDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(dao) as T
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(vm: DashboardViewModel) {
    val bikes by vm.motorcycles.collectAsState()
    val selected by vm.selected.collectAsState()
    val consumables by vm.consumables.collectAsState()
    var addDialog by remember { mutableStateOf(false) }
    var kmDialog by remember { mutableStateOf(false) }
    var kmText by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Motapp", fontWeight = FontWeight.Bold) }, actions = { Text("LOCAL", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 16.dp), fontWeight = FontWeight.Bold) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            if (selected == null) {
                item {
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("MI MOTOCICLETA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Comienza registrando tu motocicleta. Tus datos se guardarán en este dispositivo.", style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = { addDialog = true }) { Text("Agregar motocicleta") }
                        }
                    }
                }
            } else {
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF172B4D)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${selected!!.brand} ${selected!!.reference}", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            selected!!.year?.let { Text("Modelo $it", color = Color(0xFFD8E1F0)) }
                            Divider(color = Color(0xFF496080))
                            Text("Kilometraje actual", color = Color(0xFFD8E1F0))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${selected!!.currentKm} km", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { kmText = selected!!.currentKm.toString(); kmDialog = true }) { Text("Editar", color = Color.White) }
                            }
                        }
                    }
                }
                if (bikes.size > 1) item {
                    Text("Mis motocicletas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { bikes.forEach { bike -> FilterChip(selected = bike.id == selected!!.id, onClick = { vm.select(bike.id) }, label = { Text(bike.reference) }) } }
                }
                item { Text("Consumibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                if (consumables.isEmpty()) item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F4F7))) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Aún no hay consumibles registrados", fontWeight = FontWeight.SemiBold)
                            Text("El catálogo y sus frecuencias se incorporarán después de completar la extracción y validación del contenido original.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    val principal = consumables.filter { it.isPrincipal }
                    val visible = if (principal.isNotEmpty()) principal else consumables
                    items(visible, key = { it.id }) { c -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(c.name, fontWeight = FontWeight.SemiBold); Text(c.type, style = MaterialTheme.typography.bodySmall) } } }
                }
            }
        }
    }
    if (addDialog) AddMotorcycleDialog(onDismiss = { addDialog = false }, onSave = { b, r, y, km -> vm.addMotorcycle(b, r, y, km); addDialog = false })
    if (kmDialog && selected != null) AlertDialog(onDismissRequest = { kmDialog = false }, title = { Text("Cambiar kilometraje actual") }, text = { OutlinedTextField(value = kmText, onValueChange = { kmText = it.filter(Char::isDigit) }, label = { Text("Nuevo kilometraje") }, suffix = { Text("km") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) }, confirmButton = { TextButton(onClick = { kmText.toIntOrNull()?.let { vm.updateKm(selected!!.id, it) }; kmDialog = false }) { Text("Actualizar") } }, dismissButton = { TextButton(onClick = { kmDialog = false }) { Text("Cancelar") } })
}

@Composable
private fun AddMotorcycleDialog(onDismiss: () -> Unit, onSave: (String, String, Int?, Int) -> Unit) {
    var brand by remember { mutableStateOf("") }; var reference by remember { mutableStateOf("") }; var year by remember { mutableStateOf("") }; var km by remember { mutableStateOf("0") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Agregar motocicleta") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(brand, { brand = it }, label = { Text("Marca") }, singleLine = true)
            OutlinedTextField(reference, { reference = it }, label = { Text("Referencia") }, singleLine = true)
            OutlinedTextField(year, { year = it.filter(Char::isDigit) }, label = { Text("Año (opcional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            OutlinedTextField(km, { km = it.filter(Char::isDigit) }, label = { Text("Kilometraje actual") }, suffix = { Text("km") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        }
    }, confirmButton = { TextButton(enabled = brand.isNotBlank() && reference.isNotBlank() && km.toIntOrNull() != null, onClick = { onSave(brand, reference, year.toIntOrNull(), km.toInt()) }) { Text("Guardar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
