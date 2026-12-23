/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIDEO_FILES = "$EXTENSION_PACKAGE/misc/VideoFiles;"
internal const val VIDEO_FILES_PLAYS = "$VIDEO_FILES->plays(Ljava/lang/Object;)I"
internal const val VIDEO_FILES_STREAMS = "$VIDEO_FILES->streams(Ljava/lang/Object;)I"
internal const val VIDEO_FILES_STORED = "$VIDEO_FILES->stored(Ljava/lang/Object;)Z"
internal const val VIDEO_FILES_STORED_MESSAGE = "$VIDEO_FILES->storedMessage(Ljava/lang/Object;)Z"
internal const val IS_VIDEO_DOCUMENT = "$EXTERNAL_MESSAGE->isVideoDocument($EXTERNAL_DOCUMENT)Z"
internal const val IS_VIDEO_MESSAGE = "$EXTERNAL_MESSAGE->isVideoMessage(Lorg/telegram/tgnet/TLRPC\$Message;)Z"
internal const val LOADER_DIRECTORY = "$EXTERNAL_LOADER->getDirectory(I)Ljava/io/File;"
internal const val VF_SEND_HELPER = "Lorg/telegram/messenger/SendMessagesHelper;"
private const val VF_OBJECT = "Ljava/lang/Object;"
private const val VF_STRING = "Ljava/lang/String;"
private const val VF_LIST = "Ljava/util/ArrayList;"
private const val VF_TL_MESSAGE = "Lorg/telegram/tgnet/TLRPC\$Message;"
internal const val VF_ATTRIBUTE = "Lorg/telegram/tgnet/TLRPC\$DocumentAttribute;"
internal const val VF_NAME = "Lorg/telegram/tgnet/TLRPC\$TL_documentAttributeFilename;"
internal const val VF_ENCRYPTED = "Lorg/telegram/tgnet/TLRPC\$TL_documentEncrypted;"
private const val VF_LABEL = "hush_stock"
internal const val VF_PHOTO_VIEWER = "Lorg/telegram/ui/PhotoViewer;"
/** How many instructions after its video question a class outside FileLoader may pick the folder it reads from. */
private const val DIRECTORY_REACH = 8
/** Places outside FileLoader that pick a video's folder: ImageLoader's preview task and PhotoViewer's bot results. */
private const val FOLDER_PICKS = 2
/** The instructions each entry hook adds. */
internal const val VIDEO_FILES_ENTRY_SIZE = 5

/** A hook at the start of [method]: [hook] is asked about its first register, and a yes returns true. */
internal class VideoFilesEntry(val method: MutableMethod, val hook: String) {
    val code get() = """
        invoke-static/range {p0 .. p0}, $hook
        move-result v0
        if-eqz v0, :$VF_LABEL
        const/4 v0, 0x1
        return v0
    """
}

/**
 * The video question at [index] of [method], [asks] (Telegram's isVideoDocument or isVideoMessage),
 * which gets Telegram's own answer through [hook] instead.
 */
internal class VideoFilesSwap(val method: MutableMethod, val index: Int, val asks: String, val hook: String)

/** Everything found and checked before anything is edited, or [missing], why this build can't have it. */
internal class VideoFilesPlan(val entries: List<VideoFilesEntry>, val swaps: List<VideoFilesSwap>, val missing: String?) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        for ((method, sites) in swaps.groupBy { it.method }) {
            val target = into(method)
            for (site in sites) {
                val call = target.getInstruction(site.index)
                val registers = call.namedRegisters()
                videoFilesFit(call.isQuestion(site.asks) && registers.size == 1, "a video question moved")
                target.replaceInstruction(site.index, if (call.opcode == Opcode.INVOKE_STATIC_RANGE) {
                    "invoke-static/range {v${registers.single()} .. v${registers.single()}}, ${site.hook}"
                } else {
                    "invoke-static {v${registers.single()}}, ${site.hook}"
                })
            }
        }
        for (entry in entries) {
            val target = into(entry.method)
            val before = target.realInstructions()
            target.addInstructionsAtControlFlowLabel(0, entry.code, ExternalLabel(VF_LABEL, target.getInstruction(0)))
            // A patcher before 2.9 drops an instruction it can't build and only logs it.
            videoFilesFit(target.realInstructions() - before == VIDEO_FILES_ENTRY_SIZE, "the video file hooks didn't compile whole")
        }
    }

    /** The same edits on copies, so a register or smali problem shows before the app is touched. */
    fun rehearse() = apply { MutableMethod(ImmutableMethod.of(it)) }

    /** A hook of an odd length can add or drop the nop that aligns a payload, so those don't count. */
    private fun MutableMethod.realInstructions() = implementation!!.instructions.count { it.opcode != Opcode.NOP }
}

/** One stub of the extension: its signature, and the Telegram code the patch gives it. */
private class VideoFilesStub(val name: String, val parameters: List<String>, val result: String, val registers: Int, val smali: String)

/** A stub that answers one of a document's fields. */
private fun documentField(name: String, field: String, type: String) = when (type) {
    "J" -> VideoFilesStub(name, listOf(VF_OBJECT), type, 3, """
        check-cast p0, $EXTERNAL_DOCUMENT
        iget-wide v0, p0, $EXTERNAL_DOCUMENT->$field:$type
        return-wide v0
    """)
    "I" -> VideoFilesStub(name, listOf(VF_OBJECT), type, 1, """
        check-cast p0, $EXTERNAL_DOCUMENT
        iget p0, p0, $EXTERNAL_DOCUMENT->$field:$type
        return p0
    """)
    else -> VideoFilesStub(name, listOf(VF_OBJECT), type, 1, """
        check-cast p0, $EXTERNAL_DOCUMENT
        iget-object p0, p0, $EXTERNAL_DOCUMENT->$field:$type
        return-object p0
    """)
}

private val VIDEO_FILES_STUBS = listOf(
    VideoFilesStub("messageDocument", listOf(VF_OBJECT), VF_OBJECT, 1, """
        check-cast p0, $EXTERNAL_MESSAGE
        invoke-virtual {p0}, $EXTERNAL_MESSAGE->getDocument()$EXTERNAL_DOCUMENT
        move-result-object p0
        return-object p0
    """),
    VideoFilesStub("documentEncrypted", listOf(VF_OBJECT), "Z", 1, """
        instance-of p0, p0, $VF_ENCRYPTED
        return p0
    """),
    documentField("documentId", "id", "J"),
    documentField("documentHash", "access_hash", "J"),
    documentField("documentDc", "dc_id", "I"),
    documentField("documentSize", "size", "J"),
    documentField("documentMime", "mime_type", VF_STRING),
    documentField("documentAttributes", "attributes", VF_LIST),
    VideoFilesStub("attributeIsName", listOf(VF_OBJECT), "Z", 1, """
        instance-of p0, p0, $VF_NAME
        return p0
    """),
    VideoFilesStub("attributeName", listOf(VF_OBJECT), VF_STRING, 1, """
        check-cast p0, $VF_ATTRIBUTE
        iget-object p0, p0, $VF_ATTRIBUTE->file_name:$VF_STRING
        return-object p0
    """),
    VideoFilesStub("stockIsVideoDocument", listOf(VF_OBJECT), "Z", 1, """
        check-cast p0, $EXTERNAL_DOCUMENT
        invoke-static {p0}, $IS_VIDEO_DOCUMENT
        move-result p0
        return p0
    """),
    VideoFilesStub("stockIsVideoMessage", listOf(VF_OBJECT), "Z", 1, """
        check-cast p0, $VF_TL_MESSAGE
        invoke-static {p0}, $IS_VIDEO_MESSAGE
        move-result p0
        return p0
    """),
)

/** Gives the stubs their code. With [install] false it only builds and checks them. */
internal fun BytecodePatchContext.writeVideoFilesStubs(install: Boolean = true) {
    for (stub in VIDEO_FILES_STUBS) writeStub(VIDEO_FILES, stub.name, stub.registers, stub.smali, install)
}

/** Why this build's video files can't play in Telegram's player. */
private class NoVideoFiles(why: String) : Exception(why)

private fun videoFilesFit(ok: Boolean, why: String) {
    if (!ok) throw NoVideoFiles(why)
}

private fun Instruction.isQuestion(asks: String) =
    (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) && controlRef() == asks

/** Each of [method]'s calls of isVideoDocument and isVideoMessage, swapped for Telegram's own answer. */
private fun stockAnswers(method: MutableMethod): List<VideoFilesSwap> {
    val body = method.controlBody()
    return body.indices.mapNotNull { at ->
        when {
            body[at].isQuestion(IS_VIDEO_DOCUMENT) -> VideoFilesSwap(method, at, IS_VIDEO_DOCUMENT, VIDEO_FILES_STORED)
            body[at].isQuestion(IS_VIDEO_MESSAGE) -> VideoFilesSwap(method, at, IS_VIDEO_MESSAGE, VIDEO_FILES_STORED_MESSAGE)
            else -> null
        }
    }
}

/**
 * Telegram treats a document as a video only when it has a video attribute, and streams a message's
 * video only when that attribute says it can. A video sent as a file has just its name, so it shows
 * as a file and downloads before it opens. Its own streamMkv debug switch says yes to both for one
 * kind of file, and this does the same for the files its player plays, at the start of both:
 *  - MessageObject.isVideoDocument(document), which every bubble, tap and viewer asks,
 *  - MessageObject.canStreamVideo(), which the chat and the viewer ask before streaming.
 *
 * The same question picks the folder a file is saved in: in FileLoader, which saves, finds and
 * names a document's file, where ImageLoader reads a video's file for its preview, and where
 * PhotoViewer finds a bot's inline result. Those get
 * Telegram's own answer, so a file saved before the switch went on is still found. So does every
 * question SendMessagesHelper asks, so what's sent or forwarded is exactly what Telegram sends.
 * The shared media tabs file a message by its attributes, not by these questions, so a video file
 * stays under Files.
 */
internal fun BytecodePatchContext.resolveVideoFiles(): VideoFilesPlan {
    requireStatusMethod("videoFiles")
    controlHook(VIDEO_FILES, "plays", listOf(VF_OBJECT), "I")
    controlHook(VIDEO_FILES, "streams", listOf(VF_OBJECT), "I")
    controlHook(VIDEO_FILES, "stored", listOf(VF_OBJECT), "Z")
    controlHook(VIDEO_FILES, "storedMessage", listOf(VF_OBJECT), "Z")
    for (stub in VIDEO_FILES_STUBS) controlHook(VIDEO_FILES, stub.name, stub.parameters, stub.result)
    return try {
        videoFiles().also {
            it.rehearse()
            writeVideoFilesStubs(install = false)
        }
    } catch (missing: NoVideoFiles) {
        VideoFilesPlan(emptyList(), emptyList(), missing.message)
    } catch (refused: PatchException) {
        VideoFilesPlan(emptyList(), emptyList(), refused.message)
    } catch (failed: RuntimeException) {
        // Code this build reads in a way nothing here expected.
        VideoFilesPlan(emptyList(), emptyList(), "the way documents become videos can't be read (${failed.javaClass.simpleName}: ${failed.message})")
    }
}

private fun BytecodePatchContext.videoFiles(): VideoFilesPlan {
    controlMembers(EXTERNAL_MESSAGE, "getDocument()$EXTERNAL_DOCUMENT", "static isVideoDocument($EXTERNAL_DOCUMENT)Z",
        "static isVideoMessage($VF_TL_MESSAGE)Z", "canStreamVideo()Z")
    controlMembers(EXTERNAL_DOCUMENT, "id:J", "access_hash:J", "dc_id:I", "size:J", "mime_type:$VF_STRING", "attributes:$VF_LIST")
    controlMembers(VF_ATTRIBUTE, "file_name:$VF_STRING")
    controlMembers(VF_NAME)
    controlMembers(VF_ENCRYPTED)
    controlMembers(EXTERNAL_LOADER, "static getDirectory(I)Ljava/io/File;")

    val message = tgMutableClassDefByOrNull(EXTERNAL_MESSAGE) ?: throw NoVideoFiles("MessageObject is missing")
    fun one(name: String, parameters: List<String>, static: Boolean): MutableMethod = message.methods.filter {
        it.origName == name && it.origParameterTypes == parameters && it.origReturnType == "Z" && it.implementation != null &&
            AccessFlags.STATIC.isSet(it.accessFlags) == static
    }.singleOrNull() ?: throw NoVideoFiles("MessageObject no longer has one $name")
    val question = one("isVideoDocument", listOf(EXTERNAL_DOCUMENT), static = true)
    val stream = one("canStreamVideo", emptyList(), static = false)
    val entries = listOf(entry(question, VIDEO_FILES_PLAYS, "whether a document is a video"),
        entry(stream, VIDEO_FILES_STREAMS, "whether a message's video can stream"))

    // FileLoader keeps its folders: every video question it asks gets Telegram's answer.
    val loader = tgMutableClassDefByOrNull(EXTERNAL_LOADER) ?: throw NoVideoFiles("FileLoader is missing")
    val saved = loader.methods.flatMap { stockAnswers(it) }.filter { it.asks == IS_VIDEO_DOCUMENT }
    videoFilesFit(saved.isNotEmpty(), "FileLoader no longer asks whether a document is a video when it picks a folder")

    // What's sent stays what Telegram sends: SendMessagesHelper picks a message's kind and checks a
    // chat's media rights with these questions.
    val sender = tgMutableClassDefByOrNull(VF_SEND_HELPER) ?: throw NoVideoFiles("SendMessagesHelper is missing")
    val sent = sender.methods.flatMap { stockAnswers(it) }
    videoFilesFit(sent.isNotEmpty(), "SendMessagesHelper no longer asks whether a document is a video")

    // ImageLoader's preview task opens a video's saved file in the folder the answer picks, and
    // PhotoViewer does the same for a bot's inline result. Both keep Telegram's answer, so a file
    // FileLoader saved under documents is read from there.
    val previews = mutableListOf<VideoFilesSwap>()
    forEachClassMentioning(Mention.reference(IS_VIDEO_DOCUMENT) and Mention.reference(LOADER_DIRECTORY)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || cls.origType == EXTERNAL_LOADER) return@forEachClassMentioning
        for (method in tgMutableClassDefBy(cls.type).methods) {
            val body = method.controlBody()
            body.indices.filter { at ->
                body[at].isQuestion(IS_VIDEO_DOCUMENT) && body.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT &&
                    body.subList(minOf(body.size, at + 2), minOf(body.size, at + 2 + DIRECTORY_REACH)).any { it.controlRef() == LOADER_DIRECTORY }
            }.forEach { previews += VideoFilesSwap(method, it, IS_VIDEO_DOCUMENT, VIDEO_FILES_STORED) }
        }
    }
    videoFilesFit(previews.size == FOLDER_PICKS && previews.count { it.method.origDefiningClass == VF_PHOTO_VIEWER } == 1,
        "Telegram no longer picks a video's folder in two places outside FileLoader (${previews.size})")
    return VideoFilesPlan(entries, saved + sent + previews, null)
}

/** The hook at the start of [method]: nothing may jump there, and v0 has to sit below its parameters. */
private fun entry(method: MutableMethod, hook: String, what: String): VideoFilesEntry {
    val flow = ControlFlow.of(method)
    videoFilesFit(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it }, "something jumps back to the start of $what")
    videoFilesFit(method.firstParameter() >= 1, "the question $what has no register to spare")
    return VideoFilesEntry(method, hook)
}

/** The register `p0` names: `this`, or the first parameter of a static method. */
private fun Method.firstParameter(): Int {
    val words = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation!!.registerCount - words
}
