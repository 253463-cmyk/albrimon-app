package com.albrimon.app.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albrimon.app.data.remote.ApiResult
import com.albrimon.app.domain.repository.AuthRepository
import com.albrimon.app.presentation.auth.common.AuthValidation
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * **Qué es:** ViewModel (MVVM).
 * **Función principal:** Valida los datos y crea la cuenta con la API (con código de vínculo opcional).
 *
 * Solo creación de cuenta. El inicio de sesión vive en LoginViewModel.
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onLinkCodeChange(value: String) = _uiState.update { it.copy(linkCode = value.trim().uppercase(), error = null) }
    fun togglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    /** Valida los campos y crea la cuenta con POST /api/auth/register. */
    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return
        val error = AuthValidation.name(state.name)
            ?: AuthValidation.email(state.email)
            ?: AuthValidation.password(state.password)
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.register(state.name, state.email, state.password, state.linkCode)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    onSuccess()
                }
                is ApiResult.Failure -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
