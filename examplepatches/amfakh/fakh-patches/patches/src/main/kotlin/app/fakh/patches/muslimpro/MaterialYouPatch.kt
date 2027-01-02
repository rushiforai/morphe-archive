/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.fakhradio.patches.shared.writeColors
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** The app's accent getters (the green of buttons, icons and progress) with their dark-mode green as the fallback. */
private val accentFingerprints = mapOf("getNewDefaultThemeColor" to "0xff00db81", "getDefaultThemeColor" to "0xff0b9a44").map { (name, green) ->
    Fingerprint(definingClass = "Lcom/bitsmedia/android/base/util/AppThemeManager;", name = name, returnType = "I") to green
}

/** The brand colors (RGB) of the app's greens, page backgrounds, cards and raised cards; resource ids shift every release, values do not. */
private val accentRgb = setOf("00a360", "00db81", "0b9a44")
private val pageRgb = setOf("003232", "121212")
private val lowestRgb = setOf("062424", "041e1e", "0f1613")
private val cardRgb = setOf("194746", "1a4747", "194646", "0d3c3c", "212121")
private val highRgb = setOf("315959", "335b5b", "254f4f")
private val variantRgb = setOf("668484")

/**
 * The app is dark only. Its greens become the wallpaper accent, and its teal backgrounds and cards the dark surface
 * roles (Android 14+) or the neutral tones of the wallpaper palette (Android 12 and 13). Colors are found by their
 * opaque brand value in the plain and night color files, and the night directories are written too, because they
 * win over the plain ones for the colors the app also defines for night.
 */
private val materialYouResourcePatch = resourcePatch {
    execute {
        val brand = mutableMapOf<String, String>()
        listOf("res/values/colors.xml", "res/values-night/colors.xml").forEach { path ->
            document(path).use { xml ->
                val nodes = xml.getElementsByTagName("color")
                for (i in 0 until nodes.length) {
                    val node = nodes.item(i) as Element
                    val rgb = Regex("#(?:ff)?([0-9a-f]{6})", RegexOption.IGNORE_CASE).matchEntire(node.textContent.trim())?.groupValues?.get(1)?.lowercase() ?: continue
                    val role = when (rgb) {
                        in accentRgb -> "accent"
                        in pageRgb -> "page"
                        in lowestRgb -> "lowest"
                        in cardRgb -> "card"
                        in highRgb -> "high"
                        in variantRgb -> "variant"
                        else -> continue
                    }
                    brand[node.getAttribute("name")] = role
                }
            }
        }
        if (brand.isEmpty()) throw PatchException("Muslim Pro: no brand colors found in colors.xml.")

        fun roles(accent: String, page: String, lowest: String, card: String, high: String, variant: String) =
            brand.mapValues { (_, role) ->
                when (role) {
                    "accent" -> accent
                    "page" -> page
                    "lowest" -> lowest
                    "card" -> card
                    "variant" -> variant
                    else -> high
                }
            }

        listOf("values-v31", "values-night-v31").forEach {
            writeColors(it, roles("system_accent1_200", "system_neutral1_1000", "system_neutral1_1000", "system_neutral1_900", "system_neutral2_800", "system_neutral2_400"))
        }
        listOf("values-v34", "values-night-v34").forEach {
            writeColors(
                it,
                roles("system_accent1_200", "system_surface_dark", "system_surface_container_lowest_dark", "system_surface_container_dark", "system_surface_container_high_dark", "system_on_surface_variant_dark"),
            )
        }
    }
}

/** Compose's `Color(int)` and `Color(long)`, which the app's own palette goes through with the ARGB value. */
private val composeColorFingerprints = listOf("I", "J").map {
    Fingerprint(definingClass = "Landroidx/compose/ui/graphics/ColorKt;", name = "Color", parameters = listOf(it), returnType = "J")
}

/** Every Compose `Color` goes through this wrapper, including the ones built from floats (gradients, lerp, copy). */
private object ColorConstructorFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/graphics/Color;",
    name = "constructor-impl",
    parameters = listOf("J"),
    returnType = "J",
)

@Suppress("unused")
val materialYouPatch = patch(
    name = "Material You",
    description = "Uses your wallpaper's colors (Android 12+).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSLIMPRO)
    category("Theme")
    dependsOn(materialYouResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        composeColorFingerprints[0].method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/fakh/extension/muslimpro/MaterialYou;->map(I)I
                move-result p0
            """,
        )
        composeColorFingerprints[1].method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, Lapp/fakh/extension/muslimpro/MaterialYou;->map(J)J
                move-result-wide p0
            """,
        )
        ColorConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, Lapp/fakh/extension/muslimpro/MaterialYou;->mapPacked(J)J
                move-result-wide p0
            """,
        )
        accentFingerprints.forEach { (fingerprint, green) ->
            fingerprint.method.addInstructions(
                0,
                """
                    const v0, $green
                    invoke-static { p1, v0 }, Lapp/fakh/extension/muslimpro/MaterialYou;->accent(Landroid/content/Context;I)I
                    move-result p1
                    return p1
                """,
            )
        }
    }
}
