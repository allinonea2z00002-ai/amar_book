package com.amarboi.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.amarboi.app.R

/** ডেমোর রঙ — সবুজ #177a5b + ক্রিম #f6f1e7 (কোনো ঝলমলে লেখা নয়)। */
val Green = Color(0xFF177A5B)
val GreenDeep = Color(0xFF0F5C44)
val GreenSoft = Color(0xFFE2F0E8)
val Cream = Color(0xFFF6F1E7)
val Cream2 = Color(0xFFEFE7D8)
val Ink = Color(0xFF22312A)
val InkSoft = Color(0xFF5C6A62)
val CardLight = Color(0xFFFFFDF8)
val CardLine = Color(0xFFE5DCC9)
val Amber = Color(0xFFD9932C)
val Brick = Color(0xFFB3543F)

val DarkBg = Color(0xFF101613)
val DarkBg2 = Color(0xFF0B100D)
val DarkInk = Color(0xFFE8EFE9)
val DarkMuted = Color(0xFFA7B5AB)
val DarkCard = Color(0xFF182019)
val DarkLine = Color(0xFF2B362C)
val DarkGreen = Color(0xFF3CB68C)
val DarkGreenDeep = Color(0xFF2A9C74)
val DarkGreenSoft = Color(0xFF1D2F27)

val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold)
)

private val BN_DIGITS = "০১২৩৪৫৬৭৮৯"

/** সংখ্যাকে বাংলা অঙ্কে বদলায়। */
fun bn(n: Int): String = n.toString().map { if (it.isDigit()) BN_DIGITS[it - '0'] else it }.joinToString("")
fun bn(n: Long): String = n.toString().map { if (it.isDigit()) BN_DIGITS[it - '0'] else it }.joinToString("")
fun bn(s: String): String = s.map { if (it.isDigit()) BN_DIGITS[it - '0'] else it }.joinToString("")

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenDeep,
    secondary = GreenDeep,
    background = Cream,
    onBackground = Ink,
    surface = CardLight,
    onSurface = Ink,
    surfaceVariant = Cream2,
    onSurfaceVariant = InkSoft,
    outline = CardLine,
    error = Brick
)

private val DarkColors = darkColorScheme(
    primary = DarkGreen,
    onPrimary = Color.White,
    primaryContainer = DarkGreenSoft,
    onPrimaryContainer = DarkGreen,
    secondary = DarkGreenDeep,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkBg2,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    error = Color(0xFFD98A7A)
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    titleLarge = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
    titleMedium = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = HindSiliguri, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp)
)

/** darkMode: "system" | "light" | "dark" */
@Composable
fun AmarBoiTheme(darkMode: String, content: @Composable () -> Unit) {
    val dark = when (darkMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
