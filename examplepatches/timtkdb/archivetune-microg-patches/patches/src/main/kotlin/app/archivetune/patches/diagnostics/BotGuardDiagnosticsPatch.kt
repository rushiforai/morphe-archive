package app.archivetune.patches.diagnostics

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Lapp/archivetune/microg/extension/BotGuardDiagnostics;"

@Suppress("unused")
val botGuardDiagnosticsPatch = patch(
    name = "Log playback token redirects",
    description = "Diagnostics only. For the \"BotGuard request was redirected more than 5 times\" error: writes each " +
        "response of ArchiveTune's playback token requests to the system log (tag ATMicroG), with its status, " +
        "where it redirects to (no query strings) and the names of cookies it sets (no values). Changes nothing " +
        "else. Read it with: adb logcat -s ATMicroG",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        BotGuardOutcomeFingerprint.method.let { method ->
            // Static with the response as its only parameter in 16.1.0; for an instance method it would be p1.
            val responseRegister = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
            if (method.parameterTypes.size != 1) {
                throw PatchException("outcomeOf has an unexpected signature; the patch needs updating.")
            }
            method.addInstructions(
                0,
                "invoke-static/range { $responseRegister .. $responseRegister }, " +
                    "$EXTENSION_CLASS->logResponse(Ljava/lang/Object;)V",
            )
        }
    }
}
