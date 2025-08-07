package com.example.cameraman1

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

class StillPostProcessor {
    fun decodeToBitmap(file: File): Bitmap? {
        // Placeholder: just decode. Extend for RAW/ML pipeline
        return BitmapFactory.decodeFile(file.absolutePath)
    }
}