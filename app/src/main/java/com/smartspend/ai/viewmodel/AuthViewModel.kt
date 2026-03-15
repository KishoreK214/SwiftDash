package com.smartspend.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartspend.ai.data.repository.AuthRepository
import com.smartspend.ai.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()
    
    val currentUser: StateFlow<User?> = repo.userFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        repo.currentUser
    )

    val isLoggedIn get() = repo.isLoggedIn

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.signIn(email, password).fold(
            onSuccess = { 
                _state.value = AuthState.Success(it) 
            },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Sign in failed") }
        )
    }

    fun signUp(name: String, email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.signUp(name, email, password).fold(
            onSuccess = { 
                _state.value = AuthState.Success(it) 
            },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Sign up failed") }
        )
    }

    fun updateProfile(name: String, email: String, photoUrl: String? = null) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.updateProfile(name, email, photoUrl).fold(
            onSuccess = { 
                _state.value = AuthState.Success(it) 
            },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Update failed") }
        )
    }

    fun resetPassword(email: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.resetPassword(email).fold(
            onSuccess = { _state.value = AuthState.Idle },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Reset failed") }
        )
    }

    fun signOut() { 
        repo.signOut()
        _state.value = AuthState.Idle 
    }
    fun resetState() { _state.value = AuthState.Idle }
}
