package com.motocare.app.ui

import com.motocare.app.R
import com.motocare.app.data.Moto

/** Íconos propios de cada componente (se eligen por el nombre del consumible). */
object Iconos {
    fun recurso(nombre: String): Int? = when (nombre) {
        "Aceite de motor" -> R.drawable.ic_c_aceite
        "Filtro de aceite" -> R.drawable.ic_c_filtro_aceite
        "Filtro de aire" -> R.drawable.ic_c_filtro_aire
        "Bujía" -> R.drawable.ic_c_bujia
        "Pastillas delanteras", "Pastillas de freno delanteras" -> R.drawable.ic_c_pastillas_del
        "Pastillas traseras", "Pastillas o bandas traseras" -> R.drawable.ic_c_pastillas_tras
        "Plato" -> R.drawable.ic_c_plato
        "Piñón" -> R.drawable.ic_c_pinon
        "Cadena", "Kit de arrastre" -> R.drawable.ic_c_cadena
        "Tensión de cadena" -> R.drawable.ic_c_tension
        "Lubricación de cadena" -> R.drawable.ic_c_lubricacion
        "Llanta delantera" -> R.drawable.ic_c_llanta_del
        "Llanta trasera" -> R.drawable.ic_c_llanta_tras
        "Líquido de freno delantero", "Líquido de frenos" -> R.drawable.ic_c_freno_del
        "Líquido de freno trasero" -> R.drawable.ic_c_freno_tras
        "Refrigerante" -> R.drawable.ic_c_refrigerante
        "Batería" -> R.drawable.ic_c_bateria
        "Aceite de suspensión" -> R.drawable.ic_c_suspension
        "Calibración de válvulas" -> R.drawable.ic_c_valvulas
        "Revisión general" -> R.drawable.ic_c_revision
        else -> null
    }
}

/**
 * Siluetas de moto por tipo. No son el dibujo exacto de cada modelo: cada modelo del catálogo
 * se asigna a su tipo, y el tipo se puede cambiar al registrar o editar la moto.
 */
object Siluetas {
    val tipos = listOf("CALLE", "DEPORTIVA", "SCOOTER", "DOBLE_PROPOSITO", "CUSTOM", "AVENTURA")

    fun nombre(tipo: String): String = when (tipo) {
        "CALLE" -> "Urbana / naked"
        "DEPORTIVA" -> "Deportiva"
        "SCOOTER" -> "Scooter / automática"
        "DOBLE_PROPOSITO" -> "Doble propósito"
        "CUSTOM" -> "Custom / clásica"
        else -> "Aventura / touring"
    }

    fun recurso(tipo: String?): Int = when (tipo) {
        "DEPORTIVA" -> R.drawable.sil_deportiva
        "SCOOTER" -> R.drawable.sil_scooter
        "DOBLE_PROPOSITO" -> R.drawable.sil_doble_proposito
        "CUSTOM" -> R.drawable.sil_custom
        "AVENTURA" -> R.drawable.sil_aventura
        else -> R.drawable.sil_calle
    }

    private val deportivas = setOf(
        "R15", "YZF-R3", "GSX-R150", "RC 200", "RC 390", "Apache RR 310", "CBR 500R",
        "Ninja 400", "Ninja 650", "Ninja ZX-6R", "S 1000 RR", "Panigale V2", "Hayabusa"
    )
    private val scooters = setOf(
        "NMAX", "XMAX 300", "PCX 160", "Navi", "Biz 125", "Address 110", "Access 125", "Burgman Street 125",
        "NTORQ 125", "Agility City 125", "Like 150", "Downtown 350", "AK 550", "Primavera 150", "Sprint 150", "GTS 300"
    )
    private val dobles = setOf(
        "XTZ 125", "XTZ 150", "XTZ 250", "XR 150L", "XR 190L", "XR 250 Tornado", "TTR 200", "Xpulse 200",
        "Scram 411", "Scrambler 400 X", "Scrambler"
    )
    private val aventuras = setOf(
        "Tenere 700", "DL 250", "V-Strom 250", "V-Strom 650", "250 Adventure", "390 Adventure", "790 Adventure",
        "Africa Twin", "Tiger 900", "Versys 650", "F 850 GS", "R 1250 GS", "G 310 GS", "TRK 502", "Himalayan",
        "Pan America", "Multistrada"
    )
    private val customs = setOf(
        "Classic 350", "Meteor 350", "Bullet 350", "Hunter 350", "Interceptor 650", "Continental GT 650",
        "Vulcan S", "Iron 883", "Street 750", "Fat Boy", "Bonneville T120", "Speed Twin"
    )

    /** Tipo sugerido para un modelo del catálogo (si no se conoce, urbana). */
    fun tipoDe(modelo: String): String = when (modelo) {
        in deportivas -> "DEPORTIVA"
        in scooters -> "SCOOTER"
        in dobles -> "DOBLE_PROPOSITO"
        in aventuras -> "AVENTURA"
        in customs -> "CUSTOM"
        else -> "CALLE"
    }

    /** Tipo de una moto ya guardada; las motos anteriores a esta versión no lo tienen y se deduce del modelo. */
    fun tipoMoto(m: Moto): String = m.tipo ?: tipoDe(m.modelo)
}
