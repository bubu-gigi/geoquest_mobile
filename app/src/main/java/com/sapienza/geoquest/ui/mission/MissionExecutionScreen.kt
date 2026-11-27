package com.sapienza.geoquest.ui.mission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sapienza.geoquest.domain.model.MissionType
import com.sapienza.geoquest.ui.mission.contents.LocationMissionContent
import com.sapienza.geoquest.ui.mission.contents.MovementMissionContent
import com.sapienza.geoquest.ui.mission.contents.OrientationMissionContent
import com.sapienza.geoquest.ui.mission.contents.PhotoMissionContent
import com.sapienza.geoquest.ui.mission.contents.ShakeMissionContent
import com.sapienza.geoquest.viewmodel.MissionViewModel

@Composable
fun MissionExecutionScreen(
    missionId: Long,
    onBack: () -> Unit,
    onMissionCompleted: () -> Unit,
    viewModel: MissionViewModel
) {

    val missions by
    viewModel.missions.collectAsState()

    val distance by
    viewModel.currentDistance.collectAsState()

    val orientation by
    viewModel.currentOrientation.collectAsState()

    val completed by
    viewModel.missionCompleted.collectAsState()

    val error by
    viewModel.error.collectAsState()

    val movementSteps by
    viewModel.movementSteps.collectAsState()

    val shakeCount by
    viewModel.shakeCount.collectAsState()

    val mission =
        missions.find {
            it.id == missionId
        }

    /*
     * Load missions if they are not already available.
     */
    LaunchedEffect(missionId) {

        if (missions.isEmpty()) {
            viewModel.loadMissions()
        }
    }

    /*
     * Start the mission once it has been loaded.
     */
    LaunchedEffect(
        missionId,
        mission?.type
    ) {

        if (mission != null) {

            when (mission.type) {

                MissionType.LOCATION -> {
                    viewModel.startLocationMission(mission)
                }

                MissionType.ORIENTATION -> {
                    viewModel.startOrientationMission(mission)
                }

                MissionType.PHOTO -> {
                    viewModel.startPhotoMission(mission)
                }

                MissionType.SHAKE -> {
                    viewModel.startShakeMission(mission)
                }

                MissionType.MOVEMENT -> {
                    viewModel.startMovementMission(mission)
                }
            }
        }
    }

    /*
     * Generic mission error.
     */
    if (error != null) {

        AlertDialog(
            onDismissRequest = {
                viewModel.clearError()
            },

            title = {
                Text("Mission error")
            },

            text = {
                Text(
                    error ?: "Unknown error"
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        viewModel.clearError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    /*
     * Non-photo missions can still use the normal
     * "Mission completed" dialog.
     *
     * For PHOTO the camera is closed first and the
     * shared ViewModel keeps running the upload/AI
     * verification after this screen is popped.
     */
    if (completed) {

        AlertDialog(
            onDismissRequest = {

                viewModel.clearMissionCompleted()

                onMissionCompleted()
            },

            title = {
                Text("Mission completed!")
            },

            text = {
                Text(
                    "Great job! You completed this mission."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        viewModel.clearMissionCompleted()

                        onMissionCompleted()
                    }
                ) {
                    Text("CONTINUE")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ArrowBack,

                    contentDescription =
                        "Back"
                )
            }

            Spacer(
                modifier = Modifier.size(8.dp)
            )

            Text(
                text = "Mission",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold
            )
        }

        if (mission == null) {

            Box(
                modifier =
                    Modifier.fillMaxSize(),

                contentAlignment =
                    Alignment.Center
            ) {

                CircularProgressIndicator()
            }

            return
        }

        when (mission.type) {

            MissionType.LOCATION -> {

                LocationMissionContent(
                    mission = mission,
                    distance = distance,
                    onBack = onBack
                )
            }

            MissionType.ORIENTATION -> {

                OrientationMissionContent(
                    mission = mission,
                    orientation = orientation,
                    onBack = onBack
                )
            }

            MissionType.PHOTO -> {

                PhotoMissionContent(
                    viewModel = viewModel,
                    mission = mission,

                    onError = { message ->
                        viewModel.setError(message)
                    },

                    onBack = onBack
                )
            }

            MissionType.SHAKE -> {

                ShakeMissionContent(
                    mission = mission,
                    shakes = shakeCount,
                    onBack = onBack
                )
            }

            MissionType.MOVEMENT -> {

                MovementMissionContent(
                    mission = mission,
                    steps = movementSteps,
                    onBack = onBack
                )
            }
        }
    }
}