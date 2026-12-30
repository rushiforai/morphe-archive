package app.template.patches.viaplay.player

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_VIAPLAY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE, what the player asks for on phones. */
private const val SENSOR_LANDSCAPE = 6

/** ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, what the player asks for on tablets. */
private const val UNSPECIFIED = -1

/**
 * On phones the video player is landscape only: VPPlayerActivity.onCreate asks for
 * sensorLandscape (tablets get unspecified), and the player's TVE cell fragment asks again in its
 * onCreate. The manifest sets no orientation for VPPlayerActivity and lets it handle orientation
 * and screen size changes itself, so rotating does not recreate it (onCreate finishes a recreated
 * player).
 *
 * The patch gives phones the tablet value in both places, so the player follows the phone's own
 * auto-rotate setting. The rest of the app keeps its own orientation.
 *
 * See COMPATIBILITY_VIAPLAY for the verified version.
 */
@Suppress("unused")
val allowFreeRotationPatch = bytecodePatch(
    name = "Allow free rotation",
    description = "Lets the video player turn to portrait too when auto-rotate is on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIAPLAY)

    execute {
        unlockLandscapeRequest(PlayerActivityCreateFingerprint.method)
        unlockLandscapeRequest(TveCellFragmentCreateFingerprint.method)
    }
}

/** Swaps the one `const/4 vX, 6` feeding a setRequestedOrientation call in [method] for -1. */
private fun unlockLandscapeRequest(method: MutableMethod) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")

    val landscape = insns.indices.filter { index ->
        val ref = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (insns[index].opcode != Opcode.INVOKE_VIRTUAL || ref?.name != "setRequestedOrientation" ||
            ref.parameterTypes.map(CharSequence::toString) != listOf("I")
        ) {
            return@filter false
        }
        val register = (insns[index] as FiveRegisterInstruction).registerD
        val load = insns.getOrNull(index - 1)
        load?.opcode == Opcode.CONST_4 && (load as OneRegisterInstruction).registerA == register &&
            (load as NarrowLiteralInstruction).narrowLiteral == SENSOR_LANDSCAPE
    }
    val request = landscape.singleOrNull() ?: throw PatchException(
        "${method.definingClass}->${method.name}: expected one setRequestedOrientation($SENSOR_LANDSCAPE), found ${landscape.size}",
    )
    val register = (insns[request] as FiveRegisterInstruction).registerD
    method.replaceInstruction(request - 1, "const/4 v$register, $UNSPECIFIED")
}
