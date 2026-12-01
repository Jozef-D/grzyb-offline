package com.example.grzyb_offline.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.grzyb_offline.domain.model.ModelSource
import com.example.grzyb_offline.domain.model.Recognition
import com.example.grzyb_offline.ui.components.CategoryBadge
import com.example.grzyb_offline.ui.components.ImageSource
import com.example.grzyb_offline.ui.components.LocalImage
import com.example.grzyb_offline.ui.components.ScreenHeader
import com.example.grzyb_offline.ui.components.isDangerous
import com.example.grzyb_offline.ui.components.percent
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PL: Locale = Locale.forLanguageTag("pl-PL")

/** Ekran 05 · Historia. */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onFilter: (HistoryFilter) -> Unit,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    val grouped = remember(state.visible) { state.visible.groupBy { dayLabel(it.dateMs) } }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Twoja historia", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "Twoje leśne odkrycia",
                        style = GrzybType.Display.copy(fontSize = 27.sp, lineHeight = 38.sp),
                        color = Grzyb.Primary,
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(text = "Zdjęcia, wyniki i źródło rozpoznania.", style = GrzybType.Body, color = Grzyb.TextMuted)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterPill("Wszystkie · ${state.all.size}", state.filter == HistoryFilter.ALL) {
                            onFilter(HistoryFilter.ALL)
                        }
                        FilterPill("Online · ${state.onlineCount}", state.filter == HistoryFilter.ONLINE) {
                            onFilter(HistoryFilter.ONLINE)
                        }
                        FilterPill("Offline · ${state.offlineCount}", state.filter == HistoryFilter.OFFLINE) {
                            onFilter(HistoryFilter.OFFLINE)
                        }
                    }
                }
            }

            if (state.visible.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = if (state.all.isEmpty()) "Brak rozpoznań. Zrób pierwsze zdjęcie!" else "Brak wpisów w tym filtrze.",
                        style = GrzybType.Body,
                        color = Grzyb.TextMuted,
                        modifier = Modifier.padding(top = 32.dp),
                    )
                }
            }

            grouped.forEach { (label, dayItems) ->
                item(key = "day_$label") {
                    Text(
                        text = label,
                        style = GrzybType.Overline,
                        color = Grzyb.TextMuted,
                        modifier = Modifier.padding(top = 24.dp, bottom = 11.dp),
                    )
                }
                items(dayItems, key = { it.id }) { r ->
                    Column {
                        HistoryCard(r, onClick = { onOpen(r.id) })
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            if (state.all.isNotEmpty()) {
                item(key = "footer") {
                    Text(
                        text = "Historia zawiera także wyniki offline.",
                        style = GrzybType.Small,
                        color = Grzyb.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        style = GrzybType.TinyMedium,
        color = if (selected) Color.White else Grzyb.Primary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Grzyb.Primary else Grzyb.ChipNeutral)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

@Composable
private fun HistoryCard(r: Recognition, onClick: () -> Unit) {
    val top = r.top ?: return
    val online = r.model == ModelSource.SERVER
    val time = SimpleDateFormat("HH:mm", PL).format(Date(r.dateMs))
    val warning = r.warning

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Grzyb.Card)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalImage(
            source = ImageSource.FromFile(r.imagePath),
            modifier = Modifier.width(78.dp).height(92.dp).clip(RoundedCornerShape(18.dp)),
            maxSize = 300,
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = top.namePl,
                style = GrzybType.ItemTitle,
                color = Grzyb.Primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(text = "${percent(top.p)} dopasowania · $time", style = GrzybType.Caption, color = Grzyb.TextMuted)
            Spacer(Modifier.height(6.dp))
            CategoryBadge(top.category)
            // Groźny gatunek na 2. lub 3. miejscu też musi być widoczny na liście.
            if (warning != null && warning.isDangerous() && warning != top.category) {
                Spacer(Modifier.height(4.dp))
                CategoryBadge(warning, text = "Możliwy: ${warning.label.lowercase()}")
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (online) Icons.Outlined.Cloud else Icons.Outlined.Smartphone,
                    contentDescription = null,
                    tint = Grzyb.TextMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (online) "Model serwerowy · online" else "Model lokalny · offline",
                    style = GrzybType.Tiny,
                    color = Grzyb.TextMuted,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = Grzyb.Primary,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** „DZISIAJ”, „WCZORAJ” albo data, np. „23 LISTOPADA 2026”. */
private fun dayLabel(ms: Long, now: Long = System.currentTimeMillis()): String {
    val key = SimpleDateFormat("yyyyMMdd", Locale.ROOT)
    return when (key.format(Date(ms))) {
        key.format(Date(now)) -> "DZISIAJ"
        key.format(Date(now - 24L * 60 * 60 * 1000)) -> "WCZORAJ"
        else -> SimpleDateFormat("d MMMM yyyy", PL).format(Date(ms)).uppercase(PL)
    }
}
