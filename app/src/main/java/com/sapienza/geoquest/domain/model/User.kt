package com.sapienza.geoquest.domain.model

data class User(
    val id: Long,
    val firebaseUid: String,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val profileImageUrl: String?,
    val experiencePoints: Int,
    val completedMissions: Int
)