package com.sapienza.geoquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sapienza.geoquest.domain.model.User
import com.sapienza.geoquest.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadLeaderboard() {
        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            try {

                val users = userRepository.getUsers()

                _users.value =
                    users.sortedByDescending {
                        it.experiencePoints
                    }

            } catch (e: Exception) {

                _error.value =
                    e.message ?: "Failed to load leaderboard"

            } finally {

                _loading.value = false
            }
        }
    }
}