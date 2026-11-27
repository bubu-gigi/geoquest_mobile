package com.sapienza.geoquest.ui.mission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.sapienza.geoquest.ui.components.LeaderboardPreview
import com.sapienza.geoquest.ui.components.MissionCard
import com.sapienza.geoquest.ui.components.StatCard
import com.sapienza.geoquest.ui.permission.LocationPermission
import com.sapienza.geoquest.viewmodel.MissionViewModel

@Composable
fun MissionListScreen(
    onMissionClick: (Long) -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onViewLeaderboard: () -> Unit,
    viewModel: MissionViewModel = hiltViewModel()
) {

    val missions by
    viewModel.filteredMissions.collectAsState()

    val allMissions by
    viewModel.missions.collectAsState()

    val completedMissionIds by
    viewModel.completedMissionIds.collectAsState()

    val missionFilter by
    viewModel.missionFilter.collectAsState()

    val userXp by
    viewModel.userXp.collectAsState()

    val completedMissions by
    viewModel.completedMissions.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val isGenerating by
    viewModel.isGenerating.collectAsState()

    val error by
    viewModel.error.collectAsState()

    val leaderboard by
    viewModel.leaderboard.collectAsState()

    var profileMenuExpanded by remember {
        mutableStateOf(false)
    }

    var filterMenuExpanded by remember {
        mutableStateOf(false)
    }

    LocationPermission(
        onPermissionGranted = {
            println("LOCATION PERMISSION: GRANTED")
        }
    )

    LaunchedEffect(Unit) {
        viewModel.loadMissions()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 32.dp,
                    bottom = 16.dp
                )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        text = "GEOQUEST",
                        style =
                            MaterialTheme.typography.labelLarge,
                        color =
                            MaterialTheme.colorScheme.primary,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Explore the world.",
                        style =
                            MaterialTheme.typography.headlineMedium,
                        fontWeight =
                            FontWeight.Bold
                    )
                }

                Box {

                    Surface(
                        modifier =
                            Modifier.size(48.dp),
                        shape =
                            RoundedCornerShape(16.dp),
                        color =
                            MaterialTheme.colorScheme.primaryContainer
                    ) {

                        Box(
                            contentAlignment =
                                Alignment.Center
                        ) {

                            IconButton(
                                onClick = {
                                    profileMenuExpanded = true
                                }
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.AccountCircle,
                                    contentDescription =
                                        "Profile",
                                    tint =
                                        MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded =
                            profileMenuExpanded,
                        onDismissRequest = {
                            profileMenuExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Edit Profile")
                            },
                            onClick = {
                                profileMenuExpanded = false
                                onEditProfile()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Logout",
                                    color =
                                        MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                profileMenuExpanded = false
                                onLogout()
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Complete missions and earn XP.",
                style =
                    MaterialTheme.typography.bodyLarge,
                color =
                    MaterialTheme.colorScheme.onBackground
                        .copy(alpha = 0.65f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            StatCard(
                modifier =
                    Modifier.weight(1f),
                icon =
                    Icons.Default.Star,
                value =
                    "$userXp",
                label =
                    "XP"
            )

            StatCard(
                modifier =
                    Modifier.weight(1f),
                icon =
                    Icons.Default.Explore,
                value =
                    "${allMissions.size}",
                label =
                    "Missions"
            )

            StatCard(
                modifier =
                    Modifier.weight(1f),
                icon =
                    Icons.Default.Navigation,
                value =
                    "$completedMissions",
                label =
                    "Completed"
            )
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )

        LeaderboardPreview(
            users = leaderboard,
            onViewLeaderboard = onViewLeaderboard
        )

        Spacer(
            modifier = Modifier.height(28.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Available Missions",
                style =
                    MaterialTheme.typography.titleLarge,
                fontWeight =
                    FontWeight.Bold
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                if (
                    allMissions.count {
                        it.status.name != "COMPLETED"
                    } <= 15
                ) {
                    Button(
                        onClick = {
                            viewModel.generateMissions()
                        },
                        enabled = !isGenerating,
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    ) {
                        Text(
                            text =
                                if (isGenerating) {
                                    "Generating..."
                                } else {
                                    "New Missions"
                                }
                        )
                    }
                }

                Box {

                    IconButton(
                        onClick = {
                            filterMenuExpanded = true
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Tune,
                            contentDescription =
                                "Filter",
                            tint =
                                MaterialTheme.colorScheme
                                    .onBackground
                                    .copy(alpha = 0.6f)
                        )
                    }

                    DropdownMenu(
                        expanded =
                            filterMenuExpanded,
                        onDismissRequest = {
                            filterMenuExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text =
                                        if (
                                            missionFilter ==
                                            MissionViewModel.MissionFilter.ALL
                                        ) {
                                            "✓ All"
                                        } else {
                                            "All"
                                        }
                                )
                            },
                            onClick = {

                                viewModel.setMissionFilter(
                                    MissionViewModel.MissionFilter.ALL
                                )

                                filterMenuExpanded = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text =
                                        if (
                                            missionFilter ==
                                            MissionViewModel.MissionFilter.TODO
                                        ) {
                                            "✓ To Do"
                                        } else {
                                            "To Do"
                                        }
                                )
                            },
                            onClick = {

                                viewModel.setMissionFilter(
                                    MissionViewModel.MissionFilter.TODO
                                )

                                filterMenuExpanded = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text =
                                        if (
                                            missionFilter ==
                                            MissionViewModel.MissionFilter.COMPLETED
                                        ) {
                                            "✓ Completed"
                                        } else {
                                            "Completed"
                                        }
                                )
                            },
                            onClick = {

                                viewModel.setMissionFilter(
                                    MissionViewModel.MissionFilter.COMPLETED
                                )

                                filterMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text =
                when (missionFilter) {

                    MissionViewModel.MissionFilter.ALL ->
                        "All missions"

                    MissionViewModel.MissionFilter.TODO ->
                        "Missions to complete"

                    MissionViewModel.MissionFilter.COMPLETED ->
                        "Completed missions"
                },
            modifier =
                Modifier.padding(horizontal = 24.dp),
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.onBackground
                    .copy(alpha = 0.55f)
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        when {

            isLoading || isGenerating -> {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator()

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Text(
                            text =
                                if (isGenerating) {
                                    "Generating new missions..."
                                } else {
                                    "Loading missions..."
                                },
                            color =
                                MaterialTheme.colorScheme
                                    .onBackground
                                    .copy(alpha = 0.65f)
                        )
                    }
                }
            }

            error != null -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Errore: $error",
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Button(
                            onClick = {
                                viewModel.loadMissions()
                            }
                        ) {

                            Text("RETRY")
                        }
                    }
                }
            }

            missions.isEmpty() -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Explore,
                            contentDescription =
                                null,
                            modifier =
                                Modifier.size(56.dp),
                            tint =
                                MaterialTheme.colorScheme.primary
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            text =
                                when (missionFilter) {

                                    MissionViewModel.MissionFilter.ALL ->
                                        "No missions available"

                                    MissionViewModel.MissionFilter.TODO ->
                                        "No missions to complete"

                                    MissionViewModel.MissionFilter.COMPLETED ->
                                        "No completed missions"
                                },
                            style =
                                MaterialTheme.typography.titleMedium,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                when (missionFilter) {

                                    MissionViewModel.MissionFilter.ALL ->
                                        "New missions will be generated automatically."

                                    MissionViewModel.MissionFilter.TODO ->
                                        "New missions will be generated automatically."

                                    MissionViewModel.MissionFilter.COMPLETED ->
                                        "Complete a mission to see it here."
                                },
                            color =
                                MaterialTheme.colorScheme
                                    .onBackground
                                    .copy(alpha = 0.6f)
                        )
                    }
                }
            }

            else -> {

                LazyColumn(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            start = 24.dp,
                            end = 24.dp,
                            bottom = 32.dp
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    items(
                        items = missions,
                        key = {
                            it.id
                        }
                    ) { mission ->

                        val isCompleted =
                            mission.id in
                                    completedMissionIds

                        MissionCard(
                            mission = mission,
                            isCompleted = isCompleted,
                            onClick = {
                                onMissionClick(mission.id)
                            }
                        )
                    }
                }
            }
        }
    }
}