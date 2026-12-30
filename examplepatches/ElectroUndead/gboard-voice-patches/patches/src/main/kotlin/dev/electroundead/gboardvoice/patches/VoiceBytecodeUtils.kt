package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val SOFT_KEY_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
internal const val SOFT_KEY_DEF_CLASS =
    "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"

internal fun Instruction.isReference(descriptor: String): Boolean =
    (this as? ReferenceInstruction)?.reference?.toString() == descriptor

internal fun Instruction.isMethodReference(descriptor: String): Boolean =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == descriptor

internal fun Instruction.isOpcode(expected: String): Boolean =
    opcode.name.uppercase().replace('-', '_').replace('/', '_') == expected

internal fun MutableMethod.returnInstructionIndices(): List<Int> {
    val instructions = implementation?.instructions ?: return emptyList()
    return instructions.indices.filter { index ->
        instructions[index].isOpcode("RETURN") ||
            instructions[index].isOpcode("RETURN_OBJECT") ||
            instructions[index].isOpcode("RETURN_VOID") ||
            instructions[index].isOpcode("RETURN_WIDE")
    }
}

internal fun MutableMethod.applyVoidExitLifecycleDelegate(descriptor: String, registers: String) {
    val instructions = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { instructions[it].isOpcode("RETURN_VOID") }
    check(returns.isNotEmpty()) { "No RETURN_VOID in $definingClass->$name" }
    if (instructions.any { it.isMethodReference(descriptor) }) return
    val invoke = if (registers.contains("..")) "invoke-static/range {$registers}, $descriptor"
    else "invoke-static {$registers}, $descriptor"
    returns.asReversed().forEach { addInstructions(it, invoke) }
}

internal fun checkLocalRegisters(method: MutableMethod, prefix: String = "GboardVoice") {
    val impl = checkNotNull(method.implementation) {
        "$prefix: missing implementation in ${method.definingClass}->${method.name}"
    }
    val paramWords = 1 + method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    check(impl.registerCount - paramWords >= 1) {
        "$prefix: need at least 1 local register in ${method.definingClass}->${method.name}"
    }
}

internal fun BytecodePatchContext.findGoogleInputMethodServiceClass(): MutableClass =
    mutableClassDefByOrNull { classDef ->
        classDef.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
            classDef.methods.any { it.name == "onStartInputView" } &&
            classDef.methods.any { it.name == "onWindowHidden" }
    } ?: error("GboardVoice: GoogleInputMethodService class not found")

internal fun BytecodePatchContext.findClassByLogTag(tag: String, prefix: String = "GboardVoice"): MutableClass =
    findClassByLogTagOrNull(tag)
        ?: error("$prefix: class with log tag '$tag' not found")

internal fun BytecodePatchContext.findClassByLogTagOrNull(tag: String): MutableClass? =
    mutableClassDefByOrNull { classDef ->
        classDef.methods.any { method ->
            method.name == "<clinit>" &&
                method.implementation?.instructions?.any { it.isReference(tag) } == true
        }
    }

internal fun MutableClass.findMethodWithString(
    needle: String,
    parameterCount: Int,
    returnType: String,
    prefix: String = "GboardVoice",
): MutableMethod = findMethodWithStringOrNull(needle, parameterCount, returnType)
    ?: error("$prefix: method containing '$needle' not found in $type")

internal fun MutableClass.findMethodWithStringOrNull(
    needle: String,
    parameterCount: Int,
    returnType: String,
): MutableMethod? = methods.firstOrNull { method ->
    method.parameterTypes.size == parameterCount &&
        method.returnType == returnType &&
        method.implementation?.instructions?.any { it.isReference(needle) } == true
}

/**
 * Dynamically locates Gboard's Smart Dictation MicrophoneInputStream subclass of java.io.InputStream
 * backed by android.media.AudioRecord (avoids hardcoding obfuscated class names like Labnj;).
 */
internal fun BytecodePatchContext.findMicrophoneInputStreamClass(): MutableClass? =
    mutableClassDefByOrNull { classDef ->
        classDef.superclass == "Ljava/io/InputStream;" &&
            classDef.fields.any { it.type == "Landroid/media/AudioRecord;" } &&
            classDef.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "V" &&
                    m.implementation?.instructions?.any { insn ->
                        insn.isReference("couldn't start recording") ||
                            insn.isMethodReference("Landroid/media/AudioRecord;->startRecording()V")
                    } == true
            } &&
            classDef.methods.any { m ->
                m.name == "read" &&
                    m.parameterTypes == listOf("[B", "I", "I") &&
                    m.returnType == "I"
            }
    }

/**
 * Hooks SoftKeyView right after a non-null SoftKeyDef is bound (visibility, enabled state,
 * child views, and contentDescription already applied).
 *
 * Prefers SoftKeyView's internal no-arg accessibility-finalizer helper (invoked by both the
 * reuse path in bind(SoftKeyDef, long)Z and the fresh-inflate path) so SoftKeyView.bind itself
 * stays completely unmodified and 100% compatible with upstream GboardSamsung's strict
 * GboardSoftKeyFamilyComposer verification in Morphe Expert Mode. Falls back to hooking
 * SoftKeyView.bind(SoftKeyDef, long)Z directly only if the helper cannot be located.
 */
internal fun BytecodePatchContext.hookSoftKeyBindAfter(callbackDescriptor: String) {
    val softKeyView = mutableClassDefByOrNull(SOFT_KEY_VIEW_CLASS)
        ?: error("GboardVoice: SoftKeyView not found")
    val softKeyBind = softKeyView.methods.firstOrNull {
        it.parameterTypes == listOf(SOFT_KEY_DEF_CLASS, "J") &&
            it.returnType == "Z" &&
            it.implementation != null
    } ?: error("GboardVoice: SoftKeyView bind(SoftKeyDef, long)Z not found")

    val bindInstructions = softKeyBind.implementation!!.instructions
    val bindCalledHelpers = bindInstructions.mapNotNull { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        if (ref.definingClass == SOFT_KEY_VIEW_CLASS && ref.parameterTypes.isEmpty() && ref.returnType == "V") {
            ref.name
        } else {
            null
        }
    }.toSet()

    val postBindHelper = softKeyView.methods.firstOrNull { method ->
        method.name in bindCalledHelpers &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V" &&
            method.implementation?.instructions?.let { insns ->
                insns.any { it.isMethodReference("$SOFT_KEY_VIEW_CLASS->setContentDescription(Ljava/lang/CharSequence;)V") } &&
                    insns.any { it.isMethodReference("$SOFT_KEY_VIEW_CLASS->setImportantForAccessibility(I)V") }
            } == true
    }

    if (postBindHelper != null) {
        postBindHelper.applyVoidExitLifecycleDelegate(callbackDescriptor, "p0")
        return
    }

    if (bindInstructions.any { it.isMethodReference(callbackDescriptor) }) return
    val returns = softKeyBind.returnInstructionIndices().filter {
        bindInstructions[it].isOpcode("RETURN")
    }
    check(returns.isNotEmpty()) {
        "GboardVoice: no RETURN in ${softKeyBind.definingClass}->${softKeyBind.name}"
    }
    val afterCall = "invoke-static {p0}, $callbackDescriptor"
    returns.asReversed().forEach { returnIndex ->
        softKeyBind.addInstructions(returnIndex, afterCall)
    }
}