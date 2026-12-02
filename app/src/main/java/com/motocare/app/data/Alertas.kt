package com.motocare.app.data

data class Alerta(
    val key: String,       // identifica el estado de la alerta para no notificar dos veces lo mismo
    val titulo: String,
    val detalle: String,
    val critica: Boolean
)

object Alertas {
    fun calcular(motos: List<Moto>, consumibles: List<Consumible>, recordatorios: List<Recordatorio>): List<Alerta> {
        val porMoto = consumibles.groupBy { it.motoId }
        val recsPorMoto = recordatorios.groupBy { it.motoId }
        val salida = mutableListOf<Alerta>()

        for (m in motos) {
            val nombreMoto = "${m.marca} ${m.modelo}"

            for (c in porMoto[m.id].orEmpty()) {
                val p = Calc.porcentaje(c, m.kmActual)
                if (p <= 10) {
                    val r = Calc.restantes(c, m.kmActual)
                    val titulo = (if (c.tipo == "REVISION") "Revisión pendiente: " else "Cambio pendiente: ") + c.nombre
                    val detalle = if (r > 0) "Restan ${Textos.km(r)} · $nombreMoto"
                    else "Ya superó el kilometraje programado · $nombreMoto"
                    salida += Alerta("c:${c.id}:${c.kmUltimoCambio}", titulo, detalle, true)
                }
            }

            for (r in recsPorMoto[m.id].orEmpty()) {
                val vigencia = r.vigencia ?: continue
                val dias = Fechas.diasHasta(vigencia)
                if (dias <= 30) {
                    val nombre = Textos.recordatorio(r.tipo)
                    val titulo = if (dias < 0) "$nombre vencido" else "$nombre vence pronto"
                    val detalle = when {
                        dias < 0 -> "Venció hace ${-dias} días · $nombreMoto"
                        dias == 0L -> "Vence hoy · $nombreMoto"
                        else -> "Vence en $dias días · $nombreMoto"
                    }
                    val tramo = if (dias < 0) "x" else if (dias <= 7) "7" else "30"
                    salida += Alerta("r:${r.id}:$vigencia:$tramo", titulo, detalle, dias <= 7)
                }
            }
        }
        return salida.sortedByDescending { it.critica }
    }
}
