package com.sapienza.geoquest.domain.repository

import com.sapienza.geoquest.domain.model.Mission

interface MissionRepository {

    suspend fun getMissions(
        userId: Long
    ): List<Mission>

    suspend fun getMission(
        id: Long
    ): Mission

    suspend fun getMissionsByStatus(
        userId: Long,
        status: String
    ): List<Mission>

    suspend fun getMissionsByDifficulty(
        userId: Long,
        difficulty: String
    ): List<Mission>

    suspend fun getMissionsByType(
        userId: Long,
        type: String
    ): List<Mission>

    suspend fun generateMissions(
        userId: Long,
        numberOfMissions: Int,
        difficulty: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): List<Mission>

    suspend fun completeMission(
        id: Long
    ): Mission
}