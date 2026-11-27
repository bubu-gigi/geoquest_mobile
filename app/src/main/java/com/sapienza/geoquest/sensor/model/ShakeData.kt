package com.sapienza.geoquest.sensor.model

data class ShakeData(
    val isShaking: Boolean,
    val acceleration: Float,
    val shakes: Int
)