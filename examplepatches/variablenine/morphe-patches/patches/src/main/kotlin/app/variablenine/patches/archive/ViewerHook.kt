package app.variablenine.patches.archive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/*
 * Reddit lists the mature posts of a profile only for somebody who has mature content
 * switched on, and what this patch adds to such a list has to keep to that. So the
 * extension asks the app, the way the app's own screens ask: with one method of the
 * object that keeps the settings of the account (Viewer.java). Whatever changes that
 * method's answer is followed without knowing about it, another patch included.
 *
 * Reddit's build renames that class and that method with every version. What it cannot
 * rename is what the method does: it reads the setting under the name the app stores it
 * by when browsing anonymously, and otherwise asks the account's preferences, a class
 * whose names are kept because the app reads them from Reddit's answers by name. A
 * method that takes nothing, returns yes or no and does both is the one. If the app has
 * no such method, or two, the patch is not applied: a guess here would show mature
 * content to somebody who is not to see it, or keep it from everybody without a word.
 *
 * The object itself is not to be had by asking. The app makes it where it needs it,
 * anew whenever another account is used. So the code that makes it is changed: where a
 * constructor of that class returns, it first hands the new object to the extension,
 * together with the name of the method.
 *
 * That is a change to code of the app, and it is made only where it can be shown to be
 * sound, from the constructor alone:
 *
 *  - Nothing in the constructor writes to the register the new object arrives in. Then
 *    that register holds the object wherever the constructor returns. Reddit's build
 *    reuses registers freely, this one too (it does in the method that is asked), so
 *    this is looked at and not assumed.
 *  - Where a method returns, nothing in its registers is needed any more. The two lowest
 *    are used for the call. For that there have to be two.
 *  - The constructor catches nothing. Code that catches can be reached from any
 *    instruction that may throw, with the registers as they are there, and a call is
 *    such an instruction. Without it there is no such code to disturb.
 *
 * A constructor that is not like this is not changed, and neither is the app.
 */

private const val OURS = "Lapp/variablenine/archive/"
private const val VIEWER = "Lapp/variablenine/archive/core/Viewer;"
private const val REPORT = "keeper"

/** The name under which the app stores the setting for somebody who browses anonymously. */
private const val STORED_AS = "nsfw_over18_enabled"

/** The account's preferences as Reddit sends them. The app reads them by these names, so they are kept. */
private const val PREFERENCES = "Lcom/reddit/domain/model/AccountPreferences;"
private const val PREFERENCE = "getOver18"

private const val NOT_APPLIED = "so the patch was not applied. It needs an update."

/** The app's keeper of settings, as found in the app at hand. */
internal class SettingsKeeper(
    /** The class, by the name this version of the app gives it. */
    val type: String,
    /** Its method that says whether mature content is shown. */
    val getter: String,
    private val classDef: ClassDef,
    /** The constructors that do not report yet. */
    private val unreported: List<Method>,
) {
    /**
     * Makes the constructors hand every object they make to the extension.
     *
     * @return how many constructors were changed. None, if the app was patched before.
     */
    fun report(): Int {
        if (unreported.isEmpty()) return 0
        val mutable = mutableClassDefBy(classDef)
        for (constructor in unreported) {
            val method = mutable.methods.first { MethodUtil.methodSignaturesMatch(it, constructor) }
            val made = thisRegister(method)
            val returns = method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            // From the last one, so that the ones before it stay where they were counted.
            for (index in returns.asReversed()) {
                val call = ArrayList<BuilderInstruction>()
                if (made != 0) call += BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, made)
                call += BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(getter))
                call += BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0,
                    ImmutableMethodReference(VIEWER, REPORT, listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V"),
                )
                call += BuilderInstruction10x(Opcode.RETURN_VOID)
                // In place of the return, so that whatever jumps to the return arrives at the call.
                method.replaceInstruction(index, call.first())
                call.drop(1).forEachIndexed { i, instruction -> method.addInstruction(index + 1 + i, instruction) }
            }
        }
        return unreported.size
    }
}

/**
 * Finds the app's keeper of settings and makes sure its constructors can be changed.
 * Changes nothing.
 *
 * @throws PatchException if this is an app the patch cannot ask
 */
internal fun settingsKeeper(): SettingsKeeper {
    val found = ArrayList<Pair<ClassDef, Method>>()
    for (classDef in classDefByStrings(STORED_AS)) {
        if (classDef.type.startsWith(OURS)) continue
        for (method in classDef.methods) {
            if (saysWhetherMatureIsShown(method)) found += classDef to method
        }
    }
    if (found.isEmpty()) {
        throw PatchException(
            "This version of Reddit does not keep its setting for mature content where the versions this " +
                "patch was written for keep it, $NOT_APPLIED",
        )
    }
    if (found.size > 1) {
        throw PatchException(
            "This version of Reddit has more than one place that says whether mature content is shown (" +
                found.joinToString(", ") { (classDef, method) -> name(classDef.type) + "." + method.name } +
                "), and the patch cannot tell which one the app goes by, $NOT_APPLIED",
        )
    }
    val (classDef, getter) = found.single()

    val constructors = classDef.directMethods.filter { it.name == "<init>" }
    if (constructors.isEmpty()) throw unknown(classDef, "nothing in the app makes it")
    val unreported = constructors.filterNot(::reports)
    for (constructor in unreported) {
        val implementation = constructor.implementation
            ?: throw unknown(classDef, "one of its constructors has no code")
        if (implementation.tryBlocks.isNotEmpty()) throw unknown(classDef, "one of its constructors catches errors")
        if (implementation.registerCount < 2) throw unknown(classDef, "one of its constructors has a single register")
        val made = thisRegister(constructor)
        if (made < 0) throw unknown(classDef, "one of its constructors has fewer registers than parameters")
        if (implementation.instructions.any { writes(it, made) }) {
            throw unknown(classDef, "one of its constructors reuses the register of the object it makes")
        }
        if (implementation.instructions.none { it.opcode == Opcode.RETURN_VOID }) {
            throw unknown(classDef, "one of its constructors never returns")
        }
    }
    return SettingsKeeper(classDef.type, getter.name, classDef, unreported)
}

private fun unknown(classDef: ClassDef, why: String) = PatchException(
    "The part of this version of Reddit that keeps the setting for mature content (${name(classDef.type)}) is " +
        "built in a way this patch does not know: $why, $NOT_APPLIED",
)

/** A class name the way people write one. */
private fun name(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')

/**
 * Whether a method is the one the app asks before it shows anything mature: it takes
 * nothing, returns yes or no, and has both the name the setting is stored by and a call
 * to the account's preferences.
 */
private fun saysWhetherMatureIsShown(method: Method): Boolean {
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
    val instructions = method.implementation?.instructions ?: return false
    var stored = false
    var asked = false
    for (instruction in instructions) {
        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
            is StringReference -> if (reference.string == STORED_AS) stored = true
            is MethodReference -> if (
                reference.definingClass == PREFERENCES && reference.name == PREFERENCE &&
                reference.parameterTypes.isEmpty() && reference.returnType == "Z"
            ) asked = true
        }
    }
    return stored && asked
}

/** Whether a constructor hands what it makes to the extension already: an app that was patched before. */
private fun reports(constructor: Method): Boolean =
    constructor.implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is MethodReference && reference.definingClass == VIEWER && reference.name == REPORT
    } ?: false

/** The register in which a method that is not static finds the object it was called on. */
internal fun thisRegister(method: Method): Int =
    method.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(method)

/** Whether an instruction puts something into a register, or may: a wide value takes the next one as well. */
internal fun writes(instruction: Instruction, register: Int): Boolean {
    val opcode = instruction.opcode
    if (!opcode.setsRegister() && !opcode.setsWideRegister()) return false
    // Every instruction that sets a register names it first. One that does not is not known here.
    val first = (instruction as? OneRegisterInstruction)?.registerA ?: return true
    return first == register || (opcode.setsWideRegister() && first + 1 == register)
}
