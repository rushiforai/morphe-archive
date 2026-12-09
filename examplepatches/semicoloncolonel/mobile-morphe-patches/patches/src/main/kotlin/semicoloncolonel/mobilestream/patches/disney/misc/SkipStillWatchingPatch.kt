package semicoloncolonel.mobilestream.patches.disney.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.disney.shared.Constants

// Disney+ pauses playback after a stretch with no touch and asks whether you
// are still watching. The player reads its inactivity settings from the
// remote config (inactivityEnabledVod, inactivityTimeoutSeconds, and the
// modalInactivity map with its isEnabled flag) and builds one
// InactivityConfigSettings(enabled, inactivityTimeoutSec, modalTimeoutSec)
// from them. The inactivity tracker and the prompt only run when enabled is
// true.
//
// The class is R8-renamed, so it is found by the string its toString()
// builds. R8 also reorders the constructor's parameters between releases
// (ZJJ in some builds, JJZ in 26.22.0), so the patch finds the one boolean
// parameter by type. It sets that enabled argument to false at the top of
// the constructor, so every settings object the app builds has the prompt
// turned off, whatever the remote config says.

internal object InactivityConfigSettingsToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("InactivityConfigSettings(enabled="),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops Disney+ from pausing to ask whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val settings = InactivityConfigSettingsToStringFingerprint.classDef.type
        val constructor = mutableClassDefBy(settings).methods.singleOrNull { method ->
            method.name == "<init>" &&
                method.parameterTypes.map { it.toString() }.sorted() == listOf("J", "J", "Z")
        } ?: throw PatchException("InactivityConfigSettings constructor not found in $settings")
        // A long takes two registers, so the boolean's register depends on
        // where it sits. p0 is this.
        val types = constructor.parameterTypes.map { it.toString() }
        val enabled = 1 + types.takeWhile { it != "Z" }.sumOf { if (it == "J") 2 else 1 }
        constructor.addInstruction(0, "const/4 p$enabled, 0x0")
    }
}
