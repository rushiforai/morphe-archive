package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Strip photo details (#276). Two of Messenger's routes send where, when and on what a photo was taken. Its photo
 * resizer copies twenty EXIF tags from the picked photo into the smaller copy it makes and saves them with it, and msys
 * sends a photo under its passthrough size as the file itself. [STRIP_PHOTO_DETAILS] hands the resizer's copy to the
 * extension right before Messenger saves it, and [PHOTO_DETAILS_CONFIG] hands it msys's transcode config on its way out,
 * so the extension can take the passthrough away. Off, both leave everything as Messenger has it.
 */
internal const val STRIP_PHOTO_DETAILS = "strip_photo_details"
internal const val PHOTO_DETAILS_CONFIG = "photo_details_config"

private const val PHOTO_DETAILS = "Lapp/hushmessenger/extension/PhotoDetails;"
internal const val PHOTO_DETAILS_SCRUB = "$PHOTO_DETAILS->scrub(Landroid/media/ExifInterface;)V"
internal const val PHOTO_DETAILS_CONFIG_CALL = "$PHOTO_DETAILS->transcodeConfig(Ljava/util/Map;)V"
private const val EXIF_SAVE = "Landroid/media/ExifInterface;->saveAttributes()V"
/** The resizer logs this when it copies the tags, so it names the one method that does. */
private const val EXIF_COPY_LOG = "copyExif from "
private const val PASSTHROUGH_KEY = "PASSTHROUGH_THRESHOLD_KB"
private const val NATIVE_TRANSCODER_KEY = "ENABLE_UIT_TRANSCODING"

private fun Method.strings() = implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()

/**
 * The resizer's save of the copied tags: the method's one `invoke-virtual {vE}, ExifInterface.saveAttributes()`, in an
 * instance method that logs the copy. Answers the call's index and the ExifInterface's register, or null.
 */
internal fun Method.photoDetailsSave(): Pair<Int, Int>? {
    if (AccessFlags.STATIC.isSet(accessFlags) || implementation == null || EXIF_COPY_LOG !in strings()) return null
    val code = implementation!!.instructions.toList()
    val saves = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference?.toString() == EXIF_SAVE }
    val at = saves.singleOrNull() ?: return null
    val save = code[at] as? FiveRegisterInstruction ?: return null
    if (save.opcode != Opcode.INVOKE_VIRTUAL || save.registerCount != 1) return null
    return at to save.registerC
}

/** The one method that copies a photo's tags into the resizer's copy and saves them. */
internal fun findStripPhotoDetails(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(photoDetailsSaves.methods(classes).singleOrNull())

/** The saves [findStripPhotoDetails] finds, from findControls' walk; a save always loads EXIF_COPY_LOG, so that index goes first. */
internal val photoDetailsSaves = MethodCheck {
    val log = StringMatch(EXIF_COPY_LOG)
    val test: MethodTest = { _, method -> log.inCode(method) && method.photoDetailsSave() != null }
    test
}

/** msys's transcode config: getTranscodeConfig's one return of the map holding the passthrough size and the transcoder switch. */
internal fun Method.photoDetailsConfigReturn(): Int? {
    if (hookId() != TRANSCODE_CONFIG || implementation == null) return null
    val strings = strings()
    if (PASSTHROUGH_KEY !in strings || NATIVE_TRANSCODER_KEY !in strings) return null
    val code = implementation!!.instructions.toList()
    return code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.singleOrNull()
}

/** A second pass over a method this already went into leaves it as it is. */
private fun Method.photoDetailsRouted(call: String) =
    implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == call } == true

internal fun MutableMethod.validateStripPhotoDetails() {
    if (!photoDetailsRouted(PHOTO_DETAILS_SCRUB) && photoDetailsSave() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the photo resizer's save of the tags it copied")
    }
}

/** The copy goes to the extension right before Messenger saves its tags; a branch onto the save runs it too. */
internal fun MutableMethod.injectStripPhotoDetails() {
    validateStripPhotoDetails()
    if (photoDetailsRouted(PHOTO_DETAILS_SCRUB)) return
    val (at, exif) = photoDetailsSave()!!
    addInstructionsAtControlFlowLabel(at, "invoke-static/range {v$exif .. v$exif}, $PHOTO_DETAILS_SCRUB")
}

internal fun MutableMethod.validatePhotoDetailsConfig() {
    if (!photoDetailsRouted(PHOTO_DETAILS_CONFIG_CALL) && photoDetailsConfigReturn() == null) {
        throw PatchException("Messenger controls: the photo transcoder's config changed in ${hookId()}")
    }
}

/**
 * The config goes to the extension on its way out. The return's own slot becomes the call, so anything that jumps to
 * the return runs it, and Send photos at original quality's call, in before or after this, stays where it is.
 */
internal fun MutableMethod.injectPhotoDetailsConfig() {
    validatePhotoDetailsConfig()
    if (photoDetailsRouted(PHOTO_DETAILS_CONFIG_CALL)) return
    val at = photoDetailsConfigReturn()!!
    val config = (getInstruction(at) as OneRegisterInstruction).registerA
    replaceInstruction(at, "invoke-static/range {v$config .. v$config}, $PHOTO_DETAILS_CONFIG_CALL")
    addInstructions(at + 1, "return-object v$config")
}
