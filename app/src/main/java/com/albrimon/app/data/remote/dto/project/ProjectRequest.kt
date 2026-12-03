package com.albrimon.app.data.remote.dto.project

/**
 * **Qué es:** DTO (objeto de transferencia de red).
 * **Función principal:** Cuerpo para crear o actualizar un proyecto.
 */
data class ProjectRequest(
    val name: String,
    val clientId: Long,
    val status: String? = null,
    val dueDate: String? = null,
    val notes: String? = null
)
