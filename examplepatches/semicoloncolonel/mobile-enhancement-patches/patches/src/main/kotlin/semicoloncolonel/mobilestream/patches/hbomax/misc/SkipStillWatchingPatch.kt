package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants

// HBO Max pauses playback after a stretch with no touch and asks whether you
// are still watching. The player builds one InactivityTimeoutConfig(timeout,
// isEnabled) from the playbackTimeout feature flag, with isEnabled true when
// the timeout is above zero, and the inactivity tracker only runs when
// isEnabled is true.
//
// The class is R8-renamed (ygc in 22.1.0.340), so it is found by the string
// its toString() builds. The patch sets the isEnabled argument to false at
// the top of the constructor, so every config the app builds has the prompt
// turned off, whatever the flag says.

internal object InactivityTimeoutConfigToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("InactivityTimeoutConfig(isEnabled="),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops HBO Max from pausing to ask whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PHONE_COMPATIBILITY, Constants.STREAM_PHONE_COMPATIBILITY)

    execute {
        val config = InactivityTimeoutConfigToStringFingerprint.classDef.type
        val constructor = mutableClassDefBy(config).methods.singleOrNull { method ->
            method.name == "<init>" && method.parameterTypes.map { it.toString() } == listOf("J", "Z")
        } ?: throw PatchException("InactivityTimeoutConfig(JZ) constructor not found in $config")
        // p1 and p2 hold the timeout, p3 is the isEnabled flag.
        constructor.addInstruction(0, "const/4 p3, 0x0")
    }
}
