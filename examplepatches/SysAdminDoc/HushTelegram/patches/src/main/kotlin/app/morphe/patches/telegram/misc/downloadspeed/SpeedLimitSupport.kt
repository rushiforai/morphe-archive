/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SPEED_LIMIT = "$EXTENSION_PACKAGE/misc/SpeedLimit;"
internal const val SPEED_LIMIT_PIECES = "$SPEED_LIMIT->pieces(Ljava/lang/Object;I)I"
internal const val PACED_REQUEST = "$LOAD_OPERATION->pacedDownloadRequest:Ljava/lang/Runnable;"
internal const val REQUESTED_REFERENCE = "$LOAD_OPERATION->requestedReference:Z"
internal const val START_REQUEST = "$LOAD_OPERATION->startDownloadRequest(I)V"
internal const val LOAD_PAUSED = "$LOAD_OPERATION->paused:Z"

private const val OBJECT = "Ljava/lang/Object;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val LIST = "Ljava/util/ArrayList;"
private const val QUEUE = "Lorg/telegram/messenger/DispatchQueue;"
private const val STAGE_QUEUE = "Lorg/telegram/messenger/Utilities;->stageQueue:$QUEUE"
private const val CANCEL_RUNNABLE = "$QUEUE->cancelRunnable($RUNNABLE)V"
private const val POST_DELAYED = "$QUEUE->postRunnable(${RUNNABLE}J)Z"
private const val MAX = "Ljava/lang/Math;->max(II)I"

/** What may leave the number of pieces in its register: a copy, a call's answer or a small constant. */
private val COUNT_WRITES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_RESULT, Opcode.CONST_4)

/** Where startDownloadRequest knows how many pieces it asks for, and the registers holding that count and the download. */
internal class SpeedLimitPlan(val method: MutableMethod, val at: Int, val count: Int, val self: Int) {
    fun insert(target: MutableMethod = method) = target.addInstructionsAtControlFlowLabel(at, """
        invoke-static {v$self, v$count}, $SPEED_LIMIT_PIECES
        move-result v$count
    """)

    /** The same hook and stubs built on copies, so a refusal comes before the app is touched. */
    fun rehearse(context: BytecodePatchContext) {
        insert(MutableMethod(ImmutableMethod.of(method)))
        context.writeSpeedStubs(install = false)
    }

    fun apply(context: BytecodePatchContext) {
        context.writeSpeedStubs(install = true)
        insert()
    }
}

/**
 * FileLoadOperation.startDownloadRequest(int) sends the next pieces of a download. It works out how
 * many, one or up to its request limit less the ones on their way, then loops that many times. The
 * runtime is asked for that count once, where the ways to it meet, right before Telegram looks for a
 * fresh file reference, and answers fewer or none while the speed limit says wait. Zero turns the
 * loop into nothing, so no state moves.
 *
 * What starts a waiting download again is Telegram's own. 13.4.6 has pacedDownloadRequest, a
 * runnable that runs startDownloadRequest only while the download is still running and not paused,
 * and startDownloadRequest cancels it first thing, but nothing in this build ever posts it. The
 * runtime posts it on Telegram's download queue, so each download has one timer and a paused or
 * cancelled one stays stopped.
 */
internal fun BytecodePatchContext.resolveSpeedLimit(): SpeedLimitPlan {
    controlHook(SPEED_LIMIT, "pieces", listOf(OBJECT, "I"), "I")
    controlHook(SPEED_LIMIT, "pieceSize", listOf(OBJECT), "I")
    controlHook(SPEED_LIMIT, "total", listOf(OBJECT), "J")
    controlHook(SPEED_LIMIT, "requested", listOf(OBJECT), "J")
    controlHook(SPEED_LIMIT, "readers", listOf(OBJECT), LIST)
    controlHook(SPEED_LIMIT, "later", listOf(OBJECT, "J"), "V")
    controlMembers(LOAD_OPERATION, "currentDownloadChunkSize:I", "totalBytesCount:J", "requestedBytesCount:J",
        "streamListeners:$LIST", "pacedDownloadRequest:$RUNNABLE")
    controlMembers("Lorg/telegram/messenger/Utilities;", "static stageQueue:$QUEUE")
    controlMembers(QUEUE, "postRunnable(${RUNNABLE}J)Z")

    val owner = tgMutableClassDefByOrNull(LOAD_OPERATION)
    controlShape(owner != null, "Telegram's file downloader is missing")
    val method = owner!!.methods.filter { it.origName == "startDownloadRequest" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.origReturnType == "V" && it.implementation != null
    }.controlSingle("the download's piece requests")
    val body = method.controlBody()
    val flow = ControlFlow.of(method)

    // One timer for each download: a new round of requests drops the one before it, whatever comes next.
    val timer = body.indices.filter { body[it].controlRef() == PACED_REQUEST }.controlSingle("the download's own timer")
    controlShape((0..timer).all { flow.normal[it].toSet() == setOf(it + 1) } &&
        body.take(timer).any { it.controlRef() == STAGE_QUEUE } && body[timer + 1].controlRef() == CANCEL_RUNNABLE,
        "a new round of pieces no longer drops the download's timer first")
    controlShape(timerChecksState(method), "the download's timer no longer checks that the download still runs")

    val at = body.indices.filter { body[it].opcode == Opcode.IGET_BOOLEAN && body[it].controlRef() == REQUESTED_REFERENCE }
        .controlSingle("the check for a fresh file reference")
    val self = (body[at] as TwoRegisterInstruction).registerB
    val count = (body.getOrNull(at - 1) as? OneRegisterInstruction)?.registerA
    controlShape(count != null && maxOf(count, self) <= 15 && count != self, "the number of pieces moved past the short instruction forms")
    val writes = flow.writesReaching(at, count!!)
    controlShape(writes.isNotEmpty() && writes.all { it >= 0 && body[it].opcode in COUNT_WRITES } &&
        body.take(at).count { it.controlRef() == MAX } == 2, "the number of pieces is no longer settled in one place")
    controlShape((at + 1 until body.size).any { body[it].opcode == Opcode.IF_GE && body[it].namedRegisters().getOrNull(1) == count &&
        writes.all { write -> write in flow.writesReaching(it, count) } }, "the piece requests no longer loop up to that number")
    return SpeedLimitPlan(method, at, count, self)
}

/**
 * Whether the runnable a download keeps in pacedDownloadRequest, which R8 merges with its other
 * ones, still reads the download's state and its paused flag right before it sends the next pieces.
 * The state is the one [requests] turns away on.
 */
private fun BytecodePatchContext.timerChecksState(requests: MutableMethod): Boolean {
    val owner = tgMutableClassDefByOrNull(LOAD_OPERATION) ?: return false
    val made = owner.methods.filter { it.name == "<init>" }.flatMap { init ->
        val body = init.controlBody()
        body.indices.filter { body[it].opcode == Opcode.IPUT_OBJECT && body[it].controlRef() == PACED_REQUEST }.mapNotNull { put ->
            val register = (body[put] as TwoRegisterInstruction).registerA
            body.take(put).lastOrNull { it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == register }?.controlRef()
        }
    }.toSet()
    val run = made.singleOrNull()?.let { tgMutableClassDefByOrNull(it) }?.methods
        ?.singleOrNull { it.name == "run" && it.parameterTypes.isEmpty() } ?: return false
    val states = requests.controlBody().mapNotNull { instruction ->
        instruction.controlField()?.toString()?.takeIf { instruction.opcode in STATE_READS }
    }.toSet()
    val body = run.controlBody()
    return body.indices.any { at ->
        at >= 4 && body[at].controlRef() == START_REQUEST && body[at - 1].opcode == Opcode.IF_NEZ && body[at - 2].controlRef() == LOAD_PAUSED &&
            body[at - 3].opcode == Opcode.IF_NE && body[at - 4].opcode in STATE_READS && body[at - 4].controlField()?.toString() in states
    }
}

/** R8 keeps the state in a byte where it fits. */
private val STATE_READS = setOf(Opcode.IGET, Opcode.IGET_BYTE)

/** The runtime's look at a download, and its way to Telegram's timer. */
private fun BytecodePatchContext.writeSpeedStubs(install: Boolean) {
    fun stub(name: String, registers: Int, smali: String) = writeStub(SPEED_LIMIT, name, registers, smali, install)
    stub("pieceSize", 1, """
        check-cast p0, $LOAD_OPERATION
        iget p0, p0, $LOAD_OPERATION->currentDownloadChunkSize:I
        return p0
    """)
    for ((name, field) in listOf("total" to "totalBytesCount", "requested" to "requestedBytesCount")) stub(name, 3, """
        check-cast p0, $LOAD_OPERATION
        iget-wide v0, p0, $LOAD_OPERATION->$field:J
        return-wide v0
    """)
    stub("readers", 1, """
        check-cast p0, $LOAD_OPERATION
        iget-object p0, p0, $LOAD_OPERATION->streamListeners:$LIST
        return-object p0
    """)
    stub("later", 5, """
        check-cast p0, $LOAD_OPERATION
        sget-object v0, $STAGE_QUEUE
        iget-object v1, p0, $PACED_REQUEST
        invoke-virtual {v0, v1, p1, p2}, $POST_DELAYED
        return-void
    """)
}
