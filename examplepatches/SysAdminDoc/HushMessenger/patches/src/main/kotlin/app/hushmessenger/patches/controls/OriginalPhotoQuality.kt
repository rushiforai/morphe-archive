package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The JPEG quality msys's Java transcoder encodes a photo at; native code calls it by name, so it keeps its name in
 * every build. With Send photos at original quality on, an HD photo whose long side fits 4096 goes through that
 * transcoder whole, and Messenger gives an HD photo 4032 pixels or more on its long side the server's lowest quality,
 * so it came out smoothed (#324). The hook hands the extension the HD answer on its way out.
 */
internal const val IMAGE_TRANSCODE_QUALITY = "$MEDIA_TRANSCODER->getImageTranscodeQuality(Landroid/graphics/Bitmap;Ljava/util/Map;)I"
internal const val TRANSCODE_QUALITY_CALL =
    "Lapp/hushmessenger/extension/OriginalPhoto;->transcodeQuality(ILandroid/graphics/Bitmap;Ljava/util/Map;)I"
private const val QUALITY_MAX = "Ljava/lang/Math;->max(II)I"

/** The HD answer's return: its index and register. */
internal class ImageQualityReturn(val at: Int, val quality: Int)

private fun Method.calls(at: Int, reference: String) =
    ((implementation!!.instructions.elementAt(at) as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == reference

/**
 * The method's last instruction is `return vQ`, right after `move-result vQ` of Math.max(II)I, the HD branch's floor
 * on Messenger's own answer. Nothing jumps onto the return, nothing in the method writes the bitmap or the extras, and
 * every register the call names fits four bits. Null when the method has any other shape.
 */
internal fun Method.imageQualityReturn(): ImageQualityReturn? {
    if (hookId() != IMAGE_TRANSCODE_QUALITY) return null
    val code = implementation?.instructions?.toList() ?: return null
    val at = code.lastIndex
    if (at < 2 || code[at].opcode != Opcode.RETURN || code[at - 1].opcode != Opcode.MOVE_RESULT) return null
    val quality = (code[at] as OneRegisterInstruction).registerA
    if ((code[at - 1] as OneRegisterInstruction).registerA != quality) return null
    if (code[at - 2].opcode != Opcode.INVOKE_STATIC || !calls(at - 2, QUALITY_MAX)) return null
    if (at in jumpTargets() || at - 1 in jumpTargets()) return null
    val bitmap = parameterRegister(1)
    val extras = parameterRegister(2)
    if (quality > 15 || bitmap > 15 || extras > 15) return null
    val writesInput = code.any {
        it.opcode.setsRegister() && it is OneRegisterInstruction &&
            (it.registerA in setOf(bitmap, extras) || (it.opcode.setsWideRegister() && it.registerA + 1 in setOf(bitmap, extras)))
    }
    return if (writesInput) null else ImageQualityReturn(at, quality)
}

/** A second pass over a method this already went into leaves it as it is. */
private fun Method.imageQualityRouted() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == TRANSCODE_QUALITY_CALL
} == true

internal fun MutableMethod.validateImageQuality() {
    if (!imageQualityRouted() && imageQualityReturn() == null) {
        throw PatchException("Messenger controls: the photo transcoder's quality answer changed in ${hookId()}")
    }
}

/** The HD answer goes through the extension, with the bitmap and the send's extras, before Messenger returns it. */
internal fun MutableMethod.injectImageQuality() {
    validateImageQuality()
    if (imageQualityRouted()) return
    val site = imageQualityReturn()!!
    addInstructions(site.at, """
        invoke-static {v${site.quality}, p1, p2}, $TRANSCODE_QUALITY_CALL
        move-result v${site.quality}
    """.trimIndent())
}
