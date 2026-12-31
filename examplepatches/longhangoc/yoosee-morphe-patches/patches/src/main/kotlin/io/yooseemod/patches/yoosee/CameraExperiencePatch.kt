package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val cameraExperiencePatch = patch(
    name = "Yoosee Camera & Player Enhancements",
    description = "Removes the Yoosee logo watermark from camera snapshots/recordings, controls hardware video decoding (Live & SD playback), keeps the screen awake while viewing cameras, and removes FLAG_SECURE screenshot restrictions. Controlled from in-app Mod Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        // Return an empty FFmpeg watermark filter string when watermark removal is enabled.
        WaterMarkConfigBuildFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isRemoveWatermark()Z
                move-result v0
                if-eqz v0, :skip_morphe_watermark
                const-string v0, ""
                return-object v0
                :skip_morphe_watermark
                nop
            """
        )

        // Override the real hardware video decode bitmask read by LivePlayer & SDPlaybackPlayer.
        val hwDecodeMethod = DebugApiImplGetEncodeDecodeOptionFingerprint.method
        val hwInstructions = hwDecodeMethod.implementation!!.instructions
        val returnTargets = hwInstructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .reversed()
        if (returnTargets.isEmpty()) {
            error("Could not find return in DebugApiImpl.getEncodeDecodeOption()")
        }
        returnTargets.forEach { (returnIndex, insn) ->
            val retReg = (insn as OneRegisterInstruction).registerA
            val invokeLine = if (retReg > 15) {
                "invoke-static/range { v$retReg .. v$retReg }, $EXTENSION_CLASS->applyHwDecodeOption(I)I"
            } else {
                "invoke-static { v$retReg }, $EXTENSION_CLASS->applyHwDecodeOption(I)I"
            }
            hwDecodeMethod.addInstructions(
                returnIndex,
                """
                    $invokeLine
                    move-result v$retReg
                """
            )
        }
    }
}
