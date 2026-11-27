package com.sapienza.geoquest.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.ui.graphics.vector.ImageVector
import com.sapienza.geoquest.domain.model.MissionType

fun missionIcon(
    type: MissionType
): ImageVector {

    return when (type) {

        MissionType.LOCATION ->
            Icons.Default.LocationOn

        MissionType.ORIENTATION ->
            Icons.Default.Navigation

        MissionType.PHOTO ->
            Icons.Default.PhotoCamera

        MissionType.SHAKE ->
            Icons.Default.Vibration

        MissionType.MOVEMENT ->
            Icons.Default.DirectionsWalk
    }
}