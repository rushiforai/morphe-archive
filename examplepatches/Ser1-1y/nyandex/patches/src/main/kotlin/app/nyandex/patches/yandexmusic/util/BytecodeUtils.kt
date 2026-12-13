/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.util

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableAnnotation
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.nyandex.patches.yandexmusic.shared.PARCELABLE
import app.nyandex.patches.yandexmusic.shared.TRACK_TO_STRING
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** The string loaded by this instruction, if it loads one. */
internal fun Instruction.stringValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

/** The field referenced by this instruction, if it references one. */
internal fun Instruction.fieldReference(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

/** The type referenced by this instruction (`new-instance`, `check-cast`, ...), if it references one. */
internal fun Instruction.typeReference(): String? =
    ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

internal fun Method.instructionsList(): List<Instruction> =
    implementation?.instructions?.toList() ?: emptyList()

internal fun Method.hasStringConstant(value: String): Boolean =
    implementation?.instructions?.any { it.stringValue() == value } == true

internal fun ClassDef.hasStringConstant(value: String): Boolean = methods.any { it.hasStringConstant(value) }

/** Whether two methods have the same name, parameter types and return type. */
internal fun Method.hasSameSignature(other: Method): Boolean =
    name == other.name && returnType == other.returnType &&
        parameterTypes.map(Any::toString) == other.parameterTypes.map(Any::toString)

/** Indexes of every `return-void` of the method. */
internal fun Method.returnVoidIndexes(): List<Int> =
    instructionsList().mapIndexedNotNull { index, instruction ->
        index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
    }

/**
 * The number of registers the parameters occupy: `long` and `double` take two, every other
 * type one, and an instance method has `this` in front of them.
 */
internal fun Method.parameterRegisterCount(): Int =
    parameterTypes.sumOf { type -> if (type.toString() == "J" || type.toString() == "D") 2 else 1 } +
        (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1)

/** The register of `this` in a non-static method; the parameters follow it in the last registers. */
internal fun Method.thisRegister(): Int {
    val implementation = implementation ?: throw PatchException("$name has no implementation")
    if (AccessFlags.STATIC.isSet(accessFlags)) throw PatchException("$name is static and has no this register")
    return implementation.registerCount - parameterRegisterCount()
}

/** Whether any instruction of the method writes [register] as its first (destination) register. */
internal fun Method.writesRegister(register: Int): Boolean =
    instructionsList().any { instruction ->
        instruction.opcode.setsRegister() &&
            (instruction as? OneRegisterInstruction)?.registerA == register
    }

/** The class that the app's track model is: a Parcelable whose `toString()` starts with `Track{id='`. */
internal fun findTrackModel(): ClassDef =
    classDefByStrings(TRACK_TO_STRING, StringComparisonType.EQUALS)
        .singleOrNull { it.interfaces.contains(PARCELABLE) }
        ?: throw PatchException("Track model was not found")

/** Fail unless the class declares a field [name] of type [type]. */
internal fun ClassDef.requireField(name: String, type: String) {
    if (fields.none { it.name == name && it.type == type }) {
        throw PatchException("${this.type} has no field $name:$type")
    }
}

/**
 * Add a copy of [method] named [newName] to [owner], with the original implementation.
 *
 * The copy is public and final, so the replacement body of [method] (see [replaceBody]) can
 * call it with `invoke-virtual`.
 */
internal fun copyMethod(owner: MutableClass, method: MutableMethod, newName: String): MutableMethod {
    val copy = ImmutableMethod(
        method.definingClass,
        newName,
        method.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
        method.returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        method.implementation,
    ).toMutable()
    owner.methods.add(copy)
    return copy
}

/**
 * Replace [method] of [owner] with a method of the same signature and a new body.
 *
 * Clearing the old instructions would keep its try blocks and register count; a fresh
 * implementation has only the new code and [locals] registers before the parameters.
 */
internal fun replaceBody(owner: MutableClass, method: MutableMethod, locals: Int, smali: String) {
    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        MutableMethodImplementation(locals + method.parameterRegisterCount()),
    ).toMutable()
    replacement.addInstructions(0, smali)
    owner.methods.remove(method)
    owner.methods.add(replacement)
}

/** The mutable copy of [method], a method of the class [type]. */
internal fun mutableMethodOf(type: String, method: Method): MutableMethod =
    mutableClassDefBy(type).methods.single { it.hasSameSignature(method) }

/**
 * One literal that is replaced wherever it occurs in a string constant of the app.
 *
 * If [from] is only a part of a larger literal, only that part is replaced. This keeps
 * URLs with a path and formatted AppsFlyer endpoints intact while redirecting the host.
 */
internal data class StringReplacement(val from: String, val to: String)

/**
 * Find the Parcelable music-session DTO that carries the client-side subscription flags.
 *
 * R8 renames the class and its referenced types between builds (`Lu8e;` in 2026.11.1,
 * `Lipe;` in 2026.11.2), but the field layout and the constructor signature are stable:
 * `a` object, `b` int, `c` String, `d` boolean, `e` object, `f`/`g`/`h` booleans,
 * `i` List, `j` object. Matching the shape avoids hard-coding one build's class name.
 */
internal fun findMusicSessionClass(): String {
    val classDef = classDefByOrNull { candidate ->
        candidate.interfaces.contains("Landroid/os/Parcelable;") &&
            candidate.fields.any { it.name == "a" && it.type.startsWith("L") } &&
            candidate.fields.any { it.name == "b" && it.type == "I" } &&
            candidate.fields.any { it.name == "c" && it.type == "Ljava/lang/String;" } &&
            candidate.fields.any { it.name == "d" && it.type == "Z" } &&
            candidate.fields.any { it.name == "e" && it.type.startsWith("L") } &&
            candidate.fields.any { it.name == "f" && it.type == "Z" } &&
            candidate.fields.any { it.name == "g" && it.type == "Z" } &&
            candidate.fields.any { it.name == "h" && it.type == "Z" } &&
            candidate.fields.any { it.name == "i" && it.type == "Ljava/util/List;" } &&
            candidate.fields.any { it.name == "j" && it.type.startsWith("L") } &&
            candidate.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes.size == 9 &&
                    method.parameterTypes[0].startsWith("L") &&
                    method.parameterTypes[1] == "I" &&
                    method.parameterTypes[2] == "Ljava/lang/String;" &&
                    method.parameterTypes[3] == "Z" &&
                    method.parameterTypes[4].startsWith("L") &&
                    method.parameterTypes[5] == "Z" &&
                    method.parameterTypes[6] == "Z" &&
                    method.parameterTypes[7] == "Z" &&
                    method.parameterTypes[8] == "Ljava/util/List;"
            }
    } ?: throw PatchException("Music session DTO with subscription flags was not found")

    return classDef.type
}

/**
 * The boolean field of this class that its `toString()` prints right after the literal [label],
 * for example `", hasPlus="`. Data classes keep these literals although R8 renames their fields.
 */
internal fun ClassDef.booleanFieldPrintedAfter(label: String): String {
    val instructions = methods
        .singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
        ?.instructionsList()
        .orEmpty()
    val labelIndex = instructions.indexOfFirst { it.stringValue() == label }
    if (labelIndex < 0) throw PatchException("$type.toString() does not print '$label'")

    return instructions
        .drop(labelIndex + 1)
        .takeWhile { it.stringValue() == null }
        .firstNotNullOfOrNull { it.fieldReference() }
        ?.takeIf { it.definingClass == type && it.type == "Z" }
        ?.name
        ?: throw PatchException("$type.toString() does not print a boolean field after '$label'")
}

/**
 * Make every method that writes [classType] -> [fieldName] : Z leave [value] in the field.
 *
 * The value is written once more before each `return-void`, where no other register is needed
 * any more. Changing the value at the original write is not safe: R8 shares one zero register
 * between the defaults of many fields, so they would change too. `return-void` itself is replaced,
 * so a branch that jumps to it runs the forced write instead of skipping it.
 */
internal fun forceBooleanField(classType: String, fieldName: String, value: Boolean) {
    var changed = false

    mutableClassDefBy(classType).methods.toList().forEach { method ->
        val instructions = method.instructionsList()
        val writeIndexes = instructions.indices.filter { index ->
            val field = instructions[index].fieldReference()
            instructions[index].opcode == Opcode.IPUT_BOOLEAN &&
                field?.definingClass == classType && field.name == fieldName && field.type == "Z"
        }
        if (writeIndexes.isEmpty()) return@forEach

        val lastWrite = instructions[writeIndexes.last()] as TwoRegisterInstruction
        val valueRegister = lastWrite.registerA
        val objectRegister = lastWrite.registerB
        val returnIndexes = method.returnVoidIndexes()

        // The register must still hold the object when the method returns.
        val keepsObject = returnIndexes.isNotEmpty() && returnIndexes.all { returnIndex ->
            returnIndex > writeIndexes.last() &&
                (writeIndexes.first()..returnIndex).none { instructions[it].overwrites(objectRegister) }
        }
        if (!keepsObject) {
            throw PatchException("Cannot force $classType->$fieldName:Z at the end of ${method.name}")
        }

        returnIndexes.asReversed().forEach { index ->
            method.replaceInstruction(index, "const/4 v$valueRegister, ${if (value) "0x1" else "0x0"}")
            method.addInstructions(
                index + 1,
                """
                    iput-boolean v$valueRegister, v$objectRegister, $classType->$fieldName:Z
                    return-void
                """,
            )
        }
        changed = true
    }

    if (!changed) throw PatchException("No write of $classType->$fieldName:Z was found")
}

/** Whether this instruction writes [register], also as the second half of a wide value. */
private fun Instruction.overwrites(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val target = (this as? OneRegisterInstruction)?.registerA ?: return false
    return target == register || (opcode.setsWideRegister() && target + 1 == register)
}

/**
 * Replace string literals in the instructions of every class that contains one of them.
 *
 * Longer replacements are preferred, so replacing `...IAppUpdateServiceCallback` does not
 * leave a broken `...IAppUpdateService` suffix behind.
 *
 * @return The number of replaced instructions.
 */
internal fun replaceStringConstants(vararg replacements: StringReplacement): Int {
    require(replacements.isNotEmpty()) { "At least one replacement is required" }

    val classesByType = linkedMapOf<String, ClassDef>()
    replacements.forEach { replacement ->
        classDefByStrings(replacement.from, StringComparisonType.CONTAINS).forEach { classDef ->
            classesByType[classDef.type] = classDef
        }
    }

    var changed = 0
    classesByType.values.forEach { classDef ->
        val mutableClass = mutableClassDefBy(classDef.type)

        mutableClass.methods.toList().forEach { method ->
            val implementation = method.implementation ?: return@forEach
            val replacementsByIndex = implementation.instructions.mapIndexedNotNull { index, instruction ->
                val literal = instruction.stringValue() ?: return@mapIndexedNotNull null
                findReplacement(literal, replacements)?.let { index to it }
            }

            replacementsByIndex.asReversed().forEach { (index, replacement) ->
                val register = (implementation.instructions[index] as OneRegisterInstruction).registerA
                method.replaceInstruction(
                    index,
                    constantStringInstruction(register, replacement),
                )
                changed++
            }
        }
    }

    return changed
}

/**
 * Replace string literals that are exactly equal to [from] with [to].
 *
 * Unlike [replaceStringConstants], this does not touch longer strings that merely contain
 * [from]. That matters for the Passport account type: action names, permissions and
 * provider authorities share the `com.yandex.passport` prefix but must keep their
 * original values.
 *
 * @return The number of replaced instructions.
 */
internal fun replaceExactStringConstants(from: String, to: String): Int {
    require(from != to) { "The replacement must differ from the original string" }

    var changed = 0
    classDefByStrings(from, StringComparisonType.EQUALS).forEach { classDef ->
        val mutableClass = mutableClassDefBy(classDef.type)

        mutableClass.methods.toList().forEach { method ->
            val implementation = method.implementation ?: return@forEach
            val matchingIndexes = implementation.instructions.mapIndexedNotNull { index, instruction ->
                val literal = (instruction as? ReferenceInstruction)?.reference as? StringReference
                index.takeIf { literal?.string == from }
            }

            matchingIndexes.asReversed().forEach { index ->
                val instruction = implementation.instructions[index]
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, constantStringInstruction(register, to))
                changed++
            }
        }
    }

    // Static field initial values are encoded values, not const-string instructions.
    getAllClassesWithStrings().forEach { classDef ->
        if (classDef.staticFields.none { field ->
                (field.initialValue as? StringEncodedValue)?.value == from
            }
        ) {
            return@forEach
        }

        val mutableClass = mutableClassDefBy(classDef.type)
        mutableClass.staticFields.forEach { field ->
            val value = field.initialValue as? MutableStringEncodedValue ?: return@forEach
            if (value.value == from) {
                value.setValue(to)
                changed++
            }
        }
    }

    return changed
}

/**
 * Replace string literals inside annotations (for example Retrofit `@GET` paths).
 *
 * Instruction-only replacement cannot see these values because annotation values are
 * not `const-string` instructions, so endpoint annotations need their own pass.
 *
 * @return The number of annotation values that were changed.
 */
internal fun replaceAnnotationStrings(
    classType: String,
    vararg replacements: StringReplacement,
): Int {
    require(replacements.isNotEmpty()) { "At least one replacement is required" }

    val mutableClass = mutableClassDefBy(classType)
    var changed = 0

    fun MutableAnnotation.patchElements() {
        elements.forEach { element ->
            val value = element.value as? MutableStringEncodedValue ?: return@forEach
            val replacement = findReplacement(value.value, replacements) ?: return@forEach
            value.setValue(replacement)
            changed++
        }
    }

    mutableClass.annotations.forEach { it.patchElements() }
    mutableClass.methods.forEach { method -> method.annotations.forEach { it.patchElements() } }
    mutableClass.fields.forEach { field -> field.annotations.forEach { it.patchElements() } }

    return changed
}

private fun findReplacement(value: String, replacements: Array<out StringReplacement>): String? {
    // The longest match wins, so "auth/games" does not take over "auth/games_lite".
    return replacements
        .filter { value.contains(it.from) }
        .maxByOrNull { it.from.length }
        ?.let { value.replace(it.from, it.to) }
}

private fun constantStringInstruction(register: Int, value: String): String =
    "const-string/jumbo v$register, ${value.toSmaliStringLiteral()}"

/**
 * Encode a Kotlin string as a smali string literal. The endpoint and header values used
 * here are ASCII, but escaping is kept complete so a future replacement cannot inject
 * an invalid string into the assembled DEX.
 */
private fun String.toSmaliStringLiteral(): String = buildString {
    append('"')
    this@toSmaliStringLiteral.forEach { character ->
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> when {
                character.code < 0x20 || character.code > 0x7e ->
                    append("\\u${character.code.toString(16).padStart(4, '0')}")
                else -> append(character)
            }
        }
    }
    append('"')
}
