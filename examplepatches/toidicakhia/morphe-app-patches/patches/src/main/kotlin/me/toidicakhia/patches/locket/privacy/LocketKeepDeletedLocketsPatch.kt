package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/**
 * In 2.2.0 the History loader fetches the `deleted_moments` Firestore
 * subcollection for each batch of moments and filters the returned ids out
 * (`nr4` case 3 builds the id set). Removing the loop body that copies each
 * document id into that set makes the loader keep every already-cached
 * Moment, matching the 1.247.3 behaviour of no-oping the local delete
 * mutators. Media already removed server-side may still fail to load.
 */
@Suppress("unused")
val locketKeepDeletedLocketsPatch = bytecodePatch(
    name = "Keep deleted Lockets",
    description = "Keeps Moments that are already cached in History after they are deleted. " +
        "Deleted media that was not cached may not load.",
    default = false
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
        if (stringSites.size != 1) {
            throw PatchException(
                "Expected 1 deleted_moments query in nr4.invokeSuspend, " +
                    "found ${stringSites.size}."
            )
        }

        // In the loop over the query snapshot the only instructions between
        // `iterator.next()` and `set.add(id)` are the document-id getter and
        // its move-result. Removing those three keeps the iterator advancing
        // while the returned set stays empty.
        val addIndex = (stringSites.single() + 1..body.lastIndex).firstOrNull { index ->
            (body[index] as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Ljava/util/Collection;->add") == true
        } ?: throw PatchException("Could not locate the deleted-moment id insertion.")

        val getter = body.getOrNull(addIndex - 2) as? ReferenceInstruction
            ?: throw PatchException("Unexpected deleted-moment id loop shape.")
        if (getter.reference?.toString()?.contains("Ll44;->f()Ljava/lang/String;") != true ||
            body[addIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected deleted-moment id loop shape.")
        }

        implementation.removeInstruction(addIndex)
        implementation.removeInstruction(addIndex - 1)
        implementation.removeInstruction(addIndex - 2)
    }
}
