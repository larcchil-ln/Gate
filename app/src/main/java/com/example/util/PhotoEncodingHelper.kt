package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object PhotoEncodingHelper {
    private const val MAX_DIMENSION_PX = 480
    private const val MAX_BASE64_LENGTH = 110_000
    const val MAX_PHOTOS_PER_ITEM = 5

    suspend fun encodeUriToBase64(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val origW = boundsOptions.outWidth
            val origH = boundsOptions.outHeight
            if (origW <= 0 || origH <= 0) return@withContext null

            var sampleSize = 1
            while (max(origW / sampleSize, origH / sampleSize) > MAX_DIMENSION_PX * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext null

            val scale = MAX_DIMENSION_PX.toFloat() / max(decoded.width, decoded.height).toFloat()
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt().coerceAtLeast(1),
                    (decoded.height * scale).roundToInt().coerceAtLeast(1),
                    true
                ).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            var quality = 70
            var resultBase64: String? = null
            while (quality >= 25) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (encoded.length <= MAX_BASE64_LENGTH) {
                    resultBase64 = encoded
                    break
                }
                quality -= 15
            }
            scaled.recycle()
            resultBase64
        } catch (_: Exception) {
            null
        }
    }

    suspend fun encodeUrisToBase64List(
        context: Context,
        uris: List<Uri>,
        maxCount: Int = MAX_PHOTOS_PER_ITEM
    ): List<String> = withContext(Dispatchers.IO) {
        uris.take(maxCount).mapNotNull { uri -> encodeUriToBase64(context, uri) }
    }

    fun decodePhotoList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val trimmed = raw.trim()
        if (trimmed.startsWith("[")) {
            return try {
                val arr = JSONArray(trimmed)
                buildList {
                    for (i in 0 until arr.length()) {
                        val item = arr.optString(i).trim()
                        if (item.isNotEmpty()) add(item)
                    }
                }
            } catch (_: Exception) {
                listOf(trimmed)
            }
        }
        return listOf(trimmed)
    }

    fun encodePhotoList(photos: List<String>): String? {
        val clean = photos.map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_PHOTOS_PER_ITEM)
        return when {
            clean.isEmpty() -> null
            clean.size == 1 -> clean.first()
            else -> JSONArray(clean).toString()
        }
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        val single = decodePhotoList(base64).firstOrNull() ?: return null
        return try {
            val bytes = Base64.decode(single, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
