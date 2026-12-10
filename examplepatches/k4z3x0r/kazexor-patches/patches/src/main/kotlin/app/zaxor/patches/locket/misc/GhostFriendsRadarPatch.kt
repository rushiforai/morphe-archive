/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/GhostFriendsRadarPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / 100% Offline Ghost Friends Detector & Activity Radar Studio

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Adds a 100% offline Ghost Friends Detector & Activity Radar Studio that analyzes local friend
 * directory entries and indexed History moments to surface dormant Ghost friends, Top Active
 * posters, and late-night Night Owls, with clipboard report copy and 1080×1080 PNG card export.
 */
@Suppress("unused")
val ghostFriendsRadarPatch = patch(
    name = "Ghost Friends detector & activity radar",
    description = "100% offline Friend Activity Radar identifying dormant Ghost friends (configurable 7–180 day threshold), Top Active posters & Night Owls, with 1080×1080 PNG summary card export. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, bulkSaveMomentsPatch, localFriendMutePatch)

    val ghostInactiveDays by intOption(
        key = "ghostInactiveDays",
        default = 30,
        title = "Ghost inactivity threshold (days)",
        description = "Minimum days without a Moment before classifying a friend as a Ghost (7–180 days).",
        required = false,
    ) { value -> value != null && value in 7..180 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GHOST_FRIENDS_RADAR)

        val resolvedDays = (ghostInactiveDays ?: 30).coerceIn(7, 180)
        applyPatchDefaultInMainApplication(PatchOptionId.GHOST_RADAR_INACTIVE_DAYS, resolvedDays.toString())
    }
}
