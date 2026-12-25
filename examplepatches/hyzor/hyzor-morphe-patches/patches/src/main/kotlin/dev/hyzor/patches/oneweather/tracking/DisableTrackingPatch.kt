/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0. Upstream's patch only no-ops the AppsFlyer start wrapper; the
 * Google consent/Blend/Firebase/MoEngage/DataStore/Crashlytics coverage and the manifest
 * half are new work for this bundle, modeled on the Sleep as Android Disable tracking
 * patch (whose manifest helpers come from BholeyKaBhakt/android-patches-xtra and
 * springfurst/morphe-patches, both GPLv3).
 */

package dev.hyzor.patches.oneweather.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.oneweather.shared.Constants.ONE_WEATHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 13.2.0 only ships `google_analytics_automatic_screen_reporting_enabled=false` (and does
 * not call `setAnalyticsCollectionEnabled` anywhere), so the app's own event code is the
 * only Firebase source — but the SDK still auto-reports `first_open`/`session_start` on
 * its own, which these keys (and the disabled measurement components) stop. The rest of
 * the keys are added so a later build that bundles more Firebase SDKs cannot collect by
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
 * Permissions that exist only for advertising-ID access or Play install attribution.
 * All four are declared in 13.2.0, so a build without them has to be re-checked rather
 * than silently skipped. `INTERNET` and the app's own sync/location permissions are
 * untouched.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Google Analytics' upload components. They start themselves through the manifest, so
 * disabling them is what stops the automatic `first_open`/`session_start` reporting even
 * before the app code runs.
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
 * The manifest half of [disableTrackingPatch]: pins the Firebase flags off, removes the
 * advertising-ID and install-attribution permissions, and disables the Google Analytics
 * upload components.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics collection off, removes the advertising-ID and " +
        "install-attribution permissions, and disables the Google Analytics upload services " +
        "and receiver.",
) {
    compatibleWith(ONE_WEATHER)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "1Weather: AndroidManifest.xml has no <application> element.",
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
                    "1Weather: none of the advertising-ID or install-attribution permissions " +
                        "were found in AndroidManifest.xml. Re-resolve PERMISSIONS_TO_REMOVE " +
                        "against the current APK.",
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

            val measurementServices = disable("service", ANALYTICS_SERVICES)
            if (measurementServices == 0) {
                throw PatchException(
                    "1Weather: the Google Analytics measurement services were not found in " +
                        "AndroidManifest.xml. Re-resolve ANALYTICS_SERVICES against the " +
                        "current APK.",
                )
            }
            disable("receiver", ANALYTICS_RECEIVERS)
        }
    }
}

/**
 * Stops 1Weather's third-party tracking.
 *
 * ### The pipelines in 13.2.0
 *
 * - **AppsFlyer** — install/open attribution and in-app events, started by the app's own
 *   `AppsFlyerSdk` wrapper from `BaseOneWeatherApp.initAppsFlyerSdkAsync()`. Upstream's
 *   hook.
 * - **Google consent (UMP)** — `GoogleMobileAdsConsentManager.gatherConsent` runs from
 *   `BaseHomeViewModel` on every home startup: the `requestConsentInfoUpdate` network call
 *   and Google's consent dialog. The dialog was the only consent surface visible in the
 *   stock flow.
 * - **Blend ad SDK** — `BlendAdSdkManager.init` (the suspend `F`) builds the SDK with the
 *   identity manager's user id; with consent never gathered, `canRequestAds()` stays
 *   false, so returning `Unit` from the init leaves the ad stack (Blend/InMobi/CloudX)
 *   uninitialised. Koah and Taboola skip themselves for premium users and need no hooks.
 * - **Firebase Analytics / Crashlytics** — every app event goes through the
 *   `FirebaseAnalytics` SDK (`FireBaseEventCollection`'s `EVENT_APP_OPEN`/screen views,
 *   `AppEventDiary` and the owlabs `FirebaseTracker` funnel), so no-oping the SDK's
 *   `logEvent`, `setUserProperty` and `setUserId` covers them all; `CrashlyticsManager`'s
 *   four entry points resolve the SDK lazily, so no-oping them silences crash reporting
 *   and keeps it from initialising.
 * - **MoEngage** — the `MoEngageTracker` funnel sink for events and user attributes, plus
 *   MoEngage's own `MoEAnalyticsHelper.trackEvent` funnel that the SDK's internal
 *   lifecycle handlers also use. Push notifications go through MoEngage's push helpers
 *   and are untouched.
 * - **DataStore (Swish)** — the app's own analytics backend, fed by `DataStoreTracker`;
 *   its `AnalyticsSDK` build step is skipped, which also stops the Swish SDK's own
 *   INSTALL beacon (device model, app-set id) to `events.swishapps.ai`.
 * - **Google UMP consent** — `gatherConsent` (the `requestConsentInfoUpdate` network call
 *   and the consent dialog) never runs, so `canRequestAds()` stays false and the ad
 *   SDKs stay uninitialised.
 *
 * ### Deliberately left running
 *
 * - **InMobi SingleHandshake** — the app's own compliance/consent flow. It launches a
 *   transparent `SingleConsentActivity` that performs its handshake and finishes without
 *   ever showing UI when the region needs none. Killing the handshake instead makes the
 *   app fall back to a fake-EEA "Your Privacy Matters" dialog (verified on-device), so
 *   its two compliance calls stay; they are the consent mechanism, not event telemetry.
 *
 * ### Deliberately left alone
 *
 * - **Location and weather services** — the InMobi weather SDK is the app's data
 *   provider, not a tracking pipeline.
 * - **Push notifications** (FCM + MoEngage push helpers) and Firebase Installations,
 *   which back them.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops AppsFlyer attribution, Google Analytics for Firebase, Crashlytics, " +
        "MoEngage and the app's own DataStore/Swish analytics pipeline, skips Google's " +
        "consent flow and dialog, and removes the advertising-ID and install-attribution " +
        "permissions. Weather and push notifications keep working.",
    default = true,
) {
    compatibleWith(ONE_WEATHER)

    dependsOn(trackingManifestPatch, spoofCertificateHeaderPatch)

    execute {
        AppsFlyerStartFingerprint.method.returnEarlyVoid()

        ConsentGatherFingerprint.method.returnEarlyVoid()

        // A suspend function: return the completed result directly (boxed Unit).
        BlendInitFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """,
        )

        FirebaseLogEventFingerprint.method.returnEarlyVoid()
        FirebaseSetUserPropertyFingerprint.method.returnEarlyVoid()
        FirebaseSetUserIdFingerprint.method.returnEarlyVoid()

        MoEngageEventFingerprint.method.returnEarlyVoid()
        MoEngageUserAttributeFingerprint.method.returnEarlyVoid()
        MoEngageUserAttributesMapFingerprint.method.returnEarlyVoid()
        MoEngageSdkTrackEventFingerprint.method.returnEarlyVoid()

        DataStoreEventFingerprint.method.returnEarlyVoid()
        DataStoreUserAttributeFingerprint.method.returnEarlyVoid()
        DataStoreUserAttributesMapFingerprint.method.returnEarlyVoid()
        DataStoreHashMapFingerprint.method.returnEarlyVoid()
        DataStoreInitFingerprint.method.returnEarly(true)

        CrashlyticsLogFingerprint.method.returnEarlyVoid()
        CrashlyticsExceptionFingerprint.method.returnEarlyVoid()
        CrashlyticsKeyFingerprint.method.returnEarlyVoid()
        CrashlyticsUserIdFingerprint.method.returnEarlyVoid()
    }
}
