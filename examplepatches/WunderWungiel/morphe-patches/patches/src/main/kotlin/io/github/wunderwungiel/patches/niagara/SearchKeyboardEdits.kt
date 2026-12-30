package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.registersUsed

internal object SearchKeyboardEdits {
    private const val HELPER = "$RUNTIME_PACKAGE/SearchKeyboard;"

    /** Tells the helper about both requests for the search field's keyboard just before Niagara makes them. */
    fun watchRequests() {
        for (fingerprint in listOf(OpenSearchKeyboardFingerprint, ShowSearchKeyboardFingerprint)) {
            val request = fingerprint.instructionMatches.last()
            val field = request.instruction.registersUsed[1]
            fingerprint.method.addInstruction(
                request.index, "invoke-static { v$field }, $HELPER->onRequest(Landroid/view/View;)V",
            )
        }
    }

    fun hookHome() {
        HomeFocusChangedFingerprint.method.addInstruction(
            0, "invoke-static { p1 }, $HELPER->onHomeFocusChanged(Z)V",
        )
        HomePauseFingerprint.method.addInstruction(0, "invoke-static { }, $HELPER->onHomePause()V")
    }
}
