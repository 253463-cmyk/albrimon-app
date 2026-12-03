package com.albrimon.app.domain.model.project

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Proyecto de confección: una prenda con cliente, estado y fecha de entrega.
 */
data class Project(
    val id: Long,
    val clientId: Long,
    val name: String,
    val clientName: String,
    val status: ProjectStatus,
    /** Fecha de entrega ya formateada para mostrar ("12 de diciembre de 2026"). */
    val date: String,
    /** Fecha de entrega tal como la manda la API ("2026-12-12"), para volver a enviarla. */
    val dueDate: String? = null,
    val notes: String? = null
)
