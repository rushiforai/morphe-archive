/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The camera's hooks follow Melo's Upload instants from gallery by vippium. See NOTICE.
 * https://github.com/kuntal-devrat/Melo
 */
package app.morphe.patches.instagram.direct.instants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesCalling
import app.morphe.patches.instagram.misc.extension.classesCreating
import app.morphe.patches.instagram.misc.extension.enableStatus
import app.morphe.patches.instagram.misc.extension.instagramExtensionPatch
import app.morphe.patches.instagram.misc.extension.requireStatusMethod
import app.morphe.patches.instagram.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Gallery photos in Instants"
private const val INSTANTS_GALLERY = "$EXTENSION_PACKAGE/direct/InstantsGallery;"
internal const val INSTANTS_CAMERA_OPENED = "$INSTANTS_GALLERY->opened()V"
internal const val INSTANTS_CAMERA_CLOSED = "$INSTANTS_GALLERY->closed()V"
internal const val INSTANTS_PHOTO_SWAP = "$INSTANTS_GALLERY->swap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;"

/** The Instants camera's state, which keeps its name. One is made as the camera opens. */
internal const val INSTANTS_CAMERA = "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val OBJECT = "Ljava/lang/Object;"

/** What the camera's own step that takes a photo on is handed. */
internal val PHOTO_STEP_PARAMETERS = listOf("Landroid/content/Context;", BITMAP, INSTANTS_CAMERA, "Ljava/lang/String;")

@Suppress("unused")
val galleryInstantsPatch = bytecodePatch(
    name = "Gallery photos in Instants",
    description = "Adds a gallery button to the Instants camera. Pick a photo, frame it with a pinch and a drag, and " +
        "the shutter sends it as your Instant. Photos only, not videos. Starts off. Turn it on in HushGram settings > " +
        "Messages.",
    default = true,
) {
    category("Messages")
    dependsOn(settingsPatch, instagramExtensionPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        requireStatusMethod("galleryInstants")
        hookInstantsCamera(findInstantsCamera())
        enableStatus("galleryInstants")
    }
}

/** A method by its class, name and signature. */
internal class InstantsSite(val type: String, val name: String, val parameters: List<String>, val returns: String) {
    constructor(type: String, method: Method) : this(type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType)

    fun names(method: Method) = method.name == name && method.returnType == returns &&
        method.parameterTypes.map(CharSequence::toString) == parameters
}

/** Where the Instants camera is made, where it's done with, and where a photo it took goes on to be sent. */
internal class InstantsCamera(val made: List<InstantsSite>, val closed: InstantsSite, val taken: List<InstantsSite>)

/**
 * Finds all three before anything changes, and refuses naming the one missing:
 *
 * - each method making an [INSTANTS_CAMERA];
 * - its onCleared, which Android calls as the camera's screen goes for good: the method of its own
 *   taking and answering nothing that calls its superclass's of the same name, whatever that name is;
 * - each `invoke` handing the photo taken to the camera's own step taking [PHOTO_STEP_PARAMETERS], with
 *   the photo read out of its arguments by a cast to a Bitmap.
 */
internal fun BytecodePatchContext.findInstantsCamera(): InstantsCamera {
    val camera = classDefByOrNull(INSTANTS_CAMERA) ?: throw PatchException("$PATCH: this build has no $INSTANTS_CAMERA")
    val made = classesCreating(INSTANTS_CAMERA).flatMap { classDef ->
        classDef.methods.filter { method -> method.steps().any { it.makesCamera() } }.map { InstantsSite(classDef.type, it) }
    }.ifEmpty { throw PatchException("$PATCH: nothing makes an $INSTANTS_CAMERA") }

    val closed = camera.methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.isEmpty() && method.steps().any { step ->
            (step.opcode == Opcode.INVOKE_SUPER || step.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                step.calls()?.let { it.name == method.name && it.definingClass != INSTANTS_CAMERA } == true
        }
    }
    if (closed.size != 1) throw PatchException("$PATCH: ${closed.size} ends of an Instants camera, not one")

    val steps = camera.methods.filter { it.parameterTypes.map(CharSequence::toString) == PHOTO_STEP_PARAMETERS }.map { it.name }.distinct()
    val taken = steps.flatMap { classesCalling(INSTANTS_CAMERA, it) }.distinctBy { it.type }.flatMap { classDef ->
        classDef.methods.filter { it.handsPhotoOn() && it.photoCast() >= 0 }.map { InstantsSite(classDef.type, it) }
    }.ifEmpty { throw PatchException("$PATCH: nothing hands a photo to the Instants camera's sending step") }
    return InstantsCamera(made, InstantsSite(INSTANTS_CAMERA, closed.single()), taken)
}

/**
 * Tells the extension as a camera is made and as it's done with, and offers it each photo taken. The
 * call goes right after the camera's `new-instance`, since code in front of one a switch jumps to would
 * be skipped, and it takes and answers nothing, so no register is borrowed anywhere. The photo comes
 * back in the register it was cast in, before anything reads it.
 */
internal fun BytecodePatchContext.hookInstantsCamera(camera: InstantsCamera) {
    for (site in camera.made) {
        val method = mutableClassDefBy(site.type).methods.single(site::names)
        method.steps().indices.filter { method.steps()[it].makesCamera() }.sortedDescending().forEach { at ->
            method.addInstructions(at + 1, "invoke-static { }, $INSTANTS_CAMERA_OPENED")
        }
    }
    mutableClassDefBy(camera.closed.type).methods.single(camera.closed::names)
        .addInstructions(0, "invoke-static { }, $INSTANTS_CAMERA_CLOSED")
    for (site in camera.taken) {
        val method = mutableClassDefBy(site.type).methods.single(site::names)
        val cast = method.photoCast()
        val photo = (method.steps()[cast] as OneRegisterInstruction).registerA
        method.addInstructions(
            cast + 1,
            """
                invoke-static/range { v$photo .. v$photo }, $INSTANTS_PHOTO_SWAP
                move-result-object v$photo
            """,
        )
    }
}

private fun Method.steps(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Instruction.calls() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.makesCamera() = opcode == Opcode.NEW_INSTANCE &&
    ((this as ReferenceInstruction).reference as TypeReference).type == INSTANTS_CAMERA

/** An `invoke` of eight arguments, as Instagram's screens hold their callbacks, that calls the camera's sending step. */
private fun Method.handsPhotoOn() = name == "invoke" && returnType == OBJECT &&
    parameterTypes.map(CharSequence::toString) == List(8) { OBJECT } && steps().any { step ->
        (step.opcode == Opcode.INVOKE_STATIC || step.opcode == Opcode.INVOKE_STATIC_RANGE) && step.calls()?.let {
            it.definingClass == INSTANTS_CAMERA && it.parameterTypes.map(CharSequence::toString) == PHOTO_STEP_PARAMETERS
        } == true
    }

/** Where the photo is read out of the arguments, or -1. */
private fun Method.photoCast() = steps().indexOfFirst {
    it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == BITMAP
}
