/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/** What the patch's warning calls this where a build goes without it. */
internal const val HIDE_PROFILE_PICTURE = "Hide profile picture"
internal const val HIDDEN_PHOTOS = "$EXTENSION_PACKAGE/misc/HiddenPhotos;"
private const val HP_OBJECT = "Ljava/lang/Object;"
private const val HP_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
internal const val HP_USER_PHOTO = "Lorg/telegram/tgnet/TLRPC\$UserProfilePhoto;"
internal const val HP_EMPTY_PHOTO = "Lorg/telegram/tgnet/TLRPC\$TL_userProfilePhotoEmpty;"
private const val HP_FULL = "Lorg/telegram/tgnet/TLRPC\$UserFull;"
private const val HP_PHOTO = "Lorg/telegram/tgnet/TLRPC\$Photo;"
private const val HP_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val HP_USER_CONFIG = "Lorg/telegram/messenger/UserConfig;"
private const val HP_NOTICES = "Lorg/telegram/messenger/NotificationCenter;"
internal const val HP_RECEIVER = "Lorg/telegram/messenger/ImageReceiver;"
private const val HP_FILE_REFERENCES = "Lorg/telegram/messenger/FileRefController;"
internal const val HP_USER_PHOTO_FIELD = "$HP_USER->photo:$HP_USER_PHOTO"
internal const val HP_FULL_PHOTO_FIELD = "$HP_FULL->profile_photo:$HP_PHOTO"
internal const val HP_MOVING = "Lorg/telegram/messenger/FileLoader;->getVectorMarkupVideoSize($HP_PHOTO)Lorg/telegram/tgnet/TLRPC\$VideoSize;"
internal const val HP_GET_FULL = "$HP_CONTROLLER->getUserFull(J)$HP_FULL"
private const val HP_COPIED = "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V"
internal const val HP_PHOTO_HOOK = "$HIDDEN_PHOTOS->photo($HP_OBJECT)$HP_OBJECT"
internal const val HP_FULL_PHOTO_HOOK = "$HIDDEN_PHOTOS->fullPhoto($HP_OBJECT)$HP_OBJECT"
internal const val HP_PAGER_HOOK = "$HIDDEN_PHOTOS->pager(${HP_OBJECT}J)V"
internal const val HP_PAGER_FULL_HOOK = "$HIDDEN_PHOTOS->pagerFull($HP_OBJECT)$HP_OBJECT"

/** The files of a photo a picture is drawn from: a method that reads one of them draws the photo it read. */
private val HP_DRAWN = listOf("photo_small", "photo_big", "strippedBitmap").map { "$HP_USER_PHOTO->$it:" }

private val HP_WRITES = setOf(Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN)

/** The Telegram classes the stubs name, for the fixture tests to load beside the hosts. */
internal val HIDDEN_PHOTO_TYPES = setOf(HP_USER, HP_USER_PHOTO, HP_EMPTY_PHOTO, HP_FULL, HP_PHOTO, HP_CONTROLLER, HP_USER_CONFIG, HP_NOTICES)

/** What finds every class with a place Hide profile picture goes in. */
internal val HIDDEN_PHOTO_HOSTS = Mention.reference(HP_USER_PHOTO_FIELD) or Mention.reference(HP_MOVING)

/** A method that draws a person's picture: each photo it reads for that is asked of the extension instead. */
internal class PhotoReader(val method: MutableMethod, val pictures: Boolean, val moving: Boolean) {
    /** Finds its reads itself, so what the rest of the patch put in this method first doesn't matter. */
    fun apply(target: MutableMethod = method) {
        if (pictures) ask(target, HP_USER_PHOTO_FIELD, HP_PHOTO_HOOK, HP_USER_PHOTO)
        if (moving) ask(target, HP_FULL_PHOTO_FIELD, HP_FULL_PHOTO_HOOK, HP_PHOTO)
    }

    private fun ask(target: MutableMethod, field: String, hook: String, type: String) {
        // From the last read back, so the ones before it keep their places.
        for (at in target.controlBody().reads(field).asReversed()) {
            val (into, owner) = target.controlBody()[at].namedRegisters()
            target.replaceInstruction(at, "invoke-static {v$owner}, $hook")
            target.addInstructions(at + 1, "move-result-object v$into\ncheck-cast v$into, $type")
        }
    }
}

/** Where a profile's page of pictures is filled: the list it copied, the dialog, and the full user it reads the first one from. */
internal class PhotoPager(val method: MutableMethod, private val asked: Int, private val list: Int, private val dialog: List<Int>, private val full: Int) {
    fun apply(target: MutableMethod = method) {
        target.addInstructions(asked + 2, """
            invoke-static {v$full}, $HP_PAGER_FULL_HOOK
            move-result-object v$full
            check-cast v$full, $HP_FULL
        """)
        target.addInstructions(asked, "invoke-static {v$list, v${dialog[0]}, v${dialog[1]}}, $HP_PAGER_HOOK")
    }
}

/** Every place Hide profile picture goes in, found and tried on copies before anything changes. */
internal class HiddenPhotosPlan(val readers: List<PhotoReader>, val pager: PhotoPager, private val dialogPhotos: String) {
    fun apply(context: BytecodePatchContext) {
        context.writeHiddenPhotoStubs(dialogPhotos)
        readers.forEach { it.apply() }
        pager.apply()
    }
}

/**
 * Hide profile picture asks the extension for a person's photo at every place that draws it.
 *
 * A method draws it when it reads `user.photo` and also one of the photo's own files, or whether
 * it's the empty one. A method that stores a photo isn't touched, nor is FileRefController, which
 * looks a photo's file up again when its reference is too old. ImageReceiver and the profile draw
 * a moving emoji picture from `userFull.profile_photo`, and the profile's page of pictures fills
 * itself from the photos Telegram loaded.
 *
 * @return the places, and null; or null and why this build goes without
 */
internal fun BytecodePatchContext.resolveHiddenPhotos(): Pair<HiddenPhotosPlan?, String?> = try {
    Pair(hiddenPhotosPlan(), null)
} catch (refused: PatchException) {
    Pair(null, refused.message ?: "a person's picture can't be hidden")
}

private fun BytecodePatchContext.hiddenPhotosPlan(): HiddenPhotosPlan {
    requireStatusMethod("hiddenPhotos")
    controlHook(HIDDEN_PHOTOS, "photo", listOf(HP_OBJECT), HP_OBJECT)
    controlHook(HIDDEN_PHOTOS, "fullPhoto", listOf(HP_OBJECT), HP_OBJECT)
    controlHook(HIDDEN_PHOTOS, "pager", listOf(HP_OBJECT, "J"), "V")
    controlHook(HIDDEN_PHOTOS, "pagerFull", listOf(HP_OBJECT), HP_OBJECT)
    controlMembers(HP_USER, "photo:$HP_USER_PHOTO", "id:J")
    controlMembers(HP_FULL, "profile_photo:$HP_PHOTO", "id:J")
    controlMembers(HP_EMPTY_PHOTO, "<init>()V")
    controlMembers(HP_USER_CONFIG, "static getInstance(I)$HP_USER_CONFIG", "getClientUserId()J", "static selectedAccount:I")
    controlMembers(HP_CONTROLLER, "static getInstance(I)$HP_CONTROLLER", "getUser(Ljava/lang/Long;)$HP_USER", "getUserFull(J)$HP_FULL")
    controlMembers(HP_NOTICES, "static dialogPhotosUpdate:I", "static getInstance(I)$HP_NOTICES")

    val readers = mutableListOf<PhotoReader>()
    val pagers = mutableListOf<Pair<PhotoPager, String>>()
    for (owner in classDefsMentioning(HIDDEN_PHOTO_HOSTS)) {
        if (owner.origType.startsWith("Lapp/hushtelegram/") || owner.origType == HP_FILE_REFERENCES) continue
        val wanted = owner.methods.filter { it.draws() || it.drawsMoving() || it.fillsPages() }
        if (wanted.isEmpty()) continue
        val host = tgMutableClassDefBy(owner.type)
        for (method in host.methods) {
            val reader = PhotoReader(method, method.draws(), method.drawsMoving())
            if (reader.pictures || reader.moving) readers += reader
            if (method.fillsPages()) pagers += pagerOf(method, method.controlBody())
        }
    }
    // The places everything else is drawn through. One missing means the rule no longer finds what draws.
    val pictures = readers.filter { it.pictures }.map { it.method }
    controlShape(pictures.any { it.definingClass == HP_RECEIVER && it.origName == "setForUserOrChat" },
        "ImageReceiver no longer reads a person's photo where a picture is set")
    controlShape(pictures.any { it.isImageLocation() }, "a person's photo no longer becomes an image location in one place")
    controlShape(pictures.any { it.definingClass == PROFILE }, "the profile no longer reads a person's photo")
    controlShape(readers.filter { it.moving }.map { it.method.definingClass }.toSet() == setOf(HP_RECEIVER, PROFILE), "a moving profile picture is drawn somewhere else")
    val (pager, photos) = pagers.controlSingle("page of a profile's pictures")
    controlShape(readers.none { it.method === pager.method }, "a profile's pictures are filled where one is drawn")
    val loaded = tgMutableClassDefBy(HP_CONTROLLER).methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf("J") &&
            it.origReturnType == photos
    }.controlSingle("loaded pictures of a dialog")
    val dialogPhotos = "${loaded.definingClass}->${loaded.name}(J)${loaded.returnType}"

    // Tried on copies, with the stubs only built, so a refusal leaves the app as it was.
    readers.forEach { reader -> MutableMethod(ImmutableMethod.of(reader.method)).also { reader.apply(it); ControlFlow.of(it) } }
    MutableMethod(ImmutableMethod.of(pager.method)).also { pager.apply(it); ControlFlow.of(it) }
    writeHiddenPhotoStubs(dialogPhotos, install = false)
    return HiddenPhotosPlan(readers, pager, dialogPhotos)
}

private fun List<Instruction>.reads(field: String) = indices.filter { this[it].opcode == Opcode.IGET_OBJECT && this[it].controlRef() == field }

private fun Method.draws(): Boolean {
    val body = controlBody()
    if (body.none { it.opcode == Opcode.IGET_OBJECT && it.controlRef() == HP_USER_PHOTO_FIELD }) return false
    var drawn = false
    for (each in body) {
        val reference = each.controlRef() ?: continue
        if (each.opcode in HP_WRITES && (reference == HP_USER_PHOTO_FIELD || reference.startsWith("$HP_USER_PHOTO->"))) return false
        if (each.opcode == Opcode.INSTANCE_OF && reference == HP_EMPTY_PHOTO) drawn = true
        if (each.opcode == Opcode.IGET_OBJECT && HP_DRAWN.any(reference::startsWith)) drawn = true
    }
    return drawn
}

private fun Method.drawsMoving() = controlBody().let { body -> body.any { it.controlRef() == HP_MOVING } && body.reads(HP_FULL_PHOTO_FIELD).isNotEmpty() }

private fun Method.fillsPages() = origName == "didReceivedNotification" && controlBody().let { body ->
    body.any { it.controlRef() == HP_MOVING } && body.any { it.controlRef() == HP_GET_FULL } && body.any { it.controlRef() == HP_COPIED }
}

/** ImageLocation.getForUser(account, size, user): what a picture's place on the server is made from. */
private fun Method.isImageLocation() = AccessFlags.STATIC.isSet(accessFlags) && returnType == definingClass &&
    parameterTypes.map(CharSequence::toString).let { it.lastOrNull() == HP_USER && it.dropLast(1).all("I"::equals) }

/** The pager's update handler, and the build's name for the class that holds the pictures Telegram loaded. */
private fun pagerOf(method: MutableMethod, body: List<Instruction>): Pair<PhotoPager, String> {
    val copy = body.indices.filter { body[it].controlRef() == HP_COPIED }.controlSingle("copy of a profile's pictures")
    val asked = body.indices.filter { body[it].controlRef() == HP_GET_FULL }.controlSingle("full user a profile's pictures start with")
    val list = body[copy].namedRegisters().first()
    val dialog = body[asked].namedRegisters().drop(1)
    val full = body.getOrNull(asked + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single()
    val photos = body.take(copy).lastOrNull { it.opcode == Opcode.CHECK_CAST }?.controlRef()
    controlShape(copy < asked && dialog.size == 2 && full != null && photos != null && (dialog + full + list).all { it <= 15 } &&
        body.subList(copy + 1, asked).none { each -> list in each.namedRegisters() && each.call()?.name != "isEmpty" },
        "the page of a profile's pictures is filled another way")
    val flow = ControlFlow.of(method)
    for (at in listOf(asked, asked + 2)) {
        controlShape(flow.normal.withIndex().all { (from, to) -> at !in to || from == at - 1 } && flow.exceptional.none { at in it },
            "something jumps into the middle of a profile's pictures being filled")
    }
    return PhotoPager(method, asked, list, dialog, full!!) to photos!!
}

private fun BytecodePatchContext.writeHiddenPhotoStubs(dialogPhotos: String, install: Boolean = true) {
    fun stub(name: String, registers: Int, smali: String) = writeStub(HIDDEN_PHOTOS, name, registers, smali, install)
    stub("nativePhoto", 1, "check-cast p0, $HP_USER\niget-object p0, p0, $HP_USER_PHOTO_FIELD\nreturn-object p0")
    stub("nativeUserId", 3, "check-cast p0, $HP_USER\niget-wide v0, p0, $HP_USER->id:J\nreturn-wide v0")
    stub("nativeFullPhoto", 1, "check-cast p0, $HP_FULL\niget-object p0, p0, $HP_FULL_PHOTO_FIELD\nreturn-object p0")
    stub("nativeFullId", 3, "check-cast p0, $HP_FULL\niget-wide v0, p0, $HP_FULL->id:J\nreturn-wide v0")
    stub("nativeEmptyPhoto", 1, "new-instance v0, $HP_EMPTY_PHOTO\ninvoke-direct {v0}, $HP_EMPTY_PHOTO-><init>()V\nreturn-object v0")
    stub("nativeSelected", 1, "sget v0, $HP_USER_CONFIG->selectedAccount:I\nreturn v0")
    stub("nativeOwner", 3, """
        invoke-static {p0}, $HP_USER_CONFIG->getInstance(I)$HP_USER_CONFIG
        move-result-object v0
        invoke-virtual {v0}, $HP_USER_CONFIG->getClientUserId()J
        move-result-wide v0
        return-wide v0
    """)
    stub("nativeUser", 5, """
        invoke-static {p0}, $HP_CONTROLLER->getInstance(I)$HP_CONTROLLER
        move-result-object v0
        invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $HP_CONTROLLER->getUser(Ljava/lang/Long;)$HP_USER
        move-result-object v0
        return-object v0
    """)
    stub("nativeDialogPhotos", 4, """
        invoke-static {p0}, $HP_CONTROLLER->getInstance(I)$HP_CONTROLLER
        move-result-object v0
        invoke-virtual {v0, p1, p2}, $dialogPhotos
        move-result-object v0
        return-object v0
    """)
}
