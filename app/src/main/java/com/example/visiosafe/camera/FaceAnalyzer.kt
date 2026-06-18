package com.example.visiosafe.camera

import android.content.Context
import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.framework.image.MediaImageBuilder
import com.example.visiosafe.camera.utils.calculateEAR
import com.example.visiosafe.camera.utils.calculateMAR

@OptIn(ExperimentalGetImage::class)
class FaceAnalyzer(
    context: Context,
    private val onFaceDetected:(
        FaceMetrics
    )->Unit
): ImageAnalysis.Analyzer {

    private val detector: FaceLandmarker

    init {

        val options =
            FaceLandmarker.FaceLandmarkerOptions
                .builder()
                .setBaseOptions(
                    BaseOptions.builder()
                        .setModelAssetPath(
                            "face_landmarker.task"
                        )
                        .build()
                )
                .setNumFaces(1)
                .setRunningMode(
                    RunningMode.LIVE_STREAM
                )
                .setMinFaceDetectionConfidence(0.4f)
                .setMinFacePresenceConfidence(0.4f)
                .setMinTrackingConfidence(0.4f)
                .setResultListener { result, _ ->

                    Log.d(
                        "FaceAnalyzer",
                        "Caras: ${result.faceLandmarks().size}"
                    )

                    val detected =
                        result.faceLandmarks()
                            .isNotEmpty()

                    if(detected){
                        val landmarks= result.faceLandmarks()[0]
                        val nose= landmarks[1]
                        val leftEyePoints =
                            FaceLandmarkIndices.LEFT_EYE
                                .map{
                                    Pair(
                                        landmarks[it].x(),
                                        landmarks[it].y()
                                    )
                                }
                        val rightEyePoints =
                            FaceLandmarkIndices.RIGHT_EYE
                                .map{
                                    Pair(
                                        landmarks[it].x(),
                                        landmarks[it].y()
                                    )
                                }
                        val mouthPoints =
                            FaceLandmarkIndices.MOUTH
                                .map{

                                    Pair(
                                        landmarks[it].x(),
                                        landmarks[it].y()
                                    )

                                }
                        val leftEAR =
                            calculateEAR(
                                leftEyePoints
                            )
                        val rightEAR =
                            calculateEAR(
                                rightEyePoints
                            )
                        val ear =
                            (
                                    leftEAR +
                                            rightEAR
                                    ) / 2f
                        val mar =
                            calculateMAR(
                                mouthPoints
                            )
                        onFaceDetected(
                            FaceMetrics(
                                detected = true,
                                centerX = nose.x(),
                                centerY = nose.y(),
                                ear = ear,
                                mar = mar
                            )
                        )

                    }else{
                        onFaceDetected(
                            FaceMetrics(
                                detected = false,
                                centerX = 0f,
                                centerY = 0f,
                                ear = 0f,
                                mar = 0f
                            )
                        )
                    }
                }
                .setErrorListener {
                    Log.e(
                        "FaceAnalyzer",
                        it.message ?: "Error"
                    )
                }
                .build()
        detector =
            FaceLandmarker.createFromOptions(
                context,
                options
            )
    }

    @ExperimentalGetImage
    override fun analyze(
        image: ImageProxy
    ){
        val mediaImage=image.image

        if(mediaImage!=null){
            try{
                val mpImage=
                    MediaImageBuilder(
                        mediaImage
                    ).build()

                detector.detectAsync(
                    mpImage,
                    System.currentTimeMillis()
                )
            }
            catch(e:Exception){
                Log.e(
                    "FaceAnalyzer",
                    e.message ?: "Error"
                )
            }
        }
        image.close()
    }
}