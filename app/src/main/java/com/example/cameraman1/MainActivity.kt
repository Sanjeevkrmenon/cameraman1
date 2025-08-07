package com.example.cameraman1

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var faceOverlay: FaceOverlayView
    private lateinit var shutterButton: Button
    private lateinit var switchCameraButton: Button
    private lateinit var resultImage: ImageView

    private var lensFacing = CameraSelector.LENS_FACING_BACK
    private var cameraProvider: ProcessCameraProvider? = null
    private var previewController: PreviewController? = null
    private var proShotController: ProShotController? = null

    private val analysisExecutor by lazy { Executors.newSingleThreadExecutor() }
    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) initCamera()
        else Toast.makeText(this, "Camera permission required", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.previewView)
        faceOverlay = findViewById(R.id.faceOverlay)
        shutterButton = findViewById(R.id.btnShutter)
        switchCameraButton = findViewById(R.id.btnSwitchCamera)
        resultImage = findViewById(R.id.resultImage)

        shutterButton.setOnClickListener { shootProBurst() }
        switchCameraButton.setOnClickListener { switchLens() }

        // Request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED)
            initCamera()
        else
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun initCamera() {
        previewController = PreviewController(
            this, previewView, faceOverlay, analysisExecutor
        ) { newLensFacing -> lensFacing = newLensFacing }
        previewController?.start(lensFacing)
    }

    private fun switchLens() {
        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK)
            CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
        previewController?.start(lensFacing)
    }

    private fun shootProBurst() {
        // 1: freeze preview UI for UX continuity
        previewController?.freezePreviewFrame(resultImage)

        // 2: Hand off to Camera2-based ProShotController (runs off-main thread)
        mainScope.launch {
            proShotController = ProShotController(this@MainActivity, lensFacing)
            val capChecker = CapabilityChecker(this@MainActivity)
            val supportsRaw = capChecker.supportsRaw(lensFacing)
            val file = withContext(Dispatchers.IO) {
                if (supportsRaw) {
                    proShotController?.shootBurstRaw()
                } else {
                    proShotController?.shootHighQualityJpeg()
                }
            }
            file?.let {
                // Show JPEG in app (skip ML pipeline for demo)
                val bitmap = StillPostProcessor().decodeToBitmap(it)
                resultImage.setImageBitmap(bitmap)
                Toast.makeText(this@MainActivity, "Shot saved: ${it.name}", Toast.LENGTH_SHORT).show()
            }
            previewController?.resume()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainScope.cancel()
        previewController?.shutdown()
        proShotController?.shutdown()
        analysisExecutor.shutdown()
    }
}