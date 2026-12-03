package com.albrimon.app.domain.model.project

/**
 * **Qué es:** Modelo de dominio.
 * **Función principal:** Estados posibles de un proyecto (pendiente, en proceso, entregado, terminado, cancelado).
 *
 * Mismos valores que el enum ProjectStatus del backend.
 */
enum class ProjectStatus(val label: String) {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    ENTREGADO("Entregado"),
    TERMINADO("Terminado"),
    CANCELADO("Cancelado");

    companion object {
        fun fromApi(value: String?): ProjectStatus =
            entries.firstOrNull { it.name == value } ?: PENDIENTE
    }
}
