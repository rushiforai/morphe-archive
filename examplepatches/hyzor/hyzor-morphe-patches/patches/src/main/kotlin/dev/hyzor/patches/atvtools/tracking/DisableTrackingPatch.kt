/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the permission-removal list and the
 * "disable the initialising components" approach are adapted from the Sleep as Android, SnoreLab,
 * Trakt, nzb360, FolderSync and Sparkle TV "Disable tracking" patches in this repository, whose
 * manifest helpers come from BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches
 * (both GPLv3).
 */

package dev.hyzor.patches.atvtools.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.atvtools.shared.Constants.ATVTOOLS
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase and Google Analytics initialisation flags. Keys ending in `_deactivated` use
 * inverted semantics (true = off); the rest are direct (false = off).
 *
 * Build 66 ships none of these keys, so `FirebaseInitProvider` initialises Analytics,
 * Crashlytics and Sessions with their defaults, where Analytics collects `first_open`,
 * `session_start`, screen views and the advertising ID automatically. The flags below switch
 * that collection off at the SDK gates:
 *
 * - `firebase_data_collection_default_enabled` is read by `FirebaseApp` (`I6.c` case 0);
 * - `firebase_analytics_collection_enabled` / `firebase_analytics_collection_deactivated` are
 *   read by AppMeasurement `C4472g`/`C4482j0.g()`;
 * - `firebase_crashlytics_collection_enabled` is read by the Crashlytics registrar;
 * - `firebase_sessions_enabled` is read by the Sessions SDK (`p223x7.a.a()`).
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
 * Permissions that exist only for advertising-ID access or Play install attribution. All five
 * are declared in build 66, so a build without them has to be re-checked rather than silently
 * skipped. `INTERNET`, local-network access and the app's own feature permissions are untouched.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Google Analytics, Firebase Sessions and DataTransport upload components. They start
 * themselves through the manifest, so disabling them is what stops automatic reporting and
 * queued uploads even before the app code runs. They are disabled rather than removed so the
 * manifest stays valid.
 */
private val ANALYTICS_SERVICES = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
)

private val ANALYTICS_RECEIVERS = listOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

/**
 * The manifest half of [disableTrackingPatch]: pins the Firebase/Google Analytics flags off,
 * removes the advertising-ID and install-attribution permissions, disables the measurement /
 * Sessions / DataTransport upload components, and disables the AdMob init provider.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics, Crashlytics and Sessions collection off, removes " +
        "the advertising-ID and install-attribution permissions, and disables the measurement, " +
        "Sessions, DataTransport and AdMob initialising components.",
) {
    compatibleWith(ATVTOOLS)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "atvTools: AndroidManifest.xml has no <application> element.",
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
                    "atvTools: none of the advertising-ID or install-attribution permissions " +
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

            val analyticsServices = disable("service", ANALYTICS_SERVICES)
            if (analyticsServices == 0) {
                throw PatchException(
                    "atvTools: the Google Analytics / Firebase Sessions services were not found " +
                        "in AndroidManifest.xml. Re-resolve ANALYTICS_SERVICES against the " +
                        "current APK.",
                )
            }
            disable("receiver", ANALYTICS_RECEIVERS)

            var disabledProviders = 0
            val providers = document.getElementsByTagName("provider")
            for (index in 0 until providers.length) {
                val element = providers.item(index) as? Element ?: continue
                if (element.getAttribute("android:name") ==
                    "com.google.android.gms.ads.MobileAdsInitProvider"
                ) {
                    element.setAttribute("android:enabled", "false")
                    disabledProviders++
                }
            }
            if (disabledProviders == 0) {
                throw PatchException(
                    "atvTools: MobileAdsInitProvider was not found in AndroidManifest.xml. " +
                        "Re-resolve this patch against the current APK.",
                )
            }
        }
    }
}

/**
 * Stops atvTools's advertising and telemetry stack in build 66.
 *
 * ### What is bundled
 *
 * - **Firebase Analytics / Crashlytics / Sessions / Installations / DataTransport** — all
 *   auto-initialised by `FirebaseInitProvider` and `ComponentDiscoveryService`. The app never
 *   calls `FirebaseAnalytics.logEvent` itself; Analytics' own `first_open`, `session_start`,
 *   screen views and advertising-ID reporting are the collection source. Crashlytics is called
 *   from the UMP error path and the native-ad load failure path.
 * - **Google UMP consent** — the app's startup coroutine and the Settings "ad privacy
 *   options" row call `Y0.c(...)`, which fetches consent info from Google and may show the
 *   consent form. The request is made on every start, even before any ad runs.
 * - **AdMob** — `MobileAds` is initialised from the UMP-success path with adapter hash
 *   `6D3A016B65DB4EDF76645932523C39CB`; the app requests an app-open ad (`…/1991905103`) and a
 *   Compose native ad (`…/7002676903`). The app declares `AD_ID` and the three
 *   `ACCESS_ADSERVICES_*` permissions plus the Play install-referrer permission.
 *
 * ### What this patch changes
 *
 * 1. The manifest flags switch Firebase/Google Analytics collection off; the measurement,
 *    Sessions and DataTransport upload components and the AdMob init provider are disabled;
 *    the advertising-ID and install-referrer permissions are removed.
 * 2. `Y0.c` becomes a no-op, so neither startup nor the Settings row contacts UMP and no
 *    consent form appears.
 * 3. The `MobileAds` init coroutine returns `Unit` immediately, and the Crashlytics non-fatal
 *    reporter returns early.
 * 4. `MainActivity.n()` (app-open ad) returns early, and the Compose native-ad slot returns
 *    without drawing or launching its loader. The ad state stays uninitialised.
 *
 * ### Deliberately left alone
 *
 * - **`firebase_data_collection` provider** — `FirebaseInitProvider` stays enabled (as on
 *   nzb360): the SDKs initialise idle with their flags off, and removing the provider would
 *   make any remaining `FirebaseApp` lookup throw.
 * - **The app's local-network, debloat-list and TV remote features** — the HTTP calls to
 *   GitHub's debloat lists and to the local TV server on port 15020 are user-facing
 *   functionality, not telemetry.
 * - **Play Billing** — the purchase flow is not tracking; `Unlock Premium` handles entitlement.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics and Sessions, skips Google's UMP " +
        "consent flow and AdMob initialisation, hides the app-open and native ad slots, and " +
        "removes the advertising-ID and install-attribution permissions. Remote and device " +
        "tools keep working.",
    default = true,
) {
    compatibleWith(ATVTOOLS)

    dependsOn(trackingManifestPatch)

    execute {
        UmpConsentRequestFingerprint.method.returnEarlyVoid()

        MobileAdsInitFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
        )

        CrashlyticsReportFingerprint.method.returnEarlyVoid()

        AppOpenAdFingerprint.method.returnEarlyVoid()
        NativeAdSlotFingerprint.method.returnEarlyVoid()
    }
}
