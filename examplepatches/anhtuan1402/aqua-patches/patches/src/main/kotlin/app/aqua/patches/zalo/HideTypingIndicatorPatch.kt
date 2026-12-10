package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object SendTypingUseCaseFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        string("MessageRepository"),
        string("SendTypingUseCase"),
    ),
)

@Suppress("unused")
val hideTypingIndicatorPatch = patch(
    name = "Hide typing indicator",
    description = "Prevent Zalo from sending \"Typing...\" status to others while you compose messages, " +
        "controlled via Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(SendTypingUseCaseFingerprint.matchAll(1..1).size == 1)
        val method = SendTypingUseCaseFingerprint.method
        method.addInstructions(
            0,
            """
                invoke-static {}, $CHAT_OPTIONS->isTypingIndicatorHidden()Z
                move-result v0
                if-eqz v0, :allow_typing
                return-void
                :allow_typing
                nop
            """.trimIndent(),
        )

        attachAquaSettings("attachTypingIndicator")
    }
}
