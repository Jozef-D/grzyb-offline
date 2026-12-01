package com.example.grzyb_offline.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.domain.model.Category
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType
import kotlin.math.roundToInt

const val SAFETY_TEXT =
    "Wynik nie potwierdza jadalności. Nie spożywaj grzyba bez potwierdzenia przez grzyboznawcę."


fun Category.isDangerous(): Boolean = dangerLevel >= Category.PSYCHOACTIVE.dangerLevel

fun percent(p: Double): String = if (p < 0.01) "<1%" else "${(p * 100).roundToInt()}%"

/** Nagłówek ekranu: strzałka wstecz + tytuł*/
@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)?, contentColor: Color = Grzyb.Primary) {
    Row(
        modifier = Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                    contentDescription = "Wstecz",
                    tint = contentColor,
                )
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Text(text = title, style = GrzybType.ScreenTitle, color = contentColor)
    }
}

fun categoryColors(category: Category): Pair<Color, Color> = when (category) {
    Category.EDIBLE -> Grzyb.EdibleBg to Grzyb.EdibleText
    Category.INEDIBLE, Category.CAUTION -> Grzyb.WarnBg to Grzyb.WarnText
    Category.POISONOUS, Category.PSYCHOACTIVE -> Grzyb.DangerBg to Grzyb.DangerText
    Category.VERY_POISONOUS -> Grzyb.DeadlyStart to Color.White
    Category.UNKNOWN -> Grzyb.InfoBox to Grzyb.TextMuted
}

/** Plakietka kategorii toksyczności („Jadalny”, „Trujący”…). */
@Composable
fun CategoryBadge(category: Category, modifier: Modifier = Modifier, text: String = category.label) {
    val shape = RoundedCornerShape(50)
    val (bg, fg) = categoryColors(category)
    val background = if (category == Category.VERY_POISONOUS) {
        Modifier.background(Brush.horizontalGradient(listOf(Grzyb.DeadlyStart, Grzyb.DeadlyEnd)), shape)
    } else {
        Modifier.background(bg, shape)
    }
    Text(
        text = text,
        style = GrzybType.TinyMedium,
        color = fg,
        modifier = modifier.then(background).padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

/** Szara ramka z tarczą: ostrzeżenie o jadalności. */
@Composable
fun SafetyNote(
    text: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = GrzybType.Caption,
    cornerRadius: Dp = 14.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(Grzyb.InfoBox)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.GppMaybe,
            contentDescription = null,
            tint = Grzyb.TextMuted,
            modifier = Modifier.size(20.dp),
        )
        Text(text = text, style = textStyle, color = Grzyb.TextMuted)
    }
}

/** Ciemnozielony przycisk z ikoną („Wybierz z galerii”). */
@Composable
fun PrimaryActionButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Grzyb.Primary, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 19.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(text = text, style = GrzybType.CardTitle, modifier = Modifier.weight(1f))
    }
}

/** Biały przycisk z obramowaniem („Zrób zdjęcie”). */
@Composable
fun SecondaryActionButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Grzyb.Border),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Grzyb.Card, contentColor = Grzyb.Primary),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(text = text, style = GrzybType.CardTitle, modifier = Modifier.weight(1f))
    }
}

/** Jasna „pigułka” na zdjęciu („Twoje zdjęcie”, „Także bez internetu”). */
@Composable
fun OverlayChip(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Grzyb.Background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = Grzyb.Primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text = text, style = GrzybType.CaptionMedium, color = Grzyb.Primary)
    }
}

/** Zielona „pigułka” statusu („✓ Zdjęcie zweryfikowane”). */
@Composable
fun StatusPill(text: String, icon: ImageVector?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Grzyb.ChipGreen)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = Grzyb.Primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text = text, style = GrzybType.SmallMedium, color = Grzyb.Primary)
    }
}

/** Cienki pasek prawdopodobieństwa pod procentem. */
@Composable
fun ProbabilityBar(p: Double, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(64.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Grzyb.ProgressTrack),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(p.toFloat().coerceIn(0f, 1f))
                .background(Grzyb.Primary),
        )
    }
}
