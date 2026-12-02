package id.ikuradachi.patches.crunchyroll.performance

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

private const val DEFAULT_SUBTITLE_FONT = "default.woff2"
private const val FONT_MAP_PATH = "assets/libass-fonts/font-map.txt"
private const val LIBASS_FONTS_PREFIX = "assets/libass-fonts/"
private const val XR_SKYBOX_PATH = "assets/images/black_skybox_android_xr_scenecore.exr"

private val XR_NATIVE_LIB_NAMES = setOf(
    "libimpress_api_jni.so",
    "libandroidx.xr.runtime.openxr.so",
)

private val REGIONAL_SUBTITLE_FONTS = setOf(
    "NotoSansKR-Bold.woff2",
    "AdobeArabic-Bold.woff2",
    "MANGAL.woff2",
    "MeeraInimai-Regular.woff2",
    "NotoSansTamilVariable.woff2",
    "NotoSansTeluguVariable.woff2",
    "NotoSansThai.woff2",
    "gautami.woff2",
    "vrinda.woff2",
    "vrindab.woff2",
)

@Suppress("unused")
val stripBloatAssetsPatch = rawResourcePatch(
    name = "Strip bloat assets",
    description = "Removes unused Android XR 3D spatial environments and XR native libraries, with optional stripping of large CJK and regional libass subtitle fonts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Performance")

    val stripArialUnicodeSubFont = booleanOption(
        key = "stripArialUnicodeSubFont",
        default = false,
        title = "Strip Arial Unicode MS subtitle font",
        description = "Removes arialuni.woff2 (10.8 MiB) from bundled ASS subtitle fonts and remaps Arial Unicode MS to default.woff2. May cause missing glyphs for CJK typesetting.",
    )
    val stripRegionalSubFonts = booleanOption(
        key = "stripRegionalSubFonts",
        default = false,
        title = "Strip regional non-Latin subtitle fonts",
        description = "Removes NotoSansKR-Bold.woff2 and 9 regional non-Latin ASS subtitle fonts (3.0 MiB) and remaps them to default.woff2.",
    )

    execute {
        // Target 1: Unused Android XR 3D spatial environments (.glb) and skybox (.exr)
        listApkEntries("assets/spatial_environments/")
            .asSequence()
            .filterNot { it.endsWith("/") }
            .forEach { delete(it) }

        if (XR_SKYBOX_PATH in listApkEntries("assets/images/")) {
            delete(XR_SKYBOX_PATH)
        }

        // Target 2: Unused Android XR native libraries across all ABIs
        listApkEntries("lib/")
            .asSequence()
            .filter { entry ->
                !entry.endsWith("/") && entry.substringAfterLast('/') in XR_NATIVE_LIB_NAMES
            }
            .forEach { delete(it) }

        // Target 6: Opt-in libass subtitle font stripping with font-map.txt remapping
        val fontsToStrip = buildSet {
            if (stripArialUnicodeSubFont.value == true) {
                add("arialuni.woff2")
            }
            if (stripRegionalSubFonts.value == true) {
                addAll(REGIONAL_SUBTITLE_FONTS)
            }
        }

        if (fontsToStrip.isNotEmpty()) {
            val existingLibassEntries = listApkEntries(LIBASS_FONTS_PREFIX).toSet()
            var removedAny = false

            for (fontFile in fontsToStrip) {
                val entryPath = "$LIBASS_FONTS_PREFIX$fontFile"
                if (entryPath in existingLibassEntries) {
                    delete(entryPath)
                    removedAny = true
                }
            }

            if (removedAny && FONT_MAP_PATH in existingLibassEntries) {
                val fontMapFile = get(FONT_MAP_PATH, copy = true)
                val originalText = fontMapFile.readText()
                val trailingNewline = if (originalText.endsWith("\n")) "\n" else ""
                val updatedText = originalText
                    .lines()
                    .let { lines ->
                        if (trailingNewline.isNotEmpty() && lines.lastOrNull() == "") lines.dropLast(1) else lines
                    }
                    .joinToString("\n") { line ->
                        val colonIndex = line.indexOf(':')
                        if (colonIndex > 0) {
                            val mappedFont = line.substring(colonIndex + 1).trim()
                            if (mappedFont in fontsToStrip) {
                                "${line.substring(0, colonIndex)}: $DEFAULT_SUBTITLE_FONT"
                            } else {
                                line
                            }
                        } else {
                            line
                        }
                    } + trailingNewline

                fontMapFile.writeText(updatedText)
            }
        }
    }
}
