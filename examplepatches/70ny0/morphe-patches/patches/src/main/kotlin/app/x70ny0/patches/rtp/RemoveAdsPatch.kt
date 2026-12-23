package app.x70ny0.patches.rtp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops the Google Mobile Ads SDK from starting, blocks its AppMeasurement task, " +
        "and drops the preroll ad tag from media playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        // Ads SDK content provider never initialises.
        MobileAdsInitProviderAttachInfoFingerprint.method.addInstructions(0, "return-void")

        // The ads AppMeasurement background task does nothing.
        AdsMeasurementRunnableFingerprint.method.addInstructions(0, "return-void")

        // Null the ad tag URL (fourth parameter) so no preroll is attached to the MediaItem.
        // p3 maps to a high register here, so const/16 is used (const/4 cannot encode it).
        MediaItemAdTagFingerprint.method.addInstructions(0, "const/16 p3, 0x0")
    }
}
