package app.archivetune.patches.updates

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

@Suppress("unused")
val disableForcedUpdatesPatch = patch(
    name = "Disable forced updates",
    description = "ArchiveTune locks you on its update screen once you are two or more versions behind. A patched " +
        "app cannot install the official update over itself, so that screen is a dead end. This keeps the normal " +
        "update notice but never makes an update mandatory.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)

    execute {
        // AppUpdateRelease's constructor stores isMandatory with `iput-boolean vValue, vThis, isMandatory`.
        // Setting vValue to false just before that store means every release the app builds says "not mandatory";
        // isUpdateAvailable and everything else stay as they were, so the normal update notice still shows.
        //
        //   iput-boolean vX, p0, isMandatory  ->  const vX, 0x0  +  iput-boolean vX, p0, isMandatory
        AppUpdateReleaseConstructorFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.first()
            val register = match.instruction.registersUsed.firstOrNull()
                ?: throw PatchException("Could not read the isMandatory register in AppUpdateRelease's constructor")

            // const/4 addresses v0..v15, const/16 addresses v0..v255. Nothing in a constructor of this size goes
            // higher, but fail loudly rather than emit broken bytecode if it ever does.
            val const = when {
                register <= 15 -> "const/4"
                register <= 255 -> "const/16"
                else -> throw PatchException("isMandatory register v$register is out of range for a const instruction")
            }

            fingerprint.method.addInstructions(match.index, "$const v$register, 0x0")
        }
    }
}
