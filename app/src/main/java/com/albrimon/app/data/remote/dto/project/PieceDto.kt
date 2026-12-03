package com.albrimon.app.data.remote.dto.project

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Pieza de patronaje tal como la devuelve la API.
 */
data class PieceDto(
    val id: Long,
    val name: String,
    val widthMm: Int,
    val heightMm: Int,
    val canRotate: Boolean
)
