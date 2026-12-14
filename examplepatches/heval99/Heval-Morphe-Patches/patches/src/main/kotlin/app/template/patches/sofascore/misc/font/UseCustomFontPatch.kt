package app.template.patches.sofascore.misc.font

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import java.io.File

/** The nine font resources Sofascore ships; every XML style and Compose Typeface.create load resolves to one of them. */
internal val SOFASCORE_FONT_FILES = listOf(
    "res/font/optimistic_vf.ttf",
    "res/font/roboto_medium_numbers.ttf",
    "res/font/sofascore_mono_regular.otf",
    "res/font/sofascore_sans_bold.otf",
    "res/font/sofascore_sans_bold_condensed.otf",
    "res/font/sofascore_sans_medium.otf",
    "res/font/sofascore_sans_medium_condensed.otf",
    "res/font/sofascore_sans_regular.otf",
    "res/font/sofascore_sans_regular_condensed.otf",
)

private fun File.hasFontMagic(): Boolean {
    val header = ByteArray(4)
    inputStream().use { input ->
        var read = 0
        while (read < header.size) {
            val count = input.read(header, read, header.size - read)
            if (count <= 0) return false
            read += count
        }
    }
    val tag = header.joinToString("") { "%02x".format(it) }
    return tag == "00010000" || tag == "4f54544f" || tag == "74727565" || tag == "74746366"
}

private val fontFileOption = filePathOption(
    key = "fontFile",
    default = "",
    title = "Font file",
    description = "TTF or OTF file to use for every Sofascore text style.",
    required = true,
    allowedExtensions = listOf("ttf", "otf"),
) { !it.isNullOrBlank() }

/**
 * Replaces all nine of Sofascore's font files with one user-supplied TTF/OTF. The app loads those
 * resources through its XML styles and Compose Typeface.create calls, so this covers the app's own
 * text without touching every caller; Android's system/emoji fallbacks are not changed. Bold,
 * condensed and score digits use the same file; Android synthesises bold where needed.
 */
@Suppress("unused")
val useCustomFontPatch = resourcePatch(
    name = "Use custom font",
    description = "Replaces Sofascore's font resources with a TTF or OTF file you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    fontFileOption()

    execute {
        val source = File(fontFileOption.value?.trim().orEmpty())
        if (!source.isFile) throw PatchException("Font file not found: $source")
        if (!source.hasFontMagic()) throw PatchException("$source is not a TTF/OTF font")
        val bytes = source.readBytes()
        if (bytes.isEmpty()) throw PatchException("Font file is empty: $source")

        decode(*SOFASCORE_FONT_FILES.toTypedArray())
        for (path in SOFASCORE_FONT_FILES) {
            val target = get(path)
            if (!target.isFile) throw PatchException("$path not found")
            target.writeBytes(bytes)
        }
    }
}
