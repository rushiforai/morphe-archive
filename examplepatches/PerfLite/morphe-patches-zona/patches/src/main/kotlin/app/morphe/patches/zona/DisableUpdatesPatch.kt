package app.morphe.patches.zona

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch

private object UpdateCheckFingerprint : Fingerprint(
    strings = listOf("Update is found ", "No update found"),
    returnType = "Ljava/lang/Object;",
)

private object UpdateDownloadFingerprint : Fingerprint(
    strings = listOf("downloadUpdate: download is already in progress, duplicate request ignored"),
    returnType = "V",
)

private object UpdateInstallFingerprint : Fingerprint(
    strings = listOf("tryInstallIfGoodTimeAndUpdateIsReady, currentState:"),
    returnType = "Z",
)

@Suppress("unused")
val disableUpdatesPatch = bytecodePatch(
    name = "Disable updates",
    description = "Disables in-app auto-update checks, APK downloads, and update install prompts.",
    default = true,
) {
    compatibleWith(ZONA_COMPATIBILITY)

    execute {
        UpdateCheckFingerprint.matchOrNull()?.method?.apply {
            replaceInstruction(0, "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
            addInstruction(1, "return-object v0")
        }

        UpdateDownloadFingerprint.matchOrNull()?.method?.apply {
            replaceInstruction(0, "return-void")
        }

        UpdateInstallFingerprint.matchOrNull()?.method?.apply {
            replaceInstruction(0, "const/4 v0, 0x0")
            addInstruction(1, "return v0")
        }
    }
}
