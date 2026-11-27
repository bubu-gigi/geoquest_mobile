package com.sapienza.geoquest.domain.model

data class Mission(
    val id: Long,
    val title: String,
    val description: String,
    val type: MissionType,
    val difficulty: Difficulty,
    val reward: Int,
    val targetLatitude: Double?,
    val targetLongitude: Double?,
    val targetOrientation: Double?,
    val targetValue: Int?,
    val status: MissionStatus,
    val aiVerified: Boolean?,
    val aiConfidence: Double?,
    val aiExplanation: String?
)