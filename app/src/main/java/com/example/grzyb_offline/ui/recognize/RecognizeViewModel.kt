package com.example.grzyb_offline.ui.recognize

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzyb_offline.GrzybyApplication
import com.example.grzyb_offline.data.image.PhotoStore
import com.example.grzyb_offline.domain.ClassificationUpdate
import com.example.grzyb_offline.domain.Classificator
import com.example.grzyb_offline.domain.ServerStatus
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Recognition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ErrorKind { PHOTO, ANALYSIS }

sealed interface RecognizeUiState {
    data object Idle : RecognizeUiState

    /** `photoPath == null` znaczy zdjęcie jest jeszcze dekodowane. `preliminary != null` znaczy model lokalny już odpowiedział. */
    data class Analyzing(val photoPath: String?, val preliminary: Recognition?) : RecognizeUiState

    data class Done(
        val recognition: Recognition,
        val server: ServerStatus,
        val localAnswered: Boolean,
    ) : RecognizeUiState

    data class Error(val kind: ErrorKind) : RecognizeUiState
}

/**
 * Stan rozpoznawania dla ekranów 02/07 (analiza), 03/08 (wynik) i 06 (błąd).
 * Żyje na poziomie całej aplikacji, więc analiza trwa dalej, gdy użytkownik przejdzie na inną zakładkę.
 */
class RecognizeViewModel(
    private val photos: PhotoStore,
    private val classificator: Classificator,
) : ViewModel() {

    private val _state = MutableStateFlow<RecognizeUiState>(RecognizeUiState.Idle)
    val state: StateFlow<RecognizeUiState> = _state.asStateFlow()

    private var job: Job? = null
    private var pendingPhoto: String? = null    // zdjęcie, które jeszcze nie trafiło do historii

    fun recognize(uri: Uri) {
        cancel()
        job = viewModelScope.launch {
            _state.value = RecognizeUiState.Analyzing(photoPath = null, preliminary = null)

            val photo = try {
                photos.prepare(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = RecognizeUiState.Error(ErrorKind.PHOTO)
                return@launch
            }
            pendingPhoto = photo.path
            _state.value = RecognizeUiState.Analyzing(photoPath = photo.path, preliminary = null)

            var localAnswered = false
            classificator.classify(photo).collect { update ->
                when (update) {
                    is ClassificationUpdate.Preliminary -> {
                        localAnswered = true
                        _state.value = RecognizeUiState.Analyzing(photo.path, update.recognition)
                    }
                    is ClassificationUpdate.Final -> {
                        pendingPhoto = null                 // już zapisane w historii
                        _state.value = RecognizeUiState.Done(
                            recognition = update.recognition,
                            server = update.server,
                            localAnswered = localAnswered || update.recognition.model == ModelSource.LOCAL,
                        )
                    }
                    is ClassificationUpdate.Failed -> {
                        photos.delete(photo.path)
                        pendingPhoto = null
                        _state.value = RecognizeUiState.Error(ErrorKind.ANALYSIS)
                    }
                }
            }
        }
    }

    /** „Anuluj”: przerywa analizę i usuwa zdjęcie, które nie trafiło do historii. */
    fun cancel() {
        job?.cancel()
        job = null
        pendingPhoto?.let(photos::delete)
        pendingPhoto = null
        _state.value = RecognizeUiState.Idle
    }

    /** Zamyka ekran wyniku albo błędu. Trwającej analizy nie przerywa. */
    fun dismiss() {
        if (_state.value !is RecognizeUiState.Analyzing) _state.value = RecognizeUiState.Idle
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as GrzybyApplication).container
                RecognizeViewModel(c.photoStore, c.classificator)
            }
        }
    }
}
