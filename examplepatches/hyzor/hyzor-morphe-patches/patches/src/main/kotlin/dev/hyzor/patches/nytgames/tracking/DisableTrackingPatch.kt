package dev.hyzor.patches.nytgames.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.nytgames.shared.Constants.NYT_GAMES
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 6.53.0 ships only `firebase_crashlytics_collection_enabled`; the rest are added. Without them
 * Google Analytics for Firebase still reports `first_open`, `session_start`, `user_engagement`
 * and screen views by itself, and Firebase Performance and Sessions start their own collectors.
 *
 * `firebase_data_collection_default_enabled` is the FirebaseApp-wide default; setting it false
 * does not disable Remote Config or Messaging (both are read explicitly by the app), it only
 * stops the automatic collection those components do not need.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or install attribution.
 *
 * 6.53.0 bundles Google Mobile Ads and Amazon Ads, and reads the advertising ID through Google
 * Play services, so all five are present. `INTERNET`, `ACCESS_NETWORK_STATE`, `BILLING`, `C2DM`
 * (push) and the rest stay.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Content providers that initialise an SDK before the app's own code runs.
 *
 * `MobileAdsInitProvider` is how Google Mobile Ads starts itself without an explicit
 * `MobileAds.initialize()` call (the games code never makes one); `DdRumContentProvider` is
 * Datadog's RUM content-provider instrumentation. Both are disabled rather than removed so
 * every authority declared in the manifest stays matched.
 */
private val PROVIDERS_TO_DISABLE = listOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.datadog.android.rum.DdRumContentProvider",
)

/**
 * Services that only exist to upload or keep alive the SDKs the flags above switch off:
 * Google Analytics' measurement services, Google Mobile Ads' background service, and the
 * Firebase Sessions lifecycle service when a build declares it.
 */
private val SERVICES_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.ads.AdService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

/**
 * Receivers that only feed analytics or attribution: Google Analytics' measurement receiver
 * and the app's own Play install-referrer receiver (which forwards the referrer to ET2 and
 * stores the `InstallType` conversion flag).
 */
private val RECEIVERS_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.nytimes.games.core.util.InstallReferrerReceiver",
)

/**
 * The manifest half of [disableTrackingPatch]: pins the Firebase flags off, removes the
 * advertising-ID / install-referrer permissions, and disables the SDK auto-init providers plus
 * the analytics upload services and receivers.
 *
 * `FirebaseInitProvider`, Firebase Messaging and Firebase Remote Config stay enabled: push
 * notifications and the app's Remote Config feature flags depend on them, so the Firebase
 * installation ID still exists, but with Analytics, Crashlytics, Performance and Sessions off
 * it is no longer used for measurement.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics, Performance and Sessions collection " +
        "off, removes the advertising-ID and installer-attribution permissions, and disables " +
        "the ads/Datadog auto-init providers and the analytics upload services.",
) {
    compatibleWith(NYT_GAMES)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "NYT Games: AndroidManifest.xml has no <application> element.",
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
                    "NYT Games: none of the advertising-ID or install-referrer permissions were " +
                        "found in AndroidManifest.xml. Re-resolve this patch against the " +
                        "current APK.",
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

            val disabledProviders = disable("provider", PROVIDERS_TO_DISABLE)
            if (disabledProviders == 0) {
                throw PatchException(
                    "NYT Games: neither the Google Mobile Ads nor the Datadog auto-init " +
                        "provider was found in AndroidManifest.xml. Re-resolve " +
                        "PROVIDERS_TO_DISABLE against the current APK.",
                )
            }

            // Not every build declares the Sessions service, so this one is best-effort; the
            // measurement services are required and are checked below.
            disable("service", SERVICES_TO_DISABLE)
            val measurementServices = disable(
                "service",
                listOf(
                    "com.google.android.gms.measurement.AppMeasurementService",
                    "com.google.android.gms.measurement.AppMeasurementJobService",
                ),
            )
            if (measurementServices == 0) {
                throw PatchException(
                    "NYT Games: the Google Analytics measurement services were not found in " +
                        "AndroidManifest.xml. Re-resolve SERVICES_TO_DISABLE against the " +
                        "current APK.",
                )
            }

            disable("receiver", RECEIVERS_TO_DISABLE)
        }
    }
}

/**
 * Stops the third-party tracking in NYT Games 6.53.0: AppsFlyer attribution, Datadog RUM/logs/
 * tracing, Google Analytics for Firebase, Crashlytics and Firebase Performance/Sessions, plus
 * the Google Mobile Ads SDK that collects the advertising ID.
 *
 * ### What 6.53.0 actually ships
 *
 * The third-party SDKs in the APK are Google Mobile Ads, Amazon Ads, AppsFlyer, Datadog,
 * Statsig and DataDome. Everything else in `com.nytimes.*` is the app's own code:
 *
 * - **AppsFlyer** — `CrosswordApplication.onCreate` inlines `subscribeForDeepLink` → `init` →
 *   `getAppsFlyerUID` → `start`, then sends the AppsFlyer ID to ET2 as `appsflyer-id`.
 *   This is install/session attribution, not app functionality.
 * - **Datadog** — `DatadogModule` configures RUM, logs and an OkHttp tracing interceptor, and
 *   `DatadogGamesWebViewTracker` records the hybrid WebView sessions. Pure telemetry.
 * - **Google Analytics for Firebase / Crashlytics / Performance / Sessions** — shipped for
 *   the standard Firebase collection, with `CrosswordApplication.onCreate` explicitly calling
 *   `setCrashlyticsCollectionEnabled(true)`. `FirebaseAnalytics.logEvent` has **no call site**
 *   in the app, so most of the collection is the SDK's own automatic events and the crash
 *   reporter; the manifest flags are therefore the important half.
 * - **Google Mobile Ads / Amazon Ads** — ad SDKs, no ad request call sites in the games code
 *   (the subscription patch hides the ad surfaces). They still initialise and read the
 *   advertising ID, so their auto-init provider and permissions are removed.
 *
 * ### Hooks
 *
 * 1. `Datadog.initialize` returns null before the SDK core is created; its sole caller
 *    (`DatadogModuleKt.c`) null-checks the result and skips setup, and every logger, RUM monitor
 *    and tracing interceptor the app builds then resolves to the SDK's no-op core.
 * 2. `DataCollectionArbiter.isAutomaticDataCollectionEnabled` returns `false`, so Crashlytics
 *    never uploads even though the app forces the collection flag to `true` and Firebase's
 *    remote setting could re-enable it.
 * 3. AppsFlyer's `init`, `start(Context)` and `getAppsFlyerUID(Context)` return early / null,
 *    so the SDK is never initialised, no session is sent and the ID stored in ET2 is empty.
 * 4. Manifest flags and component disables cover Google Analytics, Firebase Performance and
 *    Sessions, the ads/Datadog auto-init providers, the analytics upload services and the
 *    Play install-referrer receiver; the AD_ID and ads-services permissions are removed.
 *
 * ### What is deliberately left alone
 *
 * - **Statsig** — its remote config drives feature flags the app reads (for example the
 *   Duolingo acquisition and Crossword family-week flags), so switching it off is a functional
 *   change. Its gateway is `www.nytimes.com/statsig` (the app's own host) and the user object
 *   carries a hashed Android ID; see "Known limits" in `docs/apps/nyt-games.md`.
 * - **DataDome** — the subauth network stack sends every request through its bot-detection
 *   interceptor and a challenge would break sign-in. It is a security control, not telemetry.
 * - **Iterate surveys** — only loads when the app decides to show a survey; it is a feature,
 *   not background collection.
 * - **Firebase Installations / Remote Config / Messaging** — push notifications and the
 *   Remote Config feature flags depend on them; they keep their installation ID.
 * - **Amazon Ads** — no initialisation call site in the games code; the shipped activities are
 *   inert. Removing libraries is a repackaging change, not a patch.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops third-party tracking at the source: AppsFlyer install attribution, " +
        "Datadog RUM/logs/tracing, Google Analytics for Firebase, Crashlytics, Firebase " +
        "Performance and Sessions, and the Google Mobile Ads SDK. Removes the advertising-ID " +
        "and install-referrer permissions. Feature flags, push notifications and sign-in keep " +
        "working.",
    default = true,
) {
    compatibleWith(NYT_GAMES)

    dependsOn(trackingManifestPatch, spoofCertificateHeaderPatch)

    execute {
        DatadogInitFingerprint.method.returnEarlyNull()
        CrashlyticsCollectionFingerprint.method.returnEarly(false)

        AppsFlyerInitFingerprint.method.returnEarlyNull()
        AppsFlyerStartFingerprint.method.returnEarlyVoid()
        AppsFlyerUidFingerprint.method.returnEarlyNull()
    }
}
