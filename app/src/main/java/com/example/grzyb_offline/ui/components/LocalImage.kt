package com.example.grzyb_offline.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.grzyb_offline.ui.theme.Grzyb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.InputStream

/** Skąd wziąć obraz: plik w pamięci aplikacji (zdjęcia użytkownika) albo assets (atlas, grafiki UI). */
sealed interface ImageSource {
    data class FromFile(val path: String) : ImageSource
    data class FromAsset(val path: String) : ImageSource
}

/**
 * Wczytuje obraz w tle i od razu go zmniejsza, żeby lista historii nie zjadała pamięci.
 * Dopóki obraz się ładuje (albo go brakuje), widać jasne tło zastępcze.
 */
@Composable
fun LocalImage(
    source: ImageSource?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxSize: Int = 1024,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, source, maxSize) {
        value = source?.let { s ->
            withContext(Dispatchers.IO) { runCatching { decode(context, s, maxSize) }.getOrNull() }
        }
    }
    Box(modifier.background(Grzyb.Placeholder)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

private fun decode(context: Context, source: ImageSource, maxSize: Int): ImageBitmap? {
    fun open(): InputStream = when (source) {
        is ImageSource.FromFile -> FileInputStream(source.path)
        is ImageSource.FromAsset -> context.assets.open(source.path)
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, bounds) }

    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSize && bounds.outHeight / (sample * 2) >= maxSize) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return open().use { BitmapFactory.decodeStream(it, null, options) }?.asImageBitmap()
}
