package com.example.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.db.AnnotationTool
import com.example.data.db.PhotoAnnotation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class PhotoStorageManager(private val context: Context) {

    private val inspectionsDir: File
        get() = File(context.filesDir, "inspections").apply {
            if (!exists()) mkdirs()
        }

    suspend fun saveBitmap(bitmap: Bitmap, prefix: String = "cap"): String =
        withContext(Dispatchers.IO) {
            val file = File(inspectionsDir, "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            file.absolutePath
        }

    suspend fun copyFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val file = File(inspectionsDir, "imp_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveFlattenedAnnotation(
        originalPath: String,
        annotations: List<PhotoAnnotation>
    ): String? = withContext(Dispatchers.IO) {
        try {
            val base = BitmapFactory.decodeFile(originalPath) ?: return@withContext null
            val mutable = base.copy(Bitmap.Config.ARGB_8888, true)
            base.recycle()

            val canvas = Canvas(mutable)
            val w = mutable.width.toFloat()
            val h = mutable.height.toFloat()
            val strokeUnit = (minOf(w, h) / 140f).coerceAtLeast(3f)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xCC0B0E11.toInt()
                style = Paint.Style.FILL
            }

            annotations.forEach { item ->
                val color = item.colorHex.toInt()
                when (item.tool) {
                    AnnotationTool.PIN -> {
                        val pt = item.points.firstOrNull() ?: return@forEach
                        val cx = pt.x * w
                        val cy = pt.y * h
                        val radius = strokeUnit * 4.2f

                        paint.style = Paint.Style.FILL
                        paint.color = color
                        canvas.drawCircle(cx, cy, radius, paint)

                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = strokeUnit * 0.7f
                        paint.color = 0xFF0B0E11.toInt()
                        canvas.drawCircle(cx, cy, radius, paint)

                        textPaint.color = 0xFF0B0E11.toInt()
                        textPaint.textSize = radius * 1.1f
                        val labelNum = if (item.pinNumber > 0) item.pinNumber.toString() else "!"
                        val baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f
                        canvas.drawText(labelNum, cx, baseline, textPaint)

                        if (item.label.isNotBlank()) {
                            textPaint.textSize = radius * 0.9f
                            val textW = textPaint.measureText(item.label)
                            val pad = strokeUnit * 1.4f
                            val rectLeft = (cx - textW / 2f - pad).coerceIn(8f, w - textW - pad * 2f)
                            val rectTop = (cy + radius + strokeUnit * 0.8f).coerceAtMost(h - radius * 2.2f)
                            val rectRight = rectLeft + textW + pad * 2f
                            val rectBottom = rectTop + radius * 1.6f
                            canvas.drawRoundRect(
                                rectLeft, rectTop, rectRight, rectBottom,
                                strokeUnit * 1.5f, strokeUnit * 1.5f, labelBgPaint
                            )
                            textPaint.color = color
                            val lBase = (rectTop + rectBottom) / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
                            canvas.drawText(item.label, (rectLeft + rectRight) / 2f, lBase, textPaint)
                        }
                    }

                    AnnotationTool.CIRCLE -> {
                        if (item.points.size < 2) return@forEach
                        val p0 = item.points.first()
                        val p1 = item.points.last()
                        val cx = p0.x * w
                        val cy = p0.y * h
                        val r = hypot((p1.x - p0.x) * w, (p1.y - p0.y) * h).coerceAtLeast(strokeUnit * 3f)
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = strokeUnit * 1.1f
                        paint.color = color
                        canvas.drawCircle(cx, cy, r, paint)
                    }

                    AnnotationTool.ARROW -> {
                        if (item.points.size < 2) return@forEach
                        val p0 = item.points.first()
                        val p1 = item.points.last()
                        val x1 = p0.x * w
                        val y1 = p0.y * h
                        val x2 = p1.x * w
                        val y2 = p1.y * h
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = strokeUnit * 1.2f
                        paint.color = color
                        canvas.drawLine(x1, y1, x2, y2, paint)

                        val angle = atan2((y2 - y1).toDouble(), (x2 - x1).toDouble())
                        val headLen = strokeUnit * 5.2f
                        val xA = x2 - headLen * cos(angle - Math.PI / 6.0).toFloat()
                        val yA = y2 - headLen * sin(angle - Math.PI / 6.0).toFloat()
                        val xB = x2 - headLen * cos(angle + Math.PI / 6.0).toFloat()
                        val yB = y2 - headLen * sin(angle + Math.PI / 6.0).toFloat()
                        canvas.drawLine(x2, y2, xA, yA, paint)
                        canvas.drawLine(x2, y2, xB, yB, paint)
                    }

                    AnnotationTool.STROKE -> {
                        if (item.points.size < 2) return@forEach
                        val path = Path().apply {
                            moveTo(item.points.first().x * w, item.points.first().y * h)
                            item.points.drop(1).forEach { pt ->
                                lineTo(pt.x * w, pt.y * h)
                            }
                        }
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = strokeUnit * 1.1f
                        paint.color = color
                        canvas.drawPath(path, paint)
                    }
                }
            }

            val outFile = File(inspectionsDir, "ann_${UUID.randomUUID().toString().take(8)}.png")
            FileOutputStream(outFile).use { out ->
                mutable.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            mutable.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun getShareableUri(path: String): Uri? {
        val file = File(path)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun deleteFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
        }
    }
}
