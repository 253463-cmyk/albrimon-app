package com.albrimon.app.data.remote.dto.project

import com.albrimon.app.domain.model.project.PatternPiece

/**
 * **Qué es:** Mapper de DTO.
 * **Función principal:** Convierte PieceDto al modelo de dominio PatternPiece.
 */
fun PieceDto.toDomain() = PatternPiece(id, name, widthMm, heightMm, canRotate)
