package com.example.grzyb_offline.domain

import android.graphics.Bitmap
import android.util.Log
import com.example.grzyb_offline.data.api.ServerResult
import com.example.grzyb_offline.data.atlas.AtlasRepository
import com.example.grzyb_offline.data.history.HistoryRepository
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Prediction
import com.example.grzyb_offline.domain.model.Recognition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withTimeoutOrNull

interface LocalClassifier {
    suspend fun predict(bitmap: Bitmap, k: Int = 3): List<Pair<Long, Double>>
}

interface RemoteClassifier {
    suspend fun predict(jpeg: ByteArray): ServerResult
}

class PreparedPhoto(val bitmap: Bitmap, val jpeg: ByteArray, val path: String)

sealed interface ServerStatus {
    data object Used : ServerStatus
    data class Busy(val retryAfterSec: Int?) : ServerStatus
    data class Unavailable(val reason: String) : ServerStatus
}

sealed interface ClassificationUpdate {
    data class Preliminary(val recognition: Recognition) : ClassificationUpdate

    data class Final(val recognition: Recognition, val server: ServerStatus) : ClassificationUpdate
    data class Failed(val reason: String) : ClassificationUpdate
}

class Classificator(
    private val local: LocalClassifier,
    private val remote: RemoteClassifier,
    private val atlas: AtlasRepository,
    private val history: HistoryRepository,
    private val serverDeadlineMs: Long = 15_000,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun classify(photo: PreparedPhoto): Flow<ClassificationUpdate> = channelFlow {

        val serverJob = async {
            withTimeoutOrNull(serverDeadlineMs) { remote.predict(photo.jpeg) }
                ?: ServerResult.Unavailable("Serwer did not answer ${serverDeadlineMs / 1000} s")
        }


        val localRec: Recognition? = try {
            val scores = local.predict(photo.bitmap)
            recognition(photo, ModelSource.LOCAL, atlas.toPredictions(scores))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Local model failed", e)
            null
        }


        if (localRec != null && !serverJob.isCompleted) {
            send(ClassificationUpdate.Preliminary(localRec))
        }


        val serverResult = serverJob.await()
        if (serverResult !is ServerResult.Success) Log.w(TAG, "Serwer bez wyniku: $serverResult")

        val final = if (serverResult is ServerResult.Success && serverResult.predictions.isNotEmpty()) {
            val predictions = try {
                atlas.enrich(serverResult.predictions)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Atlas niedostępny, zostają dane z serwera", e)
                serverResult.predictions
            }
            recognition(photo, ModelSource.SERVER, predictions)
        } else {
            localRec
        }

        if (final == null) {
            send(ClassificationUpdate.Failed("Both models failed"))
            return@channelFlow
        }


        val id = history.save(final)
        send(ClassificationUpdate.Final(final.copy(id = id), serverResult.toStatus()))
    }

    private fun recognition(photo: PreparedPhoto, model: ModelSource, predictions: List<Prediction>) =
        Recognition(imagePath = photo.path, dateMs = clock(), model = model, predictions = predictions)

    private fun ServerResult.toStatus(): ServerStatus = when (this) {
        is ServerResult.Success -> ServerStatus.Used
        is ServerResult.Busy -> ServerStatus.Busy(retryAfterSec)
        is ServerResult.Unavailable -> ServerStatus.Unavailable(reason)
    }

    private companion object {
        const val TAG = "Classificator"
    }
}