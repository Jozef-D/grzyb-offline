package com.example.grzyb_offline.data.local

import android.content.Context
import android.graphics.Bitmap
import com.example.grzyb_offline.domain.LocalClassifier
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class LocalEngine(
    private val context: Context,
    private val dir: String = "model",
) : AutoCloseable, LocalClassifier {

    private val mutex = Mutex()
    private var model: CompiledModel? = null
    private var inputs: List<TensorBuffer> = emptyList()
    private var outputs: List<TensorBuffer> = emptyList()
    private var meta: ModelMeta? = null

    suspend fun info(): ModelMeta = locked { ensureLoaded() }

    override suspend fun predict(bitmap: Bitmap, k: Int): List<Pair<Long, Double>> = locked {
        val m = ensureLoaded()
        val probs = infer(bitmapToInput(bitmap, m))
        topK(probs, k).map { (index, p) -> m.classes[index] to p }
    }

    suspend fun predictProbs(input: FloatArray): DoubleArray = locked {
        ensureLoaded()
        infer(input)
    }

    private suspend fun <T> locked(block: () -> T): T =
        withContext(Dispatchers.Default) { mutex.withLock { block() } }

    private fun ensureLoaded(): ModelMeta {
        meta?.let { return it }
        val text = context.assets.open("$dir/model_meta.json").bufferedReader().use { it.readText() }
        val m = json.decodeFromString<ModelMeta>(text)
        val compiled = CompiledModel.create(
            context.assets, "$dir/small_model.tflite", CompiledModel.Options(Accelerator.CPU)
        )
        inputs = compiled.createInputBuffers()
        outputs = compiled.createOutputBuffers()
        model = compiled
        meta = m
        return m
    }

    private fun infer(input: FloatArray): DoubleArray {
        val m = meta!!
        inputs[0].writeFloat(input)
        model!!.run(inputs, outputs)
        val logits = outputs[0].readFloat()
        check(logits.size == m.classes.size) {
            "Model returns ${logits.size} outputs, but model_meta.json has ${m.classes.size} classes."
        }
        return softmax(logits, m.temperature)
    }

    override fun close() {
        inputs.forEach { it.close() }
        outputs.forEach { it.close() }
        model?.close()
        model = null; meta = null
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}