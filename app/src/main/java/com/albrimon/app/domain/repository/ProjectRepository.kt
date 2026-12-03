package com.albrimon.app.domain.repository

import com.albrimon.app.data.remote.ApiResult
import com.albrimon.app.data.remote.dto.project.PieceRequest
import com.albrimon.app.domain.model.project.PatternPiece
import com.albrimon.app.domain.model.project.Project
import com.albrimon.app.domain.model.project.ProjectStatus

/**
 * **Qué es:** Contrato (interfaz) de repositorio.
 * **Función principal:** Define cómo se consultan, crean y actualizan los proyectos y sus piezas de patronaje.
 */
interface ProjectRepository {
    suspend fun projects(): ApiResult<List<Project>>

    suspend fun projectsByClient(clientId: Long): ApiResult<List<Project>>

    suspend fun project(id: Long): ApiResult<Project>

    suspend fun create(name: String, clientId: Long, dueDate: String?, notes: String?): ApiResult<Project>

    suspend fun updateStatus(project: Project, status: ProjectStatus): ApiResult<Project>

    suspend fun pieces(projectId: Long): ApiResult<List<PatternPiece>>

    suspend fun addPiece(projectId: Long, request: PieceRequest): ApiResult<PatternPiece>

    suspend fun deletePiece(projectId: Long, pieceId: Long): ApiResult<Unit>
}
