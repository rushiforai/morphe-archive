package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object DirectInboxStateCtorFingerprint : Fingerprint(
    definingClass = "Lvf4;",
    name = "<init>",
    parameters = listOf("Ljava/util/List;", "Z", "Z", "Lrw3;", "Z"),
    returnType = "V"
)

private const val CHAT_PREVIEW =
    "Lme/toidicakhia/extension/locket/chat/LocketChatPreview;"

@Suppress("unused")
val locketChatPreviewPatch = bytecodePatch(
    name = "Chat long-press preview",
    description = "Hold on a conversation in the Chat list to preview messages in a popup without opening the chat or marking it as seen.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch, me.toidicakhia.patches.locket.friends.locketFriendInfoPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val ctor = DirectInboxStateCtorFingerprint.matchSingle().method
        val ctorRet = ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        ctor.addInstruction(
            ctorRet,
            "invoke-static {p1}, $CHAT_PREVIEW->onInboxConversations(Ljava/lang/Object;)V"
        )

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val onCreateRet = onCreate.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            onCreateRet,
            "invoke-static/range {p0 .. p0}, $CHAT_PREVIEW->install(Landroid/app/Activity;)V"
        )
    }
}
