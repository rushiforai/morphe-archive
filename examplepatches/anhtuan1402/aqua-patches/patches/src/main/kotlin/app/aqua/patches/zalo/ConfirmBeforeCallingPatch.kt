package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object ChatHeaderActionDispatchFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("https://help.zalo.me/"),
        string("support_info.community_info"),
    ),
)

@Suppress("unused")
val confirmBeforeCallingPatch = patch(
    name = "Confirm before calling",
    description = "Show a confirmation dialog before placing a voice, video, or group call from a chat header " +
        "to prevent accidental calls, controlled via Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(ChatHeaderActionDispatchFingerprint.matchAll(1..1).size == 1)
        val dispatchMethod = ChatHeaderActionDispatchFingerprint.method

        // Bake the obfuscated dispatcher method name so CallConfirmation can re-invoke it on confirmation.
        val helperClass = mutableClassDefBy(CALL_CONFIRMATION)
        helperClass.methods.single { it.name == "dispatchMethodName" }.replaceInstructions(
            0,
            """
                const-string v0, "${dispatchMethod.name}"
                return-object v0
            """.trimIndent(),
        )

        dispatchMethod.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $CALL_CONFIRMATION->interceptChatHeaderClick(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proceed_action
                return-void
                :proceed_action
                nop
            """.trimIndent(),
        )

        attachAquaSettings("attachCallConfirmation")
    }
}
