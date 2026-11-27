package com.sapienza.geoquest.data.mapper

import com.sapienza.geoquest.data.dto.response.UserDto
import com.sapienza.geoquest.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        firebaseUid = firebaseUid,
        username = username,
        email = email,
        firstName = firstName,
        lastName = lastName,
        profileImageUrl = profileImageUrl,
        experiencePoints = experiencePoints,
        completedMissions = completedMissions
    )
}