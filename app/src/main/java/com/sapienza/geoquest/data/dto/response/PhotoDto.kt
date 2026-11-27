package com.sapienza.geoquest.data.dto.response

data class PhotoDto(
    val id: Long,
    val missionId: Long,
    val storageUrl: String,
    val capturedAt: String,
    val createdAt: String
)