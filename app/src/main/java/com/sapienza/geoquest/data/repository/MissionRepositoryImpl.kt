package com.sapienza.geoquest.data.repository

import com.sapienza.geoquest.api.GeoQuestApi
import com.sapienza.geoquest.data.dto.request.GenerateMissionsRequestDto
import com.sapienza.geoquest.data.mapper.toDomain
import com.sapienza.geoquest.domain.model.Mission
import com.sapienza.geoquest.domain.repository.MissionRepository
import javax.inject.Inject

class MissionRepositoryImpl @Inject constructor(
    private val api: GeoQuestApi
) : MissionRepository {

    override suspend fun getMissions(
        userId: Long
    ): List<Mission> {
        return api.searchMissions(
            userId = userId
        ).map { it.toDomain() }
    }

    override suspend fun getMission(
        id: Long
    ): Mission {
        return api.getMission(id)
            .toDomain()
    }

    override suspend fun getMissionsByStatus(
        userId: Long,
        status: String
    ): List<Mission> {
        return api.searchMissions(
            userId = userId,
            status = status
        ).map { it.toDomain() }
    }

    override suspend fun getMissionsByDifficulty(
        userId: Long,
        difficulty: String
    ): List<Mission> {
        return api.searchMissions(
            userId = userId,
            difficulty = difficulty
        ).map { it.toDomain() }
    }

    override suspend fun getMissionsByType(
        userId: Long,
        type: String
    ): List<Mission> {
        return api.searchMissions(
            userId = userId,
            type = type
        ).map { it.toDomain() }
    }

    override suspend fun generateMissions(
        userId: Long,
        numberOfMissions: Int,
        difficulty: String,
        latitude: Double?,
        longitude: Double?
    ): List<Mission> {

        return api.generateMissions(
            GenerateMissionsRequestDto(
                userId = userId,
                numberOfMissions = numberOfMissions,
                difficulty = difficulty,
                latitude = latitude,
                longitude = longitude
            )
        ).map { it.toDomain() }
    }

    override suspend fun completeMission(
        id: Long
    ): Mission {
        return api.completeMission(id)
            .toDomain()
    }
}