package app.v1b3harshal.patches.imou.quality

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val IMAGE_SIZE_4K = "-0x7e5"

/**
 * Locks playback/download to the main stream at the best offered clarity
 * (4K constant, 2880x1620 on the current UHD camera).
 */
@Suppress("unused")
val imouMainStreamUhdPatch = bytecodePatch(
    name = "Lock main stream and UHD quality",
    description = "Forces the main stream at the highest clarity constant (UHD/4K) "
        + "for Imou exports, downloads and playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        // StreamClarity: getImageSize, getStreamChannel, isMainStream.
        val clarity = "Lcom/mm/lc/baseplaymodule/cache/entity/StreamClarity;"
        mutableImouMethod(clarity, "getImageSize", "", "I").replaceImouBody(
            "const/16 v0, $IMAGE_SIZE_4K\nreturn v0",
        )
        mutableImouMethod(clarity, "getStreamChannel", "", "I").replaceImouBody(
            "const/4 v0, 0x0\nreturn v0",
        )
        mutableImouMethod(clarity, "isMainStream", "", "Z").replaceImouBody(
            "const/4 v0, 0x1\nreturn v0",
        )

        // VideoPlayParameter: stream mode and image size.
        val videoParam = "Lcom/lc/lcsdk/Data/VideoPlayParameter;"
        mutableImouMethod(videoParam, "getStreamMode", "", "I").replaceImouBody(
            "const/4 v0, 0x0\nreturn v0",
        )
        mutableImouMethod(videoParam, "imageSize", "", "I").replaceImouBody(
            "const/16 v0, $IMAGE_SIZE_4K\nreturn v0",
        )

        // GetRTRestUrlTask: RT restart request quality.
        val rtTask = "Lcom/lc/lcsdk/rest/GetRTRestUrlTask;"
        mutableImouMethod(rtTask, "getImageSize", "", "I").replaceImouBody(
            "const/16 v0, $IMAGE_SIZE_4K\nreturn v0",
        )
        mutableImouMethod(rtTask, "getStreamMode", "", "I").replaceImouBody(
            "const/4 v0, 0x0\nreturn v0",
        )

        // Download worker c.w(): both STREAMMODE checks resolve to STREAM_MAIN.
        val worker = mutableImouMethod(
            "Lcom/android/lc/download/api/work/c;",
            "w",
            "Lcom/android/lc/download/api/entity/LCDownloadTask;",
            "V",
        )
        val target = "Lcom/lc/lcsdk/LCSDK_StatusCode\$STREAMMODE;->STREAM_SUB1:Lcom/lc/lcsdk/LCSDK_StatusCode\$STREAMMODE;"
        val replacement = "sget-object v%d, Lcom/lc/lcsdk/LCSDK_StatusCode\$STREAMMODE;->STREAM_MAIN:Lcom/lc/lcsdk/LCSDK_StatusCode\$STREAMMODE;"
        var replaced = 0
        val instructions = worker.implementation!!.instructions
        for (index in instructions.indices) {
            val insn = instructions[index]
            if (insn is ReferenceInstruction && insn.reference.toString() == target) {
                // Preserve whichever register the stock instruction loaded.
                val reg = (insn as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                worker.replaceInstruction(index, replacement.format(reg))
                replaced++
            }
        }
        check(replaced == 2) { "Imou worker STREAM_SUB1 matches: expected 2, got $replaced" }
    }
}
