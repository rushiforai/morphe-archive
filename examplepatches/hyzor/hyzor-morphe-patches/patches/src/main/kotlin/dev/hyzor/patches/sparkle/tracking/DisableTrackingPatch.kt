/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the permission-removal list and the
 * "disable the initialising components" approach are adapted from the Sleep as Android,
 * SnoreLab, Trakt, nzb360 and FolderSync "Disable tracking" patches in this repository, whose
 * manifest helpers come from BholeyKaBhakt/android-patches-xtra and
 * springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.sparkle.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.sparkle.shared.Constants.SPARKLE
import dev.hyzor.patches.util.returnEarly
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 2.4.0 only ships `firebase_crashlytics_collection_enabled=false`; everything else is added.
 * Google Analytics for Firebase is initialised on every start by `FirebaseInitProvider` ->
 * `AnalyticsConnectorRegistrar`, and it reports `first_open`, `session_start`,
 * `user_engagement`, screen views and the advertising ID by itself, whatever the app logs
 * (Sparkle never calls `FirebaseAnalytics` directly). `firebase_sessions_enabled=false` stops
 * the separate Sessions component, and the consent defaults stop the advertising-ID read even
 * on a build where the AD_ID permission is re-added.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * `INTERNET`, `BILLING`, the TV input permissions and the rest of the app's permissions stay:
 * this patch removes tracking identifiers, not functionality.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

/**
 * Google Analytics' upload paths and the Firebase Sessions lifecycle service.
 *
 * They are disabled rather than removed so the manifest stays valid. 2.4.0 already declares
 * `SessionLifecycleService` with `android:enabled="false"`; setting the flag again is harmless
 * and keeps a future build that re-enables it from starting it.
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
 * The manifest half of [disableTrackingPatch]: pins the Firebase Analytics, Crashlytics and
 * Sessions flags off, removes the advertising-ID and install-attribution permissions, and
 * disables the Google Analytics upload components.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics and Sessions collection off, removes " +
        "the advertising-ID and installer-attribution permissions, and disables the Google " +
        "Analytics upload services and receiver.",
) {
    compatibleWith(SPARKLE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Sparkle TV: AndroidManifest.xml has no <application> element.",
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
                    "Sparkle TV: none of the advertising-ID or install-referrer permissions " +
                        "were found in AndroidManifest.xml. Re-resolve this patch against the " +
                        "current APK.",
                )
            }

            var disabledComponents = 0
            for (tag in listOf("service", "receiver")) {
                val components = document.getElementsByTagName(tag)
                val names = if (tag == "service") ANALYTICS_SERVICES else ANALYTICS_RECEIVERS
                for (index in 0 until components.length) {
                    val element = components.item(index) as? Element ?: continue
                    if (element.getAttribute("android:name") in names) {
                        element.setAttribute("android:enabled", "false")
                        disabledComponents++
                    }
                }
            }

            if (disabledComponents == 0) {
                throw PatchException(
                    "Sparkle TV: none of the Google Analytics / Firebase Sessions components " +
                        "were found in AndroidManifest.xml. Re-resolve ANALYTICS_SERVICES and " +
                        "ANALYTICS_RECEIVERS against the current APK.",
                )
            }
        }
    }
}

/**
 * Stops Sparkle's third-party telemetry: Google Analytics for Firebase, Crashlytics, Firebase
 * Sessions, and the advertising-ID / install-attribution identifiers that feed them.
 *
 * ### What the app actually reports
 *
 * 2.4.0 has no ad SDK and no Amplitude, Sentry, Segment, AppsFlyer, Datadog, Facebook or
 * OneSignal SDK. The telemetry is Google's:
 *
 * - **Google Analytics for Firebase** — no app code calls `FirebaseAnalytics`; the SDK is
 *   initialised by `FirebaseInitProvider` -> `AnalyticsConnectorRegistrar` and reports
 *   `first_open`, `session_start`, `user_engagement`, screen views and the advertising ID by
 *   itself.
 * - **Crashlytics** — the manifest ships `firebase_crashlytics_collection_enabled=false`, but
 *   the app's own *Send diagnostic information* switch calls
 *   `FirebaseCrashlytics.setCrashlyticsCollectionEnabled` (merged into `f5.a1.h(Z)`) and writes
 *   the SDK preference, overriding the manifest. The switch is off by default but can be
 *   turned on.
 * - **Firebase Sessions / Installations** — the session reporter and the installation ID the
 *   other components authenticate with.
 *
 * ### Hooks
 *
 * 1. **Manifest flags** — `firebase_analytics_collection_enabled=false`,
 *    `firebase_analytics_collection_deactivated=true`,
 *    `firebase_crashlytics_collection_enabled=false`, `firebase_sessions_enabled=false`,
 *    `firebase_data_collection_default_enabled=false`, the GA ad-ID/SSA-ID switches, the
 *    automatic-screen-reporting switch and the consent-storage defaults. These are what stop
 *    the SDKs' own automatic reporting and the advertising-ID read.
 * 2. **`CrashlyticsDataCollectionFingerprint`** — Crashlytics' `isCollectionEnabled` gate is
 *    forced to `false`, so the app's *Send diagnostic information* switch can no longer enable
 *    crash collection (and a preference left at `true` by a previous stock install is ignored).
 * 3. **Identifiers** — the AD_ID, `ACCESS_ADSERVICES_*` and Play install-referrer permissions
 *    are removed, so the advertising ID and the install attribution cannot be read.
 * 4. **Upload components** — the Google Analytics measurement service/job service/receiver and
 *    the Firebase Sessions lifecycle service are disabled.
 *
 * ### What is deliberately left alone
 *
 * `FirebaseInitProvider`, Firebase Messaging and the rest of the Firebase components stay
 * enabled: the app only uses Firebase for telemetry, but removing the provider would break the
 * SDK initialisation the rest of the build expects. `INTERNET`, billing, the TV input services
 * and every playback/EPG feature are untouched. The app's first-party features (Plex, HDHomeRun,
 * Stalker, OpenSubtitles, the optional account sharing) are part of the app, not third-party
 * telemetry.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Sparkle's Google Analytics for Firebase event reporting, keeps " +
        "Crashlytics and Firebase Sessions collection off even when \"Send diagnostic " +
        "information\" is enabled, and removes the advertising-ID and Play installer-attribution " +
        "permissions. Playback, EPG, billing and the rest of the app keep working.",
    default = true,
) {
    compatibleWith(SPARKLE)

    dependsOn(trackingManifestPatch)

    execute {
        CrashlyticsDataCollectionFingerprint.method.returnEarly(false)
    }
}
