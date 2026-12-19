package app.dabrogost.patches.twitch.common

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun Field.ref(): String = "$definingClass->$name:$type"

internal fun Method.ref(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun replaceMethodBody(
    targetClass: MutableClass,
    method: MutableMethod,
    localsCount: Int,
    smaliBody: String,
) {
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val paramTypes = method.parameterTypes.map { it.toString() }
    val paramRegs = (if (isStatic) 0 else 1) + paramTypes.sumOf {
        if (it == "J" || it == "D") 2 else 1
    }
    val totalRegs = localsCount + paramRegs
    val compiled = InlineSmaliCompiler.compile(
        instructions = smaliBody,
        parameters = paramTypes.joinToString(""),
        registers = totalRegs,
        forStaticMethod = isStatic,
    )
    val impl = ImmutableMethodImplementation(
        totalRegs,
        compiled as Iterable<Instruction>,
        null,
        null,
    )
    val immutableParams = method.parameters.map {
        ImmutableMethodParameter(it.type, it.annotations, it.name)
    }
    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        immutableParams,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        impl,
    )
    targetClass.methods.remove(method)
    targetClass.methods.add(MutableMethod(replacement))
}

internal fun replaceMethodBody(
    targetClass: MutableClass,
    methodName: String,
    localsCount: Int,
    smaliBody: String,
) {
    val existing = targetClass.methods.firstOrNull { it.name == methodName }
        ?: throw PatchException("Method $methodName not found on ${targetClass.type}")
    replaceMethodBody(targetClass, existing, localsCount, smaliBody)
}

internal fun addHelperMethod(
    targetClass: MutableClass,
    name: String,
    paramTypes: List<String>,
    returnType: String,
    accessFlags: Int,
    localsCount: Int,
    smaliBody: String,
) {
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    val paramRegs = (if (isStatic) 0 else 1) + paramTypes.sumOf {
        if (it == "J" || it == "D") 2 else 1
    }
    val totalRegs = localsCount + paramRegs
    val compiled = InlineSmaliCompiler.compile(
        instructions = smaliBody,
        parameters = paramTypes.joinToString(""),
        registers = totalRegs,
        forStaticMethod = isStatic,
    )
    val impl = ImmutableMethodImplementation(
        totalRegs,
        compiled as Iterable<Instruction>,
        null,
        null,
    )
    val immutableParams = paramTypes.map { ImmutableMethodParameter(it, null, null) }
    val method = ImmutableMethod(
        targetClass.type,
        name,
        immutableParams,
        returnType,
        accessFlags,
        null,
        null,
        impl,
    )
    targetClass.methods.add(MutableMethod(method))
}

internal fun Method.constStrings(): Set<String> {
    val insns = implementation?.instructions ?: return emptySet()
    val result = HashSet<String>()
    for (ins in insns) {
        if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
            val str = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
            if (str != null) {
                result += str
            }
        }
    }
    return result
}

internal fun ClassDef.hasToStringLiteral(exact: String): Boolean {
    val toStr = methods.firstOrNull {
        it.name == "toString" && it.parameters.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: return false
    return exact in toStr.constStrings()
}

internal fun BytecodePatchContext.findSingleClass(
    description: String,
    predicate: (ClassDef) -> Boolean,
): MutableClass {
    val matches = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        if (predicate(cls)) {
            matches += cls
        }
    }
    if (matches.size != 1) {
        throw PatchException(
            "Expected 1 class for $description, found ${matches.size}: ${matches.map { it.type }}",
        )
    }
    return mutableClassDefBy(matches.single())
}

internal fun Instruction.fieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun MutableMethod.indexOfFirstInsn(
    description: String,
    startIndex: Int = 0,
    predicate: (Instruction) -> Boolean,
): Int {
    val insns = instructions
    for (i in startIndex until insns.size) {
        if (predicate(insns[i])) return i
    }
    throw PatchException("Instruction not found ($description) in ${definingClass}->$name")
}

internal data class BaseViewDelegateMethods(
    val setVisibility: Method,
    val hide: Method,
)

private const val BASE_VIEW_DELEGATE_TYPE =
    "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

internal fun BytecodePatchContext.resolveBaseViewDelegateMethods(): BaseViewDelegateMethods {
    val baseViewDelegate = classDefByOrNull(BASE_VIEW_DELEGATE_TYPE)
        ?: throw PatchException("BaseViewDelegate class not found ($BASE_VIEW_DELEGATE_TYPE)")

    val setVisMatches = baseViewDelegate.methods.filter { m ->
        m.parameters.size == 1 &&
            m.parameters[0].type == "I" &&
            m.returnType == "V" &&
            m.implementation?.instructions?.any { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL &&
                    ins.methodRef()?.let {
                        it.definingClass == "Landroid/view/View;" &&
                            it.name == "setVisibility" &&
                            it.parameterTypes == listOf("I")
                    } == true
            } == true
    }
    if (setVisMatches.size != 1) {
        throw PatchException(
            "Expected 1 BaseViewDelegate.setVisibility(I)V method, found ${setVisMatches.size}: " +
                setVisMatches.map { it.name },
        )
    }
    val setVisMethod = setVisMatches.single()

    val hideMatches = baseViewDelegate.methods.filter { m ->
        m.parameters.isEmpty() &&
            m.returnType == "V" &&
            m.implementation?.instructions?.let { insns ->
                insns.any { ins ->
                    (ins as? NarrowLiteralInstruction)?.narrowLiteral == 8 // View.GONE
                } && insns.any { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ins.methodRef()?.let {
                            (it.definingClass == BASE_VIEW_DELEGATE_TYPE &&
                                it.name == setVisMethod.name &&
                                it.parameterTypes == listOf("I")) ||
                                (it.definingClass == "Landroid/view/View;" &&
                                    it.name == "setVisibility" &&
                                    it.parameterTypes == listOf("I"))
                        } == true
                }
            } == true
    }
    if (hideMatches.size != 1) {
        throw PatchException(
            "Expected 1 BaseViewDelegate.hide()V method, found ${hideMatches.size}: " +
                hideMatches.map { it.name },
        )
    }
    return BaseViewDelegateMethods(
        setVisibility = setVisMethod,
        hide = hideMatches.single(),
    )
}
