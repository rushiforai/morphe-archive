package app.archivetune.patches.relogin

import app.archivetune.patches.microg.microGLoginPatch
import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly

private const val ACCOUNT_MEMORY = "Lapp/archivetune/microg/extension/AccountMemory;"

@Suppress("unused")
val autoReloginPatch = patch(
    name = "Automatic re-login",
    description = "When your saved session stops working and ArchiveTune asks you to log in again, signs in " +
        "again automatically with the microG account you used last time, without showing the account picker, " +
        "and keeps your brand account selected. Falls back to the picker if microG needs you.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    // The login hook that starts the re-login lives in the microG sign-in patch, along with the extension.
    dependsOn(microGLoginPatch)

    execute {
        // 1. Switch the extension's automatic re-login on.
        AutoReloginIsEnabledFingerprint.method.returnEarly(true)

        // 2. Keep the brand account across a re-login. A fresh login always resolves to the main account; the
        //    extension sees every identity the app normalizes, remembers the last one, and during a re-login
        //    swaps the main identity back to the brand account of the same Google account.
        //
        //    iget-object vX, p0, dataSyncId  ->  followed by  vX = AccountMemory.adjustDataSyncId(vX)
        //
        //    The range form works for any register number, and only the value just read is replaced, so no
        //    spare register is needed.
        PlaybackAuthStateNormalizedFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.first()
            val register = match.instruction.registersUsed.firstOrNull()
                ?: throw PatchException("Could not read the dataSyncId register in normalized()")

            fingerprint.method.addInstructions(
                match.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $ACCOUNT_MEMORY->adjustDataSyncId(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
    }
}
