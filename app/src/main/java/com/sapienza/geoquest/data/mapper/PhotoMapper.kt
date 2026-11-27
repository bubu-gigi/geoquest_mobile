package com.sapienza.geoquest.data.mapper

import com.sapienza.geoquest.data.dto.response.PhotoDto
import com.sapienza.geoquest.domain.model.Photo

fun PhotoDto.toDomain(): Photo {
    return Photo(
        id = id,
        missionId = missionId,
        storageUrl = storageUrl,
        capturedAt = capturedAt,
        createdAt = createdAt
    )
}