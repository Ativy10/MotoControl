package com.motocare.app.data

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Las fechas se guardan como milisegundos de la medianoche UTC del día elegido. */
object Fechas {
    private val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun hoy(): Long = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun fecha(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()

    fun texto(ms: Long?): String = if (ms == null) "Sin fecha" else fecha(ms).format(formato)

    fun diasHasta(ms: Long): Long = ChronoUnit.DAYS.between(LocalDate.now(), fecha(ms))
}

object Textos {
    fun km(n: Int): String = NumberFormat.getIntegerInstance(Locale("es", "CO")).format(n) + " km"

    fun recordatorio(tipo: String): String = when (tipo) {
        "SOAT" -> "SOAT"
        "SEGURO" -> "Seguro"
        "TECNOMECANICA" -> "Tecnomecánica"
        else -> tipo
    }

    fun cilindraje(c: String): String = when (c) {
        "BAJO" -> "Bajo (hasta 200 cc)"
        "MEDIO" -> "Medio (201 a 500 cc)"
        else -> "Alto (más de 500 cc)"
    }
}
