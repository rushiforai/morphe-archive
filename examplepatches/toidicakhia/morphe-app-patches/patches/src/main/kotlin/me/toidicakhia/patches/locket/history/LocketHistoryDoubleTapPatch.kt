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
// Double-tap on a History photo.

package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val DOUBLE_TAP = "Lme/toidicakhia/extension/locket/history/LocketHistoryDoubleTap;"

@Suppress("unused")
val locketHistoryDoubleTapPatch = patch(
    name = "Double-tap a Locket to like",
    description = "Double-tap a friend's Locket in History to send a yellow heart.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markHistoryDoubleTapPatchApplied()V",
        )
        LocketHistoryCardLayoutFingerprint.matchSingle().method.addPhotoDoubleTap()
    }
}

/** The card's first parameter is the Locket; its photo box is the modifier tagged "history-card-photo". */
internal fun MutableMethod.addPhotoDoubleTap() {
    val insns = instructions.toList()
    val tag = insns.indices.singleOrNull {
        ((insns[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "history-card-photo"
    } ?: throw PatchException("History photo tag not found.")
    val result = tag + 2
    // Two registers are free here: the constant and the wide value written right after the tag.
    val scratch = (insns.getOrNull(result + 1) as? OneRegisterInstruction)?.registerA
    val wide = insns.drop(result + 1).take(6).firstOrNull { it.opcode == Opcode.IGET_WIDE }
    if (insns.getOrNull(result)?.opcode != Opcode.MOVE_RESULT_OBJECT || scratch == null ||
        insns[result + 1].opcode != Opcode.CONST_4 || (wide as? OneRegisterInstruction)?.registerA != scratch
    ) {
        throw PatchException("Unexpected History photo modifier.")
    }
    val modifier = (insns[result] as OneRegisterInstruction).registerA
    addInstructions(
        result + 1,
        """
            move-object/from16 v$scratch, v$modifier
            move-object/from16 v${scratch + 1}, p0
            invoke-static/range {v$scratch .. v${scratch + 1}}, $DOUBLE_TAP->photo(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$modifier
            check-cast v$modifier, La5a;
        """,
    )
}
