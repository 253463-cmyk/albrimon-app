package com.albrimon.app.data.remote.dto.project

import com.albrimon.app.core.util.formatDueDate
import com.albrimon.app.domain.model.project.Project
import com.albrimon.app.domain.model.project.ProjectStatus

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte ProjectDto al modelo de dominio Project, con la fecha de entrega ya formateada.
 */
fun ProjectDto.toDomain() = Project(
    id = id,
    clientId = clientId,
    name = name,
    clientName = clientName.orEmpty(),
    status = ProjectStatus.fromApi(status),
    date = formatDueDate(dueDate),
    dueDate = dueDate,
    notes = notes
)
