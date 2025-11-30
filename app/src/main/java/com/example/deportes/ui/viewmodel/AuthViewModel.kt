package com.example.deportes.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deportes.data.local.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false,
    val userName: String? = null,
    val isPremium: Boolean = false,
    val registeredUsers: Set<String> = emptySet(),
    val showSplash: Boolean = true
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    init {
        loadAuthState()
    }
    
    private fun loadAuthState() {
        viewModelScope.launch {
            combine(
                userPreferences.isLoggedIn,
                userPreferences.userName,
                userPreferences.isAdmin,
                userPreferences.isPremium,
                userPreferences.registeredUsers
            ) { isLoggedIn, userName, isAdmin, isPremium, registeredUsers ->
                AuthUiState(
                    isLoggedIn = isLoggedIn,
                    userName = userName,
                    isAdmin = isAdmin,
                    isPremium = isPremium,
                    registeredUsers = registeredUsers,
                    showSplash = _uiState.value.showSplash
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }
    
    fun registerUser(name: String) {
        viewModelScope.launch {
            userPreferences.saveUserName(name)
        }
    }
    
    fun loginAsAdmin() {
        viewModelScope.launch {
            userPreferences.setAdmin(true)
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            userPreferences.logout()
        }
    }
    
    fun upgradeToPremium() {
        viewModelScope.launch {
            userPreferences.setPremium(true)
        }
    }
    
    fun hideSplash() {
        _uiState.value = _uiState.value.copy(showSplash = false)
    }
}

