package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UNRECOGNIZED_CERTS_PREFIX = "APK is signed by unrecognized certificates: "
private val SIGNATURE_CHECK_PARAMETERS = listOf("Landroid/content/Context;", "Ljava/lang/String;")

internal val voiceSignatureBypassPatch = bytecodePatch(
    description = "Bypass Gboard's internal APK certificate whitelist check.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    execute {
        val callerClass = mutableClassDefByOrNull { c ->
            c.methods.any { m -> m.implementation?.instructions?.any { it.isReference(UNRECOGNIZED_CERTS_PREFIX) } == true }
        } ?: return@execute
        val callerMethod = callerClass.methods.firstOrNull { m ->
            m.implementation?.instructions?.any { it.isReference(UNRECOGNIZED_CERTS_PREFIX) } == true
        } ?: return@execute
        val insns = callerMethod.implementation?.instructions.orEmpty()
        val msgIdx = insns.indexOfFirst { it.isReference(UNRECOGNIZED_CERTS_PREFIX) }
        val sigRef = (msgIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@firstNotNullOfOrNull null
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.parameterTypes == SIGNATURE_CHECK_PARAMETERS && it.returnType == "Z"
            }
        } ?: error("GboardVoice: signature whitelist method not found")
        val sigClass = mutableClassDefByOrNull(sigRef.definingClass) ?: error("GboardVoice: signature class not found")
        val sigMethod = sigClass.methods.firstOrNull {
            it.name == sigRef.name && it.parameterTypes == sigRef.parameterTypes && it.returnType == sigRef.returnType
        } ?: error("GboardVoice: signature method not found")
        sigMethod.forceReturnTrue()
    }
}

internal fun MutableMethod.forceReturnTrue() {
    val insns = implementation?.instructions ?: error("No implementation in $definingClass->$name")
    val returnIndices = insns.indices.filter { insns[it].isOpcode("RETURN") }
    check(returnIndices.isNotEmpty()) { "No RETURN in $definingClass->$name" }
    returnIndices.asReversed().forEach { returnIndex ->
        val reg = (insns[returnIndex] as OneRegisterInstruction).registerA
        val prev = insns.getOrNull(returnIndex - 1)
        if (prev?.isOpcode("CONST_4") == true &&
            (prev as? OneRegisterInstruction)?.registerA == reg &&
            (prev as? NarrowLiteralInstruction)?.narrowLiteral == 1) return@forEach
        replaceInstruction(returnIndex, "const/4 v$reg, 0x1")
        addInstruction(returnIndex + 1, "return v$reg")
    }
}