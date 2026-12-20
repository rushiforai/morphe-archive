package dev.jason.gboardpatches.patches.gboard.features.manualincognito

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardManualIncognitoPolicyPatch = bytecodePatch(description = "在 18.5.4 clipboard 與 voice incognito gate 加入 scoped value delegate。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        findMutableMethodOrThrow(GboardManualIncognitoTargets.clipboardListener)
            .applyManualIncognitoAfterBooleanCall("Lpjs;", "f", RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_APPLY_CLIPBOARD_POLICY)
        findMutableMethodOrThrow(GboardManualIncognitoTargets.voiceEligibility)
            .applyManualIncognitoBooleanParameterDelegate(RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_APPLY_VOICE_POLICY, "p2")
        findMutableMethodOrThrow(GboardManualIncognitoTargets.dictationEligibility)
            .applyManualIncognitoAfterBooleanFieldRead("Leta;->v:Z", RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_APPLY_DICTATION_FLAG)
    }
}

internal fun MutableMethod.applyManualIncognitoAfterBooleanCall(owner: String, name: String, call: RuntimeCallId) {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate manual incognito clipboard delegates" }; return }
    val invokeIndex = insns.indices.singleOrNull {
        ((insns[it] as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
            r.definingClass == owner && r.name == name && r.parameterTypes.isEmpty() && r.returnType == "Z"
        } == true
    } ?: error("Could not find exact $owner->$name()Z call in $definingClass->${this.name}")
    val moveIndex = invokeIndex + 1
    val reg = (insns.getOrNull(moveIndex) as? OneRegisterInstruction)?.registerA ?: error("Expected result register after $owner->$name()Z")
    check(insns[moveIndex].isRegisterOperation("MOVE_RESULT", reg)) { "Expected MOVE_RESULT after $owner->$name()Z in $definingClass->${this.name}" }
    addInstructions(moveIndex + 1, "${RuntimeCallEmitter.invoke(call, "v$reg")}\nmove-result v$reg")
}

internal fun MutableMethod.applyManualIncognitoBooleanParameterDelegate(call: RuntimeCallId, parameterRegister: String) {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val ref = RuntimeAbiCatalog.abi(call).reference; val existing = insns.count { it.isMethodReference(ref) }
    if (existing > 0) { check(existing == 1 && insns[0].isMethodReference(ref)) { "Malformed manual incognito parameter delegate in $definingClass->$name" }; return }
    addInstructions(0, "${RuntimeCallEmitter.invoke(call, parameterRegister)}\nmove-result $parameterRegister")
}

internal fun MutableMethod.applyManualIncognitoAfterBooleanFieldRead(fieldReference: String, call: RuntimeCallId) {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate manual incognito dictation delegates" }; return }
    val fieldIndex = insns.indices.singleOrNull {
        ((insns[it] as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == fieldReference && insns[it].isOpcode("IGET_BOOLEAN")
    } ?: error("Could not find exact $fieldReference read in $definingClass->$name")
    val reg = (insns[fieldIndex] as OneRegisterInstruction).registerA
    addInstructions(fieldIndex + 1, "${RuntimeCallEmitter.invoke(call, "v$reg")}\nmove-result v$reg")
}
