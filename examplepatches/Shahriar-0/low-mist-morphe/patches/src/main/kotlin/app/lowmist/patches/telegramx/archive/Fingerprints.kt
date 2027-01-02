package app.lowmist.patches.telegramx.archive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * Adds the row for the archive to the chat list, or removes it. The first boolean it reads is if the row is needed.
 */
internal object UpdateArchiveRowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "this", type = "Z"),
        methodCall(smali = "Ljava/util/ArrayList;->size()I"),
        // Adds the row as the first one, or removes the first one.
        methodCall(smali = "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V"),
        methodCall(smali = "Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;"),
        methodCall(definingClass = "Landroidx/recyclerview/widget/RecyclerView;", returnType = "V")
    )
)
