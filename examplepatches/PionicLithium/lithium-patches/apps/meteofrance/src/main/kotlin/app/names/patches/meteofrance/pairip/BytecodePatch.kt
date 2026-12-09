package app.names.patches.meteofrance.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

internal object SignatureCheckVerifyIntegrityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object StartupLauncherLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
)

internal object VMRunnerInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)

internal val BytecodePatch = patch(
    name = "PairIP Bytecode",
    description = "Bypasses the PairIP signature check, redirects the startup " +
        "launcher to a no-op hook, and neutralises the VM runner.",
    default = false,
) {
    execute {
        SignatureCheckVerifyIntegrityFingerprint.method.addInstructions(
            0,
            "return-void",
        )

        StartupLauncherLaunchFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/morphe/extension/meteofrance/PairipHook;->start()V
                return-void
            """.trimIndent(),
        )

        VMRunnerInvokeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )
    }
}
