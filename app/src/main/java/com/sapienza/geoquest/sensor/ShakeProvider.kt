package com.sapienza.geoquest.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.sapienza.geoquest.sensor.model.ShakeData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class ShakeProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun getShakeUpdates(): Flow<ShakeData> = callbackFlow {

        val sensorManager =
            context.getSystemService(
                Context.SENSOR_SERVICE
            ) as SensorManager

        val accelerometer =
            sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER
            )

        if (accelerometer == null) {
            close()
            return@callbackFlow
        }

        var shakes = 0
        var wasAboveThreshold = false
        var lastShakeTime = 0L

        val sensorListener =
            object : SensorEventListener {

                override fun onSensorChanged(
                    event: SensorEvent
                ) {

                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    val acceleration =
                        sqrt(
                            x * x +
                                    y * y +
                                    z * z
                        )

                    val threshold = 15f
                    val now =
                        System.currentTimeMillis()

                    val isShaking =
                        acceleration > threshold

                    if (
                        isShaking &&
                        !wasAboveThreshold &&
                        now - lastShakeTime > 400
                    ) {
                        shakes++
                        lastShakeTime = now
                    }

                    wasAboveThreshold =
                        isShaking

                    trySend(
                        ShakeData(
                            isShaking = isShaking,
                            acceleration = acceleration,
                            shakes = shakes
                        )
                    )
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                }
            }

        sensorManager.registerListener(
            sensorListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        )

        awaitClose {
            sensorManager.unregisterListener(
                sensorListener
            )
        }
    }
}