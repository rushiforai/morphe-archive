package app.lowmist.patches.telegramx.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val MESSAGE_CLASS = $$"Lorg/drinkless/tdlib/TdApi$Message;"

/**
 * Plays the next or previous message. The parameters are if it's the next one, and if the user pressed a button.
 */
internal object PlayNextMessageFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "Z"),
    filters = listOf(
        methodCall(smali = "Landroid/os/Message;->obtain(Landroid/os/Handler;III)Landroid/os/Message;"),
        // The message that is playing, and its index in the list.
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = MESSAGE_CLASS),
        methodCall(returnType = "I", parameters = listOf(MESSAGE_CLASS), location = MatchAfterWithin(1)),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately())
    )
)
