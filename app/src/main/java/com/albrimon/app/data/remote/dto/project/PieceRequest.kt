package com.albrimon.app.data.remote.dto.project

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo para agregar una pieza de patronaje a un proyecto.
 */
data class PieceRequest(
    val name: String,
    val widthMm: Int,
    val heightMm: Int,
    val canRotate: Boolean
)
