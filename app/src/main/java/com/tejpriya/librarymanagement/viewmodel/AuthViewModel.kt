package com.tejpriya.librarymanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.tejpriya.librarymanagement.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _user = MutableStateFlow<FirebaseUser?>(repository.currentUser)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.signUp(email.trim(), password)
                .onSuccess { _user.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.signIn(email.trim(), password)
                .onSuccess { _user.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun signOut() {
        repository.signOut()
        _user.value = null
    }

    fun clearError() {
        _error.value = null
    }
}
