package com.sapienza.geoquest.data.mapper

import com.sapienza.geoquest.data.dto.response.MissionDto
import com.sapienza.geoquest.domain.model.Difficulty
import com.sapienza.geoquest.domain.model.Mission
import com.sapienza.geoquest.domain.model.MissionStatus
import com.sapienza.geoquest.domain.model.MissionType

fun MissionDto.toDomain(): Mission {
    return Mission(
        id = id,
        title = title,
        description = description,
        type = MissionType.valueOf(type),
        difficulty = Difficulty.valueOf(difficulty),
        reward = reward,
        targetLatitude = targetLatitude,
        targetLongitude = targetLongitude,
        targetOrientation = targetOrientation,
        targetValue = targetValue,
        status = MissionStatus.valueOf(status),
        aiVerified = aiVerified,
        aiConfidence = aiConfidence,
        aiExplanation = aiExplanation
    )
}