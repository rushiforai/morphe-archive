package app.lchanc3.patches.jptt.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/*
 * From 3.9.8 on, JPTT's libraries are obfuscated, under names that may change
 * with every build. Extension code is compiled once, so it cannot name them.
 * Where it has to reach one anyway, it declares a "bridge": a static method
 * that takes and returns Object (or platform types) and has no real body. While
 * patching, the patch looks up what this build calls the library class or
 * member, usually by reading the app's own code that uses it, and writes the
 * bridge's body to call that.
 */

/**
 * Replaces the body of the bridge [name] in the extension class [definingClass]
 * with [smali], compiled against [registers] registers, parameters included.
 *
 * The bridge must be the only method of that name in its class. Its stub body
 * is thrown away whole, together with however few registers javac gave it.
 */
internal fun BytecodePatchContext.fillBridge(
    definingClass: String,
    name: String,
    registers: Int,
    smali: String,
) {
    val classDef = mutableClassDefBy(definingClass)
    val stub = classDef.methods.filter { it.name == name }.singleOrNull()
        ?: throw PatchException("$definingClass has no single method $name to fill in.")

    classDef.methods.remove(stub)
    classDef.methods.add(
        ImmutableMethod(
            stub.definingClass,
            stub.name,
            stub.parameters,
            stub.returnType,
            stub.accessFlags,
            stub.annotations,
            stub.hiddenApiRestrictions,
            ImmutableMethodImplementation(registers, emptyList(), null, null),
        ).toMutable().apply { addInstructions(0, smali) },
    )
}

/** A call some method makes, kept with its opcode so that it can be made again. */
internal class Call(val opcode: Opcode, val reference: MethodReference) {
    /**
     * The same call, as smali, on [registers] (`"v0, v1"`). dexlib2's Opcode has
     * a `name` field of its own, the smali mnemonic, which Kotlin picks over
     * Enum.name; a range call is written out as a plain one.
     */
    fun on(registers: String) = "${opcode.name.removeSuffix("/range")} { $registers }, ${reference.smali}"

    val definingClass get() = reference.definingClass
    val name get() = reference.name
    val parameterTypes get() = reference.parameterTypes.map(CharSequence::toString)
    val returnType get() = reference.returnType

    override fun equals(other: Any?) = other is Call && other.opcode == opcode && other.reference == reference
    override fun hashCode() = 31 * opcode.hashCode() + reference.hashCode()
}

/** The calls [method] makes, in order. */
internal fun calls(method: Method): List<Call> =
    method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        if (reference != null && instruction.opcode.name.startsWith("invoke-")) {
            Call(instruction.opcode, reference)
        } else {
            null
        }
    }

/** A method reference as smali writes it: `Lowner;->name(params)return`. */
internal val MethodReference.smali: String
    get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** A field reference as smali writes it: `Lowner;->name:type`. */
internal val FieldReference.smali: String
    get() = "$definingClass->$name:$type"

/** The single match of [predicate], or a [PatchException] naming [what] was looked for. */
internal fun <T> List<T>.single(what: String, predicate: (T) -> Boolean): T {
    val found = filter(predicate)
    return found.singleOrNull() ?: throw PatchException(
        if (found.isEmpty()) "Found no $what." else "Found ${found.size} candidates for $what, expected one.",
    )
}
