package app.jofslash.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * The methods of [classType] (as "Lcom/example/...;") that [matches] picks. Throws when the class or
 * every such method is gone, so a changed app fails loudly instead of being patched halfway.
 */
internal fun BytecodePatchContext.methodsWhere(
    classType: String,
    what: String,
    matches: (MutableMethod) -> Boolean,
): List<MutableMethod> {
    val classDef = mutableClassDefByOrNull(classType)
        ?: throw PatchException("Couldn't find the class $classType")
    val methods = classDef.methods.filter(matches)
    if (methods.isEmpty()) throw PatchException("Couldn't find $classType->$what")
    return methods
}

/** The methods of [classType] called [name], optionally only those with these [parameters]. */
internal fun BytecodePatchContext.methodsOf(
    classType: String,
    name: String,
    parameters: List<String>? = null,
): List<MutableMethod> = methodsWhere(classType, name) { method ->
    method.name == name && (parameters == null || method.parameterTypes.map { it.toString() } == parameters)
}

/** The one method of [classType] called [name]; see [methodsOf]. */
internal fun BytecodePatchContext.methodOf(
    classType: String,
    name: String,
    parameters: List<String>? = null,
): MutableMethod {
    val methods = methodsOf(classType, name, parameters)
    if (methods.size != 1) throw PatchException("Expected one $classType->$name, found ${methods.size}")
    return methods.single()
}

/** Whether the app has a class [classType] (as "Lcom/example/...;"), without making it mutable. */
internal fun BytecodePatchContext.hasClass(classType: String): Boolean {
    var found = false
    classDefForEach { if (it.type == classType) found = true }
    return found
}

/**
 * The first of [classTypes] that the app has: for a class that a newer app version moved to another
 * package. Throws unless the app has one of them.
 */
internal fun BytecodePatchContext.firstClassOf(vararg classTypes: String): String {
    val present = mutableSetOf<String>()
    classDefForEach { if (it.type in classTypes) present += it.type }
    return classTypes.firstOrNull { it in present }
        ?: throw PatchException("Couldn't find any of the classes ${classTypes.joinToString()}")
}

/**
 * The one method [name] with these [parameters] of [classType], or, when R8 merged that class into
 * another one in a newer app version, the one method with this name and these parameters anywhere
 * in the app. Throws unless exactly one is found.
 */
internal fun BytecodePatchContext.methodOfOrMoved(
    classType: String,
    name: String,
    parameters: List<String>,
): MutableMethod {
    if (hasClass(classType)) return methodOf(classType, name, parameters)
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.name == name && it.parameterTypes.map { p -> p.toString() } == parameters }) {
            owners += classDef
        }
    }
    if (owners.size != 1) {
        throw PatchException("Couldn't find $classType, and ${owners.size} classes have $name instead of one")
    }
    return methodOf(owners.single().type, name, parameters)
}

/**
 * The getters of [classType] that only read its field [fieldName] (iget-object, return-object):
 * how a field renamed by R8 is still reached when its getter keeps a known name pattern.
 */
internal fun BytecodePatchContext.fieldGettersOf(classType: String, fieldName: String): List<MutableMethod> {
    val classDef = mutableClassDefByOrNull(classType)
        ?: throw PatchException("Couldn't find the class $classType")
    val getters = classDef.methods.filter { method ->
        if (method.parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(method.accessFlags)) return@filter false
        val instructions = method.implementation?.instructions?.toList() ?: return@filter false
        if (instructions.size != 2) return@filter false
        val read = instructions[0]
        read.opcode == Opcode.IGET_OBJECT &&
                ((read as ReferenceInstruction).reference as FieldReference).name == fieldName &&
                instructions[1].opcode == Opcode.RETURN_OBJECT
    }
    if (getters.isEmpty()) throw PatchException("Couldn't find a getter of $classType->$fieldName")
    return getters
}

/** Makes the method return at once: void methods just return, others return null, false or 0. */
internal fun MutableMethod.returnEarly() {
    val smali = when (returnType) {
        "V" -> "return-void"
        "Z", "B", "S", "C", "I", "F" -> "const/4 v0, 0x0\nreturn v0"
        "J", "D" -> "const-wide/16 v0, 0x0\nreturn-wide v0"
        else -> "const/4 v0, 0x0\nreturn-object v0"
    }
    addInstructions(0, smali)
}

/**
 * Makes a Kotlin suspend method (Java return type Object) complete at once with Unit, so the
 * coroutine finishes right away and does nothing. Safer than returning null for a suspend fun whose
 * result is Unit: the caller gets a real Unit instead of a null that a checkcast could reject.
 */
internal fun MutableMethod.returnUnit() {
    if (returnType != "Ljava/lang/Object;") {
        throw PatchException("$definingClass->$name doesn't return Object (not a suspend Unit method)")
    }
    addInstructions(0, "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0")
}

/** Makes a method that returns an int always return [value]. */
internal fun MutableMethod.returnInt(value: Int) {
    if (returnType != "I") throw PatchException("$definingClass->$name doesn't return an int")
    addInstructions(0, "const/4 v0, 0x${value.toString(16)}\nreturn v0")
}

/** Makes a method that returns a boolean always return [value]. */
internal fun MutableMethod.returnBoolean(value: Boolean) {
    if (returnType != "Z") throw PatchException("$definingClass->$name doesn't return a boolean")
    addInstructions(0, "const/4 v0, ${if (value) "0x1" else "0x0"}\nreturn v0")
}

/** Whether this method is static. */
internal fun MutableMethod.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)

/**
 * Throws unless the method has at least [count] registers that aren't parameters, so code added at
 * its start can use v0 .. v(count - 1) without overwriting a parameter.
 */
internal fun MutableMethod.requireLocalRegisters(count: Int) {
    val implementation = implementation ?: throw PatchException("$definingClass->$name has no code")
    val parameterRegisters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
            if (isStatic()) 0 else 1
    if (implementation.registerCount - parameterRegisters < count) {
        throw PatchException("$definingClass->$name has fewer than $count free registers")
    }
}

/** Sets the boolean parameter number [index] (0 is the first, not counting this) to false at the start. */
internal fun MutableMethod.clearBooleanParameter(index: Int) {
    if (parameterTypes.getOrNull(index)?.toString() != "Z") {
        throw PatchException("$definingClass->$name: parameter $index isn't a boolean")
    }
    // p0 is this in an instance method, so the parameters start at p1 there.
    val static = AccessFlags.STATIC.isSet(accessFlags)
    val register = index + if (static) 0 else 1
    // Every earlier parameter here takes one register (no long or double before it).
    if (parameterTypes.take(index).any { it.toString() == "J" || it.toString() == "D" }) {
        throw PatchException("$definingClass->$name: a wide parameter comes before parameter $index")
    }
    addInstructions(0, "const/16 p$register, 0x0")
}
