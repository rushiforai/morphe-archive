package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

// Grok holds a failed Imagine placeholder (with its original request) so that Retry can re-send it.
private object HoldFailedPlaceholderFingerprint : Fingerprint(
    definingClass = GrokNames.PLACEHOLDER_HOLD,
    name = GrokNames.PLACEHOLDER_HOLD_METHOD,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        GrokNames.POST_ID,
        GrokNames.PLACEHOLDER_ID,
        "Lai/x/grok/image/api/error/ImagineGenerationException;",
        GrokNames.CONTINUATION,
    ),
)

// The Retry button's handler on the post view model: Z0(placeholder id).
private object RetryFailedPlaceholderFingerprint : Fingerprint(
    definingClass = GrokNames.POST_HANDLER,
    name = GrokNames.RETRY_FAILED_PLACEHOLDER_METHOD,
    returnType = "V",
    parameters = listOf(GrokNames.PLACEHOLDER_ID),
)

private object PostHandlerConstructorFingerprint : Fingerprint(
    definingClass = GrokNames.POST_HANDLER,
    name = "<init>",
    returnType = "V",
)

@Suppress("unused")
val autoRetryBusyPatch = bytecodePatch(
    name = "Auto retry busy generations",
    description = "When Imagine fails with \"too many media generations in progress\", queue the failed request and retry it automatically through the app's own Retry action, one at a time with growing delays (up to 6 tries, then the Retry button stays for manual use). A short toast shows the delay. Not tested on a device.",
    default = false,
) {
    compatibleWith(grokCompatibility)
    extendWith("extensions/extension.mpe")

    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // Fail at patch time if the retry handler that the extension calls by name was renamed.
        RetryFailedPlaceholderFingerprint.method

        PostHandlerConstructorFingerprint.method.apply {
            // After the Object super constructor `this` (v0) is initialized; v1 is assigned later by the
            // original code, so it is free here for the method name.
            val superIndex = indexOfReference(Opcode.INVOKE_DIRECT, "Ljava/lang/Object;-><init>()V")
            requireRegisters(superIndex, 0)
            addInstructions(
                superIndex + 1,
                """
                    const-string v1, "${GrokNames.RETRY_FAILED_PLACEHOLDER_METHOD}"
                    invoke-static {v0, v1}, Lio/github/xxlc/extension/grok/AutoRetry;->attach(Ljava/lang/Object;Ljava/lang/String;)V
                """,
            )
        }

        HoldFailedPlaceholderFingerprint.method.apply {
            // .locals 10, so p0 = v10 (hold controller), p1 = v11 (exception), p2 = v12 (placeholder id).
            requireRegisterCount(15)
            val recordIndex = indexOfReference(Opcode.NEW_INSTANCE, GrokNames.PLACEHOLDER_HOLD_RECORD)
            check(implementation!!.instructions[recordIndex - 1].opcode == Opcode.IF_EQZ) {
                "Held placeholder commit does not match original smali: $this"
            }
            requireRegisters(recordIndex, 1)
            // Right after the held-placeholder map update succeeds; registers p0..p3 are still live.
            addInstructions(
                recordIndex,
                "invoke-static {p2, p1}, Lio/github/xxlc/extension/grok/AutoRetry;->onHeld(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
    }
}
