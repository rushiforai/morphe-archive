package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketQueuedUploadInitFingerprint
import me.toidicakhia.patches.locket.lastReturnVoidIndex
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val WHOOSH = "Lme/toidicakhia/extension/locket/camera/LocketSendWhoosh;"

@Suppress("unused")
val locketSendWhooshPatch = patch(
    name = "Custom send-confirmation whoosh SFX",
    description = "Plays a short custom whoosh when a Locket finishes sending. Toggleable in Locket Extra.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markSendWhooshPatchApplied()V")
        LocketQueuedUploadInitFingerprint.matchSingle().method.apply {
            addInstruction(lastReturnVoidIndex(this, "Ly3e;-><init>"),
                "invoke-static/range {p0 .. p0}, $WHOOSH->onUpload(Ljava/lang/Object;)V")
        }
    }
}
