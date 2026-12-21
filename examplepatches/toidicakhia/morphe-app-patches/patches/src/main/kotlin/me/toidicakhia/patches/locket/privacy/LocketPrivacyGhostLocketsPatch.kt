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
// Ghost mode for Lockets.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHistoryMarkMomentViewedEntryFingerprint
import me.toidicakhia.patches.locket.LocketHistoryViewModelInitFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMarkMomentViewedFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.history.locketHistoryBridgePatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val GHOST_MODE = "Lme/toidicakhia/extension/locket/privacy/LocketGhostMode;"

@Suppress("unused")
val locketPrivacyGhostLocketsPatch = bytecodePatch(
    name = "Ghost mode for Lockets",
    description = "Stops Locket from reporting that you viewed a friend's Locket, with a live " +
        "manual Mark-as-Viewed eye button in the History pill. Off by default; enable it in " +
        "Locket Extra. Takes effect immediately.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketHistoryBridgePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 privacy-ghost-lockets-269c43
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostLocketsPatchApplied()V")
        }

        // Capture live Lje HistoryViewModel instance for manual markMomentAsViewedNow invocations.
        // Lje.<init> has regs=42, locals=29, ins=13 (p0=v29), so range-form invoke is required.
        val historyInit = LocketHistoryViewModelInitFingerprint.matchSingle().method
        val historyRetIdx = historyInit.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (historyRetIdx < 0) {
            throw PatchException("Could not locate return-void in Lje.<init>.")
        }
        historyInit.addInstruction(historyRetIdx,
            "invoke-static/range {p0 .. p0}, $GHOST_MODE->captureHistoryViewModel(Ljava/lang/Object;)V")

        // Skip stock auto-view entry in Lje.v(String) while Ghost Lockets is active and no manual
        // one-shot token is armed, preventing Lie from writing "view:<momentId>" into Room DB.
        // Lje.v has regs=11, locals=9, ins=2 (p0=v9, p1=v10); v0 is dead at index 0.
        val historyMarkEntry = LocketHistoryMarkMomentViewedEntryFingerprint.matchSingle().method
        requireLocalRegisters(historyMarkEntry, 1, "Lje.v")
        historyMarkEntry.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $GHOST_MODE->shouldSkipAutoMarkMomentViewed(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
                :proceed
                nop
            """.trimIndent(),
        )

        // Guard Let5.invokeSuspend using Let5.e (momentId) and atomic one-shot token consumption.
        val method = LocketMarkMomentViewedFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "markMomentAsViewed"
        }
        if (index < 0) {
            throw PatchException("Could not locate the markMomentAsViewed callable load.")
        }

        val scratch = (body[index] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Viewed-receipt lambda has no body.")
        if (scratch > 15) {
            throw PatchException("Unexpected high scratch register v$scratch in Let5.invokeSuspend.")
        }
        method.addInstructions(
            index,
            """
                move-object/from16 v$scratch, p0
                iget-object v$scratch, v$scratch, Lrt5;->e:Ljava/lang/String;
                invoke-static/range {v$scratch .. v$scratch}, $GHOST_MODE->shouldBlockMarkMomentViewed(Ljava/lang/String;)Z
                move-result v$scratch
                if-eqz v$scratch, :send
                sget-object v$scratch, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v$scratch
                :send
                nop
            """.trimIndent(),
        )
    }
}
