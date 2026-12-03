package com.albrimon.app.presentation.scrap.plan

import com.albrimon.app.data.remote.dto.project.PieceDto
import com.albrimon.app.data.remote.dto.project.ProjectDto
import com.albrimon.app.domain.model.cut.CutPlan
import com.albrimon.app.domain.model.scrap.Scrap
import com.albrimon.app.domain.model.scrap.ScrapUsage

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Proyecto elegido, piezas, retazos, plan calculado y estado de la operación.
 */
data class CutPlanUiState(
    val projects: List<ProjectDto> = emptyList(),
    val loadingProjects: Boolean = true,
    val selected: ProjectDto? = null,
    val pieces: List<PieceDto> = emptyList(),
    val loadingPieces: Boolean = false,
    /** Solo retazos disponibles (los usados ya no entran al cálculo). */
    val scraps: List<Scrap> = emptyList(),
    val plan: CutPlan? = null,
    val calculating: Boolean = false,
    val applying: Boolean = false,
    val history: List<ScrapUsage> = emptyList(),
    val error: String? = null,
    val success: String? = null
)
