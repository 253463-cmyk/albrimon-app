package com.albrimon.app.domain.model.cut

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Pieza que se quiere cortar, con sus medidas en milímetros y si puede girarse.
 */
data class Piece(val id: Long, val name: String, val w: Int, val h: Int, val canRotate: Boolean)
