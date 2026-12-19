package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Opt-in developer/testing patch (OFF by default) that unlocks master and per-tier switches
 * (Tiers 1, 2, 3) inside Patch settings so testers can verify individual emergency fallback tiers.
 *
 * Without this patch, the 911 emergency override and all 4 tiers are hard-locked ON at all times
 * so normal users can never accidentally disable emergency calling.
 */
@Suppress("unused")
val developerEmergencyControlsPatch = patch(
    name = "Developer: Emergency tier controls",
    description = "For testing only (off by default). Unlocks master and per-tier switches (Tiers 1-3) " +
        "inside Patch settings so you can test individual 911 fallback tiers. Leave disabled for normal " +
        "use so emergency calling can never be turned off accidentally.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    dependsOn(defaultPhoneAppPatch, patchSettingsPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.emergency.DEV_TIER_CONTROLS")
                setAttribute("android:value", "true")
            }
        }
    }
}
