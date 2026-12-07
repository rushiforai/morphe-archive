/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 *
 * The fingerprint and the hook follow Morphe's split of the Chapters and 'In this video' buttons:
 * https://github.com/MorpheApp/morphe-patches/commit/a43dad0
 */

package app.morphe.patches.youtube.player.seekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SHOW_TIME_BAR_ENTRY_POINT_HOOK =
    "$PATCHES_PATH/TimeBarEntryPointPatch;->showTimeBarEntryPoint(ZZ)Z"

/** The registers of an `invoke-static` hook are four bits wide. */
private const val MAX_HOOK_REGISTER = 15

/**
 * Sets the visibility of the button beside the timestamp, which opens the chapters or, for a video
 * without chapters, "In this video". The app shows one of the two with that button, so the visibility
 * call is where each kind can be hidden on its own.
 *
 * Matches YouTube 21.39 and 21.45. The call that follows the result of the check for chapters is the
 * visibility of the button itself. YouTube 20.05 and 21.13 have no such call: they toggle the chapter
 * title and "In this video" separately and leave the button in place, or update it only behind a flag.
 */
private object TimeBarEntryPointVisibilityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(smali = "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z"),
        methodCall( // Whether the chapter title is shown.
            definingClass = "this",
            returnType = "Z",
            parameters = listOf("Z"),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess( // The button.
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            location = MatchAfterImmediately(),
        ),
        methodCall( // Sets the visibility of the button.
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Z", "Z"),
            location = MatchAfterWithin(6),
        ),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately()),
    ),
)

private const val IS_CHAPTER_RESULT_MATCH = 2
private const val SET_VISIBILITY_MATCH = 4

/** Whether an instruction between the two indices writes the register. */
private fun MutableMethod.writesRegisterBetween(register: Int, fromIndex: Int, toIndex: Int) =
    (fromIndex until toIndex).any { index ->
        val instruction = getInstruction(index)

        instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == register
    }

/**
 * Lets the extension veto the visibility that the app sets for the button, knowing whether the button
 * shows the chapter title or "In this video". The decision is made right before the call, so that every
 * path of the method goes through it.
 *
 * @param isChapterResultIndex The result of the check for chapters.
 * @param setVisibilityIndex The call that sets the visibility of the button.
 * @return False when the method is left as it was, because the result of the check cannot reach the call:
 * its register does not fit the hook or another instruction overwrites it first.
 */
internal fun MutableMethod.hookTimeBarEntryPointVisibility(
    isChapterResultIndex: Int,
    setVisibilityIndex: Int,
): Boolean {
    val isChapterRegister = getInstruction<OneRegisterInstruction>(isChapterResultIndex).registerA
    val showRegister = getInstruction<FiveRegisterInstruction>(setVisibilityIndex).registerD

    if (isChapterRegister > MAX_HOOK_REGISTER) return false
    if (writesRegisterBetween(isChapterRegister, isChapterResultIndex + 1, setVisibilityIndex)) return false

    addInstructionsAtControlFlowLabel(
        setVisibilityIndex,
        """
            invoke-static { v$showRegister, v$isChapterRegister }, $SHOW_TIME_BAR_ENTRY_POINT_HOOK
            move-result v$showRegister
        """,
    )

    return true
}

/**
 * Installs the hook of the "Hide Chapters button" and "Hide 'In this video' button" switches.
 *
 * @return False when this version has no such button visibility call, and nothing was changed.
 */
internal fun BytecodePatchContext.installTimeBarEntryPointButtons(): Boolean {
    val match = TimeBarEntryPointVisibilityFingerprint.matchAllOrNull()?.singleOrNull() ?: return false

    return match.method.hookTimeBarEntryPointVisibility(
        isChapterResultIndex = match.instructionMatches[IS_CHAPTER_RESULT_MATCH].index,
        setVisibilityIndex = match.instructionMatches[SET_VISIBILITY_MATCH].index,
    )
}
