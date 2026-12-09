/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Contributed by Cuhosuaxemay (https://github.com/Cuhosuaxemay) in pull requests #21 and #35.
 */
package app.zaxor.patches.threads.comments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Filter comments"

/** The extension's filter, and the stubs the patch writes into it. */
internal const val COMMENTS = "$EXTENSION_PACKAGE/comments/CommentFilter;"

/**
 * What parses an opened post's replies: its screen coordinator from 457 on (moved into
 * `.data.repository.` in 458+). Its name survives Redex; its methods' names don't.
 */
internal const val PERMALINK_SCREEN = "Lcom/instagram/barcelona/permalink/data/PermalinkScreenCoordinator;"
internal const val PERMALINK_SCREEN_REPO = "Lcom/instagram/barcelona/permalink/data/repository/PermalinkScreenCoordinator;"

/** The answer Threads parses an opened post's replies from. */
internal const val REPLIES_RESPONSE = "Lcom/instagram/api/schemas/TextAppRepliesResponseIntf;"

/** One reply. A kept schema interface, whose method names Redex renames. */
internal const val THREAD = "Lcom/instagram/api/schemas/ThreadIntf;"

/** One post inside a reply; a reply's text is the text of the post it carries. */
internal const val THREAD_ITEM = "Lcom/instagram/api/schemas/ThreadItemIntf;"

/** A post. A kept class. */
internal const val MEDIA = "Lcom/instagram/feed/media/Media;"

/** A post's text with its mentions and links. A kept schema interface. */
internal const val TEXT_WITH_ENTITIES = "Lcom/instagram/api/schemas/TextWithEntitiesIntf;"

/** The link preview a post carries, when a reply shares a shop link rather than writing it out. */
internal const val LINK_PREVIEW = "Lcom/instagram/api/schemas/LinkPreviewAttachmentIntf;"

/** Pando's field name a post's caption getter checks before it reads the caption. */
internal const val CAPTION_FIELD = "caption"

/** The field Pando's model of a caption reads its text from. */
internal const val CAPTION_TEXT_FIELD = "text"

/** How Pando's generated models read a String field, by the hash of its name. */
internal const val PANDO_STRING_READ = "getStringValueByHashCode"

private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"

/**
 * The coordinator's parse of one opened post's answer: it takes the answer, the coordinator, two
 * state objects and two flags, and answers the next state. A suspend function, so its answer is an
 * object, and the names of its own and the state's types change with every build.
 */
internal object RepliesParseFingerprint : Fingerprint(
    definingClass = PERMALINK_SCREEN,
    returnType = "L",
    parameters = listOf(REPLIES_RESPONSE, PERMALINK_SCREEN, "L", "L", "Z", "Z"),
)

internal object RepliesParseRepoFingerprint : Fingerprint(
    definingClass = PERMALINK_SCREEN_REPO,
    returnType = "L",
    parameters = listOf(REPLIES_RESPONSE, PERMALINK_SCREEN_REPO, "L", "L", "Z", "Z"),
)

internal fun BytecodePatchContext.resolveRepliesParseMethod(): MutableMethod =
    RepliesParseFingerprint.methodOrNull ?: RepliesParseRepoFingerprint.method
/**
 * Takes replies that match the user's patterns, or that carry a link while links are hidden, out of
 * an opened post before Threads parses them into rows.
 *
 * <p>Threads reads the answer's list of replies and parses each one into the row it draws. The
 * patch hands that list to the extension first and parses what comes back, so a reply that is taken
 * out was never parsed, counted or drawn, and the replies that stay keep their order.
 *
 * <p>What a reply says is read from the post it carries. Those reads have a new name in every
 * build, so five of them are written into the extension here: the reply's list of posts, a post's
 * media, a media's own text, the caption Threads keeps beside it, and the address of a link preview
 * the post carries (a reply can share a shop link as an attachment with none of it in its text).
 * Each is found by its shape on a class Threads keeps the name of, the caption by the field names
 * Pando reads it from, and each has to be the only one of its shape, or the patch refuses rather
 * than filtering the wrong thing.
 */
@Suppress("unused")
val filterCommentsPatch = bytecodePatch(
    name = PATCH,
    description = "Leaves out the replies to a post that match words or domains you list, such as the shop link a " +
        "spam reply ends with, before Threads shows them. A second switch under it also hides any reply with a " +
        "web link. The replies that stay keep their order. Starts off. Turn it on and add your list in HushThreads " +
        "settings > Comments.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    compatibleWith(*AppCompatibilities.threads())
    dependsOn(threadsExtensionPatch)

    execute {
        requireStatusMethod("filterComments")

        val parse = resolveRepliesParseMethod()
        val site = parse.replyListSite()
        // Read before the first stub is written, so a refusal leaves the extension as it was.
        val list = (parse.implementation!!.instructions.toList()[site + 1] as OneRegisterInstruction).registerA

        val threadList = threadListGetter()
        val itemMedia = itemMediaGetter()
        val mediaText = mediaTextGetter()
        val textBody = textBodyGetter(mediaText.returnType)
        val caption = captionRead()
        val link = linkRead()
        val url = previewUrlGetter()

        writeStub(
            COMMENTS, "threadItems", 2,
            """
                instance-of v0, p0, $THREAD
                if-eqz v0, :none
                check-cast p0, $THREAD
                invoke-interface { p0 }, $THREAD->${threadList.name}()$LIST
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        writeStub(
            COMMENTS, "itemMedia", 2,
            """
                instance-of v0, p0, $THREAD_ITEM
                if-eqz v0, :none
                check-cast p0, $THREAD_ITEM
                invoke-interface { p0 }, $THREAD_ITEM->${itemMedia.name}()$MEDIA
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        writeStub(
            COMMENTS, "mediaText", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${mediaText.name}()${mediaText.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, ${mediaText.returnType}->${textBody.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )
        writeStub(
            COMMENTS, "mediaCaption", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${caption.getter.name}()${caption.getter.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, ${caption.getter.returnType}->${caption.text}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            COMMENTS, "mediaLink", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${link.info.name}()${link.info.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                ${link.invoke} { v0 }, ${link.info.returnType}->${link.preview.name}()$LINK_PREVIEW
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, $LINK_PREVIEW->${url.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // The range form reaches every register, where { v$list } stops at v15.
        parse.addInstructions(
            site + 2,
            """
                invoke-static/range { v$list .. v$list }, $COMMENTS->filter($LIST)$LIST
                move-result-object v$list
            """,
        )

        enableStatus("filterComments")
    }
}

/**
 * The instruction in [RepliesParseFingerprint]'s method that answers the answer's own list of
 * replies, with the `move-result-object` that follows it one past it: the answer's one no-argument
 * call answering a List whose entries are read as [THREAD], not the related threads beside it.
 */
internal fun Method.replyListSite(): Int = responseListSite(THREAD, PATCH, "reply list")

/**
 * The answer's one no-argument call answering a List whose entries the parse reads as [cast], with
 * the `move-result-object` that follows it one past it. [patch] and [what] name the patch and the
 * list in its refusals.
 */
internal fun Method.responseListSite(cast: String, patch: String, what: String): Int {
    val body = implementation?.instructions?.toList() ?: throw PatchException("$patch: $definingClass->$name has no body")
    val sites = body.indices.filter { index ->
        val reference = body[index].getReference<MethodReference>() ?: return@filter false
        body[index].opcode in setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE) &&
            reference.definingClass == REPLIES_RESPONSE &&
            reference.parameterTypes.isEmpty() &&
            reference.returnType == LIST &&
            body.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            body.iterationCast(index + 1) == cast
    }
    val site = sites.singleOrPatchException("$patch: the opened post's $what in $definingClass->$name")
    // The hook goes in front of the instruction after the move-result-object. A branch or handler
    // landing there would skip it and hand Threads the list untouched, so that build is refused.
    val flow = ControlFlow.of(this)
    val entered = flow.normal.indices.any { from ->
        (from != site + 1 && site + 2 in flow.normal[from]) || site + 2 in flow.exceptional[from]
    }
    if (entered) throw PatchException("$patch: a branch in $definingClass->$name lands right after the $what")
    return site
}

/** The first register an invoke passes, in either its five-register or its range form. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.firstArgument(): Int? = when (this) {
    is FiveRegisterInstruction -> registerC
    is RegisterRangeInstruction -> startRegister
    else -> null
}

/**
 * What the list the `move-result-object` at [result] holds is read as: the type the iterator made
 * from it checks each entry against. Null when the list isn't iterated right after, which is what
 * tells the answer's two lists apart.
 */
internal fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.iterationCast(result: Int): String? {
    val list = (getOrNull(result) as? OneRegisterInstruction)?.registerA ?: return null
    val iterator = (result until minOf(size, result + 8)).firstOrNull { index ->
        (this[index].opcode == Opcode.INVOKE_INTERFACE || this[index].opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
            this[index].firstArgument() == list &&
            (this[index] as ReferenceInstruction).getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/util/List;" && it.name == "iterator"
            } == true
    } ?: return null
    val iteratorRegister = (getOrNull(iterator + 1) as? OneRegisterInstruction)?.registerA ?: return null
    val next = (iterator until minOf(size, iterator + 12)).firstOrNull { index ->
        (this[index].opcode == Opcode.INVOKE_INTERFACE || this[index].opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
            this[index].firstArgument() == iteratorRegister &&
            (this[index] as ReferenceInstruction).getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/util/Iterator;" && it.name == "next"
            } == true
    } ?: return null
    val entry = (getOrNull(next + 1) as? OneRegisterInstruction)?.registerA ?: return null
    val cast = (next until minOf(size, next + 8)).firstOrNull { index ->
        this[index].opcode == Opcode.CHECK_CAST && (this[index] as OneRegisterInstruction).registerA == entry
    } ?: return null
    return (this[cast] as ReferenceInstruction).getReference<TypeReference>()?.type
}

/** The one no-argument method on [THREAD] answering a list: the posts a reply carries, in order. */
internal fun BytecodePatchContext.threadListGetter(): Method =
    classDefBy(THREAD).methods.filter { it.parameterTypes.isEmpty() && it.returnType == LIST }
        .singleOrPatchException("$PATCH: the reply's one no-argument List getter in $THREAD")

/** The one no-argument method on [THREAD_ITEM] answering a post. */
internal fun BytecodePatchContext.itemMediaGetter(): Method =
    classDefBy(THREAD_ITEM).methods.filter { it.parameterTypes.isEmpty() && it.returnType == MEDIA }
        .singleOrPatchException("$PATCH: the post's only no-argument Media getter in $THREAD_ITEM")

/** The one no-argument method on [MEDIA] answering the post's text with its entities. */
internal fun BytecodePatchContext.mediaTextGetter(): Method =
    classDefBy(MEDIA).methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == TEXT_WITH_ENTITIES &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }.singleOrPatchException("$PATCH: the post's one no-argument text getter in $MEDIA")

/**
 * A post's link preview, as the post's info and the preview getter on it, with the invoke that
 * reaches the preview getter: `invoke-interface` when the info's type is an interface, as it is on
 * 457, and `invoke-virtual` when a build makes it a class.
 */
internal class LinkRead(val info: Method, val preview: Method, val invoke: String)

/**
 * The link preview a post carries: a reply can share a shop link as an attachment, with no part of
 * the address in its text, and this is where Threads keeps it. The post's info is the one
 * no-argument getter on [MEDIA] whose answer itself answers a [LINK_PREVIEW], and the info has one
 * no-argument getter answering one.
 */
internal fun BytecodePatchContext.linkRead(): LinkRead {
    val infos = classDefBy(MEDIA).methods.filter { method ->
        method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            classDefByOrNull(method.returnType)?.methods?.any {
                it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW && !AccessFlags.STATIC.isSet(it.accessFlags)
            } == true
    }.singleOrPatchException("$PATCH: the post's one no-argument info getter in $MEDIA")
    val infoType = classDefBy(infos.returnType)
    val previews = infoType.methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == LINK_PREVIEW && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.singleOrPatchException("$PATCH: the info's one no-argument link preview getter in ${infos.returnType}")
    val invoke = if (AccessFlags.INTERFACE.isSet(infoType.accessFlags)) "invoke-interface" else "invoke-virtual"
    return LinkRead(infos, previews, invoke)
}

/**
 * The address of a link preview. Its getter keeps its name, where the schema's other String getters
 * don't, and it's the only one of that name here. The stub calls it with `invoke-interface`, so
 * the kept schema type has to still be an interface.
 */
internal fun BytecodePatchContext.previewUrlGetter(): Method {
    val preview = classDefBy(LINK_PREVIEW)
    if (!AccessFlags.INTERFACE.isSet(preview.accessFlags)) throw PatchException("$PATCH: $LINK_PREVIEW isn't an interface")
    return preview.methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == STRING && it.name == "getUrl"
    }.singleOrPatchException("$PATCH: getUrl on $LINK_PREVIEW")
}

/** The one no-argument method on [TEXT_WITH_ENTITIES]'s class answering a String: the text itself. */
internal fun BytecodePatchContext.textBodyGetter(type: String): Method =
    classDefBy(type).methods.filter { it.parameterTypes.isEmpty() && it.returnType == STRING }
        .singleOrPatchException("$PATCH: the text's one no-argument String getter in $type")

/** A post's caption: its [getter] on the post, and the name of the String getter of its [text]. */
internal class CaptionRead(val getter: Method, val text: String)

/**
 * The post's caption, as two reads. The post's one no-argument getter whose body names Pando's
 * [CAPTION_FIELD] field answers the caption, an interface with many String getters. That getter
 * also names the Pando model it builds the caption as, and the model reads each String getter from
 * a field by the hash of its name: the caption's text is the one it reads from [CAPTION_TEXT_FIELD].
 * 456 had a helper in MediaExtKt doing both, and 457 copies it into every caller instead.
 */
internal fun BytecodePatchContext.captionRead(): CaptionRead {
    val getter = classDefBy(MEDIA).methods.filter { method ->
        method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { it.string() == CAPTION_FIELD } == true
    }.singleOrPatchException("$PATCH: the post's \"$CAPTION_FIELD\" getter in $MEDIA")
    val caption = classDefByOrNull(getter.returnType)
    if (caption == null || !AccessFlags.INTERFACE.isSet(caption.accessFlags)) {
        throw PatchException("$PATCH: $MEDIA->${getter.name} answers ${getter.returnType}, not a caption interface")
    }
    val getters = caption.methods.filter { it.parameterTypes.isEmpty() && it.returnType == STRING }.map { it.name }.toSet()
    val model = getter.implementation!!.instructions
        .mapNotNull { if (it.opcode == Opcode.CONST_CLASS) it.getReference<TypeReference>()?.type else null }
        .mapNotNull { classDefByOrNull(it) }
        .filter { caption.type in it.interfaces }
        .singleOrPatchException("$PATCH: the Pando model $MEDIA->${getter.name} builds its caption as")
    val text = model.methods.filter { it.name in getters && it.readsPandoString(CAPTION_TEXT_FIELD) }
        .singleOrPatchException("$PATCH: the caption's \"$CAPTION_TEXT_FIELD\" getter in ${model.type}")
    return CaptionRead(getter, text.name)
}

/** Whether [this] answers Pando's String field [field] and nothing else: the hash of its name, then the read. */
internal fun Method.readsPandoString(field: String): Boolean {
    val body = implementation?.instructions?.toList() ?: return false
    return body.size == 4 && body[0].opcode == Opcode.CONST &&
        (body[0] as NarrowLiteralInstruction).narrowLiteral == field.hashCode() &&
        body[1].getReference<MethodReference>()?.let {
            it.name == PANDO_STRING_READ && it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.returnType == STRING
        } == true &&
        body[2].opcode == Opcode.MOVE_RESULT_OBJECT && body[3].opcode == Opcode.RETURN_OBJECT
}

private fun Instruction.string() =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) getReference<StringReference>()?.string else null
