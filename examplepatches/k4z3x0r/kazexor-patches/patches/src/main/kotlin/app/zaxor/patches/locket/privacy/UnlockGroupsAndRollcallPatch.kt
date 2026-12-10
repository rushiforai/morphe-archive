/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/UnlockGroupsAndRollcallPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock Groups Chat, Group Creation, Member Limit, Weekly Rollcall & Privacy Choices

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Unlocks Locket's hidden/region-gated Remote Config features across Groups, Weekly Rollcall,
 * Privacy Choices settings, and Upload Failure Notifications:
 * - `groupsFeatureMode()` -> `"enabled"` (unlocks both Group Chat sync and Group Creation)
 * - `groupsUserLimit()` -> configurable client member cap (default `30`, range `10..100`)
 * - `androidRollcallEnabled()` & `androidRollcallNotificationsV2Enabled()` -> `true`
 * - `androidPrivacyChoicesSettingEnabled()` & `androidUploadFailureNotificationEnabled()` -> `true`
 */
@Suppress("unused")
val unlockGroupsAndRollcallPatch = patch(
    name = "Unlock Groups chat, creation & Rollcall",
    description = "Unlocks Locket Group Chat & Group Creation (groups_feature_mode=enabled), raises the client group member cap, and enables Weekly Rollcall, Privacy Choices settings, and upload-failure alerts. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val groupsUserLimitCap by intOption(
        key = "groupsUserLimitCap",
        default = 30,
        title = "Client group member limit",
        description = "Maximum group member cap advertised by client Remote Config (10–100; server may still enforce its own ceiling).",
        required = false,
    ) { value -> value != null && value in 10..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_GROUPS_ROLLCALL)

        val resolvedCap = (groupsUserLimitCap ?: 30).coerceIn(10, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.GROUPS_USER_LIMIT_CAP, resolvedCap.toString())

        queueBundleMutations(
            "Unlock Groups chat, creation & Rollcall",
            HermesMutation.UnlockGroupsAndRollcall(
                configKey = "android_rollcall_enabled",
                groupsLimitValueKey = "groups_user_limit",
                defaultGroupsUserLimit = resolvedCap,
            ),
        )
    }
}
