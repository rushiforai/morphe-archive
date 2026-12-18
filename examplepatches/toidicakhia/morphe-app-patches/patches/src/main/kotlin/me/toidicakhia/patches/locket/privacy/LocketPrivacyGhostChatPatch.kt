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
// Ghost mode for chat.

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
import me.toidicakhia.patches.locket.LocketGroupMarkAsReadFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketPrivacyGhostChatPatch = bytecodePatch(
    name = "Ghost mode for chat",
    description = "Stops Locket from telling the other person that you read their chat " +
            "messages. Your own unread state still updates. Off by default; enable it in " +
            "Locket Extra. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 privacy-ghost-chat-b11c7f
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markGhostChatPatchApplied()V")
        }

        val method = LocketGroupMarkAsReadFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val insertions = body.indices.filter { index ->
            body[index].opcode == Opcode.NEW_INSTANCE &&
                    (body[index] as? ReferenceInstruction)?.reference?.toString() == "Lpa;"
        }
        if (insertions.isEmpty()) {
            throw PatchException("Could not locate the markAsRead command sites.")
        }
        for (index in insertions.sortedDescending()) {

            val scratch = (body[index] as OneRegisterInstruction).registerA
            method.addInstructions(
                index,
                """
                    invoke-static {}, $SETTINGS->isGhostChatActive()Z
                    move-result v$scratch
                    if-eqz v$scratch, :send
                    sget-object v$scratch, Lfz6;->a:Lfz6;
                    return-object v$scratch
                    :send
                    nop
                """.trimIndent()
            )
        }
    }
}
