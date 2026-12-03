package com.albrimon.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * **Qué es:** Entidad Room.
 * **Función principal:** Tabla local "scraps": copia del retazo del servidor para ver el inventario sin conexión.
 *
 * Copia local (Room) del inventario de retazos. El id es el del servidor,
 * así la pantalla funciona sin conexión y se sincroniza al refrescar.
 * photoPath es relativo a filesDir (ej. "scrap_photos/abc.jpg"), nunca una ruta absoluta.
 */
@Entity(tableName = "scraps")
data class ScrapEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val fabricType: String,
    val colorHex: String,
    val widthMm: Int,
    val heightMm: Int,
    val hasGrain: Boolean,
    val photoPath: String?,
    val available: Boolean
)
