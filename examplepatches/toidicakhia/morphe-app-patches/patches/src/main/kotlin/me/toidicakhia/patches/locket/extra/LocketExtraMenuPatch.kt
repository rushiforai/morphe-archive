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
// Handles extra menu patch for Locket.

package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketMainActivityOnNewIntentFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketProfileSupportSectionFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXTRA_MENU_ENTRY = "Lme/toidicakhia/extension/locket/extra/LocketExtraEntry;"

private const val SETTINGS_ROW_METHOD =
    "Lv7g;->c(Lq6g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;" +
            "Ljava/lang/String;JZZLgo6;II)V"

@Suppress("unused")
internal val locketExtraMenuPatch = bytecodePatch(
    description = "Adds a Locket Extra row to the Support section of the profile menu with " +
            "the Gold runtime switches, camera capture mode, JPEG quality, a pause control and " +
            "a restart action."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {

        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $EXTRA_MENU_ENTRY->install(Landroid/app/Activity;)V"
        )

        LocketMainActivityOnNewIntentFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p0, p1}, $EXTRA_MENU_ENTRY->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
        )

        val supportMethod = LocketProfileSupportSectionFingerprint.matchSingle().method
        val rowCall = supportMethod.instructions.toList().indexOfLast { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    (instruction as? ReferenceInstruction)
                        ?.reference
                        ?.toString() == SETTINGS_ROW_METHOD
        }
        // 🐉 extra-menu-patch-da8bfb
        if (rowCall < 0) {
            throw PatchException("Could not find the Support row composable in zg6.invoke.")
        }

        supportMethod.addInstructions(
            rowCall + 1,
            """
                sget-object v8, Lq6g;->H0:Lq6g;
                const v9, 0x7f070180
                const v10, 0x41a347ae
                const v11, 0x41a347ae
                invoke-static {}, $EXTRA_MENU_ENTRY->menuAction()Lkotlin/jvm/functions/Function1;
                move-result-object v12
                const/4 v13, 0x0
                const-string v14, "Locket Extra"
                const-wide/16 v15, 0x0
                const/16 v17, 0x0
                const/16 v18, 0x0
                move-object/from16 v19, v0
                const/16 v20, 0xd86
                const/16 v21, 0x3a0
                invoke-static/range {v8 .. v21}, Lv7g;->c(Lq6g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLgo6;II)V
            """
        )
    }
}
