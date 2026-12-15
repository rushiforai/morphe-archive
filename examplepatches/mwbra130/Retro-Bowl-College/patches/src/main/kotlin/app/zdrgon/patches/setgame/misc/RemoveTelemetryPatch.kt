package app.zdrgon.patches.setgame.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.setgame.shared.Constants.COMPATIBILITY_SET
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * SET — Remove telemetry.
 *
 * Telemetry census for 2.19.3 (verified 2026-11-28; full detail
 * in the workdir RECON.md):
 *
 *  - PostHog (posthog-react-native) is the ONLY third-party
 *    analytics SDK. An AnalyticsProvider wraps PostHogProvider
 *    and useAnalytics() hands the client to the app. Its project
 *    key is a plain string in the Hermes bundle (string id 26152,
 *    file offset 0x1d9318, the only copy in the file):
 *    phc_kWCeid5F22CEMyFvBTig5QkbQUSsTVJLE4RasehtVvbj
 *  - CleverTap and Amplitude appear only as RevenueCat
 *    integration identifiers — no standalone SDKs, nothing to cut.
 *  - Firebase is Messaging / Installations / DataTransport /
 *    Firestore / Auth only. There is NO firebase-analytics.
 *    Firestore carries account sync and multiplayer — app
 *    function traffic, not telemetry, and it is not touched.
 *  - The manifest carries the advertising-ID permissions:
 *    com.google.android.gms.permission.AD_ID plus the three
 *    AdServices permissions (AD_ID / ATTRIBUTION / TOPICS), all
 *    present in the stock manifest.
 *
 * The patch:
 *  1. Overwrites the PostHog project key in the bundle with the
 *     same number of 'x' characters. The SDK still initializes,
 *     but every event it sends carries a key the PostHog project
 *     does not own, so ingestion rejects all of it. The overwrite
 *     is value-checked against the stock key (an already-cut key
 *     is left alone), and the bundle trailer SHA-1 is refreshed
 *     (see SetBundle.kt).
 *  2. Removes the four advertising-ID permissions from the
 *     manifest, so nothing in the app can read the advertising
 *     ID. All four are present in stock 2.19.3; the patch fails
 *     if a different number is found.
 *
 * It also depends on the Expo OTA-off dependency (SetBundle.kt):
 * an over-the-air bundle update would restore the stock key.
 */
@Suppress("unused")
val removeTelemetryPatch = resourcePatch(
    name = "Remove telemetry",
    description = "Stops the game reporting usage data and removes its advertising ID access. The game's only analytics service is PostHog, and its key is scrambled so the service refuses every report. Account, multiplayer and cloud saves still work. The app's over-the-air updates are turned off so an update cannot undo it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SET)

    dependsOn(disableExpoOtaPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        applyBundleEdits(
            get("assets/index.android.bundle"),
            listOf(
                BundleSite(
                    0x1d9318,
                    "phc_kWCeid5F22CEMyFvBTig5QkbQUSsTVJLE4RasehtVvbj".toByteArray(Charsets.UTF_8),
                    "x".repeat(48).toByteArray(Charsets.UTF_8),
                    "PostHog project key",
                ),
            ),
            "Remove telemetry",
            logger,
        )

        val adIdPermissions = listOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )
        document("AndroidManifest.xml").use { doc ->
            val toRemove = mutableListOf<Element>()
            val permissions = doc.getElementsByTagName("uses-permission")
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as Element
                if (el.getAttribute("android:name") in adIdPermissions) {
                    toRemove.add(el)
                }
            }
            if (toRemove.size != adIdPermissions.size) {
                throw PatchException(
                    "SET Remove telemetry: found ${toRemove.size} of " +
                        "${adIdPermissions.size} advertising-ID permissions in the " +
                        "manifest (stock 2.19.3 has all four); refusing to patch."
                )
            }
            toRemove.forEach { it.parentNode.removeChild(it) }
            logger.info("SET Remove telemetry: ${toRemove.size} advertising-ID permissions removed.")
        }
    }
}
