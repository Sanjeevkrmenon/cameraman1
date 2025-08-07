package com.example.cameraman1

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.camera.core.CameraSelector
import com.google.mlkit.vision.face.Face

class FaceOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.GREEN
        strokeWidth = 8f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        textSize = 48f
        style = Paint.Style.FILL
    }

    private var faces: List<Face> = emptyList()
    private var previewWidth: Int = 0
    private var previewHeight: Int = 0
    private var lensFacing: Int = CameraSelector.LENS_FACING_FRONT
    private var rotation: Int = 0

    fun setFaces(
        faces: List<Face>,
        previewViewWidth: Int,
        previewViewHeight: Int,
        lensFacing: Int,
        rotation: Int
    ) {
        this.faces = faces
        this.previewWidth = previewViewWidth
        this.previewHeight = previewViewHeight
        this.lensFacing = lensFacing
        this.rotation = rotation
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (previewWidth <= 0 || previewHeight <= 0) return

        val widthScaleFactor = width.toFloat() / previewWidth.toFloat()
        val heightScaleFactor = height.toFloat() / previewHeight.toFloat()

        faces.forEach { face ->
            val bounds = face.boundingBox

            // Convert coordinates based on rotation and camera facing
            val rect = when (rotation) {
                0, 180 -> {
                    if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                        RectF(
                            (previewWidth - bounds.right) * widthScaleFactor,
                            bounds.top * heightScaleFactor,
                            (previewWidth - bounds.left) * widthScaleFactor,
                            bounds.bottom * heightScaleFactor
                        )
                    } else {
                        RectF(
                            bounds.left * widthScaleFactor,
                            bounds.top * heightScaleFactor,
                            bounds.right * widthScaleFactor,
                            bounds.bottom * heightScaleFactor
                        )
                    }
                }
                90, 270 -> {
                    if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                        RectF(
                            bounds.top * widthScaleFactor,
                            (previewWidth - bounds.right) * heightScaleFactor,
                            bounds.bottom * widthScaleFactor,
                            (previewWidth - bounds.left) * heightScaleFactor
                        )
                    } else {
                        RectF(
                            bounds.top * widthScaleFactor,
                            bounds.left * heightScaleFactor,
                            bounds.bottom * widthScaleFactor,
                            bounds.right * heightScaleFactor
                        )
                    }
                }
                else -> return@forEach
            }

            // Draw the face box
            canvas.drawRect(rect, boxPaint)

            // Draw the label
            val label = "Face"
            val textX = rect.left + 10f
            val textY = if (rect.top - 20f > textPaint.textSize) {
                rect.top - 20f
            } else {
                rect.bottom + textPaint.textSize + 10f
            }
            canvas.drawText(label, textX, textY, textPaint)

            Log.d("FaceOverlay", "Drawing face at: $rect")
        }
    }
}