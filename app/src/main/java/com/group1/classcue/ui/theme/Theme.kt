package com.group1.classcue.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.group1.classcue.R

// ---- Colors taken from our Figma design ----
val Cream = Color(0xFFF6F1EA)        // screen background
val Olive = Color(0xFF8A9A6B)        // main buttons, selected items
val OliveDark = Color(0xFF3B4A1E)    // dark green text, Edit button
val Brown = Color(0xFF5E5547)        // "Up Next" card
val Yellow = Color(0xFFEFE3AC)       // notes, yellow cards
val YellowBright = Color(0xFFF7EC9A) // bottom bar highlight, add buttons
val Sand = Color(0xFFC9BBA5)
val Sage = Color(0xFFB5BFA0)
val Panel = Color(0xFFEFE9E1)        // form section background
val FieldFill = Color(0xFFEAE3D9)    // input boxes
val Ink = Color(0xFF1E1E1E)          // main text
val Muted = Color(0xFF6E6A63)        // secondary text
val NavDark = Color(0xFF333333)      // bottom bar
val ChipGray = Color(0xFFD9D9D9)
val Danger = Color(0xFFB3474A)
val DangerLight = Color(0xFFFFB8B8)

/** Card colors for subjects. Each subject keeps its color everywhere in the app. */
data class CardColors(val background: Color, val title: Color, val text: Color)

val SubjectPalette = listOf(
    CardColors(Olive, Color.White, Color(0xFFF1F3EA)),
    CardColors(Brown, Color.White, Color(0xFFE9E3D8)),
    CardColors(Yellow, Color(0xFF6B6A2A), Color(0xFF5B5A2A)),
    CardColors(Sage, OliveDark, Color(0xFF3F4A2C)),
    CardColors(Sand, Ink, Color(0xFF3A342B)),
)

fun subjectColors(index: Int) = SubjectPalette[index.mod(SubjectPalette.size)]

// ---- Font: Ancizar Sans (same as Figma), included in res/font ----
private fun ancizar(weight: Int) = Font(
    R.font.ancizar_sans,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val AncizarSans = FontFamily(ancizar(400), ancizar(500), ancizar(600), ancizar(700))

private fun Typography.withFont(family: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = family)
    return Typography(
        displayLarge.f(), displayMedium.f(), displaySmall.f(),
        headlineLarge.f(), headlineMedium.f(), headlineSmall.f(),
        titleLarge.f(), titleMedium.f(), titleSmall.f(),
        bodyLarge.f(), bodyMedium.f(), bodySmall.f(),
        labelLarge.f(), labelMedium.f(), labelSmall.f(),
    )
}

@Composable
fun ClassCueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Olive,
            onPrimary = Color.White,
            secondary = Brown,
            background = Cream,
            surface = Cream,
            onBackground = Ink,
            onSurface = Ink,
            error = Danger,
        ),
        typography = Typography().withFont(AncizarSans),
        content = content,
    )
}
