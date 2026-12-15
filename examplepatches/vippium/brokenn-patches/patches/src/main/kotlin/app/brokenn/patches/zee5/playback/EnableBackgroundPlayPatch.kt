package app.brokenn.patches.zee5.playback

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.returnTrue
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PIP_HELPER = "Lcom/zee5/player/utils/NativePictureInPictureHelper;"

// Each fingerprint uses definingClass + name + parameters for version robustness.
private val videoPipEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/zee5/player/controls/ControlsState;",
    name = "isVideoPipEnabled",
    parameters = listOf(),
    returnType = "Z",
)

private val canShowNativePipFingerprint = Fingerprint(
    definingClass = "Lcom/zee5/player/controls/PictureInPictureState;",
    name = "getCanShowNativePip",
    parameters = listOf(),
    returnType = "Z",
)

private val enterPipFingerprint = Fingerprint(
    definingClass = PIP_HELPER,
    name = "enterPictureInPictureMode",
    parameters = listOf(),
    returnType = "V",
)

private fun Fingerprint.allowAutoEnterPip() = runCatching {
    val instructions = method.implementation?.instructions?.toList() ?: return@runCatching
    instructions.indices.reversed().forEach { index ->
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEach
        if (ref.definingClass != "Ljava/lang/Boolean;" || ref.name != "booleanValue") return@forEach
        val moveResult = instructions.getOrNull(index + 1) ?: return@forEach
        if (moveResult.opcode != Opcode.MOVE_RESULT) return@forEach
        method.addInstructions(index + 2, listOf(BuilderInstruction11n(Opcode.CONST_4, 0, 1)))
    }
}

@Suppress("unused")
val enableBackgroundPlayPatch = bytecodePatch(
    name = "Enable Background Play",
    description = "Keeps video playing in a picture-in-picture window when you leave the app.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)
    execute {
        videoPipEnabledFingerprint.returnTrue()
        canShowNativePipFingerprint.returnTrue()
        enterPipFingerprint.allowAutoEnterPip()
    }
}
