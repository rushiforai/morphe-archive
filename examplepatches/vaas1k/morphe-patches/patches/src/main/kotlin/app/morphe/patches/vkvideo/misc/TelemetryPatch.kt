package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO_TV

internal object MyTrackerInitFingerprint : Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "initTracker",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/app/Application;")
)

internal object MyTrackerTrackEventFingerprint : Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

internal object MyTrackerTrackEventWithMapFingerprint : Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;")
)

@Suppress("unused")
val telemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables MyTracker and embedded analytics trackers.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    compatibleWith(COMPATIBILITY_VK_VIDEO_TV)

    execute {
        var matched = 0
        MyTrackerInitFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
            matched++
        }

        MyTrackerTrackEventFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
            matched++
        }

        MyTrackerTrackEventWithMapFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
            matched++
        }

        println("TelemetryPatch: neutralized $matched/3 MyTracker method(s)")
    }
}
