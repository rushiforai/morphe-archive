/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Trimmed for the standalone Save Instants patch: only the eleven getters the Saved Instants
 * vault reads are bridged (HushGram's version also bridges a dozen more for its other patches).
 * Uses the legacy getters and HushGram's model holder lookup for Instagram 458.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val VIDEO_VERSION = "Lcom/instagram/api/schemas/VideoVersionIntf;"
internal const val PANDO_VIDEO_VERSION = "Lcom/instagram/api/schemas/ImmutablePandoVideoVersion;"

/** A picture's sizes, and the tree-backed class that reads them. */
internal const val IMAGE_INFO = "Lcom/instagram/model/mediasize/ImageInfo;"
internal const val PANDO_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImmutablePandoImageInfo;"

/** One size of a picture. Its getters keep their names. */
internal const val IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;"

/** The extension's bridges to Instagram's media model, whose bodies [mediaBridges] and [imageBridges] write. */
internal const val INSTAGRAM_MEDIA = "$EXTENSION_PACKAGE/InstagramMedia;"

/**
 * Instagram's getter on [type] for the model field [field]: the one method taking nothing and
 * answering [returns] that loads the field's key. Instagram's models read a field from the tree
 * the server sent by the Java hash of its name, so a getter holds that hash as a constant however
 * the release shortened the getter's own name. None, or two, stop the patch naming [patch].
 */
private fun BytecodePatchContext.pandoGetter(
    patch: String,
    type: String,
    field: String,
    returns: String,
    generated: MutableList<MutableMethod>? = null,
): Method {
    val key = field.hashCode()
    val getters = classDefBy(type).methods.filter { method ->
        method.parameterTypes.isEmpty() && method.returnType == returns && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { it.loadsLiteral(key) } == true
    }
    if (getters.isEmpty() && generated != null) {
        heldModelGetter(type, field, returns)?.let {
            generated.add(it)
            return it
        }
    }
    return getters.singleOrNull() ?: throw PatchException(
        "$patch: expected one getter on $type answering $returns for $field, found " +
            if (getters.isEmpty()) "none" else getters.joinToString { it.name },
    )
}

/**
 * One bridge: the extension method [name], and the Instagram call [call] its body makes on the
 * argument cast to [receiver]. [primitive] when the call answers an int rather than an object.
 */
private class Bridge(val name: String, val receiver: String, val call: String, val primitive: Boolean = false)

/**
 * Finds what the body of each of the extension's InstagramMedia bridges calls, and answers the
 * step that writes them. Everything is found here, so a build where one is missing stops the patch
 * naming [patch] before anything changes.
 */
internal fun BytecodePatchContext.mediaBridges(patch: String, media: String, user: String): () -> Unit {
    val generated = mutableListOf<MutableMethod>()
    val videoVersions = pandoGetter(patch, media, "video_versions", "Ljava/util/List;", generated)
    val owner = pandoGetter(patch, media, "user", user, generated)
    val takenAt = pandoGetter(patch, media, "taken_at", "Ljava/lang/Long;", generated)
    val username = pandoGetter(patch, user, "username", "Ljava/lang/String;", generated)
    val mediaId = mediaIdGetter(patch, media)
    // A version comes as either of Instagram's two classes, so it's read through their interface,
    // by the name the tree-backed class gives the getter.
    val versionUrl = throughInterface(patch, VIDEO_VERSION, PANDO_VIDEO_VERSION, "url", "Ljava/lang/String;")

    return bridgeWriter(patch, listOf(
        Bridge("videoVersions", media, virtual(videoVersions)),
        Bridge("mediaId", media, virtual(mediaId)),
        Bridge("owner", media, virtual(owner)),
        Bridge("takenAt", media, virtual(takenAt)),
        Bridge("username", user, virtual(username)),
        Bridge("versionUrl", VIDEO_VERSION, versionUrl),
    ), generated)
}

/**
 * The same for a picture's bridges: a Media's sizes, the candidates among them, and each
 * candidate's address and size, read through the interface every candidate implements.
 */
internal fun BytecodePatchContext.imageBridges(patch: String, media: String): () -> Unit {
    val generated = mutableListOf<MutableMethod>()
    val versions = pandoGetter(patch, media, "image_versions2", IMAGE_INFO, generated)
    val candidates = throughInterface(patch, IMAGE_INFO, PANDO_IMAGE_INFO, "candidates", "Ljava/util/List;")
    val candidate = anInterface(patch, IMAGE_URL).methods
    fun kept(name: String, returns: String): String {
        if (candidate.none { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }) {
            throw PatchException("$patch: $IMAGE_URL has no $name()$returns")
        }
        return "invoke-interface {p0}, $IMAGE_URL->$name()$returns"
    }
    return bridgeWriter(patch, listOf(
        Bridge("imageVersions", media, virtual(versions)),
        Bridge("imageCandidates", IMAGE_INFO, candidates),
        Bridge("candidateUrl", IMAGE_URL, kept("getUrl", "Ljava/lang/String;")),
        Bridge("candidateWidth", IMAGE_URL, kept("getWidth", "I"), primitive = true),
        Bridge("candidateHeight", IMAGE_URL, kept("getHeight", "I"), primitive = true),
    ), generated)
}

private fun virtual(getter: Method) = "invoke-virtual {p0}, ${getter.definingClass}->${getter.name}()${getter.returnType}"

/**
 * The call to the getter for [field] through [type], an interface, by the name [pando], the
 * tree-backed class implementing it, gives the getter. The interface must declare it.
 */
internal fun BytecodePatchContext.throughInterface(patch: String, type: String, pando: String, field: String, returns: String): String {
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

/** HushGram's fallback locates the ID field through the constructor's LiveTree create call. */
private fun BytecodePatchContext.mediaIdGetter(patch: String, media: String): Method {
    val methods = classDefBy(media).methods
    val getters = methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    getters.singleOrNull { it.name == "getId" }?.let { return it }

    val fields = methods.filter { it.name == "<init>" }.mapNotNull { constructor ->
        val code = constructor.implementation?.instructions?.toList() ?: return@mapNotNull null
        val create = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isLiveTreeCreate() == true
        }
        if (create < 0) return@mapNotNull null
        val idRegister = (code[create] as? FiveRegisterInstruction)?.registerD ?: return@mapNotNull null
        code.asSequence().drop(create + 1)
            .filter { it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == idRegister }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .firstOrNull { it.definingClass == media && it.type == "Ljava/lang/String;" }
            ?.name
    }.toSet()
    val field = fields.singleOrNull() ?: throw PatchException("$patch: expected one media ID field on $media")
    return getters.singleOrNull { getter ->
        val code = getter.implementation?.instructions?.filter { it.opcode != Opcode.NOP } ?: return@singleOrNull false
        if (code.size != 2 || code[0].opcode != Opcode.IGET_OBJECT || code[1].opcode != Opcode.RETURN_OBJECT) {
            return@singleOrNull false
        }
        val read = code[0] as TwoRegisterInstruction
        val reference = (read as ReferenceInstruction).reference as FieldReference
        reference.definingClass == media && reference.name == field &&
            read.registerB == getter.implementation!!.registerCount - 1 &&
            read.registerA == (code[1] as OneRegisterInstruction).registerA
    } ?: throw PatchException("$patch: expected one getter for media ID field $media->$field")
}

/** Finds each bridge's stub, and answers the step that writes its body. */
private fun BytecodePatchContext.bridgeWriter(
    patch: String,
    bridges: List<Bridge>,
    generated: List<MutableMethod>,
): () -> Unit {
    val stubs = mutableClassDefBy(INSTAGRAM_MEDIA).methods
    val found = bridges.associateWith { bridge ->
        stubs.singleOrNull {
            it.name == bridge.name && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
        } ?: throw PatchException("$patch: $INSTAGRAM_MEDIA has no static ${bridge.name}(Object)")
    }
    return {
        generated.forEach { getter -> mutableClassDefBy(getter.definingClass).methods.add(getter) }
        found.forEach { (bridge, stub) ->
            if (stub.implementation!!.instructions.first().opcode == Opcode.CHECK_CAST) return@forEach
            stub.addInstructions(
                0,
                if (bridge.primitive) {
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
