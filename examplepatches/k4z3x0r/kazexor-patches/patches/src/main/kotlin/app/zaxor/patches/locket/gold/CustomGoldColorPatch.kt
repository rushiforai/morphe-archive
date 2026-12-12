/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/gold/CustomGoldColorPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Clean-room KazeXor WCAG-contrast Gold accent palette studio

package app.zaxor.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureComposePaintColorHookInstalled
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private val KAZEXOR_GOLD_PALETTES = mapOf(
    "Locket Gold (#FFD871)" to "#FFD871",
    "Hot Pink (#FF2D65)" to "#FF2D65",
    "Cyber Cyan (#19F1FF)" to "#19F1FF",
    "Neon Lime (#88FF6A)" to "#88FF6A",
    "Royal Lavender (#EAAAFF)" to "#EAAAFF",
    "Pure Amber (#FFB800)" to "#FFB800",
    "Pearl White (#FFFFFF)" to "#FFFFFF",
    "Obsidian Black (#000000)" to "#000000",
    "Sakura Blush (#FF7EB6)" to "#FF7EB6",
    "Electric Violet (#A855F7)" to "#A855F7",
    "Mint Aurora (#34D399)" to "#34D399",
    "Sunset Coral (#FF6B4A)" to "#FF6B4A",
)

private val HEX_COLOR_REGEX = Regex("^#[0-9A-F]{6}$")

internal fun isValidAccentHex(value: String?): Boolean =
    value != null && HEX_COLOR_REGEX.matches(value.trim().uppercase())

internal val customGoldColorPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val goldColor by stringOption(
        key = "goldColor",
        default = "#FFD871",
        values = KAZEXOR_GOLD_PALETTES,
        title = "Gold theme accent color",
        description = "Palette color (or custom #RRGGBB hex) applied live across Compose Gold UI, badges, rings & Studio accent.",
        required = false,
    ) { value -> isValidAccentHex(value) }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_GOLD_COLOR)

        val resolvedHex = goldColor?.trim()?.uppercase()?.takeIf { isValidAccentHex(it) } ?: "#FFD871"
        applyPatchDefaultInMainApplication(PatchOptionId.GOLD_ACCENT_COLOR, resolvedHex)

        // Native 2.2.3+ Jetpack Compose live accent color remapping.
        ensureComposePaintColorHookInstalled()

        if (resolvedHex != "#FFD871") {
            queueBundleMutations(
                "Custom Gold theme & accent color",
                HermesMutation.CustomGoldColor(replacementHex = resolvedHex),
            )
        }
    }
}
