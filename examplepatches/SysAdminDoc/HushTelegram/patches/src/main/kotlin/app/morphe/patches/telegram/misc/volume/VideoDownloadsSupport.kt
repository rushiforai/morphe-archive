/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.requireLocals
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlReceiverAlias
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIDEO_DOWNLOADS = "$EXTENSION_PACKAGE/misc/VideoDownloads;"
internal const val VIDEO_STREAM_OPENED = "$VIDEO_DOWNLOADS->streamOpened(Ljava/lang/Object;)V"
internal const val VIDEO_DOWNLOAD_ASKED = "$VIDEO_DOWNLOADS->downloadAsked(Ljava/lang/Object;)V"
internal const val VIDEO_VIEWER_LEFT = "$VIDEO_DOWNLOADS->viewerLeft(Ljava/lang/Object;)V"
private const val VD_OBJECT = "Ljava/lang/Object;"
private const val VD_STRING = "Ljava/lang/String;"
private const val VD_CANCEL = "$EXTERNAL_LOADER->cancelLoadFile($EXTERNAL_DOCUMENT)V"
private const val VD_GET_DOCUMENT = "$EXTERNAL_MESSAGE->getDocument()$EXTERNAL_DOCUMENT"
internal const val VD_LOAD = "loadFile($EXTERNAL_DOCUMENT${VD_OBJECT}II)V"
private const val VD_STREAMS = "$EXTERNAL_STREAM->allStreams:"

/** [code], [size] instructions calling [hook], in front of the instruction at [index] of [method]. */
internal class VideoDownloadsEdit(val method: MutableMethod, val index: Int, val code: String, val size: Int, val hook: String)

/** What the stubs read by this build's names: the stream's document field, and the streams list with its type. */
internal class VideoDownloadsRefs(val document: String, val streams: String, val streamsType: String)

/** The four hooks, found and checked before anything is edited, or [missing], why they can't go in. */
internal class VideoDownloadsPlan(val edits: List<VideoDownloadsEdit>, val refs: VideoDownloadsRefs?, val missing: String?) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        for (edit in edits) {
            val target = into(edit.method)
            val before = target.realInstructions()
            target.addInstructions(edit.index, edit.code)
            // A patcher before 2.9 drops an instruction it can't build and only logs it.
            videoDownloadsFit(target.realInstructions() - before == edit.size, "the video download hooks didn't compile whole")
        }
    }

    /** The same edits on copies, so a register or smali problem shows before the app is touched. */
    fun rehearse() = apply { MutableMethod(ImmutableMethod.of(it)) }

    /** A hook of an odd length can add or drop the nop that aligns a payload, so those don't count. */
    private fun MutableMethod.realInstructions() = implementation!!.instructions.count { it.opcode != Opcode.NOP }
}

/** One stub of the extension: its signature, and the Telegram code the patch gives it. */
private class VideoDownloadsStub(
    val name: String,
    val parameters: List<String>,
    val result: String,
    val registers: Int,
    val smali: (VideoDownloadsRefs) -> String,
)

private val VIDEO_DOWNLOADS_STUBS = listOf(
    VideoDownloadsStub("streamDocument", listOf(VD_OBJECT), VD_OBJECT, 1) { refs ->
        """
        check-cast p0, $EXTERNAL_STREAM
        iget-object p0, p0, ${refs.document}
        return-object p0
        """
    },
    VideoDownloadsStub("streamParent", listOf(VD_OBJECT), VD_OBJECT, 1) {
        """
        check-cast p0, $EXTERNAL_STREAM
        iget-object p0, p0, $EXTERNAL_STREAM->parentObject:$VD_OBJECT
        return-object p0
        """
    },
    VideoDownloadsStub("streamAccount", listOf(VD_OBJECT), "I", 1) {
        """
        check-cast p0, $EXTERNAL_STREAM
        iget p0, p0, $EXTERNAL_STREAM->currentAccount:I
        return p0
        """
    },
    VideoDownloadsStub("fileName", listOf(VD_OBJECT), VD_STRING, 1) {
        """
        check-cast p0, $EXTERNAL_TL_OBJECT
        invoke-static {p0}, $EXTERNAL_LOADER->getAttachFileName($EXTERNAL_TL_OBJECT)$VD_STRING
        move-result-object p0
        return-object p0
        """
    },
    VideoDownloadsStub("loading", listOf("I", VD_STRING), "Z", 2) {
        """
        invoke-static {p0}, $EXTERNAL_LOADER->getInstance(I)$EXTERNAL_LOADER
        move-result-object p0
        invoke-virtual {p0, p1}, $EXTERNAL_LOADER->isLoadingFile($VD_STRING)Z
        move-result p0
        return p0
        """
    },
    // allStreams.containsKey(document.id): a stream that closes takes itself off the list.
    VideoDownloadsStub("streaming", listOf(VD_OBJECT), "Z", 3) { refs ->
        """
        check-cast p0, $EXTERNAL_DOCUMENT
        iget-wide v0, p0, $EXTERNAL_DOCUMENT->id:J
        invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v0
        sget-object v1, ${refs.streams}
        invoke-virtual {v1, v0}, ${refs.streamsType}->containsKey($VD_OBJECT)Z
        move-result v0
        return v0
        """
    },
    // Telegram's own cancel, which keeps the part already downloaded.
    VideoDownloadsStub("cancel", listOf("I", VD_OBJECT), "V", 2) {
        """
        invoke-static {p0}, $EXTERNAL_LOADER->getInstance(I)$EXTERNAL_LOADER
        move-result-object p0
        check-cast p1, $EXTERNAL_DOCUMENT
        invoke-virtual {p0, p1}, $VD_CANCEL
        return-void
        """
    },
)

/** Why this build's video downloads can't be stopped. */
private class NoVideoDownloads(why: String) : Exception(why)

private fun videoDownloadsFit(ok: Boolean, why: String) {
    if (!ok) throw NoVideoDownloads(why)
}

/** The runtime the hooks and stubs belong to, the extension's own, so a change there refuses the patch. */
internal fun BytecodePatchContext.requireVideoDownloadsRuntime() {
    requireStatusMethod("stopVideoDownloads")
    for (hook in listOf("streamOpened", "downloadAsked", "viewerLeft")) controlHook(VIDEO_DOWNLOADS, hook, listOf(VD_OBJECT), "V")
    for (stub in VIDEO_DOWNLOADS_STUBS) controlHook(VIDEO_DOWNLOADS, stub.name, stub.parameters, stub.result)
}

/** Gives the stubs their code. With [install] false it only builds and checks them. */
internal fun BytecodePatchContext.writeVideoDownloadsStubs(refs: VideoDownloadsRefs, install: Boolean = true) {
    for (stub in VIDEO_DOWNLOADS_STUBS) writeStub(VIDEO_DOWNLOADS, stub.name, stub.registers, stub.smali(refs), install)
}

/**
 * Finds where a stream starts, where a download is asked for and where the viewer leaves a video:
 *  - the streaming loader's open, right after it puts itself on its list of open streams, which is
 *    before it asks the loader for the file.
 *  - the loader's public download call for a document, which the chat's arrow, auto-download, the
 *    viewer's own auto-download and the Downloads list all go through. A stream doesn't.
 *  - the viewer's close and its move to another item, the two places it cancels the download of
 *    the message it shows. The close is the one that first asks whether the message was marked for
 *    the Downloads list. Each hands that message over first thing.
 */
internal fun BytecodePatchContext.resolveVideoDownloads(): VideoDownloadsPlan {
    requireVideoDownloadsRuntime()
    return try {
        videoDownloads().also {
            it.rehearse()
            writeVideoDownloadsStubs(it.refs!!, install = false)
        }
    } catch (missing: NoVideoDownloads) {
        VideoDownloadsPlan(emptyList(), null, missing.message)
    } catch (refused: PatchException) {
        VideoDownloadsPlan(emptyList(), null, refused.message)
    } catch (failed: RuntimeException) {
        // Code this build reads in a way nothing here expected.
        VideoDownloadsPlan(emptyList(), null, "the way videos stream can't be read (${failed.javaClass.simpleName}: ${failed.message})")
    }
}

private fun BytecodePatchContext.videoDownloads(): VideoDownloadsPlan {
    controlMembers(
        EXTERNAL_LOADER, "static getInstance(I)$EXTERNAL_LOADER", "static getAttachFileName($EXTERNAL_TL_OBJECT)$VD_STRING",
        "isLoadingFile($VD_STRING)Z", "cancelLoadFile($EXTERNAL_DOCUMENT)V", VD_LOAD,
    )
    controlMembers(EXTERNAL_MESSAGE, "getDocument()$EXTERNAL_DOCUMENT", "putInDownloadsStore:Z")
    controlMembers(EXTERNAL_STREAM, "currentAccount:I", "parentObject:$VD_OBJECT")
    controlMembers(EXTERNAL_DOCUMENT, "id:J")
    val (open, refs) = streamOpen()
    return VideoDownloadsPlan(listOf(open, downloadAsk()) + viewerLeaves(), refs, null)
}

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/** Throws unless nothing jumps to [index] but the instruction before it, and no handler starts there. */
private fun Method.reachedOnlyInOrder(index: Int, what: String) {
    val flow = ControlFlow.of(this)
    val jumps = flow.normal.withIndex().any { (from, next) -> index in next && from != index - 1 }
    videoDownloadsFit(!jumps && flow.exceptional.none { index in it }, "something jumps into $what")
}

/** The streaming loader's open, after it lists itself under its document's id. */
private fun BytecodePatchContext.streamOpen(): Pair<VideoDownloadsEdit, VideoDownloadsRefs> {
    val stream = tgMutableClassDefByOrNull(EXTERNAL_STREAM) ?: throw NoVideoDownloads("Telegram's streaming loader is missing")
    val open = stream.methods.filter {
        it.name == "open" && !it.isStatic() && it.returnType == "J" && it.parameterTypes.size == 1 && it.implementation != null
    }.controlSingle("streaming loader's open")
    val body = open.controlBody()
    // The list read into the register the put names, with nothing written over it in between.
    fun listRead(at: Int): Instruction? {
        val map = body[at].namedRegisters().first()
        val write = (at - 1 downTo 0).firstOrNull { i -> body[i].writes(map) } ?: return null
        return body[write].takeIf { it.opcode == Opcode.SGET_OBJECT && it.controlRef()?.startsWith(VD_STREAMS) == true }
    }
    val put = body.indices.filter { i ->
        val call = body[i].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.call()
        call != null && call.name == "put" && call.parameterTypes.size == 2 && listRead(i) != null
    }.controlSingle("the streaming loader putting itself on its list")
    val list = listRead(put)!!.controlField()!!
    val self = body[put].namedRegisters()[2]
    try {
        if (self == open.localRegisterCount()) open.requireThisIntact("Keep videos muted on volume keys", listOf(put))
        else open.controlReceiverAlias(self, put)
    } catch (changed: PatchException) {
        throw NoVideoDownloads("the streaming loader lists something other than itself")
    }
    val after = put + 1 + if (body.getOrNull(put + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) 1 else 0
    videoDownloadsFit(after <= body.lastIndex, "the streaming loader ends where it lists itself")
    open.reachedOnlyInOrder(after, "the streaming loader where it lists itself")

    val document = stream.fields.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && (it.type == EXTERNAL_DOCUMENT || it.type == "Lorg/telegram/tgnet/TLRPC\$TL_document;")
    }.controlSingle("the streaming loader's document")
    val refs = VideoDownloadsRefs("${document.definingClass}->${document.name}:${document.type}", list.toString(), list.type)
    for ((reference, static) in listOf(refs.document to false, refs.streams to true)) {
        try {
            requireReachable(reference, static)
        } catch (failed: PatchException) {
            throw NoVideoDownloads("$reference isn't reachable from the extension")
        }
    }
    return VideoDownloadsEdit(open, after, "invoke-static/range {v$self .. v$self}, $VIDEO_STREAM_OPENED", 1, VIDEO_STREAM_OPENED) to refs
}

/** The loader's download call for a document, which hands the document over first thing. */
private fun BytecodePatchContext.downloadAsk(): VideoDownloadsEdit {
    val loader = tgMutableClassDefBy(EXTERNAL_LOADER)
    val load = loader.methods.filter { "${it.origName}${it.origDescriptor}" == VD_LOAD && !it.isStatic() }.controlSingle("the loader's download call")
    load.reachedOnlyInOrder(0, "the start of the loader's download call")
    val document = load.parameterRegisterNumber(0)
    return VideoDownloadsEdit(load, 0, "invoke-static/range {v$document .. v$document}, $VIDEO_DOWNLOAD_ASKED", 1, VIDEO_DOWNLOAD_ASKED)
}

/** The viewer's close and its move to another item, each handing over the message it shows first thing. */
private fun BytecodePatchContext.viewerLeaves(): List<VideoDownloadsEdit> {
    val viewer = tgMutableClassDefByOrNull(PHOTO_VIEWER) ?: throw NoVideoDownloads("the video viewer is missing")
    val message = tgClassDefByOrNull(EXTERNAL_MESSAGE)!!.type
    val cancelling = viewer.methods.filter { !it.isStatic() && it.returnType == "V" }
        .mapNotNull { method -> cancelledMessage(method, viewer.type, message)?.let { method to it } }
    val close = cancelling.filter { (method, _) ->
        method.controlBody().any { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == EXTERNAL_MARK }
    }.controlSingle("the video viewer's close")
    val move = cancelling.filter { (method, _) -> method.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") }
        .controlSingle("the video viewer's move to another item")
    val field = listOf(close.second, move.second).distinct().controlSingle("the message the video viewer shows")
    return listOf(close.first, move.first).map { method ->
        method.requireLocals("Keep videos muted on volume keys", 1)
        method.reachedOnlyInOrder(0, "the start of the video viewer's ${if (method === close.first) "close" else "move to another item"}")
        VideoDownloadsEdit(method, 0, """
            move-object/from16 v0, p0
            iget-object v0, v0, $field
            invoke-static {v0}, $VIDEO_VIEWER_LEFT
        """, 3, VIDEO_VIEWER_LEFT)
    }
}

/**
 * The viewer's field whose message [method] cancels the download of, the way Telegram writes it:
 * the field read, its document asked for, and that document handed to the loader's cancel.
 */
private fun cancelledMessage(method: MutableMethod, viewer: String, message: String): String? {
    val body = method.controlBody()
    return (0..body.size - 4).mapNotNull { i ->
        val field = body[i].takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField() ?: return@mapNotNull null
        val held = body[i].namedRegisters().first()
        val document = (body[i + 2] as? OneRegisterInstruction)?.registerA
        val fits = field.definingClass == viewer && field.type == message &&
            body[i + 1].opcode == Opcode.INVOKE_VIRTUAL && body[i + 1].controlRef() == VD_GET_DOCUMENT && body[i + 1].namedRegisters() == listOf(held) &&
            body[i + 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
            body[i + 3].opcode == Opcode.INVOKE_VIRTUAL && body[i + 3].controlRef() == VD_CANCEL && body[i + 3].namedRegisters().getOrNull(1) == document
        if (fits) field.toString() else null
    }.distinct().singleOrNull()
}

private fun Instruction.writes(register: Int): Boolean {
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    if (!opcode.setsRegister()) return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}
