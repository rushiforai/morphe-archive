package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #197: Message storage offers "Generate 40-character code" only while a server flag is off. With the flag on, the same
 * spot lists "More options" and the code row is gone, though tapping it never depended on the flag.
 *
 * The page's render method picks each of these rows with an if and an else that load a title and a row code, then meet
 * where the row's tap action and the row itself are made and added. With the switch on, the flag's side first builds and
 * adds the else side's row: the else side's title and code, then the code both sides share, on the registers it already
 * uses. "More options" stays where it was.
 */
internal const val RECOVERY_CODE_ROW = "recovery_code_row"
internal const val RECOVERY_CODE_ROW_CALL = "$SETTINGS->recoveryCodeRow()Z"

private const val RECOVERY_ROW_STRING = "Ljava/lang/String;"
private const val RECOVERY_ROW_ACTION = "Lkotlin/jvm/functions/Function0;"

/**
 * The else titles of the page's two picked rows, "Create PIN" and "Generate 40-character code": in 591's arm64 and x86
 * string packs, then in its armeabi-v7a ones, where both ids are two higher.
 */
private val RECOVERY_ROW_TITLES = setOf(0x7f1417ea to 0x7f1417ec, 0x7f1417ec to 0x7f1417ee)

private val RECOVERY_MOVES = setOf(
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16, Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
)

/** One side of a picked row: its title and row code, the lookup that reads the title, and the registers those use. */
private data class RecoveryArm(
    val title: Int,
    val titleRegister: Int,
    val label: String,
    val owner: Int,
    val text: Int,
    val rowCode: Int,
    val codeRegister: Int,
)

/** What both sides go on to: the tap action, the moves that stage the row builder's registers, the builder and the add. */
private class RecoveryRow(
    val action: String,
    val actionInit: String,
    val actionRegister: Int,
    val self: Int,
    val staged: List<String>,
    val first: Int,
    val build: String,
    val row: Int,
    val add: String,
    val list: Int,
)

private class RecoveryChoice(val at: Int, val otherwise: RecoveryArm, val row: RecoveryRow)

/** Where the flag's side starts, the register its flag was in, and the smali that builds and adds the else side's row. */
internal class RecoveryCodeSite(val at: Int, val flag: Int, val title: Int, val rowCode: Int, val row: String)

private fun Instruction.recoveryCall() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.recoveryArguments(): List<Int>? = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> null
}

private fun Instruction.recoveryRegister() = (this as? OneRegisterInstruction)?.registerA

private fun MethodReference.recoveryTypes() = parameterTypes.map { it.toString() }

/** The four instructions of a side: title, lookup, its result and row code. Null for anything else. */
private fun List<Instruction>.recoveryArm(at: Int): RecoveryArm? {
    if (at < 0 || at + 3 > lastIndex) return null
    val (title, lookup, result, rowCode) = subList(at, at + 4)
    if (title.opcode != Opcode.CONST || result.opcode != Opcode.MOVE_RESULT_OBJECT ||
        rowCode.opcode != Opcode.CONST_4 && rowCode.opcode != Opcode.CONST_16) return null
    val titleRegister = title.recoveryRegister()!!
    val label = lookup.recoveryCall() ?: return null
    val arguments = lookup.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.recoveryArguments() ?: return null
    if (arguments.size != 2 || arguments[1] != titleRegister || label.returnType != RECOVERY_ROW_STRING ||
        label.recoveryTypes().lastOrNull() != "I") return null
    return RecoveryArm(
        (title as NarrowLiteralInstruction).narrowLiteral,
        titleRegister,
        label.toString(),
        arguments[0],
        result.recoveryRegister()!!,
        (rowCode as NarrowLiteralInstruction).narrowLiteral,
        rowCode.recoveryRegister()!!,
    )
}

/**
 * What both sides go on to at [at], followed register by register from what [arm] leaves behind: the tap action made
 * from the page and the row code, a few moves, the row builder on six registers in a row (no icon, the title, a second
 * line, the action and two switches) and the add of its row to the page's list.
 *
 * The hook runs a side and this once more ahead of the stock side, so whatever they read from before the side has to
 * stay as it was. Null when they also write any of that, and for anything that isn't this shape.
 */
private fun List<Instruction>.recoveryRow(at: Int, arm: RecoveryArm, page: String): RecoveryRow? {
    val held = mutableMapOf(arm.titleRegister to "title")
    held[arm.text] = "text"
    held[arm.codeRegister] = "code"
    val borrowed = mutableSetOf(arm.owner)
    fun holds(register: Int) = held[register] ?: "before".also { borrowed += register }

    val action = getOrNull(at)?.takeIf { it.opcode == Opcode.NEW_INSTANCE } ?: return null
    val actionType = (action as ReferenceInstruction).reference.toString()
    val actionRegister = action.recoveryRegister()!!
    held[actionRegister] = "action"
    val init = getOrNull(at + 1)?.takeIf { it.opcode == Opcode.INVOKE_DIRECT } ?: return null
    val made = init.recoveryCall() ?: return null
    val madeWith = init.recoveryArguments().orEmpty()
    if (made.definingClass != actionType || made.name != "<init>" || made.recoveryTypes() != listOf("Ljava/lang/Object;", "I") ||
        madeWith.map(::holds) != listOf("action", "before", "code") || madeWith[0] != actionRegister) return null

    val staged = mutableListOf<String>()
    var next = at + 2
    while (true) {
        val step = getOrNull(next) ?: return null
        val to = step.recoveryRegister()
        if (step.opcode in RECOVERY_MOVES) {
            val from = (step as TwoRegisterInstruction).registerB
            held[to!!] = holds(from)
            staged += "${step.opcode.name} v$to, v$from"
        } else if ((step.opcode == Opcode.CONST_4 || step.opcode == Opcode.CONST_16) && (step as NarrowLiteralInstruction).narrowLiteral == 0) {
            held[to!!] = "null"
            staged += "${step.opcode.name} v$to, 0x0"
        } else break
        if (staged.size > 6) return null
        next++
    }
    if (next + 2 > lastIndex) return null
    val (built, row, added) = subList(next, next + 3)
    val build = built.takeIf { it.opcode == Opcode.INVOKE_STATIC_RANGE }?.recoveryCall() ?: return null
    val buildWith = built.recoveryArguments().orEmpty()
    val types = build.recoveryTypes()
    if (build.definingClass != page || !build.returnType.startsWith("L") || types.size != 6 || !types[0].startsWith("L") ||
        types.drop(1) != listOf(RECOVERY_ROW_STRING, RECOVERY_ROW_STRING, RECOVERY_ROW_ACTION, "Z", "Z") || buildWith.size != 6) return null
    val given = buildWith.map(::holds)
    if (given[0] != "null" || given[1] != "text" || given[2] !in setOf("null", "before") || given[3] != "action" ||
        given[4] != "before" || given[5] != "before") return null
    if (row.opcode != Opcode.MOVE_RESULT_OBJECT) return null
    val result = row.recoveryRegister()!!
    held[result] = "row"
    val add = added.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.recoveryCall() ?: return null
    val addWith = added.recoveryArguments().orEmpty()
    if (add.returnType != "V" || add.recoveryTypes() != listOf(build.returnType) || addWith.map(::holds) != listOf("before", "row")) return null
    if (borrowed.any { it in held }) return null
    return RecoveryRow(actionType, made.toString(), actionRegister, madeWith[1], staged, buildWith[0], build.toString(), result, add.toString(), addWith[0])
}

/** Every if and else in the method that picks a row this way, in code order. The else side's registers are the flag side's. */
private fun Method.recoveryChoices(): List<RecoveryChoice> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.mapNotNull { at ->
        if (code[at].opcode != Opcode.IF_EQZ) return@mapNotNull null
        val chosen = code.recoveryArm(at + 1)?.takeIf { it.titleRegister == code[at].recoveryRegister() } ?: return@mapNotNull null
        val joinAt = at + 5
        val row = code.recoveryRow(joinAt, chosen, definingClass) ?: return@mapNotNull null
        val elseAt = code.branchTarget(at)
        val otherwise = code.recoveryArm(elseAt) ?: return@mapNotNull null
        if (otherwise.copy(title = chosen.title, rowCode = chosen.rowCode) != chosen) return@mapNotNull null
        if (code.getOrNull(elseAt + 4)?.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) ||
            code.branchTarget(elseAt + 4) != joinAt) return@mapNotNull null
        RecoveryChoice(at + 1, otherwise, row)
    }
}

/**
 * The second of the page's two picked rows, or null for any other method. The two are told apart by their else titles,
 * since their code is alike apart from those numbers.
 */
internal fun Method.recoveryCodeSite(): RecoveryCodeSite? {
    if (name != "render" || AccessFlags.STATIC.isSet(accessFlags) || returnType == "V" || parameterTypes.size != 1) return null
    val choices = recoveryChoices()
    if (choices.size != 2 || (choices[0].otherwise.title to choices[1].otherwise.title) !in RECOVERY_ROW_TITLES) return null
    val at = choices[1].at
    if (at in jumpTargets()) return null
    val arm = choices[1].otherwise
    val row = choices[1].row
    val smali = listOf(
        "const v${arm.titleRegister}, 0x${arm.title.toString(16)}",
        "invoke-static {v${arm.owner}, v${arm.titleRegister}}, ${arm.label}",
        "move-result-object v${arm.text}",
        "const/16 v${arm.codeRegister}, 0x${arm.rowCode.toString(16)}",
        "new-instance v${row.actionRegister}, ${row.action}",
        "invoke-direct {v${row.actionRegister}, v${row.self}, v${arm.codeRegister}}, ${row.actionInit}",
    ) + row.staged + listOf(
        "invoke-static/range {v${row.first} .. v${row.first + 5}}, ${row.build}",
        "move-result-object v${row.row}",
        "invoke-virtual {v${row.list}, v${row.row}}, ${row.add}",
    )
    return RecoveryCodeSite(at, arm.titleRegister, arm.title, arm.rowCode, smali.joinToString("\n"))
}

internal val recoveryCodeRows = methodCheck { _, method -> method.recoveryCodeSite() != null }

/** The page's render method, taken only while exactly one method has its shape. */
internal fun findRecoveryCodeRow(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(recoveryCodeRows.methods(classes).singleOrNull())

private fun recoveryCodeChanged(method: Method): Nothing =
    throw PatchException("Messenger controls: the Message storage page's ${method.hookId()} no longer matches the tested build")

internal fun Method.validateRecoveryCodeRow() {
    recoveryCodeSite() ?: recoveryCodeChanged(this)
}

/**
 * At the start of the flag's side, which writes every register this borrows before reading it: the row is built and
 * added, then the stock code loads its own title and goes on to add "More options".
 */
internal fun MutableMethod.injectRecoveryCodeRow() {
    val site = recoveryCodeSite() ?: recoveryCodeChanged(this)
    addInstructionsWithLabels(
        site.at,
        "invoke-static {}, $RECOVERY_CODE_ROW_CALL\nmove-result v${site.flag}\nif-eqz v${site.flag}, :stock_row\n${site.row}",
        ExternalLabel("stock_row", getInstruction(site.at)),
    )
}
