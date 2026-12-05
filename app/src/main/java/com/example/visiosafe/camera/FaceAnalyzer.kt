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
import com.example.visiosafe.camera.utils.calculateHeadPose
import android.os.SystemClock
import com.example.visiosafe.camera.utils.extractRotationFromFaceMatrix

@OptIn(ExperimentalGetImage::class)
class FaceAnalyzer(
    context: Context,
    private val onFaceDetected:(
        FaceMetrics
    )->Unit
): ImageAnalysis.Analyzer {
    private var lastMatrixLogAt = 0L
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
                .setOutputFacialTransformationMatrixes(true)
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
                        val faceMatrix = result
                            .facialTransformationMatrixes()
                            .orElse(emptyList())
                            .firstOrNull()
                        val faceMatrixValues = faceMatrix?.toList() ?: emptyList()
                        val matrixRotation = faceMatrix?.let {
                            extractRotationFromFaceMatrix(it)
                        }
                        val nose= landmarks[1]
                        val leftEyePoints = FaceLandmarkIndices.LEFT_EYE.map {
                            Pair(landmarks[it].x(), landmarks[it].y())
                        }
                        val rightEyePoints = FaceLandmarkIndices.RIGHT_EYE.map {
                            Pair(landmarks[it].x(), landmarks[it].y())
                        }
                        val mouthPoints = FaceLandmarkIndices.MOUTH.map {
                            Pair(landmarks[it].x(), landmarks[it].y())
                        }
                        val leftEAR = calculateEAR(leftEyePoints)
                        val rightEAR = calculateEAR(rightEyePoints)
                        val ear = (leftEAR + rightEAR) / 2f
                        val mar = calculateMAR(mouthPoints)
                        val headPose = calculateHeadPose(
                            nose = Pair(
                                landmarks[FaceLandmarkIndices.NOSE_TIP].x(),
                                landmarks[FaceLandmarkIndices.NOSE_TIP].y()
                            ),
                            leftEyeOuter = Pair(
                                landmarks[FaceLandmarkIndices.LEFT_EYE_OUTER].x(),
                                landmarks[FaceLandmarkIndices.LEFT_EYE_OUTER].y()
                            ),
                            rightEyeOuter = Pair(
                                landmarks[FaceLandmarkIndices.RIGHT_EYE_OUTER].x(),
                                landmarks[FaceLandmarkIndices.RIGHT_EYE_OUTER].y()
                            ),
                            mouthLeft = Pair(
                                landmarks[FaceLandmarkIndices.MOUTH_LEFT].x(),
                                landmarks[FaceLandmarkIndices.MOUTH_LEFT].y()
                            ),
                            mouthRight = Pair(
                                landmarks[FaceLandmarkIndices.MOUTH_RIGHT].x(),
                                landmarks[FaceLandmarkIndices.MOUTH_RIGHT].y()
                            ),
                            chin = Pair(
                                landmarks[FaceLandmarkIndices.CHIN].x(),
                                landmarks[FaceLandmarkIndices.CHIN].y()
                            )
                        )
                        val now = SystemClock.elapsedRealtime()

                        if (
                            matrixRotation != null &&
                            now - lastMatrixLogAt >= 500L
                        ) {
                            Log.d(
                                "MatrixPose",
                                """
                                    X: ${"%.1f".format(matrixRotation.rotationX)}
                                    Y: ${"%.1f".format(matrixRotation.rotationY)}
                                    Z: ${"%.1f".format(matrixRotation.rotationZ)}
                                    """.trimIndent()
                            )
                            lastMatrixLogAt = now
                        }
                        onFaceDetected(
                            FaceMetrics(
                                detected = true,
                                centerX = nose.x(),
                                centerY = nose.y(),
                                ear = ear,
                                mar = mar,
                                yaw = headPose.yaw,
                                pitch = headPose.pitch,
                                roll = headPose.roll,
                                faceMatrix = faceMatrixValues
                            )
                        )

                    }else{
                        onFaceDetected(
                            FaceMetrics(
                                detected = false,
                                centerX = 0f,
                                centerY = 0f,
                                ear = 0f,
                                mar = 0f,
                                yaw = 0f,
                                pitch = 0f,
                                roll = 0f,
                                faceMatrix = emptyList()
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

        fun close() {
            detector.close()
        }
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
                    SystemClock.uptimeMillis()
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