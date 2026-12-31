/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Streak & nudge silencer.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

// Decides whether a daily reminder may mention the streak: (ReminderStreak, ReminderStreakPolicy).
private object ReminderStreakFingerprint : Fingerprint(
    definingClass = "Lps9;",
    name = "u",
    parameters = listOf("Lqvc;", "Lrvc;"),
    returnType = "Lqvc;",
)

// streak_config also controls the streak on the widget and in the journal, so it is left alone.
private val streakReminderPatch = patch(description = "Drops the streak from daily reminders") {
    extendWith("extensions/extension.mpe")

    execute {
        ReminderStreakFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, Lme/toidicakhia/extension/locket/LocketRuntime;->silencesStreakReminder()Z
                move-result v0
                if-eqz v0, :stock
                const/4 p0, 0x0
                return-object p0
                :stock
                nop
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val locketStreakSilencerPatch = locketConfigTogglePatch(name = "Streak & nudge silencer",
    description = "Silences daily streak reminder nudges. Off by default in Locket Extra.",
    category = LocketCategories.PRIVACY, markMethod = "markStreakSilencerPatchApplied",
    extraDependencies = listOf(streakReminderPatch))
