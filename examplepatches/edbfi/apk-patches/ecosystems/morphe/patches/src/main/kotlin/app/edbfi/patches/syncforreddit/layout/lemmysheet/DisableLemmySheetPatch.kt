// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.layout.lemmysheet

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val disableLemmySheetPatch =
    catalogPatch(Catalog.LEMMYSHEET) {
        compatibleWith(SYNC_FOR_REDDIT)

        execute {
            // The sheet's class and the fragment manager go to the helper that shows it, and nowhere else: without that call
            // there is nothing left to undo.
            val start = SyncMembers.START.mutable()
            val sheet = start.only(
                "call that shows the Sync for Lemmy sheet",
                InstructionFilter { _, instruction -> instruction.getReference<TypeReference>()?.type == SyncMembers.LEMMY_SHEET },
                opcode(Opcode.INVOKE_STATIC),
                opcode(Opcode.MOVE_RESULT_OBJECT),
                callOf(SyncMembers.SHOW_SHEET),
            )
            start.removeInstruction(sheet + 3)
        }
    }
