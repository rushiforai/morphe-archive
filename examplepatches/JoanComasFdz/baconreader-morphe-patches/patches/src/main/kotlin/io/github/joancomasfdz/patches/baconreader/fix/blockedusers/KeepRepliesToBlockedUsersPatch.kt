// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.blockedusers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/blockedusers/KeepRepliesToBlockedUsersPatch;"

private const val COMMENT_HOLDER = "Lcom/onelouder/baconreader/adapters/CommentHolder;"

// With "Hide Blocked User comments" on, BaconReader leaves a blocked user's comment out of the thread, and every reply
// under it with it. The comment now stays, as a placeholder with no author, text or awards, and its replies show.
@Suppress("unused")
val keepRepliesToBlockedUsersPatch = bytecodePatch(
    name = "Keep replies to blocked users",
    description = "Shows the replies to a blocked user's comment, under a placeholder for the comment.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        // The thread keeps the blocked user's comment, and goes on into its replies.
        ThreadManagerFlattenRepliesFingerprint.let { fingerprint ->
            fingerprint.method.replaceInstruction(
                fingerprint.instructionMatches.first().index,
                "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->hideBlockedComment()Z",
            )
        }

        CommentHolderUpdateViewFingerprint.method.apply {
            // Its text is the placeholder: the row shows the comment's body_html.
            val bodyHtml = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.getReference<FieldReference>()?.let {
                        it.definingClass == "Lcom/onelouder/baconreader/reddit/Comment;" && it.name == "body_html"
                    } == true
            }
            val read = getInstruction<TwoRegisterInstruction>(bodyHtml)
            addInstructions(
                bodyHtml + 1,
                """
                    invoke-static { v${read.registerB}, v${read.registerA} }, $EXTENSION_CLASS_DESCRIPTOR->html(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v${read.registerA}
                """,
            )

            // Its author line and awards are hidden, and shown again for the next comment the row draws.
            val end = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                end,
                """
                    iget-object v0, p0, $COMMENT_HOLDER->comment:Lcom/onelouder/baconreader/reddit/Comment;
                    iget-object v1, p0, $COMMENT_HOLDER->commentSubText:Landroid/widget/TextView;
                    iget-object v2, p0, $COMMENT_HOLDER->awardLayout:Landroid/widget/LinearLayout;
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS_DESCRIPTOR->showAuthor(Ljava/lang/Object;Landroid/view/View;Landroid/view/View;)V
                """,
            )
        }
    }
}
