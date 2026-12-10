/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/PollStreakZodiacCaptionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock hidden native Poll, Live Streak & Zodiac Star Sign captions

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
 * Surfaces Locket's hidden native `LocalCaptionType` cards — Interactive 2-emoji Poll creator
 * (`poll`), Live Flame Streak pill (`streak`), and Zodiac Star Sign card (`star_sign`) — inside
 * Locket's camera caption overlay drawer via the unified `overlayItems()` dynamic JSON bridge.
 */
@Suppress("unused")
val pollStreakZodiacCaptionsPatch = patch(
    name = "Interactive Poll, Streak & Zodiac captions",
    description = "Unlocks Locket's hidden native 2-emoji interactive Poll creator, Live Flame Streak pill, and Zodiac Star Sign caption cards inside the camera overlay drawer. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, unlockOverlaysPatch)

    val includePollCaption by booleanOption(
        key = "includePollCaption",
        default = true,
        title = "Unlock Interactive Poll caption",
        description = "Adds Locket's native 2-emoji interactive voting Poll creator to the caption overlay drawer.",
        required = false,
    )

    val includeStreakCaption by booleanOption(
        key = "includeStreakCaption",
        default = true,
        title = "Unlock Live Streak Flame caption",
        description = "Adds Locket's native live flame streak badge to the caption overlay drawer.",
        required = false,
    )

    val includeStarSignCaption by booleanOption(
        key = "includeStarSignCaption",
        default = true,
        title = "Unlock Zodiac Star Sign caption",
        description = "Adds Locket's seasonal Zodiac star-sign overlay card to the caption overlay drawer.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.POLL_STREAK_ZODIAC_CAPTIONS)

        applyPatchDefaultInMainApplication(
            PatchOptionId.CAPTION_INCLUDE_POLL,
            (includePollCaption ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.CAPTION_INCLUDE_STREAK,
            (includeStreakCaption ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.CAPTION_INCLUDE_STAR_SIGN,
            (includeStarSignCaption ?: true).toString(),
        )

        queueBundleMutations(
            "Interactive Poll, Streak & Zodiac captions",
            HermesMutation.InjectVietnameseCaptionPresets(
                configKey = "overlay_items",
            ),
        )
    }
}
