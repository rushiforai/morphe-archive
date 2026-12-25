package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * View stories anonymously, for Instants too (#331). An Instant's seen goes to its sender from one WorkManager job,
 * MsgrQuicksnapMarkSeenSyncWorker, which reads the Instant ids it was handed into a list (or an empty one when there
 * are none) and sends the seen mutation for them; with an empty list it ends at once as done. The hook hands the list
 * to the extension right where the two ways of filling it meet, and the job goes on with whatever comes back. This only
 * holds a seen back: nothing here saves an Instant, opens one again or plays one twice.
 */
internal const val INSTANT_SEEN = "instant_seen"

/** The worker keeps its class name in every build: WorkManager starts it by that name. */
internal const val INSTANT_SEEN_WORKER = "Lcom/facebook/messaging/quicksnap/worker/viewersync/MsgrQuicksnapMarkSeenSyncWorker;"
internal const val INSTANT_SEEN_CALL = "Lapp/hushmessenger/extension/UnseenInstants;->toMark(Ljava/util/List;)Ljava/util/List;"
private const val ID_LIST = "Ljava/util/List;"
private const val LIST_SIZE = "Ljava/util/List;->size()I"

/** Where the id list's two fills meet ([at]) and the register that holds it there. */
internal class InstantSeenSite(val at: Int, val list: Int)

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.namedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.writes(register: Int) = opcode.setsRegister() && this is OneRegisterInstruction &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

/**
 * The worker's id list as 590 builds it: a static call answering a List, its result in vL, `if-nez vL` past the next
 * instruction, `sget-object vL` of the empty list, then the join both land on. The first List.size() after the join
 * asks vL, and nothing between writes it. Exactly one such join in the method, or none.
 */
internal fun Method.instantSeenSite(): InstantSeenSite? {
    if (definingClass != INSTANT_SEEN_WORKER || returnType != "Ljava/lang/Object;") return null
    val code = implementation?.instructions?.toList() ?: return null
    val targets = jumpTargets()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val sites = (4 until code.size).mapNotNull { at ->
        val made = code[at - 4]
        val result = code[at - 3]
        val test = code[at - 2]
        val empty = code[at - 1]
        if ((made.opcode != Opcode.INVOKE_STATIC && made.opcode != Opcode.INVOKE_STATIC_RANGE) ||
            made.methodReference()?.returnType != ID_LIST) return@mapNotNull null
        if (result.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
        val list = (result as OneRegisterInstruction).registerA
        if (test.opcode != Opcode.IF_NEZ || (test as OneRegisterInstruction).registerA != list) return@mapNotNull null
        if (addresses[at - 2] + (test as OffsetInstruction).codeOffset != addresses[at] || at !in targets) return@mapNotNull null
        if (empty.opcode != Opcode.SGET_OBJECT || (empty as OneRegisterInstruction).registerA != list) return@mapNotNull null
        val size = (at until code.size).firstOrNull { code[it].methodReference()?.toString() == LIST_SIZE } ?: return@mapNotNull null
        if (code[size].namedRegisters() != listOf(list)) return@mapNotNull null
        if ((at until size).any { code[it].writes(list) }) return@mapNotNull null
        InstantSeenSite(at, list)
    }
    return sites.singleOrNull()
}

/** The worker's one method that builds the id list it sends the seen for. */
internal fun findInstantSeen(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(classes.filter { it.type == INSTANT_SEEN_WORKER }.flatMap { it.methods }.filter { it.instantSeenSite() != null }.singleOrNull())

/** A second pass over a method this already went into leaves it as it is. */
private fun Method.instantSeenRouted() = implementation?.instructions?.any { it.methodReference()?.toString() == INSTANT_SEEN_CALL } == true

internal fun MutableMethod.validateInstantSeen() {
    if (!instantSeenRouted() && instantSeenSite() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the Instants seen job's id list")
    }
}

/** The id list goes through the extension where both fills meet, so either way in runs it. */
internal fun MutableMethod.injectInstantSeen() {
    validateInstantSeen()
    if (instantSeenRouted()) return
    val site = instantSeenSite()!!
    addInstructionsAtControlFlowLabel(site.at, """
        invoke-static/range {v${site.list} .. v${site.list}}, $INSTANT_SEEN_CALL
        move-result-object v${site.list}
    """.trimIndent())
}
