package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageManager {

    private fun mediaDir(context: Context): File {
        return File(context.filesDir, "media").apply {
            if (!exists()) mkdirs()
        }
    }

    /**
     * Validates MIME type, downscales large gallery photos (max 1280px), and saves
     * an optimized JPEG directly inside app-private storage for fast permanent loading.
     */
    suspend fun saveOptimizedImage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri) ?: ""
            if (mimeType.isNotEmpty() && !mimeType.startsWith("image/")) {
                return@withContext null
            }

            // Decode bounds first to prevent OOM
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            val maxDim = 1280
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val scale = minOf(
                1f,
                maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat()
            )
            val finalBitmap = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also {
                    if (it != rawBitmap) rawBitmap.recycle()
                }
            } else {
                rawBitmap
            }

            val outFile = File(mediaDir(context), "img_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            finalBitmap.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Copies a picked video from the Android Photo Picker into permanent app-private storage.
     */
    suspend fun saveVideo(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri) ?: ""
            if (mimeType.isNotEmpty() && !mimeType.startsWith("video/")) {
                return@withContext null
            }
            val outFile = File(mediaDir(context), "vid_${UUID.randomUUID()}.mp4")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var totalBytes = 0L
                    val maxBytes = 80L * 1024L * 1024L // 80 MB safety cap
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        totalBytes += read
                        if (totalBytes > maxBytes) {
                            output.close()
                            outFile.delete()
                            return@withContext null
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext null
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteLocalFileIfManaged(path: String) {
        try {
            if (path.contains("/media/img_") || path.contains("/media/vid_")) {
                val f = File(path)
                if (f.exists()) f.delete()
            }
        } catch (_: Exception) {
            // Safe ignore
        }
    }

    fun formatPrice(amount: Double, unit: String): String {
        val formatted = if (amount % 1.0 == 0.0) {
            "₹${amount.toInt()}"
        } else {
            "₹${String.format("%.2f", amount)}"
        }
        return "$formatted / ${unit.removePrefix("Per ").trim()}"
    }
}
