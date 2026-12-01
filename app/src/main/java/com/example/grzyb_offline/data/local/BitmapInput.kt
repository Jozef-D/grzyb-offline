package com.example.grzyb_offline.data.local

import android.graphics.Bitmap
import kotlin.math.roundToInt

fun bitmapToInput(bitmap: Bitmap, meta: ModelMeta): FloatArray {
    val size = meta.inputSize
    val prepared = when (meta.resizeMode) {
        "center_crop" -> centerCrop(bitmap, shortSide = meta.resizeShort ?: size, crop = size)
        else -> Bitmap.createScaledBitmap(bitmap, size, size, true)
    }
    val pixels = IntArray(size * size)
    prepared.getPixels(pixels, 0, size, 0, 0, size, size)
    return pixelsToTensor(pixels, size, size, meta)
}

private fun centerCrop(src: Bitmap, shortSide: Int, crop: Int): Bitmap {
    val scale = shortSide.toFloat() / minOf(src.width, src.height)
    val scaled = Bitmap.createScaledBitmap(
        src, (src.width * scale).roundToInt(), (src.height * scale).roundToInt(), true
    )
    return Bitmap.createBitmap(scaled, (scaled.width - crop) / 2, (scaled.height - crop) / 2, crop, crop)
}