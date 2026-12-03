package com.albrimon.app.domain.model.project

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Pieza de patronaje de un proyecto (nombre, ancho y alto en milímetros).
 */
data class PatternPiece(
    val id: Long,
    val name: String,
    val widthMm: Int,
    val heightMm: Int,
    val canRotate: Boolean
)
