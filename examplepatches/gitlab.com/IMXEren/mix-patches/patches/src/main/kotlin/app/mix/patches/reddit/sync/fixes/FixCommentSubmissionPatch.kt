/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NETWORK_RESPONSE = "Lcom/android/volley/NetworkResponse;"
private const val COMMENT_SUBMISSION = "Lapp/mix/extension/syncforreddit/fixes/CommentSubmission;"

@Suppress("unused")
val fixCommentSubmissionPatch = patch(
    name = "Fix comment submission status",
    description = "Distinguishes posted comments from rejected or unconfirmed submissions to avoid duplicate posts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        CommentResponseFingerprint.method.apply {
            val check = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let {
                    it.definingClass == "Lorg/apache/commons/lang3/StringUtils;" && it.name == "contains"
                } == true
            }
            val body = getInstruction<FiveRegisterInstruction>(check).registerC
            replaceInstruction(check, "invoke-static {v$body}, $COMMENT_SUBMISSION->hasNoErrors(Ljava/lang/String;)Z")
            val drafts = classDefBy { it.sourceFile == "DraftManager.java" }.type
            val clearDraft = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.definingClass == drafts
            }
            check(getInstruction(clearDraft - 1).opcode == Opcode.IGET_OBJECT)
            val success = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let {
                    it.definingClass == "Lcom/android/volley/Response;" && it.name == "success"
                } == true
            }
            val result = getInstruction<FiveRegisterInstruction>(success).registerC
            val responseBranch = implementation!!.instructions.indices.first {
                it > check && getInstruction(it).opcode == Opcode.IF_NEZ
            }
            val decode = getInstruction<BuilderOffsetInstruction>(responseBranch).target.location.index + 1
            addInstructions(decode, """
                invoke-static {p1}, $COMMENT_SUBMISSION->posted($NETWORK_RESPONSE)Z
                move-result t0
                if-eqz t0, :decode
                const/4 v$result, 0x0
                goto :complete
            """.trimIndent(), ExternalLabel("decode", getInstruction(decode)),
                ExternalLabel("complete", getInstruction(clearDraft - 1)))
        }
        CommentErrorNotificationFingerprint.method.apply {
            val type = getInstruction(indexOfFirstInstructionOrThrow { opcode == Opcode.IGET })
                .getReference<FieldReference>()!!
            val notify = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let {
                    it.definingClass == "Ljava/lang/System;" && it.name == "currentTimeMillis"
                } == true
            }
            val title = implementation!!.instructions.drop(notify).first {
                it.getReference<MethodReference>()?.parameterTypes == listOf("Ljava/lang/CharSequence;")
            } as FiveRegisterInstruction
            addInstructions(notify, """
                iget t0, p0, $type
                invoke-static {t0, p1}, $COMMENT_SUBMISSION->unconfirmed(ILjava/lang/String;)Z
                move-result t0
                if-eqz t0, :notify
                const-string v${title.registerD}, "Couldn't confirm comment submission"
                const-string p1, "Refresh the thread before trying again."
                const/4 p2, 0x0
            """.trimIndent(), ExternalLabel("notify", getInstruction(notify)))
        }
    }
}
