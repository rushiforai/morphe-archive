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
// Keep deleted Lockets.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDeletedMomentsQueryFingerprint
import me.toidicakhia.patches.locket.history.computeCodeUnits
import me.toidicakhia.patches.locket.history.incomingBranchIndices
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

@Suppress("unused")
val locketKeepDeletedLocketsPatch = bytecodePatch(
    name = "Keep deleted Lockets",
    description = "Keeps Moments that are already cached in History after they are deleted. " +
        "Deleted media that was not cached may not load.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)

    execute {
        val method = LocketDeletedMomentsQueryFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Deleted-moments query has no mutable implementation.")
        val body = implementation.instructions.toList()

        val stringSites = body.indices.filter { index ->
            ((body[index] as? ReferenceInstruction)?.reference as? StringReference)
                ?.string == "deleted_moments"
        }
        // 🐉 keep-deleted-lockets-51cdab
        if (stringSites.size != 1) {
            throw PatchException(
                "Expected 1 deleted_moments query in df4.invokeSuspend, " + "found ${stringSites.size}.",
            )
        }

        val addIndex = (stringSites.single() + 1..body.lastIndex).firstOrNull { index ->
            (body[index] as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Ljava/util/Collection;->add") == true
        } ?: throw PatchException("Could not locate the deleted-moment id insertion.")

        val getter = body.getOrNull(addIndex - 2) as? ReferenceInstruction
            ?: throw PatchException("Unexpected deleted-moment id loop shape.")
        if (getter.reference.toString().contains("Lom4;->f()Ljava/lang/String;") != true ||
            body[addIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected deleted-moment id loop shape.")
        }

        if (body.getOrNull(addIndex + 1)?.opcode == Opcode.MOVE_RESULT) {
            throw PatchException(
                "Unexpected move-result after deleted-moment Collection.add; refusing to leave orphaned move-result.",
            )
        }

        val codeUnits = computeCodeUnits(body)
        for (targetIdx in (addIndex - 2)..addIndex) {
            val incoming = incomingBranchIndices(body, codeUnits, targetIdx)
            if (incoming.isNotEmpty()) {
                throw PatchException(
                    "Unexpected incoming branch(es) $incoming to deleted-moment removal instruction at index $targetIdx.",
                )
            }
        }

        implementation.removeInstruction(addIndex)
        implementation.removeInstruction(addIndex - 1)
        implementation.removeInstruction(addIndex - 2)
    }
}
