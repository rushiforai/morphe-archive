package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SEARCH = "Lapp/tweakbox/extension/reddit/ChatSearch;"

/** A chat opened from results goes back to them. Chats home, which Reddit has below it, must not show on the way. */
internal fun installReturnToResults() {
    val model = ChatScreenModelFingerprint.originalMethod
    replaceBridge(SEARCH, "chatModel", locals = 1) {
        """
            instance-of v0, p0, $CHAT_SCREEN
            if-eqz v0, :other
            check-cast p0, $CHAT_SCREEN
            invoke-virtual {p0}, $model
            move-result-object v0
            return-object v0
            :other
            const/4 v0, 0x0
            return-object v0
        """
    }

    val remove = RemoveScreenFingerprint.match()
    val screenRead = remove.instructionMatches[2]
    val screen = screenRead.fieldReference
    remove.method.addInstruction(
        screenRead.index + 1,
        "invoke-static {v${(screenRead.instruction as TwoRegisterInstruction).registerA}}, " +
            "$SEARCH->leaving(Ljava/lang/Object;)V",
    )

    // The next instructions overwrite the register that held the pair.
    val swipe = StartBackSwipeFingerprint.match()
    val entry = (swipe.instructionMatches[1].instruction as OneRegisterInstruction).registerA
    val start = swipe.instructionMatches[4]
    val pair = (swipe.instructionMatches[2].instruction as
        com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
    check(entry < 16 && pair < 16 && entry != pair) { "Unexpected registers in ${swipe.method}" }
    swipe.method.addInstructionsWithLabels(
        start.index,
        """
            if-eqz v$entry, :reddit
            iget-object v$pair, v$entry, $screen
            invoke-static {v$pair}, $SEARCH->returnsToResults(Ljava/lang/Object;)Z
            move-result v$pair
            if-eqz v$pair, :reddit
            sget-object v$pair, ${kotlinUnitField()}
            return-object v$pair
            :reddit
            nop
        """,
    )
}
