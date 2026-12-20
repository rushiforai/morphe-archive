package app.variablenine.patches.archive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/*
 * The entry "Removed" in the menu a community's list is sorted with (SortMenu.java).
 *
 * The app builds that menu from a list of entries and tells the screen what was chosen
 * with an object that holds the chosen entry. Two calls are added: where the menu is
 * made, its list of entries goes to the extension first, which adds one; and where the
 * object for a choice is made, the chosen entry goes to the extension, which remembers
 * whether it was that one.
 *
 * All three classes have other names in every version of Reddit. Two of them say what
 * they are when they are printed, and are found by those words. The menu is found by
 * what it is made from: a screen to show it on, a list, and two entries (the one that
 * is in force and the one to fall back on).
 *
 * Both calls stand at the very start of a constructor, where nothing has happened yet:
 * no register besides the parameters holds anything the code after it could want, so
 * the lowest ones are free to carry the parameters to the call where they lie too high
 * for it. A constructor that catches is left alone, as in ViewerHook.kt.
 *
 * Unlike everything else these patches look for, the menu is not needed for anything
 * else to work. An app in which it is not found, or is not as described here, is
 * patched without the entry, and both calls are added or neither.
 */

private const val OURS = "Lapp/variablenine/archive/"
private const val SORT_MENU = "${OURS}core/SortMenu;"
private const val OPENED = "opened"
private const val CHOSEN = "chosen"

/** What an entry of the menu and a choice say of themselves. */
private const val ENTRY_SAYS = "SortOption(iconAttrResId="
private const val CHOICE_SAYS = "SortSelection(sortOption="

private const val CONTEXT = "Landroid/content/Context;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

/** The two places of the sort menu, found and not yet changed. */
internal class SortMenuPlaces(
    val menu: ClassDef,
    /** The constructor of the menu, and where among its parameters the screen and the entries are. */
    val made: Method,
    val context: Int,
    val entries: Int,
    val choice: ClassDef,
    /** The constructor of a choice. The chosen entry is its first parameter. */
    val chosen: Method,
) {
    /** Adds the two calls, each unless it is there already. @return how many were added */
    fun hook(): Int {
        var added = 0
        val opened = ImmutableMethodReference(SORT_MENU, OPENED, listOf(CONTEXT, "Ljava/util/List;"), "V")
        if (!calls(made, OPENED)) {
            atTheStart(menu, made, opened, listOf(context, entries))
            added++
        }
        val told = ImmutableMethodReference(SORT_MENU, CHOSEN, listOf("Ljava/lang/Object;"), "V")
        if (!calls(chosen, CHOSEN)) {
            atTheStart(choice, chosen, told, listOf(0))
            added++
        }
        return added
    }
}

/**
 * Finds the sort menu. Changes nothing.
 *
 * @return null where this app has no such menu, or one that the calls cannot be added to
 */
internal fun sortMenu(): SortMenuPlaces? {
    val entry = classDefByStrings(ENTRY_SAYS).filterNot { it.type.startsWith(OURS) }.singleOrNull() ?: return null
    val choice = classDefByStrings(CHOICE_SAYS).filterNot { it.type.startsWith(OURS) }.singleOrNull() ?: return null
    val chosen = choice.methods.singleOrNull { it.name == "<init>" } ?: return null
    if (chosen.parameterTypes.firstOrNull()?.toString() != entry.type) return null

    val menus = ArrayList<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(OURS)) return@classDefForEach
        for (method in classDef.methods) {
            if (method.name != "<init>") continue
            val takes = method.parameterTypes.map { it.toString() }
            if (takes.count { it == entry.type } == 2 && takes.count { it == CONTEXT } == 1 &&
                takes.count { it == ARRAY_LIST } == 1
            ) {
                menus += classDef to method
            }
        }
    }
    val (menu, made) = menus.singleOrNull() ?: return null
    val takes = made.parameterTypes.map { it.toString() }
    val places = SortMenuPlaces(menu, made, takes.indexOf(CONTEXT), takes.indexOf(ARRAY_LIST), choice, chosen)
    return if (canBeCalledFrom(made, 2) && canBeCalledFrom(chosen, 1)) places else null
}

/** Whether a method already starts with the call. */
private fun calls(method: Method, name: String): Boolean =
    method.implementation?.instructions?.take(3)?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is MethodReference && reference.definingClass == SORT_MENU && reference.name == name
    } == true

/** Registers a method has to work with, below the object and the parameters. */
private fun toSpare(method: Method): Int =
    method.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(method)

/** The register the parameter at a position arrives in. The object itself comes first. */
private fun registerOf(method: Method, parameter: Int): Int {
    var register = toSpare(method) + 1
    method.parameterTypes.take(parameter).forEach { type ->
        register += if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
    return register
}

/**
 * Whether a call that hands over some of a constructor's parameters can stand at its
 * start: the constructor has code and catches nothing, and the parameters lie where a
 * call can take them from, or there are registers to bring them there.
 */
private fun canBeCalledFrom(method: Method, handedOver: Int): Boolean {
    val implementation = method.implementation ?: return false
    if (implementation.tryBlocks.isNotEmpty()) return false
    val highest = implementation.registerCount - 1
    return highest <= 15 || toSpare(method) >= handedOver
}

private fun atTheStart(classDef: ClassDef, method: Method, target: MethodReference, parameters: List<Int>) {
    val mutable = mutableClassDefBy(classDef).methods.first { MethodUtil.methodSignaturesMatch(it, method) }
    val from = parameters.map { registerOf(method, it) }
    val call = ArrayList<BuilderInstruction>()
    val registers = if (from.all { it <= 15 }) {
        from
    } else {
        // Too high for a call. At the start of a method the lowest registers hold nothing yet.
        from.forEachIndexed { i, register -> call += BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, i, register) }
        from.indices.toList()
    }
    call += BuilderInstruction35c(
        Opcode.INVOKE_STATIC, registers.size, registers[0], registers.getOrElse(1) { 0 }, 0, 0, 0, target,
    )
    call.forEachIndexed { i, instruction -> mutable.addInstruction(i, instruction) }
}
