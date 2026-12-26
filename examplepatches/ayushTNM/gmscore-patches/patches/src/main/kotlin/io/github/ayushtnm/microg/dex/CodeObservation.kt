package io.github.ayushtnm.microg.dex

import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.EncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.util.Collections

/**
 * A read-only view of the classes of the input, as the public patcher API merges the six DEX files.
 * The checks of the DEX stage read only this view, so they cannot write.
 */
internal class CodeObservation(classes: Iterable<ClassDef>) {
    private val byType: Map<String, List<ClassDef>> =
        Collections.unmodifiableMap(classes.groupBy { it.type })

    /** All classes, sorted by type. */
    val classes: List<ClassDef> = byType.keys.sorted().flatMap { byType.getValue(it) }

    /** How many classes have [type]. */
    fun classCount(type: String): Int = byType[type]?.size ?: 0

    /** The only class of [type], or null if there is none or more than one. */
    fun classDef(type: String): ClassDef? = byType[type]?.singleOrNull()

    /** The methods with the member key [member] of the only class of [type]. */
    fun methods(
        type: String,
        member: String,
    ): List<Method> = classDef(type)?.methods?.filter { memberKey(it) == member }.orEmpty()

    /** The only method [member] of the only class of [type], or null. */
    fun method(
        type: String,
        member: String,
    ): Method? = methods(type, member).singleOrNull()

    /** The fields `name:type` of the only class of [type]. */
    fun fields(
        type: String,
        member: String,
    ): List<Field> = classDef(type)?.fields?.filter { it.name + ":" + it.type == member }.orEmpty()
}

/** Reads the classes of the input through the public patcher API without making any of them mutable. */
internal fun observeCode(): CodeObservation {
    val classes = ArrayList<ClassDef>()
    classDefForEach { classes += it }
    return CodeObservation(classes)
}

/** The decoded instructions of [method], empty if it has no code. */
internal fun instructions(method: Method): List<Instruction> = method.implementation?.instructions?.toList().orEmpty()

/** The string an instruction of [opcode] loads, or null. */
internal fun loadedString(
    instruction: Instruction,
    opcode: Opcode,
): String? {
    if (instruction.opcode != opcode) return null
    return ((instruction as ReferenceInstruction).reference as StringReference).string
}

/**
 * Every physical domain string use of [classDef] as (kind, value): string loads, static values,
 * class, field, method and parameter annotation elements, and bootstrap arguments of call sites.
 * Debug strings and pool-only strings are not uses.
 */
internal fun physicalUses(classDef: ClassDef): List<Pair<String, String>> {
    val uses = ArrayList<Pair<String, String>>()
    fun annotations(annotations: Set<Annotation>) = annotations.forEach { annotation ->
        annotation.elements.forEach { strings(it.value) { value -> uses += "annotation" to value } }
    }
    annotations(classDef.annotations)
    classDef.fields.forEach { field ->
        annotations(field.annotations)
        val initial = field.initialValue
        if (initial != null && field.accessFlags and 0x8 != 0) strings(initial) { uses += "static-value" to it }
    }
    classDef.methods.forEach { method ->
        annotations(method.annotations)
        method.parameters.forEach { annotations(it.annotations) }
        instructions(method).forEach { instruction ->
            loadedString(instruction, Opcode.CONST_STRING)?.let { uses += "const-string" to it }
            loadedString(instruction, Opcode.CONST_STRING_JUMBO)?.let { uses += "const-string/jumbo" to it }
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (reference is CallSiteReference) {
                uses += "call-site" to reference.methodName
                reference.extraArguments.forEach { argument -> strings(argument) { uses += "call-site" to it } }
            }
        }
    }
    return uses
}

/** Calls [use] for every string inside [value], recursively through arrays and annotations. */
private fun strings(
    value: EncodedValue,
    use: (String) -> Unit,
) {
    when (value) {
        is StringEncodedValue -> use(value.value)
        is ArrayEncodedValue -> value.value.forEach { strings(it, use) }
        is AnnotationEncodedValue -> value.elements.forEach { strings(it.value, use) }
    }
}
