package com.example.grzyb_offline.data.local

import kotlin.math.exp

fun pixelsToTensor(pixels: IntArray, width: Int, height: Int, meta: ModelMeta): FloatArray {
    val plane = width * height
    require(pixels.size == plane) { "Expected $plane pixels, ${pixels.size} were given." }
    val (mR, mG, mB) = meta.mean
    val (sR, sG, sB) = meta.std
    val out = FloatArray(3 * plane)
    val nchw = meta.layout == "NCHW"
    for (i in 0 until plane) {
        val c = pixels[i]
        val r = (((c shr 16) and 0xFF) / 255f - mR) / sR
        val g = (((c shr 8) and 0xFF) / 255f - mG) / sG
        val b = ((c and 0xFF) / 255f - mB) / sB
        if (nchw) {
            out[i] = r; out[plane + i] = g; out[2 * plane + i] = b
        } else {
            out[3 * i] = r; out[3 * i + 1] = g; out[3 * i + 2] = b
        }
    }
    return out
}


fun softmax(logits: FloatArray, temperature: Float = 1f): DoubleArray {
    val scaled = DoubleArray(logits.size) { logits[it].toDouble() / temperature }
    val max = scaled.max()
    val exps = DoubleArray(scaled.size) { exp(scaled[it] - max) }
    val sum = exps.sum()
    return DoubleArray(exps.size) { exps[it] / sum }
}

fun topK(probs: DoubleArray, k: Int = 3): List<Pair<Int, Double>> =
    probs.indices.sortedByDescending { probs[it] }.take(k).map { it to probs[it] }