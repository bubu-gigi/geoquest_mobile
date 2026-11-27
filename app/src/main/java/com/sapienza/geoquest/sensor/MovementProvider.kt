package com.sapienza.geoquest.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.sapienza.geoquest.sensor.model.MovementData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovementProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun getMovementUpdates(): Flow<MovementData> = callbackFlow {

        val sensorManager =
            context.getSystemService(
                Context.SENSOR_SERVICE
            ) as SensorManager

        val stepSensor =
            sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_DETECTOR
            )

        if (stepSensor == null) {
            close(
                IllegalStateException(
                    "Step detector sensor not available"
                )
            )
            return@callbackFlow
        }

        var steps = 0

        val sensorListener =
            object : SensorEventListener {

                override fun onSensorChanged(
                    event: SensorEvent
                ) {

                    if (
                        event.sensor.type ==
                        Sensor.TYPE_STEP_DETECTOR
                    ) {

                        steps++

                        trySend(
                            MovementData(
                                isMoving = true,
                                acceleration = 0f,
                                steps = steps
                            )
                        )
                    }
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                }
            }

        val registered =
            sensorManager.registerListener(
                sensorListener,
                stepSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )

        if (!registered) {
            close(
                IllegalStateException(
                    "Unable to register step detector"
                )
            )
            return@callbackFlow
        }

        awaitClose {
            sensorManager.unregisterListener(
                sensorListener
            )
        }
    }
}