package com.sapienza.geoquest.api

import com.sapienza.geoquest.data.dto.request.GenerateMissionsRequestDto
import com.sapienza.geoquest.data.dto.request.UserCreateRequestDto
import com.sapienza.geoquest.data.dto.request.UserUpdateRequestDto
import com.sapienza.geoquest.data.dto.response.MissionDto
import com.sapienza.geoquest.data.dto.response.PhotoDto
import com.sapienza.geoquest.data.dto.response.UserDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface GeoQuestApi {

    @GET("api/missions/search")
    suspend fun searchMissions(
        @Query("userId") userId: Long,
        @Query("status") status: String? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("type") type: String? = null
    ): List<MissionDto>

    @GET("api/missions/{id}")
    suspend fun getMission(
        @Path("id") id: Long
    ): MissionDto

    @POST("api/missions/{id}/complete")
    suspend fun completeMission(
        @Path("id") id: Long
    ): MissionDto

    @POST("api/ai/generate")
    suspend fun generateMissions(
        @Body request: GenerateMissionsRequestDto
    ): List<MissionDto>

    @GET("api/photos")
    suspend fun getPhotos(): List<PhotoDto>

    @GET("api/photos/{id}")
    suspend fun getPhoto(
        @Path("id") id: Long
    ): PhotoDto

    @Multipart
    @POST("api/photos/mission/{missionId}")
    suspend fun uploadPhoto(
        @Path("missionId") missionId: Long,
        @Part photo: MultipartBody.Part
    ): PhotoDto

    @DELETE("api/photos/{id}")
    suspend fun deletePhoto(
        @Path("id") id: Long
    )

    @GET("api/users")
    suspend fun getUsers(): List<UserDto>

    @GET("api/users/{id}")
    suspend fun getUser(
        @Path("id") id: Long
    ): UserDto

    @GET("api/users/firebase/{firebaseUid}")
    suspend fun getUserByFirebaseUid(
        @Path("firebaseUid") firebaseUid: String
    ): UserDto

    @POST("api/users")
    suspend fun createUser(
        @Body request: UserCreateRequestDto
    ): UserDto

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: UserUpdateRequestDto
    ): UserDto

    @DELETE("api/users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Long
    )
}
