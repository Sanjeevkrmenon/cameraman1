package com.example.cameraman1

import android.content.Context
import android.widget.ImageView
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.face.FaceDetection
import java.util.concurrent.Executor

class PreviewController(
    val context: Context,
    val previewView: PreviewView,
    val overlay: FaceOverlayView,
    val executor: Executor,
    val onLensUpdate: (Int) -> Unit,
) {
    private var processCameraProvider: ProcessCameraProvider? = null
    private var lensFacing = CameraSelector.LENS_FACING_BACK

    fun start(lensFacing: Int) {
        this.lensFacing = lensFacing
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            processCameraProvider = cameraProviderFuture.get()
            processCameraProvider?.unbindAll()

            // Build CameraX preview use case
            val preview = Preview.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                .build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }

            val analyzer = ImageAnalysis.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                .build()
                .apply {
                    val detector = FaceDetection.getClient()
                    setAnalyzer(
                        executor,
                        RealtimeAnalyzer(
                            detector,
                            overlay,
                            previewView,
                            this@PreviewController.lensFacing  // pass lensFacing!
                        )
                    )
                }

            val selector = CameraSelector.Builder()
                .requireLensFacing(this.lensFacing)
                .build()

            processCameraProvider?.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                selector,
                preview,
                analyzer
            )
            onLensUpdate(this.lensFacing)
        }, ContextCompat.getMainExecutor(context))
    }

    fun freezePreviewFrame(resultImage: ImageView?) {
        val bitmap = previewView.bitmap ?: return
        resultImage?.setImageBitmap(bitmap)
    }

    fun resume() {
        // Optionally unfreeze overlays/resultImage
    }
    fun shutdown() {
        processCameraProvider?.unbindAll()
    }
}