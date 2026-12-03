package com.albrimon.app.data.repository

import com.albrimon.app.data.remote.AlbrimonApi
import com.albrimon.app.data.remote.ApiResult
import com.albrimon.app.data.remote.dto.client.ClientRequest
import com.albrimon.app.data.remote.dto.client.toDomain
import com.albrimon.app.data.remote.safeApiCall
import com.albrimon.app.domain.model.client.Client
import com.albrimon.app.domain.repository.ClientRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * **Qué es:** Implementación de repositorio.
 * **Función principal:** Obtiene y crea los clientes del diseñador con la API REST (GET y POST /api/clients).
 */
@Singleton
class ClientRepositoryImpl @Inject constructor(
    private val api: AlbrimonApi
) : ClientRepository {
    override suspend fun clients(): ApiResult<List<Client>> =
        safeApiCall { api.clients().map { it.toDomain() } }

    override suspend fun client(id: Long): ApiResult<Client> =
        safeApiCall { api.client(id).toDomain() }

    override suspend fun create(request: ClientRequest): ApiResult<Client> =
        safeApiCall { api.createClient(request).toDomain() }
}
