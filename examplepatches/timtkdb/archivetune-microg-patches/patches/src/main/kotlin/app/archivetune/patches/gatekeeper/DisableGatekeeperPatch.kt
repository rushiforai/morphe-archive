package app.archivetune.patches.gatekeeper

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE_ANY_VERSION
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableGatekeeperPatch = patch(
    name = "Disable gatekeeper",
    description = "ArchiveTune contains a \"gatekeeper\" that can cut off all of the app's internet access when its " +
        "server does not approve the app (for example a modified or outdated build). It is switched off in " +
        "current releases. This makes its network block do nothing, in case a future release switches it on. " +
        "Not tied to one app version: it applies as long as the gatekeeper's error text stays the same.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE_ANY_VERSION)

    execute {
        // The block is one check at the start of the interceptor: `if (connectionBlocked.get()) throw ...`.
        // Overwriting the result of get() with false right after it is read makes that check always pass, whatever
        // the app or its server set the flag to.
        //
        //   invoke-virtual AtomicBoolean->get()Z; move-result vX  ->  ... move-result vX; const vX, 0x0
        NetworkGatekeeperInterceptFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val moveResultIndex = fingerprint.instructionMatches.first().index + 1
            val moveResult = method.getInstruction<OneRegisterInstruction>(moveResultIndex)
            if (moveResult.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("The gatekeeper check was compiled differently; the patch needs updating.")
            }

            val register = moveResult.registerA
            val const = when {
                register <= 15 -> "const/4"
                register <= 255 -> "const/16"
                else -> throw PatchException("Gatekeeper register v$register is out of range for a const instruction")
            }
            method.addInstructions(moveResultIndex + 1, "$const v$register, 0x0")
        }
    }
}
