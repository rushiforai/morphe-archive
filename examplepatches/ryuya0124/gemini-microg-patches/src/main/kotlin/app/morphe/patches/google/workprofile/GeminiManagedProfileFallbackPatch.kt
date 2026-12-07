package app.morphe.patches.google.workprofile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.common.automaticCloneSetupPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

val geminiManagedProfileFallbackPatch = bytecodePatch(
    name = "Resolve Gemini managed-profile error 900009",
    description = "Lets the Google app clone use the Gemini path for personal profiles when Gemini refuses the work profile.",
    default = true
) {
    dependsOn(automaticCloneSetupPatch)
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_MANAGED_PROFILE_GATE))
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_MANAGED_PROFILE_GATE, packageMetadata)
        val method = mutableClassDefBy(classDefBy(requireNotNull(spec.className))).methods.single { spec.matches(it) }
        val instructions = method.instructions.toList()
        check(instructions.count {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == spec.anchorStrings.single()
        } == 1)
        val result = instructions.indices.single { instructions[it].opcode == Opcode.RETURN }
        check(instructions.any {
            (it as? ReferenceInstruction)?.reference.toString() == "Ljava/lang/Boolean;->booleanValue()Z"
        })
        val register = (instructions[result] as OneRegisterInstruction).registerA
        val literal = if (register <= 15) "const/4" else "const/16"
        method.replaceInstruction(result, "$literal v$register, 0x0")
        method.addInstructions(result + 1, "return v$register")
        VersionHookRegistry.logHook(HookId.GEMINI_MANAGED_PROFILE_GATE, "profile", "Gemini managed-profile gate updated")
    }
}
