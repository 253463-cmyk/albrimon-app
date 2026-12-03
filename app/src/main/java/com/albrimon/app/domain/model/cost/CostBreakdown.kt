package com.albrimon.app.domain.model.cost

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Desglose del costo calculado: materiales, mano de obra, imprevistos, IVA y total.
 */
data class CostBreakdown(
    val materials: Double,
    val labor: Double,
    val base: Double,
    val contingency: Double,
    val tax: Double,
    val total: Double
)
