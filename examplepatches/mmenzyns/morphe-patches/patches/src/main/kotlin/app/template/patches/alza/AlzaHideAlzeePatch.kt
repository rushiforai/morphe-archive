package app.template.patches.alza

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ALZA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val alzaHideAlzeePatch = bytecodePatch(
    name = "Alza Hide Alzee Assistant (CZ / SK)",
    description = "Adds a setting to hide the floating Alzee AI assistant bubble. Off by default; turn it on in Menu settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALZA)

    extendWith("extensions/extension.mpe")

    execute {
        val ext = AlzaHookManager.EXTENSION_CLASS
        val method = AlzeeButtonSettingsFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // 1. Visibility preference: getBoolean("button_visibility_key", true) -> filtered value
        val getBooleanIndex = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "getBoolean" && ref.definingClass == "Landroid/content/SharedPreferences;"
        }
        if (getBooleanIndex < 0) throw PatchException("Alzee: getBoolean call not found")
        val visibleMoveResult = getBooleanIndex + 1
        val visibleReg = method.getInstruction<OneRegisterInstruction>(visibleMoveResult).registerA

        // 2. Remote flag: isMagicButtonHideEnabled -> forced true when hiding, so the pref is honored
        val flagStringIndex = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "isMagicButtonHideEnabled"
        }
        val flagCallIndex = (flagStringIndex + 1 until instructions.size).first {
            instructions[it].opcode == Opcode.INVOKE_STATIC || instructions[it].opcode == Opcode.INVOKE_VIRTUAL
        }
        val flagMoveResult = flagCallIndex + 1
        if (instructions[flagMoveResult].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Alzee: flag move-result not found")
        }
        val flagReg = method.getInstruction<OneRegisterInstruction>(flagMoveResult).registerA
        // String register is free after the flag call; reuse it as scratch.
        val scratchReg = method.getInstruction<OneRegisterInstruction>(flagStringIndex).registerA

        // MutableStateFlow factory used by the visibility branch: oxp.a(Object)
        val stateFlowFactory = instructions.drop(visibleMoveResult).firstNotNullOf {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            if (it.opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/Object;" && ref.definingClass != "Ljava/lang/Boolean;"
            ) ref else null
        }
        val factory = "${stateFlowFactory.definingClass}->${stateFlowFactory.name}(Ljava/lang/Object;)${stateFlowFactory.returnType}"
        // Index of the factory call's move-result in the visibility branch (oxp.a(Boolean) -> StateFlow)
        val visibleFlowMoveResult = (visibleMoveResult until instructions.size).first {
            val ref = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == stateFlowFactory.definingClass && ref.name == stateFlowFactory.name
        } + 1
        val visibleFlowReg = method.getInstruction<OneRegisterInstruction>(visibleFlowMoveResult).registerA

        // Flag branch: replace the remote flag flow with our own StateFlow(isAlzeeHidden())
        // so the setting can flip it live.
        val patchFlag = {
            method.addInstructions(
                flagMoveResult + 1,
                """
                    invoke-static {}, $ext->isAlzeeHidden()Z
                    move-result v$scratchReg
                    invoke-static {v$scratchReg}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                    move-result-object v$flagReg
                    invoke-static {v$flagReg}, $factory
                    move-result-object v$flagReg
                    invoke-static {v$flagReg}, $ext->registerAlzeeHideFlagFlow(Ljava/lang/Object;)V
                """
            )
        }
        // Visibility branch: filter Alza's pref and remember the resulting StateFlow.
        val patchVisible = {
            method.addInstructions(
                visibleFlowMoveResult + 1,
                """
                    invoke-static {v$visibleFlowReg}, $ext->registerAlzeeVisibleFlow(Ljava/lang/Object;)V
                """
            )
            method.addInstructions(
                visibleMoveResult + 1,
                """
                    invoke-static {v$visibleReg}, $ext->filterAlzeeButtonVisible(Z)Z
                    move-result v$visibleReg
                """
            )
        }
        // Insert at the higher index first so the other index stays valid.
        if (flagMoveResult > visibleMoveResult) {
            patchFlag(); patchVisible()
        } else {
            patchVisible(); patchFlag()
        }

        with(AlzaHookManager) {
            injectApplicationInit(
                """
                    const/4 v0, 1
                    invoke-static {v0}, $ext->setHideAlzeePatchEnabled(Z)V
                """
            )
            injectGodFragmentInit(
                """
                    const/4 v0, 1
                    invoke-static {v0}, $ext->setHideAlzeePatchEnabled(Z)V
                """
            )
            ensureSettingsHooked()
        }
    }
}
