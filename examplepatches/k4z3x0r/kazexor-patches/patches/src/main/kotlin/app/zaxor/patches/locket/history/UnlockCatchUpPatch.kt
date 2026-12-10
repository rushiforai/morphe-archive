/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/UnlockCatchUpPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock Catch Up swipe deck patch

package app.zaxor.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.AccessFlags
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.guardBooleanReturnEarly
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Native Firebase Remote Config helper (`Lcom/locket/Locket/G;->b()Z` in 1.247.1) that reads
 * `"android_catch_up_enabled"` for the home-screen widget PendingIntent builder (`Lyf/l;->a`),
 * widget updater (`d0;->A`), and `MainActivity` intent handler.
 */
private val nativeCatchUpEnabledFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_catch_up_enabled"),
)

/**
 * Attachment: native `android_catch_up_enabled` DEX gate (`G;->b()Z`), JS `androidCatchUpEnabled` /
 * `androidCatchUpSkeletonDismissEnabled`, `AccountManagementSheet` (`Catch-Up Preview` row),
 * `requestCatchUpDebugPreview` (`isBeta` guard), and optionally `isCatchUpAlwaysOpenDebugActive`.
 * Mechanism: Enables the native widget `locket://widget?type=catchup` launch URI, enables the JS
 * Catch Up swipe deck & skeleton dismiss, exposes the `"Catch-Up Preview"` row in Settings on
 * release builds, and lets it launch without `isBeta`.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val unlockCatchUpPatch = patch(
    name = "Unlock Catch Up deck",
    description = "Enables Locket's hidden swipeable Catch Up card stack on widget taps and exposes the Catch-Up Preview row in Settings. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val alwaysOpenFromWidget by booleanOption(
        key = "alwaysOpenFromWidget",
        default = false,
        title = "Always open Catch Up on widget tap",
        description = "Opens the Catch Up swipe deck on every home-screen widget tap, even when there are no new unread friend moments.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_CATCH_UP)

        val alwaysOpen = alwaysOpenFromWidget ?: false
        applyPatchDefaultInMainApplication(PatchOptionId.CATCH_UP_ALWAYS_OPEN, alwaysOpen.toString())

        // Hook native widget/MainActivity Remote Config gate so widget taps attach locket://widget?type=catchup.
        nativeCatchUpEnabledFingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.UNLOCK_CATCH_UP,
            true,
        )

        queueBundleMutations(
            "Unlock Catch Up deck",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpEnabled",
                configKey = "android_catch_up_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockCatchUpPreview(
                configKey = "android_catch_up_enabled",
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isCatchUpAlwaysOpenDebugActive",
                configKey = "android_catch_up_debug_always_open",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
