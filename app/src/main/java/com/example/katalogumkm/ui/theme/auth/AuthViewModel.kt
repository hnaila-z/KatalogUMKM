package com.example.katalogumkm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogumkm.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, pass: String) = viewModelScope.launch {
        _state.update { AuthUiState(isLoading = true) }
        try {
            repo.login(email.trim(), pass)
            _state.update { AuthUiState(success = true) }
        } catch (e: Exception) {
            _state.update { AuthUiState(error = e.message ?: "Login gagal") }
        }
    }

    fun register(email: String, pass: String) = viewModelScope.launch {
        _state.update { AuthUiState(isLoading = true) }
        try {
            repo.register(email.trim(), pass)
            _state.update { AuthUiState(success = true) }
        } catch (e: Exception) {
            _state.update { AuthUiState(error = e.message ?: "Register gagal") }
        }
    }

    fun resetState() = _state.update { AuthUiState() }
}