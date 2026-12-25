/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags and the "disable the initialising components"
 * approach are adapted from the FolderSync, NYT Games and Trakt "Disable tracking" patches in
 * this repository, whose manifest helpers come from BholeyKaBhakt/android-patches-xtra and
 * springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.snorelab.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.snorelab.shared.Constants.SNORELAB
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * 2.34.0.8791 ships none of these keys, so all of them are added. The app calls
 * `FirebaseAnalytics.getInstance` and logs screen views and user properties through its own
 * facade (`b95`/`rm`), so the flags are what turn the measurement into no-ops.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_data_collection_default_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_performance_collection_enabled" to "false",
    "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or Play install attribution.
 *
 * `BILLING` and `INTERNET` are untouched: the premium purchase and the app's own sync keep
 * working. All five are declared in 2.34.0.8791 (the Google Mobile Ads SDK and AppsFlyer are
 * both bundled), so a build without them has to be re-checked rather than silently skipped.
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
 * advertising-ID and install-attribution permissions, and disables the Google Analytics upload
 * components.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics, Performance and Sessions collection " +
        "off, removes the advertising-ID and installer-attribution permissions, and disables " +
        "the Google Analytics upload services and receiver.",
) {
    compatibleWith(SNORELAB)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "SnoreLab: AndroidManifest.xml has no <application> element.",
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

            // The Facebook SDK is not bundled in 2.34.0.8791, but its opt-in meta-data is still
            // merged in from a dependency. It is inert without the SDK; turning the flags off
            // keeps a future build that re-adds the SDK from collecting by default.
            val facebookFlags = setOf(
                "com.facebook.sdk.AutoInitEnabled",
                "com.facebook.sdk.AutoLogAppEventsEnabled",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled",
            )
            for (index in 0 until declared.length) {
                val element = declared.item(index) as? Element ?: continue
                if (element.getAttribute("android:name") in facebookFlags) {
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
                    "SnoreLab: none of the advertising-ID or install-referrer permissions were " +
                        "found in AndroidManifest.xml. Re-resolve PERMISSIONS_TO_REMOVE against " +
                        "the current APK.",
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

            disable("service", ANALYTICS_SERVICES)
            val measurementServices = disable(
                "service",
                listOf(
                    "com.google.android.gms.measurement.AppMeasurementService",
                    "com.google.android.gms.measurement.AppMeasurementJobService",
                ),
            )
            if (measurementServices == 0) {
                throw PatchException(
                    "SnoreLab: the Google Analytics measurement services were not found in " +
                        "AndroidManifest.xml. Re-resolve ANALYTICS_SERVICES against the " +
                        "current APK.",
                )
            }
            disable("receiver", ANALYTICS_RECEIVERS)
        }
    }
}

/**
 * Stops SnoreLab's third-party tracking: AppsFlyer attribution and event logging, Google
 * Analytics for Firebase, Crashlytics, Firebase Performance and Sessions, and Customer.io's
 * analytics data pipeline.
 *
 * ### What 2.34.0.8791 ships
 *
 * - **AppsFlyer** — initialised in `GoogleSnoreLabApp.onCreate`; the SDK collects the install
 *   referrer, the advertising ID, activity/attribution data and every event the app's
 *   analytics facade (`nid`) forwards. `onelink.me` deep links ride on it too.
 * - **Firebase Analytics / Crashlytics / Performance / Sessions** — Google Analytics
 *   measurement services and receivers are declared in the manifest, and the app logs screen
 *   views and user properties through `b95`. There is no app-level
 *   `setAnalyticsCollectionEnabled`/`setCrashlyticsCollectionEnabled` call, so the manifest
 *   flags are the effective switch.
 * - **Customer.io** — the push and in-app-messaging provider, whose SDK also bundles the
 *   Segment-based DataPipelines analytics client. The app does not call `track`/`identify`
 *   itself, so the config toggles (lifecycle events, device attributes, automatic CIO
 *   destination) are the whole collection surface.
 * - **Google Mobile Ads / Facebook** — the ads SDK is bundled but only requests ads for free
 *   accounts (this patch set also unlocks premium), and the Facebook SDK is not bundled at all;
 *   the ad/install permissions are removed regardless.
 *
 * ### Hooks
 *
 * 1. `AppsFlyerLib.init` returns `this` before the SDK starts; `start()` and `start(listener)`
 *    never run a session, `logEvent` never records an event, and `getAppsFlyerUID` has no ID
 *    to hand out.
 * 2. The Customer.io DataPipelines config is constructed with
 *    `autoAddCustomerIODestination`, `trackApplicationLifecycleEvents` and
 *    `autoTrackDeviceAttributes` off, so the analytics client has nothing to send while the
 *    push and in-app modules keep their own config.
 * 3. The manifest flags and component disables cover Google Analytics, Crashlytics,
 *    Performance and Sessions, and the AD_ID / ads-services / install-referrer permissions are
 *    removed.
 *
 * ### What is deliberately left alone
 *
 * - **Firebase Messaging** stays enabled: SnoreLab's push notifications (its
 *   `SnoreLabFirebaseMessagingService` extends Customer.io's FCM service) depend on it, and
 *   the app registers the device token with its own backend.
 * - **Customer.io push / in-app messaging** stays enabled; only its analytics pipeline is
 *   muted.
 * - **AppsFlyer deep links** stop resolving, because the SDK that resolves the `onelink.me`
 *   links is no longer started. This is the one functional loss of the patch.
 * - **The app's own server-side analytics** is untouched: every event the backend records
 *   server-side is still recorded.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops AppsFlyer attribution and events, Google Analytics for Firebase, " +
        "Crashlytics, Firebase Performance and Sessions, and Customer.io's analytics pipeline. " +
        "Removes the advertising-ID and install-referrer permissions. Push notifications and " +
        "sign-in keep working.",
    default = true,
) {
    compatibleWith(SNORELAB)

    dependsOn(trackingManifestPatch, spoofCertificateHeaderPatch)

    execute {
        // `init` returns the SDK instance, so it cannot use returnEarlyVoid: return `this`
        // instead, leaving the instance uninitialised but still a valid receiver for the
        // configuration calls the Application makes afterwards.
        AppsFlyerInitFingerprint.method.addInstructions(0, "return-object p0")

        AppsFlyerStartFingerprint.method.returnEarlyVoid()
        AppsFlyerStartWithListenerFingerprint.method.returnEarlyVoid()
        AppsFlyerLogEventFingerprint.method.returnEarlyVoid()
        AppsFlyerLogEventListenerFingerprint.method.returnEarlyVoid()

        // With the SDK never initialised there is no AppsFlyer ID; the app reads it
        // (`eq2`) and forwards it, so return null instead of leaving a locally generated
        // identifier for the app to send.
        AppsFlyerUidFingerprint.method.returnEarlyNull()

        // The app's own consent toggle defaults to true in both constructors, so force it off
        // there. p15 of the 18-argument constructor is `permissionThirdPartyTracking`.
        UserDataTrackingPreferenceFingerprint.method.addInstructions(0, "const/16 p15, 0x0")

        // The masked synthetic constructor (`i` in p1) assigns `this.o = true` when its
        // `permissionThirdPartyTracking` bit is clear, so set bit 14 (0x4000) and the value
        // (p16) to false. `or-int/lit16` avoids needing a spare local register.
        UserDataTrackingPreferenceMaskedFingerprint.method.addInstructions(
            0,
            """
                or-int/lit16 p1, p1, 0x4000
                const/16 p16, 0x0
            """.trimIndent(),
        )

        // p0 is `this`; p6…p8 are autoAddCustomerIODestination,
        // trackApplicationLifecycleEvents and autoTrackDeviceAttributes. `const/16` is used
        // because the constructor's parameters can sit above v15.
        CustomerIoDataPipelinesConfigFingerprint.method.addInstructions(
            0,
            """
                const/16 p6, 0x0
                const/16 p7, 0x0
                const/16 p8, 0x0
            """.trimIndent(),
        )
    }
}
