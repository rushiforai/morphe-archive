/*
 * Shared hook on the story "..." menu (Instagram 452.1.0.53.64).
 *
 * Several patches of this bundle add one entry to that menu (Story likes, Watch history). Each
 * one calls this helper with its own extension class; the class must expose
 *   static CharSequence[] addButtons(CharSequence[])      - returns the labels plus its own entry
 *   static boolean buttonAction(CharSequence, Context)    - true when the tapped label was its own
 * Hooks stack: the second patch's code is placed before the first one's, and each handler returns
 * false for labels that are not its own so the chain falls through to Instagram's original code.
 *
 * The way a custom entry is added to the options dialog (append to the label array being built,
 * then intercept the tap) follows Piko's StoryButton <https://github.com/crimera/piko>
 * (GPLv3; see NOTICE.piko).
 */

package app.morphe.patches.instagram.common

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Builders of the `CharSequence[]` shown by the story "..." bottom sheet. 452 splits it into three
 * methods that each build a list and return the same CharSequence[]:
 * - `A0r` is the overflow sheet (it also carries the `[INTERNAL] Pause Playback` debug entry),
 * - `A0s` is the regular story action sheet,
 * - `A0t` is the story-highlight action sheet.
 * The caller dispatches to exactly one of them per open, so every one must carry our entries.
 */
internal val storyMenuBuilders = listOf(
    Fingerprint(definingClass = "LX/0YmS;", name = "A0r"),
    Fingerprint(definingClass = "LX/0YmS;", name = "A0s"),
    Fingerprint(definingClass = "LX/0YmS;", name = "A0t"),
)

/** Handles a tap on an entry of that dialog (452: LX/0YmS.A0I); the clicked label is its last parameter. */
internal object StoryOptionsClickFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("explore_viewer", "friendships/mute_friend_reel/%s/", "[INTERNAL] Pause Playback"),
    custom = { method, _ -> method.parameterTypes.lastOrNull() == "Ljava/lang/CharSequence;" },
)

context(patchContext: BytecodePatchContext)
internal fun hookStoryMenu(extensionClass: String) {
    val tag = extensionClass.substringAfterLast('/').removeSuffix(";").lowercase()

    // "..." menu: append the entry to the array each builder returns. All three converge on a
    // single `return-object` (after their `toArray`), so hooking that point covers every path.
    storyMenuBuilders.forEach { fingerprint ->
        fingerprint.method.apply {
            val returnIndex = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) throw PatchException("Story options builder has no return-object")
            val arrayRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA

            addInstructions(
                returnIndex,
                """
                invoke-static {v$arrayRegister}, $extensionClass->addButtons([Ljava/lang/CharSequence;)[Ljava/lang/CharSequence;
                move-result-object v$arrayRegister
                """.trimIndent(),
            )
        }
    }

    // "..." menu click: intercept our label before Instagram's own handling.
    StoryOptionsClickFingerprint.method.apply {
        val classDef = StoryOptionsClickFingerprint.classDef
        val activityField = classDef.fields.firstOrNull { it.type == "Landroid/app/Activity;" }
            ?: throw PatchException("Story options handler has no Activity field")
        val textIndex = parameters.indexOfLast { it.type == "Ljava/lang/CharSequence;" }
        val helperIndex = parameters.indexOfLast { it.type == classDef.type }
        if (textIndex < 0 || helperIndex < 0) throw PatchException("Unexpected story options click signature")

        addInstructionsWithLabels(
            0,
            """
            move-object/from16 v0, p$textIndex
            move-object/from16 v1, p$helperIndex
            iget-object v2, v1, $activityField
            invoke-static {v0, v2}, $extensionClass->buttonAction(Ljava/lang/CharSequence;Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :wagg13_${tag}_original
            return-void
            """.trimIndent(),
            ExternalLabel("wagg13_${tag}_original", getInstruction(0)),
        )
    }
}
