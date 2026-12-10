/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/MomentSearchAndVaultPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Offline Moment Search & Biometric-Locked Secret Vault

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Enables Studio #29 (`LocketSearchVaultDialog` + `LocketSecretVault`): instant offline search
 * over cached `TAG_MOMENTS` history by caption/friend/media type plus a `.nomedia`-isolated private
 * Secret Photo Vault gated strictly behind `LocketAppLock.authenticateAction`.
 */
@Suppress("unused")
val momentSearchAndVaultPatch = patch(
    name = "Offline Moment Search & Biometric Secret Vault",
    description = "Adds Studio #29 for offline search across cached Locket history by caption, friend & Photo/Video filter, plus a private .nomedia Secret Photo Vault locked behind biometric/PIN authentication. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, bulkSaveMomentsPatch, appChatLockPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOMENT_SEARCH_VAULT)
    }
}
