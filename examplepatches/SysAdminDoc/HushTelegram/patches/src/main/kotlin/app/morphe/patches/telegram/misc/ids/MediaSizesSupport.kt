/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val MEDIA_SIZES = "$EXTENSION_PACKAGE/misc/MediaSizes;"
internal const val MS_LABEL_AT = "$MEDIA_SIZES->labelAt(Landroid/graphics/RectF;)V"
internal const val MS_DRAW = "$MEDIA_SIZES->draw(Ljava/lang/Object;Landroid/graphics/Canvas;)V"
internal const val MS_LENGTH = "$MEDIA_SIZES->length(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"
internal const val MS_MEASURED = "$MEDIA_SIZES->measured(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"
internal const val MS_IMAGE = "Lorg/telegram/messenger/ImageReceiver;"
internal const val MS_LABEL_PAINT = "paintChatTimeBackground"
internal const val MS_RECT_SET = "Landroid/graphics/RectF;->set(FFFF)V"
private const val MS_UTILITIES = "Lorg/telegram/messenger/AndroidUtilities;"
private const val MS_MEDIA = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;"
private const val MS_PHOTO = "Lorg/telegram/tgnet/TLRPC\$Photo;"
private const val MS_PHOTO_SIZE = "Lorg/telegram/tgnet/TLRPC\$PhotoSize;"
private const val MS_DOCUMENT = "Lorg/telegram/tgnet/TLRPC\$Document;"
private const val MS_STRING = "Ljava/lang/String;"
private const val MS_TEXT_PAINT = "Landroid/text/TextPaint;"
/** Telegram's classes a size is read from and written with, which a build has to carry. */
internal val MS_TYPES = setOf(FD_MESSAGE, FD_TL_MESSAGE, MS_MEDIA, MS_PHOTO, MS_PHOTO_SIZE, MS_DOCUMENT, MS_IMAGE, MS_UTILITIES)
private val MS_JUMPS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/** One place a message writes a length: the instruction after the text comes back, `this`, the text, and the hook it goes through. */
internal class LengthSite(val at: Int, val self: Int, val text: Int, val hook: String)

/**
 * Where a message cell's sizes go. [overlays] draws what goes over a cell's picture: its own label
 * is put at the rectangle [rect] just before [labelled], and every way through meets again at
 * [merged], where the size is drawn. [lengths] are the methods that write or measure the length of
 * a voice message, round video or song.
 */
internal class MediaSizesPlan(
    val overlays: MutableMethod,
    val labelled: Int,
    val rect: Int,
    val merged: Int,
    val lengths: Map<MutableMethod, List<LengthSite>>,
    private val stubs: List<Triple<String, Int, String>>,
) {
    val methods: Set<MutableMethod> get() = lengths.keys + overlays

    fun applyTo(context: BytecodePatchContext) {
        write(context, true)
        insertInto(overlays)
        lengths.forEach { (method, sites) -> insertInto(method, sites) }
    }

    /** Builds every stub and puts every hook into a copy first, so one that doesn't fit stops nothing halfway. */
    fun rehearse(context: BytecodePatchContext) {
        write(context, false)
        insertInto(MutableMethod(ImmutableMethod.of(overlays)))
        lengths.forEach { (method, sites) -> insertInto(MutableMethod(ImmutableMethod.of(method)), sites) }
    }

    private fun write(context: BytecodePatchContext, install: Boolean) =
        stubs.forEach { (name, registers, code) -> context.writeStub(MEDIA_SIZES, name, registers, code, install) }

    private fun insertInto(target: MutableMethod) {
        // The lower one first, so the other index still names the instruction it was found at.
        target.addInstructionsAtControlFlowLabel(merged, "invoke-static/range {p0 .. p1}, $MS_DRAW")
        target.addInstructionsAtControlFlowLabel(labelled, "invoke-static {v$rect}, $MS_LABEL_AT")
    }

    private fun insertInto(target: MutableMethod, sites: List<LengthSite>) {
        for (site in sites.sortedByDescending { it.at }) target.addInstructionsAtControlFlowLabel(site.at, """
            invoke-static {v${site.self}, v${site.text}}, ${site.hook}
            move-result-object v${site.text}
        """)
    }
}

private class NoMediaSizes(why: String) : Exception(why)

private fun sizesNeed(ok: Boolean, why: String) {
    if (!ok) throw NoMediaSizes(why)
}

private fun <T> Collection<T>.onlySize(why: String): T {
    sizesNeed(size == 1, "$why is missing or ambiguous")
    return single()
}

/**
 * Media sizes put a message's file size on its picture, or after its length when it has none to
 * draw on. Telegram draws its own label (a video's length, a timer) in one method of the message
 * cell, inside a rectangle it rounds like the picture, with a paint it asks for by name. The size
 * goes on right after, with the same paints, wherever that label ended up. Lengths are written by
 * the method that follows playback and measured by the one that lays a document out, so both get the
 * same text, a song's with room for the ticks where it's measured, and the bubble stays wide enough. A build where any of it can't be found keeps the rest
 * of the patch.
 *
 * @return the plan, and null; or null and why there's none
 */
internal fun BytecodePatchContext.resolveMediaSizes(): Pair<MediaSizesPlan?, String?> = try {
    Pair(mediaSizesPlan().also { it.rehearse(this) }, null)
} catch (missing: NoMediaSizes) {
    Pair(null, missing.message)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

private fun Instruction.rawReference() = (this as ReferenceInstruction).reference.toString()
private fun Instruction.loadsLabelPaint() =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) && controlString() == MS_LABEL_PAINT
private fun ControlFlow.entersOnlyFrom(at: Int, from: Int) =
    instructions.indices.filter { at in normal[it] } == listOf(from) && exceptional.none { at in it }

/** A register an `invoke` can name, v15 or below, that holds `this` at [use]: a copy the method made, or its own. */
private fun Method.thisAt(flow: ControlFlow, use: Int): Int? {
    val self = localRegisterCount()
    val body = flow.instructions
    fun untouched(at: Int) = flow.writesReaching(at, self) == setOf(-1)
    val copies = (0 until use).mapNotNull { at ->
        val moved = body[at].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
            body[at].namedRegisters().getOrNull(1) == self
        val register = body[at].namedRegisters().firstOrNull()
        if (moved && (at == 0 || untouched(at)) && register != null && flow.definitionReaches(at, use, register)) register else null
    }
    return (copies + listOfNotNull(self.takeIf { untouched(use) })).firstOrNull { it <= 15 }
}

private fun BytecodePatchContext.mediaSizesPlan(): MediaSizesPlan {
    requireStatusMethod("mediaSizes")
    controlHook(MEDIA_SIZES, "labelAt", listOf("Landroid/graphics/RectF;"), "V")
    controlHook(MEDIA_SIZES, "draw", listOf("Ljava/lang/Object;", "Landroid/graphics/Canvas;"), "V")
    controlHook(MEDIA_SIZES, "length", listOf("Ljava/lang/Object;", MS_STRING), MS_STRING)
    controlMembers(FD_MESSAGE, "messageOwner:$FD_TL_MESSAGE", "type:I", "getDocument()$MS_DOCUMENT", "isLivePhoto()Z")
    controlMembers(FD_TL_MESSAGE, "media:$MS_MEDIA")
    controlMembers(MS_MEDIA, "photo:$MS_PHOTO")
    controlMembers(MS_PHOTO, "sizes:Ljava/util/ArrayList;")
    controlMembers(MS_PHOTO_SIZE, "size:I")
    controlMembers(MS_DOCUMENT, "size:J")
    controlMembers(MS_IMAGE, "imageX:F", "imageY:F", "imageW:F", "imageH:F", "isVisible:Z")
    controlMembers(MS_UTILITIES, "static formatFileSize(JZZ)$MS_STRING")

    // The label: the one rectangle a (Canvas) method of a class that asks for the label's paint sets
    // right before it reads the picture's rounded corners.
    fun labels(body: List<Instruction>) = body.indices.filter { at ->
        body[at].controlRef() == MS_RECT_SET && (1..2).any { body.getOrNull(at + it)?.controlRef() == "$MS_IMAGE->roundRadius:[I" }
    }
    val owners = classDefsMentioning(Mention.string(MS_LABEL_PAINT)).filter { !it.type.startsWith("Lapp/hushtelegram/") }
    val (cell, drawn) = owners.flatMap { owner -> owner.methods.filter { method ->
        method.origParameterTypes == listOf("Landroid/graphics/Canvas;") && method.origReturnType == "V" &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.controlBody().let { body -> body.any { it.loadsLabelPaint() } && labels(body).isNotEmpty() }
    }.map { owner.type to it } }.onlySize("the label on a message's picture")
    val body = drawn.controlBody()
    val flow = ControlFlow.of(drawn)
    val label = labels(body).onlySize("the rectangle of the label on a message's picture")
    val rect = body[label].namedRegisters().first()
    sizesNeed(rect <= 15 && flow.entersOnlyFrom(label + 1, label), "something jumps into the label on a message's picture")
    // Everything that skips the label from further up jumps to where the drawing goes on after it.
    val merged = body.indices.filter { it < label && body[it].opcode in MS_JUMPS }.flatMap { flow.normal[it] }
        .filter { it > label }.toSet().onlySize("where a message's picture goes on after its label")
    drawn.requireThisIntact("Media sizes", listOf(merged))
    drawn.requireParameterIntact("Media sizes", 0, listOf(merged))

    // What the label is drawn from, each read where the label itself reads it.
    fun source(use: Int, register: Int, why: String): Instruction =
        flow.writesReaching(use, register).map { body.getOrNull(it) }.distinctBy { it?.let { made -> made.opcode to made.controlRef() } }
            .onlySize(why).also { sizesNeed(it != null, "$why is a parameter") }!!
    val placed = (label - 1 downTo 0).firstOrNull { body[it].opcode == Opcode.IGET && body[it].controlRef() == "$MS_IMAGE->imageX:F" }
    sizesNeed(placed != null, "the label is no longer placed by the picture")
    val picture = source(placed!!, body[placed].namedRegisters()[1], "the message's picture")
    sizesNeed(picture.opcode == Opcode.IGET_OBJECT && picture.controlField()?.definingClass == cell, "the message's picture isn't the cell's own")
    val faded = (label - 1 downTo 0).firstOrNull { body[it].controlRef() == "Landroid/graphics/Paint;->getAlpha()I" }
    sizesNeed(faded != null, "the label no longer fades")
    val alpha = body.subList(faded!!, label).filter { it.opcode == Opcode.IGET && it.controlField()?.let { f -> f.definingClass == cell && f.type == "F" } == true }
        .map { it.rawReference() }.toSet().onlySize("how far the label is faded in")
    val back = (label - 1 downTo 0).map { body[it] }.firstOrNull { it.call()?.let { c -> c.definingClass == cell &&
        c.parameterTypes.map { p -> p.toString() } == listOf(MS_STRING) && c.returnType == "Landroid/graphics/Paint;" } == true }
    sizesNeed(back != null, "the label's paint")
    val colored = (label - 1 downTo 0).firstOrNull { body[it].controlRef() == "Landroid/graphics/Paint;->setColor(I)V" }
    sizesNeed(colored != null, "the label's text has no color")
    val (inkRegister, colorRegister) = body[colored!!].namedRegisters()
    val ink = source(colored, inkRegister, "the label's text paint")
    sizesNeed(ink.opcode == Opcode.SGET_OBJECT && ink.controlField()?.type == MS_TEXT_PAINT, "the label's text paint changed")
    val asked = flow.writesReaching(colored, colorRegister).onlySize("the label's text color") - 1
    val color = body.getOrNull(asked)
    sizesNeed(color?.call()?.let { c -> c.definingClass == cell && c.parameterTypes.map { p -> p.toString() } == listOf("I") && c.returnType == "I" } == true,
        "the label's text color changed")
    val key = source(asked, color!!.namedRegisters()[1], "the label's color key")
    sizesNeed(key.opcode == Opcode.SGET && key.controlField()?.type == "I", "the label's color key changed")
    val message = body.filter { it.opcode == Opcode.IGET_OBJECT && it.controlField()?.let { f -> f.definingClass == cell && f.origType == FD_MESSAGE } == true }
        .map { it.rawReference() }.toSet().onlySize("the message a cell shows")
    listOf(message, picture.rawReference(), alpha, back!!.rawReference(), color.rawReference()).forEach { requireReachable(it, false) }
    listOf(ink.rawReference(), key.rawReference()).forEach { requireReachable(it, true) }

    // Lengths: a time as text, from one of Telegram's two time writers, measured right after.
    class Written(val at: Int, val text: Int, val writer: String, val paint: String?)
    fun written(method: Method): List<Written> {
        val code = method.controlBody()
        return code.indices.mapNotNull { at ->
            val call = code[at].call() ?: return@mapNotNull null
            if (code[at].opcode != Opcode.INVOKE_STATIC || call.returnType != MS_STRING ||
                code[at].controlRef()?.startsWith("$MS_UTILITIES->") != true ||
                call.parameterTypes.joinToString("") { it.toString() } !in setOf("IZZ", "II")) return@mapNotNull null
            val text = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single() ?: return@mapNotNull null
            val measured = (at + 2..at + 3).firstOrNull { code.getOrNull(it)?.controlRef() == "Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F" &&
                code[it].namedRegisters().getOrNull(1) == text } ?: return@mapNotNull null
            val paint = (measured - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.SGET_OBJECT &&
                code[it].namedRegisters().single() == code[measured].namedRegisters().first() }?.let { code[it].rawReference() }
            Written(at + 2, text, code[at].rawReference(), paint)
        }
    }
    val owner = tgMutableClassDefBy(cell)
    val progress = owner.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.origReturnType == "V" && written(method).size > 1
    }.onlySize("the method that writes a message's length")
    val laidOut = owner.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.origParameterTypes == listOf("I", FD_MESSAGE) && method.origReturnType == "I" &&
            written(method).isNotEmpty()
    }.onlySize("the method that measures a message's length")
    // The length drawn with the label's own paint is a video's, whose size goes on its picture.
    val running = written(progress).filter { it.paint != ink.rawReference() }
    val writers = running.map { it.writer }.toSet()
    val lengths = linkedMapOf(progress to running, laidOut to written(laidOut).filter { it.writer in writers }).mapValues { (method, places) ->
        sizesNeed(places.isNotEmpty(), "a message's length is no longer written where it was")
        val paths = ControlFlow.of(method)
        places.map { place ->
            val self = method.thisAt(paths, place.at)
            sizesNeed(self != null && place.text <= 15, "a message's length is written without its cell at hand")
            sizesNeed(paths.entersOnlyFrom(place.at, place.at - 1), "something jumps past a message's length")
            LengthSite(place.at, self!!, place.text, if (method == laidOut) MS_MEASURED else MS_LENGTH)
        }
    }

    fun from(type: String, code: String, none: String = "const/4 v0, 0x0\nreturn-object v0") = """
        instance-of v0, p0, $type
        if-eqz v0, :hush_none
        check-cast p0, $type
        $code
        :hush_none
        $none
    """
    val zero = "const/4 v0, 0x0\nreturn v0"
    val stubs = listOf(
        Triple("cellMessage", 2, from(cell, "iget-object v0, p0, $message\nreturn-object v0")),
        Triple("messageType", 2, from(FD_MESSAGE, "iget v0, p0, $FD_MESSAGE->type:I\nreturn v0", "const/4 v0, -0x1\nreturn v0")),
        Triple("livePhoto", 2, from(FD_MESSAGE, "invoke-virtual {p0}, $FD_MESSAGE->isLivePhoto()Z\nmove-result v0\nreturn v0", zero)),
        Triple("documentSize", 3, from(FD_MESSAGE, """
            invoke-virtual {p0}, $FD_MESSAGE->getDocument()$MS_DOCUMENT
            move-result-object p0
            if-eqz p0, :hush_none
            iget-wide v0, p0, $MS_DOCUMENT->size:J
            return-wide v0
        """, "const-wide/16 v0, 0x0\nreturn-wide v0")),
        Triple("messagePhotoSizes", 2, from(FD_MESSAGE, """
            iget-object v0, p0, $FD_MESSAGE->messageOwner:$FD_TL_MESSAGE
            if-eqz v0, :hush_none
            iget-object v0, v0, $FD_TL_MESSAGE->media:$MS_MEDIA
            if-eqz v0, :hush_none
            iget-object v0, v0, $MS_MEDIA->photo:$MS_PHOTO
            if-eqz v0, :hush_none
            iget-object v0, v0, $MS_PHOTO->sizes:Ljava/util/ArrayList;
            return-object v0
        """)),
        Triple("photoSize", 2, from(MS_PHOTO_SIZE, "iget v0, p0, $MS_PHOTO_SIZE->size:I\nreturn v0", zero)),
        Triple("sizeWords", 3, """
            const/4 v0, 0x0
            invoke-static {p0, p1, v0, v0}, $MS_UTILITIES->formatFileSize(JZZ)$MS_STRING
            move-result-object v0
            return-object v0
        """),
        Triple("pictureBounds", 7, from(cell, """
            iget-object v0, p0, ${picture.rawReference()}
            if-eqz v0, :hush_none
            iget-boolean v1, v0, $MS_IMAGE->isVisible:Z
            if-eqz v1, :hush_none
            iget v1, v0, $MS_IMAGE->imageX:F
            iget v2, v0, $MS_IMAGE->imageY:F
            iget v3, v0, $MS_IMAGE->imageW:F
            iget v4, v0, $MS_IMAGE->imageH:F
            add-float/2addr v3, v1
            add-float/2addr v4, v2
            invoke-virtual {p1, v1, v2, v3, v4}, $MS_RECT_SET
            const/4 v0, 0x1
            return v0
        """, zero)),
        Triple("labelAlpha", 2, from(cell, "iget v0, p0, $alpha\nreturn v0", zero)),
        Triple("labelBack", 2, from(cell, """
            const-string v0, "$MS_LABEL_PAINT"
            invoke-virtual {p0, v0}, ${back.rawReference()}
            move-result-object v0
            return-object v0
        """)),
        Triple("labelInk", 1, "sget-object v0, ${ink.rawReference()}\nreturn-object v0"),
        Triple("labelColor", 2, from(cell, """
            sget v0, ${key.rawReference()}
            invoke-virtual {p0, v0}, ${color.rawReference()}
            move-result v0
            return v0
        """, zero)),
    )
    return MediaSizesPlan(
        overlays = owner.methods.single { it.toString() == drawn.toString() },
        labelled = label + 1,
        rect = rect,
        merged = merged,
        lengths = lengths,
        stubs = stubs,
    )
}
