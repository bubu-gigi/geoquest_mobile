package com.sapienza.geoquest.domain.repository

import com.sapienza.geoquest.domain.model.Photo
import java.io.File

interface PhotoRepository {

    suspend fun getPhotos(): List<Photo>

    suspend fun getPhoto(
        id: Long
    ): Photo

    suspend fun uploadPhoto(
        missionId: Long,
        file: File
    ): Photo
}