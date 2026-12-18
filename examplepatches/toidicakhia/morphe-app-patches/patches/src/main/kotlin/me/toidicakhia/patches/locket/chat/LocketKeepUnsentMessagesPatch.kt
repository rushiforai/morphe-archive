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
// Keep unsent messages.

package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDirectMessageMapperFingerprint
import me.toidicakhia.patches.locket.LocketGroupUpdateApplierFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

@Suppress("unused")
val locketKeepUnsentMessagesPatch = bytecodePatch(
    name = "Keep unsent messages",
    description = "Keeps the cached text of a chat message after the sender " +
            "unsends it. The sender still sees the message removed.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)

    execute {
        val method = LocketDirectMessageMapperFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Direct-message mapper has no mutable implementation.")
        val body = implementation.instructions.toList()

        val trueSites = body.indices.filter { index ->
            body[index].opcode == Opcode.SGET_OBJECT &&
                    (body[index] as? ReferenceInstruction)
                        ?.reference
                        ?.toString()
                        ?.contains("Ljava/lang/Boolean;->TRUE") == true
        }
        if (trueSites.size != 2) {
            throw PatchException(
                "Expected 2 Boolean.TRUE reads in the direct-message mapper, " +
                        "found ${trueSites.size}."
            )
        }

        val falseReference = ImmutableFieldReference(
            "Ljava/lang/Boolean;",
            "FALSE",
            "Ljava/lang/Boolean;"
        )
        for (index in trueSites) {
            // 🐉 keep-unsent-messages-72acf8
            val register = (body[index] as OneRegisterInstruction).registerA
            implementation.replaceInstruction(
                index,
                BuilderInstruction21c(Opcode.SGET_OBJECT, register, falseReference)
            )
        }

        val applier = LocketGroupUpdateApplierFingerprint.matchSingle().method
        val applierImplementation = applier.implementation
            ?: throw PatchException("Group update applier has no mutable implementation.")
        val applierBody = applierImplementation.instructions.toList()

        val deletedSites = applierBody.indices.filter { index ->
            applierBody[index].opcode == Opcode.INSTANCE_OF &&
                    (applierBody[index] as? ReferenceInstruction)
                        ?.reference
                        ?.toString()
                        ?.contains("Lv37;") == true
        }
        if (deletedSites.size != 1) {
            throw PatchException(
                "Expected 1 group messageDeleted branch in so6.invokeSuspend, " +
                        "found ${deletedSites.size}."
            )
        }
        val branchIndex = deletedSites.single()
        val resultRegister = (applierBody[branchIndex] as OneRegisterInstruction).registerA
        applier.addInstruction(branchIndex + 1, "const/4 v$resultRegister, 0x0")
    }
}
