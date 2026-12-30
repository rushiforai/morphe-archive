/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.comment.hideEmojiRow

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode

private const val HIDE_EMOJI_ROW = "$PATCHES_DESCRIPTOR/comment/HideCommentEmojiRow;->hide(Z)Z"

/** Instagram 459.1.0.56.68 (386514750): the comment thread reads its emoji row flag from the bundle here. */
private object CommentThreadArgs : Fingerprint(
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("CommentThreadFragment.HIDE_EMOJI_BAR"),
        methodCall(smali = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;)Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val hideCommentEmojiRowPatch = patch(
    name = "Hide the comment emoji row",
    description = "Hides the row of emoji above the comment box. Starts off. Turn it on in Vetra settings > Comments.",
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch)

    execute {
        val match = CommentThreadArgs.match()
        val read = match.instructionMatches[2]
        val register = read.instruction.registersUsed.single()
        match.method.addInstructions(
            read.index + 1,
            """
                invoke-static/range {v$register .. v$register}, $HIDE_EMOJI_ROW
                move-result v$register
            """.trimIndent(),
        )
        enableSettings("hideCommentEmojiRow")
    }
}
