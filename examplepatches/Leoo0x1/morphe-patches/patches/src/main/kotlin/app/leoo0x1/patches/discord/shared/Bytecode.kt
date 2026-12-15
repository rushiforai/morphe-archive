package app.leoo0x1.patches.discord.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The method [name] of [classDescriptor] with the given smali [parameterTypes].
 *
 * @throws PatchException If the class or the method does not exist, which means the patch
 * does not support the version of the APK.
 */
internal fun mutableMethod(
    classDescriptor: String,
    name: String,
    vararg parameterTypes: String
): MutableMethod = mutableClassDefBy(classDescriptor).methods.firstOrNull { method ->
    method.name == name &&
        (parameterTypes.isEmpty() || method.parameterTypes.map { it.toString() } == parameterTypes.toList())
} ?: throw PatchException("Could not find $classDescriptor->$name(${parameterTypes.joinToString("")})")

/**
 * The body of the method.
 *
 * @throws PatchException If the method has no body, such as a native or abstract method.
 */
internal val MutableMethod.implementationOrThrow: MutableMethodImplementation
    get() = implementation ?: throw PatchException("The method $definingClass->$name has no body.")

/**
 * The index of the first call to [definingClass]->[name] with the given [parameterTypes],
 * or -1 if the method does not call it.
 */
internal fun MutableMethod.indexOfMethodCall(
    definingClass: String,
    name: String,
    vararg parameterTypes: String
): Int = implementationOrThrow.instructions.indexOfFirst { instruction ->
    if (instruction !is ReferenceInstruction) return@indexOfFirst false

    val reference = instruction.reference as? MethodReference ?: return@indexOfFirst false
    reference.definingClass == definingClass &&
        reference.name == name &&
        reference.parameterTypes.map { it.toString() } == parameterTypes.toList()
}

/**
 * Makes the method return without doing anything, by inserting a `return-void`
 * in front of its first instruction.
 *
 * The original body stays as unreachable code, which keeps labels and try blocks valid.
 */
internal fun MutableMethod.stubVoid() = addInstructions(0, "return-void")

/**
 * Makes a method with a primitive or object return type return 0 or null,
 * by inserting the return in front of its first instruction.
 */
internal fun MutableMethod.stubReturnValue() {
    val returnInstruction = if (returnType.startsWith("L") || returnType.startsWith("[")) {
        "return-object v0"
    } else {
        "return v0"
    }

    addInstructions(0, "const/4 v0, 0x0\n$returnInstruction")
}

/** The register the instruction at [index] reads as its first argument. */
internal fun MutableMethod.firstArgumentRegister(index: Int): Int =
    getInstruction<FiveRegisterInstruction>(index).registerC
