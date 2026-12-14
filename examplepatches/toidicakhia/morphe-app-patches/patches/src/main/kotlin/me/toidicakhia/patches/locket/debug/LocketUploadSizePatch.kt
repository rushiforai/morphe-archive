package me.toidicakhia.patches.locket.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val UPLOAD_DEBUG =
    "Lme/toidicakhia/extension/locket/debug/LocketUploadDebug;"

/**
 * Shows the local file size just before Locket starts a Firebase Storage
 * upload. In 2.4.1 the upload entry point is Firebase Storage's
 * `putFile(Uri, metadata)` (`wpe.h`); the size is read from the Uri and shown
 * as a toast plus a `LocketUpload` log line when the Extra switch is on.
 */
@Suppress("unused")
val locketUploadSizePatch = bytecodePatch(
    name = "Upload size debug",
    description = "Shows the size of the file being uploaded as a toast and in logcat. " +
        "Useful for checking photo/video compression before sending. Off by default; " +
        "enable it in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.DEBUG)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markUploadDebugPatchApplied()V")
        }

        // p0 is the storage reference, p1 the local file Uri. v0/v1 are the
        // method's only locals and are written before any later read.
        LocketStoragePutFileFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
                    move-result-object v0
                    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object v1
                    invoke-static {v0, v1}, $UPLOAD_DEBUG->onPutFilePath(Ljava/lang/String;Ljava/lang/String;)V
                """.trimIndent()
            )
        }
    }
}
