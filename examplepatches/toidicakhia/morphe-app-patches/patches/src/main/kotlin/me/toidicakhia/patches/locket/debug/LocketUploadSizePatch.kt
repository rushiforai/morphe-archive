package me.toidicakhia.patches.locket.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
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
 * upload. The size is read from the file path/URI and shown as a toast plus a
 * `LocketUpload` log line when the Extra switch is on.
 */
@Suppress("unused")
val locketUploadSizePatch = bytecodePatch(
    name = "Upload size debug",
    description = "Shows the size of the file being uploaded as a toast and in logcat. " +
        "Useful for checking photo/video compression before sending.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.DEBUG)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markUploadDebugPatchApplied()V")
        }

        LocketStoragePutFileFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p1, p2, p3}, $UPLOAD_DEBUG->onPutFile(" +
                    "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V"
            )
        }
    }
}
