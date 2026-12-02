/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the "disable the initialising components"
 * approach and the permission-removal list are adapted from the FolderSync, SnoreLab and Trakt
 * "Disable tracking" patches in this repository, whose manifest helpers come from
 * BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.sleep.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.sleep.shared.Constants.SLEEP
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 20261125 already ships `firebase_analytics_collection_enabled=false`,
 * `google_analytics_ssaid_collection_enabled=false` and
 * `google_analytics_default_allow_ad_personalization_signals=false`, but the app overrides the
 * first one at runtime through `setAnalyticsCollectionEnabled`, which is why the patch also
 * hooks that method. The remaining keys are added: Crashlytics, Performance and Sessions are not
 * bundled in this build, but pinning them keeps a later build that adds them from collecting by
 * default.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
)

/**
 * Facebook Audience Network's opt-in flags. `20261125` bundles the Audience Network SDK but not
 * the Facebook core SDK, so these keys are merged in from the ad dependency and are currently
 * inert; turning them off keeps a build that bundles the core SDK from auto-initialising it.
 */
private val FACEBOOK_FLAGS = setOf(
    "com.facebook.sdk.AutoInitEnabled",
    "com.facebook.sdk.AutoLogAppEventsEnabled",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled",
)

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * `BILLING`, `INTERNET` and the app's sync permissions are untouched. All four are declared in
 * 20261125 (Google Mobile Ads and the Audience Network SDK are bundled, and `ReferrerCheck`
 * queries the Play Install Referrer), so a build without them has to be re-checked rather than
 * silently skipped.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

/**
 * Google Analytics' upload components. They start themselves through the manifest, so
 * disabling them is what stops the automatic `first_open`/`session_start` reporting even
 * before the app code runs. Firebase Sessions is not bundled in this build; the entry is
 * harmless and covers a build that adds it.
 */
private val ANALYTICS_SERVICES = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

private val ANALYTICS_RECEIVERS = listOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

/**
 * The manifest half of [disableTrackingPatch]: pins the Firebase flags off, turns the Facebook
 * opt-in flags off, removes the advertising-ID and install-attribution permissions, and
 * disables the Google Analytics upload components.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics collection off, removes the advertising-ID and " +
        "installer-attribution permissions, and disables the Google Analytics upload services " +
        "and receiver.",
) {
    compatibleWith(SLEEP)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Sleep as Android: AndroidManifest.xml has no <application> element.",
                )

            val present = mutableSetOf<String>()
            val declared = application.getElementsByTagName("meta-data")
            for (index in 0 until declared.length) {
                val element = declared.item(index) as? Element ?: continue
                val name = element.getAttribute("android:name")
                val off = FORCE_OFF_KEYS.firstOrNull { it.first == name } ?: continue
                element.setAttribute("android:value", off.second)
                present += name
            }

            FORCE_OFF_KEYS.forEach { (name, value) ->
                if (name !in present) {
                    application.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        },
                    )
                }
            }

            for (index in 0 until declared.length) {
                val element = declared.item(index) as? Element ?: continue
                if (element.getAttribute("android:name") in FACEBOOK_FLAGS) {
                    element.setAttribute("android:value", "false")
                }
            }

            var removedPermissions = 0
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = document.getElementsByTagName(tag)
                val matches = (0 until permissions.length).mapNotNull { index ->
                    val element = permissions.item(index) as? Element ?: return@mapNotNull null
                    element.takeIf { it.getAttribute("android:name") in PERMISSIONS_TO_REMOVE }
                }
                matches.forEach {
                    it.parentNode.removeChild(it)
                    removedPermissions++
                }
            }

            if (removedPermissions == 0) {
                throw PatchException(
                    "Sleep as Android: none of the advertising-ID or install-referrer " +
                        "permissions were found in AndroidManifest.xml. Re-resolve " +
                        "PERMISSIONS_TO_REMOVE against the current APK.",
                )
            }

            fun disable(tag: String, names: List<String>): Int {
                var disabled = 0
                val elements = document.getElementsByTagName(tag)
                for (index in 0 until elements.length) {
                    val element = elements.item(index) as? Element ?: continue
                    if (element.getAttribute("android:name") in names) {
                        element.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
                return disabled
            }

            val measurementServices = disable(
                "service",
                listOf(
                    "com.google.android.gms.measurement.AppMeasurementService",
                    "com.google.android.gms.measurement.AppMeasurementJobService",
                ),
            )
            if (measurementServices == 0) {
                throw PatchException(
                    "Sleep as Android: the Google Analytics measurement services were not " +
                        "found in AndroidManifest.xml. Re-resolve ANALYTICS_SERVICES against " +
                        "the current APK.",
                )
            }
            disable("service", ANALYTICS_SERVICES)
            disable("receiver", ANALYTICS_RECEIVERS)
        }
    }
}

/**
 * Stops Sleep as Android's third-party tracking: Google Analytics for Firebase, the advertising
 * ID and Play install attribution that feed it, and the Facebook Audience Network opt-ins.
 *
 * ### What 20261125 ships
 *
 * - **Google Analytics for Firebase** — the app builds its events in
 *   `com.urbandroid.sleep.share.analytics.FirebaseAnalyticsManager` (`Sleep_record`,
 *   `Alarm_set`, `Alarm_rings`, `Settings_logged`, `Install_attribution`, …) and logs them
 *   through `FirebaseAnalytics.logEvent`. The SDK additionally reports `first_open`,
 *   `session_start`, screen views and user engagement on its own.
 * - **Google Mobile Ads / Facebook Audience Network** — bundled for trial users. This patch
 *   leaves the ad SDKs functional but removes the advertising-ID and install-referrer
 *   permissions, so neither can read the GAID or the Play install attribution.
 * - **Play Install Referrer** — `ReferrerCheck` reads the campaign string and forwards it as
 *   `Install_attribution`. Removing the permission makes the check fail into its existing
 *   `catch` block.
 * - **Firebase Installations / App Check** — bundled, but not a measurement pipeline. They stay
 *   enabled because App Check protects the app's Firebase AI calls.
 *
 * ### Hooks
 *
 * 1. `FirebaseAnalyticsManager.canEnableAnalyticsGlobally` — returns `false`, so every
 *    `LogEventTemplate.send()` skips `doSend()` and the startup call in `GlobalInitializator`
 *    passes `false` to the SDK.
 * 2. `FirebaseAnalytics.setAnalyticsCollectionEnabled` — no-op. Without it, the "agree"
 *    handler of the EU consent snackbar would re-enable collection and the SDK would start
 *    reporting by itself again.
 * 3. The manifest flags keep the SDK's default off, and the AD_ID / ads-services /
 *    install-referrer permissions are removed.
 *
 * ### What is deliberately left alone
 *
 * - **Sleep Cloud sync and the Urbandroid account** stay enabled. They are the app's own
 *   features, and every upload still authenticates against the real account.
 * - **Ads for free users** stay functional, but non-personalised: the SDKs cannot read the
 *   advertising ID any more.
 * - **Crash reporting** is not a third-party upload: `ErrorReporter` writes a local report and
 *   opens an email intent, which only sends when the user chooses to.
 * - **Firebase App Check / Firebase AI** stay enabled; they are not telemetry.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Google Analytics for Firebase and the Facebook Audience Network " +
        "opt-ins, and removes the advertising-ID and Play install-referrer permissions. Ads, " +
        "Sleep Cloud sync and crash-email reporting keep working.",
    default = true,
) {
    compatibleWith(SLEEP)

    dependsOn(trackingManifestPatch)

    execute {
        AnalyticsEnabledGloballyFingerprint.method.returnEarly(false)
        FirebaseAnalyticsCollectionFingerprint.method.returnEarlyVoid()
    }
}
