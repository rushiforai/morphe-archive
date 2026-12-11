/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-11.
 *
 * The fingerprints and the hooks follow Morphe's split of the Chapters and 'In this video' buttons:
 * https://github.com/MorpheApp/morphe-patches/commit/a43dad0
 */

package app.morphe.patches.youtube.player.seekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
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
private const val SHOW_CHAPTER_TITLE_HOOK =
    "$PATCHES_PATH/TimeBarEntryPointPatch;->showTimeBarChapterTitle(Z)Z"
private const val SHOW_IN_THIS_VIDEO_HOOK =
    "$PATCHES_PATH/TimeBarEntryPointPatch;->showTimeBarInThisVideo(Z)Z"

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
 * Those two are hooked by [installLegacyTimeBarEntryPoints].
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

// region YouTube 20.05 and 21.13

private const val TEXT_UTILS_IS_EMPTY = "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z"
private const val TEXT_VIEW_SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
private const val TEXT_VIEW_SET_CONTENT_DESCRIPTION =
    "Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V"

/**
 * The match of the call that sets the visibility of a text view, in the fingerprints of the older app
 * versions. The wrapper of the text view has the visibility method `(ZZ)V`: shown, animate.
 */
private const val LEGACY_VISIBILITY_MATCH = 2

/** The match of the allocation of the consumer of the "In this video" text view on YouTube 21.13. */
private const val LEGACY_ALLOCATION_MATCH = 0

/**
 * Sets the text and the visibility of the chapter title next to the timestamp.
 *
 * YouTube 20.05 and 21.13 show the chapter title and "In this video" in two text views that are toggled
 * apart from each other, and the button around them is always there. The method takes whether to animate.
 * It returns nothing on 20.05, and the visibility on 21.13, where the visibility also decides whether the
 * button that holds the two text views is shown.
 *
 * On 21.13 the method that sets "In this video" has the same calls, but goes on to call another method
 * after the visibility instead of returning.
 */
private object LegacyChapterTitleVisibilityFingerprint : Fingerprint(
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(smali = TEXT_UTILS_IS_EMPTY),
        methodCall(smali = TEXT_VIEW_SET_TEXT),
        methodCall( // Sets the visibility of the chapter title.
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Z", "Z"),
            location = MatchAfterWithin(4),
        ),
        anyInstruction(
            opcode(Opcode.RETURN_VOID),
            opcode(Opcode.RETURN),
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * YouTube 20.05: the consumer that sets the text and the visibility of "In this video". It reads the state
 * of the class of the chapter title, which is [chapterTitleType].
 */
private fun legacyInThisVideoConsumerFingerprint(chapterTitleType: String) = Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(smali = TEXT_VIEW_SET_TEXT),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = chapterTitleType,
        ),
        methodCall( // Sets the visibility of "In this video".
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Z", "Z"),
        ),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately()),
    ),
)

/**
 * YouTube 21.13: the method of the class of the chapter title, which is [chapterTitleType], that sets the
 * text and the visibility of "In this video". The compiler inlined the consumer of the text view into it
 * and left the allocation of the consumer, which holds whether to show the text view.
 */
private fun legacyInThisVideoInlinedFingerprint(chapterTitleType: String) = Fingerprint(
    definingClass = chapterTitleType,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall( // The allocation of the consumer.
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("Ljava/lang/Object;", "Z", "Z", "I"),
        ),
        methodCall(smali = TEXT_VIEW_SET_TEXT),
        methodCall(smali = TEXT_VIEW_SET_CONTENT_DESCRIPTION),
        methodCall( // Sets the visibility of "In this video".
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Z", "Z"),
            location = MatchAfterWithin(2),
        ),
    ),
)

/**
 * Lets the extension veto the `shown` flag that is about to reach the visibility of a text view.
 *
 * @param index The instruction that is given the flag.
 * @param shownRegister The register of the flag.
 * @param hook The extension method, `(Z)Z`.
 * @return False when the method is left as it was, because the register does not fit an `invoke-static`.
 */
internal fun MutableMethod.hookShownFlag(index: Int, shownRegister: Int, hook: String): Boolean {
    if (shownRegister > MAX_HOOK_REGISTER) return false

    addInstructionsAtControlFlowLabel(
        index,
        """
            invoke-static { v$shownRegister }, $hook
            move-result v$shownRegister
        """,
    )

    return true
}

/** The visibility call is `wrapper.visibility(shown, animate)`, so the flag is the first argument after it. */
private fun MutableMethod.shownRegisterOfVisibilityCall(index: Int) =
    getInstruction<FiveRegisterInstruction>(index).registerD

/** The allocation is `Consumer(host, shown, animate, kind)`. */
private fun MutableMethod.shownRegisterOfConsumerAllocation(index: Int) =
    getInstruction<FiveRegisterInstruction>(index).registerE

/** Hooks the visibility of the chapter title. [chapterTitleType] is the class of its method. */
private fun BytecodePatchContext.installLegacyInThisVideo(chapterTitleType: String): Boolean {
    legacyInThisVideoInlinedFingerprint(chapterTitleType).matchAllOrNull()?.singleOrNull()?.let { match ->
        val index = match.instructionMatches[LEGACY_ALLOCATION_MATCH].index

        return match.method.hookShownFlag(
            index,
            match.method.shownRegisterOfConsumerAllocation(index),
            SHOW_IN_THIS_VIDEO_HOOK,
        )
    }

    val consumer = legacyInThisVideoConsumerFingerprint(chapterTitleType).matchAllOrNull()?.singleOrNull()
        ?: return false
    val index = consumer.instructionMatches[LEGACY_VISIBILITY_MATCH].index

    return consumer.method.hookShownFlag(
        index,
        consumer.method.shownRegisterOfVisibilityCall(index),
        SHOW_IN_THIS_VIDEO_HOOK,
    )
}

private fun BytecodePatchContext.installLegacyTimeBarEntryPoints(): TimeBarEntryPointButtons {
    val chapterTitle = LegacyChapterTitleVisibilityFingerprint.matchAllOrNull()?.singleOrNull()
        ?: return TimeBarEntryPointButtons(chapters = false, inThisVideo = false)
    val visibilityIndex = chapterTitle.instructionMatches[LEGACY_VISIBILITY_MATCH].index
    val chapters = chapterTitle.method.hookShownFlag(
        visibilityIndex,
        chapterTitle.method.shownRegisterOfVisibilityCall(visibilityIndex),
        SHOW_CHAPTER_TITLE_HOOK,
    )

    return TimeBarEntryPointButtons(
        chapters = chapters,
        inThisVideo = installLegacyInThisVideo(chapterTitle.classDef.type),
    )
}

// endregion

/** Which of the two switches the app has a hook for. */
internal data class TimeBarEntryPointButtons(val chapters: Boolean, val inThisVideo: Boolean)

/**
 * Installs the hooks of the "Hide Chapters button" and "Hide 'In this video' button" switches.
 *
 * YouTube 21.39 and 21.45 have one button that holds either of the two, with one visibility call for both.
 * YouTube 20.05 and 21.13 have one text view for each, which are hooked on their own, so one of the two
 * may be missing from a build.
 *
 * @return The switches that were hooked. Nothing was changed for a switch that was not.
 */
internal fun BytecodePatchContext.installTimeBarEntryPointButtons(): TimeBarEntryPointButtons {
    if (installSharedTimeBarEntryPointButton()) return TimeBarEntryPointButtons(chapters = true, inThisVideo = true)

    return installLegacyTimeBarEntryPoints()
}

private fun BytecodePatchContext.installSharedTimeBarEntryPointButton(): Boolean {
    val match = TimeBarEntryPointVisibilityFingerprint.matchAllOrNull()?.singleOrNull() ?: return false

    return match.method.hookTimeBarEntryPointVisibility(
        isChapterResultIndex = match.instructionMatches[IS_CHAPTER_RESULT_MATCH].index,
        setVisibilityIndex = match.instructionMatches[SET_VISIBILITY_MATCH].index,
    )
}
