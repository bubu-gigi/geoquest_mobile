package com.sapienza.geoquest.data.repository

import com.sapienza.geoquest.api.GeoQuestApi
import com.sapienza.geoquest.data.dto.request.UserCreateRequestDto
import com.sapienza.geoquest.data.dto.request.UserUpdateRequestDto
import com.sapienza.geoquest.data.mapper.toDomain
import com.sapienza.geoquest.domain.model.User
import com.sapienza.geoquest.domain.repository.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val api: GeoQuestApi
) : UserRepository {

    override suspend fun getUsers(): List<User> {
        return api.getUsers()
            .map { it.toDomain() }
    }

    override suspend fun getUser(id: Long): User {
        return api.getUser(id)
            .toDomain()
    }

    override suspend fun getUserByFirebaseUid(
        firebaseUid: String
    ): User {
        return api.getUserByFirebaseUid(firebaseUid)
            .toDomain()
    }

    override suspend fun createUser(
        user: UserCreateRequestDto
    ): User {
        return api.createUser(user)
            .toDomain()
    }

    override suspend fun updateUser(
        id: Long,
        user: UserUpdateRequestDto
    ): User {
        return api.updateUser(
            id = id,
            request = user
        ).toDomain()
    }

    override suspend fun deleteUser(
        id: Long
    ) {
        api.deleteUser(id)
    }
}