package app.template.patches.alza

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ALZA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val alzaUiTweaksPatch = bytecodePatch(
    name = "Alza Startup & Animation Tweaks (CZ / SK)",
    description = "Adds settings to skip the seasonal (Christmas) splash screen and to speed up in-app animations such as opening products. Both are off by default; configure in Menu settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALZA)

    extendWith("extensions/extension.mpe")

    execute {
        val ext = AlzaHookManager.EXTENSION_CLASS

        // 1. Christmas splash: filter the remote "isChristmasModeEnabled" result.
        // Optional: if Alza drops the seasonal splash, the setting is simply hidden.
        var splashHooked = false
        try {
            val method = ChristmasSplashFingerprint.method
            val instructions = method.implementation!!.instructions.toList()
            val stringIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "isChristmasModeEnabled"
            }
            val moveIndex = (stringIndex + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.MOVE_RESULT
            }
            val reg = method.getInstruction<OneRegisterInstruction>(moveIndex).registerA
            method.addInstructions(
                moveIndex + 1,
                """
                    invoke-static {v$reg}, $ext->filterChristmasSplash(Z)Z
                    move-result v$reg
                """
            )
            splashHooked = true
        } catch (ignored: Throwable) {}

        // 2. Animation speed: scale Compose MotionDurationScale.scaleFactor
        val scaleMethod = MotionDurationScaleFingerprint.method
        val returns = scaleMethod.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index }
            .reversed()
        if (returns.isEmpty()) throw PatchException("MotionDurationScale: no float return found")
        returns.forEach { index ->
            val reg = scaleMethod.getInstruction<OneRegisterInstruction>(index).registerA
            scaleMethod.addInstructions(
                index,
                """
                    invoke-static {v$reg}, $ext->scaleAnimationDuration(F)F
                    move-result v$reg
                """
            )
        }

        with(AlzaHookManager) {
            injectApplicationInit(
                """
                    const/4 v0, 1
                    invoke-static {v0}, $ext->setUiTweaksPatchEnabled(Z)V
                    const/4 v0, ${if (splashHooked) 1 else 0}
                    invoke-static {v0}, $ext->setChristmasSplashHookAvailable(Z)V
                """
            )
            ensureSettingsHooked()
        }
    }
}
