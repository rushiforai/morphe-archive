package app.hagiahaya.patches.slack.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.util.cloneParameters
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val SINGLE_CLASS = "Lio/reactivex/rxjava3/core/Single;"

private const val OBJECT_CLASS = "Ljava/lang/Object;"

/**
 * @return The reference to a method of the Single class of RxJava, with its real return type.
 * R8 changed the return types of its operators to the classes of the operators, which differ
 * between app versions, so the method is found by its declared name and parameter instead.
 */
internal fun singleMethod(name: String, parameterType: String): String {
    val method = Fingerprint(
        definingClass = SINGLE_CLASS,
        name = name,
        parameters = listOf(parameterType),
    ).originalMethod
    return "$SINGLE_CLASS->$name($parameterType)${method.returnType}"
}

/**
 * Makes every return-object of the method return what [methodName] of [interfaceType] returns
 * for the returned object. The method is called on p0, with the returned object and the parameters
 * of the method at [parameterIndexes] (1 is p1), all as objects, and the patch adds it to the class
 * of the method with addPatchInterface().
 *
 * The parameters are cloned first, so they hold the arguments of the method at every return. Several
 * patches can do this to the same method, and then each maps what the ones before returned.
 *
 * @return The cloned method, which replaced this method in its class.
 */
internal fun MutableMethod.mapReturnedObjects(
    interfaceType: String,
    methodName: String,
    parameterIndexes: List<Int> = emptyList(),
): MutableMethod {
    val method = cloneParameters()
    val returnType = method.returnType
    val descriptor = "(${OBJECT_CLASS.repeat(1 + parameterIndexes.size)})$OBJECT_CLASS"
    // The object the method is called on, the returned object, and the parameters.
    val argumentCount = 2 + parameterIndexes.size

    method.findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_OBJECT)).forEach { index ->
        val returned = method.getInstruction<OneRegisterInstruction>(index).registerA
        val sources = listOf(method.p0Register, returned) + parameterIndexes.map { method.p0Register + it }
        val provider = method.getFreeRegisterProvider(index, argumentCount, *sources.toIntArray())
        // Non-range calls only take 4-bit registers, so the arguments are copied to such registers.
        val arguments = List(argumentCount) { provider.getFreeRegister4Bit() }

        method.addInstructionsAtControlFlowLabel(
            index,
            """
                ${arguments.zip(sources).joinToString("\n") { (to, from) -> "move-object/from16 v$to, v$from" }}
                invoke-interface { ${arguments.joinToString { "v$it" }} }, $interfaceType->$methodName$descriptor
                move-result-object v$returned
                ${if (returnType == OBJECT_CLASS) "" else "check-cast v$returned, $returnType"}
            """
        )
    }

    return method
}
