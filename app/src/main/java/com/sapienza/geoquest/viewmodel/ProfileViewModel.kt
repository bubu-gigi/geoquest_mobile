
package com.sapienza.geoquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.sapienza.geoquest.data.dto.request.UserUpdateRequestDto
import com.sapienza.geoquest.domain.repository.UserRepository
import com.sapienza.geoquest.firebase.FirebaseAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import com.google.android.gms.tasks.Task
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authProvider: FirebaseAuthProvider
) : ViewModel() {

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _changingPassword = MutableStateFlow(false)
    val changingPassword: StateFlow<Boolean> = _changingPassword.asStateFlow()

    private val _passwordChanged = MutableStateFlow(false)
    val passwordChanged: StateFlow<Boolean> = _passwordChanged.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private var userId: Long? = null

    fun loadProfile() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val firebaseUser = authProvider.currentUser()
                    ?: throw Exception("User is not authenticated")

                val user = userRepository.getUserByFirebaseUid(firebaseUser.uid)

                userId = user.id
                _username.value = user.username
                _firstName.value = user.firstName
                _lastName.value = user.lastName
                _email.value = user.email
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load profile"
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateUsername(value: String) {
        _username.value = value
        _saved.value = false
    }

    fun updateFirstName(value: String) {
        _firstName.value = value
        _saved.value = false
    }

    fun updateLastName(value: String) {
        _lastName.value = value
        _saved.value = false
    }

    fun saveProfile() {
        val id = userId

        if (id == null) {
            _error.value = "User profile has not been loaded"
            return
        }

        if (_username.value.isBlank()) {
            _error.value = "Username cannot be empty"
            return
        }

        if (_firstName.value.isBlank()) {
            _error.value = "First name cannot be empty"
            return
        }

        if (_lastName.value.isBlank()) {
            _error.value = "Last name cannot be empty"
            return
        }

        viewModelScope.launch {
            _saving.value = true
            _error.value = null
            _saved.value = false

            try {
                val request = UserUpdateRequestDto(
                    username = _username.value.trim(),
                    firstName = _firstName.value.trim(),
                    lastName = _lastName.value.trim(),
                    profileImageUrl = null
                )

                val updatedUser = userRepository.updateUser(
                    id = id,
                    user = request
                )

                _username.value = updatedUser.username
                _firstName.value = updatedUser.firstName
                _lastName.value = updatedUser.lastName
                _email.value = updatedUser.email
                _saved.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update profile"
            } finally {
                _saving.value = false
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String
    ) {
        if (currentPassword.isBlank()) {
            _passwordError.value = "Enter your current password"
            return
        }

        if (newPassword.length < 6) {
            _passwordError.value = "New password must contain at least 6 characters"
            return
        }

        viewModelScope.launch {
            _changingPassword.value = true
            _passwordError.value = null
            _passwordChanged.value = false

            try {
                val firebaseUser = authProvider.currentUser()
                    ?: throw Exception("User is not authenticated")

                val email = firebaseUser.email
                    ?: throw Exception("The account has no email address")

                val credential = EmailAuthProvider.getCredential(
                    email,
                    currentPassword
                )

                firebaseUser.reauthenticate(credential).awaitCompletion()
                firebaseUser.updatePassword(newPassword).awaitCompletion()

                _passwordChanged.value = true
            } catch (e: Exception) {
                _passwordError.value = when (e) {
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                        "Current password is incorrect"
                    is com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException ->
                        "Please sign in again before changing your password"
                    is com.google.firebase.auth.FirebaseAuthWeakPasswordException ->
                        "The new password is too weak"
                    else -> e.message ?: "Failed to change password"
                }
            } finally {
                _changingPassword.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSaved() {
        _saved.value = false
    }

    fun clearPasswordMessages() {
        _passwordError.value = null
        _passwordChanged.value = false
    }

    private suspend fun Task<Void>.awaitCompletion() {
        suspendCancellableCoroutine { continuation ->
            addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    continuation.resume(Unit)
                } else {
                    continuation.resumeWithException(
                        task.exception ?: Exception("Firebase operation failed")
                    )
                }
            }
        }
    }
}
