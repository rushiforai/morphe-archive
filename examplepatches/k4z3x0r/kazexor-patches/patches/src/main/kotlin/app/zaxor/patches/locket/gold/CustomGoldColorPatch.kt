/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/gold/CustomGoldColorPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Custom Gold theme & live native accent palette studio
// Clean-room dynamic palette patch inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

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
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private val GOLD_PALETTE_OPTIONS = mapOf(
    "Locket Gold (#FFD871)" to "#FFD871",
    "Hot Pink (#FF2D65)" to "#FF2D65",
    "Cyber Cyan (#19F1FF)" to "#19F1FF",
    "Neon Lime (#88FF6A)" to "#88FF6A",
    "Royal Lavender (#EAAAFF)" to "#EAAAFF",
    "Pure Amber (#FFB800)" to "#FFB800",
    "Pearl White (#FFFFFF)" to "#FFFFFF",
    "Obsidian Black (#000000)" to "#000000",
)

private val ALLOWED_GOLD_HEX = GOLD_PALETTE_OPTIONS.values.toSet()

/**
 * Attachment: Dynamically locates Locket's Gold theme object-value buffer entry (`#FFD871`) in HBC
 * v96 (zero hardcoded offsets) AND mounts `LocketAccentColorStudioDialog` for live VIP Widget Glow
 * & Studio palette customization.
 */
@Suppress("unused")
val customGoldColorPatch = patch(
    name = "Custom Gold theme & accent color",
    description = "Replaces Locket's Gold theme accent color (patch-time) and unlocks a live 8-color Accent Palette Studio for VIP Widget Glow & native studios. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val goldColor by stringOption(
        key = "goldColor",
        default = "#FFD871",
        values = GOLD_PALETTE_OPTIONS,
        title = "Gold theme accent color",
        description = "Palette color from Locket's built-in theme table applied to the Gold theme and default Studio accent.",
        required = false,
    ) { value -> value != null && value.trim().uppercase() in ALLOWED_GOLD_HEX }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_GOLD_COLOR)

        val resolvedHex = (goldColor ?: "#FFD871").trim().uppercase().takeIf { it in ALLOWED_GOLD_HEX } ?: "#FFD871"
        applyPatchDefaultInMainApplication(PatchOptionId.GOLD_ACCENT_COLOR, resolvedHex)

        if (resolvedHex != "#FFD871") {
            queueBundleMutations(
                "Custom Gold theme & accent color",
                HermesMutation.CustomGoldColor(replacementHex = resolvedHex),
            )
        }
    }
}
