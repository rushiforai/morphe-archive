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
// Enable unsend message.

package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMessageActionInitFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketUnsendMessagePatch = bytecodePatch(
    name = "Enable unsend message",
    description = "Shows Undo Send for your own chat messages within Locket's 24-hour window. " +
        "A Locket Extra switch can turn it off. Experimental: the server must accept the unsend.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 unsend-message-patch-c68b2b
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markUnsendMessagePatchApplied()V")
        }

        LocketMessageActionInitFingerprint.matchSingle().method.apply {
            val locals = requireLocalRegisters(this, 0, "message action constructor")
            val impl = implementation
                ?: throw PatchException("Message action constructor has no mutable implementation.")
            if (locals >= 2) {
                addInstructions(
                    0,
                    """
                        move-object/from16 v0, p1
                        move/from16 v1, p5
                        invoke-static/range {v0 .. v1}, $SETTINGS->applyUnsendGate(Ljava/lang/String;Z)Z
                        move-result v1
                        move/16 p5, v1
                    """.trimIndent(),
                )
            } else {
                // locals in 0..1 => p1 is v1..v2, p5 is v5..v6 (both < 16).
                val p1Reg = locals + 1
                val p5Reg = locals + 5
                impl.addInstruction(
                    0,
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        2,
                        p1Reg,
                        p5Reg,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            SETTINGS,
                            "applyUnsendGate",
                            listOf("Ljava/lang/String;", "Z"),
                            "Z",
                        ),
                    ),
                )
                impl.addInstruction(1, BuilderInstruction11x(Opcode.MOVE_RESULT, p5Reg))
            }
        }
    }
}
