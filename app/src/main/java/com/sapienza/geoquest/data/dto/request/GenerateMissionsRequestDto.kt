package com.sapienza.geoquest.data.dto.request

data class GenerateMissionsRequestDto(
    val userId: Long,
    val numberOfMissions: Int,
    val difficulty: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)