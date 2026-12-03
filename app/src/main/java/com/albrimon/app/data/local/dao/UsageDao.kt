package com.albrimon.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.albrimon.app.data.local.entity.UsageEntity
import kotlinx.coroutines.flow.Flow

/**
 * **Qué es:** DAO de Room.
 * **Función principal:** Consultas locales del historial de retazos usados por proyecto.
 */
@Dao
abstract class UsageDao {
    @Query("SELECT * FROM scrap_usage WHERE projectId = :projectId ORDER BY id DESC")
    abstract fun observeByProject(projectId: Long): Flow<List<UsageEntity>>

    @Query("DELETE FROM scrap_usage WHERE projectId = :projectId")
    abstract suspend fun deleteByProject(projectId: Long)

    @Query("DELETE FROM scrap_usage")
    abstract suspend fun clear()

    @Upsert
    abstract suspend fun upsertAll(items: List<UsageEntity>)

    @Transaction
    open suspend fun replaceForProject(projectId: Long, items: List<UsageEntity>) {
        deleteByProject(projectId)
        upsertAll(items)
    }
}
