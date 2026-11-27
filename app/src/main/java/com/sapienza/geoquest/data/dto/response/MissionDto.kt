package com.sapienza.geoquest.data.dto.response

data class MissionDto(
    val id: Long,
    val title: String,
    val description: String,
    val type: String,
    val difficulty: String,
    val reward: Int,
    val targetLatitude: Double?,
    val targetLongitude: Double?,
    val targetOrientation: Double?,
    val targetValue: Int?,
    val status: String,
    val aiVerified: Boolean?,
    val aiConfidence: Double?,
    val aiExplanation: String?,
    val createdAt: String,
)