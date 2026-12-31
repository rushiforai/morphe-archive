package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #372: exact times in the chat list. Messenger's chat list plugin MessengerThreadListTimestamp writes each chat's time
 * in A00(ThreadSummary): it reads the thread's last activity (ThreadSummary->A0M:J on 591) and, when it's above zero,
 * hands it to a static formatter (LX/2qS;->A02(LX/2qS;J) on 591) that answers "5m", "2h" or "Mon". The hook goes right
 * after the formatter's result:
 *
 *     iget-wide vT, p1, ThreadSummary->time:J
 *     invoke-static {vF, vT, vT+1}, formatter(L...;J)String
 *     move-result-object vR
 *     invoke-static {vR, vT, vT+1}, ExactTime.text(String, J)String    <- added
 *     move-result-object vR                                         <- added
 *
 * The branches that skip the formatter (the thread has no time, or Messenger's own flag picks another writer) still land
 * on the instruction after the hook, so they never reach it with an unset time.
 *
 * That flag is the other writer. MessengerThreadListTimestamp's lazy A02 asks it (LX/3Cj case 50 on 591's 500:
 * LX/2qB.A00, a MobileConfig read, then the list's surface), and when it's on the plugin answers null and the chat row
 * itself (LX/2sZ on 500, the component tagged thread_list_item, LX/2sz on the S22's 478) writes the time as the row's
 * TrailingText. It formats it in a case of a merged lambda class (LX/3Cs case 30 on 500, LX/3DK on 478 and 494, LX/3Ct
 * on 480 and 485) with the same formatter and the same ThreadSummary time, and returns the text as it is:
 *
 *     check-cast vR, Row
 *     iget-object vM, vR, Row->model:RowModel                        (LX/2sZ;->A06:LX/2TL; on 500)
 *     iget-object vS, vM, RowModel->summary:ThreadSummary            (LX/2TL;->A02 on 500)
 *     iget-wide vT, vS, ThreadSummary->time:J
 *     ...
 *     invoke-static {vF, vT, vT+1}, formatter(L...;J)String
 *     move-result-object vR
 *     invoke-static {vR, vT, vT+1}, ExactTime.text(String, J)String    <- added
 *     move-result-object vR                                         <- added
 *     return-object vR
 *
 * Both writers take the same hook, so the switch works whichever one the account's flag picks (#372: the S22's account
 * has it on, and the plugin's hook never ran there).
 */
internal const val EXACT_TIME = "exact_time"

internal const val EXACT_TIME_CLASS = "Lcom/facebook/messaging/threadlist/plugins/messengerui/threadtimestamp/MessengerThreadListTimestamp;"
internal const val EXACT_TIME_HELPER = "Lapp/hushmessenger/extension/ExactTime;->text(Ljava/lang/String;J)Ljava/lang/String;"

/** Where the formatter's call sits, its result register and the time's first register. */
internal data class ExactTimeSite(val call: Int, val result: Int, val time: Int)

/** A static call that takes one object then a long and answers a String: the formatter's shape (the hook's own call isn't). */
private fun MethodReference.isTimeFormatter() = returnType == "Ljava/lang/String;" && toString() != EXACT_TIME_HELPER &&
    parameterTypes.map { it.toString() }.let { it.size == 2 && it[0].startsWith("L") && it[1] == "J" }

/** The one formatter call fed by a long read from the ThreadSummary, with its result moved right after. */
internal fun Method.exactTimeSite(): ExactTimeSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val sites = code.indices.mapNotNull { i ->
        val call = code[i]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call.opcode != Opcode.INVOKE_STATIC || target?.isTimeFormatter() != true) return@mapNotNull null
        val move = code.getOrNull(i + 1)
        if (move?.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val args = call as FiveRegisterInstruction
        val time = args.registerD
        if (args.registerE != time + 1) return@mapNotNull null
        val read = code.take(i).lastOrNull { it.opcode == Opcode.IGET_WIDE && (it as TwoRegisterInstruction).registerA == time }
        val field = (read as? ReferenceInstruction)?.reference as? FieldReference
        if (field?.definingClass != THREAD_SUMMARY || field.type != "J") return@mapNotNull null
        ExactTimeSite(i, (move as OneRegisterInstruction).registerA, time)
    }
    return sites.singleOrNull()
}

/**
 * MessengerThreadListTimestamp's one instance method from a ThreadSummary to a String, when it calls the formatter once,
 * then the chat row's own writer when there's exactly one.
 */
internal fun findExactTime(classes: Iterable<ClassDef>): List<Method> {
    val plugin = classes.classesByType()[EXACT_TIME_CLASS] ?: return emptyList()
    val writer = plugin.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Ljava/lang/String;" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(THREAD_SUMMARY)
    }.singleOrNull() ?: return emptyList()
    if (writer.exactTimeSite() == null) return emptyList()
    return listOf(writer) + findExactTimeRow(classes, writer)
}

/** The formatter the plugin's writer calls and the ThreadSummary field it reads the time from. */
private fun Method.exactTimeFormat(): Pair<String, String>? {
    val site = exactTimeSite() ?: return null
    val code = implementation!!.instructions.toList()
    val read = code.take(site.call).last { it.opcode == Opcode.IGET_WIDE && (it as TwoRegisterInstruction).registerA == site.time }
    return (code[site.call] as ReferenceInstruction).reference.toString() to (read as ReferenceInstruction).reference.toString()
}

/** The chat row's lambda that formats the thread's time itself when Messenger's flag skips the plugin. */
internal fun findExactTimeRow(classes: Iterable<ClassDef>, writer: Method): List<Method> {
    val (formatter, time) = writer.exactTimeFormat() ?: return emptyList()
    val rows = codeReferrers(classes, methods = listOf(formatter)).map { it.second }
        .filter { it.isRowTimeWriter(formatter, time) && it.exactTimeSite() != null }
    return listOfNotNull(rows.singleOrNull())
}

/**
 * A lambda's `invoke()` whose one call to [formatter] formats [time] from the ThreadSummary of a row model it reads off a
 * row it casts, and returns the text as it is.
 */
internal fun Method.isRowTimeWriter(formatter: String, time: String): Boolean {
    if (name != "invoke" || parameterTypes.isNotEmpty() || returnType != "Ljava/lang/Object;" || AccessFlags.STATIC.isSet(accessFlags)) return false
    val code = implementation?.instructions?.toList() ?: return false
    val call = code.indices.filter { code[it].opcode == Opcode.INVOKE_STATIC && (code[it] as ReferenceInstruction).reference.toString() == formatter }
        .singleOrNull() ?: return false
    val move = code.getOrNull(call + 1)
    val back = code.getOrNull(call + 2)
    if (move?.opcode != Opcode.MOVE_RESULT_OBJECT || back?.opcode != Opcode.RETURN_OBJECT ||
        (back as OneRegisterInstruction).registerA != (move as OneRegisterInstruction).registerA) return false
    /** The instruction before [at] that last wrote [register], when it's an iget-object or iget-wide of a field of [type]. */
    fun fieldRead(at: Int, register: Int, type: String?): Pair<Int, FieldReference>? {
        val k = (at - 1 downTo 0).firstOrNull { code[it].writesRegister(register) } ?: return null
        if (code[k].opcode != Opcode.IGET_OBJECT && code[k].opcode != Opcode.IGET_WIDE) return null
        val field = (code[k] as ReferenceInstruction).reference as FieldReference
        return if (type == null || field.type == type) k to field else null
    }
    val (readAt, read) = fieldRead(call, (code[call] as FiveRegisterInstruction).registerD, "J") ?: return false
    if (read.toString() != time) return false
    val (summaryAt, summary) = fieldRead(readAt, (code[readAt] as TwoRegisterInstruction).registerB, THREAD_SUMMARY) ?: return false
    val (modelAt, model) = fieldRead(summaryAt, (code[summaryAt] as TwoRegisterInstruction).registerB, summary.definingClass) ?: return false
    val row = (code[modelAt] as TwoRegisterInstruction).registerB
    val cast = (modelAt - 1 downTo 0).firstOrNull {
        code[it].writesRegister(row) || (code[it].opcode == Opcode.CHECK_CAST && (code[it] as OneRegisterInstruction).registerA == row)
    }?.let(code::get) ?: return false
    return cast.opcode == Opcode.CHECK_CAST && (cast as ReferenceInstruction).reference.toString() == model.definingClass
}

private fun MutableMethod.writesExactTime() = implementation!!.instructions.any {
    it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.toString() == EXACT_TIME_HELPER
}

/** The formatter's call, with registers the hook's plain invoke can name and a result that doesn't overwrite the time. */
internal fun MutableMethod.validateExactTime(): ExactTimeSite {
    val site = exactTimeSite() ?: throw PatchException("Messenger controls: the chat list time writer ${hookId()} changed its shape")
    if (site.result > 15 || site.time + 1 > 15 || site.result == site.time || site.result == site.time + 1) {
        throw PatchException("Messenger controls: no room for the exact time in ${hookId()}")
    }
    return site
}

/** Sends the formatter's text and its time through the extension, right after the result is moved. */
internal fun MutableMethod.injectExactTime() {
    val site = validateExactTime()
    if (writesExactTime()) return
    addInstructions(site.call + 2, """
        invoke-static {v${site.result}, v${site.time}, v${site.time + 1}}, $EXACT_TIME_HELPER
        move-result-object v${site.result}
    """.trimIndent())
}
