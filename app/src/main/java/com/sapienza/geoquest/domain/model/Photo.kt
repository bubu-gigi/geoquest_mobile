package com.sapienza.geoquest.domain.model

data class Photo(
    val id: Long,
    val missionId: Long,
    val storageUrl: String,
    val capturedAt: String,
    val createdAt: String
)