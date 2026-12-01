package com.example.grzyb_offline.data.api

import com.example.grzyb_offline.domain.RemoteClassifier
import com.example.grzyb_offline.domain.model.Prediction
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json

sealed interface ServerResult {
    data class Success(val predictions: List<Prediction>, val model: String?, val node: String?) : ServerResult
    data class Busy(val retryAfterSec: Int?) : ServerResult
    data class Unavailable(val reason: String) : ServerResult
}

fun buildHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    install(HttpTimeout) {
        connectTimeoutMillis = 5_000
        requestTimeoutMillis = 15_000
    }
    expectSuccess = false
}

class ServerApi(
    private val client: HttpClient,
    private val baseUrl: String,
    private val pollIntervalMs: Long = 1_000,
    private val pollTimeoutMs: Long = 20_000,
) : RemoteClassifier {
    override suspend fun predict(jpeg: ByteArray): ServerResult = try {
        val response = client.submitFormWithBinaryData(
            url = "$baseUrl/api/v1/predictions",
            formData = formData {
                append("file", jpeg, Headers.build {
                    append(HttpHeaders.ContentType, "image/jpeg")
                    append(HttpHeaders.ContentDisposition, "filename=\"photo.jpg\"")
                })
            },
        )
        when (response.status) {
            HttpStatusCode.OK -> response.body<PredictionResponseDto>().toSuccess()
            HttpStatusCode.Accepted -> response.body<PredictionResponseDto>().taskId
                ?.let { poll(it) }
                ?: ServerResult.Unavailable("Brak task_id w odpowiedzi 202")
            HttpStatusCode.ServiceUnavailable ->
                ServerResult.Busy(response.headers[HttpHeaders.RetryAfter]?.toIntOrNull())
            else -> ServerResult.Unavailable("HTTP ${response.status.value}")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ServerResult.Unavailable(e.message ?: e::class.simpleName.orEmpty())
    }

    private suspend fun poll(taskId: String): ServerResult =
        withTimeoutOrNull(pollTimeoutMs) {
            var dto: PredictionResponseDto
            do {
                delay(pollIntervalMs)
                dto = client.get("$baseUrl/api/v1/predictions/$taskId").body()
            } while (dto.status == "OCZEKUJE" || dto.status == "PRZETWARZANE")
            if (dto.status == "ZAKONCZONE") dto.toSuccess()
            else ServerResult.Unavailable("Zadanie zakończone stanem ${dto.status}")
        } ?: ServerResult.Unavailable("Przekroczono czas oczekiwania na wynik")

    private fun PredictionResponseDto.toSuccess() = ServerResult.Success(
        predictions = predictions.sortedByDescending { it.p }.take(3).map { it.toDomain() },
        model = model,
        node = node,
    )
}