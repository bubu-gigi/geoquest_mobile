package com.sapienza.geoquest.data.dto.response

data class UserDto(
    val id: Long,
    val firebaseUid: String,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val profileImageUrl: String?,
    val experiencePoints: Int,
    val completedMissions: Int,
    val createdAt: String
)