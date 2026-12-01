package com.example.grzyb_offline.ui.recognize

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.ui.components.ImageSource
import com.example.grzyb_offline.ui.components.LocalImage
import com.example.grzyb_offline.ui.components.ScreenHeader
import com.example.grzyb_offline.ui.components.StatusPill
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import com.example.grzyb_offline.ui.theme.GrzybyTheme

/**
 * Ekrany 02 · Analiza zdjęcia (oba modele liczą) i 07 · Analiza częściowa (lokalny już skończył).
 * `onBack` tylko wychodzi z ekranu (analiza trwa dalej), `onCancel` ją przerywa.
 */
@Composable
fun AnalysisScreen(
    photoPath: String?,
    localReady: Boolean,
    onBack: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Analiza zdjęcia", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
        ) {
            if (photoPath != null) {
                StatusPill(text = "Zdjęcie zweryfikowane", icon = Icons.Outlined.Check)
            } else {
                StatusPill(text = "Przygotowuję zdjęcie…", icon = null)
            }
            Spacer(Modifier.height(17.dp))
            LocalImage(
                source = photoPath?.let { ImageSource.FromFile(it) },
                modifier = Modifier.fillMaxWidth().height(183.dp).clip(RoundedCornerShape(20.dp)),
            )
            Spacer(Modifier.height(19.dp))
            Text(
                text = if (localReady) "Pierwszy wynik już jest." else "Poznajemy Twój okaz.",
                style = GrzybType.Display,
                color = Grzyb.Primary,
            )
            if (localReady) {
                Spacer(Modifier.height(7.dp))
                Text(
                    text = "Czekamy jeszcze na dokładniejszy model.",
                    style = GrzybType.Body,
                    color = Grzyb.TextMuted,
                )
                Spacer(Modifier.height(23.dp))
            } else {
                Spacer(Modifier.height(40.dp))
            }

            ModelStatusCard(
                icon = Icons.Outlined.Smartphone,
                title = "Model lokalny",
                subtitle = if (localReady) "Gotowe · wynik wstępny" else "Szybki · na urządzeniu",
                done = localReady,
            )
            Spacer(Modifier.height(12.dp))
            ModelStatusCard(
                icon = Icons.Outlined.Cloud,
                title = "Model serwerowy",
                subtitle = "Dokładniejszy · na serwerze",
                done = false,
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = if (localReady) {
                    "Pokażemy wynik modelu serwerowego, gdy zakończy analizę."
                } else {
                    "Wynik online ma pierwszeństwo. Bez połączenia skorzystasz z modelu na urządzeniu."
                },
                style = GrzybType.Small,
                color = Grzyb.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            )
            Spacer(Modifier.height(20.dp))
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                Text(text = "Anuluj", style = GrzybType.BodyStrong, color = Grzyb.Primary)
            }
        }
    }
}

@Composable
private fun ModelStatusCard(icon: ImageVector, title: String, subtitle: String, done: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Grzyb.Card)
            .padding(start = 18.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Grzyb.Primary,
            modifier = Modifier.align(Alignment.Top).offset(y = 18.dp).size(24.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, style = GrzybType.ItemTitle, color = Grzyb.Primary)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, style = GrzybType.Small, color = Grzyb.TextMuted)
        }
        if (done) {
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(Grzyb.ChipGreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Gotowe",
                    tint = Grzyb.Primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Grzyb.Primary,
                strokeWidth = 2.5.dp,
                trackColor = Grzyb.ProgressTrack,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F6F1, heightDp = 780)
@Composable
private fun AnalysisPreview() = GrzybyTheme {
    AnalysisScreen(photoPath = null, localReady = true, onBack = {}, onCancel = {})
}
