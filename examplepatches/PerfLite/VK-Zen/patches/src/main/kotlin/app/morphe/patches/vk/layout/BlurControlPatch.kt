package app.morphe.patches.vk.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val BLUR_FILTER = "Lapp/morphe/extension/vk/layout/BlurFilter;"
private const val DESIGN_BLUR_SURFACE = "Lcom/vk/design/tiers/DesignBlurSurface;"

// Matches DesignTierConfig (xsna.dlr) which holds Set<DesignBlurSurface> and checks getEnabledBy()
internal object DesignTierBlurConfigFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(DESIGN_BLUR_SURFACE),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it is ReferenceInstruction &&
                it.reference.toString().contains("$DESIGN_BLUR_SURFACE->")
        } == true
    }
)

internal object VkBlurContentViewMinScaleFingerprint : Fingerprint(
    returnType = "F",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/vk/core/tool/view/vkblur/VkBlurContentView;" &&
            method.name == "getMinScaleFactor"
    }
)

@Suppress("unused")
val blurControlPatch = bytecodePatch(
    name = "Blur control (disable modal blur / downscale)",
    description = "Adds toggles in VK Zen settings to disable background blur under menus and sheets (BACKDROP/MODAL) while keeping top and bottom bar blur, and to enable 2x blur downscale for smoother 120 Hz scrolling.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)
    extendWith("extensions/vk.mpe")

    execute {
        var tierHooked = 0
        val tierClass = DesignTierBlurConfigFingerprint.classDefOrNull
        if (tierClass != null) {
            tierClass.methods.filter { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == DESIGN_BLUR_SURFACE &&
                    m.implementation != null
            }.forEach { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p1 }, $BLUR_FILTER->shouldBlockSurface(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :cond_allow_surface
                        const/4 v0, 0x0
                        return v0
                    """,
                    ExternalLabel("cond_allow_surface", m.getInstruction(0))
                )
                tierHooked++
                println("BlurControlPatch: hooked ${tierClass.type}->${m.name}(DesignBlurSurface)Z")
            }
        }

        val scaleHooked = VkBlurContentViewMinScaleFingerprint.methodOrNull?.apply {
            val impl = implementation ?: return@apply
            val returnIndex = impl.instructions.indexOfLast { it.opcode == Opcode.RETURN }
            if (returnIndex >= 0) {
                val returnInsn = impl.instructions.elementAt(returnIndex) as OneRegisterInstruction
                val reg = returnInsn.registerA
                addInstructions(
                    returnIndex,
                    """
                        invoke-static { v$reg }, $BLUR_FILTER->adjustScaleFactor(F)F
                        move-result v$reg
                    """
                )
            }
        } != null

        println("BlurControlPatch: tierHooked=$tierHooked, scaleHooked=$scaleHooked")
    }
}
