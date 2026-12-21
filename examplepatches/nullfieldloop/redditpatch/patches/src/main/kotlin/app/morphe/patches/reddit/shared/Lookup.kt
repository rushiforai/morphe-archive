/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/*
 * Reddit ships the same version as several builds that are obfuscated differently (2026.49.0 is both 2649050 and
 * 2649001), so short names such as `v7a0` or `Z5` are not stable. Lookups here describe what a class or method
 * does - its signature, the strings it uses, the named types it touches - so one patch works on every build.
 */

/** Every class in the APK, for resolvers that search by shape rather than name. */
internal fun allClasses(): List<ClassDef> = buildList { classDefForEach(::add) }

internal val Method.params: List<String> get() = parameterTypes.map(CharSequence::toString)

internal val Method.insns: List<Instruction> get() = implementation?.instructions?.toList().orEmpty()

/** Whether this method loads [value] with a const-string. */
internal fun Method.usesString(value: String): Boolean = insns.any {
    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
        (it as ReferenceInstruction).reference.toString() == value
}

/** Whether this method creates an instance of [type] (new-instance) or reads a field declared in [type]. */
internal fun Method.referencesType(type: String): Boolean = insns.any { insn ->
    when (val ref = (insn as? ReferenceInstruction)?.reference) {
        is TypeReference -> insn.opcode == Opcode.NEW_INSTANCE && ref.type == type
        is FieldReference -> ref.definingClass == type
        else -> false
    }
}

/** Whether this method reads the field [name] declared in [type]. */
internal fun Method.usesField(type: String, name: String): Boolean = insns.any { insn ->
    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
    ref != null && ref.definingClass == type && ref.name == name
}

/** The method referenced by [insn], when it is an invoke. */
internal fun methodRef(insn: Instruction): MethodReference? =
    if (insn.opcode.name.startsWith("invoke")) (insn as? ReferenceInstruction)?.reference as? MethodReference else null

/** The single method across [classes] matching [predicate], or a [PatchException] naming [what]. */
internal fun Collection<ClassDef>.singleMethod(what: String, predicate: (ClassDef, Method) -> Boolean): Method {
    val hits = flatMap { cls -> cls.methods.filter { predicate(cls, it) } }
    return hits.singleOrNull()
        ?: throw PatchException("Expected one $what, found ${hits.size}: ${hits.joinToString { it.definingClass + "->" + it.name }}")
}

/** The editable copy of [method], which was found on an immutable class. */
internal fun mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.first {
        it.name == method.name && it.params == method.params && it.returnType == method.returnType
    }

/** Makes a static `String` method in the extension return [value], to hand it a name resolved at patch time. */
internal fun setExtensionString(classType: String, methodName: String, value: String) {
    require(value.all { it.isLetterOrDigit() || it in "_$/." }) { "Unsafe extension string: $value" }
    val method = mutableClassDefBy(classType).methods.firstOrNull {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("Missing $classType->$methodName()String")
    method.addInstructions(
        0,
        """
            const-string v0, "$value"
            return-object v0
        """.trimIndent(),
    )
}
