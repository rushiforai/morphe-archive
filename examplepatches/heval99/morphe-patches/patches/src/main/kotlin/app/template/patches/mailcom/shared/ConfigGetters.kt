package app.template.patches.mailcom.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val STRING = "Ljava/lang/String;"

private val IGET_OPCODES = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)

/** The own fields this class's no-arg toString() reads, in the order it reads them. */
internal fun MutableClass.toStringFieldReads(patch: String): List<String> {
    val toString = methods.singleOrNull { method ->
        method.name == "toString" && method.parameterTypes.isEmpty() && method.returnType == STRING &&
            method.implementation != null
    } ?: throw PatchException("$patch: $type has no single concrete toString()")
    return toString.implementation!!.instructions.mapNotNull { insn ->
        if (insn.opcode !in IGET_OPCODES) return@mapNotNull null
        ((insn as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == type }?.name
    }
}

/**
 * The field behind data-class property [name]. The property names survive in the toString()
 * labels, but since 9.23.4 R8 renames the fields of some models. A field not found by name is
 * taken by its declaration [position]: a Kotlin data class's toString() reads its properties in
 * declaration order, and the caller checks that the property really sits there (the label that
 * opens the toString output is the first property).
 */
internal fun MutableClass.dataClassField(patch: String, name: String, position: Int): String {
    if (fields.any { it.name == name }) return name
    val reads = toStringFieldReads(patch)
    if (reads.distinct().size != reads.size) {
        throw PatchException("$patch: $type toString() reads a field twice: $reads")
    }
    return reads.getOrNull(position)
        ?: throw PatchException("$patch: $type toString() reads only ${reads.size} fields, need position $position for $name")
}

/**
 * The no-arg toString() of a Kotlin data class, found by the stable start of its output
 * ("ClassName(firstField="). The remote-config models are matched this way rather than by
 * class name.
 */
internal fun toStringFingerprint(prefix: String) = Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = listOf(),
    filters = listOf(string(prefix, StringComparisonType.STARTS_WITH)),
)

/**
 * Makes each named concrete no-arg boolean getter of this class answer false. Fails loudly,
 * listing the getters it did find, when a name is missing or matches more than once.
 */
internal fun MutableClass.forceGettersFalse(patch: String, names: List<String>) {
    val found = methods.filter { method ->
        method.name in names && method.returnType == "Z" &&
            method.parameterTypes.isEmpty() && method.implementation != null
    }
    val counts = found.groupingBy { it.name }.eachCount()
    val missing = names.filter { counts[it] != 1 }
    if (missing.isNotEmpty()) {
        throw PatchException(
            "$patch: $type needs exactly one concrete ()Z getter for each of $missing; " +
                "found ${found.map { it.name }}",
        )
    }
    found.forEach { it.returnEarly(false) }
}
