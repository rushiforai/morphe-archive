package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants

// Forces maxBitrate / maxBitrateKbps getters to return a high value so the
// player does not stay stuck on a low cellular or default cap. Based on the
// maxBitrate* fields in the 9.x DEX. Only concrete methods are touched.

private val MaxBitrateFingerprint = Fingerprint(
    name = "maxBitrate",
    returnType = "I",
    custom = { method, _ -> method.implementation != null },
)

private val MaxBitrateKbpsFingerprint = Fingerprint(
    name = "maxBitrateKbps",
    returnType = "I",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val removeBitrateCapPatch = bytecodePatch(
    default = false,
    name = "Remove bitrate cap",
    description = "Forces the player bitrate cap to a high value.",
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // ~50 Mbps
        val high = "const v0, 0x2faf080\nreturn v0"
        MaxBitrateFingerprint.methodOrNull?.addInstructions(0, high)
        MaxBitrateKbpsFingerprint.methodOrNull?.addInstructions(0, high)
    }
}
