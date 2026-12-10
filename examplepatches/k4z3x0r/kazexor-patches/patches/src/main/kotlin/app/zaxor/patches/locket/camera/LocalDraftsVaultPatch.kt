/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocalDraftsVaultPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Private local camera drafts archive

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: Hooks into `LocketPhotoProcessor` capture output via `liveCameraFiltersPatch` and
 * mounts `LocketDraftsDialog` inside Settings.
 * Mechanism: Archives captured & graded camera snapshots to an app-private ring-buffer vault
 * (`filesDir/zaxor_drafts`) so cancelling review never loses a great photo, with export & editor launch.
 */
@Suppress("unused")
val localDraftsVaultPatch = patch(
    name = "Local drafts vault",
    description = "Privately archives captured & graded camera shots into a bounded local drafts vault so cancelling review never loses a great photo. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val autoArchive by booleanOption(
        key = "autoArchive",
        default = true,
        title = "Auto-archive camera captures when enabled",
        description = "Saves a bounded local draft whenever a photo is captured.",
        required = false,
    )

    val maxDrafts by intOption(
        key = "maxDrafts",
        default = 30,
        title = "Max local drafts retained",
        description = "Oldest drafts are pruned automatically above this count (10..80).",
        required = false,
    ) { value -> value != null && value in 10..80 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LOCAL_DRAFTS_VAULT)
        val resolvedMax = (maxDrafts ?: 30).coerceIn(10, 80)
        applyPatchDefaultInMainApplication(PatchOptionId.DRAFTS_AUTO_ARCHIVE, (autoArchive ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.DRAFTS_MAX_ITEMS, resolvedMax.toString())
    }
}
