package com.sapienza.geoquest.ui.mission.contents

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sapienza.geoquest.domain.model.Mission
import com.sapienza.geoquest.ui.permission.CameraPermission
import com.sapienza.geoquest.viewmodel.MissionViewModel

@Composable
fun PhotoMissionContent(
    viewModel: MissionViewModel,
    mission: Mission,
    onError: (String) -> Unit,
    onBack: () -> Unit
) {
    var permissionGranted by remember {
        mutableStateOf(false)
    }

    val isUploading by
    viewModel.isUploadingPhoto.collectAsState()

    LaunchedEffect(mission.id) {

        Log.d(
            "GeoQuestCamera",
            "PhotoMissionContent started - missionId=${mission.id}"
        )
    }

    if (!permissionGranted) {

        CameraPermission(
            onPermissionGranted = {

                Log.d(
                    "GeoQuestCamera",
                    "Camera permission granted - missionId=${mission.id}"
                )

                permissionGranted = true
            }
        )

        return
    }

    CameraMissionScreen(
        cameraProvider = viewModel.cameraProvider,

        isUploading = isUploading,

        onPhotoTaken = { file ->

            Log.d(
                "GeoQuestCamera",
                "Photo taken"
            )

            Log.d(
                "GeoQuestCamera",
                "File=${file.absolutePath}"
            )

            Log.d(
                "GeoQuestCamera",
                "Exists=${file.exists()}"
            )

            Log.d(
                "GeoQuestCamera",
                "Size=${file.length()} bytes"
            )

            /*
             * Parte immediatamente l'upload.
             *
             * uploadPhoto() usa viewModelScope, quindi
             * continua anche dopo onBack().
             */
            viewModel.uploadPhoto(
                missionId = mission.id,
                file = file
            )

            Log.d(
                "GeoQuestCamera",
                "Upload started"
            )

            /*
             * TORNIAMO SUBITO ALLA SCHERMATA PRECEDENTE.
             *
             * La camera viene quindi distrutta e il
             * DisposableEffect esegue unbindAll().
             */
            Log.d(
                "GeoQuestCamera",
                "Leaving camera immediately"
            )

            onBack()
        },

        onError = { error ->

            Log.e(
                "GeoQuestCamera",
                "Camera error: $error"
            )

            onError(error)
        },

        onBack = {

            Log.d(
                "GeoQuestCamera",
                "User left camera"
            )

            onBack()
        }
    )
}