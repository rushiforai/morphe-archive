/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/AccountExportAndLinkPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Account export & copy link patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment: `androidUserDataExportEnabled` and `androidCopyLinkEnabled`.
 * Mechanism: Unlocks Locket's hidden Account Data Export workflow inside `AccountManagement` /
 * `PrivacyAndDataSheet` and enables direct 1-tap Copy Profile Link inside the Share/Invite sheet.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
internal val accountExportAndLinkPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.ACCOUNT_EXPORT_LINK,
            label = "Account data export & profile link copy",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUserDataExportEnabled",
                configKey = "android_user_data_export_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCopyLinkEnabled",
                configKey = "android_user_data_export_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
