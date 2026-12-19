package app.variablenine.patches.archive

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * The app reads Reddit's answers with code that is made by a tool from Reddit's own
 * description of those answers, and that code is strict: if one row lacks one field the
 * code insists on, the whole page fails, Reddit's own rows included. This patch puts rows
 * of its own into such pages. Which fields are insisted on changes from one version of
 * the app to the next, so a patch that was right for one version can make a profile show
 * an error in a later one.
 *
 * Whether the app at hand is such a later one can be read off its code, here, while
 * patching, where saying no costs nothing. The code that reads one kind of object has a
 * fixed form:
 *
 *  - a list of the field names, put together when the class is first used
 *    (const-string instructions in its static initialiser), and
 *  - for every field it insists on, the name of the field handed to a method that
 *    reports it as missing (a const-string directly followed by an invoke-static that
 *    takes the reader and that string and returns nothing).
 *
 * What is written is listed in the extension (Written.java), part by part, read from
 * there and compared.
 *
 * The check only ever says no on evidence. Reading code that cannot be found, because
 * the app's build put it together differently, says nothing, and the patch is applied.
 * Not every kind of change shows this way either: a field whose type changed does not.
 */

private const val OURS = "Lapp/variablenine/archive/"
private const val WRITTEN = "Lapp/variablenine/archive/gql/Written;"

/** One line of the extension's list. */
internal class Kind(
    /** What `__typename` calls it. */
    val name: String,
    /** The field names by which the code that reads it is recognised. */
    val foundBy: Set<String>,
    /** The fields this patch writes it with. */
    val written: Set<String>,
)

/** What the app's code says about one line of the list. */
internal class Reading(
    val kind: Kind,
    /** How many pieces of code in the app read this kind and insist on something. */
    val readers: Int,
    /**
     * Fields that the app insists on and this patch does not write, from the reader
     * that asks for the least. Empty: at least one reader is content with what is written.
     */
    val lacking: List<String>,
)

internal class RowCheck(
    val readings: List<Reading>,
    /** Why this app cannot be patched, in words. Empty: nothing was found against it. */
    val problems: List<String>,
)

/**
 * @param part       the part of the extension a patch stands for, as the extension's list names it
 * @param operations the names under which the app asks for what that part changes
 */
internal fun checkRows(part: String, operations: List<String>): RowCheck {
    val problems = ArrayList<String>()

    // An app that asks under other names never gets to this patch's code. The patch
    // would be applied and do nothing, without a word.
    for (operation in operations) {
        if (classDefByStrings(operation).none { !it.type.startsWith(OURS) }) {
            problems += "it no longer asks for a list named $operation"
        }
    }

    val kinds = kinds(part)
    if (kinds.isEmpty()) problems += "the patch's own list of what it writes is missing"

    val readings = kinds.map { kind ->
        // Classes that mention the first name anywhere, from the patcher's index of strings.
        // Of those, the ones whose list of field names has all the names.
        val readers = classDefByStrings(kind.foundBy.first())
            .filter { !it.type.startsWith(OURS) }
            .filter { classDef -> names(classDef).containsAll(kind.foundBy) }
            .map(::insistedOn)
            .filter { it.isNotEmpty() }
        val lacking = readers.map { insisted -> (insisted - kind.written).sorted() }
        // Two pieces of code can read things that go by the same field names. As long as
        // one of them is content, that one is taken to be the reader of this patch's rows.
        val least = if (lacking.isEmpty() || lacking.any { it.isEmpty() }) emptyList() else lacking.minBy { it.size }
        if (least.isNotEmpty()) {
            problems += "it insists on ${least.joinToString(", ")} in a ${kind.name}"
        }
        Reading(kind, readers.size, least)
    }
    return RowCheck(readings, problems)
}

/** The lines of the extension's list for one part, read from the extension as it is part of the app by now. */
private fun kinds(part: String): List<Kind> {
    val list = classDefByOrNull(WRITTEN) ?: return emptyList()
    return names(list).mapNotNull { line ->
        val parts = line.split(" | ")
        if (parts.size != 4 || parts[0].trim() != part) return@mapNotNull null
        fun words(text: String) = text.split(' ').filter { it.isNotEmpty() }.toCollection(LinkedHashSet())
        val foundBy = words(parts[2])
        if (foundBy.isEmpty()) null else Kind(parts[1].trim(), foundBy, words(parts[3]))
    }
}

/** The texts a class puts together when it is first used. */
private fun names(classDef: ClassDef): List<String> {
    val initialiser = classDef.directMethods.firstOrNull { it.name == "<clinit>" } ?: return emptyList()
    return initialiser.implementation?.instructions?.mapNotNull(::text) ?: emptyList()
}

private fun text(instruction: Any): String? {
    val reference = (instruction as? ReferenceInstruction)?.reference
    return (reference as? StringReference)?.string
}

/** The fields whose absence the class reports. */
private fun insistedOn(classDef: ClassDef): Set<String> {
    val out = LinkedHashSet<String>()
    for (method in classDef.methods) out += insistedOn(method)
    return out
}

private fun insistedOn(method: Method): Set<String> {
    val instructions = method.implementation?.instructions?.toList() ?: return emptySet()
    val out = LinkedHashSet<String>()
    for (i in 0 until instructions.size - 1) {
        val name = text(instructions[i]) ?: continue
        val call = instructions[i + 1]
        if (call.opcode != Opcode.INVOKE_STATIC || call !is FiveRegisterInstruction || call.registerCount != 2) continue
        val target = (call as ReferenceInstruction).reference as? MethodReference ?: continue
        val parameters = target.parameterTypes.map { it.toString() }
        if (target.returnType != "V" || parameters.size != 2 || parameters[1] != "Ljava/lang/String;") continue
        // Kotlin's own checks of a method's arguments have this form as well. They take any object.
        if (!parameters[0].startsWith("L") || parameters[0].startsWith("Ljava/")) continue
        // The text has to be what is handed over, not something that happens to stand in front.
        if ((instructions[i] as? OneRegisterInstruction)?.registerA != call.registerD) continue
        out += name
    }
    return out
}
