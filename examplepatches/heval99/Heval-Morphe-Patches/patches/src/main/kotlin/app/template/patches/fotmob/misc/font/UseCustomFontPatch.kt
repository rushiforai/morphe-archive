package app.template.patches.fotmob.misc.font

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import org.w3c.dom.Element
import java.io.File
import java.nio.ByteBuffer

/** FotMob's one text font file (a variable Roboto Flex); every flex_* family and the code name it. */
internal const val FOTMOB_FONT_FILE = "res/font/roboto_flex.ttf"

/** The digits-only font of the scores (static medium). */
internal const val FOTMOB_NUMBERS_FONT_FILE = "res/font/roboto_medium_numbers.ttf"

/** The font families that point at [FOTMOB_FONT_FILE] with a weight and variation settings each. */
internal val FOTMOB_FONT_FAMILIES = listOf(
    "flex_bold", "flex_extra_bold", "flex_medium", "flex_native_ad_body", "flex_native_ad_title",
    "flex_regular", "flex_semi_bold", "flex_splash_tagline",
).map { "res/font/$it.xml" }

/** New font resources for the optional static medium and bold files. */
internal const val FOTMOB_CUSTOM_MEDIUM_RESOURCE = "heval_custom_font_medium"
internal const val FOTMOB_CUSTOM_BOLD_RESOURCE = "heval_custom_font_bold"

private fun ByteArray.hasFontMagic(): Boolean {
    if (size < 4) return false
    val tag = ByteBuffer.wrap(this, 0, 4).int
    // TrueType, OpenType CFF ("OTTO") or Apple "true". Font collections ("ttcf") are refused: stored under a
    // .ttf name, Android would load only their first font.
    return tag == 0x00010000 || tag == 0x4f54544f || tag == 0x74727565
}

private fun readFont(label: String, path: String): ByteArray {
    val source = File(path.trim())
    if (!source.isFile) throw PatchException("$label not found: $source")
    val bytes = source.readBytes()
    if (!bytes.hasFontMagic()) throw PatchException("$label $source is not a single TTF/OTF font")
    return bytes
}

/** OpenType with CFF outlines starts with "OTTO"; everything else is stored as .ttf. */
private fun ByteArray.fontExtension() = if (ByteBuffer.wrap(this, 0, 4).int == 0x4f54544f) "otf" else "ttf"

private val fontFileOption = filePathOption(
    key = "fontFile",
    default = "",
    title = "Font file",
    description = "TTF or OTF file to use for FotMob's text. A variable font also gives the medium and bold weights.",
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
    description = "Optional TTF or OTF file for semi-bold and bold text. Without it, they use the font file.",
    required = false,
    allowedExtensions = listOf("ttf", "otf"),
) { true }

/** The attribute of [element] whose name ends in ":[local]" (android: and app: both), or null. */
private fun Element.attributesNamed(local: String) = (0 until attributes.length)
    .map { attributes.item(it) }
    .filter { it.nodeName == local || it.nodeName.endsWith(":$local") }

/**
 * Ported from Sofascore's "Use custom font" (2026-12-18) for FotMob's layout, which differs: FotMob has one
 * font file, a variable Roboto Flex, and eight font-family XMLs (flex_regular, flex_bold, ...) that all point
 * at it with a weight and variation settings ('wght', 'wdth', 'YTAS', 'YTDE'); the XML themes, the code-set
 * Typeface loader and Compose name those families or the file.
 * 1. The user's font file replaces roboto_flex.ttf's bytes under the same name and id, so every family and
 *    every direct use get it. Android reads the format from the file's contents, so an OTF works there too.
 *    A variable font gets each family's weight (and width, when it has a 'wdth' axis) from the stock
 *    variation settings; axes it lacks are ignored. A static font is used as it is in every family.
 * 2. The score digits font (roboto_medium_numbers.ttf) gets the medium file, else the font file.
 * 3. With a medium or bold file, each family entry of weight 500-599 (medium) or 600 and up (semi-bold,
 *    bold, extra bold) points at that file, added as a new font resource, without variation settings.
 * Use system font is a runtime switch: while it is on it still replaces these families with the system
 * font (and Burmese keeps FotMob's system font), so the two patches can be included together.
 */
@Suppress("unused")
val useCustomFontPatch = resourcePatch(
    name = "Use custom font",
    description = "Replaces FotMob's font with TTF or OTF files you choose. Use system font wins while it is on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    fontFileOption()
    mediumFontFileOption()
    boldFontFileOption()

    execute {
        val regular = readFont("Font file", fontFileOption.value.orEmpty())
        val medium = mediumFontFileOption.value?.takeIf { it.isNotBlank() }?.let { readFont("Medium font file", it) }
        val bold = boldFontFileOption.value?.takeIf { it.isNotBlank() }?.let { readFont("Bold font file", it) }

        // Everything the patch rewrites must still be there (loud failure on a font rework).
        decode(FOTMOB_FONT_FILE, FOTMOB_NUMBERS_FONT_FILE, *FOTMOB_FONT_FAMILIES.toTypedArray())
        for (path in listOf(FOTMOB_FONT_FILE, FOTMOB_NUMBERS_FONT_FILE) + FOTMOB_FONT_FAMILIES) {
            if (!get(path).isFile) throw PatchException("$path not found")
        }

        // 1. and 2. Same files, new contents.
        get(FOTMOB_FONT_FILE).writeBytes(regular)
        get(FOTMOB_NUMBERS_FONT_FILE).writeBytes(medium ?: regular)

        // 3. The optional static files: new resources, and the heavier family entries point at them.
        val existing = listApkEntries("res/font/")
        fun add(resource: String, bytes: ByteArray): String {
            if (existing.any { it.substringAfterLast('/').substringBefore('.') == resource }) {
                throw PatchException("res/font/$resource already exists")
            }
            get("res/font/$resource.${bytes.fontExtension()}", false).writeBytes(bytes)
            return "@font/$resource"
        }
        val mediumRef = medium?.let { add(FOTMOB_CUSTOM_MEDIUM_RESOURCE, it) }
        val boldRef = bold?.let { add(FOTMOB_CUSTOM_BOLD_RESOURCE, it) }
        if (mediumRef == null && boldRef == null) return@execute

        val stockRef = "@font/" + FOTMOB_FONT_FILE.substringAfterLast('/').substringBefore('.')
        for (path in FOTMOB_FONT_FAMILIES) {
            document(path).use { doc ->
                val fonts = doc.getElementsByTagName("font")
                if (fonts.length == 0) throw PatchException("$path has no <font> entry")
                for (index in 0 until fonts.length) {
                    val font = fonts.item(index) as Element
                    val refs = font.attributesNamed("font")
                    if (refs.isEmpty() || refs.any { it.nodeValue != stockRef }) {
                        throw PatchException("$path: a <font> no longer points at $stockRef: ${refs.map { it.nodeValue }}")
                    }
                    val weight = font.attributesNamed("fontWeight").firstOrNull()?.nodeValue?.toIntOrNull()
                        ?: throw PatchException("$path: a <font> has no fontWeight")
                    val target = when {
                        weight >= 600 -> boldRef
                        weight >= 500 -> mediumRef
                        else -> null
                    } ?: continue
                    refs.forEach { it.nodeValue = target }
                    font.attributesNamed("fontVariationSettings").forEach { font.removeAttribute(it.nodeName) }
                }
            }
        }
    }
}
