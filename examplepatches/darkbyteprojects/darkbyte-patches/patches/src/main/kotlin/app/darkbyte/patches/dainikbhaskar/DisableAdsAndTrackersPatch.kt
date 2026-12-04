package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DAINIKBHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val disableBhaskarServerTrackingPatch = patch {
    execute {
        BhaskarAnalyticsTrackFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        BhaskarAnalyticsIdentifyFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        NonDbTrackingFetchFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """
        )
    }
}

private val disableFirebaseMeasurementQueuePatch = patch {
    execute {
        OxeQueueTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableThirdPartyAndAppTrackersPatch = patch {
    execute {
        FacebookSdkFullyInitializeFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        FacebookSdkAutoInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        ComscoreAnalyticsStartFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        MixpanelFlushFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

@Suppress("unused")
val disableFirebaseTrackingPatch = patch(
    name = "Disable ads and trackers",
    description = "Disables Firebase Analytics, Mixpanel, Comscore, Facebook SDK, Bhaskar analytics tracking, and non-DB API telemetry.",
    default = true
) {
    compatibleWith(DAINIKBHASKAR_COMPATIBILITY)

    dependsOn(disableFirebaseMeasurementQueuePatch)
    dependsOn(disableBhaskarServerTrackingPatch)
    dependsOn(disableThirdPartyAndAppTrackersPatch)
}