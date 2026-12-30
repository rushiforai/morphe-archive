package app.template.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * The extension uses many of Waze's own classes, whose names are minified again for each version. The
 * patches find them by what does not change, such as texts and types, and write the names of the
 * version that is patched into the extension class WazeNames.
 */

private const val NAMES_CLASS = "Lapp/template/extension/waze/WazeNames;"

/** Gives the extension the names of classes, methods and fields. The keys are the ones it asks for. */
internal fun addNames(names: Map<String, String>) {
    val fill = mutableClassDefBy(NAMES_CLASS).methods.filter { it.name == "fill" }.only("fill()")
    // The instructions below use two registers.
    if (fill.implementation!!.registerCount < 2) throw PatchException("fill() has no free registers")
    fill.addInstructions(
        0,
        names.entries.joinToString("\n") { (key, name) ->
            """
                const-string v0, "$key"
                const-string v1, "$name"
                invoke-static { v0, v1 }, $NAMES_CLASS->put($STRING$STRING)V
            """
        }
    )
}

/** The name of a type as Java's reflection uses it. */
internal val String.className get() = removePrefix("L").removeSuffix(";").replace('/', '.')

/** The only class that contains all of these texts. */
internal fun classWithStrings(vararg strings: String, where: (ClassDef) -> Boolean = { true }) =
    classDefByStrings(strings.first()).filter { classDef ->
        (strings.size == 1 || strings.toSet().all { it in classDef.strings() }) && where(classDef)
    }.only("the class with \"${strings.joinToString()}\"")

private fun ClassDef.strings() = methods.flatMap { it.instructions }.mapNotNullTo(HashSet()) {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}

/**
 * A Kotlin data class. Its toString() contains the names of the class and its properties as they are
 * in Waze's source, which tells what the minified fields are.
 */
internal class DataClass(private val name: String, private val classDef: ClassDef) {
    val type: String get() = classDef.type

    private val fields: Map<String, FieldReference> = HashMap<String, FieldReference>().apply {
        var property: String? = null
        classDef.method(STRING) { it.name == "toString" }.trace { instruction, values ->
            if (instruction.methodReference == null) return@trace
            instruction.argumentRegisters().map { values[it] }.forEach { value ->
                if (value is String && value.endsWith("=")) {
                    property = value.dropLast(1).substringAfterLast(' ').substringAfterLast('(')
                } else if (value is FieldReference && value.definingClass == type) {
                    property?.let { put(it, value) }
                    property = null
                }
            }
        }
    }

    fun field(property: String) = fields[property]
        ?: throw PatchException("Could not find $property of $name")

    /** The names for the extension: the class as "Name", and a property as "Name.property". */
    fun names(vararg properties: String) =
        mapOf(name to type.className) + properties.associate { "$name.$it" to field(it).name }

    /** As above, for a class that the extension makes, so that has to have exactly these properties. */
    fun namesToConstruct(vararg properties: String): Map<String, String> {
        val expected = properties.map { field(it).name }
        val fits = classDef.methods.any { constructor ->
            constructor.name == "<init>" && constructor.parameterTypes.size == expected.size &&
                constructor.parameterFields().let { fields ->
                    expected.indices.map { fields[it]?.name } == expected
                }
        }
        if (!fits) throw PatchException("Waze's class $name has other properties than expected")
        return names(*properties)
    }
}

internal fun dataClass(name: String, firstProperty: String) =
    DataClass(name, classWithStrings("$name($firstProperty="))
