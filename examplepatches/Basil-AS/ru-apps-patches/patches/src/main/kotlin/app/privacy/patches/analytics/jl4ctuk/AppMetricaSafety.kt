package app.privacy.patches.analytics.jl4ctuk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.shared.intConstant
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * A final config field may only be assigned by its declaring class. Override it
 * on every successful constructor exit, before callers can activate the SDK.
 * The existing constructor, validation and other configuration values are kept.
 */
internal fun MutableMethod.disableSendingBeforeConstructorReturns(): Int {
    val code = implementation ?: throw PatchException("$definingClass->$name has no body")
    if (name != "<init>" || returnType != "V" || AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("Data-sending config must be changed inside its instance constructor")
    }
    if (code.tryBlocks.isNotEmpty()) {
        throw PatchException("Unsupported protected config constructor; refusing unsafe register reuse")
    }
    val parameterWords = parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
    val thisRegister = code.registerCount - parameterWords - 1
    if (thisRegister < 0) throw PatchException("Invalid constructor register count")
    val scratch = (0 until minOf(code.registerCount, 16)).firstOrNull { it != thisRegister }
        ?: throw PatchException("Config constructor has no reusable register at return")
    // iput-object addresses only v0..v15. A high `this` register needs a low copy.
    val owner = if (thisRegister <= 15) thisRegister else
        (0 until minOf(code.registerCount, 16)).firstOrNull { it != scratch }
            ?: throw PatchException("Config constructor has no low object register")
    val objectMove = if (owner == thisRegister) "" else "move-object/from16 v$owner, v$thisRegister\n"
    val instructions = """
        ${objectMove}sget-object v$scratch, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        iput-object v$scratch, v$owner, $definingClass->dataSendingEnabled:Ljava/lang/Boolean;
    """.trimIndent()
    val exits = code.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (exits.isEmpty()) throw PatchException("Config constructor has no normal return")
    val gate = instructions.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
    exits.asReversed().forEach { index ->
        // Keep the original return's MethodLocation: existing branches must
        // enter the gate, not skip it and land on the relocated return.
        replaceInstruction(index, gate.first())
        addInstructions(index + 1, (gate.drop(1) + "return-void").joinToString("\n"))
    }
    return exits.size
}

internal fun MutableMethod.forceBooleanArgumentFalse() {
    val code = implementation ?: throw PatchException("$definingClass->$name has no body")
    if (parameterTypes.map { it.toString() } != listOf("Z") ||
        returnType != "V"
    ) throw PatchException("Unexpected data-sending setter signature")
    val required = if (AccessFlags.STATIC.isSet(accessFlags)) 1 else 2
    if (code.registerCount < required) throw PatchException("Data-sending setter has no argument register")
    addInstructions(0, intConstant(code.registerCount - 1))
}
