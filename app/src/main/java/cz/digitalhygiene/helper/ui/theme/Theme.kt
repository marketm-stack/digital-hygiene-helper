package cz.digitalhygiene.helper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Whimsical Woods Palette
private val RosyGranite = Color(0xFF80727B) // Primary / Accents
private val GreyOlive = Color(0xFF909580)   // Secondary / Highlights
private val Ebony = Color(0xFF545643)       // Dark Text / High contrast elements
private val LilacAsh = Color(0xFFBBACC1)    // Muted accents / Surface variants
private val SoftBlush = Color(0xFFF1DEDE)   // Background / Light card surfaces

private val LightColorScheme = lightColorScheme(
    primary = RosyGranite,
    secondary = GreyOlive,
    tertiary = Ebony,
    background = SoftBlush,
    surface = Color(0xFFFBF4F4), // Slightly lighter soft blush for high contrast card surface
    surfaceVariant = LilacAsh,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Ebony,
    onSurface = Ebony,
    onSurfaceVariant = Ebony
)

private val DarkColorScheme = darkColorScheme(
    primary = RosyGranite,
    secondary = GreyOlive,
    tertiary = LilacAsh,
    background = Ebony,
    surface = Color(0xFF5D5F4D), // Darker grey-olive variant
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
