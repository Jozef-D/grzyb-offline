package com.example.grzyb_offline.ui.recognize

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.domain.ServerStatus
import com.example.grzyb_offline.domain.model.Category
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Prediction
import com.example.grzyb_offline.domain.model.Recognition
import com.example.grzyb_offline.ui.components.CategoryBadge
import com.example.grzyb_offline.ui.components.ImageSource
import com.example.grzyb_offline.ui.components.LocalImage
import com.example.grzyb_offline.ui.components.OverlayChip
import com.example.grzyb_offline.ui.components.ProbabilityBar
import com.example.grzyb_offline.ui.components.SAFETY_TEXT
import com.example.grzyb_offline.ui.components.SafetyNote
import com.example.grzyb_offline.ui.components.ScreenHeader
import com.example.grzyb_offline.ui.components.StatusPill
import com.example.grzyb_offline.ui.components.isDangerous
import com.example.grzyb_offline.ui.components.percent
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import com.example.grzyb_offline.ui.theme.GrzybyTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Ekrany 03 · Wyniki online i 08 · Wyniki offline. Używany też do podglądu wpisu z historii.
 *
 * @param server status serwera z tej analizy; `null` = wpis z historii (status nieznany).
 */
@Composable
fun ResultScreen(
    title: String,
    recognition: Recognition,
    server: ServerStatus?,
    localAnswered: Boolean,
    onBack: () -> Unit,
    onSpeciesClick: (Long) -> Unit,
) {
    val online = recognition.model == ModelSource.SERVER
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = title, onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (online) 137.dp else 86.dp)
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                LocalImage(ImageSource.FromFile(recognition.imagePath), Modifier.matchParentSize())
                if (online) {
                    OverlayChip(
                        text = "Twoje zdjęcie",
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 14.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            when {
                server == null -> SourceInfo(recognition)
                online -> BothModelsBar(localAnswered)
                else -> {
                    StatusRow(Icons.Outlined.Smartphone, "Model lokalny · gotowe", Grzyb.Primary, Icons.Outlined.Check)
                    Spacer(Modifier.height(8.dp))
                    StatusRow(Icons.Outlined.Cloud, "Model serwerowy · brak wyniku", Grzyb.DangerText, Icons.Outlined.Close)
                    Spacer(Modifier.height(18.dp))
                    ServerProblemCard(server)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = if (online) "3 najbardziej podobne" else "Wynik offline",
                style = GrzybType.Display,
                color = Grzyb.Primary,
            )
            Text(
                text = if (online) "Model serwerowy · online" else "Model lokalny · niższa dokładność",
                style = GrzybType.Caption,
                color = Grzyb.TextMuted,
            )
            Spacer(Modifier.height(14.dp))

            DangerWarning(recognition)

            recognition.predictions.forEach { p ->
                PredictionCard(p, showBar = online, onClick = { onSpeciesClick(p.gbifKey) })
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(10.dp))

            if (online) {
                SafetyNote(SAFETY_TEXT)
            } else {
                Text(
                    text = "Nie spożywaj grzyba na podstawie tego wyniku.",
                    style = GrzybType.CaptionMedium,
                    color = Grzyb.DangerText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Pasek „✓ Lokalny  ✓ Serwerowy · wybrany” (ekran 03). */
@Composable
private fun BothModelsBar(localAnswered: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(43.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Grzyb.ChipGreen)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (localAnswered) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = Grzyb.Primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = "Lokalny",
            style = GrzybType.SmallMedium,
            color = if (localAnswered) Grzyb.Primary else Grzyb.TextMuted,
        )
        Spacer(Modifier.width(24.dp))
        Icon(Icons.Outlined.Check, contentDescription = null, tint = Grzyb.Primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(5.dp))
        Text(text = "Serwerowy · wybrany", style = GrzybType.SmallBold, color = Grzyb.Primary)
    }
}

/** Biały wiersz statusu modelu (ekran 08). */
@Composable
private fun StatusRow(icon: ImageVector, text: String, color: Color, trailing: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Grzyb.Card)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text = text, style = GrzybType.SmallMedium, color = color, modifier = Modifier.weight(1f))
        Icon(trailing, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
    }
}

/** Pomarańczowa ramka: dlaczego nie ma wyniku z serwera. */
@Composable
private fun ServerProblemCard(server: ServerStatus) {
    val (title, body) = when (server) {
        is ServerStatus.Busy ->
            "Serwer jest teraz przeciążony." to
                ("Pokazujemy wynik z urządzenia." +
                    (server.retryAfterSec?.let { " Spróbuj ponownie za $it s." } ?: ""))
        else -> "Coś poszło nie tak z modelem online." to "Pokazujemy wynik z urządzenia."
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Grzyb.WarnBg)
            .padding(horizontal = 13.dp, vertical = 9.dp),
    ) {
        Text(text = title, style = GrzybType.SmallBold, color = Grzyb.WarnText)
        Spacer(Modifier.height(3.dp))
        Text(text = body, style = GrzybType.Caption, color = Grzyb.WarnText)
    }
}

/** Źródło i data wpisu z historii. */
@Composable
private fun SourceInfo(r: Recognition) {
    val online = r.model == ModelSource.SERVER
    val date = SimpleDateFormat("d.MM.yyyy, HH:mm", Locale.getDefault()).format(Date(r.dateMs))
    StatusPill(
        text = (if (online) "Model serwerowy" else "Model lokalny") + " · $date",
        icon = if (online) Icons.Outlined.Cloud else Icons.Outlined.Smartphone,
    )
}

/**
 * Czerwona ramka, gdy w top-3 jest gatunek groźny – nawet jeśli nie jest pierwszy.
 * Nie ma jej w Figmie; dodana ze względów bezpieczeństwa.
 */
@Composable
private fun DangerWarning(r: Recognition) {
    val w = r.warning ?: return
    if (!w.isDangerous()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Grzyb.DangerBg)
            .padding(13.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Outlined.GppMaybe, contentDescription = null, tint = Grzyb.DangerText, modifier = Modifier.size(20.dp))
        Column {
            Text(
                text = "Wśród podobnych gatunków jest grzyb ${w.label.lowercase()}.",
                style = GrzybType.SmallBold,
                color = Grzyb.DangerText,
            )
            Spacer(Modifier.height(2.dp))
            Text(text = "Nie zbieraj i nie spożywaj tego okazu.", style = GrzybType.Caption, color = Grzyb.DangerText)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun PredictionCard(p: Prediction, showBar: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(Grzyb.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = p.namePl,
                style = GrzybType.CardTitle,
                color = Grzyb.Primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = p.nameLat,
                style = GrzybType.Caption,
                color = Grzyb.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(if (showBar) 8.dp else 3.dp))
            CategoryBadge(p.category)
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(text = percent(p.p), style = GrzybType.Percent, color = Grzyb.Primary)
                if (showBar) ProbabilityBar(p.p)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Szczegóły gatunku",
                tint = Grzyb.Primary,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

private val previewRecognition = Recognition(
    id = 1,
    imagePath = "",
    dateMs = 0,
    model = ModelSource.SERVER,
    predictions = listOf(
        Prediction(1, "Borowik szlachetny", "Boletus edulis", 0.82, Category.EDIBLE),
        Prediction(2, "Goryczak żółciowy", "Tylopilus felleus", 0.12, Category.INEDIBLE),
        Prediction(3, "Borowik szatański", "Rubroboletus satanas", 0.06, Category.POISONOUS),
    ),
)

@Preview(showBackground = true, backgroundColor = 0xFFF7F6F1, heightDp = 900)
@Composable
private fun ResultOnlinePreview() = GrzybyTheme {
    ResultScreen("Wynik rozpoznania", previewRecognition, ServerStatus.Used, true, {}, {})
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F6F1, heightDp = 900)
@Composable
private fun ResultOfflinePreview() = GrzybyTheme {
    ResultScreen(
        "Wynik rozpoznania",
        previewRecognition.copy(model = ModelSource.LOCAL),
        ServerStatus.Unavailable("brak sieci"),
        true,
        {},
        {},
    )
}
