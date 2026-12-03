package com.albrimon.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * **Qué es:** Entidad Room.
 * **Función principal:** Tabla local "scrap_usage": historial de uso de retazos por proyecto.
 */
@Entity(tableName = "scrap_usage")
data class UsageEntity(
    @PrimaryKey val id: Long,
    val projectId: Long,
    val scrapId: Long,
    val scrapName: String,
    val usedAreaMm2: Long,
    val leftoverWmm: Int,
    val leftoverHmm: Int,
    val createdAt: String?
)
