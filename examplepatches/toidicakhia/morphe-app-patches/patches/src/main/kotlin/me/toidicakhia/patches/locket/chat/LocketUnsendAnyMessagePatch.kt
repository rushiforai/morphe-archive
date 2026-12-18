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
// Unsend any message.

package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketUnsendWindowFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketUnsendAnyMessagePatch = bytecodePatch(
    name = "Unsend any message",
    description = "Shows Undo Send for your own chat messages even after Locket's 24-hour window. " +
            "This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. " +
            "Experimental: the server may still refuse older messages.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketUnsendMessagePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 unsend-any-message-0ed16d
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markUnsendAnyMessagePatchApplied()V")
        }

        val method = LocketUnsendWindowFingerprint.matchSingle().method

        val scratch = 0
        method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $SETTINGS->unsendAnyOwnOnly(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Boolean;
                move-result-object v$scratch
                if-eqz v$scratch, :stock
                invoke-virtual {v$scratch}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v$scratch
                return v$scratch
                :stock
                nop
            """.trimIndent()
        )
    }
}
