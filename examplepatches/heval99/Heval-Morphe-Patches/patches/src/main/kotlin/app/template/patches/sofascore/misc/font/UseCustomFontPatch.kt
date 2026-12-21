package app.template.patches.sofascore.misc.font

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.roundToInt

/** The weight a Sofascore font resource stands for (it picks weights by resource, not by style). */
internal enum class FontSlotWeight(val weight: Int) { REGULAR(400), MEDIUM(500), BOLD(700) }

/**
 * One of Sofascore's font resources: its file, the weight it stands for, whether it is condensed, and whether it
 * is a fixed-width digit font (score digits, clocks) that stays stock unless the user also replaces digits.
 */
internal class SofascoreFont(
    val path: String,
    val slot: FontSlotWeight,
    val condensed: Boolean = false,
    val tabular: Boolean = false,
) {
    val name: String get() = path.substringAfterLast('/').substringBefore('.')
    val xmlPath: String get() = "res/font/$name.xml"
}

/**
 * The nine font resources Sofascore ships (26.11.30: font/0x7f090000-0x7f090008, no font-family XMLs). XML styles
 * pick a weight by naming one of them (fontFamily=@font/sofascore_sans_bold), Views and the Compose font
 * families load them by id. optimistic_vf has no reference in the code or the resource table; it is replaced
 * like the others. Score digits (roboto_medium_numbers) and mono text (match clocks) are fixed-width so score
 * columns line up; they stay stock unless "Replace score digits" is on (2026-12-19).
 */
internal val SOFASCORE_FONTS = listOf(
    SofascoreFont("res/font/optimistic_vf.ttf", FontSlotWeight.REGULAR),
    SofascoreFont("res/font/roboto_medium_numbers.ttf", FontSlotWeight.MEDIUM, tabular = true),
    SofascoreFont("res/font/sofascore_mono_regular.otf", FontSlotWeight.REGULAR, tabular = true),
    SofascoreFont("res/font/sofascore_sans_bold.otf", FontSlotWeight.BOLD),
    SofascoreFont("res/font/sofascore_sans_bold_condensed.otf", FontSlotWeight.BOLD, condensed = true),
    SofascoreFont("res/font/sofascore_sans_medium.otf", FontSlotWeight.MEDIUM),
    SofascoreFont("res/font/sofascore_sans_medium_condensed.otf", FontSlotWeight.MEDIUM, condensed = true),
    SofascoreFont("res/font/sofascore_sans_regular.otf", FontSlotWeight.REGULAR),
    SofascoreFont("res/font/sofascore_sans_regular_condensed.otf", FontSlotWeight.REGULAR, condensed = true),
)

/** New font resources holding the user's files; each Sofascore font becomes a font-family XML pointing at one. */
internal const val CUSTOM_FONT_RESOURCE = "heval_custom_font"
internal const val CUSTOM_FONT_MEDIUM_RESOURCE = "heval_custom_font_medium"
internal const val CUSTOM_FONT_BOLD_RESOURCE = "heval_custom_font_bold"

/** Width used for the condensed fonts when the custom font has a width axis. */
private const val CONDENSED_WIDTH = 75f

internal class FontAxis(val min: Float, val default: Float, val max: Float)

/** What the patch needs from a font file: its OS/2 weight class and its variation axes (fvar), by tag. */
internal class FontInfo(val weightClass: Int?, val axes: Map<String, FontAxis>)

private fun ByteArray.hasFontMagic(): Boolean {
    if (size < 4) return false
    val tag = ByteBuffer.wrap(this, 0, 4).int
    return tag == 0x00010000 || tag == 0x4f54544f || tag == 0x74727565 || tag == 0x74746366
}

/** Reads the OS/2 weight class and the fvar axes of a TTF/OTF (the first face of a collection). */
internal fun readFontInfo(bytes: ByteArray): FontInfo = runCatching {
    val buffer = ByteBuffer.wrap(bytes)
    fun u16(at: Int) = buffer.getShort(at).toInt() and 0xFFFF
    fun fixed(at: Int) = buffer.getInt(at) / 65536f
    // A collection ("ttcf") lists the offset of each face's table directory; Android loads face 0.
    val base = if (buffer.getInt(0) == 0x74746366) buffer.getInt(12) else 0
    val tables = (0 until u16(base + 4)).associate { index ->
        val record = base + 12 + 16 * index
        String(bytes, record, 4, Charsets.ISO_8859_1) to buffer.getInt(record + 8)
    }
    val weightClass = tables["OS/2"]?.let { u16(it + 4) }?.takeIf { it in 1..1000 }
    val axes = linkedMapOf<String, FontAxis>()
    tables["fvar"]?.let { fvar ->
        val axesOffset = u16(fvar + 4)
        val axisSize = u16(fvar + 10)
        for (index in 0 until u16(fvar + 8)) {
            val record = fvar + axesOffset + axisSize * index
            axes[String(bytes, record, 4, Charsets.ISO_8859_1)] =
                FontAxis(fixed(record + 4), fixed(record + 8), fixed(record + 12))
        }
    }
    FontInfo(weightClass, axes)
}.getOrElse { FontInfo(null, emptyMap()) }

private fun Float.axisValue(): String =
    if (this == roundToInt().toFloat()) roundToInt().toString() else "%.2f".format(java.util.Locale.ROOT, this)

/**
 * The font-family XML that replaces one Sofascore font. A variable font with a weight axis is set to the
 * resource's weight (clamped to the axis), and condensed resources get a narrower width when the font has a
 * width axis. A static font keeps its own weight: Android does not make a regular file bold here.
 */
internal fun fontFamilyXml(resource: String, info: FontInfo, slot: FontSlotWeight, condensed: Boolean): String {
    val wght = info.axes["wght"]
    val wdth = info.axes["wdth"]
    val weight = (wght?.let { slot.weight.toFloat().coerceIn(it.min, it.max).roundToInt() }
        ?: info.weightClass ?: slot.weight).coerceIn(1, 1000)
    val settings = buildList {
        if (wght != null) add("'wght' $weight")
        if (condensed && wdth != null) add("'wdth' ${CONDENSED_WIDTH.coerceIn(wdth.min, wdth.max).axisValue()}")
    }
    val variation = if (settings.isEmpty()) "" else "\n        android:fontVariationSettings=\"${settings.joinToString(", ")}\""
    return """
        |<?xml version="1.0" encoding="utf-8"?>
        |<font-family xmlns:android="http://schemas.android.com/apk/res/android">
        |    <font
        |        android:font="@font/$resource"
        |        android:fontStyle="normal"
        |        android:fontWeight="$weight"$variation />
        |</font-family>
        |""".trimMargin()
}

private class CustomFont(val resource: String, val bytes: ByteArray) {
    val info = readFontInfo(bytes)
    // OpenType with CFF outlines starts with "OTTO"; everything else is stored as .ttf.
    val path = "res/font/$resource." + if (ByteBuffer.wrap(bytes, 0, 4).int == 0x4f54544f) "otf" else "ttf"
}

private fun loadFont(label: String, path: String, resource: String): CustomFont {
    val source = File(path.trim())
    if (!source.isFile) throw PatchException("$label not found: $source")
    val bytes = source.readBytes()
    if (!bytes.hasFontMagic()) throw PatchException("$label $source is not a TTF/OTF font")
    return CustomFont(resource, bytes)
}

private val fontFileOption = filePathOption(
    key = "fontFile",
    default = "",
    title = "Font file",
    description = "TTF or OTF file to use for Sofascore's text. A variable font also gives the medium and bold weights.",
    required = true,
    allowedExtensions = listOf("ttf", "otf"),
) { !it.isNullOrBlank() }

private val mediumFontFileOption = filePathOption(
    key = "mediumFontFile",
    default = "",
    title = "Medium font file",
    description = "Optional TTF or OTF file for medium text. Without it, medium text uses the font file.",
    required = false,
    allowedExtensions = listOf("ttf", "otf"),
) { true }

private val boldFontFileOption = filePathOption(
    key = "boldFontFile",
    default = "",
    title = "Bold font file",
    description = "Optional TTF or OTF file for bold text. Without it, bold text uses the font file.",
    required = false,
    allowedExtensions = listOf("ttf", "otf"),
) { true }

private val replaceDigitsOption = booleanOption(
    key = "replaceDigits",
    default = false,
    title = "Replace score digits",
    description = "Also uses the font for scores and clocks. Off keeps Sofascore's fixed-width digits so columns line up.",
    required = true,
)

/**
 * Adds the user's font file (and the optional medium and bold files) as new font resources and turns
 * Sofascore's font resources into font-family XMLs of the same name and id that point at one of them with the
 * weight that resource stands for: seven of the nine by default, all nine with the replace-digits option (the
 * two tabular digit fonts otherwise stay stock so scores and clocks keep fixed-width digits). The app loads
 * those resources through its XML styles, Views and Compose font families, so this covers the app's own text; Android's system/emoji fallbacks are unchanged.
 * With a variable font each resource gets its own weight (and condensed ones a narrower width) from the
 * font's axes; with static files, medium and bold text use the medium/bold files when given and the font
 * file's own weight otherwise.
 */
@Suppress("unused")
val useCustomFontPatch = resourcePatch(
    name = "Use custom font",
    description = "Replaces Sofascore's fonts with TTF or OTF files you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    fontFileOption()
    mediumFontFileOption()
    boldFontFileOption()
    replaceDigitsOption()

    execute {
        val regular = loadFont("Font file", fontFileOption.value.orEmpty(), CUSTOM_FONT_RESOURCE)
        val medium = mediumFontFileOption.value?.takeIf { it.isNotBlank() }
            ?.let { loadFont("Medium font file", it, CUSTOM_FONT_MEDIUM_RESOURCE) }
        val bold = boldFontFileOption.value?.takeIf { it.isNotBlank() }
            ?.let { loadFont("Bold font file", it, CUSTOM_FONT_BOLD_RESOURCE) }

        // 1. The user's files become new font resources; the patcher gives them ids after the stock ones.
        val existing = listApkEntries("res/font/")
        for (font in listOfNotNull(regular, medium, bold)) {
            if (existing.any { it.substringAfterLast('/').substringBefore('.') == font.resource }) {
                throw PatchException("${font.path} already exists")
            }
            get(font.path, false).writeBytes(font.bytes)
        }

        // 2. Each stock font file becomes a font-family XML with the same name, so its resource id, the
        //    styles and the code that name it stay the same.
        //    The fixed-width digit fonts stay stock unless the user asked for them too.
        val targets = SOFASCORE_FONTS.filter { replaceDigitsOption.value == true || !it.tabular }
        decode(*targets.map { it.path }.toTypedArray())
        for (font in targets) {
            if (!get(font.path).isFile) throw PatchException("${font.path} not found")
            val custom = when (font.slot) {
                FontSlotWeight.REGULAR -> regular
                FontSlotWeight.MEDIUM -> medium ?: regular
                FontSlotWeight.BOLD -> bold ?: regular
            }
            delete(font.path)
            get(font.xmlPath, false).writeText(fontFamilyXml(custom.resource, custom.info, font.slot, font.condensed))
        }
    }
}
