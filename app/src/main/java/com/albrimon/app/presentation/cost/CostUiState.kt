package com.albrimon.app.presentation.cost

import com.albrimon.app.domain.cost.CostCalculator
import com.albrimon.app.domain.model.cost.CostBreakdown

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Materiales y porcentajes escritos por el usuario; el desglose se calcula a partir de ellos.
 */
data class CostUiState(
    val materials: List<MaterialInput> = listOf(MaterialInput(id = 1)),
    val labor: String = "",
    val contingencyPct: String = "5",
    val taxPct: String = "16"
) {
    /** El resumen se recalcula a partir de los campos; no se guarda por separado. */
    val breakdown: CostBreakdown
        get() = CostCalculator.calculate(
            materials = materials.map { it.toLine() },
            labor = CostCalculator.parse(labor),
            contingencyPct = CostCalculator.parse(contingencyPct),
            taxPct = CostCalculator.parse(taxPct)
        )
}
