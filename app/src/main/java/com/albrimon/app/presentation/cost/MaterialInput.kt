package com.albrimon.app.presentation.cost

import com.albrimon.app.domain.cost.CostCalculator
import com.albrimon.app.domain.model.cost.MaterialLine

/**
 * **Qué es:** Modelo de dominio de UI.
 * **Función principal:** Renglón de material tal como lo escribe el usuario (texto).
 */
data class MaterialInput(
    val id: Int,
    val name: String = "",
    val unit: String = "",
    val quantity: String = "",
    val unitPrice: String = ""
) {
    fun toLine() = MaterialLine(CostCalculator.parse(quantity), CostCalculator.parse(unitPrice))
    val subtotal: Double get() = toLine().subtotal
}
