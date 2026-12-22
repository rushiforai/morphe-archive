package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val PRIVACY = "Lapp/tweakbox/extension/reddit/ChatPrivacy;"

private object SendTypingFingerprint : Fingerprint(
    definingClass = "Lorg/matrix/android/sdk/internal/session/room/typing/DefaultSendTypingTask\$execute\$2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = "Lkotlin/Unit;", opcode = Opcode.SGET_OBJECT),
    ),
)

internal fun installChatPrivacy() {
    val typing = SendTypingFingerprint.match()
    val typingUnit = typing.instructionMatches.single().fieldReference
    typing.method.addInstructions(
        0,
        """
            invoke-static {}, $PRIVACY->blockTyping()Z
            move-result v0
            if-eqz v0, :tweakbox_allow_typing
            sget-object v0, $typingUnit
            return-object v0
            :tweakbox_allow_typing
            nop
        """,
    )
}
