package app.fdroidbackends.extension

import android.content.res.Resources
import android.os.Looper
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import java.util.Arrays
import java.util.Locale

object ThemeHelper {
    const val KEY_AMOLED = "amoled"

    private val amoledState = mutableStateOf(false)

    @Volatile
    private var cachedBaseScheme: ColorScheme? = null

    @Volatile
    private var cachedAmoledScheme: ColorScheme? = null

    private val PURE_BLACK = Color(0xFF000000)
    private val SURFACE_LOW = Color(0xFF060606)
    private val SURFACE_CONTAINER = Color(0xFF0B0B0B)
    private val SURFACE_HIGH = Color(0xFF121212)
    private val SURFACE_HIGHEST = Color(0xFF1A1A1A)

    @JvmStatic
    fun getThemeOptions(): List<String> =
        Arrays.asList("light", "dark", KEY_AMOLED, "followSystem")

    @JvmStatic
    fun isAmoledKey(value: String?): Boolean =
        KEY_AMOLED == value

    @JvmStatic
    fun getAmoledLabel(res: Resources): String {
        val locales = res.configuration.locales
        val lang = if (!locales.isEmpty) {
            locales.get(0)?.language
        } else {
            Locale.getDefault().language
        }
        return if (JavaUtil.equalsIgnoreCase(lang, "ru")) {
            "Тёмная (AMOLED)"
        } else {
            "Dark (AMOLED)"
        }
    }

    @JvmStatic
    fun createAmoledAnnotatedString(res: Resources): AnnotatedString =
        AnnotatedString(getAmoledLabel(res))

    @JvmStatic
    fun setAmoledSelected(selected: Boolean) {
        if (amoledState.value == selected) return
        if (Looper.myLooper() == Looper.getMainLooper()) {
            amoledState.value = selected
        } else {
            JavaUtil.MAIN_HANDLER.post {
                amoledState.value = selected
            }
        }
    }

    @JvmStatic
    fun mapThemeForNightMode(theme: String?): String {
        setAmoledSelected(theme == KEY_AMOLED)
        return if (theme == KEY_AMOLED) "dark" else (theme ?: "followSystem")
    }

    @JvmStatic
    fun maybeApplyAmoledColorScheme(scheme: ColorScheme, darkTheme: Boolean): ColorScheme {
        val isAmoled = amoledState.value
        if (!darkTheme || !isAmoled) return scheme
        val prevBase = cachedBaseScheme
        val prevAmoled = cachedAmoledScheme
        if (prevBase === scheme && prevAmoled != null) {
            return prevAmoled
        }
        val amoled = ColorScheme(
            primary = scheme.primary,
            onPrimary = scheme.onPrimary,
            primaryContainer = scheme.primaryContainer,
            onPrimaryContainer = scheme.onPrimaryContainer,
            inversePrimary = scheme.inversePrimary,
            secondary = scheme.secondary,
            onSecondary = scheme.onSecondary,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            tertiary = scheme.tertiary,
            onTertiary = scheme.onTertiary,
            tertiaryContainer = scheme.tertiaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            background = PURE_BLACK,
            onBackground = scheme.onBackground,
            surface = PURE_BLACK,
            onSurface = scheme.onSurface,
            surfaceVariant = SURFACE_HIGH,
            onSurfaceVariant = scheme.onSurfaceVariant,
            surfaceTint = scheme.surfaceTint,
            inverseSurface = scheme.inverseSurface,
            inverseOnSurface = scheme.inverseOnSurface,
            error = scheme.error,
            onError = scheme.onError,
            errorContainer = scheme.errorContainer,
            onErrorContainer = scheme.onErrorContainer,
            outline = scheme.outline,
            outlineVariant = scheme.outlineVariant,
            scrim = PURE_BLACK,
            surfaceBright = SURFACE_HIGHEST,
            surfaceDim = PURE_BLACK,
            surfaceContainer = SURFACE_CONTAINER,
            surfaceContainerHigh = SURFACE_HIGH,
            surfaceContainerHighest = SURFACE_HIGHEST,
            surfaceContainerLow = SURFACE_LOW,
            surfaceContainerLowest = PURE_BLACK,
            primaryFixed = scheme.primaryFixed,
            primaryFixedDim = scheme.primaryFixedDim,
            onPrimaryFixed = scheme.onPrimaryFixed,
            onPrimaryFixedVariant = scheme.onPrimaryFixedVariant,
            secondaryFixed = scheme.secondaryFixed,
            secondaryFixedDim = scheme.secondaryFixedDim,
            onSecondaryFixed = scheme.onSecondaryFixed,
            onSecondaryFixedVariant = scheme.onSecondaryFixedVariant,
            tertiaryFixed = scheme.tertiaryFixed,
            tertiaryFixedDim = scheme.tertiaryFixedDim,
            onTertiaryFixed = scheme.onTertiaryFixed,
            onTertiaryFixedVariant = scheme.onTertiaryFixedVariant,
        )
        cachedBaseScheme = scheme
        cachedAmoledScheme = amoled
        return amoled
    }
}
