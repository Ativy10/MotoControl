package com.motapp.local.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    suspend fun export(context: Context, uri: Uri, dao: MotappDao) {
        val motorcyclesData = dao.allMotorcycles()
        val consumablesData = dao.allConsumables()
        val historyData = dao.allHistory()
        val remindersData = dao.allReminders()
        val workshopsData = dao.allWorkshops()
        val root = JSONObject().put("format", "motapp-local-backup").put("version", 1).put("exportedAt", System.currentTimeMillis())
        root.put("motorcycles", JSONArray().apply { motorcyclesData.forEach { put(JSONObject().apply {
            put("id", it.id); put("brand", it.brand); put("reference", it.reference); put("year", it.year); put("type", it.type)
            put("displacement", it.displacement); put("currentKm", it.currentKm); put("weeklyAverageKm", it.weeklyAverageKm); put("createdAt", it.createdAt)
        }) } })
        root.put("consumables", JSONArray().apply { consumablesData.forEach { put(JSONObject().apply {
            put("id", it.id); put("motorcycleId", it.motorcycleId); put("name", it.name); put("category", it.category); put("type", it.type)
            put("frequencyKm", it.frequencyKm); put("standardFrequencyKm", it.standardFrequencyKm); put("adjustmentKm", it.adjustmentKm)
            put("lastChangeKm", it.lastChangeKm); put("lastChangeDate", it.lastChangeDate); put("brand", it.brand); put("reference", it.reference)
            put("isPrimary", it.isPrimary); put("notes", it.notes)
        }) } })
        root.put("history", JSONArray().apply { historyData.forEach { put(JSONObject().apply {
            put("id", it.id); put("motorcycleId", it.motorcycleId); if (it.consumableId != null) put("consumableId", it.consumableId) else put("consumableId", JSONObject.NULL)
            put("eventType", it.eventType); put("name", it.name); put("date", it.date); put("odometerKm", it.odometerKm); put("brand", it.brand)
            put("reference", it.reference); put("workshopName", it.workshopName); put("notes", it.notes); put("cost", it.cost); put("createdAt", it.createdAt)
        }) } })
        root.put("reminders", JSONArray().apply { remindersData.forEach { put(JSONObject().apply {
            put("id", it.id); put("motorcycleId", it.motorcycleId); put("title", it.title); put("issueDate", it.issueDate); put("dueDate", it.dueDate)
            put("notes", it.notes); put("active", it.active)
        }) } })
        root.put("workshops", JSONArray().apply { workshopsData.forEach { put(JSONObject().apply {
            put("id", it.id); put("name", it.name); put("city", it.city); put("phone", it.phone); put("address", it.address); put("notes", it.notes)
        }) } })
        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(root.toString(2)) }
            ?: error("No se pudo crear el archivo de respaldo")
    }


    suspend fun exportHistory(context: Context, uri: Uri, motorcycle: MotorcycleEntity, events: List<HistoryEventEntity>) {
        fun csv(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""
        val rows = buildString {
            appendLine("Fecha,Tipo,Consumo u operación,Kilometraje,Marca,Referencia,Taller,Notas,Costo")
            events.forEach { event ->
                appendLine(listOf(event.date, event.eventType, event.name, event.odometerKm.toString(), event.brand, event.reference, event.workshopName, event.notes, event.cost.toString()).joinToString(",") { csv(it) })
            }
        }
        val header = "Motocicleta: ${motorcycle.brand} ${motorcycle.reference} (${motorcycle.year})\n"
        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write("\uFEFF$header$rows") }
            ?: error("No se pudo crear el archivo CSV")
    }
    suspend fun import(context: Context, uri: Uri, database: AppDatabase) {
        val dao = database.dao()
        val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            ?: error("No se pudo leer el archivo seleccionado")
        val root = JSONObject(content)
        require(root.optString("format") == "motapp-local-backup") { "El archivo no es una copia de Motapp Local" }
        require(root.optInt("version") == 1) { "Versión de respaldo no compatible" }
        database.withTransaction {
            dao.clearHistory(); dao.clearReminders(); dao.clearConsumables(); dao.clearWorkshops(); dao.clearMotorcycles()
            val motorcycles = root.optJSONArray("motorcycles") ?: JSONArray()
            for (i in 0 until motorcycles.length()) {
                val o = motorcycles.getJSONObject(i)
                dao.insertMotorcycle(MotorcycleEntity(o.getLong("id"), o.optString("brand"), o.optString("reference"), o.optInt("year"), o.optString("type"), o.optString("displacement"), o.optLong("currentKm"), o.optLong("weeklyAverageKm"), o.optLong("createdAt", System.currentTimeMillis())))
            }
            val consumables = root.optJSONArray("consumables") ?: JSONArray()
            for (i in 0 until consumables.length()) {
                val o = consumables.getJSONObject(i)
                dao.insertConsumable(ConsumableEntity(o.getLong("id"), o.getLong("motorcycleId"), o.optString("name"), o.optString("category", "Mantenimiento"), o.optString("type", "Consumible"), o.optLong("frequencyKm"), o.optLong("standardFrequencyKm"), o.optLong("adjustmentKm"), o.optLong("lastChangeKm"), o.optString("lastChangeDate"), o.optString("brand"), o.optString("reference"), o.optBoolean("isPrimary"), o.optString("notes")))
            }
            val history = root.optJSONArray("history") ?: JSONArray()
            for (i in 0 until history.length()) {
                val o = history.getJSONObject(i)
                val consumableId = if (o.isNull("consumableId")) null else o.optLong("consumableId")
                dao.insertHistory(HistoryEventEntity(o.getLong("id"), o.getLong("motorcycleId"), consumableId, o.optString("eventType"), o.optString("name"), o.optString("date"), o.optLong("odometerKm"), o.optString("brand"), o.optString("reference"), o.optString("workshopName"), o.optString("notes"), o.optDouble("cost"), o.optLong("createdAt", System.currentTimeMillis())))
            }
            val reminders = root.optJSONArray("reminders") ?: JSONArray()
            for (i in 0 until reminders.length()) {
                val o = reminders.getJSONObject(i)
                dao.insertReminder(ReminderEntity(o.getLong("id"), o.getLong("motorcycleId"), o.optString("title"), o.optString("issueDate"), o.optString("dueDate"), o.optString("notes"), o.optBoolean("active", true)))
            }
            val workshops = root.optJSONArray("workshops") ?: JSONArray()
            for (i in 0 until workshops.length()) {
                val o = workshops.getJSONObject(i)
                dao.insertWorkshop(WorkshopEntity(o.getLong("id"), o.optString("name"), o.optString("city"), o.optString("phone"), o.optString("address"), o.optString("notes")))
            }
        }
    }
}
