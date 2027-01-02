package app.morphe.patches.vkvideo.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BLUR_HELPER = "Lapp/morphe/extension/vkvideo/layout/BlurHelper;"

internal object VkBlurContentViewMinScaleFingerprint : Fingerprint(
    returnType = "F",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/vk/core/tool/view/vkblur/VkBlurContentView;" &&
            method.name == "getMinScaleFactor"
    }
)

@Suppress("unused")
val blurDownscalePatch = bytecodePatch(
    name = "Blur downscale (2x)",
    description = "Raises VK blur downscale divisor to at least 2x for lower GPU load and smoother 120 Hz scrolling.",
    default = false
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    extendWith("extensions/vkvideo.mpe")

    execute {
        val method = VkBlurContentViewMinScaleFingerprint.methodOrNull
            ?: throw IllegalStateException("BlurDownscalePatch: VkBlurContentView.getMinScaleFactor() not found")
        val impl = method.implementation
            ?: throw IllegalStateException("BlurDownscalePatch: getMinScaleFactor() has no implementation")

        val returnIndex = impl.instructions.indexOfLast { it.opcode == Opcode.RETURN }
        if (returnIndex < 0) {
            throw IllegalStateException("BlurDownscalePatch: RETURN instruction not found in getMinScaleFactor()")
        }

        val returnInsn = impl.instructions.elementAt(returnIndex) as OneRegisterInstruction
        val reg = returnInsn.registerA
        method.addInstructions(
            returnIndex,
            """
                invoke-static { v$reg }, $BLUR_HELPER->adjustScaleFactor(F)F
                move-result v$reg
            """
        )

        println("BlurDownscalePatch: hooked VkBlurContentView.getMinScaleFactor()F (reg=v$reg)")
    }
}
