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
// Show Locket Gold badge.

package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketGoldBadgeStateFingerprint
import me.toidicakhia.patches.locket.LocketHistoryPersonBadgeFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketOwnProfileGoldBadgeFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketGoldBadgePatch = patch(
    name = "Show Locket Gold badge",
    description = "Shows your Gold badge in the account menu and profile on this device " +
        "without a subscription. Toggle from Locket Extra or the in-app Gold badge switch.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.GOLD)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 gold-badge-patch-5d81a2
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markGoldBadgePatchApplied()V")
        }

        LocketGoldBadgeStateFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $SETTINGS->goldBadgeServerValue(Ljava/lang/Boolean;Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p1
            """.trimIndent(),
        )

        val profileMethod = LocketOwnProfileGoldBadgeFingerprint.matchSingle().method
        val body = profileMethod.instructions.toList()
        val badgeCompareIndex = body.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lvzb;->b:Lvzb;"
        }
        if (badgeCompareIndex < 0) {
            throw PatchException("Could not locate the own-profile Gold badge comparison in Ljkd;.invokeSuspend.")
        }
        val resultIndex = (badgeCompareIndex + 1 until body.size).firstOrNull { index ->
            body[index].opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Could not locate the own-profile Gold badge result in Ljkd;.invokeSuspend.")
        val badgeRegister = (body[resultIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected own-profile Gold badge result instruction in Ljkd;.invokeSuspend.")

        profileMethod.addInstructions(
            resultIndex + 1,
            """
                invoke-static/range {v$badgeRegister .. v$badgeRegister}, $SETTINGS->goldBadgeVisible(Z)Z
                move-result v$badgeRegister
            """.trimIndent(),
        )

        val historyMethod = LocketHistoryPersonBadgeFingerprint.matchSingle().method
        val historyBody = historyMethod.instructions.toList()
        val historyIndex = historyBody.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lxj;->h:Z"
        }
        if (historyIndex < 0) {
            throw PatchException("Could not locate the own-entry Gold badge flag in Lv8;.d.")
        }
        val historyRegister = (historyBody[historyIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected own-entry Gold badge instruction in Lv8;.d.")

        historyMethod.addInstructions(
            historyIndex + 1,
            """
                invoke-static/range {v$historyRegister .. v$historyRegister}, $SETTINGS->goldBadgeVisible(Z)Z
                move-result v$historyRegister
            """.trimIndent(),
        )
    }
}
