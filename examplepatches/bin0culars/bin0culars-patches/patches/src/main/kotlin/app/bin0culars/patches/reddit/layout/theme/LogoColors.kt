/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5578
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.patches.reddit.layout.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

private const val ACCENT_LOGO_PREFIX = "bin0culars_theme_accent"

private val ACCENT_PALETTES = 1..3

private val LOGO_SHADES = mapOf(
    "ff4500" to 500,
    "ff6101" to 300,
)

private val EYE_SHADES = mapOf(
    "ff6600" to 300,
    "ff4500" to 400,
    "fc4301" to 500,
    "f43f07" to 500,
    "e53812" to 600,
    "d4301f" to 700,
)

private val EYE_GRADIENTS = mapOf(
    "__3" to "_eye_l",
    "__4" to "_eye_r",
)

internal fun addAccentLogos(names: List<String>) {
    ACCENT_PALETTES.forEach { palette ->
        names.forEach { name ->
            val accentName = "$ACCENT_LOGO_PREFIX${palette}_$name"

            var logo = readDrawable(name).replaceColors(LOGO_SHADES, palette)
            EYE_GRADIENTS.forEach { (gradientSuffix, eyeSuffix) ->
                val gradient = "\$$name$gradientSuffix"
                writeDrawable(accentName + eyeSuffix, readDrawable(gradient).replaceColors(EYE_SHADES, palette))
                logo = logo.replace("@drawable/$gradient\"", "@drawable/$accentName$eyeSuffix\"")
            }
            writeDrawable(accentName, logo)
        }
    }
}

private fun readDrawable(name: String): String {
    val file = resourceFile("res/drawable/$name.xml")
    if (!file.exists()) throw PatchException("Could not find drawable $name")
    return file.readText()
}

private fun writeDrawable(name: String, text: String) {
    val file = resourceFile("res/drawable/$name.xml", false)
    file.parentFile?.mkdirs()
    file.writeText(text)
}

private fun String.replaceColors(shades: Map<String, Int>, palette: Int): String =
    shades.entries.fold(this) { text, (rgb, shade) ->
        text.replace(
            Regex("#(ff)?$rgb\"", RegexOption.IGNORE_CASE),
            "@android:color/system_accent${palette}_$shade\"",
        )
    }
