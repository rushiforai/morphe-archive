package dev.jason.gboardpatches.patches.gboard.features.advancedvoice

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*

internal const val ADVANCED_VOICE_RESULT_TOKEN = "__RESULT__"

internal fun MutableMethod.applyAdvancedVoiceFingerprintGuard(
    descriptor: String, runtimeDescriptor: String, stockFingerprint: String, patchedFingerprint: String, inject: () -> Unit,
) {
    applyVerified(
        VerifiedTransformationPlan(
            targetName = descriptor,
            classify = { method ->
                val count = method.implementation!!.instructions.count { it.isMethodReference(runtimeDescriptor) }
                val actual = method.gboardStructuralFingerprint()
                if (count == 0) {
                    check(actual == stockFingerprint) { "Stock body drift in $descriptor: $actual" }
                    VerifiedTransformationState.STOCK
                } else {
                    check(actual == patchedFingerprint) { "Patched body drift in $descriptor: $actual" }
                    VerifiedTransformationState.PATCHED
                }
            },
            mutate = { method -> inject(); method },
        ),
    )
}

internal fun MutableMethod.injectAdvancedVoiceResultDelegate(descriptor: String, template: String) {
    injectAdvancedVoiceAtReturns(descriptor) { idx, insns ->
        val reg = (insns[idx] as? OneRegisterInstruction)?.registerA ?: error("Advanced Voice result return has no register")
        template.replace(ADVANCED_VOICE_RESULT_TOKEN, reg.toString())
    }
}

internal fun MutableMethod.injectAdvancedVoiceBeforeReturns(descriptor: String, delegate: String) =
    injectAdvancedVoiceAtReturns(descriptor) { _, _ -> delegate }

private fun MutableMethod.injectAdvancedVoiceAtReturns(
    descriptor: String,
    smaliForReturn: (Int, List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) -> String,
) {
    val insns = implementation?.instructions ?: error("Advanced Voice target has no implementation")
    val returns = returnInstructionIndices()
    check(returns.isNotEmpty()) { "Advanced Voice target has no return instructions" }
    val existing = insns.count { it.isMethodReference(descriptor) }
    check(existing == 0 || existing == returns.size) { "Partial or duplicate Advanced Voice delegates for $descriptor" }
    if (existing == 0) returns.asReversed().forEach { addInstructions(it, smaliForReturn(it, implementation!!.instructions)) }
}
