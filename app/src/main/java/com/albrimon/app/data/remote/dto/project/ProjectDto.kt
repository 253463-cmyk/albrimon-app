package com.albrimon.app.data.remote.dto.project

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Proyecto (prenda) tal como lo devuelve la API.
 */
data class ProjectDto(
    val id: Long,
    val name: String,
    val clientId: Long,
    val clientName: String? = null,
    val status: String? = null,
    /** Fecha ISO "2026-12-12" (LocalDate en el backend). */
    val dueDate: String? = null,
    val notes: String? = null
)
