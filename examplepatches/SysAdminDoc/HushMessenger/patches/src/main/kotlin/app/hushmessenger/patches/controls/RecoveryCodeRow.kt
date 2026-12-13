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
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #197: Message storage offers "Generate 40-character code" only while a server flag is off. With the flag on, the same
 * spot lists "More options" and the code row is gone, though tapping it never depended on the flag.
 *
 * The page's render method picks each of these rows with an if and an else that load a title, a row code and the row's
 * tap action, then meet where the row is built and added. With the switch on, the flag's side first builds and adds the
 * else side's row, from the title, code, action and registers the else side itself uses. "More options" stays where it was.
 */
internal const val RECOVERY_CODE_ROW = "recovery_code_row"
internal const val RECOVERY_CODE_ROW_CALL = "$SETTINGS->recoveryCodeRow()Z"

private const val RECOVERY_ROW_STRING = "Ljava/lang/String;"
private const val RECOVERY_ROW_ACTION = "Lkotlin/jvm/functions/Function0;"

/**
 * The else titles of the page's two picked rows, "Create PIN" and "Generate 40-character code", in 590's string packs
 * (0x7f1417b4 and 0x7f1417b6 in 589). 348023504's pack numbers both three higher than the other builds'.
 */
private val RECOVERY_ROW_TITLES = setOf(0x7f1417c5 to 0x7f1417c7, 0x7f1417c8 to 0x7f1417ca)

/**
 * One side of a picked row: its title and row code, the lookup that reads the title, the tap action built from the page
 * and the code, and the registers those use.
 */
private class RecoveryArm(
    val title: Int,
    val rowCode: Int,
    val label: String,
    val owner: Int,
    val text: Int,
    val action: String,
    val actionInit: String,
    val actionRegister: Int,
    val self: Int,
)

private class RecoveryChoice(
    val at: Int,
    val flag: Int,
    val otherwise: RecoveryArm,
    val none: Int,
    val build: String,
    val enabled: Int,
    val row: Int,
    val add: String,
    val list: Int,
)

/** Where the flag's side starts, and everything needed to build and add the else side's row there. */
internal class RecoveryCodeSite(
    val at: Int,
    val flag: Int,
    val text: Int,
    val owner: Int,
    val title: Int,
    val rowCode: Int,
    val label: String,
    val action: String,
    val actionInit: String,
    val actionRegister: Int,
    val self: Int,
    val none: Int,
    val build: String,
    val enabled: Int,
    val row: Int,
    val add: String,
    val list: Int,
)

private fun Instruction.recoveryCall() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.recoveryArguments(): List<Int>? {
    val call = this as? FiveRegisterInstruction ?: return null
    return listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount)
}

private fun Instruction.recoveryRegister() = (this as? OneRegisterInstruction)?.registerA

/**
 * The six instructions of a side: title, lookup, its result, row code, then the tap action made from the page and the
 * code. Null for anything else.
 */
private fun List<Instruction>.recoveryArm(at: Int, flag: Int): RecoveryArm? {
    if (at < 0 || at + 5 > lastIndex) return null
    val (title, lookup, result, rowCode) = subList(at, at + 4)
    val action = this[at + 4]
    val init = this[at + 5]
    if (title.opcode != Opcode.CONST || title.recoveryRegister() != flag) return null
    if (rowCode.opcode != Opcode.CONST_16 || rowCode.recoveryRegister() != flag) return null
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT || action.opcode != Opcode.NEW_INSTANCE) return null
    val text = result.recoveryRegister()!!
    val actionRegister = action.recoveryRegister()!!
    val label = lookup.recoveryCall() ?: return null
    val arguments = lookup.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.recoveryArguments() ?: return null
    if (text == flag || arguments.size != 2 || arguments[1] != flag || label.returnType != RECOVERY_ROW_STRING ||
        label.parameterTypes.lastOrNull()?.toString() != "I") return null
    val actionType = ((action as ReferenceInstruction).reference).toString()
    val made = init.recoveryCall() ?: return null
    val madeWith = init.takeIf { it.opcode == Opcode.INVOKE_DIRECT }?.recoveryArguments() ?: return null
    if (made.definingClass != actionType || made.name != "<init>" || made.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;", "I") ||
        madeWith.size != 3 || madeWith[0] != actionRegister || madeWith[2] != flag || actionRegister in setOf(flag, text)) return null
    return RecoveryArm(
        (title as NarrowLiteralInstruction).narrowLiteral,
        (rowCode as NarrowLiteralInstruction).narrowLiteral,
        label.toString(),
        arguments[0],
        text,
        actionType,
        made.toString(),
        actionRegister,
        madeWith[1],
    )
}

/**
 * Every if and else in the method that picks a row this way, in code order. Both sides meet at a null second line, the
 * row builder (text, null, action, enabled) and the add of its result to the page's list. The hook writes the registers
 * the flag's side writes before reading them, so none of those may be one the side only reads.
 */
private fun Method.recoveryChoices(): List<RecoveryChoice> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = code.indices.associateBy { addresses[it] }
    return code.indices.mapNotNull { at ->
        val branch = code[at]
        if (branch.opcode != Opcode.IF_EQZ) return@mapNotNull null
        val flag = branch.recoveryRegister()!!
        val chosen = code.recoveryArm(at + 1, flag) ?: return@mapNotNull null
        val joinAt = at + 7
        if (joinAt + 3 > code.lastIndex) return@mapNotNull null
        val (none, built, row, added) = code.subList(joinAt, joinAt + 4)
        if (none.opcode != Opcode.CONST_4 || (none as NarrowLiteralInstruction).narrowLiteral != 0) return@mapNotNull null
        val nothing = none.recoveryRegister()!!
        val build = built.recoveryCall() ?: return@mapNotNull null
        val buildWith = built.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.recoveryArguments() ?: return@mapNotNull null
        if (build.definingClass != definingClass || build.returnType == "V" ||
            build.parameterTypes.map { it.toString() } != listOf(RECOVERY_ROW_STRING, RECOVERY_ROW_STRING, RECOVERY_ROW_ACTION, "Z") ||
            buildWith.size != 4 || buildWith[0] != chosen.text || buildWith[1] != nothing || buildWith[2] != chosen.actionRegister) return@mapNotNull null
        val enabled = buildWith[3]
        if (row.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val made = row.recoveryRegister()!!
        val add = added.recoveryCall() ?: return@mapNotNull null
        val addWith = added.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.recoveryArguments() ?: return@mapNotNull null
        if (add.returnType != "V" || add.parameterTypes.map { it.toString() } != listOf(build.returnType) || addWith.size != 2 ||
            addWith[1] != made) return@mapNotNull null
        val list = addWith[0]
        val written = setOf(flag, chosen.text, chosen.actionRegister, nothing, made)
        if (written.any { it in setOf(chosen.owner, chosen.self, enabled, list) } || nothing == chosen.text || nothing == chosen.actionRegister) {
            return@mapNotNull null
        }
        val elseAt = indexAt[addresses[at] + (branch as OffsetInstruction).codeOffset] ?: return@mapNotNull null
        val otherwise = code.recoveryArm(elseAt, flag) ?: return@mapNotNull null
        if (otherwise.label != chosen.label || otherwise.owner != chosen.owner || otherwise.text != chosen.text ||
            otherwise.actionRegister != chosen.actionRegister || otherwise.self != chosen.self) return@mapNotNull null
        val back = code.getOrNull(elseAt + 6) ?: return@mapNotNull null
        if (back.opcode != Opcode.GOTO && back.opcode != Opcode.GOTO_16 && back.opcode != Opcode.GOTO_32) return@mapNotNull null
        if (indexAt[addresses[elseAt + 6] + (back as OffsetInstruction).codeOffset] != joinAt) return@mapNotNull null
        RecoveryChoice(at + 1, flag, otherwise, nothing, build.toString(), enabled, made, add.toString(), list)
    }
}

/**
 * The second of the page's two picked rows, or null for any other method. The two are told apart by their else titles,
 * since their code is identical apart from those numbers.
 */
internal fun Method.recoveryCodeSite(): RecoveryCodeSite? {
    if (name != "render" || AccessFlags.STATIC.isSet(accessFlags) || returnType == "V" || parameterTypes.size != 1) return null
    val choices = recoveryChoices()
    if (choices.size != 2 || (choices[0].otherwise.title to choices[1].otherwise.title) !in RECOVERY_ROW_TITLES) return null
    val row = choices[1]
    if (row.at in jumpTargets()) return null
    val arm = row.otherwise
    return RecoveryCodeSite(
        row.at, row.flag, arm.text, arm.owner, arm.title, arm.rowCode, arm.label, arm.action, arm.actionInit, arm.actionRegister,
        arm.self, row.none, row.build, row.enabled, row.row, row.add, row.list,
    )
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
    val flag = "v${site.flag}"
    val text = "v${site.text}"
    val action = "v${site.actionRegister}"
    addInstructionsWithLabels(
        site.at,
        """
            invoke-static {}, $RECOVERY_CODE_ROW_CALL
            move-result $flag
            if-eqz $flag, :stock_row
            const $flag, 0x${site.title.toString(16)}
            invoke-static {v${site.owner}, $flag}, ${site.label}
            move-result-object $text
            const/16 $flag, 0x${site.rowCode.toString(16)}
            new-instance $action, ${site.action}
            invoke-direct {$action, v${site.self}, $flag}, ${site.actionInit}
            const/4 v${site.none}, 0x0
            invoke-static {$text, v${site.none}, $action, v${site.enabled}}, ${site.build}
            move-result-object v${site.row}
            invoke-virtual {v${site.list}, v${site.row}}, ${site.add}
        """.trimIndent(),
        ExternalLabel("stock_row", getInstruction(site.at)),
    )
}
