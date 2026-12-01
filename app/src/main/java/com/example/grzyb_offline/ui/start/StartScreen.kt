package com.example.grzyb_offline.ui.start

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.ui.components.ImageSource
import com.example.grzyb_offline.ui.components.LocalImage
import com.example.grzyb_offline.ui.components.OverlayChip
import com.example.grzyb_offline.ui.components.PrimaryActionButton
import com.example.grzyb_offline.ui.components.SafetyNote
import com.example.grzyb_offline.ui.components.SecondaryActionButton
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import com.example.grzyb_offline.ui.theme.GrzybyTheme

private val HeaderHeight = 72.dp

/** Ekran 01 · Start. */
@Composable
fun StartScreen(isOnline: Boolean, onPickPhoto: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val available = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            StartHeader(isOnline)
            // Treść „dociśnięta” do dołu, na niskich ekranach po prostu się przewija.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = (available - HeaderHeight).coerceAtLeast(0.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(Modifier.fillMaxWidth().height(202.dp).clip(RoundedCornerShape(24.dp))) {
                    // Moje wybrane zdjęcie z bazy: app/src/main/assets/ui/borowik_las.jpg
                    LocalImage(ImageSource.FromAsset("ui/borowik_las.jpg"), Modifier.matchParentSize())
                    OverlayChip(
                        text = "Także bez internetu",
                        icon = Icons.Outlined.Smartphone,
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 17.dp),
                    )
                }
                Spacer(Modifier.height(19.dp))
                Text(text = "Poznaj grzyba ze zdjęcia", style = GrzybType.Title, color = Grzyb.Primary)
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Dodaj wyraźne zdjęcie całego owocnika. Porównamy je z gatunkami w atlasie.",
                    style = GrzybType.Body,
                    color = Grzyb.TextMuted,
                )
                Spacer(Modifier.height(14.dp))
                PrimaryActionButton(text = "Wybierz z galerii", icon = Icons.Outlined.Image, onClick = onPickPhoto)
                Spacer(Modifier.height(12.dp))
                SecondaryActionButton(text = "Zrób zdjęcie", icon = Icons.Outlined.PhotoCamera, onClick = onPickPhoto)
                Spacer(Modifier.height(9.dp))
                Text(
                    text = "Na tym etapie oba przyciski otwierają galerię.",
                    style = GrzybType.Caption,
                    color = Grzyb.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                SafetyNote(
                    text = "Nie oceniaj jadalności na podstawie aplikacji. " +
                        "W razie wątpliwości skonsultuj się z grzyboznawcą.",
                    textStyle = GrzybType.Small,
                    cornerRadius = 16.dp,
                )
            }
        }
    }
}

@Composable
private fun StartHeader(isOnline: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().height(HeaderHeight).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = "grzyb offline", style = GrzybType.Logo, color = Grzyb.Primary)
        Text(
            text = if (isOnline) "•  Online" else "•  Offline",
            style = GrzybType.SmallMedium,
            color = Grzyb.Primary,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isOnline) Grzyb.ChipGreen else Grzyb.InfoBox)
                .padding(horizontal = 13.dp, vertical = 5.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F6F1, heightDp = 780)
@Composable
private fun StartScreenPreview() = GrzybyTheme { StartScreen(isOnline = true, onPickPhoto = {}) }
