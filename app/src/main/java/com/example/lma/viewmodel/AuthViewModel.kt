package com.example.lma.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lma.data.AuthRepository
import com.example.lma.data.remote.dto.AuthUserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface AuthState {
    data object Loading : AuthState
    data object Guest : AuthState
    data class Authenticated(
        val user: AuthUserDto,
        val isOffline: Boolean = false
    ) : AuthState
}

data class AuthUiState(
    val authState: AuthState = AuthState.Loading,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            try {
                val user = repository.restoreSession()

                _uiState.value = AuthUiState(
                    authState = if (user != null) {
                        AuthState.Authenticated(user)
                    } else {
                        AuthState.Guest
                    }
                )
            } catch (exception: IOException) {
                val cachedUser = repository.getCachedUser()

                _uiState.value = AuthUiState(
                    authState = if (cachedUser != null) {
                        AuthState.Authenticated(
                            user = AuthUserDto(
                                id = cachedUser.id,
                                email = cachedUser.email,
                                createdAt = cachedUser.createdAt
                            ),
                            isOffline = true
                        )
                    } else {
                        AuthState.Guest
                    },
                    errorMessage = if (cachedUser == null) {
                        "Unable to connect to the server."
                    } else {
                        null
                    }
                )
            } catch (exception: Exception) {
                _uiState.value = AuthUiState(
                    authState = AuthState.Guest,
                    errorMessage = exception.message ?: "Unable to restore session."
                )
            }
        }
    }

    fun login(email: String, password: String) {
        authenticate {
            repository.login(email.trim(), password)
        }
    }

    fun register(email: String, password: String) {
        authenticate {
            repository.register(email.trim(), password)
        }
    }

    private fun authenticate(
        action: suspend () -> AuthUserDto
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val user = action()

                _uiState.value = AuthUiState(
                    authState = AuthState.Authenticated(user)
                )
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = when (exception) {
                        is IOException -> "Unable to connect to the server."
                        else -> exception.message ?: "Authentication failed."
                    }
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()
            } catch (exception: Exception) {
            } finally {
                _uiState.value = AuthUiState(
                    authState = AuthState.Guest
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}