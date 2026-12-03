package com.albrimon.app.domain.model.cut

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Resultado del plan de corte: piezas colocadas, piezas que no caben y uso de cada retazo.
 */
data class CutPlan(
    val placements: List<Placement>,
    val unplaced: List<Piece>,
    val uses: List<ScrapUse>
) {
    val isComplete: Boolean get() = unplaced.isEmpty() && placements.isNotEmpty()
}
