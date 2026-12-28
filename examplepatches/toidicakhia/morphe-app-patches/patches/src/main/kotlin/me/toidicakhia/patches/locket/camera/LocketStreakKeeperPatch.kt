/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.privacy.locketPrivateUploadPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val KEEPER = "Lme/toidicakhia/extension/locket/camera/LocketStreakKeeper;"

/** CalendarStreak(count, lastUpdated). */
private object CalendarStreakInitFingerprint : Fingerprint(definingClass = "Lvf2;", name = "<init>",
    parameters = listOf("J", "Ljava/time/LocalDate;"), returnType = "V")

@Suppress("unused")
val locketStreakKeeperPatch = patch(
    name = "Streak keeper",
    description = "Optional toggle that sends one blank photo to yourself only on a day without a Locket, to keep " +
        "your streak. Nobody else receives it, but it is in your own History and on Locket's servers. Off by default.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    // Private upload turns the "Only me" recipient into a post without recipients.
    dependsOn(locketExtraMenuPatch, locketPrivateUploadPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markStreakKeeperPatchApplied()V",
        )
        LocketSendViewModelInitFingerprint.matchSingle().method.addInstruction(
            0, "invoke-static/range {p1 .. p1}, $KEEPER->onReady(Ljava/lang/Object;)V",
        )
        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $KEEPER->onResume()V",
        )
        CalendarStreakInitFingerprint.matchSingle().method.addInstruction(
            0, "invoke-static/range {p1 .. p3}, $KEEPER->onStreak(JLjava/lang/Object;)V",
        )
        LocketQueuedUploadInitFingerprint.matchSingle().method.apply {
            addInstruction(
                lastReturnVoidIndex(this, "Ly3e;-><init>"),
                "invoke-static/range {p0 .. p0}, $KEEPER->onUpload(Ljava/lang/Object;)V",
            )
        }
    }
}
