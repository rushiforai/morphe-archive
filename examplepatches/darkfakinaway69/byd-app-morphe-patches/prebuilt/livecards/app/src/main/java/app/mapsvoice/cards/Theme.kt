package app.mapsvoice.cards

import android.graphics.Typeface
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// The colours of the BYD Destroyer Services app, where the card's data comes from. The cards' surface
// (surfaceContainer) is also in the extension's CarInfoCard, for the card's own background: change both.
private val Light = lightColorScheme(
    primary = Color(0xFF3A5BA9), onPrimary = Color.White,
    primaryContainer = Color(0xFFDAE2FF), onPrimaryContainer = Color(0xFF001848),
    secondary = Color(0xFF585E71), secondaryContainer = Color(0xFFDDE2F9), onSecondaryContainer = Color(0xFF151B2C),
    tertiary = Color(0xFF735471), tertiaryContainer = Color(0xFFFFD6F9),
    surface = Color(0xFFFAF8FF), surfaceContainer = Color(0xFFEEEDF4), surfaceContainerLowest = Color.White,
    surfaceContainerHigh = Color(0xFFFAF8FF), surfaceContainerHighest = Color(0xFFE3E2E9),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFB2C5FF), onPrimary = Color(0xFF002B74),
    primaryContainer = Color(0xFF1F438F), onPrimaryContainer = Color(0xFFDAE2FF),
    secondary = Color(0xFFC1C6DD), secondaryContainer = Color(0xFF414659), onSecondaryContainer = Color(0xFFDDE2F9),
    tertiary = Color(0xFFE1BBDC), tertiaryContainer = Color(0xFF5A3D58),
    surface = Color(0xFF121318), surfaceContainer = Color(0xFF1E1F25), surfaceContainerLowest = Color(0xFF0D0E13),
    surfaceContainerHigh = Color(0xFF292A2F), surfaceContainerHighest = Color(0xFF3F4047),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
)

/** The cards' fonts, given by Maps' side: the font of Maps' own text, as in the music card. */
internal class Fonts(regular: Typeface, medium: Typeface) {
    private val regular = FontFamily(regular)
    private val bold = FontFamily(Typeface.create(medium, FontWeight.Bold.weight, false))
    private val medium = FontFamily(medium)

    // Numbers and titles in medium. A loaded font has one weight, so each style names the font of its weight.
    val typography = Typography().run {
        copy(
            displaySmall = displaySmall.medium(), headlineSmall = headlineSmall.medium(),
            headlineMedium = headlineMedium.copy(fontFamily = bold, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
            titleLarge = titleLarge.medium(), titleMedium = titleMedium.medium(), labelLarge = labelLarge.medium(),
            bodyLarge = bodyLarge.regular(), bodyMedium = bodyMedium.regular(),
        )
    }

    // No extra space between letters: Material's is meant for Roboto.
    private fun TextStyle.medium() = copy(fontFamily = medium, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
    private fun TextStyle.regular() = copy(fontFamily = regular, fontWeight = FontWeight.Normal, letterSpacing = 0.sp)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CardTheme(dark: Boolean, fonts: Fonts, content: @Composable () -> Unit) = MaterialExpressiveTheme(
    colorScheme = if (dark) Dark else Light,
    motionScheme = MotionScheme.expressive(),
    typography = fonts.typography,
    content = content,
)
