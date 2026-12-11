package com.nth.patches.mapswithme.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.mapswithme.fingerprints.AlohalyticsLogEventFingerprint
import com.nth.patches.mapswithme.fingerprints.AppAnalyticsSendEventFingerprint
import com.nth.patches.mapswithme.fingerprints.FirebaseAnalyticsEngineSendEventFingerprint
import com.nth.patches.mapswithme.shared.MapsWithMeConstants.COMPATIBILITY_MAPS_WITH_ME

@Suppress("unused")
val mapsWithMeDisableAnalyticsPatch = patch(
    name = "Disable Analytics & Tracking",
    description = "Disables Alohalytics, Firebase, and AppAnalytics telemetry event tracking in MAPS.ME.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MAPS_WITH_ME)

    execute {
        AlohalyticsLogEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        AppAnalyticsSendEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        FirebaseAnalyticsEngineSendEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}
