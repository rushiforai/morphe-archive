package semicoloncolonel.mobilestream.patches.mlb.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import semicoloncolonel.mobilestream.patches.mlb.shared.Constants

// MLB 26.22.0.41. The app plays through a stock Media3 player, with the class
// names shortened by R8. Media3's AdaptiveTrackSelection picks, from the
// renditions the server lists for a stream, the highest-bitrate one that fits
// the bitrate it allows for the measured bandwidth. On a connection slower than
// the top rendition that drops playback to a lower rendition than the server
// already offers. This patch lets it keep the top rendition.
//
// In determineIdealSelectedIndex the allowed bitrate is interpolated from the
// bandwidth estimate, then each rendition's bitrate is widened to a long and
// compared with it. Setting the allowed bitrate to Long.MAX_VALUE just before
// that comparison makes every rendition fit, so the highest is chosen.
// Renditions Media3 excluded after a load error are still skipped, and the
// renditions themselves come from the server, so DRM level, HDCP, blackout, and
// entitlement are untouched: this only stops the client lowering quality below
// what the server already delivers.

// Media3's AdaptiveTrackSelection constructor logs this warning; R8 keeps the
// string after renaming the class.
internal object AdaptiveTrackSelectionFingerprint : Fingerprint(
    strings = listOf("Adjusting minDurationToRetainAfterDiscardMs to be at least minDurationForQualityIncreaseMs"),
)

/**
 * In Media3's determineIdealSelectedIndex, each rendition's bitrate is widened
 * to a long and compared with the allowed bitrate. Sets the allowed bitrate to
 * Long.MAX_VALUE just before that comparison. Returns how many were changed.
 */
internal fun MutableMethod.unlimitAllowedBitrate(): Int {
    val instructions = implementation?.instructions?.toList() ?: return 0
    val compares = instructions.indices.filter { index ->
        index > 0 && instructions[index].opcode == Opcode.CMP_LONG &&
            instructions[index - 1].opcode == Opcode.INT_TO_LONG
    }
    compares.asReversed().forEach { index ->
        val allowed = (instructions[index] as ThreeRegisterInstruction).registerC
        addInstruction(index, "const-wide v$allowed, 0x7fffffffffffffffL")
    }
    return compares.size
}

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays the highest quality your device and plan allow, instead of lowering it to match " +
        "the measured connection speed. Turn it off if videos buffer.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val changed = AdaptiveTrackSelectionFingerprint.classDef.methods
            .filter { it.returnType == "I" && it.parameterTypes.firstOrNull()?.toString() == "J" }
            .sumOf { it.unlimitAllowedBitrate() }
        if (changed != 1) {
            throw PatchException("Force highest quality: expected one bitrate comparison, found $changed")
        }
    }
}
