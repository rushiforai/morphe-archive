package dev.mozkey.panta.patches.theme

import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Constants.PANTA_FULL_RELEASES
import com.akshaykadam.pixelboard.patches.shared.ResourcePatchContext
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import java.io.ByteArrayOutputStream

private val GLASS_PICTURES = listOf("citrus", "waves", "night", "petals", "dusk")

/**
 * One of the themes 「液体ガラス」 switches between, by the picture behind or as the user likes: [ink] is
 * the letters' colour, [sheet] what popups and the like (which are not glass) are filled with.
 */
internal class GlassTheme(
    val name: String,
    val labels: String,
    val expression: String,
    val ink: Long,
    val sheet: Long,
    val veil: Long,
) {
    val darkLetters = veil == 0L
}

private fun darkLetters(name: String, ink: Long) =
    GlassTheme(name, "color_label_black", "color_expression_light", ink, 0xFFF3F2F0, 0x000000)

private fun lightLetters(name: String, ink: Long) =
    GlassTheme(name, "color_label_white", "color_expression_dark", ink, 0xFF1D1E24, 0xFFFFFF)

/**
 * The accent of the few things Gboard still paints itself (the microphone while it listens, buttons on its
 * pages): under dark and under light letters, then as a colour of letters. Enter and all that is Panta's
 * has the user's exact accent (Glass.accent()), these the nearest.
 */
internal class GlassAccent(
    val name: String,
    private val underDark: Long,
    private val underLight: Long,
    private val strongDark: Long,
    private val strongLight: Long,
) {
    fun fill(theme: GlassTheme) = if (theme.darkLetters) underDark else underLight
    fun strong(theme: GlassTheme) = if (theme.darkLetters) strongDark else strongLight
}

/** Names are Glass.ACCENTS, in the same order; the first goes without its name in the theme's. */
internal val GLASS_ACCENTS = listOf(
    GlassAccent("orange", 0xFFFF7A1F, 0xFFC73600, 0xFFA42D00, 0xFFFFAD76),
    GlassAccent("red", 0xFFF14D47, 0xFFD61711, 0xFFB0130E, 0xFFF8ADAB),
    GlassAccent("pink", 0xFFEE4C93, 0xFFD01466, 0xFFAA1054, 0xFFF7A9CB),
    GlassAccent("purple", 0xFFA36AF6, 0xFF853AF3, 0xFF6A0FF0, 0xFFD0B2FA),
    GlassAccent("blue", 0xFF3E85FF, 0xFF005CFB, 0xFF004BCD, 0xFF9FC2FF),
    GlassAccent("sky", 0xFF18A8E8, 0xFF10739F, 0xFF0D5B7E, 0xFF75CBF1),
    GlassAccent("teal", 0xFF12A594, 0xFF0D776B, 0xFF0A6056, 0xFF18D8C1),
    GlassAccent("green", 0xFF3DAA4B, 0xFF2B7935, 0xFF23632C, 0xFF80D28B),
)

internal fun glassThemeName(theme: GlassTheme, accent: GlassAccent) =
    theme.name + if (accent == GLASS_ACCENTS.first()) "" else "_${accent.name}"

private fun shade(theme: GlassTheme) = if (theme.darkLetters) "light" else "dark"

/** Names and inks are Glass.LETTERS and LETTER_INKS, in the same order. */
internal val GLASS_THEMES = listOf(
    darkLetters("light", 0xFF14130F),
    lightLetters("dark", 0xFFFFFFFF),
    darkLetters("navy", 0xFF12264F),
    darkLetters("brown", 0xFF4A2A12),
    darkLetters("green", 0xFF0F3B2A),
    darkLetters("wine", 0xFF5C1224),
    lightLetters("cream", 0xFFFFF1CF),
    lightLetters("sky", 0xFFCDE9FF),
    lightLetters("pink", 0xFFFFD9E4),
    lightLetters("lime", 0xFFE3F7C0),
)

/**
 * Gboard's own keyboard without its colours for the ground and the keys: dev.mozkey.bridge.GlassLayer
 * draws a picture and glass behind it. Everything else stays readable without them.
 */
internal val pantaGlassThemeResourcePatch = resourcePatch(
    description = "Generate the Liquid Glass themes and bundle their pictures.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        if (packageMetadata.versionName in PANTA_FULL_RELEASES) {
            GLASS_THEMES.forEach { writeGlassTheme(it) }
            GLASS_THEMES.distinctBy { it.darkLetters }.forEach { theme ->
                GLASS_ACCENTS.forEach {
                    get("assets/theme/style_sheet_glass_accent_${it.name}_${shade(theme)}.binarypb", false)
                        .writeBytes(glassAccentSheet(theme, it))
                }
            }
            GLASS_PICTURES.forEach { copyPicture(it) }
        }
    }
}

context(context: ResourcePatchContext)
private fun writeGlassTheme(theme: GlassTheme) = with(context) {
    listOf(theme.labels, theme.expression, "color_common", "color_rules", "color_rules_border").forEach {
        check(get("assets/theme/style_sheet_$it.binarypb", false).isFile) { "No Gboard style sheet '$it'" }
    }
    fun write(name: String, bytes: ByteArray) = get("assets/theme/$name.binarypb", false).writeBytes(bytes)
    write("style_sheet_glass_${theme.name}", glassSheet(theme))
    write("style_sheet_glass_${theme.name}_border", glassBorderSheet(theme))
    GLASS_ACCENTS.forEach { write("theme_package_metadata_glass_${glassThemeName(theme, it)}", glassMetadata(theme, it)) }
}

context(context: ResourcePatchContext)
private fun copyPicture(name: String) = with(context) {
    val stream = object {}.javaClass.classLoader.getResourceAsStream("panta/glass/$name.webp")
        ?: error("Missing bundled picture: $name")
    val target = get("assets/mozkey/glass/$name.webp", false)
    target.parentFile?.mkdirs()
    stream.use { input -> target.outputStream().use { input.copyTo(it) } }
}

// ---- what is in the files ----

private const val BACKGROUND = 1
private const val FOREGROUND = 2
private const val ELEVATION = 17

internal fun glassSheet(theme: GlassTheme): ByteArray = Pb().apply {
    rule(
        listOf(
            ".keyboard-base-area", ".keyboard-body-area", ".keyboard-body-area.for-non-prime-body",
            ".keyboard-header-area", ".keyboard-header-area.for-expression-nav", ".keyboard-header-area.panel",
            ".keyboard-header-area.panel.v2", ".candidates-area", ".keyboard-title-frame", ".keyboard-title-frame.v2",
            ".navbar-white-for-light",
            // The bar and the tabs under Gboard's pages of symbols; the picked one gets a lens (GlassPage).
            ".navbar.for-expression-footer", ".navbar.for-expression-footer.panel", ".navbar.for-expression-footer.panel.v2",
            ".scrollable-expression-tab", ".scrollable-expression-tab:selected",
            ".scrollable-expression-tab.v2", ".scrollable-expression-tab.v2:selected",
        ),
        BACKGROUND, 0,
    )
    // The microphone is an icon like its neighbours; its disc shows only while it listens.
    rule(listOf(".background-icon.for-mic"), BACKGROUND, 0)
    color("default_keyboard_background_primary_color", theme.sheet)
    color("default_keyboard_background_secondary_color", theme.sheet)
    color("default_popup_background_color", theme.sheet)
    color("navbar_background", 0)
    color("default_label_color", theme.ink)
    color("default_popup_label_color", theme.ink)
    color("default_popup_label_color_pressed", theme.ink)
    color("default_generic_accent_color_contrast", theme.ink)
    color("default_generic_accent_color_pressed_contrast", theme.ink)
    // Chips and cards on Gboard's pages; the keyboard's own keys are cleared by the rules.
    color("default_bordered_key_color", theme.veil or 0x14000000)
    color("default_bordered_key_color_pressed", theme.veil or 0x29000000)
    color("default_bordered_key_dark_color", theme.veil or 0x14000000)
    color("default_bordered_key_dark_color_pressed", theme.veil or 0x29000000)
    color("default_bordered_key_dark_color_contrast", theme.ink)
    color("default_transparent_key_color_pressed", theme.veil or 0x14000000)
    color("default_borderless_space_bar_color", 0)
    color("default_borderless_space_bar_color_pressed", 0)
    color("default_pill_shaped_key_color", 0)
    color("default_pill_shaped_key_color_pressed", 0)
    color("color_generic_extension_background_activated", theme.sheet)
    color("color_clipboard_item_background", theme.veil or 0x14000000)
}.bytes()

internal fun glassAccentSheet(theme: GlassTheme, accent: GlassAccent): ByteArray = Pb().apply {
    val fill = accent.fill(theme)
    rule(listOf(".track.for-gesture"), FOREGROUND, fill)
    rule(listOf(".background-icon.for-mic:activated"), BACKGROUND, fill)
    color("default_generic_accent_color", fill)
    color("default_generic_accent_color_pressed", fill)
    color("default_generic_accent_color_strong", accent.strong(theme))
    // It lies on the glass and lets its rim through.
    color("default_action_key_background_color", fill and 0xFFFFFF or 0xC7000000)
    color("default_action_key_background_color_pressed", fill and 0xFFFFFF or 0xE0000000)
}.bytes()

internal fun glassBorderSheet(theme: GlassTheme): ByteArray = Pb().apply {
    // The selectors of Gboard's own rules (style_sheet_default_border): the last one wins.
    rule(
        listOf(
            ".keytop", ".keytop.with-popup", ".keytop:pressed", ".keytop.with-popup:pressed",
            ".keytop.dark", ".keytop.for-capslock-key", ".keytop.for-modifier-key",
            ".keytop.dark:pressed", ".keytop.for-capslock-key:pressed", ".keytop.for-modifier-key:pressed",
            // Enter's glass is in the accent itself (GlassLayer).
            ".keytop.for-action-key", ".keytop.for-action-key:hovered", ".keytop.for-action-key:pressed",
        ),
        BACKGROUND, 0,
    )
    message(1) {
        text(1, ".keytop")
        number(2, ELEVATION.toLong())
        message(3) { double(10, 0.0) }
    }
    color("default_pill_shaped_key_color", 0)
    color("default_pill_shaped_key_color_pressed", 0)
    color("default_keyboard_background_header_color", 0)
}.bytes()

internal fun glassMetadata(theme: GlassTheme, accent: GlassAccent): ByteArray = Pb().apply {
    listOf(
        "color_common", theme.labels, theme.expression, "color_rules", "glass_${theme.name}",
        "glass_accent_${accent.name}_${shade(theme)}",
    ).forEach {
        text(2, "style_sheet_$it.binarypb")
    }
    message(3) {
        number(1, 1)
        text(2, "style_sheet_color_rules_border.binarypb")
        text(2, "style_sheet_glass_${theme.name}_border.binarypb")
    }
    if (theme.darkLetters) number(8, 1)
}.bytes()

/** Writes the little of the protobuf format that Gboard's themes need. */
private class Pb {
    private val out = ByteArrayOutputStream()

    fun bytes(): ByteArray = out.toByteArray()

    private fun varint(value: Long) {
        var v = value
        while (v and 0x7FL.inv() != 0L) {
            out.write((v and 0x7F).toInt() or 0x80)
            v = v ushr 7
        }
        out.write(v.toInt())
    }

    fun number(field: Int, value: Long) {
        varint(field.toLong() shl 3)
        varint(value)
    }

    fun double(field: Int, value: Double) {
        varint((field.toLong() shl 3) or 1)
        val bits = java.lang.Double.doubleToLongBits(value)
        for (i in 0 until 8) out.write((bits ushr (8 * i)).toInt() and 0xFF)
    }

    fun raw(field: Int, bytes: ByteArray) {
        varint((field.toLong() shl 3) or 2)
        varint(bytes.size.toLong())
        out.write(bytes)
    }

    fun text(field: Int, s: String) = raw(field, s.toByteArray(Charsets.UTF_8))

    fun message(field: Int, fill: Pb.() -> Unit) = raw(field, Pb().apply(fill).bytes())

    fun rule(selectors: List<String>, property: Int, argb: Long) = message(1) {
        selectors.forEach { text(1, it) }
        number(2, property.toLong())
        message(3) { number(1, argb) }
    }

    fun color(name: String, argb: Long) = message(2) {
        text(1, name)
        message(2) { number(1, argb) }
    }
}
