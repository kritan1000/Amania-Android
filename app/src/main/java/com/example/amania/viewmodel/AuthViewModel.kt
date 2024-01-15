package com.example.amania.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.amania.repository.Repository
import com.example.amania.model.User
import com.example.amania.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = Repository()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val _profileUpdateState = MutableStateFlow<ProfileUpdateState>(ProfileUpdateState.Idle)
    val profileUpdateState: StateFlow<ProfileUpdateState> = _profileUpdateState.asStateFlow()
    
    init {
        _currentUser.value = repository.getCurrentUser()
    }
    
    fun login(email: String, password: String) {
        Log.d("AuthViewModel", "🔄 Login attempt for: $email")
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = repository.loginUser(email, password)
                result.fold(
                    onSuccess = { user ->
                        if (user != null) {
                            Log.d("AuthViewModel", "✅ Login successful for: ${user.name} (${user.role})")
                            _currentUser.value = user
                            if (user.role == UserRole.ADMIN) {
                                _authState.value = AuthState.AdminSuccess
                            } else {
                                _authState.value = AuthState.Success
                            }
                        } else {
                            Log.w("AuthViewModel", "❌ Login failed: No user data")
                            _authState.value = AuthState.Error("Login failed: No user data")
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "❌ Login failed: ${exception.message}")
                        _authState.value = AuthState.Error(exception.message ?: "Login failed")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "❌ Login failed with exception: ${e.message}")
                _authState.value = AuthState.Error("Login failed: ${e.message}")
            }
        }
    }
    
    fun register(email: String, password: String, name: String) {
        Log.d("AuthViewModel", "🔄 Registration attempt for: $email")
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = repository.registerUser(email, password, name)
                result.fold(
                    onSuccess = { success ->
                        if (success) {
                            Log.d("AuthViewModel", "✅ Registration successful for: $name")
                            _authState.value = AuthState.RegistrationSuccess
                        } else {
                            Log.w("AuthViewModel", "❌ Registration failed: Unknown error")
                            _authState.value = AuthState.Error("Registration failed")
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "❌ Registration failed: ${exception.message}")
                        _authState.value = AuthState.Error(exception.message ?: "Registration failed")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "❌ Registration failed with exception: ${e.message}")
                _authState.value = AuthState.Error("Registration failed: ${e.message}")
            }
        }
    }
    
    fun resetPassword(email: String) {
        Log.d("AuthViewModel", "🔄 Password reset attempt for: $email")
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = repository.resetPassword(email)
                result.fold(
                    onSuccess = { success ->
                        if (success) {
                            Log.d("AuthViewModel", "✅ Password reset email sent successfully")
                            _authState.value = AuthState.Success
                        } else {
                            Log.w("AuthViewModel", "❌ Password reset failed: Unknown error")
                            _authState.value = AuthState.Error("Password reset failed")
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "❌ Password reset failed: ${exception.message}")
                        _authState.value = AuthState.Error(exception.message ?: "Password reset failed")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "❌ Password reset failed with exception: ${e.message}")
                _authState.value = AuthState.Error("Password reset failed with exception: ${e.message}")
            }
        }
    }
    
    fun logout() {
        Log.d("AuthViewModel", "👋 User logged out")
        repository.logout()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }
    
    fun clearAuthState() {
        _authState.value = AuthState.Idle
    }
    
    fun clearRegistrationSuccess() {
        _authState.value = AuthState.Idle
    }
    
    fun isAdmin(): Boolean {
        return _currentUser.value?.role == UserRole.ADMIN
    }
    
    fun updateProfile(name: String) {
        Log.d("AuthViewModel", "🔄 Profile update attempt for: $name")
        _profileUpdateState.value = ProfileUpdateState.Loading
        viewModelScope.launch {
            try {
                val result = repository.updateUserProfile(name)
                result.fold(
                    onSuccess = { updatedUser ->
                        if (updatedUser != null) {
                            Log.d("AuthViewModel", "✅ Profile updated successfully for: ${updatedUser.name}")
                            _currentUser.value = updatedUser
                            _profileUpdateState.value = ProfileUpdateState.Success
                        } else {
                            Log.w("AuthViewModel", "❌ Profile update failed: No user data returned")
                            _profileUpdateState.value = ProfileUpdateState.Error("Profile update failed: No user data returned")
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "❌ Profile update failed: ${exception.message}")
                        _profileUpdateState.value = ProfileUpdateState.Error(exception.message ?: "Profile update failed")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "❌ Profile update failed with exception: ${e.message}")
                _profileUpdateState.value = ProfileUpdateState.Error("Profile update failed: ${e.message}")
            }
        }
    }
    
    fun clearProfileUpdateState() {
        _profileUpdateState.value = ProfileUpdateState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    object AdminSuccess : AuthState()
    object RegistrationSuccess : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class ProfileUpdateState {
    object Idle : ProfileUpdateState()
    object Loading : ProfileUpdateState()
    object Success : ProfileUpdateState()
    data class Error(val message: String) : ProfileUpdateState()
} 