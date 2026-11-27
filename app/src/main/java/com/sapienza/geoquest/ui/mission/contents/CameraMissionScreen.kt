package com.sapienza.geoquest.ui.mission.contents

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sapienza.geoquest.sensor.CameraProvider
import java.io.File

@Composable
fun CameraMissionScreen(
    cameraProvider: CameraProvider,
    isUploading: Boolean,
    onPhotoTaken: (File) -> Unit,
    onError: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var previewView by remember {
        mutableStateOf<PreviewView?>(null)
    }

    var imageCapture by remember {
        mutableStateOf<ImageCapture?>(null)
    }

    /*
     * Serve per evitare di chiamare onError più volte
     * durante una eventuale ricomposizione.
     */
    var cameraInitialized by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),

            factory = {
                PreviewView(it).apply {

                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    scaleType =
                        PreviewView.ScaleType.FILL_CENTER
                }
            },

            update = {
                previewView = it
            }
        )

        IconButton(
            onClick = {
                Log.d(
                    "GeoQuestCamera",
                    "Back pressed - releasing camera"
                )

                onBack()
            },

            modifier = Modifier.align(
                Alignment.TopStart
            )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }

        FloatingActionButton(
            onClick = {

                if (isUploading) {
                    Log.d(
                        "GeoQuestCamera",
                        "Capture ignored - upload already running"
                    )

                    return@FloatingActionButton
                }

                val capture =
                    imageCapture
                        ?: run {

                            Log.e(
                                "GeoQuestCamera",
                                "Capture requested but camera is not ready"
                            )

                            onError(
                                "Camera is not ready."
                            )

                            return@FloatingActionButton
                        }

                val file = File(
                    context.cacheDir,
                    "mission_${System.currentTimeMillis()}.jpg"
                )

                Log.d(
                    "GeoQuestCamera",
                    "Starting photo capture"
                )

                Log.d(
                    "GeoQuestCamera",
                    "Output path=${file.absolutePath}"
                )

                cameraProvider.takePhoto(
                    imageCapture = capture,
                    outputFile = file,

                    onSuccess = { photo ->

                        Log.d(
                            "GeoQuestCamera",
                            "Photo captured successfully"
                        )

                        Log.d(
                            "GeoQuestCamera",
                            "Photo path=${photo.absolutePath}"
                        )

                        Log.d(
                            "GeoQuestCamera",
                            "Photo exists=${photo.exists()}"
                        )

                        Log.d(
                            "GeoQuestCamera",
                            "Photo size=${photo.length()} bytes"
                        )

                        /*
                         * PhotoMissionContent farà:
                         *
                         * 1. uploadPhoto()
                         * 2. onBack()
                         *
                         * Il ViewModel continua il lavoro anche
                         * dopo che questa schermata viene distrutta.
                         */
                        onPhotoTaken(photo)
                    },

                    onError = { exception ->

                        Log.e(
                            "GeoQuestCamera",
                            "Photo capture failed",
                            exception
                        )

                        onError(
                            "Unable to capture the photo."
                        )
                    }
                )
            },

            modifier = Modifier.align(
                Alignment.BottomCenter
            )
        ) {

            if (isUploading) {

                CircularProgressIndicator()

            } else {

                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Take photo"
                )
            }
        }
    }

    /*
     * Inizializzazione CameraX.
     */
    LaunchedEffect(
        previewView,
        lifecycleOwner
    ) {

        val preview =
            previewView
                ?: return@LaunchedEffect

        if (cameraInitialized) {
            return@LaunchedEffect
        }

        Log.d(
            "GeoQuestCamera",
            "Initializing camera..."
        )

        try {

            /*
             * NON sovrascriviamo cameraProvider.
             *
             * Questo è il ProcessCameraProvider di CameraX.
             */
            val processCameraProvider =
                cameraProvider.getCameraProvider()

            val cameraPreview =
                cameraProvider.createPreview()

            val capture =
                cameraProvider.createImageCapture()

            /*
             * Rimuove eventuali use case precedenti.
             */
            processCameraProvider.unbindAll()

            /*
             * Collega Preview + ImageCapture al lifecycle.
             */
            processCameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                cameraPreview,
                capture
            )

            cameraPreview.setSurfaceProvider(
                preview.surfaceProvider
            )

            imageCapture = capture
            cameraInitialized = true

            Log.d(
                "GeoQuestCamera",
                "Camera initialized successfully"
            )

        } catch (e: Exception) {

            Log.e(
                "GeoQuestCamera",
                "Unable to initialize camera",
                e
            )

            imageCapture = null

        }
    }

    /*
     * Quando la schermata viene rimossa dalla composizione:
     *
     * CameraX viene immediatamente rilasciata.
     */
    DisposableEffect(lifecycleOwner) {

        onDispose {

            Log.d(
                "GeoQuestCamera",
                "CameraMissionScreen disposed"
            )

            try {

                val processCameraProvider =
                    ProcessCameraProvider.getInstance(context).get()

                processCameraProvider.unbindAll()

                Log.d(
                    "GeoQuestCamera",
                    "Camera unbound successfully"
                )

            } catch (e: Exception) {

                Log.e(
                    "GeoQuestCamera",
                    "Error while releasing camera",
                    e
                )
            }

            imageCapture = null
        }
    }
}