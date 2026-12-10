/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/ScheduledLocketQueuePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Scheduled Locket Queue & 1-Tap AlarmManager Reminder Receiver

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_SCHEDULE_RECEIVER_NAME
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureReceiverWithAction
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Registers `LocketScheduleReceiver` in `AndroidManifest.xml` and unlocks Studio #28
 * (`LocketScheduleDialog` + `LocketScheduleStore`) for scheduling photos & captions with rich
 * `BigPictureStyle` reminders and 1-tap camera staging + caption clipboard copy.
 */
@Suppress("unused")
val scheduledLocketQueuePatch = patch(
    name = "Scheduled Locket Queue & 1-Tap Reminders",
    description = "Schedule photos & captions for exact times (00:00, 23:00, or daily streak guard) with BigPicture notifications that auto-copy captions and stage the photo in 1 tap (Studio #28). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SCHEDULED_LOCKET_QUEUE)
        applyPatchDefaultInMainApplication(PatchOptionId.SCHEDULE_AUTO_COPY_CAPTION, "true")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureReceiverWithAction(
                receiverName = LOCKET_SCHEDULE_RECEIVER_NAME,
                actionName = "app.zaxor.extension.locket.ACTION_SCHEDULE_FIRE",
                exported = false,
            )
        }
    }
}
