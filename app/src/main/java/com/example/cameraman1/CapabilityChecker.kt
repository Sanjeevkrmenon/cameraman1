package com.example.cameraman1

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.camera.core.CameraSelector

class CapabilityChecker(val context: Context) {
    fun supportsRaw(lensFacing: Int): Boolean {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        for (cameraId in cm.cameraIdList) {
            val chars = cm.getCameraCharacteristics(cameraId)
            val facing = chars.get(CameraCharacteristics.LENS_FACING)
            if ((facing == CameraCharacteristics.LENS_FACING_BACK && lensFacing == CameraSelector.LENS_FACING_BACK)
                || (facing == CameraCharacteristics.LENS_FACING_FRONT && lensFacing == CameraSelector.LENS_FACING_FRONT)) {
                val levels = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                return levels?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW) == true
            }
        }
        return false
    }
}