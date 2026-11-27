package com.sapienza.geoquest.sensor.model

data class MovementData(
    val isMoving: Boolean,
    val acceleration: Float,
    val steps: Int
)