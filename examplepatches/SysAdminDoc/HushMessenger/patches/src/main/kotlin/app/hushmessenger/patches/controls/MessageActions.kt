package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The order of the actions you get by holding a message, and which ones show (#144). Messenger builds the whole list
 * for the held message in one method, then cuts it into the row under the message (the first few plus More) and the
 * More sheet's list. The extension reorders the whole list just before that cut, so both parts follow the saved order.
 * The More sheet sorts its list again when Messenger's own sheet order is on, so the extension puts its order back there.
 *
 * Messenger makes More only when the list doesn't fit the row, and then More takes at least two actions. A voice message's
 * Save and Copy transcript rows live only in the More sheet, so when they'd show and everything fits, the extension adds
 * copies of the last action and the row is cut one past the real ones; the sheet drops the copies as it reads its list
 * (#428).
 */
internal const val MESSAGE_ACTIONS = "message_actions"
internal const val MESSAGE_ACTIONS_MORE = "message_actions_more"
internal const val MESSAGE_ACTIONS_HOST = "Lapp/hushmessenger/extension/MessageActions;"
internal const val MESSAGE_ACTIONS_ARRANGE = "$MESSAGE_ACTIONS_HOST->arrange(Ljava/util/List;II)Ljava/util/List;"
internal const val MESSAGE_ACTIONS_HOLD = "$MESSAGE_ACTIONS_HOST->hold(Ljava/lang/Object;)V"
internal const val MESSAGE_ACTIONS_WIDTH = "$MESSAGE_ACTIONS_HOST->width(Ljava/util/List;I)I"
internal const val MESSAGE_ACTIONS_SHEET = "$MESSAGE_ACTIONS_HOST->sheet(Ljava/util/List;)Ljava/util/List;"
internal const val MESSAGE_ACTIONS_REORDER = "$MESSAGE_ACTIONS_HOST->more(Ljava/util/List;Ljava/util/List;)Ljava/util/List;"

/** The key the held message's action list is logged under, which only the method that builds it names. */
internal const val MESSAGE_ACTIONS_MARK = "menuItems"
private const val ACTIONS_COPY = "Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;"
private const val ACTIONS_LIST = "Lcom/google/common/collect/ImmutableList;"
private const val ACTIONS_LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"
/** What the sorted list's static build takes: 591's arm64 adds the last items first, its armeabi-v7a hands them in too. */
private val ACTIONS_LIST_BUILDS = setOf(listOf(ACTIONS_LIST_BUILDER), listOf(ACTIONS_LIST_BUILDER, "Ljava/lang/Iterable;"))
private const val ACTIONS_ENUM_MAP = "Ljava/util/EnumMap;"
private val ACTIONS_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
/** Where a straight path ends: nothing falls through past these. */
private val ACTIONS_PATH_ENDS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.RETURN, Opcode.RETURN_VOID, Opcode.RETURN_OBJECT,
    Opcode.RETURN_WIDE, Opcode.THROW)

private fun Instruction.actionRef() = (this as? ReferenceInstruction)?.reference
private fun Instruction.actionField() = actionRef() as? FieldReference
private fun Instruction.actionCall() = actionRef() as? MethodReference
private fun Instruction.actionString() = (actionRef() as? StringReference)?.string
private fun Method.actionCode() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.actionArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.actionWrites(register: Int) = this is OneRegisterInstruction &&
    (opcode.setsRegister() && registerA == register || opcode.setsWideRegister() && registerA + 1 == register)
private fun Instruction.actionMoveSource(): Int? = if (opcode in ACTIONS_MOVES) (this as TwoRegisterInstruction).registerB else null

/** Whether any try block covers the instruction at [index], since a handler there could read a register the hook uses. */
private fun Method.actionCovered(index: Int): Boolean {
    val address = actionCode().take(index).sumOf { it.codeUnits }
    return implementation!!.tryBlocks.any { address >= it.startCodeAddress && address < it.startCodeAddress + it.codeUnitCount }
}

private class ActionsBarSite(val at: Int, val list: Int, val scratch: Int, val max: Int, val held: Int, val sizeCall: String,
    val sizeOnInterface: Boolean, val rowCall: String, val sentCall: String)

/**
 * The method that builds a held message's actions: an instance method of (held message, EnumMap) that names
 * [MESSAGE_ACTIONS_MARK]. Its only copy that's measured right away is the full list just before the cut: copyOf, its
 * result, its size, and a compare against how many fit in the row. The size's result register is free at the size call,
 * the held message is still in its parameter register, and the message's own sent flag is the boolean read off it as
 * held.row().call(), the row getter declared on the held message's own type. 586 cast the message to its row type and
 * read a field instead. What the size is compared against is how many fit in the row, and past the compare 591 reads it
 * only to cut the row and to tell the row how many it holds, so the hook can lower it for a list it padded.
 */
private fun Method.actionsBarSite(): ActionsBarSite? {
    if (AccessFlags.STATIC.isSet(accessFlags) || !returnType.startsWith("L") || parameterTypes.size != 2 ||
        parameterTypes[1].toString() != ACTIONS_ENUM_MAP) return null
    val code = actionCode()
    if (code.none { it.actionString() == MESSAGE_ACTIONS_MARK }) return null
    val copy = code.indices.singleOrNull { i ->
        code[i].actionRef()?.toString() == ACTIONS_COPY && code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            code.getOrNull(i + 2)?.actionCall()?.let { it.name == "size" && it.returnType == "I" && it.parameterTypes.isEmpty() } == true
    } ?: return null
    val list = (code[copy + 1] as OneRegisterInstruction).registerA
    val at = copy + 2
    val size = code[at]
    if (size.opcode != Opcode.INVOKE_VIRTUAL && size.opcode != Opcode.INVOKE_INTERFACE || size.actionArgs() != listOf(list)) return null
    val result = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction ?: return null
    val scratch = result.registerA
    val compare = code.getOrNull(at + 2) as? TwoRegisterInstruction ?: return null
    if (code[at + 2].opcode != Opcode.IF_LE || compare.registerA != scratch) return null
    val max = compare.registerB
    if (list > 15 || scratch > 15 || max > 15 || setOf(list, scratch, max).size != 3 || actionCovered(at)) return null
    val held = parameterRegister(1)
    if (held == max || code.any { it.actionWrites(held) }) return null

    // The held message itself, or a copy of it made straight from its parameter or from one earlier copy of it.
    fun holdsHeld(register: Int, at: Int, hops: Int = 2): Boolean {
        if (register == held) return true
        val first = code.indices.firstOrNull { code[it].actionWrites(register) } ?: return false
        val source = code[first].actionMoveSource() ?: return false
        return first < at && hops > 0 && holdsHeld(source, first, hops - 1)
    }
    val heldType = parameterTypes[0].toString()
    // 587 asked the row for the flag straight away. 588 asks for the row once at the top and asks it for the flag a few
    // instructions on, so the ask is the first such call down the straight path from the row's result, before anything
    // writes over that register.
    val reads = code.indices.mapNotNull { j ->
        if (j + 1 >= code.size || code[j].opcode != Opcode.INVOKE_INTERFACE) return@mapNotNull null
        val row = code[j].actionCall()
        val args = code[j].actionArgs()
        if (row?.definingClass != heldType || row.parameterTypes.isNotEmpty() || !row.returnType.startsWith("L") || args.size != 1 ||
            !holdsHeld(args[0], j) || code[j + 1].opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val model = (code[j + 1] as OneRegisterInstruction).registerA
        for (k in j + 2 until code.size - 1) {
            val call = code[k].actionCall()
            if (code[k].opcode == Opcode.INVOKE_INTERFACE && code[k].actionArgs() == listOf(model) && call?.definingClass == row.returnType &&
                call.returnType == "Z" && call.parameterTypes.isEmpty()) {
                return@mapNotNull if (code[k + 1].opcode == Opcode.MOVE_RESULT) row.toString() to call.toString() else null
            }
            if (code[k].actionWrites(model) || code[k].opcode in ACTIONS_PATH_ENDS) return@mapNotNull null
        }
        null
    }
    val sent = reads.distinct().singleOrNull() ?: return null
    return ActionsBarSite(at, list, scratch, max, held, size.actionRef().toString(), size.opcode == Opcode.INVOKE_INTERFACE, sent.first, sent.second)
}

private class ActionsMoreSite(val read: Int, val at: Int, val list: Int, val scratch: Int, val sheet: Int, val field: String)

/**
 * The held message's More sheet, the one method that names [MORE_SHEET_TAG]. It reads the list it was handed off its
 * own ImmutableList field, then either sorts it into a new list or goes straight on. Both ways meet at the new row
 * builder, right after the sorted list's result, and only the skip lands there by a branch. The sort adds everything to
 * one list builder and hands it to a static `build(builder)`, which on armeabi-v7a takes the last items along with it,
 * `build(builder, rest)`. The row builder's register is free before it's made, and the register the field was read
 * through still holds the sheet there, so the handed list can be read again. Nothing jumps between the read and its
 * branch, so the list can be swapped there for both ways on.
 */
private fun Method.actionsMoreSite(): ActionsMoreSite? {
    if (!isMoreSheetShape()) return null
    val code = actionCode()
    if (code.none { it.actionString() == MORE_SHEET_TAG }) return null
    val reads = code.indices.filter {
        code[it].opcode == Opcode.IGET_OBJECT && code[it].actionField()?.definingClass == definingClass && code[it].actionField()?.type == ACTIONS_LIST
    }
    if (reads.isEmpty() || reads.map { code[it].actionRef().toString() }.distinct().size != 1) return null
    val read = reads.first()
    if (read + 1 >= code.size) return null
    val list = (code[read] as TwoRegisterInstruction).registerA
    val sheet = (code[read] as TwoRegisterInstruction).registerB
    if (code[read + 1].opcode != Opcode.IF_EQZ && code[read + 1].opcode != Opcode.IF_NEZ) return null
    val at = code.branchTarget(read + 1)
    if (at < read + 4) return null
    val made = code[at]
    if (made.opcode != Opcode.NEW_INSTANCE) return null
    val scratch = (made as OneRegisterInstruction).registerA
    val sorted = code[at - 1]
    if (sorted.opcode != Opcode.MOVE_RESULT_OBJECT || (sorted as OneRegisterInstruction).registerA != list) return null
    val built = code[at - 2].actionCall()
    if (code[at - 2].opcode != Opcode.INVOKE_STATIC || built?.returnType != ACTIONS_LIST ||
        built.parameterTypes.map { it.toString() } !in ACTIONS_LIST_BUILDS) return null
    if (list > 15 || scratch > 15 || sheet > 15 || setOf(list, scratch, sheet).size != 3) return null
    if (code.subList(read + 1, at).any { it.actionWrites(sheet) }) return null
    val landings = code.indices.count {
        code[it] is OffsetInstruction && code[it].opcode != Opcode.PACKED_SWITCH && code[it].opcode != Opcode.SPARSE_SWITCH && code.branchTarget(it) == at
    }
    if (landings != 1 || at in jumpTargets(branches = false) || actionCovered(at)) return null
    if (read + 1 in jumpTargets() || actionCovered(read + 1)) return null
    return ActionsMoreSite(read, at, list, scratch, sheet, code[read].actionRef().toString())
}

/** The method that builds a held message's actions, or none when this build has no single one that reads as expected. */
internal fun findMessageActions(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(classes.flatMap { cls -> cls.methods.filter { it.actionsBarSite() != null } }.singleOrNull())

/** The held message's More sheet, or none. */
internal fun findMessageActionsMore(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(classes.flatMap { cls -> cls.methods.filter { it.actionsMoreSite() != null } }.singleOrNull())

internal fun MutableMethod.validateMessageActions() {
    if (actionsBarSite() == null) throw PatchException("Messenger controls: ${hookId()} isn't the method that builds a held message's actions")
}

internal fun MutableMethod.validateMessageActionsMore() {
    if (actionsMoreSite() == null) throw PatchException("Messenger controls: ${hookId()} isn't the held message's More sheet")
}

/**
 * Hands the full list to the extension on its way to the cut, with 1 for a message you sent and 0 for one you got, and
 * how many fit in the row. The held message goes first, for the rows only the More sheet gets. Messenger reads the same
 * flag off every held message at the top of the method, so the row is never null here. The size call is a branch
 * target, so its slot becomes the first step and every way in runs the hook. The list goes back as an ImmutableList,
 * the type the rest of the method reads it as, and the row's count comes back from the extension too.
 */
internal fun MutableMethod.injectMessageActions() {
    validateMessageActions()
    val site = actionsBarSite()!!
    val s = site.scratch
    val l = site.list
    val size = if (site.sizeOnInterface) "invoke-interface" else "invoke-virtual"
    val m = site.max
    replaceInstruction(site.at, "move-object/from16 v$s, v${site.held}")
    addInstructions(site.at + 1, """
        invoke-static {v$s}, $MESSAGE_ACTIONS_HOLD
        invoke-interface {v$s}, ${site.rowCall}
        move-result-object v$s
        invoke-interface {v$s}, ${site.sentCall}
        move-result v$s
        invoke-static {v$l, v$s, v$m}, $MESSAGE_ACTIONS_ARRANGE
        move-result-object v$l
        invoke-static {v$l}, $ACTIONS_COPY
        move-result-object v$l
        invoke-static {v$l, v$m}, $MESSAGE_ACTIONS_WIDTH
        move-result v$m
        $size {v$l}, ${site.sizeCall}
    """.trimIndent())
}

/**
 * When Messenger sorts the More sheet's list itself, hands the sorted list and the list the sheet was given to the
 * extension, which puts back the saved order. The skip lands past the hook, since its list is the one handed in. Before
 * either way, the list just read goes through the extension, which takes out the copies it added to keep More.
 */
internal fun MutableMethod.injectMessageActionsMore() {
    validateMessageActionsMore()
    val site = actionsMoreSite()!!
    addInstructions(site.at, """
        iget-object v${site.scratch}, v${site.sheet}, ${site.field}
        invoke-static {v${site.list}, v${site.scratch}}, $MESSAGE_ACTIONS_REORDER
        move-result-object v${site.list}
        invoke-static {v${site.list}}, $ACTIONS_COPY
        move-result-object v${site.list}
    """.trimIndent())
    addInstructions(site.read + 1, """
        invoke-static {v${site.list}}, $MESSAGE_ACTIONS_SHEET
        move-result-object v${site.list}
        invoke-static {v${site.list}}, $ACTIONS_COPY
        move-result-object v${site.list}
    """.trimIndent())
}
