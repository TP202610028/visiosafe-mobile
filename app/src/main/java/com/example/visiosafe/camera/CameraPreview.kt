package com.example.visiosafe.camera

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onFaceDetected:(
        FaceMetrics
    )->Unit
){
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,

        factory = {

            val previewView = PreviewView(it)

            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(it)

            cameraProviderFuture.addListener({

                val cameraProvider =
                    cameraProviderFuture.get()

                val preview =
                    Preview.Builder()
                        .build()

                preview.setSurfaceProvider(
                    previewView.surfaceProvider
                )

                val cameraSelector =
                    CameraSelector.DEFAULT_FRONT_CAMERA

                try{
                    cameraProvider.unbindAll()

                    val imageAnalysis=
                        ImageAnalysis
                            .Builder()
                            .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                            )
                            .setOutputImageFormat(
                                ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
                            )
                            .build()
                    imageAnalysis.setAnalyzer(
                        analysisExecutor,
                        FaceAnalyzer(
                            context
                        ) { metrics ->

                            ContextCompat
                                .getMainExecutor(context)
                                .execute {
                                    onFaceDetected(metrics)
                                }
                        }
                    )

                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )

                }
                catch(e: Exception){
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(it))
            previewView
        }

    )
}