/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/KeepHolidayCaptionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep seasonal & holiday caption cards available year-round
// Clean-room dynamic overlay_items patch inspired by toidicakhia/morphe-app-patches (GPL-3.0) with zero hardcoded offsets.
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Keeps curated seasonal & holiday caption cards (Lunar New Year / Tet, Valentine's Day,
 * Spring Blossom, Summer Escape, Mid-Autumn, Autumn Cozy, Halloween, Christmas, New Year Eve,
 * Birthday Vibes) accessible year-round by bridging dynamically through `LocketPatchesRuntime`
 * and `overlayItems()` without any brittle version-specific HBC byte offsets.
 */
@Suppress("unused")
val keepHolidayCaptionsPatch = patch(
    name = "Keep seasonal & holiday captions",
    description = "Keeps curated seasonal & holiday gradient caption cards (Tet, Valentine, Summer, Mid-Autumn, Halloween, Christmas, New Year) available year-round via Locket's dynamic overlay_items pipeline (zero hardcoded offsets). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_HOLIDAY_CAPTIONS)

        queueBundleMutations(
            "Keep seasonal & holiday captions",
            HermesMutation.InjectVietnameseCaptionPresets(
                configKey = "overlay_items",
            ),
        )
    }
}
