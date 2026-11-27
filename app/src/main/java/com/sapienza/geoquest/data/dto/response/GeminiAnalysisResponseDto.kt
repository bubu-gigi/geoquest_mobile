package com.sapienza.geoquest.data.dto.response

data class GeminiAnalysisResponseDto(
    val verified: Boolean,
    val confidence: Double,
    val explanation: String
)