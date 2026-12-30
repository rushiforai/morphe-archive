package app.template.patches.moonreader

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Moon+ Reader 11.0 is obfuscated (10.8 was not), so the gates are found by what they read and call.

/** The static boolean and int fields the method reads, in order. */
internal fun Method.staticFieldReads(): List<FieldReference> = implementation?.instructions
    ?.filter { it.opcode == Opcode.SGET_BOOLEAN || it.opcode == Opcode.SGET }
    ?.map { (it as ReferenceInstruction).reference as FieldReference }.orEmpty()

internal fun Method.methodCalls(): List<MethodReference> = implementation?.instructions
    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()

/** How many ()Z methods of its own class the method calls. */
internal fun Method.ownBooleanCalls(): Int = methodCalls().count {
    it.definingClass == definingClass && it.returnType == "Z" && it.parameterTypes.isEmpty()
}

/** The static booleans the class fills from SharedPreferences.getBoolean([key], ...). */
internal fun ClassDef.booleansLoadedFrom(key: String): Set<String> = methods.flatMap { method ->
    val instructions = method.implementation?.instructions?.toList().orEmpty()
    fun reference(index: Int) = (instructions.getOrNull(index) as? ReferenceInstruction)?.reference
    instructions.indices.mapNotNull { index ->
        // const-string key, invoke getBoolean, move-result, sput-boolean
        (reference(index + 3) as? FieldReference)?.takeIf {
            (reference(index) as? StringReference)?.string == key &&
                (reference(index + 1) as? MethodReference)?.name == "getBoolean" &&
                instructions[index + 3].opcode == Opcode.SPUT_BOOLEAN && it.definingClass == type
        }?.name
    }
}.toSet()

internal fun ClassDef.holdsString(text: String): Boolean = methods.any { method ->
    method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    } == true
}
