/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/GranularCaptionFiltersPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Granular Per-Category Caption Overlay Picker Filters

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Lets users individually show or hide Music (Now Playing), Weather, Location, Star Review,
 * Clock Time, and Decorative/Holiday caption cards inside Locket's camera overlay picker, cleanly
 * decluttering the caption tray without disabling `Unlock all caption overlays`.
 */
@Suppress("unused")
val granularCaptionFiltersPatch = patch(
    name = "Granular caption overlay filters",
    description = "Individually show or hide Music (Now Playing), Weather, Location, Star Review, Clock Time, and Decorative/Holiday caption cards in Locket's camera overlay drawer. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, unlockOverlaysPatch)

    val showMusicCaption by booleanOption(
        key = "showMusicCaption",
        default = true,
        title = "Show Music (Now Playing) caption",
        description = "Includes the Now Playing Music caption card in the camera overlay drawer.",
        required = false,
    )

    val showWeatherCaption by booleanOption(
        key = "showWeatherCaption",
        default = true,
        title = "Show Weather caption",
        description = "Includes the live Weather condition & temperature card in the overlay drawer.",
        required = false,
    )

    val showLocationCaption by booleanOption(
        key = "showLocationCaption",
        default = true,
        title = "Show Location caption",
        description = "Includes the Location place-tag card in the overlay drawer.",
        required = false,
    )

    val showReviewCaption by booleanOption(
        key = "showReviewCaption",
        default = true,
        title = "Show Star Review caption",
        description = "Includes the 5-star Review rating card in the overlay drawer.",
        required = false,
    )

    val showTimeCaption by booleanOption(
        key = "showTimeCaption",
        default = true,
        title = "Show Clock Time caption",
        description = "Includes the live Clock Time stamp card in the overlay drawer.",
        required = false,
    )

    val showDecorativeCaptions by booleanOption(
        key = "showDecorativeCaptions",
        default = true,
        title = "Show Decorative & Holiday captions",
        description = "Includes Locket's Decorative / Seasonal cards (Party Time, Good morning, Goodnight, OOTD, Miss you).",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GRANULAR_CAPTION_FILTERS)

        applyPatchDefaultInMainApplication(PatchOptionId.CAPTION_SHOW_MUSIC, (showMusicCaption ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTION_SHOW_WEATHER, (showWeatherCaption ?: true).toString())
        applyPatchDefaultInMainApplication(
            PatchOptionId.CAPTION_SHOW_LOCATION,
            (showLocationCaption ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTION_SHOW_REVIEW, (showReviewCaption ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTION_SHOW_TIME, (showTimeCaption ?: true).toString())
        applyPatchDefaultInMainApplication(
            PatchOptionId.CAPTION_SHOW_DECORATIVE,
            (showDecorativeCaptions ?: true).toString(),
        )

        queueBundleMutations(
            "Granular caption overlay filters",
            HermesMutation.InjectVietnameseCaptionPresets(
                configKey = "overlay_items",
            ),
        )
    }
}
