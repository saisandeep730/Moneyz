package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val message: String? = null) : AuthUiState
    data class Error(val error: String) : AuthUiState
}

class AuthViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill in all fields")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.login(email, password) { success, error ->
                if (success) {
                    _uiState.value = AuthUiState.Success()
                    onSuccess()
                } else {
                    _uiState.value = AuthUiState.Error(error ?: "Unknown error")
                }
            }
        }
    }

    fun loginWithGoogle(idToken: String?, displayName: String?, email: String?, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.loginWithGoogle(idToken, displayName, email) { success, error ->
                if (success) {
                    _uiState.value = AuthUiState.Success()
                    onSuccess()
                } else {
                    _uiState.value = AuthUiState.Error(error ?: "Google Sign-In failed")
                }
            }
        }
    }

    fun signUp(name: String, email: String, password: String, confirm: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill in all fields")
            return
        }
        if (password != confirm) {
            _uiState.value = AuthUiState.Error("Passwords do not match!")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signUp(name, email, password) { success, error ->
                if (success) {
                    _uiState.value = AuthUiState.Success("Account successfully created!")
                    onSuccess()
                } else {
                    _uiState.value = AuthUiState.Error(error ?: "Unknown error")
                }
            }
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email address")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.forgotPassword(email) { success, error ->
                if (success) {
                    _uiState.value = AuthUiState.Success("Password reset email sent!")
                } else {
                    _uiState.value = AuthUiState.Error(error ?: "Unknown error")
                }
            }
        }
    }

    fun clearState() {
        _uiState.value = AuthUiState.Idle
    }
}
