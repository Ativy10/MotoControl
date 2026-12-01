package com.motocare.app.data

/**
 * Consumibles que se crean al registrar una moto, con frecuencias de referencia en km
 * según la categoría de cilindraje. Son valores generales: cada usuario puede cambiarlos
 * por moto y por consumible, y lo ideal es contrastarlos con el manual del fabricante.
 */
data class Plantilla(
    val nombre: String,
    val icono: String,
    val tipo: String,
    val bajo: Int,
    val medio: Int,
    val alto: Int,
    val principal: Boolean,
    val soloMedioAlto: Boolean = false
) {
    fun km(categoria: String): Int = when (categoria) {
        "BAJO" -> bajo
        "MEDIO" -> medio
        else -> alto
    }
}

object Plantillas {
    private val lista = listOf(
        Plantilla("Aceite de motor", "🛢", "CAMBIO", 2500, 3000, 5000, true),
        Plantilla("Filtro de aceite", "⚙", "CAMBIO", 5000, 6000, 10000, true),
        Plantilla("Filtro de aire", "💨", "CAMBIO", 6000, 8000, 12000, true),
        Plantilla("Bujía", "⚡", "CAMBIO", 8000, 10000, 16000, true),
        Plantilla("Pastillas delanteras", "🛑", "CAMBIO", 10000, 12000, 15000, true),
        Plantilla("Pastillas traseras", "🛑", "CAMBIO", 12000, 15000, 15000, true),
        Plantilla("Plato", "⚙", "CAMBIO", 30000, 40000, 50000, true),
        Plantilla("Piñón", "⚙", "CAMBIO", 15000, 20000, 25000, true),
        Plantilla("Cadena", "⛓", "CAMBIO", 15000, 20000, 25000, true),
        Plantilla("Tensión de cadena", "🔧", "REVISION", 1000, 1000, 1000, true),
        Plantilla("Lubricación de cadena", "💧", "REVISION", 500, 500, 500, true),
        Plantilla("Llanta delantera", "⭕", "CAMBIO", 15000, 20000, 15000, true),
        Plantilla("Llanta trasera", "⭕", "CAMBIO", 12000, 15000, 12000, true),
        Plantilla("Líquido de freno delantero", "💧", "CAMBIO", 20000, 20000, 20000, true),
        Plantilla("Líquido de freno trasero", "💧", "CAMBIO", 20000, 20000, 20000, true),
        Plantilla("Refrigerante", "❄", "CAMBIO", 20000, 20000, 20000, true, soloMedioAlto = true),
        Plantilla("Aceite de suspensión", "🔩", "CAMBIO", 20000, 20000, 20000, false),
        Plantilla("Batería", "🔋", "CAMBIO", 25000, 25000, 25000, false),
        Plantilla("Calibración de válvulas", "🔍", "REVISION", 10000, 12000, 12000, false),
        Plantilla("Revisión general", "📋", "REVISION", 5000, 5000, 5000, true)
    )

    /** Frecuencia de referencia de un consumible para una categoría; null si el nombre no está en la lista. */
    fun frecuencia(nombre: String, categoria: String): Int? =
        lista.firstOrNull { it.nombre == nombre }?.km(categoria)

    fun crear(motoId: Long, categoria: String, kmActual: Int): List<Consumible> =
        lista
            .filter { !it.soloMedioAlto || categoria != "BAJO" }
            .map { p ->
                val f = p.km(categoria)
                Consumible(
                    motoId = motoId,
                    nombre = p.nombre,
                    icono = p.icono,
                    tipo = p.tipo,
                    frecuenciaKm = f,
                    frecuenciaBaseKm = f,
                    kmUltimoCambio = kmActual,
                    visible = p.principal
                )
            }
}
