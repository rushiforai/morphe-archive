/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val MEDIA = "Lorg/telegram/messenger/MediaController;"
private const val DISPATCH_QUEUE = "Lorg/telegram/messenger/DispatchQueue;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val OBJECT = "Ljava/lang/Object;"

/** What the older recorder's end of a recording reads as stopped and held for sending. */
internal const val HELD_FOR_SENDING = 3

/**
 * What it takes to send a paused clip of Telegram's older recorder by ending the recording.
 *
 * That end runs on the recorder's own queue. It gives up on a recording with no open microphone,
 * which is what a pause leaves behind, unless the recorder's [state] says the recording was stopped
 * and held for sending. Then it sends the clip's file, once, and clears the chat's draft of it.
 */
internal class HeldVoiceSite(
    /** The recorder's queue, and the call Telegram's end of a recording puts its work on it with. */
    val queue: String, val post: String,
    /** The recorder's state, which the send's own choice goes into, and how it's written. */
    val state: String, val write: String,
    /** The class of the work, and the method it sends a held clip with. */
    val work: String, val send: String,
)

/** Finds the older recorder's queue and state from [stop], Telegram's end of a recording, and proves a held clip goes out. */
internal fun BytecodePatchContext.resolveHeldVoice(stop: Method): HeldVoiceSite {
    controlHook(SEND_CONFIRM, "onVoiceQueue", listOf(OBJECT, RUNNABLE), "Z")
    controlHook(SEND_CONFIRM, "holdPausedVoice", listOf(OBJECT), "Z")
    controlMembers(MEDIA, "audioRecorderV2Active:Z", "audioRecorderPaused:Z", "audioRecorder:Landroid/media/AudioRecord;",
        "recordingAudio:Lorg/telegram/tgnet/TLRPC\$TL_document;", "recordingAudioFile:Ljava/io/File;")
    val body = stop.controlBody()
    val flow = ControlFlow.of(stop)

    // The one work it queues for itself: a runnable made here and handed to a queue of the recorder's.
    val (at, work) = body.indices.filter { i ->
        val call = body[i].call()
        body[i].opcode == Opcode.INVOKE_VIRTUAL && call?.origDefiningClass == DISPATCH_QUEUE && call.origParameterTypes == listOf(RUNNABLE)
    }.mapNotNull { i ->
        val made = flow.writesReaching(i, body[i].namedRegisters()[1]).singleOrNull()?.takeIf { it >= 0 }?.let { body[it] }
        if (made?.opcode == Opcode.NEW_INSTANCE) i to made.controlRef()!! else null
    }.controlSingle("the older recorder's queued end of a recording")
    val queue = flow.writesReaching(at, body[at].namedRegisters()[0]).singleOrNull()?.takeIf { it >= 0 }?.let { body[it] }
    controlShape(queue?.opcode == Opcode.IGET_OBJECT && queue.controlField()?.let { it.origDefiningClass == MEDIA && it.origType == DISPATCH_QUEUE } == true,
        "the older recorder's queue is gone")

    // The recorder's state is where the end of a recording puts what it was asked to do, its first parameter.
    val send = stop.implementation!!.registerCount - stop.parameterTypes.sumOf { if (it.toString() == "J") 2L else 1L }.toInt()
    val writes = mapOf(Opcode.IPUT to "iput", Opcode.IPUT_BYTE to "iput-byte")
    val (state, write) = body.indices.filter { i ->
        body[i].opcode in writes && body[i].namedRegisters()[0] == send && body[i].controlField()?.origDefiningClass == MEDIA &&
            flow.writesReaching(i, send) == setOf(-1)
    }.map { body[it].controlRef()!! to writes.getValue(body[it].opcode) }.distinct().controlSingle("the older recorder's state")
    val declared = tgClassDefByOrNull(MEDIA)!!.fields.filter { "$MEDIA->${it.origName}:${it.origType}" == state }.controlSingle("the older recorder's state field")
    val held = tgClassDefByOrNull(MEDIA)!!.fields.filter { "$MEDIA->${it.origName}:${it.origType}" == queue!!.controlRef() }.controlSingle("the older recorder's queue field")
    controlShape(listOf(declared, held).all { AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) },
        "the older recorder's state or queue is inaccessible")

    // The work: straight to one question, is this state "held for sending", and straight from yes to the send.
    val run = tgClassDefByOrNull(work)?.methods?.filter { it.origName == "run" && it.parameterTypes.isEmpty() && it.origReturnType == "V" }.orEmpty()
        .controlSingle("the older recorder's end of a recording")
    val steps = run.controlBody()
    val stepFlow = ControlFlow.of(run)
    val test = steps.indexOfFirst { it.opcode == Opcode.IF_NE || it.opcode == Opcode.IF_EQ || it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
    controlShape(test > 0 && (0 until test).all { stepFlow.normal[it] == listOf(it + 1) } && steps[test].opcode in listOf(Opcode.IF_NE, Opcode.IF_EQ),
        "the older recorder's end of a recording no longer starts with one question")
    val asked = steps[test].namedRegisters().map { stepFlow.writesReaching(test, it).singleOrNull()?.takeIf { from -> from >= 0 }?.let { from -> steps[from] } }
    controlShape(asked.any { it?.controlRef() == state } && asked.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == HELD_FOR_SENDING },
        "the older recorder no longer asks whether a clip is held for sending")
    val yes = if (steps[test].opcode == Opcode.IF_NE) test + 1 else stepFlow.normal[test].filter { it != test + 1 }.controlSingle("the held clip's path")
    val path = generateSequence(yes) { i -> stepFlow.normal[i].singleOrNull() }.take(steps.size).toList()
    controlShape(steps[path.last()].opcode == Opcode.RETURN_VOID, "the held clip's path no longer ends at once")
    val sent = path.mapNotNull { steps[it].call() }.controlSingle("the held clip's send")
    controlShape(sent.origDefiningClass == MEDIA && sent.origParameterTypes == stop.origParameterTypes && sent.origReturnType == "V" &&
        sent.toString() != "${stop.definingClass}->${stop.name}(${stop.parameterTypes.joinToString("")})${stop.returnType}", "the held clip's send changed")
    return HeldVoiceSite(queue!!.controlRef()!!, (body[at] as ReferenceInstruction).reference.toString(), state, write, work, sent.toString())
}

/** The two stubs: work put on the recorder's queue, and a paused clip marked as held for sending while it's still there. */
internal fun BytecodePatchContext.writeHeldVoiceStubs(site: HeldVoiceSite) {
    writeStub(SEND_CONFIRM, "onVoiceQueue", 3, """
        check-cast p0, $MEDIA
        iget-object v0, p0, ${site.queue}
        invoke-virtual {v0, p1}, ${site.post}
        const/4 v0, 0x1
        return v0
    """)
    // Only the older recorder's paused clip with its microphone closed. Anything else ends as it always did.
    writeStub(SEND_CONFIRM, "holdPausedVoice", 2, """
        check-cast p0, $MEDIA
        iget-boolean v0, p0, $MEDIA->audioRecorderV2Active:Z
        if-nez v0, :no
        iget-boolean v0, p0, $MEDIA->audioRecorderPaused:Z
        if-eqz v0, :no
        iget-object v0, p0, $MEDIA->audioRecorder:Landroid/media/AudioRecord;
        if-nez v0, :no
        iget-object v0, p0, $MEDIA->recordingAudio:Lorg/telegram/tgnet/TLRPC${'$'}TL_document;
        if-eqz v0, :no
        iget-object v0, p0, $MEDIA->recordingAudioFile:Ljava/io/File;
        if-eqz v0, :no
        const/4 v0, 0x$HELD_FOR_SENDING
        ${site.write} v0, p0, ${site.state}
        const/4 v0, 0x1
        return v0
        :no
        const/4 v0, 0x0
        return v0
    """)
}
