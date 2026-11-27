package com.sapienza.geoquest.sensor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class CameraProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun getCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { continuation ->

            val future =
                ProcessCameraProvider.getInstance(context)

            future.addListener(
                {
                    try {
                        continuation.resume(future.get())
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }

    fun createPreview(): Preview {
        return Preview.Builder().build()
    }

    fun createImageCapture(): ImageCapture {
        return ImageCapture.Builder()
            .setCaptureMode(
                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
            )
            .build()
    }

    fun takePhoto(
        imageCapture: ImageCapture,
        outputFile: File,
        onSuccess: (File) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val outputOptions =
            ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {
                    try {
                        val bitmap =
                            BitmapFactory.decodeFile(outputFile.absolutePath)
                                ?: throw IOException("Unable to decode captured image")

                        val maxSize = 640

                        val scale =
                            minOf(
                                maxSize.toFloat() / bitmap.width,
                                maxSize.toFloat() / bitmap.height,
                                1f
                            )

                        val width = (bitmap.width * scale).toInt()
                        val height = (bitmap.height * scale).toInt()

                        val resized =
                            if (scale < 1f) {
                                Bitmap.createScaledBitmap(
                                    bitmap,
                                    width,
                                    height,
                                    true
                                )
                            } else {
                                bitmap
                            }

                        FileOutputStream(outputFile).use { outputStream ->
                            resized.compress(
                                Bitmap.CompressFormat.JPEG,
                                60,
                                outputStream
                            )
                        }

                        if (resized !== bitmap) {
                            resized.recycle()
                        }

                        bitmap.recycle()

                        onSuccess(outputFile)

                    } catch (e: Exception) {
                        onError(e)
                    }
                }

                override fun onError(
                    exception: ImageCaptureException
                ) {
                    onError(exception)
                }
            }
        )
    }
}