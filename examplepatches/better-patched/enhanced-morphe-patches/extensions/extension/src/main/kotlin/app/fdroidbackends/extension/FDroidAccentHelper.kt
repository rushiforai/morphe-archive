package app.fdroidbackends.extension

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Looper
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color
import app.fdroidbackends.settings.FDroidColorPickerActivity
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Custom accent color store and Material 3 tonal palette generator for F-Droid 2.0+.
 * Uses Compose mutableIntStateOf so FDroidContent recomposes live without restarting the app.
 */
object FDroidAccentHelper {
    private const val KEY_CUSTOM_ACCENT = "fdroid_enhanced_custom_accent_color"

    private val accentArgbState = mutableIntStateOf(0)

    @Volatile
    private var loaded = false

    @Volatile
    private var lastDarkTheme: Boolean? = null

    @Volatile
    private var cachedSchemeRef: ColorScheme? = null

    @Volatile
    private var cachedSeedArgb: Int = 0

    @Volatile
    private var cachedDarkFlag: Boolean = false

    @Volatile
    private var cachedResultScheme: ColorScheme? = null

    @JvmField
    val PRESET_COLORS = intArrayOf(
        0xFF00897B.toInt(), // Emerald
        0xFF26A69A.toInt(), // Teal
        0xFF00ACC1.toInt(), // Cyan
        0xFF1E88E5.toInt(), // Blue
        0xFF3F51B5.toInt(), // Indigo
        0xFF7C4DFF.toInt(), // Deep Purple
        0xFF8E24AA.toInt(), // Violet
        0xFFD81B60.toInt(), // Pink
        0xFFEC407A.toInt(), // Rose
        0xFFE53935.toInt(), // Red
        0xFFF4511E.toInt(), // Coral
        0xFFFB8C00.toInt(), // Amber
        0xFFFDD835.toInt(), // Yellow
        0xFF43A047.toInt(), // Green
        0xFF546E7A.toInt(), // Slate
    )

    private val PRESET_NAMES_EN = arrayOf(
        "Emerald", "Teal", "Cyan", "Blue", "Indigo",
        "Deep Purple", "Violet", "Pink", "Rose", "Red",
        "Coral", "Amber", "Yellow", "Green", "Slate",
    )

    private val PRESET_NAMES_RU = arrayOf(
        "Изумрудный", "Бирюзовый", "Голубой", "Синий", "Индиго",
        "Фиолетовый", "Пурпурный", "Малиновый", "Розовый", "Красный",
        "Коралловый", "Янтарный", "Жёлтый", "Зелёный", "Серо-синий",
    )

    @JvmStatic
    fun ensureLoaded(context: Context) {
        if (loaded) return
        val saved = InstallBackendPrefs.prefs(context).getInt(KEY_CUSTOM_ACCENT, 0)
        val normalized = if (saved == 0) 0 else (0xFF000000.toInt() or (saved and 0x00FFFFFF))
        loaded = true
        publishState(normalized)
    }

    private fun publishState(argb: Int) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            accentArgbState.intValue = argb
        } else {
            JavaUtil.MAIN_HANDLER.post {
                accentArgbState.intValue = argb
            }
        }
    }

    @JvmStatic
    fun getAccentArgb(): Int = accentArgbState.intValue

    @JvmStatic
    fun getAccentArgb(context: Context): Int {
        ensureLoaded(context)
        return accentArgbState.intValue
    }

    @JvmStatic
    fun setCustomAccentColor(context: Context, argb: Int) {
        val normalized = if (argb == 0) 0 else (0xFF000000.toInt() or (argb and 0x00FFFFFF))
        loaded = true
        InstallBackendPrefs.prefs(context).edit().putInt(KEY_CUSTOM_ACCENT, normalized).apply()
        publishState(normalized)
    }

    @JvmStatic
    fun getPresetColors(): IntArray = PRESET_COLORS.clone()

    @JvmStatic
    fun getPresetNames(context: Context): Array<String> =
        (if (InstallBackendPrefs.isRussian(context)) PRESET_NAMES_RU else PRESET_NAMES_EN).clone()

    @JvmStatic
    fun isRussian(context: Context): Boolean = InstallBackendPrefs.isRussian(context)

    @JvmStatic
    fun isAmoledActive(context: Context): Boolean {
        val theme = InstallBackendPrefs.prefs(context).getString("theme", "followSystem")
        return theme == ThemeHelper.KEY_AMOLED
    }

    @JvmStatic
    fun isDynamicColorsEnabled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return false
        return InstallBackendPrefs.prefs(context).getBoolean("dynamicColors", false)
    }

    @JvmStatic
    fun isDarkUi(context: Context): Boolean {
        val cached = lastDarkTheme
        val theme = InstallBackendPrefs.prefs(context).getString("theme", "followSystem")
        return when (theme) {
            "light" -> false
            "dark", ThemeHelper.KEY_AMOLED -> true
            else -> {
                if (cached != null) {
                    cached
                } else {
                    val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    night == Configuration.UI_MODE_NIGHT_YES
                }
            }
        }
    }

    @JvmStatic
    fun formatHexColor(argb: Int): String = JavaUtil.formatHexColor(argb)

    @JvmStatic
    fun parseHexColor(raw: String?): Int? = JavaUtil.parseHexColor(raw)

    @JvmStatic
    fun getAccentTitle(context: Context): String =
        if (InstallBackendPrefs.isRussian(context)) "Акцентный цвет" else "Accent color"

    @JvmStatic
    fun getAccentSubtitle(context: Context, argb: Int): String {
        val ru = InstallBackendPrefs.isRussian(context)
        if (argb == 0) {
            return if (ru) "По умолчанию (системный)" else "Default (System / Theme)"
        }
        val hex = formatHexColor(argb)
        val names = if (ru) PRESET_NAMES_RU else PRESET_NAMES_EN
        for (i in PRESET_COLORS.indices) {
            if ((PRESET_COLORS[i] and 0x00FFFFFF) == (argb and 0x00FFFFFF)) {
                return "${names[i]} ($hex)"
            }
        }
        return hex
    }

    @JvmStatic
    fun openColorPicker(context: Context) {
        ensureLoaded(context)
        val intent = Intent(context, FDroidColorPickerActivity::class.java)
        if (context !is android.app.Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
            // Activity missing or launch blocked.
        }
    }

    @JvmStatic
    fun relativeLuminance(argb: Int): Double {
        val r = linearize(((argb shr 16) and 0xFF) / 255.0)
        val g = linearize(((argb shr 8) and 0xFF) / 255.0)
        val b = linearize((argb and 0xFF) / 255.0)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearize(c: Double): Double =
        if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    /**
     * Reads accentArgbState inside FDroidContent so MaterialTheme recomposes immediately on change.
     * Runs before ThemeHelper.maybeApplyAmoledColorScheme so AMOLED pure black surfaces stay intact.
     */
    @JvmStatic
    fun maybeApplyCustomAccentColorScheme(scheme: ColorScheme, darkTheme: Boolean): ColorScheme {
        lastDarkTheme = darkTheme
        val seed = accentArgbState.intValue
        if (seed == 0) return scheme

        if (cachedSchemeRef === scheme && cachedSeedArgb == seed && cachedDarkFlag == darkTheme) {
            cachedResultScheme?.let { return it }
        }

        val hsl = FloatArray(3)
        rgbToHsl(seed, hsl)
        val hue = hsl[0]
        val sat = hsl[1]
        val seedL = hsl[2]

        val primarySat = if (sat < 0.08f) sat else clamp(max(sat, 0.62f), 0.45f, 0.96f)
        val secondarySat = if (sat < 0.08f) sat else clamp(primarySat * 0.72f, 0.25f, 0.84f)
        val tertiaryHue = (hue + 40.0f) % 360.0f
        val tertiarySat = if (sat < 0.08f) sat else clamp(primarySat * 0.78f, 0.30f, 0.88f)

        val darkPrimary = hslToArgb(hue, primarySat, clamp(seedL, 0.48f, 0.60f))
        val lightPrimary = hslToArgb(hue, primarySat, clamp(seedL, 0.34f, 0.52f))

        val primary = if (darkTheme) darkPrimary else lightPrimary
        val onPrimary = pickOnColor(primary, hue, primarySat)
        val primaryContainer = if (darkTheme) {
            hslToArgb(hue, clamp(primarySat * 0.92f, 0.25f, 0.92f), 0.24f)
        } else {
            hslToArgb(hue, primarySat, 0.90f)
        }
        val onPrimaryContainer = if (darkTheme) {
            hslToArgb(hue, primarySat, 0.94f)
        } else {
            hslToArgb(hue, primarySat, 0.13f)
        }
        val inversePrimary = if (darkTheme) {
            hslToArgb(hue, primarySat, 0.40f)
        } else {
            hslToArgb(hue, primarySat, 0.74f)
        }

        val secondary = if (darkTheme) {
            hslToArgb(hue, secondarySat, 0.58f)
        } else {
            hslToArgb(hue, secondarySat, 0.42f)
        }
        val onSecondary = pickOnColor(secondary, hue, secondarySat)
        val secondaryContainer = if (darkTheme) {
            hslToArgb(hue, clamp(primarySat * 0.80f, 0.18f, 0.84f), 0.23f)
        } else {
            hslToArgb(hue, secondarySat, 0.90f)
        }
        val onSecondaryContainer = if (darkTheme) {
            hslToArgb(hue, primarySat, 0.94f)
        } else {
            hslToArgb(hue, secondarySat, 0.14f)
        }

        val tertiary = if (darkTheme) {
            hslToArgb(tertiaryHue, tertiarySat, 0.60f)
        } else {
            hslToArgb(tertiaryHue, tertiarySat, 0.42f)
        }
        val onTertiary = pickOnColor(tertiary, tertiaryHue, tertiarySat)
        val tertiaryContainer = if (darkTheme) {
            hslToArgb(tertiaryHue, tertiarySat, 0.24f)
        } else {
            hslToArgb(tertiaryHue, tertiarySat, 0.90f)
        }
        val onTertiaryContainer = if (darkTheme) {
            hslToArgb(tertiaryHue, tertiarySat, 0.94f)
        } else {
            hslToArgb(tertiaryHue, tertiarySat, 0.14f)
        }

        val updated = ColorScheme(
            primary = Color(primary),
            onPrimary = Color(onPrimary),
            primaryContainer = Color(primaryContainer),
            onPrimaryContainer = Color(onPrimaryContainer),
            inversePrimary = Color(inversePrimary),
            secondary = Color(secondary),
            onSecondary = Color(onSecondary),
            secondaryContainer = Color(secondaryContainer),
            onSecondaryContainer = Color(onSecondaryContainer),
            tertiary = Color(tertiary),
            onTertiary = Color(onTertiary),
            tertiaryContainer = Color(tertiaryContainer),
            onTertiaryContainer = Color(onTertiaryContainer),
            background = scheme.background,
            onBackground = scheme.onBackground,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceVariant,
            onSurfaceVariant = scheme.onSurfaceVariant,
            surfaceTint = Color(primary),
            inverseSurface = scheme.inverseSurface,
            inverseOnSurface = scheme.inverseOnSurface,
            error = scheme.error,
            onError = scheme.onError,
            errorContainer = scheme.errorContainer,
            onErrorContainer = scheme.onErrorContainer,
            outline = scheme.outline,
            outlineVariant = scheme.outlineVariant,
            scrim = scheme.scrim,
            surfaceBright = scheme.surfaceBright,
            surfaceDim = scheme.surfaceDim,
            surfaceContainer = scheme.surfaceContainer,
            surfaceContainerHigh = scheme.surfaceContainerHigh,
            surfaceContainerHighest = scheme.surfaceContainerHighest,
            surfaceContainerLow = scheme.surfaceContainerLow,
            surfaceContainerLowest = scheme.surfaceContainerLowest,
            primaryFixed = Color(hslToArgb(hue, primarySat, 0.90f)),
            primaryFixedDim = Color(hslToArgb(hue, primarySat, 0.78f)),
            onPrimaryFixed = Color(hslToArgb(hue, primarySat, 0.12f)),
            onPrimaryFixedVariant = Color(hslToArgb(hue, primarySat, 0.28f)),
            secondaryFixed = Color(hslToArgb(hue, secondarySat, 0.90f)),
            secondaryFixedDim = Color(hslToArgb(hue, secondarySat, 0.78f)),
            onSecondaryFixed = Color(hslToArgb(hue, secondarySat, 0.12f)),
            onSecondaryFixedVariant = Color(hslToArgb(hue, secondarySat, 0.28f)),
            tertiaryFixed = Color(hslToArgb(tertiaryHue, tertiarySat, 0.90f)),
            tertiaryFixedDim = Color(hslToArgb(tertiaryHue, tertiarySat, 0.78f)),
            onTertiaryFixed = Color(hslToArgb(tertiaryHue, tertiarySat, 0.12f)),
            onTertiaryFixedVariant = Color(hslToArgb(tertiaryHue, tertiarySat, 0.28f)),
        )

        cachedSchemeRef = scheme
        cachedSeedArgb = seed
        cachedDarkFlag = darkTheme
        cachedResultScheme = updated
        return updated
    }

    private fun pickOnColor(bgArgb: Int, hue: Float, sat: Float): Int =
        if (relativeLuminance(bgArgb) > 0.36) {
            hslToArgb(hue, min(sat, 0.45f), 0.14f)
        } else {
            0xFFFFFFFF.toInt()
        }

    private fun rgbToHsl(argb: Int, outHsl: FloatArray) {
        val r = ((argb shr 16) and 0xFF) / 255.0f
        val g = ((argb shr 8) and 0xFF) / 255.0f
        val b = (argb and 0xFF) / 255.0f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val d = maxC - minC
        val l = (maxC + minC) * 0.5f
        val h: Float
        val s: Float
        if (d == 0.0f) {
            h = 0.0f
            s = 0.0f
        } else {
            s = if (l > 0.5f) d / (2.0f - maxC - minC) else d / (maxC + minC)
            h = when (maxC) {
                r -> ((g - b) / d) + (if (g < b) 6.0f else 0.0f)
                g -> ((b - r) / d) + 2.0f
                else -> ((r - g) / d) + 4.0f
            } * 60.0f
        }
        outHsl[0] = h
        outHsl[1] = s
        outHsl[2] = l
    }

    private fun hslToArgb(h: Float, s: Float, l: Float): Int {
        val c = (1.0f - abs(2.0f * l - 1.0f)) * s
        val m = l - c * 0.5f
        val x = c * (1.0f - abs(((h / 60.0f) % 2.0f) - 1.0f))
        val r: Float
        val g: Float
        val b: Float
        when {
            h < 60.0f -> { r = c; g = x; b = 0.0f }
            h < 120.0f -> { r = x; g = c; b = 0.0f }
            h < 180.0f -> { r = 0.0f; g = c; b = x }
            h < 240.0f -> { r = 0.0f; g = x; b = c }
            h < 300.0f -> { r = x; g = 0.0f; b = c }
            else -> { r = c; g = 0.0f; b = x }
        }
        val ri = clampInt((r + m).times(255.0f).roundToInt(), 0, 255)
        val gi = clampInt((g + m).times(255.0f).roundToInt(), 0, 255)
        val bi = clampInt((b + m).times(255.0f).roundToInt(), 0, 255)
        return (0xFF shl 24) or (ri shl 16) or (gi shl 8) or bi
    }

    private fun clamp(v: Float, minV: Float, maxV: Float): Float = max(minV, min(maxV, v))
    private fun clampInt(v: Int, minV: Int, maxV: Int): Int = max(minV, min(maxV, v))
}
