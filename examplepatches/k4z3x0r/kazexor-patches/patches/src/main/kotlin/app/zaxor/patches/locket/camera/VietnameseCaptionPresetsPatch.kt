/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VietnameseCaptionPresetsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Vietnamese Gen Z Viral Caption Pack + custom gradient cards

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.setPatchCustomPresetsInMainApplication

/**
 * Adds a dedicated `🇻🇳 Trend VN` section with 12 Vietnamese Gen Z gradient caption cards
 * (Slay quá trời, Cà phê chill, Trà sữa thôi, Đi ăn thui, Leo rank nè, Đêm khuya rồi, Đang trên
 * đường, Xinh xỉu lun, Đi ngủ thui, Cháy phố, Chill nhạc, Nhớ người ấy) plus optional custom
 * user-configured cards, seamlessly coexisting with `Extra caption presets` via `LocketPatchesRuntime`.
 */
@Suppress("unused")
val vietnameseCaptionPresetsPatch = patch(
    name = "Vietnamese viral caption pack",
    description = "Adds 12 Vietnamese Gen Z gradient caption cards (🇻🇳 Trend VN) and optional custom gradient caption cards to Locket's caption picker alongside Extra caption presets. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val customPresets by stringOption(
        key = "customPresets",
        default = "",
        title = "Custom gradient captions (optional)",
        description = "Semicolon-separated custom cards using 'emoji|Text|#fromHex|#toHex' (e.g. '🚀|Bay cao|#0F2027|#2C5364;🧋|Trà đào'). Leave blank for default Trend VN pack.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIETNAMESE_CAPTION_PRESETS)

        val custom = customPresets?.trim().orEmpty()
        if (custom.isNotEmpty()) {
            setPatchCustomPresetsInMainApplication(custom)
        }

        queueBundleMutations(
            "Vietnamese viral caption pack",
            HermesMutation.InjectVietnameseCaptionPresets(
                configKey = "overlay_items",
            ),
        )
    }
}
