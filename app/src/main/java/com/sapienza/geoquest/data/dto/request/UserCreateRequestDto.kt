package com.sapienza.geoquest.data.dto.request

data class UserCreateRequestDto(
    val firebaseUid: String,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val profileImageUrl: String? = null
)
