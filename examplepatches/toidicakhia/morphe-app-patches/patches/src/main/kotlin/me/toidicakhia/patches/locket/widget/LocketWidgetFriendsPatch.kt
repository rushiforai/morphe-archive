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
package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.string
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val WIDGET_FRIENDS = "Lme/toidicakhia/extension/locket/widget/LocketWidgetFriends;"

/** Shared coroutine class; one of its cases sends getLatestMomentV2 and parses the answer. */
internal object LatestMomentRequestFingerprint : Fingerprint(definingClass = "Lvc;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    filters = listOf(string("getLatestMomentV2")))

@Suppress("unused")
val locketWidgetFriendsPatch = patch(
    name = "Widget friends",
    description = "Lets you choose which friends can appear on the home-screen widget. A Locket from anyone else " +
        "leaves the current photo in place. Choose friends in Locket Extra.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markWidgetFriendsPatchApplied()V")

        LatestMomentRequestFingerprint.matchSingle().method.apply {
            fun indexOfCall(reference: String, after: Int = 0): Int {
                val index = instructions.withIndex().indexOfFirst { (i, instruction) ->
                    i >= after && (instruction as? ReferenceInstruction)?.reference?.toString() == reference
                }
                if (index < 0) throw PatchException("Widget friends: $reference not found.")
                return index
            }

            // Later sites first, so the earlier indices stay valid.
            val changed = indexOfCall("Llt8;-><init>(Lw6a;Ljava/lang/String;ILc7a;)V")
            // Llt8;.<init>(result, moment, syncToken, missed, streak): all but the result are dead after it.
            val changedCall = instructions.toList()[changed] as FiveRegisterInstruction
            val result = changedCall.registerC
            val moment = changedCall.registerD
            val spare = changedCall.registerE
            val sender = changedCall.registerF
            addInstructions(changed + 1, """
                iget-object v$sender, v$moment, Lw6a;->b:Ljava/lang/String;
                iget-object v$moment, p0, Lvc;->d:Ljava/lang/Object;
                sget-object v$spare, Lot8;->a:Lot8;
                invoke-static {v$result, v$sender, v$moment, v$spare}, $WIDGET_FRIENDS->result(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$result
            """.trimIndent())

            val empty = indexOfCall("Lmt8;-><init>(Lc7a;)V")
            val emptyResult = (instructions.toList()[empty] as FiveRegisterInstruction).registerC
            if (emptyResult != 0) throw PatchException("Widget friends: unexpected register for the empty answer.")
            addInstructions(empty + 1, """
                const/4 v1, 0x0
                iget-object v2, p0, Lvc;->d:Ljava/lang/Object;
                sget-object v3, Lot8;->a:Lot8;
                invoke-static {v0, v1, v2, v3}, $WIDGET_FRIENDS->result(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
            """.trimIndent())

            // The payload is built right after the function name is loaded.
            val name = instructions.toList().indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() == "getLatestMomentV2"
            }
            val payload = indexOfCall("Lsw1;->b(Ljava/lang/String;)Ljava/io/Serializable;", name)
            val data = (instructions.toList()[payload + 1] as OneRegisterInstruction).registerA
            // The serialized string register is dead once the payload exists.
            val json = (instructions.toList()[payload] as FiveRegisterInstruction).registerD
            addInstructions(payload + 2, """
                iget-object v$json, p0, Lvc;->d:Ljava/lang/Object;
                invoke-static {v$data, v$json}, $WIDGET_FRIENDS->request(Ljava/io/Serializable;Ljava/lang/Object;)Ljava/io/Serializable;
                move-result-object v$data
            """.trimIndent())
        }
    }
}
