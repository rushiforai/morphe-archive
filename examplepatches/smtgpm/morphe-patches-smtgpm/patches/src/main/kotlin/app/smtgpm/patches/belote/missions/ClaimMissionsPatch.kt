/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.missions

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.NativeData
import app.smtgpm.patches.belote.shared.applyNativeEdits
import app.smtgpm.patches.belote.shared.nativeHookPayloadPatch
import app.smtgpm.patches.belote.shared.resignFixPatch

/**
 * Hooks (native/belote/hooks.c) after both MissionManager.OnNotificationManagerMessage overloads,
 * which store the progress the server sends during a game. Every finished, unclaimed mission is
 * then claimed with the game's own MissionManager.ClaimMission(id); the reply brings the next
 * mission, which counts for the rest of the game. The same check runs after UpdateDataMissions,
 * for missions finished earlier (claimed at the next launch).
 */
@Suppress("unused")
val claimMissionsPatch = rawResourcePatch(
    name = "Claim missions automatically",
    description = "Claims daily missions as soon as they are done, even during a game, so the next one starts right away.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, nativeHookPayloadPatch)

    execute {
        applyNativeEdits(
            listOf(
                NativeData.HOOK_MISSION_NOTIFICATION_A,
                NativeData.HOOK_MISSION_NOTIFICATION_B,
                NativeData.HOOK_MISSION_UPDATE_DATA,
            ),
        )
    }
}
