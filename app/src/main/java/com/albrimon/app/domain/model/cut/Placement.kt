package com.albrimon.app.domain.model.cut

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Posición de una pieza dentro de un retazo (coordenadas, tamaño y si se giró).
 */
data class Placement(
    val pieceId: Long,
    val scrapId: Long,
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    val rotated: Boolean
)
