package com.motocare.app.data

import kotlin.math.roundToInt

enum class Estado { ROJO, AMARILLO, VERDE }

/**
 * Cálculo del desgaste de cada consumible, ahora hecho en el teléfono.
 * uso = (km actual - km del último cambio) + ajuste manual
 * restante = frecuencia - uso
 */
object Calc {
    fun uso(c: Consumible, kmActual: Int): Int = maxOf(0, kmActual - c.kmUltimoCambio) + c.kmAjuste

    fun restantes(c: Consumible, kmActual: Int): Int = c.frecuenciaKm - uso(c, kmActual)

    fun porcentaje(c: Consumible, kmActual: Int): Int {
        if (c.frecuenciaKm <= 0) return 0
        val p = restantes(c, kmActual).toFloat() / c.frecuenciaKm * 100f
        return p.coerceIn(0f, 100f).roundToInt()
    }

    fun estado(porcentaje: Int): Estado = when {
        porcentaje < 33 -> Estado.ROJO
        porcentaje < 67 -> Estado.AMARILLO
        else -> Estado.VERDE
    }
}
