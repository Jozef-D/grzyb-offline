package com.example.grzyb_offline.ui.atlas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.domain.model.Species
import com.example.grzyb_offline.domain.model.SpeciesRef
import com.example.grzyb_offline.ui.components.CategoryBadge
import com.example.grzyb_offline.ui.components.ImageSource
import com.example.grzyb_offline.ui.components.LocalImage
import com.example.grzyb_offline.ui.components.SAFETY_TEXT
import com.example.grzyb_offline.ui.components.SafetyNote
import com.example.grzyb_offline.ui.components.ScreenHeader
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType

sealed interface SpeciesLoad {
    data object Loading : SpeciesLoad
    data class Loaded(val species: Species?) : SpeciesLoad
}

/** Ekran 04 · Atlas gatunku. */
@Composable
fun SpeciesScreen(load: SpeciesLoad, onBack: () -> Unit, onSpeciesClick: (Long) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Atlas grzybów", onBack = onBack)
        when (load) {
            SpeciesLoad.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Grzyb.Primary)
            }
            is SpeciesLoad.Loaded -> {
                val species = load.species
                if (species == null) {
                    Text(
                        text = "Tego gatunku nie ma jeszcze w atlasie.",
                        style = GrzybType.Body,
                        color = Grzyb.TextMuted,
                        modifier = Modifier.padding(24.dp),
                    )
                } else {
                    SpeciesContent(species, onSpeciesClick)
                }
            }
        }
    }
}

@Composable
private fun SpeciesContent(s: Species, onSpeciesClick: (Long) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
    ) {
        val image = s.images.firstOrNull()
        LocalImage(
            source = image?.let { ImageSource.FromAsset(it.assetPath) },
            modifier = Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(18.dp)),
        )
        val author = image?.author
        if (author != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Fot. $author" + (image?.license?.let { " · $it" } ?: ""),
                style = GrzybType.Tiny,
                color = Grzyb.TextMuted,
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(text = "ATLAS / KARTA GATUNKU", style = GrzybType.Overline, color = Grzyb.TextMuted)
        Spacer(Modifier.height(9.dp))
        Text(text = s.namePl ?: s.nameLat, style = GrzybType.DisplayLarge, color = Grzyb.Primary)
        Text(text = s.nameLat, style = GrzybType.Body, color = Grzyb.TextMuted)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(s.category)
            Spacer(Modifier.width(12.dp))
            Text(text = "Status gatunku, nie ocena tego okazu", style = GrzybType.Tiny, color = Grzyb.TextMuted)
        }
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(thickness = 1.dp, color = Grzyb.Border)
        Spacer(Modifier.height(17.dp))

        s.description?.let {
            InfoSection("Cechy charakterystyczne", it)
            Spacer(Modifier.height(16.dp))
        }
        val where = listOfNotNull(s.habitat, seasonText(s.monthFrom, s.monthTo)).joinToString("\n")
        if (where.isNotEmpty()) {
            InfoSection("Gdzie i kiedy?", where)
            Spacer(Modifier.height(16.dp))
        }
        s.preparation?.let {
            InfoSection("Przygotowanie", it)
            Spacer(Modifier.height(16.dp))
        }
        if (s.lookalikes.isNotEmpty()) {
            Text(text = "Podobne gatunki", style = GrzybType.Section, color = Grzyb.Primary)
            Spacer(Modifier.height(8.dp))
            s.lookalikes.forEach { ref ->
                LookalikeRow(ref, onClick = { onSpeciesClick(ref.gbifKey) })
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(10.dp))
        SafetyNote(SAFETY_TEXT)
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Text(text = title, style = GrzybType.Section, color = Grzyb.Primary)
    Spacer(Modifier.height(8.dp))
    Text(text = body, style = GrzybType.Body, color = Grzyb.TextMuted)
}

@Composable
private fun LookalikeRow(ref: SpeciesRef, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Grzyb.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = ref.namePl ?: ref.nameLat, style = GrzybType.ItemTitle, color = Grzyb.Primary)
            Text(text = ref.nameLat, style = GrzybType.Caption, color = Grzyb.TextMuted)
        }
        CategoryBadge(ref.category)
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = Grzyb.Primary,
            modifier = Modifier.size(17.dp),
        )
    }
}

private val MONTHS = listOf(
    "styczeń", "luty", "marzec", "kwiecień", "maj", "czerwiec",
    "lipiec", "sierpień", "wrzesień", "październik", "listopad", "grudzień",
)

private fun seasonText(from: Int?, to: Int?): String? {
    if (from == null || to == null || from !in 1..12 || to !in 1..12) return null
    return "Owocniki: ${MONTHS[from - 1]} – ${MONTHS[to - 1]}."
}
