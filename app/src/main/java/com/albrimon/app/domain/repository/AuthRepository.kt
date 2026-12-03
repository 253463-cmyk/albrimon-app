package com.albrimon.app.domain.repository

import com.albrimon.app.data.remote.ApiResult
import com.albrimon.app.domain.model.auth.Session
import kotlinx.coroutines.flow.Flow

/**
 * **Qué es:** Contrato (interfaz) de repositorio.
 * **Función principal:** Define el inicio de sesión, el registro, la sesión guardada y el cierre de sesión; la UI y los ViewModels dependen de este contrato, no de Retrofit ni de DataStore.
 */
interface AuthRepository {
    val session: Flow<Session?>

    suspend fun hasSession(): Boolean

    suspend fun login(email: String, password: String): ApiResult<Session>

    /** linkCode (opcional) vincula la cuenta nueva con su ficha de cliente del taller. */
    suspend fun register(name: String, email: String, password: String, linkCode: String = ""): ApiResult<Session>

    /** Cierra sesión y borra la copia local para no mostrar datos de otra cuenta. */
    suspend fun logout()
}
