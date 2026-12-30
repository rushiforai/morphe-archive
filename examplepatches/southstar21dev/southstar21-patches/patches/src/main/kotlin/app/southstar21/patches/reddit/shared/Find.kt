package app.southstar21.patches.reddit.shared

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Finding Reddit's obfuscated code. Everything here finds exactly one thing or stops the patch run and
 * says what it was looking for: a hook in the wrong place, or one left out without a word, would only show
 * once the app runs.
 */

internal const val OBJECT = "Ljava/lang/Object;"
internal const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
internal const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
internal const val FUNCTION2 = "Lkotlin/jvm/functions/Function2;"

/** The only one there is, or a failed patch run that names [what] was looked for. */
internal fun <T> Collection<T>.theOnly(what: String): T = singleOrNull() ?: throw PatchException(
    "Reddit changed: expected one $what, found $size. This version of Reddit isn't supported.",
)

/** What must be there, or a failed patch run that names [what] is missing. */
internal fun <T : Any> T?.orChanged(what: String): T = this ?: throw PatchException("Reddit changed: $what isn't there. This version of Reddit isn't supported.")

/** The only class holding the string [text], and matching [filter]. */
context(patchContext: BytecodePatchContext)
internal fun classWithString(text: String, filter: (ClassDef) -> Boolean = { true }): ClassDef = patchContext.classDefByStrings(text, StringComparisonType.EQUALS).distinctBy { it.type }.filter(filter)
    .theOnly("class with \"$text\"")

/** The class of [type], which something found earlier refers to. */
context(patchContext: BytecodePatchContext)
internal fun classOf(type: String): ClassDef = patchContext.classDefByOrNull(type).orChanged("class $type")

/** The only method of this class matching [filter]. Those Morphe Patches add to Reddit's classes don't count. */
internal fun ClassDef.method(what: String, filter: (Method) -> Boolean): Method = methods.filter { !it.name.startsWith("patch_") && filter(it) }.theOnly("$what in $type")

/** The only instance field of [fieldType]. */
internal fun ClassDef.fieldOfType(fieldType: String): Field = instanceFields.filter { it.type == fieldType }.theOnly("$fieldType field in $type")

internal val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)

internal val Method.parameters1 get() = parameterTypes.map { it.toString() }

internal fun Method.takes(vararg types: String) = parameters1 == types.toList()

internal val Method.code: List<Instruction> get() = instructions.toList()

internal val Instruction.string get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal val Instruction.field get() = (this as? ReferenceInstruction)?.reference as? FieldReference

internal val Instruction.call get() = (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Method.hasString(text: String) = implementation != null && code.any { it.string == text }

internal fun ClassDef.toStringCode(): List<Instruction> = method("toString") { it.name == "toString" && it.parameterTypes.isEmpty() }.code

/** The class this instruction makes one of. */
internal val Instruction.made
    get() = if (opcode == Opcode.NEW_INSTANCE) (this as ReferenceInstruction).reference.toString() else null

/** Whether this method makes a [type]. */
internal fun Method.makes(type: String) = implementation != null && code.any { it.made == type }

/** The method as the patcher can change it. */
context(patchContext: BytecodePatchContext)
internal fun mutable(method: Method): MutableMethod = patchContext.mutableClassDefBy(method.definingClass).methods
    .filter { it.name == method.name && it.parameters1 == method.parameters1 && it.returnType == method.returnType }
    .theOnly("method $method")
