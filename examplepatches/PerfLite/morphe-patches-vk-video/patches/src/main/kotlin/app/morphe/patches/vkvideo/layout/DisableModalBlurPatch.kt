package app.morphe.patches.vkvideo.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val BLUR_HELPER = "Lapp/morphe/extension/vkvideo/layout/BlurHelper;"
private const val DESIGN_BLUR_SURFACE = "Lcom/vk/design/tiers/DesignBlurSurface;"

// Matches DesignTierConfig which holds Set<DesignBlurSurface> and checks getEnabledBy().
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

@Suppress("unused")
val disableModalBlurPatch = bytecodePatch(
    name = "Disable modal blur",
    description = "Disables heavy background blur under menus and sheets (BACKDROP/MODAL) while keeping blur on top and bottom bars.",
    default = false
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    extendWith("extensions/vkvideo.mpe")

    execute {
        var hooked = 0
        val tierClass = DesignTierBlurConfigFingerprint.classDefOrNull
            ?: throw IllegalStateException("DisableModalBlurPatch: DesignTierConfig class not found")

        tierClass.methods.filter { method ->
            method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == DESIGN_BLUR_SURFACE &&
                method.implementation != null
        }.forEach { method ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $BLUR_HELPER->shouldBlockSurface(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_allow_surface
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("cond_allow_surface", method.getInstruction(0))
            )
            hooked++
            println("DisableModalBlurPatch: hooked ${tierClass.type}->${method.name}(DesignBlurSurface)Z")
        }

        if (hooked == 0) {
            throw IllegalStateException("DisableModalBlurPatch: no DesignBlurSurface check methods found in ${tierClass.type}")
        }
    }
}
