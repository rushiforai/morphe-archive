package app.fxaccent.patches.firefox.accent

import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Material You: the system color palettes of Android 12+ (generated from the wallpaper or picked in
 * the system settings), exposed as public framework colors `android.R.color.system_<palette>_<tone>`.
 *
 * Every purple tone of Firefox is mapped at patch time to the system color of the closest tone:
 * accent purples to `system_accent1_*`, and the grays and tinted grays of backgrounds, surfaces and text
 * to `system_neutral1_*`, the neutral palette the system settings take their backgrounds from (the surface
 * colors of Material 3). The secondary palette `system_accent2_*` is not used: in the vibrant and expressive
 * styles it has another hue than the backgrounds of the system. On Android 16+ the background grays take the
 * Material surface tokens instead (`system_surface_container_*`, see [surfaceTokenId]), like the system settings.
 *
 * Whether system colors are used is decided at runtime by [RuntimeExtension.CLASS], from the setting
 * added to Settings > Customize.
 */
internal object SystemColors {

    /** Suffixes of the system colors, and the Material tone (CIELAB L*) of each. */
    private val SUFFIXES = intArrayOf(0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000)
    private val TONES = intArrayOf(100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0)

    /**
     * Ids of the first color (`_0`) of each palette. Public API since Android 12 (API 31): the ids never
     * change, and the 13 colors of a palette have consecutive ids.
     * Source: frameworks/base/core/res/res/values/public-final.xml.
     */
    private const val NEUTRAL1_0 = 0x0106001d
    private const val ACCENT1_0 = 0x01060037

    enum class Palette(val resourcePrefix: String, val firstId: Int) {
        ACCENT("system_accent1", ACCENT1_0),

        /** Neutral palette: the backgrounds and surfaces of the system come from it. */
        NEUTRAL("system_neutral1", NEUTRAL1_0),
    }

    fun paletteOf(argb: Int): Palette? = when (argb and 0xFFFFFF) {
        in PurplePalette.ACCENT, in PurplePalette.INFORMATION -> Palette.ACCENT
        in PurplePalette.SURFACES, in PurplePalette.TINTED, in PurplePalette.NEUTRALS -> Palette.NEUTRAL
        else -> null
    }

    /** All system color ids start with this: android.R.color (0x0106xxxx). */
    private const val COLOR_ID_BASE = 0x01060000

    /**
     * Material surface tokens (Android 14+, used from [SURFACE_TOKENS_SDK]) for the backgrounds of Firefox, by the role the gray has
     * in its color scheme (AcornColors.kt): the system settings draw their background with
     * `system_surface_container_*`. These tokens are computed by the system at their own tones and chroma, not
     * taken from `system_neutral1_*`, so the backgrounds only match the system ones with them.
     * Values: the low 16 bits of the android.R.color ids (frameworks/base/core/res/res/values/public-final.xml).
     */
    private val SURFACE_TOKENS = mapOf(
        // Light theme
        0xFCFBFF to 0x006e, // novaGray0: surfaceContainerLow -> system_surface_container_low_light
        0xF7F6FB to 0x0070, // novaGray5: background, surface, surfaceContainer -> system_surface_container_light
        0xEFEDF2 to 0x0071, // novaGray10: surfaceContainerHigh -> system_surface_container_high_light
        0xE3E2E7 to 0x0072, // novaGray15: surfaceContainerHighest -> system_surface_container_highest_light
        // Dark theme
        0x171519 to 0x0099, // novaGray80: surfaceContainerLow -> system_surface_container_low_dark
        0x1D1B1F to 0x009b, // novaGray75: background, surface, surfaceContainer -> system_surface_container_dark
        0x252428 to 0x009c, // novaGray70: surfaceContainerHigh -> system_surface_container_high_dark
        0x312F33 to 0x009d, // novaGray65: surfaceContainerHighest -> system_surface_container_highest_dark
        // Homepage gradient, start and end: the background of the system, a bit lighter at the end
        0xF7EAE8 to 0x0070, // -> system_surface_container_light
        0xF8F3F4 to 0x006e, // -> system_surface_container_low_light
        0x0A1A3B to 0x009b, // -> system_surface_container_dark
        0x293564 to 0x009e, // -> system_surface_bright_dark
        // Private scheme (AcornColors privateColorScheme, fx_mobile_private_*), dark in both themes: the dark token
        // of the same tone, one step darker than the normal dark theme, so private browsing still stands apart.
        0x0D0321 to 0x009a, // surfaceContainerLowest, surfaceDim -> system_surface_container_lowest_dark
        0x11042B to 0x009f, // surfaceContainerLow -> system_surface_dim_dark
        0x180E30 to 0x0099, // background, surface, surfaceContainer -> system_surface_container_low_dark
        0x20163A to 0x009b, // surfaceContainerHigh -> system_surface_container_dark
        0x281D44 to 0x009d, // surfaceContainerHighest, surfaceVariant, surfaceBright -> system_surface_container_highest_dark
    )

    /**
     * Tones the backgrounds are pinned to, in XML and Compose alike. The background of Firefox (novaGray5, tone
     * 97.1, and novaGray75, tone 10.1) takes the tones the system settings of Android 12-15 draw their background
     * with: `system_neutral1_50` and `_900`. By its own tone novaGray5 would land between `_10` and `_50`, lighter
     * than the system.
     */
    private val BACKGROUND_TONES = mapOf(
        0xF7F6FB to 95,
        0x1D1B1F to 10,
        // The private background: XML resources can only take whole tones, so Compose takes the same one, or the
        // window (status and navigation bars, homepage) and the toolbar get two shades of the same color.
        0x180E30 to 10,
        0x20163A to 10,
        0x281D44 to 20, // the address bar and sheets of the private mode, a step lighter
    )

    /**
     * `surfaceBright` of the Compose color schemes: the cards of the main menu, the tab tray and the homepage.
     * The system settings of Android 16+ draw their cards with these tokens. By the color of the scheme.
     */
    private val SURFACE_BRIGHT_TOKENS = mapOf(
        0xFFFFFF to 0x0073, // light theme, novaWhite -> system_surface_bright_light
        0x312F33 to 0x009e, // dark theme, novaGray65 -> system_surface_bright_dark
    )

    /**
     * The `fxDynamicColor` key of [argb] as `surfaceBright`, or null: its surface_bright token from
     * [SURFACE_TOKENS_SDK], its own tone below.
     */
    fun surfaceBrightKey(argb: Int): Int? {
        val token = SURFACE_BRIGHT_TOKENS[argb and 0xFFFFFF] ?: return null
        return (dynamicKey(Palette.NEUTRAL, argb) and 0xFFFFFF) or (token shl 24)
    }

    /**
     * The first Android version where the surface tokens are used: 16 (API 36). The tokens exist since
     * Android 14 (API 34), but the system settings of Android 14 and 15 still draw their background with
     * `system_neutral1_50` / `_900` ([BACKGROUND_TONES]). Android 16 moved them to
     * `system_surface_container_*` (Material 3 Expressive).
     */
    const val SURFACE_TOKENS_SDK = 36

    /** The id (android.R.color) of the Material surface token for [argb], if it has one. */
    fun surfaceTokenId(argb: Int): Int? = SURFACE_TOKENS[argb and 0xFFFFFF]?.let { COLOR_ID_BASE + it }

    /**
     * The key of the exact tone of [argb] in [palette], for `fxDynamicColor`: the low byte of the id of the
     * lighter system tone next to it (bits 0-7), of the darker one (bits 8-15), and the weight of the darker
     * one, 0..255 (bits 16-23). The palettes only have 13 tones, so the tones of Firefox in between them,
     * such as the dark grays of backgrounds and surfaces, are mixed from the two closest.
     *
     * Bits 24-31: the low byte of the id of the surface token ([surfaceTokenId]) to use instead from
     * [SURFACE_TOKENS_SDK], or 0.
     */
    fun dynamicKey(palette: Palette, argb: Int): Int {
        val tone = (if (palette == Palette.NEUTRAL) BACKGROUND_TONES[argb and 0xFFFFFF]?.toDouble() else null)
            ?: lStar(argb).coerceIn(0.0, 100.0)
        // TONES is descending: find TONES[i] >= tone >= TONES[i + 1].
        val i = (0 until TONES.size - 1).firstOrNull { tone >= TONES[it + 1] } ?: (TONES.size - 2)
        val weight = ((TONES[i] - tone) / (TONES[i] - TONES[i + 1]) * 255).roundToInt().coerceIn(0, 255)

        val lighter = palette.firstId - COLOR_ID_BASE + i
        val darker = lighter + 1
        val toneKey = when (weight) {
            0 -> lighter or (lighter shl 8)
            255 -> darker or (darker shl 8)
            else -> lighter or (darker shl 8) or (weight shl 16)
        }
        val token = surfaceTokenId(argb)?.takeIf { palette == Palette.NEUTRAL }?.minus(COLOR_ID_BASE) ?: 0
        check(token in 0..0xFF) { "A surface token id does not fit in the key" }
        return toneKey or (token shl 24)
    }

    /** The XML reference to the system color with the tone closest to [argb]. */
    fun resourceReference(palette: Palette, argb: Int) =
        "@android:color/${palette.resourcePrefix}_${SUFFIXES[toneIndex(argb)]}"

    /** The id (android.R.color) of the system color with the tone closest to [argb]. */
    fun resourceId(palette: Palette, argb: Int) = palette.firstId + toneIndex(argb)

    private fun toneIndex(argb: Int): Int {
        val tone = BACKGROUND_TONES[argb and 0xFFFFFF]?.toDouble() ?: lStar(argb)
        return TONES.indices.minBy { abs(TONES[it] - tone) }
    }

    /** CIELAB lightness (0..100) of an sRGB color, which is the tone of Material color palettes. */
    private fun lStar(argb: Int): Double {
        fun linear(channel: Int): Double {
            val c = channel / 255.0
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }

        val y = 0.2126 * linear((argb shr 16) and 0xFF) +
            0.7152 * linear((argb shr 8) and 0xFF) +
            0.0722 * linear(argb and 0xFF)
        return if (y > 216.0 / 24389.0) 116 * cbrt(y) - 16 else y * 24389.0 / 27.0
    }

    /**
     * Adds the runtime helpers to [host]:
     *
     * - `fxSystemColor(I)I`: the system color of a framework color id, or 0 below Android 12, when system
     *   colors are turned off in the settings, or if it cannot be read. System colors are opaque, so 0 is
     *   never a valid color.
     * - `fxDynamicColor(II)I`: (key of [dynamicKey], fallback ARGB) -> the system color of that tone (or of
     *   its surface token on Android 16+) with the alpha of the fallback, or the fallback.
     * - `fxDynamicColor(J)J`: the same for a long with the key in the high 32 bits and the fallback
     *   ARGB in the low 32 bits, as patched into `Color(0xAARRGGBB)` literals. Returns 0x00000000AARRGGBB.
     *
     * @return The smali reference of `fxDynamicColor(J)J`.
     */
    fun addHelpers(host: MutableClass): String {
        val type = host.type

        // Kept in a try block: reading the application by reflection or the color must never
        // throw out of a static initializer, which would crash Firefox.
        host.addSmaliMethod(
            "public static fxSystemColor(I)I",
            """
                .registers 5
                sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v1, 0x1f
                if-lt v0, v1, :unavailable
                :try_start
                invoke-static { }, ${RuntimeExtension.ENABLED}
                move-result v0
                if-eqz v0, :unavailable
                # The palette picked in Settings, if there is one.
                invoke-static { p0 }, ${RuntimeExtension.PALETTE_COLOR}
                move-result v0
                if-eqz v0, :system_palette
                return v0
                :system_palette
                const-string v0, "android.app.ActivityThread"
                invoke-static { v0 }, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;
                move-result-object v0
                const-string v1, "currentApplication"
                const/4 v2, 0x0
                new-array v3, v2, [Ljava/lang/Class;
                invoke-virtual { v0, v1, v3 }, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
                move-result-object v0
                const/4 v1, 0x0
                new-array v3, v2, [Ljava/lang/Object;
                invoke-virtual { v0, v1, v3 }, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :system
                check-cast v0, Landroid/content/Context;
                invoke-virtual { v0, p0 }, Landroid/content/Context;->getColor(I)I
                move-result v0
                return v0
                :system
                invoke-static { }, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;
                move-result-object v0
                const/4 v1, 0x0
                invoke-virtual { v0, p0, v1 }, Landroid/content/res/Resources;->getColor(ILandroid/content/res/Resources${'$'}Theme;)I
                move-result v0
                return v0
                :try_end
                .catchall { :try_start .. :try_end } :failed
                :failed
                move-exception v0
                :unavailable
                const/4 v0, 0x0
                return v0
            """,
        )

        // (key, fallback): the system color of the tone of the key, mixed from its two system tones,
        // with the alpha of the fallback. The fallback if there is no system color.
        host.addMethod(
            name = "fxDynamicColor",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "I",
            parameters = listOf("I", "I"),
            smali = """
                const/high16 v8, 0x1060000
                ushr-int/lit8 v0, p0, 0x18
                if-eqz v0, :tone
                sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v2, $SURFACE_TOKENS_SDK
                if-lt v1, v2, :tone
                add-int/2addr v0, v8
                invoke-static { v0 }, $type->fxSystemColor(I)I
                move-result v1
                if-nez v1, :combine
                :tone
                and-int/lit16 v0, p0, 0xff
                add-int/2addr v0, v8
                invoke-static { v0 }, $type->fxSystemColor(I)I
                move-result v1
                if-eqz v1, :fallback
                ushr-int/lit8 v2, p0, 0x10
                and-int/lit16 v2, v2, 0xff
                if-eqz v2, :combine
                ushr-int/lit8 v0, p0, 0x8
                and-int/lit16 v0, v0, 0xff
                add-int/2addr v0, v8
                invoke-static { v0 }, $type->fxSystemColor(I)I
                move-result v3
                if-eqz v3, :combine
                rsub-int v4, v2, 0xff
                const/4 v5, 0x0
                ushr-int/lit8 v6, v1, 0x0
                and-int/lit16 v6, v6, 0xff
                mul-int/2addr v6, v4
                ushr-int/lit8 v7, v3, 0x0
                and-int/lit16 v7, v7, 0xff
                mul-int/2addr v7, v2
                add-int/2addr v6, v7
                div-int/lit16 v6, v6, 0xff
                shl-int/lit8 v6, v6, 0x0
                or-int/2addr v5, v6
                ushr-int/lit8 v6, v1, 0x8
                and-int/lit16 v6, v6, 0xff
                mul-int/2addr v6, v4
                ushr-int/lit8 v7, v3, 0x8
                and-int/lit16 v7, v7, 0xff
                mul-int/2addr v7, v2
                add-int/2addr v6, v7
                div-int/lit16 v6, v6, 0xff
                shl-int/lit8 v6, v6, 0x8
                or-int/2addr v5, v6
                ushr-int/lit8 v6, v1, 0x10
                and-int/lit16 v6, v6, 0xff
                mul-int/2addr v6, v4
                ushr-int/lit8 v7, v3, 0x10
                and-int/lit16 v7, v7, 0xff
                mul-int/2addr v7, v2
                add-int/2addr v6, v7
                div-int/lit16 v6, v6, 0xff
                shl-int/lit8 v6, v6, 0x10
                or-int/2addr v5, v6
                move v1, v5
                :combine
                const v0, 0xffffff
                and-int/2addr v1, v0
                const/high16 v0, -0x1000000
                and-int/2addr v0, p1
                or-int/2addr v1, v0
                return v1
                :fallback
                return p1
            """,
        )

        host.addMethod(
            name = "fxDynamicColor",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "J",
            parameters = listOf("J"),
            smali = """
                const/16 v0, 0x20
                ushr-long v2, p0, v0
                long-to-int v0, v2
                long-to-int v1, p0
                invoke-static { v0, v1 }, $type->fxDynamicColor(II)I
                move-result v0
                int-to-long v2, v0
                const-wide v0, 0xffffffffL
                and-long/2addr v2, v0
                return-wide v2
            """,
        )

        // The same as a packed Compose Color: the ARGB in the high 32 bits (an sRGB Color).
        host.addSmaliMethod(
            "public static fxDynamicPackedColor(J)J",
            """
                .registers 5
                invoke-static/range { p0 .. p1 }, $type->fxDynamicColor(J)J
                move-result-wide v0
                const/16 v2, 0x20
                shl-long v0, v0, v2
                return-wide v0
            """,
        )

        return "$type->fxDynamicColor(J)J"
    }

    /** The smali reference of `fxDynamicPackedColor(J)J`, which [addHelpers] adds to [host]. */
    fun packedHelper(host: MutableClass) = "${host.type}->fxDynamicPackedColor(J)J"

    /**
     * Adds `fxDynamicColor_<key>(I)I` to [host], which calls `fxDynamicColor(II)I` with a fixed key.
     * Used for `Color(Int)` literals, where there is no free register for the id.
     *
     * @return The smali reference of the method.
     */
    fun addIntHelper(host: MutableClass, key: Int): String {
        val name = "fxDynamicColor_%08x".format(key)
        if (host.methods.none { it.name == name }) {
            host.addMethod(
                name = name,
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                returnType = "I",
                parameters = listOf("I"),
                smali = """
                    const v0, $key
                    invoke-static { v0, p0 }, ${host.type}->fxDynamicColor(II)I
                    move-result v0
                    return v0
                """,
            )
        }
        return "${host.type}->$name(I)I"
    }
}
