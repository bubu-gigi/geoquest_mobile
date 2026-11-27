package com.sapienza.geoquest.validator

import android.location.Location
import com.sapienza.geoquest.domain.model.Mission
import com.sapienza.geoquest.domain.model.MissionType
import javax.inject.Inject

class MissionValidator @Inject constructor() {

    fun isCompleted(
        mission: Mission,
        latitude: Double,
        longitude: Double
    ): Boolean {

        if (mission.type != MissionType.LOCATION) {
            return false
        }

        val targetLatitude =
            mission.targetLatitude ?: return false

        val targetLongitude =
            mission.targetLongitude ?: return false

        val results = FloatArray(1)

        Location.distanceBetween(
            latitude,
            longitude,
            targetLatitude,
            targetLongitude,
            results
        )

        val distance = results[0].toDouble()

        return distance <= 50.0
    }

    fun distanceToTarget(
        mission: Mission,
        latitude: Double,
        longitude: Double
    ): Double {

        val targetLatitude =
            mission.targetLatitude ?: return Double.MAX_VALUE

        val targetLongitude =
            mission.targetLongitude ?: return Double.MAX_VALUE

        val results = FloatArray(1)

        Location.distanceBetween(
            latitude,
            longitude,
            targetLatitude,
            targetLongitude,
            results
        )

        return results[0].toDouble()
    }
}