package com.albrimon.app.presentation.project.detail

import com.albrimon.app.domain.model.project.PatternPiece
import com.albrimon.app.domain.model.project.Project
import java.io.File

/**
 * **Qué es:** Estado de UI (UiState).
 * **Función principal:** Proyecto, piezas, PDF generado, mensajes y estado de la operación.
 */
data class ProjectDetailUiState(
    val isLoading: Boolean = true,
    val project: Project? = null,
    val pieces: List<PatternPiece> = emptyList(),
    val isBusy: Boolean = false,
    val error: String? = null,
    /** Mensaje corto tras una acción ("Estado actualizado"). */
    val message: String? = null,
    /** PDF recién generado: la pantalla lo comparte y luego llama a onPdfShared(). */
    val pdfFile: File? = null
)
