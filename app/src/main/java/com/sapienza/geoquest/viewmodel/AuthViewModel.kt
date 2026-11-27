package com.sapienza.geoquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sapienza.geoquest.data.dto.request.UserCreateRequestDto
import com.sapienza.geoquest.domain.repository.UserRepository
import com.sapienza.geoquest.firebase.FirebaseAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authProvider: FirebaseAuthProvider,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> =
        _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> =
        _error.asStateFlow()

    private val _authenticated = MutableStateFlow(
        authProvider.isLoggedIn()
    )
    val authenticated: StateFlow<Boolean> =
        _authenticated.asStateFlow()

    fun login(
        email: String,
        password: String
    ) {
        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            try {

                authProvider.login(
                    email.trim(),
                    password
                )

                println(
                    "LOGIN SUCCESS: " +
                            "${authProvider.currentUser()?.uid}"
                )

                _authenticated.value = true

            } catch (e: Exception) {

                _error.value =
                    e.message ?: "Login failed"

            } finally {

                _loading.value = false
            }
        }
    }

    fun register(
        username: String,
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            var firebaseCreated = false

            try {

                authProvider.register(
                    email.trim(),
                    password
                )

                firebaseCreated = true

                val firebaseUser =
                    authProvider.currentUser()
                        ?: throw Exception(
                            "Firebase user was not created"
                        )

                val firebaseUid =
                    firebaseUser.uid

                println(
                    "FIREBASE REGISTER SUCCESS: $firebaseUid"
                )


                val request =
                    UserCreateRequestDto(
                        firebaseUid = firebaseUid,
                        username = username.trim(),
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = email.trim(),
                        profileImageUrl = null
                    )

                userRepository.createUser(request)

                println(
                    "POSTGRES USER CREATED"
                )

                _authenticated.value = true

            } catch (e: Exception) {

                println(
                    "REGISTER FAILED: ${e.message}"
                )

                if (firebaseCreated) {

                    try {

                        authProvider.deleteCurrentUser()

                        println(
                            "FIREBASE ROLLBACK SUCCESS"
                        )

                    } catch (rollbackError: Exception) {

                        println(
                            "FIREBASE ROLLBACK FAILED: " +
                                    "${rollbackError.message}"
                        )
                    }
                }


                _authenticated.value = false

                _error.value =
                    e.message
                        ?: "Registration failed"

            } finally {

                _loading.value = false
            }
        }
    }


    fun logout() {

        authProvider.logout()

        _authenticated.value = false
    }


    fun clearError() {
        _error.value = null
    }
}