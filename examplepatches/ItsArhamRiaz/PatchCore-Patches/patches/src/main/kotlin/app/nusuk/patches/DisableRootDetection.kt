package app.nusuk.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nusuk.patches.shared.Constants.COMPATIBILITY_NUSUK

object NusukDeviceRootCheckFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/rb1;",
    name = "b",
    returnType = "Z"
)

object NusukBlockActionFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/ia1;",
    name = "a",
    returnType = "V"
)

object NusukBlockActionCompanionFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/ia1;",
    name = "b",
    returnType = "V"
)

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

private const val RETURN_VOID = """
    return-void
"""

@Suppress("unused")
val disableRootDetection = patch(
    name = "Disable root detection",
    description = "Forces Nusuk's root/device check to report an unrooted device and neutralizes the AppProtectionGuard block actions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        NusukDeviceRootCheckFingerprint.method.addInstructions(0, RETURN_FALSE)
        NusukBlockActionFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukBlockActionCompanionFingerprint.method.addInstructions(0, RETURN_VOID)
    }
}
