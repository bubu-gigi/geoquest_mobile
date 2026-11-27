package com.sapienza.geoquest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sapienza.geoquest.domain.model.Mission
import com.sapienza.geoquest.domain.model.User
import com.sapienza.geoquest.domain.repository.MissionRepository
import com.sapienza.geoquest.domain.repository.PhotoRepository
import com.sapienza.geoquest.domain.repository.UserRepository
import com.sapienza.geoquest.firebase.FirebaseAuthProvider
import com.sapienza.geoquest.sensor.CameraProvider
import com.sapienza.geoquest.sensor.LocationProvider
import com.sapienza.geoquest.sensor.MovementProvider
import com.sapienza.geoquest.sensor.OrientationProvider
import com.sapienza.geoquest.sensor.ShakeProvider
import com.sapienza.geoquest.validator.MissionValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class MissionViewModel @Inject constructor(
    private val missionRepository: MissionRepository,
    private val photoRepository: PhotoRepository,
    private val userRepository: UserRepository,
    private val firebaseAuthProvider: FirebaseAuthProvider,
    private val locationProvider: LocationProvider,
    private val orientationProvider: OrientationProvider,
    private val shakeProvider: ShakeProvider,
    private val movementProvider: MovementProvider,
    private val missionValidator: MissionValidator,
    val cameraProvider: CameraProvider
) : ViewModel() {

    enum class MissionFilter {
        ALL,
        TODO,
        COMPLETED
    }

    enum class PhotoVerificationState {
        IDLE,
        VERIFYING,
        SUCCESS,
        REJECTED
    }

    private val _missionFilter =
        MutableStateFlow(MissionFilter.TODO)

    val missionFilter: StateFlow<MissionFilter> =
        _missionFilter.asStateFlow()

    private val _missions =
        MutableStateFlow<List<Mission>>(emptyList())

    val missions: StateFlow<List<Mission>> =
        _missions.asStateFlow()

    private val _completedMissionIds =
        MutableStateFlow<Set<Long>>(emptySet())

    val completedMissionIds: StateFlow<Set<Long>> =
        _completedMissionIds.asStateFlow()

    private val _userXp =
        MutableStateFlow(0)

    val userXp: StateFlow<Int> =
        _userXp.asStateFlow()

    private val _completedMissions =
        MutableStateFlow(0)

    val completedMissions: StateFlow<Int> =
        _completedMissions.asStateFlow()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _isGenerating =
        MutableStateFlow(false)

    val isGenerating: StateFlow<Boolean> =
        _isGenerating.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    private val _currentOrientation =
        MutableStateFlow(0f)

    val currentOrientation: StateFlow<Float> =
        _currentOrientation.asStateFlow()

    private val _currentDistance =
        MutableStateFlow<Double?>(null)

    val currentDistance: StateFlow<Double?> =
        _currentDistance.asStateFlow()

    private val _missionCompleted =
        MutableStateFlow(false)

    val missionCompleted: StateFlow<Boolean> =
        _missionCompleted.asStateFlow()

    private val _leaderboard =
        MutableStateFlow<List<User>>(emptyList())

    val leaderboard: StateFlow<List<User>> =
        _leaderboard.asStateFlow()

    private val _photoMissionId =
        MutableStateFlow<Long?>(null)

    val photoMissionId: StateFlow<Long?> =
        _photoMissionId.asStateFlow()

    private val _isUploadingPhoto =
        MutableStateFlow(false)

    val isUploadingPhoto: StateFlow<Boolean> =
        _isUploadingPhoto.asStateFlow()

    private val _photoVerificationState =
        MutableStateFlow(PhotoVerificationState.IDLE)

    val photoVerificationState: StateFlow<PhotoVerificationState> =
        _photoVerificationState.asStateFlow()

    private val _movementSteps =
        MutableStateFlow(0)

    val movementSteps: StateFlow<Int> =
        _movementSteps.asStateFlow()

    private val _shakeCount =
        MutableStateFlow(0)

    val shakeCount: StateFlow<Int> =
        _shakeCount.asStateFlow()

    private var shakeJob: Job? = null

    private var movementJob: Job? = null

    private suspend fun getCurrentUserId(): Long {
        val firebaseUid =
            firebaseAuthProvider.getUid()
                ?: throw IllegalStateException(
                    "Nessun utente Firebase autenticato"
                )

        return userRepository
            .getUserByFirebaseUid(firebaseUid)
            .id
    }

    val filteredMissions: StateFlow<List<Mission>> =
        combine(
            missions,
            completedMissionIds,
            missionFilter
        ) { missions, completedIds, filter ->
            when (filter) {
                MissionFilter.ALL ->
                    missions

                MissionFilter.TODO ->
                    missions.filter {
                        it.id !in completedIds
                    }

                MissionFilter.COMPLETED ->
                    missions.filter {
                        it.id in completedIds
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setMissionFilter(filter: MissionFilter) {
        _missionFilter.value = filter
    }

    fun clearError() {
        _error.value = null
    }

    fun setError(message: String) {
        _error.value = message
    }

    fun clearMissionCompleted() {
        _missionCompleted.value = false
    }

    private suspend fun generateMissionsInternal() {
        if (_isGenerating.value) {
            return
        }

        _isGenerating.value = true
        _error.value = null

        try {
            val currentUserId = getCurrentUserId()

            missionRepository.generateMissions(
                userId = currentUserId,
                numberOfMissions = 5,
                difficulty = "EASY",
                latitude = null,
                longitude = null
            )

            val updatedMissions =
                missionRepository.getMissions(
                    userId = currentUserId
                )

            _missions.value = updatedMissions

            _completedMissionIds.value =
                updatedMissions
                    .filter {
                        it.status.name == "COMPLETED"
                    }
                    .map {
                        it.id
                    }
                    .toSet()

        } catch (e: Exception) {
            _error.value =
                "${e.javaClass.simpleName}: ${e.message}"
        } finally {
            _isGenerating.value = false
        }
    }

    fun generateMissions() {
        viewModelScope.launch {
            generateMissionsInternal()
        }
    }

    fun loadMissions() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val currentUserId =
                    getCurrentUserId()

                val loadedMissions =
                    missionRepository.getMissions(
                        userId = currentUserId
                    )

                _missions.value = loadedMissions

                _completedMissionIds.value =
                    loadedMissions
                        .filter {
                            it.status.name == "COMPLETED"
                        }
                        .map {
                            it.id
                        }
                        .toSet()

                val user =
                    userRepository.getUser(
                        id = currentUserId
                    )

                _userXp.value =
                    user.experiencePoints

                _completedMissions.value =
                    user.completedMissions

                val users =
                    userRepository.getUsers()

                _leaderboard.value =
                    users.sortedByDescending {
                        it.experiencePoints
                    }

                val hasActiveMissions =
                    loadedMissions.any {
                        it.status.name != "COMPLETED"
                    }

                if (!hasActiveMissions) {
                    generateMissionsInternal()
                }

            } catch (e: Exception) {
                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun refreshUserProgress() {
        try {
            val currentUserId =
                getCurrentUserId()

            val updatedMissions =
                missionRepository.getMissions(
                    userId = currentUserId
                )

            _missions.value =
                updatedMissions

            _completedMissionIds.value =
                updatedMissions
                    .filter {
                        it.status.name == "COMPLETED"
                    }
                    .map {
                        it.id
                    }
                    .toSet()

            val user =
                userRepository.getUser(
                    id = currentUserId
                )

            _userXp.value =
                user.experiencePoints

            _completedMissions.value =
                user.completedMissions

            val hasActiveMissions =
                updatedMissions.any {
                    it.status.name != "COMPLETED"
                }

            if (!hasActiveMissions) {
                generateMissionsInternal()
            }

        } catch (e: Exception) {
            println(
                "PROGRESS REFRESH ERROR: " +
                        e.stackTraceToString()
            )
        }
    }

    fun uploadPhoto(
        missionId: Long,
        file: File
    ) {
        if (_isUploadingPhoto.value) {
            return
        }

        viewModelScope.launch {
            _isUploadingPhoto.value = true
            _error.value = null
            _missionCompleted.value = false
            _photoVerificationState.value =
                PhotoVerificationState.VERIFYING

            try {
                photoRepository.uploadPhoto(
                    missionId = missionId,
                    file = file
                )

                val updatedMission =
                    missionRepository.getMission(
                        id = missionId
                    )

                if (
                    updatedMission.status.name ==
                    "COMPLETED"
                ) {
                    _missionCompleted.value = true

                    _photoVerificationState.value =
                        PhotoVerificationState.SUCCESS
                } else {
                    _photoVerificationState.value =
                        PhotoVerificationState.REJECTED
                }

                refreshUserProgress()

            } catch (e: Exception) {
                _photoVerificationState.value =
                    PhotoVerificationState.IDLE

                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"

            } finally {
                _isUploadingPhoto.value = false
            }
        }
    }

    fun startOrientationMission(
        mission: Mission
    ) {
        viewModelScope.launch {
            _missionCompleted.value = false
            _error.value = null

            val target =
                mission.targetOrientation
                    ?: return@launch

            try {
                orientationProvider
                    .azimuthFlow()
                    .first { orientation ->
                        _currentOrientation.value =
                            orientation

                        val difference =
                            abs(
                                orientation -
                                        target.toFloat()
                            )

                        val circularDifference =
                            minOf(
                                difference,
                                360f - difference
                            )

                        circularDifference <= 15f
                    }

                missionRepository.completeMission(
                    id = mission.id
                )

                _missionCompleted.value = true

                refreshUserProgress()

            } catch (e: Exception) {
                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    fun startLocationMission(
        mission: Mission
    ) {
        viewModelScope.launch {
            _missionCompleted.value = false
            _error.value = null
            _currentDistance.value = null

            try {
                locationProvider
                    .getLocationUpdates()
                    .first { location ->
                        val distance =
                            missionValidator.distanceToTarget(
                                mission = mission,
                                latitude = location.latitude,
                                longitude = location.longitude
                            )

                        _currentDistance.value =
                            distance

                        distance <= 50.0
                    }

                missionRepository.completeMission(
                    id = mission.id
                )

                _missionCompleted.value = true

                refreshUserProgress()

            } catch (e: Exception) {
                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    fun startPhotoMission(
        mission: Mission
    ) {
        _missionCompleted.value = false
        _error.value = null
        _photoMissionId.value = mission.id
        _photoVerificationState.value =
            PhotoVerificationState.IDLE
    }

    fun startShakeMission(
        mission: Mission
    ) {
        shakeJob?.cancel()

        shakeJob = viewModelScope.launch {
            _missionCompleted.value = false
            _error.value = null
            _shakeCount.value = 0

            val target =
                mission.targetValue
                    ?: return@launch

            try {
                shakeProvider
                    .getShakeUpdates()
                    .first { shake ->
                        _shakeCount.value =
                            shake.shakes

                        shake.shakes >= target
                    }

                missionRepository.completeMission(
                    id = mission.id
                )

                _missionCompleted.value = true

                refreshUserProgress()

            } catch (e: Exception) {
                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    fun startMovementMission(
        mission: Mission
    ) {
        movementJob?.cancel()

        movementJob = viewModelScope.launch {
            _missionCompleted.value = false
            _error.value = null
            _movementSteps.value = 0

            val target =
                mission.targetValue
                    ?: return@launch

            try {
                movementProvider
                    .getMovementUpdates()
                    .first { movement ->
                        _movementSteps.value =
                            movement.steps

                        movement.steps >= target
                    }

                missionRepository.completeMission(
                    id = mission.id
                )

                _missionCompleted.value = true

                refreshUserProgress()

            } catch (e: Exception) {
                _error.value =
                    "${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        shakeJob?.cancel()
        movementJob?.cancel()
    }
}