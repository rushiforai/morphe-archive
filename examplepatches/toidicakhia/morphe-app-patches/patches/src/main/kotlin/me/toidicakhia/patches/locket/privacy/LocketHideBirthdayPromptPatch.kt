/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Hide automatic birthday prompt on app launch while keeping Profile birthday editing.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketBirthdayPromptPresentFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketHideBirthdayPromptPatch = bytecodePatch(
    name = "Hide birthday prompt",
    description = "Stops the automatic \"When is your birthday?\" bottom sheet on app launch while keeping manual birthday editing in Profile.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch, locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHideBirthdayPromptPatchApplied()V")
        }

        val presentMethod = LocketBirthdayPromptPresentFingerprint.matchSingle().method
        requireLocalRegisters(
            presentMethod,
            1,
            "birthday prompt (${presentMethod.definingClass}.${presentMethod.name})"
        )

        presentMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, Lme/toidicakhia/extension/locket/LocketRuntime;->shouldBlockBirthdayPrompt(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :allow_birthday_prompt
                const/4 v0, 0x0
                return v0
                :allow_birthday_prompt
            """.trimIndent(),
        )
    }
}
