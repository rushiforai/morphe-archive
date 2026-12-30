package app.crimera.patches.newx.utils

import app.crimera.bytecode.Block
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private val ALL_INVOKE_OPCODES =
    setOf(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
        Opcode.INVOKE_SUPER,
        Opcode.INVOKE_SUPER_RANGE,
        Opcode.INVOKE_DIRECT,
        Opcode.INVOKE_DIRECT_RANGE,
        Opcode.INVOKE_STATIC,
        Opcode.INVOKE_STATIC_RANGE,
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
        Opcode.INVOKE_POLYMORPHIC,
        Opcode.INVOKE_POLYMORPHIC_RANGE,
        Opcode.INVOKE_CUSTOM,
        Opcode.INVOKE_CUSTOM_RANGE,
    )

internal fun Opcode.isStaticInvoke(): Boolean =
    this == Opcode.INVOKE_STATIC || this == Opcode.INVOKE_STATIC_RANGE

internal fun Opcode.isDirectInvoke(): Boolean =
    this == Opcode.INVOKE_DIRECT || this == Opcode.INVOKE_DIRECT_RANGE

internal fun Opcode.isVirtualInvoke(): Boolean =
    this == Opcode.INVOKE_VIRTUAL || this == Opcode.INVOKE_VIRTUAL_RANGE

internal fun Opcode.isInterfaceInvoke(): Boolean =
    this == Opcode.INVOKE_INTERFACE || this == Opcode.INVOKE_INTERFACE_RANGE

internal fun Opcode.isAnyInvoke(): Boolean = this in ALL_INVOKE_OPCODES

internal fun String.descriptorRegisterWidth(): Int = if (this == "J" || this == "D") 2 else 1

internal fun MethodReference.parameterTypeDescriptors(): List<String> =
    parameterTypes.map(CharSequence::toString)

internal fun Method.hasSameSignatureAs(other: Method): Boolean =
    definingClass == other.definingClass &&
        name == other.name &&
        returnType == other.returnType &&
        parameterTypeDescriptors() == other.parameterTypeDescriptors()

internal fun MethodReference.matchesMethod(
    method: Method,
    ignoreReturnType: Boolean = false,
): Boolean =
    definingClass == method.definingClass &&
        name == method.name &&
        parameterTypeDescriptors() == method.parameterTypeDescriptors() &&
        (ignoreReturnType || returnType == method.returnType)

internal fun Instruction.invokeArgumentRegistersOrNull(): List<Int>? =
    when (this) {
        is RegisterRangeInstruction ->
            (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction ->
            listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> null
    }

internal fun Instruction.invokeParameterRegister(
    reference: MethodReference,
    parameterIndex: Int,
): Int? {
    if (parameterIndex !in reference.parameterTypes.indices) return null
    var wordOffset = if (opcode.isStaticInvoke()) 0 else 1
    for (index in 0 until parameterIndex) {
        wordOffset += reference.parameterTypes[index].toString().descriptorRegisterWidth()
    }
    return registersUsed.getOrNull(wordOffset)
}

private fun Instruction.writtenRegisterOrNull(): Int? =
    when (this) {
        is OneRegisterInstruction -> registerA
        is TwoRegisterInstruction -> registerA
        is ThreeRegisterInstruction -> registerA
        else -> null
    }

internal fun Instruction.writesRegisterSlot(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = writtenRegisterOrNull() ?: return false
    return destination == register || (opcode.setsWideRegister() && destination + 1 == register)
}

internal fun Instruction.writesWideRegisterRange(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = writtenRegisterOrNull() ?: return false
    return destination == register ||
        destination == register + 1 ||
        (opcode.setsWideRegister() && destination + 1 == register)
}

internal fun List<Instruction>.resolveLatestNarrowLiteral(
    beforeIndex: Int,
    register: Int,
): Int? =
    take(beforeIndex).asReversed().firstNotNullOfOrNull { instruction ->
        if (instruction !is OneRegisterInstruction || instruction !is NarrowLiteralInstruction) {
            return@firstNotNullOfOrNull null
        }
        instruction.narrowLiteral.takeIf { instruction.registerA == register }
    }

internal fun <T : Field> T.requirePublicField(label: String): T {
    if (!AccessFlags.PUBLIC.isSet(accessFlags)) {
        throw PatchException("$label is not public: $this")
    }
    return this
}

internal fun FieldReference.resolveMutableField(label: String): MutableField =
    requireExactlyOne(
        label,
        mutableClassDefBy(definingClass).fields.filter { field -> field.toString() == toString() },
    )

internal fun FieldReference.resolvePublicField(
    definitionLabel: String,
    visibilityLabel: String = definitionLabel,
): MutableField = resolveMutableField(definitionLabel).requirePublicField(visibilityLabel)

internal fun MethodReference.resolveMutableMethod(label: String): MutableMethod {
    val expectedParameters = parameterTypeDescriptors()
    return requireExactlyOne(
        label,
        mutableClassDefBy(definingClass).methods.filter { method ->
            method.name == name &&
                method.parameterTypeDescriptors() == expectedParameters &&
                method.returnType == returnType
        },
    )
}

internal fun MutableClass.requireClassInitializer(label: String): MutableMethod =
    requireExactlyOne(
        label,
        methods.filter { method ->
            method.name == "<clinit>" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V"
        },
    )

internal fun MutableClass.requireNoArgConstructor(label: String): MutableMethod =
    requireExactlyOne(
        label,
        methods.filter { method ->
            method.name == "<init>" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V"
        },
    )

internal fun MutableMethod.expandRegistersOnOwner(
    owner: MutableClass,
    additionalRegisters: Int,
): MutableMethod {
    val expanded = cloneMutable(additionalRegisters = additionalRegisters)
    owner.methods.remove(this)
    owner.methods.add(expanded)
    return expanded
}

internal fun MutableClass.createBridgeMethod(
    name: String,
    parameters: List<String> = emptyList(),
    returnType: String,
    accessFlags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value or AccessFlags.SYNTHETIC.value,
    registers: Int,
    matchOverloadsOnly: Boolean = false,
    duplicateMessage: String = "$type already declares $name",
    body: Block.(MutableMethod) -> Unit,
): MutableMethod {
    val alreadyDeclared =
        methods.any { method ->
            method.name == name &&
                (!matchOverloadsOnly ||
                    (method.parameterTypeDescriptors() == parameters &&
                        method.returnType == returnType))
        }
    if (alreadyDeclared) {
        throw PatchException(duplicateMessage)
    }
    val bridge =
        MutableMethod(
            ImmutableMethod(
                type,
                name,
                parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
                returnType,
                accessFlags,
                emptySet(),
                emptySet(),
                MutableMethodImplementation(registers),
            ),
        )
    methods.add(bridge)
    bridge.insertHook(0, relocateBranchTargets = false) {
        body(bridge)
    }
    return bridge
}

internal fun MutableMethod.hookWideColorTransform(
    index: Int,
    colorRegister: Int,
    helperMethod: String,
    relocateBranchTargets: Boolean,
) {
    insertHook(
        index = index,
        relocateBranchTargets = relocateBranchTargets,
    ) {
        invokeStatic(methodReference(helperMethod), colorRegister, colorRegister + 1)
        moveResult(colorRegister, "J")
    }
}
