package com.example.grzyb_offline.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Figma używa DM Sans (tekst) i Lora (nagłówki). Na razie zastępniki systemowe.
// Żeby włączyć prawdziwe fonty: pobierz je z fonts.google.com, wrzuć do res/font
// (dm_sans_regular.ttf, dm_sans_medium.ttf, dm_sans_bold.ttf, lora_regular.ttf)
// i zamień dwie linie poniżej na zakomentowane:
//
// val DmSans = FontFamily(
//     Font(R.font.dm_sans_regular, FontWeight.Normal),
//     Font(R.font.dm_sans_medium, FontWeight.Medium),
//     Font(R.font.dm_sans_bold, FontWeight.Bold),
// )
// val Lora = FontFamily(Font(R.font.lora_regular, FontWeight.Normal))
val DmSans: FontFamily = FontFamily.SansSerif
val Lora: FontFamily = FontFamily.Serif

private fun dm(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = DmSans, fontWeight = weight, fontSize = size.sp, lineHeight = (size * 1.4f).sp,
)

private fun lora(size: Int) = TextStyle(
    fontFamily = Lora, fontWeight = FontWeight.Normal, fontSize = size.sp, lineHeight = (size * 1.4f).sp,
)

/** Style tekstu z Figmy (rozmiary w sp, interlinia 1.4). */
object GrzybType {
    val Logo = lora(29)
    val Hero = lora(38)
    val DisplayLarge = lora(28)
    val Display = lora(26)
    val Title = dm(20, FontWeight.Bold)
    val ScreenTitle = dm(18, FontWeight.Bold)
    val Section = dm(17, FontWeight.Bold)
    val CardTitle = dm(16, FontWeight.Bold)
    val ItemTitle = dm(15, FontWeight.Bold)
    val Percent = dm(21, FontWeight.Bold)
    val BodyLarge = dm(15)
    val Body = dm(14)
    val BodyMedium = dm(14, FontWeight.Medium)
    val BodyStrong = dm(14, FontWeight.Bold)
    val Small = dm(12)
    val SmallMedium = dm(12, FontWeight.Medium)
    val SmallBold = dm(12, FontWeight.Bold)
    val Caption = dm(11)
    val CaptionMedium = dm(11, FontWeight.Medium)
    val CaptionBold = dm(11, FontWeight.Bold)
    val Tiny = dm(10)
    val TinyMedium = dm(10, FontWeight.Medium)
    val Overline = dm(10, FontWeight.Bold)
}

val AppTypography = Typography(
    bodyLarge = dm(16),
    bodyMedium = dm(14),
    bodySmall = dm(12),
    labelLarge = dm(14, FontWeight.Bold),
    labelMedium = dm(12, FontWeight.Medium),
    labelSmall = dm(11, FontWeight.Medium),
    titleLarge = dm(20, FontWeight.Bold),
    titleMedium = dm(16, FontWeight.Bold),
    headlineMedium = lora(26),
)
