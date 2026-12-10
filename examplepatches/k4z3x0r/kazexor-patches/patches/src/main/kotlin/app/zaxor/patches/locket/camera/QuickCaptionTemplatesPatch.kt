/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/QuickCaptionTemplatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Curated Bilingual Caption Templates, Kaomojis & Custom Snippets Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Unlocks the Caption Templates & Snippets Studio inside Locket Patches settings, featuring 35+
 * curated Vietnamese/English caption templates, kaomojis, and unlimited custom user snippets with
 * 1-tap clipboard copy.
 */
@Suppress("unused")
val quickCaptionTemplatesPatch = patch(
    name = "Quick caption templates & snippets studio",
    description = "Adds a curated bilingual caption templates, aesthetic kaomojis, and custom saved snippets studio with 1-tap clipboard copy inside Locket settings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAPTION_TEMPLATES_STUDIO)
    }
}
