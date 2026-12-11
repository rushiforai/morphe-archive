package app.nopro200.patches.carly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_CARLY

private val SETUP_FINGERPRINTS = listOf(
    SetupAnalyticServicesFingerprint,
    SetupAdjustFingerprint,
    SetupCrashlyticsFingerprint,
    SetupCustomerIOFingerprint,
    CustomerIOServiceSetupFingerprint,
    SetupFacebookFingerprint,
    SetupFirebaseFingerprint,
    SetupMixpanelFingerprint,
    SetupSegmentFingerprint,
    SetupTikTokFingerprint,
    SetupZendeskFingerprint,
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops Carly from setting up its tracking SDKs (Adjust, Firebase, Crashlytics, " +
        "Segment, Mixpanel, Customer.io, Facebook, Zendesk and TikTok). Tracking calls made later " +
        "by the app are already null-safe and simply do nothing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CARLY)

    execute {
        SETUP_FINGERPRINTS.forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }
    }
}
