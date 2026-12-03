package com.albrimon.app.domain.model.cost

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Un material del presupuesto: cantidad y precio por unidad.
 */
data class MaterialLine(val quantity: Double, val unitPrice: Double) {
    val subtotal: Double get() = quantity * unitPrice
}
