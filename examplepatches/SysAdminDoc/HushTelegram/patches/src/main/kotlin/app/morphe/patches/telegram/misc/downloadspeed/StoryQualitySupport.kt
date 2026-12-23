/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.branchTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy

internal const val STORY_QUALITY = "$EXTENSION_PACKAGE/misc/StoryQuality;"
internal const val STORY_COPIES_HOOK = "$STORY_QUALITY->smallerCopies(Ljava/util/ArrayList;)Ljava/util/ArrayList;"
internal const val STORY_BITRATE_HOOK = "$STORY_QUALITY->videoBitrate(I)I"
internal const val STORY_WIDTH_HOOK = "$STORY_QUALITY->photoWidth(I)I"
internal const val STORY_ITEM = "Lorg/telegram/tgnet/tl/TL_stories\$StoryItem;"
internal const val STORY_DOCUMENT = "Lorg/telegram/tgnet/TLRPC\$Document;"
private const val MESSAGE_MEDIA = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;"
internal const val MEDIA_DOCUMENT = "$MESSAGE_MEDIA->getDocument()$STORY_DOCUMENT"
internal const val MEDIA_COPIES = "$MESSAGE_MEDIA->alt_documents:Ljava/util/ArrayList;"
internal const val STORY_BITRATE_LOG = "story bitrate, original = "
internal const val DECODE_FILE =
    "Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;Landroid/graphics/BitmapFactory\$Options;)Landroid/graphics/Bitmap;"

/** The most Telegram encodes a story video at. */
internal const val STORY_TOP_BITRATE = 3_000_000L

/** The width above which Telegram draws a photo story on its 1080 by 1920 canvas. */
internal const val STORY_WIDE_PHOTO = 900L

/**
 * [hook] answers for the value in [register] just ahead of the instruction at [before], which uses
 * it. A jump to that instruction lands on the hook.
 */
internal class StorySite(val method: MutableMethod, val before: Int, val register: Int, val hook: String) {
    private val code = "invoke-static/range {v$register .. v$register}, $hook\n" +
        (if (hook.endsWith("I")) "move-result" else "move-result-object") + " v$register"

    /** The same edit on a copy, so a smali problem shows before the app is touched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(method)))

    fun insert(target: MutableMethod = method) = target.addInstructionsAtControlFlowLabel(before, code)
}

private fun noStoryJump(why: String): Nothing = throw PatchException("Local controls: a story's $why (before editing)")

private fun Instruction.literal() = (this as? WideLiteralInstruction)?.wideLiteral

/** The one method [wanted] picks in the app's classes naming [mention], open for edits. */
private fun BytecodePatchContext.storyMethod(mention: Mention, what: String, wanted: (Method) -> Boolean): MutableMethod {
    val owner = classDefsMentioning(mention).filter { !it.type.startsWith("Lapp/hushtelegram/") && it.methods.any(wanted) }
        .controlSingle(what)
    return tgMutableClassDefBy(owner.type).methods.filter(wanted).controlSingle(what)
}

/**
 * StoriesController's choice between the copies of a story video. getDocument() has already
 * answered with the copy this account gets, Premium check included, and the smaller copies in
 * alt_documents only come up after it: with none of them, Telegram returns its first answer. The
 * list is all that goes through the extension.
 */
internal fun BytecodePatchContext.resolveStoryCopies(): StorySite {
    requireStatusMethod("bestQualityStories")
    controlHook(STORY_QUALITY, "smallerCopies", listOf("Ljava/util/ArrayList;"), "Ljava/util/ArrayList;")
    val method = storyMethod(Mention.reference(MEDIA_COPIES) and Mention.reference(MEDIA_DOCUMENT), "the choice of a story's copy") {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.origReturnType == STORY_DOCUMENT && it.origParameterTypes == listOf("I", STORY_ITEM) &&
            it.controlBody().any { instruction -> instruction.controlRef() == MEDIA_COPIES }
    }
    val body = method.controlBody()
    val asked = body.indices.filter { body[it].controlRef() == MEDIA_DOCUMENT }.controlSingle("the story's own copy")
    val copies = body.indices.filter { body[it].controlRef() == MEDIA_COPIES }.controlSingle("the story's smaller copies")
    val best = body.getOrNull(asked + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single()
    val register = body[copies].namedRegisters().first()
    val test = body.getOrNull(copies + 1)
    controlShape(best != null && best != register && asked < copies && register < 256 && test?.opcode == Opcode.IF_EQZ &&
        test.namedRegisters() == listOf(register), "a story's copies are no longer tested right after its own one")
    // No list means the first answer, unchanged.
    val target = body.branchTarget(copies + 1, ::noStoryJump)
    controlShape(body[target].opcode == Opcode.RETURN_OBJECT && body[target].namedRegisters() == listOf(best),
        "a story with one copy no longer returns it")
    return StorySite(method, copies + 1, register, STORY_COPIES_HOOK)
}

/** The bitrate a story video is encoded from and the canvas a story photo is drawn on. */
internal class StoryPostPlan(val video: StorySite, val photo: StorySite) {
    private val sites = listOf(video, photo)
    fun rehearse() = sites.forEach { it.rehearse() }
    fun insert() = sites.forEach { it.insert() }
}

/**
 * StoryEntry encodes a video at its own bitrate, held between 500 kbps and 3 Mbps, and one under
 * 1 Mbps at a fixed 2 or 2.5. The measured bitrate goes through the extension as it's stored, ahead
 * of all three, so Telegram's 3 Mbps ceiling still has the last word.
 */
private fun BytecodePatchContext.storyBitrate(): StorySite {
    val method = storyMethod(Mention.string(STORY_BITRATE_LOG), "the story video's bitrate") { method ->
        method.controlBody().any { it.controlString() == STORY_BITRATE_LOG }
    }
    val body = method.controlBody()
    val log = body.indices.filter { body[it].controlString() == STORY_BITRATE_LOG }.controlSingle("the story video's bitrate")
    val field = body.drop(log).firstOrNull { it.opcode == Opcode.IGET }?.controlRef()
    controlShape(field != null, "the story video's own bitrate isn't logged")
    val stores = body.indices.filter { it < log && body[it].opcode == Opcode.IPUT && body[it].controlRef() == field }
    val at = stores.firstOrNull()
    controlShape(at != null && body[at + 1].literal() == 1_000_000L && body[at + 2].opcode == Opcode.IF_GE &&
        body[at + 2].namedRegisters() == listOf(body[at].namedRegisters().first(), body[at + 1].namedRegisters().single()),
        "a story video's bitrate is no longer compared with 1 Mbps")
    val after = body.subList(at!!, log)
    controlShape(after.count { it.literal() == STORY_TOP_BITRATE } == 1 && after.count { it.literal() == 500_000L } == 1 &&
        after.none { (it.literal() ?: 0L) > STORY_TOP_BITRATE && it.opcode == Opcode.CONST },
        "a story video's bitrate is no longer held to 3 Mbps")
    return StorySite(method, at, body[at].namedRegisters().first(), STORY_BITRATE_HOOK)
}

/** StoryEntry draws a photo at 1080 by 1920 when it's wider than 900 at 9 by 16, else at 720 by 1280. */
private fun BytecodePatchContext.storyCanvas(): StorySite {
    val method = storyMethod(Mention.reference(DECODE_FILE) and Mention.literal(STORY_WIDE_PHOTO) and Mention.literal(1920),
        "the story photo's canvas") { method ->
        method.origParameterTypes == listOf("Ljava/lang/String;") && method.origReturnType == "V" && method.controlBody().let { body ->
            body.any { it.controlRef() == DECODE_FILE } && listOf(STORY_WIDE_PHOTO, 720L, 1280L, 1080L, 1920L).all { size -> body.any { it.literal() == size } }
        }
    }
    val body = method.controlBody()
    val at = body.indices.filter { body[it].literal() == STORY_WIDE_PHOTO }.controlSingle("the story photo's canvas")
    val rounded = body.getOrNull(at - 1)
    val test = body.getOrNull(at + 1)
    controlShape(rounded?.opcode == Opcode.FLOAT_TO_INT && test?.opcode == Opcode.IF_GT &&
        test.namedRegisters() == listOf(rounded.namedRegisters().first(), body[at].namedRegisters().single()),
        "a story photo's width no longer picks its canvas")
    val big = body.branchTarget(at + 1, ::noStoryJump)
    controlShape(body[big].literal() == 1080L && body[big + 1].controlField() != null,
        "a wide story photo no longer gets the 1080 by 1920 canvas")
    return StorySite(method, at, rounded!!.namedRegisters().first(), STORY_WIDTH_HOOK)
}

internal fun BytecodePatchContext.resolveStoryPosts(): StoryPostPlan {
    requireStatusMethod("bestQualityStoryPosts")
    controlHook(STORY_QUALITY, "videoBitrate", listOf("I"), "I")
    controlHook(STORY_QUALITY, "photoWidth", listOf("I"), "I")
    return StoryPostPlan(storyBitrate(), storyCanvas())
}
