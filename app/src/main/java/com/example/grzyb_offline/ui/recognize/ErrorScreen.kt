package com.example.grzyb_offline.ui.recognize

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.ui.components.PrimaryActionButton
import com.example.grzyb_offline.ui.components.ScreenHeader
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import com.example.grzyb_offline.ui.theme.GrzybyTheme

/** Ekran 06 · Błąd zdjęcia (czerwony). */
@Composable
fun PhotoErrorScreen(kind: ErrorKind, onPickAgain: () -> Unit, onHome: () -> Unit) {
    val message = when (kind) {
        ErrorKind.PHOTO -> "Nie udało się odczytać zdjęcia. Wybierz inny plik i spróbuj ponownie."
        ErrorKind.ANALYSIS -> "Nie udało się rozpoznać grzyba. Sprawdź połączenie i spróbuj ponownie."
    }
    val footnote = when (kind) {
        ErrorKind.PHOTO -> "Analiza nie została rozpoczęta.\nZdjęcie nie trafiło do historii."
        ErrorKind.ANALYSIS -> "Zdjęcie nie trafiło do historii."
    }

    Column(Modifier.fillMaxSize().background(Grzyb.ErrorScreen)) {
        ScreenHeader(title = "Nie udało się", onBack = onHome, contentColor = Grzyb.OnError)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(72.dp))
            Box(
                modifier = Modifier.size(84.dp).clip(CircleShape).background(Grzyb.ErrorCircle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(30.dp))
            Text(text = "Coś poszło\nnie tak…", style = GrzybType.Hero, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(21.dp))
            Text(
                text = message,
                style = GrzybType.BodyLarge,
                color = Grzyb.ErrorTextSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            Spacer(Modifier.height(48.dp))
            Button(
                onClick = onPickAgain,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Grzyb.ErrorButton,
                    contentColor = Grzyb.ErrorButtonText,
                ),
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(15.dp))
                Text(text = "Wybierz inne zdjęcie", style = GrzybType.CardTitle)
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onHome) {
                Text(text = "Wróć na stronę główną", style = GrzybType.BodyMedium, color = Color.White)
            }
            Spacer(Modifier.height(48.dp))
            Text(text = footnote, style = GrzybType.Small, color = Grzyb.ErrorTextSoft, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Zakładka „Rozpoznaj”, gdy nic nie jest analizowane (normalnie zakładka od razu otwiera galerię). */
@Composable
fun RecognizeIdleScreen(onPickPhoto: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Rozpoznaj grzyba", style = GrzybType.Display, color = Grzyb.Primary)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Wybierz zdjęcie, a porównamy je z gatunkami w atlasie.",
            style = GrzybType.Body,
            color = Grzyb.TextMuted,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryActionButton(text = "Wybierz z galerii", icon = Icons.Outlined.Image, onClick = onPickPhoto)
    }
}

@Preview(heightDp = 780)
@Composable
private fun PhotoErrorPreview() = GrzybyTheme { PhotoErrorScreen(ErrorKind.PHOTO, {}, {}) }
