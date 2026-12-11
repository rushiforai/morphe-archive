/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/share/BulkSaveMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Bulk save moments downloader patch

package app.zaxor.patches.locket.share

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment:
 * - HBC (`HistoryProvider` `fn#38679`, `FriendsProvider` sync `fn#43104`, and `MainNavigator`
 *   `CommandChannel` `fn#36102` inside `assets/index.android.bundle`, HBC v96).
 * - Extension (`LocketBulkSaveManager` + `LocketBulkSaveDialog`): requests chunked moment metadata
 *   over `CommandChannel` (`"moments"` -> `"locket:moments:"`) and downloads full-resolution photos
 *   and `.mp4` videos to `DCIM/Locket` (`MediaStore` `IS_PENDING` on API 29+, `MediaScannerConnection`
 *   on API 26–28) with original capture dates and persistent `canonical_uid` deduplication.
 * Constraint: Dormant until launched from `Locket Patches`; gated live via `LocketPatchesSettings.isActive`
 * with paired `cancelCurrentJob()` cleanup on dialog cancel or teardown.
 */
internal val bulkSaveMomentsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.BULK_SAVE_MOMENTS,
            label = "Batch moment gallery exporter",
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.BulkSaveMoments,
        )
    }
}
