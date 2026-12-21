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
// Gold colour.

package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketThemeInitFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.history.computeCodeUnits
import me.toidicakhia.patches.locket.history.isRegisterDeadFrom
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketGoldColorPatch = bytecodePatch(
    name = "Gold colour",
    description = "Changes the Gold theme accent to another colour from Locket's own palette. " +
        "Choose the colour in Locket Extra. Applies after restart.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 gold-color-patch-4712af
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markGoldColorPatchApplied()V")
        }

        val method = LocketThemeInitFingerprint.matchSingle().method
        requireLocalRegisters(method, 2, "Lej9;.<clinit>")
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SPUT_WIDE &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lej9;->b:J"
        }
        if (index < 0) {
            throw PatchException("Could not locate the Gold accent initialization.")
        }
        val codeUnits = computeCodeUnits(body)
        val tryBlocks = method.implementation?.tryBlocks.orEmpty()
        for (reg in 0..1) {
            if (!isRegisterDeadFrom(body, codeUnits, index + 1, reg, tryBlocks)) {
                throw PatchException(
                    "Register v$reg is still live after Lej9;->b:J initialization in Lej9;.<clinit>.",
                )
            }
        }

        method.addInstructions(
            index + 1,
            """
                invoke-static {}, $SETTINGS->goldAccentArgb()J
                move-result-wide v0
                invoke-static {v0, v1}, Lzs2;->d(J)J
                move-result-wide v0
                sput-wide v0, Lej9;->b:J
            """.trimIndent(),
        )
    }
}
