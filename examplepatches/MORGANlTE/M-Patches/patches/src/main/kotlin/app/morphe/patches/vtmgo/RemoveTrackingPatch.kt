package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Stops the app from sending your viewing data to analytics and audience " +
            "measurement services. A few anonymous playback pings to the video servers " +
            "are kept, because playback itself stops working without them."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        // DPG tracking module (tracking-module.api.dpgmedia.cloud, Snowplow).
        TrackingSdkTrackFingerprint.method.addInstruction(0, "return-void")

        // Mux video analytics beacons.
        MuxDispatchDataEventFingerprint.method.addInstruction(0, "return-void")

        // Gemius audience / netpanel and in-stream measurement.
        GemiusBaseEventSendEventFingerprint.method.addInstruction(0, "return-void")
        GemiusAudienceEventSenderFingerprint.method.addInstruction(0, "return-void")
    }
}
