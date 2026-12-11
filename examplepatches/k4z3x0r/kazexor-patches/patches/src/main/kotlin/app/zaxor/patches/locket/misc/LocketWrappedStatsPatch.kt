/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/LocketWrappedStatsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Offline Locket Wrapped & Activity Analytics Dashboard

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: Launches `LocketStatsDialog` from `LocketPatchesDialog`, computing 100% offline
 * analytics over `LocketBulkSaveManager`'s indexed moment stream and `LocketFriendMuteStore`'s
 * cached friend names, plus 1-tap export of a 1080x1080 dark-gold Locket Wrapped PNG share card.
 */
internal val locketWrappedStatsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        bulkSaveMomentsPatch,
        localFriendMutePatch,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LOCKET_WRAPPED_STATS)
    }
}
