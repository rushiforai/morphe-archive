package app.godusopp.patches.websankul.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val FLAG_SECURE = 0x2000

internal fun isAppxAppClass(type: String): Boolean =
    type.startsWith("Lcom/appx/") || type.startsWith("Lco/nick/")

internal fun MutableMethod.returnVoidEarly() {
    addInstructions(0, "return-void")
}

internal fun MutableMethod.returnBooleanEarly(value: Boolean) {
    val literal = if (value) "0x1" else "0x0"
    addInstructions(
        0,
        """
            const/4 v0, $literal
            return v0
        """.trimIndent(),
    )
}

internal fun patchMethodInClass(
    classType: String,
    methodName: String,
    parameterTypes: List<String>? = null,
    returnType: String? = null,
    transform: (MutableMethod) -> Unit,
) {
    val mutableClass = mutableClassDefByOrNull(classType) ?: return
    mutableClass.methods
        .filter { method ->
            method.implementation != null &&
                method.name == methodName &&
                (returnType == null || method.returnType == returnType) &&
                (parameterTypes == null || method.parameterTypes.map { it.toString() } == parameterTypes)
        }
        .forEach(transform)
}

internal fun collectAppxClassTypes(
    predicate: (com.android.tools.smali.dexlib2.iface.ClassDef) -> Boolean,
): List<String> {
    val types = mutableListOf<String>()
    classDefForEach { classDef ->
        if (isAppxAppClass(classDef.type) && predicate(classDef)) {
            types.add(classDef.type)
        }
    }
    return types
}

/**
 * Removes Window.setFlags / Window.addFlags invocations whose flag argument resolves
 * linearly to [FLAG_SECURE] (8192).
 */
internal fun MutableMethod.stripFlagSecureWindowCalls(): Int {
    val impl = implementation ?: return 0
    val insns = impl.instructions
    val constMap = HashMap<Int, Int>()
    val toNop = mutableListOf<Int>()

    for (i in insns.indices) {
        val insn = insns[i]
        val op = insn.opcode

        if ((op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST || op == Opcode.CONST_HIGH16) &&
            insn is OneRegisterInstruction && insn is NarrowLiteralInstruction
        ) {
            constMap[insn.registerA] = insn.narrowLiteral
            continue
        }

        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null &&
            mr.definingClass == "Landroid/view/Window;" &&
            (mr.name == "setFlags" || mr.name == "addFlags")
        ) {
            val flagReg = when {
                insn is FiveRegisterInstruction && insn.registerCount >= 2 -> insn.registerD
                insn is RegisterRangeInstruction && insn.registerCount >= 2 -> insn.startRegister + 1
                else -> -1
            }
            if (flagReg >= 0 && constMap[flagReg] == FLAG_SECURE) {
                toNop.add(i)
            }
        }

        if (op.setsRegister() && insn is OneRegisterInstruction) {
            constMap.remove(insn.registerA)
        }
    }

    toNop.forEach { idx ->
        replaceInstruction(idx, BuilderInstruction10x(Opcode.NOP))
    }
    return toNop.size
}
