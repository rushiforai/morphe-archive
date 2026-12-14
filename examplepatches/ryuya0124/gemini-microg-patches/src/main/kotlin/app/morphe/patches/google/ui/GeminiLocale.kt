package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.TargetSpec
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Keep the native coroutine, local write, invalidation and restart. Don't change Assistant on other devices. */
internal fun useGeminiLocaleStore(methods: Collection<MutableMethod>, spec: TargetSpec) {
    val entry = methods.single { spec.matches(it) }
    val code = entry.instructions.toList()
    fun writer(key: String, anchor: String): Int {
        val writer = methods.single { spec.copy(methodName = spec.value(key)).matches(it) }
        check(writer.instructions.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor })
        return code.indices.single { (code[it] as? ReferenceInstruction)?.reference == writer }
    }
    val synced = writer("assistant", spec.anchorStrings.first())
    val local = writer("local", spec.anchorStrings.last())
    val resultIndex = code.indices.single { index ->
        val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        call != null && call.definingClass == spec.className && call.parameterTypes == listOf("Ljava/util/Locale;") &&
            call.returnType == "Z"
    } + 1
    val result = code[resultIndex] as OneRegisterInstruction
    val branch = code[resultIndex + 1]
    check(result.opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_EQZ &&
        (branch as OneRegisterInstruction).registerA == result.registerA && resultIndex + 2 < synced && synced < local)
    val target = code.subList(0, resultIndex + 1).sumOf { it.codeUnits } +
        (branch as OffsetInstruction).codeOffset
    check(target == code.subList(0, local - 1).sumOf { it.codeUnits } && code[local - 1].opcode == Opcode.IPUT)
    entry.replaceInstruction(resultIndex, "const/16 v${result.registerA}, 0x0")
}
