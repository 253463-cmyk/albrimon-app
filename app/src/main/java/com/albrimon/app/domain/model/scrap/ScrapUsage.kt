package com.albrimon.app.domain.model.scrap

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Registro del historial de un retazo usado en un proyecto.
 */
data class ScrapUsage(
    val id: Long,
    val projectId: Long,
    val scrapId: Long,
    val scrapName: String,
    val usedAreaMm2: Long,
    val leftoverWmm: Int,
    val leftoverHmm: Int,
    val createdAt: String?
)
