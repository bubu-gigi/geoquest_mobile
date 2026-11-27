package com.sapienza.geoquest.data.dto.request

data class UserUpdateRequestDto(
    val username: String,
    val firstName: String,
    val lastName: String,
    val profileImageUrl: String? = null
)