package app.template.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val INIT_SEGMENTER_SIG =
    "Lvjk;->initSegmenter(JJLjava/lang/String;Ljava/lang/String;ZZZZZ)Z"

@Suppress("unused")
val pixelCameraPortraitFixPatch = patch(
    name = "Fix Portrait Mode crash",
    description = "Disables EdgeTPU for the Portrait Mode segmenter and falls back to GPU/CPU so Portrait photos do not crash on non-system-signed installs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        val method = PortraitSegmenterInitFingerprint.method
        val insns = method.implementation!!.instructions
        val initIdx = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_INTERFACE_RANGE &&
                (it as ReferenceInstruction).reference.toString() == INIT_SEGMENTER_SIG
        }
        require(initIdx >= 0) { "Could not locate initSegmenter call in PortraitSegmenterInitFingerprint" }

        // Insert fallback after move-result v0 (initIdx + 2) first so initIdx remains valid.
        method.addInstructions(
            initIdx + 2,
            """
                if-nez v0, :seg_init_ok
                invoke-interface {v7}, Lvjk;->release()V
                invoke-virtual {v4}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;
                invoke-virtual {v4, v6}, Ljava/nio/ByteBuffer;->put([B)Ljava/nio/ByteBuffer;
                const/4 v14, 0x0
                const/16 v17, 0x0
                const/16 v18, 0x0
                invoke-interface/range {v7 .. v18}, $INIT_SEGMENTER_SIG
                move-result v0
                :seg_init_ok
            """
        )

        // Force useEdgeTpu (v18) = false on the primary initSegmenter call.
        method.addInstructions(
            initIdx,
            """
                const/16 v18, 0x0
            """
        )
    }
}
