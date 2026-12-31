package io.github.slyakotdev.patches.cbcgem.shared

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * CBC Gem's class and method names are obfuscated and change with every release, but each class
 * still says which source file it came from (`TierHelper.kt`). The patches find code through that
 * name plus the shape of the method, so they normally survive an app update.
 */

private var classesBySource: Map<String, List<String>> = emptyMap()

/** Lists the app's classes by source file. Every patch that uses the functions below depends on it. */
internal val appCodePatch = patch(description = "Finds CBC Gem's code by source file.") {
    execute {
        val found = HashMap<String, MutableList<String>>()
        classDefForEach { classDef -> classDef.sourceFile?.let { found.getOrPut(it) { ArrayList(1) } += classDef.type } }
        classesBySource = found
    }
    finalize { classesBySource = emptyMap() }
}

private fun <T> List<T>.only(what: String, source: String): T = singleOrNull()
    ?: error("Could not locate $what in this CBC Gem version ($size matches in $source)")

/** Every class compiled from [source], nested ones included. */
internal fun classesFrom(source: String): List<ClassDef> = classesBySource[source].orEmpty().map { classDefBy(it) }

/** The one class from [source] that satisfies [match]. */
internal fun classFrom(source: String, what: String = source, match: ClassDef.() -> Boolean = { true }): ClassDef =
    classesFrom(source).filter(match).only(what, source)

internal val String.isTopLevel get() = '$' !in this

/** Type of the one class from [source] that is not nested in another. */
internal fun typeFrom(source: String): String = classFrom(source) { type.isTopLevel }.type

internal fun String.isFrom(source: String) = this in classesBySource[source].orEmpty()

/** Whether this is the Android TV app, which has other screens and another player than the phone app. */
internal val isTvApp get() = classesBySource.containsKey("VideoActivityTv.kt")

/** The one method in [source] that satisfies [match]. Compiler-generated accessors are ignored. */
internal fun methodFrom(source: String, what: String, match: Method.() -> Boolean): MutableMethod =
    classesFrom(source).flatMap { it.methods }
        .filter { !AccessFlags.SYNTHETIC.isSet(it.accessFlags) && it.match() }
        .only(what, source).mutable()

/** The one method of the class [type] (whose name is not obfuscated) that satisfies [match]. */
internal fun methodOf(type: String, what: String, match: Method.() -> Boolean): MutableMethod =
    classDefBy(type).methods.filter { it.match() }.only(what, type).mutable()

internal fun Method.mutable(): MutableMethod {
    val args = this.args
    return mutableClassDefBy(definingClass).methods.single { method ->
        method.name == name && method.returnType == returnType && method.args == args
    }
}

// region Describing a method

internal val Method.args get() = parameterTypes.map { it.toString() }
internal val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)
internal val Method.isPrivate get() = AccessFlags.PRIVATE.isSet(accessFlags)
internal val Method.instructionList get() = implementation?.instructions?.toList().orEmpty()
internal val Method.isConstructor get() = name.startsWith("<")

private val Method.references
    get() = instructionList.asSequence().mapNotNull { (it as? ReferenceInstruction)?.reference }
internal val Method.calls get() = references.filterIsInstance<MethodReference>()
internal val Method.fieldUses get() = references.filterIsInstance<FieldReference>()
internal val Method.strings get() = references.filterIsInstance<StringReference>().map { it.string }

internal fun Method.hasLiteral(value: Long) =
    instructionList.any { (it as? WideLiteralInstruction)?.wideLiteral == value }

internal fun MethodReference.takes(vararg types: String) = parameterTypes.map { it.toString() } == types.toList()

// endregion
