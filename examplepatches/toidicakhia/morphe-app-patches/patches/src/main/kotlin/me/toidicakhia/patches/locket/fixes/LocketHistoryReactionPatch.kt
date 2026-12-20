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
// Fix reactions in History.

package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHistoryReactionSenderFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketReactToMomentRequestFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketHistoryReactionPatch = bytecodePatch(
    name = "Fix reactions in History",
    description = "Adds the from_memory flag to reactions sent from History so they " +
            "register for the recipient.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FIXES)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHistoryReactionPatchApplied()V")
        }

        val senderMethod = LocketHistoryReactionSenderFingerprint.matchSingle().method
        val senderBody = senderMethod.instructions.toList()
        val launchIndex = senderBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Lqt5;-><init>") == true
        }
        // 🐉 history-reaction-patch-ab1f5d
        if (launchIndex < 0) {
            throw PatchException("Could not locate the History reaction launch.")
        }
        senderMethod.addInstruction(
            launchIndex,
            "invoke-static {}, $SETTINGS->markHistoryReactionContext()V"
        )

        val requestMethod = LocketReactToMomentRequestFingerprint.matchSingle().method
        requireLocalRegisters(requestMethod, 2, "history reaction request (kgc.<init>)")
        requestMethod.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS->consumeHistoryReaction()Z
                move-result v0
                if-eqz v0, :stock
                or-int/lit8 p1, p1, 0x8
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                new-instance v1, Lgzg;
                invoke-direct {v1, v0}, Lgzg;-><init>(Ljava/lang/Object;)V
                move-object/16 p5, v1
                :stock
                nop
            """.trimIndent()
        )
    }
}
