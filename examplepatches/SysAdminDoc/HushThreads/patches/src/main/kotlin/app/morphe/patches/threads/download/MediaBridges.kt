/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 539b6467 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.patches.threads.download

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.comments.captionRead
import app.morphe.patches.threads.comments.mediaTextField
import app.morphe.patches.threads.comments.textBodyGetter
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val VIDEO_VERSION = "Lcom/instagram/api/schemas/VideoVersionIntf;"
internal const val PANDO_VIDEO_VERSION = "Lcom/instagram/api/schemas/ImmutablePandoVideoVersion;"

/** A picture's sizes, and the tree-backed class that reads them. */
internal const val IMAGE_INFO = "Lcom/instagram/model/mediasize/ImageInfo;"
internal const val PANDO_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImmutablePandoImageInfo;"

/** One size of a picture. Its getters keep their names. */
internal const val IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;"

/** The extension's bridges to the media model, whose bodies [mediaBridges] and [imageBridges] write. */
internal const val INSTAGRAM_MEDIA = "$EXTENSION_PACKAGE/download/InstagramMedia;"

/**
 * The getter on [type] for the model field [field]: the one method taking nothing and answering
 * [returns] that loads the field's key. The models read a field from the tree the server sent by
 * the Java hash of its name, so a getter holds that hash as a constant however the release
 * shortened the getter's own name. None, or two, stop the patch naming [patch].
 */
internal fun BytecodePatchContext.pandoGetter(patch: String, type: String, field: String, returns: String): Method {
    val key = field.hashCode()
    val getters = classDefBy(type).methods.filter { method ->
        method.parameterTypes.isEmpty() && method.returnType == returns && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { it.loadsLiteral(key) } == true
    }
    return getters.singleOrNull() ?: throw PatchException(
        "$patch: expected one getter on $type answering $returns for $field, found " +
            if (getters.isEmpty()) "none" else getters.joinToString { it.name },
    )
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.loadsLiteral(value: Int): Boolean =
    (opcode == Opcode.CONST || opcode == Opcode.CONST_16 || opcode == Opcode.CONST_HIGH16 || opcode == Opcode.CONST_4) &&
        (this as NarrowLiteralInstruction).narrowLiteral == value

/**
 * One bridge: the extension method [name], and the call [call] its body makes on the argument
 * cast to [receiver]. [primitive] when the call answers an int rather than an object, [reads] when
 * [call] is field reads that leave the answer in p0 themselves.
 */
private class Bridge(
    val name: String,
    val receiver: String,
    val call: String,
    val primitive: Boolean = false,
    val reads: Boolean = false,
)

/**
 * The reads that answer a post's id: its data field, then that field's String, the two reads its
 * own hashCode() hashes. 456 kept a getId() making them; 457 copies them into every caller and
 * drops it. Throws unless hashCode() still hashes a String read off the post's data, and
 * both fields are public, since the bridge reads them from another package.
 */
private fun BytecodePatchContext.mediaIdReads(patch: String, post: TreeModel): String {
    val media = classDefBy(post.type)
    val body = media.methods.singleOrNull { it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I" }
        ?.implementation?.instructions?.toList().orEmpty()
    fun read(at: Int) = body.getOrNull(at)?.takeIf { it.opcode == Opcode.IGET_OBJECT }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
    val data = read(0)
    val id = read(1)
    val hashes = body.getOrNull(2)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }
        ?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?.let { it.definingClass == "Ljava/lang/String;" && it.name == "hashCode" } == true
    val chained = hashes &&
        (body[0] as TwoRegisterInstruction).registerA == (body[1] as TwoRegisterInstruction).registerB &&
        (body[1] as TwoRegisterInstruction).registerA == (body[2] as FiveRegisterInstruction).registerC
    if (data == null || id == null || !chained || data.toString() != post.data.toString() || id.definingClass != data.type ||
        id.type != "Ljava/lang/String;"
    ) {
        throw PatchException("$patch: ${post.type}'s hashCode() no longer hashes a String it reads off its data")
    }
    fun public(field: FieldReference) = classDefBy(field.definingClass).let { holder ->
        AccessFlags.PUBLIC.isSet(holder.accessFlags) && holder.fields.any {
            it.name == field.name && it.type == field.type && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
    }
    if (!public(data) || !public(id)) throw PatchException("$patch: ${post.type}'s id, $data then $id, isn't public")
    return "iget-object p0, p0, $data\niget-object p0, p0, $id"
}

/**
 * Finds what the body of each of the extension's InstagramMedia bridges reads, and answers the
 * step that writes them: the argument cast to the post's or user's model, then the model's data
 * and the field [modelField] finds on it, or for the post's id the two reads [mediaIdReads] finds
 * inline. Everything is found
 * here, so a build where one is missing stops the patch naming [patch] before anything changes.
 *
 * Each body uses its parameter register alone, so the stub's own register count doesn't matter,
 * and goes in first, ahead of the stub's own `return null`, which is then never reached.
 */
internal fun BytecodePatchContext.mediaBridges(patch: String): () -> Unit {
    val post = postModel(patch)
    val user = userModel(patch)
    fun read(model: TreeModel, field: String, type: String) = model.read(modelField(patch, model, field, type), "p0")
    val videoVersions = read(post, "video_versions", "Ljava/util/List;")
    val dashManifest = read(post, "video_dash_manifest", "Ljava/lang/String;")
    val owner = read(post, "user", user.type)
    val takenAt = read(post, "taken_at", "Ljava/lang/Long;")
    val carousel = read(post, "carousel_media", "Ljava/util/List;")
    val username = read(user, "username", "Ljava/lang/String;")
    val mediaId = mediaIdReads(patch, post)
    // A version comes as either of two classes, so it's read through their interface, by the name
    // the tree-backed class gives each getter.
    fun version(field: String, returns: String) = throughInterface(patch, VIDEO_VERSION, PANDO_VIDEO_VERSION, field, returns)
    // The post's text and caption for a saved video's text file, found the way Filter comments finds
    // them, with no need for that patch: the text field of the post's data and the text's one String
    // getter, then the caption field and the getter its Pando models read "text" with.
    val text = mediaTextField(post, patch)
    val textBody = textBodyGetter(anInterface(patch, text.type).type, patch)
    val caption = captionRead(post, patch)

    return bridgeWriter(patch, listOf(
        Bridge("videoVersions", post.type, videoVersions, reads = true),
        Bridge("dashManifest", post.type, dashManifest, reads = true),
        Bridge("mediaId", post.type, mediaId, reads = true),
        Bridge("owner", post.type, owner, reads = true),
        Bridge("takenAt", post.type, takenAt, reads = true),
        Bridge("carouselMedia", post.type, carousel, reads = true),
        Bridge("username", user.type, username, reads = true),
        Bridge("postText", post.type, post.read(text, "p0"), reads = true),
        Bridge("textBody", text.type, "invoke-interface {p0}, ${text.type}->${textBody.name}()Ljava/lang/String;"),
        Bridge("postCaption", post.type, post.read(caption.field, "p0"), reads = true),
        Bridge("captionText", caption.field.type, "invoke-interface {p0}, ${caption.field.type}->${caption.text}()Ljava/lang/String;"),
        Bridge("versionUrl", VIDEO_VERSION, version("url", "Ljava/lang/String;")),
        Bridge("versionWidth", VIDEO_VERSION, version("width", "Ljava/lang/Integer;")),
        Bridge("versionHeight", VIDEO_VERSION, version("height", "Ljava/lang/Integer;")),
    ))
}

/**
 * The same for a picture's bridges: a post's sizes, the candidates among them, and each
 * candidate's address and size, read through the interface every candidate implements.
 */
internal fun BytecodePatchContext.imageBridges(patch: String): () -> Unit {
    val post = postModel(patch)
    val versions = post.read(modelField(patch, post, "image_versions2", IMAGE_INFO), "p0")
    val candidates = throughInterface(patch, IMAGE_INFO, PANDO_IMAGE_INFO, "candidates", "Ljava/util/List;")
    val candidate = anInterface(patch, IMAGE_URL).methods
    fun kept(name: String, returns: String): String {
        if (candidate.none { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }) {
            throw PatchException("$patch: $IMAGE_URL has no $name()$returns")
        }
        return "invoke-interface {p0}, $IMAGE_URL->$name()$returns"
    }
    return bridgeWriter(patch, listOf(
        Bridge("imageVersions", post.type, versions, reads = true),
        Bridge("imageCandidates", IMAGE_INFO, candidates),
        Bridge("candidateUrl", IMAGE_URL, kept("getUrl", "Ljava/lang/String;")),
        Bridge("candidateWidth", IMAGE_URL, kept("getWidth", "I"), primitive = true),
        Bridge("candidateHeight", IMAGE_URL, kept("getHeight", "I"), primitive = true),
    ))
}

/**
 * The same for the posts a Threads post shows in place of media of its own: a linked Instagram post,
 * and the post it attaches, reposts or quotes. These getters are shortened on an interface with no
 * tree-backed key of their own to search for, so they're read off the method that writes a post
 * back out as JSON, which reads each one just before it names it. 457 calls the interface's getter
 * there itself. Earlier builds load a field, and the plain getter answering it on the same data
 * class, declared by the interface that class implements, is the one to call.
 * The linked post and the share info have to come off the interface the post's text post info is,
 * and the three shared posts off the interface the share info answers.
 */
internal fun BytecodePatchContext.linkedPostBridges(patch: String): () -> Unit {
    val writer = classDefByStrings(LINKED_INLINE_MEDIA, StringComparisonType.EQUALS).flatMap { it.methods }
        .singleOrNull { it.writesLinkedPosts() }
        ?: throw PatchException("$patch: expected one method that writes $LINKED_POST_KEYS")
    val post = postModel(patch)
    val info = modelField(patch, post, TEXT_POST_INFO)

    fun getter(key: String, onInterface: String): Method {
        // 457 writes each through the interface's own getter, which then has to be [onInterface]'s.
        writer.getterWrittenAs(key)?.let { called ->
            if (called.definingClass != onInterface) {
                throw PatchException("$patch: the getter for $key is on ${called.definingClass}, not $onInterface")
            }
            return anInterface(patch, onInterface).methods.singleOrNull {
                it.name == called.name && it.parameterTypes.isEmpty() && it.returnType == called.returnType
            } ?: throw PatchException("$patch: $onInterface doesn't declare ${called.name}, the getter for $key")
        }
        val field = writer.fieldWrittenAs(key)
            ?: throw PatchException("$patch: expected a field or getter read and tested just before $key is written")
        val holder = classDefBy(field.definingClass)
        val method = holder.methods.singleOrNull { candidate ->
            candidate.parameterTypes.isEmpty() && candidate.returnType == field.type &&
                candidate.implementation?.instructions?.toList()?.let { body ->
                    body.size == 2 && body[0].opcode == Opcode.IGET_OBJECT && body[1].opcode == Opcode.RETURN_OBJECT &&
                        ((body[0] as ReferenceInstruction).reference as FieldReference).name == field.name
                } == true
        } ?: throw PatchException("$patch: expected one getter on ${holder.type} for $key, ${field.name}")
        val declaring = holder.interfaces.filter { type ->
            classDefByOrNull(type)?.methods?.any { it.name == method.name && it.parameterTypes.isEmpty() && it.returnType == method.returnType } == true
        }.singleOrNull() ?: throw PatchException("$patch: expected one interface of ${holder.type} declaring ${method.name}, the getter for $key")
        if (declaring != onInterface) {
            throw PatchException("$patch: the getter for $key is on $declaring, not $onInterface")
        }
        return classDefBy(declaring).methods.first { it.name == method.name && it.parameterTypes.isEmpty() && it.returnType == method.returnType }
    }

    val infoType = anInterface(patch, info.type).type
    val linked = getter(LINKED_INLINE_MEDIA, infoType)
    val share = getter(SHARE_INFO, infoType)
    val shareType = anInterface(patch, share.returnType).type
    fun post(key: String) = getter(key, shareType).also {
        if (it.returnType != post.type) throw PatchException("$patch: the getter for $key answers ${it.returnType}, not ${post.type}")
    }
    if (linked.returnType != post.type) {
        throw PatchException("$patch: the getter for $LINKED_INLINE_MEDIA answers ${linked.returnType}, not ${post.type}")
    }
    fun through(getter: Method) = "invoke-interface {p0}, ${getter.definingClass}->${getter.name}()${getter.returnType}"

    return bridgeWriter(patch, listOf(
        Bridge("textPostInfo", post.type, post.read(info, "p0"), reads = true),
        Bridge("linkedInlineMedia", infoType, through(linked)),
        Bridge("shareInfo", infoType, through(share)),
        Bridge("quotedAttachmentPost", shareType, through(post(QUOTED_ATTACHMENT_POST))),
        Bridge("repostedPost", shareType, through(post(REPOSTED_POST))),
        Bridge("quotedPost", shareType, through(post(QUOTED_POST))),
    ))
}

private const val TEXT_POST_INFO = "text_post_app_info"
private const val LINKED_INLINE_MEDIA = "linked_inline_media"
private const val SHARE_INFO = "share_info"
private const val QUOTED_ATTACHMENT_POST = "quoted_attachment_post"
private const val REPOSTED_POST = "reposted_post"
private const val QUOTED_POST = "quoted_post"
private val LINKED_POST_KEYS = listOf(LINKED_INLINE_MEDIA, SHARE_INFO, QUOTED_ATTACHMENT_POST, REPOSTED_POST, QUOTED_POST)

/** Whether this method writes a post's linked posts out as JSON, naming each of their keys once. */
internal fun Method.writesLinkedPosts() = LINKED_POST_KEYS.all { key -> implementation?.instructions?.count { it.isString(key) } == 1 }

/** The fields a method that [writesLinkedPosts] reads for them, on the build's data classes. */
internal fun Method.linkedPostFields() = LINKED_POST_KEYS.mapNotNull { fieldWrittenAs(it) }

/** The interface getters a method that [writesLinkedPosts] calls for them, as 457 writes them. */
internal fun Method.linkedPostGetters() = LINKED_POST_KEYS.mapNotNull { getterWrittenAs(it) }

/**
 * The interface getter this method calls and tests for null just before it names [key]:
 * `invoke-interface {vB}, getter()L; move-result-object vA; if-eqz vA; const-string`.
 */
private fun Method.getterWrittenAs(key: String): MethodReference? {
    val code = implementation!!.instructions.toList()
    val named = code.indexOfFirst { it.isString(key) }
    if (named < 3 || code[named - 3].opcode != Opcode.INVOKE_INTERFACE || code[named - 2].opcode != Opcode.MOVE_RESULT_OBJECT ||
        code[named - 1].opcode != Opcode.IF_EQZ
    ) return null
    if ((code[named - 2] as OneRegisterInstruction).registerA != (code[named - 1] as OneRegisterInstruction).registerA) return null
    val called = (code[named - 3] as ReferenceInstruction).reference as MethodReference
    return called.takeIf { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }
}

/** The field this method loads and tests for null just before it names [key]: `iget-object vA; if-eqz vA; const-string`. */
private fun Method.fieldWrittenAs(key: String): FieldReference? {
    val code = implementation!!.instructions.toList()
    val named = code.indexOfFirst { it.isString(key) }
    if (named < 2 || code[named - 2].opcode != Opcode.IGET_OBJECT || code[named - 1].opcode != Opcode.IF_EQZ) return null
    if ((code[named - 2] as TwoRegisterInstruction).registerA != (code[named - 1] as OneRegisterInstruction).registerA) return null
    return (code[named - 2] as ReferenceInstruction).reference as FieldReference
}

private fun Instruction.isString(value: String) =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as ReferenceInstruction).reference as StringReference).string == value

/**
 * The call to the getter for [field] through [type], an interface, by the name [pando], the
 * tree-backed class implementing it, gives the getter. The interface must declare it.
 */
private fun BytecodePatchContext.throughInterface(patch: String, type: String, pando: String, field: String, returns: String): String {
    val getter = pandoGetter(patch, pando, field, returns)
    if (anInterface(patch, type).methods.none { it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == returns }) {
        throw PatchException("$patch: $type doesn't declare ${getter.name}, the getter for $field")
    }
    return "invoke-interface {p0}, $type->${getter.name}()$returns"
}

/** The class [type], which the bridges call through invoke-interface, so it has to be an interface. */
private fun BytecodePatchContext.anInterface(patch: String, type: String) = classDefBy(type).also {
    if (!AccessFlags.INTERFACE.isSet(it.accessFlags)) throw PatchException("$patch: $type is no longer an interface")
}

/**
 * Finds each bridge's stub, and answers the step that writes its body. A stub written already is
 * left as it is.
 */
private fun BytecodePatchContext.bridgeWriter(patch: String, bridges: List<Bridge>): () -> Unit {
    val stubs = mutableClassDefBy(INSTAGRAM_MEDIA).methods
    val found = bridges.associateWith { bridge ->
        stubs.singleOrNull {
            it.name == bridge.name && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
        } ?: throw PatchException("$patch: $INSTAGRAM_MEDIA has no static ${bridge.name}(Object)")
    }
    return {
        found.forEach { (bridge, stub) ->
            if (stub.implementation!!.instructions.first().opcode == Opcode.CHECK_CAST) return@forEach
            stub.addInstructions(
                0,
                if (bridge.reads) {
                    "check-cast p0, ${bridge.receiver}\n${bridge.call}\nreturn-object p0"
                } else if (bridge.primitive) {
                    """
                        check-cast p0, ${bridge.receiver}
                        ${bridge.call}
                        move-result p0
                        return p0
                    """
                } else {
                    """
                        check-cast p0, ${bridge.receiver}
                        ${bridge.call}
                        move-result-object p0
                        return-object p0
                    """
                },
            )
        }
    }
}
