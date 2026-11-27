package com.sapienza.geoquest.data.repository

import com.sapienza.geoquest.api.GeoQuestApi
import com.sapienza.geoquest.data.mapper.toDomain
import com.sapienza.geoquest.domain.model.Photo
import com.sapienza.geoquest.domain.repository.PhotoRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class PhotoRepositoryImpl @Inject constructor(
    private val api: GeoQuestApi
) : PhotoRepository {

    override suspend fun getPhotos(): List<Photo> {
        return api.getPhotos()
            .map { it.toDomain() }
    }

    override suspend fun getPhoto(
        id: Long
    ): Photo {
        return api.getPhoto(id)
            .toDomain()
    }

    override suspend fun uploadPhoto(
        missionId: Long,
        file: File
    ): Photo {

        val requestFile = file.asRequestBody(
            "image/*".toMediaType()
        )

        val multipartBody =
            MultipartBody.Part.createFormData(
                name = "photo",
                filename = file.name,
                body = requestFile
            )

        return api.uploadPhoto(
            missionId = missionId,
            photo = multipartBody
        ).toDomain()
    }
}