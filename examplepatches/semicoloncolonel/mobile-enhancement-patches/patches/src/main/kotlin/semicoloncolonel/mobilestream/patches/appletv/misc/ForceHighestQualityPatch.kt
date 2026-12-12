package semicoloncolonel.mobilestream.patches.appletv.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.appletv.shared.Constants

// Apple TV phone app 3.0.0. The player is Media3, renamed by R8. Two
// client-side limits keep playback below the best rendition the server already
// sends, and this patch lifts both. Neither touches entitlement, DRM level,
// HDCP, or the server's own rendition list.
//
// 1. Data saver. The DefaultTrackSelector subclass filters each video format
//    through a per-format predicate. That predicate first runs the real
//    device and entitlement gates (decoder and Widevine capability, then the
//    server and plan check), and only then applies a resolution ceiling when
//    the data saver setting is on: 768x432 on cellular, 1024x576 on Wi-Fi.
//    Cellular data saver defaults on, so a phone caps at 432p out of the box.
//    The predicate is the only caller of isCellularDataSaverEnabled and
//    isWifiDataSaverEnabled in the app, so forcing both to report "off" there
//    drops the resolution ceiling for video track selection and nothing else.
//    The capability and entitlement gates run first and are left untouched.
//
// 2. Bandwidth. Media3's AdaptiveTrackSelection.determineIdealSelectedIndex
//    walks the renditions, newest first, and returns the first whose bitrate
//    fits an allowed bitrate derived from the measured bandwidth. Each check
//    widens the rendition bitrate to a long and compares it with that allowed
//    bitrate. Setting the allowed bitrate to Long.MAX_VALUE just before each
//    comparison makes every rendition fit, so the highest is chosen regardless
//    of the measured speed. Renditions the server did not send are still never
//    options.

// AdaptiveTrackSelection's constructor logs this warning; R8 keeps the string.
internal object AdaptiveTrackSelectionFingerprint : Fingerprint(
    strings = listOf("Adjusting minDurationToRetainAfterDiscardMs to be at least minDurationForQualityIncreaseMs"),
)

// The video format predicate: the only method that reads the data saver flags.
internal object DataSaverFilterFingerprint : Fingerprint(
    name = "apply",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isCellularDataSaverEnabled"
        } == true
    },
)

/**
 * In determineIdealSelectedIndex, each rendition's bitrate is widened to a long
 * and compared with the allowed bitrate. Sets the allowed bitrate to
 * Long.MAX_VALUE just before each comparison. Returns how many were changed.
 */
private fun MutableMethod.unlimitAllowedBitrate(): Int {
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

/** Forces the boolean result of each call [matches] accepts to false. Returns how many. */
private fun MutableMethod.falsifyResults(matches: (MethodReference) -> Boolean): Int {
    val instructions = implementation?.instructions?.toList() ?: return 0
    val results = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && matches(reference) &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT
    }
    results.asReversed().forEach { index ->
        val register = (instructions[index + 1] as OneRegisterInstruction).registerA
        addInstruction(index + 2, "const/16 v$register, 0x0")
    }
    return results.size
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

    val highestBitrate by booleanOption(
        key = "highestBitrate",
        default = true,
        title = "Highest bitrate",
        description = "Keeps each title at its highest bitrate, whatever the measured connection speed.",
    )
    val ignoreDataSaver by booleanOption(
        key = "ignoreDataSaver",
        default = true,
        title = "Ignore data saver",
        description = "Plays full quality even when the data saver setting is on, instead of limiting " +
            "cellular streaming to 432p and Wi-Fi streaming to 576p.",
    )

    execute {
        if (highestBitrate == true) {
            val changed = AdaptiveTrackSelectionFingerprint.classDef.methods
                .filter { it.returnType == "I" && it.parameterTypes.firstOrNull()?.toString() == "J" }
                .sumOf { it.unlimitAllowedBitrate() }
            if (changed == 0) {
                throw PatchException("Force highest quality: no bitrate comparison found")
            }
        }

        if (ignoreDataSaver == true) {
            val changed = DataSaverFilterFingerprint.method.falsifyResults {
                it.name == "isCellularDataSaverEnabled" || it.name == "isWifiDataSaverEnabled"
            }
            if (changed != 2) {
                throw PatchException("Force highest quality: expected two data saver checks, found $changed")
            }
        }
    }
}
