package tw.pamogug.manager.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** One accent, the yellow-green of a rider's safety vest, on nearly black or nearly white. */
private val DARK = darkColorScheme(
    primary = Color(0xFFD3EE5C), onPrimary = Color(0xFF1F2600),
    primaryContainer = Color(0xFF3B4700), onPrimaryContainer = Color(0xFFEAFF9C),
    secondary = Color(0xFFC6C9B2), onSecondary = Color(0xFF2E3221),
    secondaryContainer = Color(0xFF2D3023), onSecondaryContainer = Color(0xFFE2E5CD),
    tertiary = Color(0xFFC6C9B2), onTertiary = Color(0xFF2E3221),
    background = Color(0xFF0E0F0C), onBackground = Color(0xFFE9EAE0),
    surface = Color(0xFF0E0F0C), onSurface = Color(0xFFE9EAE0),
    surfaceVariant = Color(0xFF2B2D25), onSurfaceVariant = Color(0xFFA9AC9C),
    surfaceContainerLowest = Color(0xFF090A07), surfaceContainerLow = Color(0xFF151612), surfaceContainer = Color(0xFF191B15),
    surfaceContainerHigh = Color(0xFF24261F), surfaceContainerHighest = Color(0xFF2F3128),
    outline = Color(0xFF7C7F71), outlineVariant = Color(0xFF34362D),
)

private val LIGHT = lightColorScheme(
    primary = Color(0xFF526100), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCF27A), onPrimaryContainer = Color(0xFF181E00),
    secondary = Color(0xFF5C604A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E6CF), onSecondaryContainer = Color(0xFF191D0B),
    tertiary = Color(0xFF5C604A), onTertiary = Color.White,
    background = Color(0xFFFAFAF3), onBackground = Color(0xFF1A1C16),
    surface = Color(0xFFFAFAF3), onSurface = Color(0xFF1A1C16),
    surfaceVariant = Color(0xFFE2E4D5), onSurfaceVariant = Color(0xFF565949),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF5F5EC), surfaceContainer = Color(0xFFEFF0E5),
    surfaceContainerHigh = Color(0xFFE6E8DB), surfaceContainerHighest = Color(0xFFDFE1D3),
    outline = Color(0xFF76796A), outlineVariant = Color(0xFFC8CABB),
)

@Composable
fun ManagerTheme(dynamicColour: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        dynamicColour -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DARK
        else -> LIGHT
    }
    MaterialTheme(colors, content = content)
}
