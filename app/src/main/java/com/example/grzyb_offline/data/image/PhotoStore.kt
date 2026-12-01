package com.example.grzyb_offline.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.example.grzyb_offline.domain.PreparedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

class PhotoStore(private val context: Context) {

    suspend fun prepare(uri: Uri, maxWidth: Int = 300, quality: Int = 90): PreparedPhoto =
        withContext(Dispatchers.IO) {
            val bitmap = decode(uri, maxWidth)
            val jpeg = ByteArrayOutputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                out.toByteArray()
            }
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val file = File(dir, "${UUID.randomUUID()}.jpg").apply { writeBytes(jpeg) }
            PreparedPhoto(bitmap, jpeg, file.absolutePath)
        }

    fun delete(path: String) {
        File(path).delete()
    }

    private fun decode(uri: Uri, maxWidth: Int): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val w = info.size.width
            val h = info.size.height
            val scale = minOf(1f, maxWidth.toFloat() / w)
            decoder.setTargetSize(
                (w * scale).roundToInt().coerceAtLeast(1),
                (h * scale).roundToInt().coerceAtLeast(1),
            )
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }
}