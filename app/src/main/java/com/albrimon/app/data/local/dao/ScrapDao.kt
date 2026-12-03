package com.albrimon.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.albrimon.app.data.local.entity.ScrapEntity
import kotlinx.coroutines.flow.Flow

/**
 * **Qué es:** DAO de Room.
 * **Función principal:** Consultas locales del inventario de retazos (observar, guardar, eliminar y reemplazar la copia).
 */
@Dao
abstract class ScrapDao {
    @Query("SELECT * FROM scraps ORDER BY available DESC, id DESC")
    abstract fun observeAll(): Flow<List<ScrapEntity>>

    @Query("SELECT * FROM scraps WHERE id = :id")
    abstract suspend fun get(id: Long): ScrapEntity?

    @Upsert
    abstract suspend fun upsert(scrap: ScrapEntity)

    @Upsert
    abstract suspend fun upsertAll(scraps: List<ScrapEntity>)

    @Query("DELETE FROM scraps WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Query("DELETE FROM scraps")
    abstract suspend fun clear()

    /** El servidor es la fuente de verdad: reemplaza la copia local completa en una transacción. */
    @Transaction
    open suspend fun replaceAll(scraps: List<ScrapEntity>) {
        clear()
        upsertAll(scraps)
    }
}
