package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object VkMainTrackerEventBFingerprint : Fingerprint(
    definingClass = "Lcom/vk/metrics/eventtracking/VkMainTracker;",
    name = "B",
    returnType = "V",
    parameters = listOf("Lcom/vk/metrics/eventtracking/Event;")
)

internal object VkMainTrackerEventDFingerprint : Fingerprint(
    definingClass = "Lcom/vk/metrics/eventtracking/VkMainTracker;",
    name = "d",
    returnType = "V",
    parameters = listOf("Lcom/vk/metrics/eventtracking/Event;")
)

internal object OneLogLogFingerprint : Fingerprint(
    definingClass = "Lru/ok/android/onelog/OneLog;",
    name = "log",
    returnType = "V",
    parameters = listOf("Lru/ok/android/onelog/OneLogItem;")
)

internal object OneLogImplAppendFingerprint : Fingerprint(
    definingClass = "Lru/ok/android/onelog/OneLogImpl;",
    name = "append",
    returnType = "V",
    parameters = listOf("Lru/ok/android/onelog/OneLogItem;")
)

internal object OneLogImplUploadItemFingerprint : Fingerprint(
    definingClass = "Lru/ok/android/onelog/OneLogImpl;",
    name = "upload",
    returnType = "V",
    parameters = listOf("Lru/ok/android/onelog/OneLogItem;")
)

internal object OneLogImplUploadCollectionFingerprint : Fingerprint(
    definingClass = "Lru/ok/android/onelog/OneLogImpl;",
    name = "upload",
    returnType = "V",
    parameters = listOf("Ljava/util/Collection;")
)

@Suppress("unused")
val tvTelemetryPatch = bytecodePatch(
    name = "Disable TV telemetry",
    description = "Disables VK event tracking (VkMainTracker) and OneLog telemetry uploads in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        VkMainTrackerEventBFingerprint.method.addInstructions(0, "return-void")
        VkMainTrackerEventDFingerprint.method.addInstructions(0, "return-void")
        OneLogLogFingerprint.method.addInstructions(0, "return-void")
        OneLogImplAppendFingerprint.method.addInstructions(0, "return-void")
        OneLogImplUploadItemFingerprint.method.addInstructions(0, "return-void")
        OneLogImplUploadCollectionFingerprint.method.addInstructions(0, "return-void")
    }
}
