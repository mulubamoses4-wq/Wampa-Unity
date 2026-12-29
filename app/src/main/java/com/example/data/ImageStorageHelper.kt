package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class SavedImageResult(
    val filePath: String,
    val base64: String
)

object ImageStorageHelper {

    suspend fun savePickedImage(
        context: Context,
        uri: Uri,
        includeBase64: Boolean = true,
        maxDimension: Int = 960
    ): SavedImageResult? = withContext(Dispatchers.IO) {
        try {
            val inputBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, boundsOptions)

            var sampleSize = 1
            while (boundsOptions.outWidth / sampleSize > maxDimension || boundsOptions.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, decodeOptions)
                ?: return@withContext null

            val uploadsDir = File(context.filesDir, "uploads").apply { mkdirs() }
            val targetFile = File(uploadsDir, "wu_${UUID.randomUUID()}.jpg")

            val outStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 76, outStream)
            val jpegBytes = outStream.toByteArray()
            bitmap.recycle()

            FileOutputStream(targetFile).use { it.write(jpegBytes) }

            val base64 = if (includeBase64) {
                Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            } else {
                ""
            }

            SavedImageResult(filePath = targetFile.absolutePath, base64 = base64)
        } catch (_: Exception) {
            null
        }
    }
}
