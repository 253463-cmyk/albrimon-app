package com.albrimon.app.data.remote.dto.scrap

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Registro del historial de uso de un retazo que devuelve la API.
 */
data class UsageDto(
    val id: Long,
    val projectId: Long,
    val scrapId: Long,
    val scrapName: String,
    val usedAreaMm2: Long,
    val leftoverWmm: Int,
    val leftoverHmm: Int,
    val createdAt: String? = null
)
