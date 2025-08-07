package com.example.cameraman1

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector

class RealtimeAnalyzer(
    private val detector: FaceDetector,
    private val overlay: FaceOverlayView,
    private val previewView: PreviewView,
    private val lensFacing: Int
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage != null) {
            val rotation = image.imageInfo.rotationDegrees
            val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

            detector.process(inputImage)
                .addOnSuccessListener { faces: List<Face> ->
                    overlay.setFaces(
                        faces,
                        previewView.width,
                        previewView.height,
                        lensFacing,
                        rotation
                    )
                }
                .addOnCompleteListener {
                    image.close()
                }
        } else {
            image.close()
        }
    }
}