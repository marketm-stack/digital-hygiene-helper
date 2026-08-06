package cz.digitalhygiene.helper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Enhanced Whimsical Woods Palette
private val RichPurple = Color(0xFF6B4E71)     // Primary / Accents / Active states
private val GreyOlive = Color(0xFF909580)      // Secondary / Highlights
private val Ebony = Color(0xFF545643)          // Dark Text / Ebony contrast elements
private val ForestGreen = Color(0xFF3A5A40)    // Success states / Trend indicators / Positive metrics
private val LilacAsh = Color(0xFFBBACC1)       // Muted accents / Surface variants
private val SoftBlush = Color(0xFFF1DEDE)      // Background / Soft blush

private val LightColorScheme = lightColorScheme(
    primary = RichPurple,
    secondary = GreyOlive,
    tertiary = ForestGreen,
    background = SoftBlush,
    surface = Color(0xFFFFFFFF),       // Clear white surface for card distinction
    surfaceVariant = LilacAsh,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Ebony,
    onSurface = Ebony,
    onSurfaceVariant = Ebony
)

private val DarkColorScheme = darkColorScheme(
    primary = RichPurple,
    secondary = GreyOlive,
    tertiary = ForestGreen,
    background = Ebony,
    surface = Color(0xFF1F201B),       // High contrast dark surface
    surfaceVariant = LilacAsh,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = SoftBlush,
    onSurface = SoftBlush,
    onSurfaceVariant = Ebony
)

@Composable
fun DigitalHygieneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
