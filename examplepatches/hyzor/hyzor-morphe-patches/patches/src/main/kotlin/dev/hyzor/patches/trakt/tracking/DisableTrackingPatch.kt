/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the "disable the initialising SDK services"
 * approach and the permission-removal list are adapted from the FolderSync "Disable tracking",
 * Solid Explorer "Disable telemetry" and Nova Launcher "Disable telemetry" patches in this
 * repository, whose manifest helpers come from BholeyKaBhakt/android-patches-xtra and
 * springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.trakt.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.trakt.shared.Constants.TRAKT
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * Trakt ships none of these keys in 3.34.1, so the pattern is "set the ones a future build
 * might add, insert the rest". Without them Firebase Analytics still reports `first_open`,
 * `session_start`, `user_engagement` and screen views by itself, whatever the app code logs.
 *
 * `firebase_sessions_enabled` is included because the Sessions component otherwise reports
 * session data through Analytics and Crashlytics. `firebase_crashlytics_collection_enabled`
 * makes the Crashlytics registrar skip its controller, so the uncaught-exception handler and
 * the report uploader are never installed.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * 3.34.1 bundles no ad SDK (checked: no `com.google.android.gms.ads` classes), so the AD_ID
 * permission is there for Firebase Analytics' advertising-ID collection and the install
 * referrer for attribution. `BILLING`, `INTERNET`, `C2DM` (push) and the rest stay.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

/**
 * Services that only exist to upload or keep alive the two SDKs the flags above switch off.
 *
 * `AppMeasurementService` and `AppMeasurementJobService` are Google Analytics' upload paths;
 * `SessionLifecycleService` drives Firebase Sessions. They are disabled rather than removed so
 * the manifest stays valid, and nothing else in the app binds to them.
 */
private val SDK_SERVICES_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

/**
 * Pins the Firebase/Google Analytics and Crashlytics flags off, removes the advertising-ID and
 * installer-attribution permissions, and disables the analytics upload services.
 *
 * This is the manifest half of [disableTrackingPatch]. It leaves `FirebaseInitProvider`,
 * Firebase Messaging and Firebase Remote Config alone: push notifications and the app's Remote
 * Config flags keep working, only the telemetry components are switched off.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics and Sessions collection off, removes " +
        "the advertising-ID and installer-attribution permissions, and disables the analytics " +
        "upload services.",
) {
    compatibleWith(TRAKT)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Trakt: AndroidManifest.xml has no <application> element.",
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
                    "Trakt: none of the advertising-ID or install-referrer permissions were " +
                        "found in AndroidManifest.xml. Re-resolve this patch against the " +
                        "current APK.",
                )
            }

            var disabledServices = 0
            val services = document.getElementsByTagName("service")
            for (index in 0 until services.length) {
                val element = services.item(index) as? Element ?: continue
                if (element.getAttribute("android:name") in SDK_SERVICES_TO_DISABLE) {
                    element.setAttribute("android:enabled", "false")
                    disabledServices++
                }
            }

            if (disabledServices == 0) {
                throw PatchException(
                    "Trakt: none of the Google Analytics / Firebase Sessions services were " +
                        "found in AndroidManifest.xml. Re-resolve SDK_SERVICES_TO_DISABLE " +
                        "against the current APK.",
                )
            }
        }
    }
}

/**
 * Stops Trakt's third-party telemetry: Google Analytics for Firebase, Crashlytics, Firebase
 * Sessions, and the advertising-ID / installer-attribution identifiers that feed them.
 *
 * ### What the app actually reports
 *
 * 3.34.1 has no third-party ad SDK and no Amplitude, Sentry, Segment, AppsFlyer or Facebook
 * SDK. The telemetry is Google's:
 *
 * - **Google Analytics for Firebase** — the app builds events in its own `hal` queue and
 *   `HalSendWorker` flushes them into `FirebaseAnalytics.logEvent` through its generated
 *   tracker classes. The SDK additionally reports `first_open`, `session_start`,
 *   `user_engagement` and screen views on its own.
 * - **Crashlytics** — initialised by its component registrar on every start, with the default
 *   of collection enabled. The app never calls into it, so nothing but crashes and device
 *   metadata is reported.
 * - **Firebase Sessions / Installations** — the session reporter and the installation ID the
 *   other components authenticate with.
 *
 * ### Hooks
 *
 * 1. **`FirebaseAnalytics.logEvent`** — one `return-void` in front of the SDK method. Every
 *    app event goes through it, including events a future build adds, so the app never reaches
 *    the analytics queue with anything reportable.
 * 2. **`isCollectionEnabled`** — Crashlytics' own gate is forced to `false`. The manifest flag
 *    is not enough: `TraktApplication.onCreate` calls
 *    `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(true)` (inlined, so there is no call
 *    site to hook) and rewrites the collection preference, which would override the manifest on
 *    every later start.
 * 3. **Manifest flags** — `firebase_analytics_collection_enabled=false`,
 *    `firebase_analytics_collection_deactivated=true`, `firebase_crashlytics_collection_enabled=false`,
 *    `firebase_sessions_enabled=false`, `firebase_data_collection_default_enabled=false` and
 *    `google_analytics_adid_collection_enabled=false`. These are what stop the SDKs' own
 *    automatic event reporting and the advertising-ID read, which `logEvent` alone cannot do.
 * 4. **Identifiers** — the AD_ID, `ACCESS_ADSERVICES_*` and Play install-referrer permissions
 *    are removed, so the advertising ID and the install attribution cannot be read at all.
 * 5. **Upload services** — the Google Analytics measurement services and the Firebase Sessions
 *    service are disabled.
 *
 * ### What is deliberately left alone
 *
 * `FirebaseInitProvider`, Firebase Messaging and Firebase Remote Config stay enabled: push
 * notifications and the app's Remote Config flags (including the sign-in redirect flag used by
 * [dev.hyzor.patches.trakt.auth.fixSignInPatch]) depend on them. The Firebase installation ID
 * therefore still exists, but with Analytics, Crashlytics and Sessions off it is no longer sent
 * to Google for measurement. The Younify streaming-service connector is also untouched: it only
 * runs after the user chooses to link a streaming account, and it is a feature rather than
 * background telemetry.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops the app's Firebase Analytics event reporting and turns off Google " +
        "Analytics, Crashlytics and Firebase Sessions collection. Removes the advertising-ID " +
        "and Play installer-attribution permissions. Push notifications, Remote Config and the " +
        "optional streaming-service connector keep working.",
    default = true,
) {
    compatibleWith(TRAKT)

    dependsOn(trackingManifestPatch, spoofCertificateHeaderPatch)

    execute {
        FirebaseLogEventFingerprint.method.returnEarlyVoid()
        CrashlyticsCollectionFingerprint.method.returnEarly(false)
    }
}
