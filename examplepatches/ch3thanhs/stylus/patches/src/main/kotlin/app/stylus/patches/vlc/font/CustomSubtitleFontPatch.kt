package app.stylus.patches.vlc.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.stylus.patches.vlc.shared.Constants.COMPATIBILITY_VLC
import java.io.DataInputStream
import java.io.File

private const val EXTENSION_CLASS =
    "Lapp/stylus/extension/vlc/patches/CustomSubtitleFontPatch;"

private val allowedFontExtensions = setOf("ttf", "otf")
private val fontSignatures = setOf(0x00010000, 0x4f54544f, 0x74727565)

private val customFontFileOption = stringOption(
    key = "customFontFile",
    default = null,
    title = "Subtitle font",
    description = "The file path to your subtitle font. Tap the file picker and select it. " +
        "The font must be in TTF or OTF format.",
    required = true,
)

@Suppress("unused")
val customSubtitleFontVlcPatch = patch(
    name = "Custom subtitle font",
    description = "Uses a custom font for VLC text subtitles. " +
        "Bitmap subtitles and tracks with their own styling may be unaffected.",
    default = false,
) {
    category("Font")
    compatibleWith(COMPATIBILITY_VLC)
    customFontFileOption()
    extendWith("extensions/extension.mpe")

    execute {
        val path = customFontFileOption.value?.trim()
            ?: throw PatchException("No custom font was provided.")
        val fontFile = File(path)
        if (!fontFile.isFile || fontFile.extension.lowercase() !in allowedFontExtensions) {
            throw PatchException("Select a TTF or OTF subtitle font.")
        }
        if (fontFile.length() < 12 ||
            DataInputStream(fontFile.inputStream()).use { it.readInt() } !in fontSignatures
        ) {
            throw PatchException("Invalid subtitle font header.")
        }

        fontFile.copyTo(resourceFile("assets/stylus/subtitle.ttf"), overwrite = true)

        LibVlcConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->configure(Landroid/content/Context;Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """.trimIndent(),
        )
    }
}
