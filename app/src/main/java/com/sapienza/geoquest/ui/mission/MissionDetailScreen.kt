package com.sapienza.geoquest.ui.mission

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sapienza.geoquest.domain.model.MissionType
import com.sapienza.geoquest.ui.canvas.CompassCanvas
import com.sapienza.geoquest.ui.components.DifficultyBadge
import com.sapienza.geoquest.ui.components.missionIcon
import com.sapienza.geoquest.ui.permission.StepPermission
import com.sapienza.geoquest.viewmodel.MissionViewModel

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun MissionDetailScreen(
    missionId: Long,
    onBack: () -> Unit,
    onStartMission: (Long) -> Unit,
    viewModel: MissionViewModel
) {
    val missions by viewModel.missions.collectAsState()
    val isUploadingPhoto by viewModel.isUploadingPhoto.collectAsState()
    val photoMissionId by viewModel.photoMissionId.collectAsState()
    val photoVerificationState by viewModel.photoVerificationState.collectAsState()
    val error by viewModel.error.collectAsState()
    val currentOrientation by viewModel.currentOrientation.collectAsState()

    val mission = missions.find {
        it.id == missionId
    }

    var requestStepPermission by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(missionId) {
        if (missions.isEmpty()) {
            viewModel.loadMissions()
        }
    }

    if (requestStepPermission && mission != null) {
        StepPermission(
            onPermissionGranted = {
                requestStepPermission = false
                onStartMission(mission.id)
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Spacer(
                modifier = Modifier.size(8.dp)
            )

            Text(
                text = "Mission Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (mission == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mission not found",
                    color = MaterialTheme.colorScheme.error
                )
            }

            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 24.dp
                )
        ) {
            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector =
                                    missionIcon(mission.type),
                                contentDescription = null,
                                modifier = Modifier.size(38.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = mission.type.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = mission.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = mission.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(
                    alpha = 0.65f
                )
            )

            if (mission.type == MissionType.ORIENTATION) {

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                CompassCanvas(
                    currentAngle = currentOrientation.toFloat(),
                    targetAngle = mission.targetOrientation?.toFloat(),
                    tolerance = 15f
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )
            }

            if (
                mission.type == MissionType.PHOTO &&
                photoMissionId == mission.id
            ) {
                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                when (photoVerificationState) {
                    MissionViewModel.PhotoVerificationState.VERIFYING -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp)
                                )

                                Spacer(
                                    modifier = Modifier.size(14.dp)
                                )

                                Column {
                                    Text(
                                        text = "Verifying photo",
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        text =
                                            "Analyzing your photo...",
                                        style =
                                            MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    MissionViewModel.PhotoVerificationState.SUCCESS -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector =
                                        Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint =
                                        MaterialTheme.colorScheme.primary
                                )

                                Spacer(
                                    modifier = Modifier.size(14.dp)
                                )

                                Column {
                                    Text(
                                        text = "Mission completed!",
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        text =
                                            "Your photo was successfully verified.",
                                        style =
                                            MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    MissionViewModel.PhotoVerificationState.REJECTED -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector =
                                            Icons.Default.Error,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint =
                                            MaterialTheme.colorScheme.error
                                    )

                                    Spacer(
                                        modifier = Modifier.size(10.dp)
                                    )

                                    Text(
                                        text = "Photo rejected",
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Text(
                                    text =
                                        mission.aiExplanation
                                            ?: "The photo does not satisfy the mission requirements.",
                                    style =
                                        MaterialTheme.typography.bodyMedium
                                )

                                Spacer(
                                    modifier = Modifier.height(14.dp)
                                )

                                Button(
                                    onClick = {
                                        onStartMission(mission.id)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "TRY AGAIN",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    MissionViewModel.PhotoVerificationState.IDLE -> {
                        if (error != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Text(
                                        text = "Photo upload failed",
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    Text(
                                        text = error
                                            ?: "Unknown error",
                                        style =
                                            MaterialTheme.typography.bodyMedium
                                    )

                                    Spacer(
                                        modifier = Modifier.height(14.dp)
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.clearError()
                                            onStartMission(mission.id)
                                        },
                                        modifier =
                                            Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "TRY AGAIN",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "DIFFICULTY",
                            style =
                                MaterialTheme.typography.labelSmall,
                            color =
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.55f
                                ),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        DifficultyBadge(
                            difficulty = mission.difficulty
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "REWARD",
                            style =
                                MaterialTheme.typography.labelSmall,
                            color =
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.55f
                                ),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector =
                                    Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint =
                                    MaterialTheme.colorScheme.primary
                            )

                            Spacer(
                                modifier = Modifier.size(6.dp)
                            )

                            Text(
                                text = "${mission.reward} XP",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "MISSION OBJECTIVE",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color =
                            MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment =
                                Alignment.Center
                        ) {
                            Icon(
                                imageVector =
                                    when (mission.type) {
                                        MissionType.LOCATION ->
                                            Icons.Default.LocationOn

                                        MissionType.ORIENTATION ->
                                            Icons.Default.Navigation

                                        MissionType.PHOTO ->
                                            Icons.Default.PhotoCamera

                                        else ->
                                            Icons.Default.Explore
                                    },
                                contentDescription = null,
                                tint =
                                    MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.size(14.dp)
                    )

                    Column {
                        Text(
                            text =
                                when (mission.type) {
                                    MissionType.LOCATION ->
                                        "Reach the target location"

                                    MissionType.ORIENTATION ->
                                        "Point your phone in the correct direction"

                                    MissionType.PHOTO ->
                                        "Take the required photo"

                                    MissionType.SHAKE ->
                                        "Shake your phone"

                                    MissionType.MOVEMENT ->
                                        "Move with your phone"
                                },
                            style =
                                MaterialTheme.typography.titleMedium,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                when (mission.type) {
                                    MissionType.LOCATION -> {
                                        if (
                                            mission.targetLatitude != null &&
                                            mission.targetLongitude != null
                                        ) {
                                            "Target: %.6f, %.6f".format(
                                                mission.targetLatitude,
                                                mission.targetLongitude
                                            )
                                        } else {
                                            "Reach the designated location"
                                        }
                                    }

                                    MissionType.ORIENTATION -> {
                                        if (
                                            mission.targetOrientation != null
                                        ) {
                                            "Target direction: %.0f°".format(
                                                mission.targetOrientation
                                            )
                                        } else {
                                            "Follow the required direction"
                                        }
                                    }

                                    MissionType.PHOTO ->
                                        "Capture an image to complete this mission"

                                    MissionType.SHAKE ->
                                        "Shake the phone until the mission is completed"

                                    MissionType.MOVEMENT ->
                                        "Move until the mission is completed"
                                },
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.6f
                                )
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            if (
                mission.type != MissionType.PHOTO ||
                photoVerificationState ==
                MissionViewModel.PhotoVerificationState.IDLE
            ) {
                Button(
                    onClick = {
                        if (
                            mission.type ==
                            MissionType.MOVEMENT
                        ) {
                            requestStepPermission = true
                        } else {
                            onStartMission(mission.id)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    enabled = !isUploadingPhoto,
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "START MISSION",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}