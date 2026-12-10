/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/MemoriesCalendarAndFavoritesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Monthly Memories Heatmap Calendar, Favorites Vault & Streak Guard

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureReceiver
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private const val LOCKET_STREAK_ALARM_RECEIVER_NAME = "app.zaxor.extension.locket.LocketStreakAlarmReceiver"

/**
 * Attachment: Reuses `LocketBulkSaveManager` moment index (via `bulkSaveMomentsPatch`) and
 * registers `LocketMemoriesDialog` (Calendar Heatmap, Offline Favorites ★ Vault & Local Streak Guard).
 * Mechanism: 100% offline/non-root calendar visualization, permanent local favorites pinning, and
 * evening Streak Guard local notifications when today has no posted moment.
 */
@Suppress("unused")
val memoriesCalendarAndFavoritesPatch = patch(
    name = "Memories calendar, Favorites & Streak Guard",
    description = "Adds a monthly photo heatmap calendar, offline pinned Favorites album (immune to remote deletes) and local evening Streak Guard reminders. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, bulkSaveMomentsPatch)

    val streakGuardEnabled by booleanOption(
        key = "streakGuardEnabled",
        default = false,
        title = "Enable local daily Streak Guard reminder",
        description = "Sends a local evening notification if no Locket has been posted today.",
        required = false,
    )

    val streakGuardHour by intOption(
        key = "streakGuardHour",
        default = 22,
        title = "Streak Guard reminder hour (24h)",
        description = "Evening hour (18..23) to check and notify if today's streak is still open.",
        required = false,
    ) { value -> value != null && value in 18..23 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MEMORIES_CALENDAR_FAVORITES)
        val resolvedHour = (streakGuardHour ?: 22).coerceIn(18, 23)
        applyPatchDefaultInMainApplication(PatchOptionId.STREAK_GUARD_ENABLED, (streakGuardEnabled ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.STREAK_GUARD_HOUR, resolvedHour.toString())

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureReceiver(LOCKET_STREAK_ALARM_RECEIVER_NAME, exported = false)
        }
    }
}
