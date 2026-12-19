package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** The feed stores disableVoting, the detail footer stores voteEnabled. Both feed Reddit's VoteButtonGroup. */
internal fun installArchiveVoting() {
    val card = Fingerprint(strings = listOf("PostActionScoreBarElement(linkId=", ", disableVotingForPcpV2="))
    val footer = Fingerprint(strings = listOf("RplLinkFooterActionBarState(postId=", ", voteEnabled="))
    for (model in listOf(card, footer)) {
        val description = model.match().method
        val fields = description.instructions.filter { it.opcode == Opcode.IGET_BOOLEAN }
            .map { (it as ReferenceInstruction).reference as FieldReference }.toList()
        // The feed ends with disableVoting and isCrosspostable. The footer starts with hideScore and voteEnabled.
        val flag = if (model === card) fields.takeLast(2).first() else fields[1]
        val ctor = Fingerprint(definingClass = description.definingClass, name = "<init>").match().method
        val code = ctor.instructions.toList()
        val id = code.filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.type == "Ljava/lang/String;" && it.definingClass == description.definingClass }
        require(code.last().opcode == Opcode.RETURN_VOID)
        ctor.addInstructionsWithLabels(
            code.lastIndex,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $id
                invoke-static {v1}, Lapp/tweakbox/extension/reddit/ActivityBadges;->readOnlyVote(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :stock
                const/4 v1, ${if (model === card) "0x1" else "0x0"}
                iput-boolean v1, v0, $flag
                :stock
                nop
            """,
        )
    }
}
