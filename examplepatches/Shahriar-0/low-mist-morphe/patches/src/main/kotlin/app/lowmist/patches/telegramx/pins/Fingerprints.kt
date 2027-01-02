package app.lowmist.patches.telegramx.pins

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// The app saves for each chat which pinned message the user closed last. The key in its database is
// this text with the account before it and the chat after it. R8 inlined the code that uses it into several methods.
private const val CLOSED_MESSAGE_KEY = "dismiss_pinned_"

/**
 * Reads which pinned message was closed, to check if the newest one must be shown. More than one method does this.
 */
internal object GetClosedPinnedMessageFingerprint : Fingerprint(
    filters = listOf(
        string(CLOSED_MESSAGE_KEY),
        methodCall(
            smali = "Lme/vkryl/leveldb/LevelDB;->getLong(Ljava/lang/String;J)J",
            location = MatchAfterWithin(15)
        )
    )
)

/**
 * Called when the user closes the pinned messages of a chat. Saves the newest message with the key.
 */
internal object ClosePinnedMessagesFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(CLOSED_MESSAGE_KEY),
        methodCall(
            returnType = "V",
            parameters = listOf("J", "Ljava/lang/String;"),
            location = MatchAfterWithin(15)
        )
    )
)

/**
 * Called when the user opens the pinned messages from the menu of a chat. Removes the key.
 */
internal object OpenPinnedMessagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string(CLOSED_MESSAGE_KEY),
        methodCall(
            // The constructor of the StringBuilder for the key has the same parameter, but is a direct call.
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Ljava/lang/String;"),
            location = MatchAfterWithin(15)
        )
    )
)
