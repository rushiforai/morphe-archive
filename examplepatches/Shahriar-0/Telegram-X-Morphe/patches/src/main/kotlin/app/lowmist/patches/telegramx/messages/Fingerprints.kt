package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val MESSAGE_SECONDS_EXTENSION_CLASS = "$EXTENSION_PACKAGE/messages/MessageSecondsPatch;"
internal const val MY_MESSAGES_EXTENSION_CLASS = "$EXTENSION_PACKAGE/messages/MyMessagesPatch;"

/**
 * Creates the text with the time of a message. It can have the author of a post or "imported" before the time.
 */
internal object CreateMessageTimeFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "ImportedSign"),
        resourceLiteral(ResourceType.STRING, "failed"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "Ljava/lang/String;",
            parameters = listOf("J", "Ljava/util/concurrent/TimeUnit;")
        )
    )
)

internal object FormatOriginalTimeExtensionFingerprint : Fingerprint(
    definingClass = MESSAGE_SECONDS_EXTENSION_CLASS,
    name = "formatOriginalTime"
)

/**
 * Called when an item in the menu of a message is pressed. "Messages from" opens the search of the chat, and sets it to
 * the sender of the message. R8 inlined the method that does this.
 */
internal object ShowMessagesOfSenderFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_messageViewList"),
        // The header of the chat, and opens the search in it.
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(returnType = "V", parameters = listOf("Z", "Z"), location = MatchAfterWithin(1)),
        // Sets the sender.
        methodCall(
            returnType = "V",
            parameters = listOf($$"Lorg/drinkless/tdlib/TdApi$MessageSender;"),
            location = MatchAfterImmediately()
        ),
        // Only shows the messages that were found.
        methodCall(returnType = "V", parameters = listOf("Z"), location = MatchAfterImmediately()),
        // Searches for the text in the search field.
        methodCall(returnType = "Ljava/lang/String;", parameters = listOf(), location = MatchAfterImmediately()),
        methodCall(returnType = "V", parameters = listOf("Ljava/lang/String;"), location = MatchAfterWithin(2))
    )
)

internal object ShowMessagesOfExtensionFingerprint : Fingerprint(
    definingClass = MY_MESSAGES_EXTENSION_CLASS,
    name = "showMessagesOf"
)

/**
 * Shows the button at the bottom of a chat where the user cannot write. The parameters are what it does, the chat of
 * "Discuss", and if it's animated.
 */
internal object ShowBottomButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "J", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = "this"),
        resourceLiteral(ResourceType.ID, "btn_openLinkedChat"),
        resourceLiteral(ResourceType.ID, "btn_mute"),
        // Sets if it's visible, and if that is animated.
        methodCall(returnType = "V", parameters = listOf("Landroid/view/View;", "Z", "Z"))
    )
)
