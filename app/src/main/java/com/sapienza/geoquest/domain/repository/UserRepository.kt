package com.sapienza.geoquest.domain.repository

import com.sapienza.geoquest.data.dto.request.UserCreateRequestDto
import com.sapienza.geoquest.data.dto.request.UserUpdateRequestDto
import com.sapienza.geoquest.domain.model.User

interface UserRepository {

    suspend fun getUsers(): List<User>

    suspend fun getUser(id: Long): User

    suspend fun getUserByFirebaseUid(
        firebaseUid: String
    ): User

    suspend fun createUser(
        user: UserCreateRequestDto
    ): User

    suspend fun updateUser(
        id: Long,
        user: UserUpdateRequestDto
    ): User

    suspend fun deleteUser(
        id: Long
    )
}