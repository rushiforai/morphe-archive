package dev.hyzor.patches.duolingo.misc.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.duolingo.shared.Constants.DUOLINGO
import dev.hyzor.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

/**
 * Firebase Analytics collection flags. `firebase_analytics_collection_deactivated` uses
 * inverted semantics (true = off) and is the hard off switch: Duolingo's UMP consent flow
 * (`dm70`) sets Firebase consent to GRANTED for consenting users, which would re-enable
 * measurement on its own — the deactivation flag cannot be undone at runtime.
 *
 * 6.107.4 ships `firebase_analytics_collection_enabled = false`; the rest are added. Duolingo
 * ships no Crashlytics, Performance or Remote Config.
 */
private val FORCE_OFF_KEYS = listOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
)

/**
 * Permissions that exist only for advertising-ID access or install attribution.
 *
 * `AD_ID` feeds Google Analytics, the ad SDKs (AdMob, Facebook Audience Network,
 * IronSource/LevelPlay, Vungle, Pangle, Moloco, Unity) and Adjust; the ads-services trio is
 * Android 13+'s own advertising API and the Finsky binding is the Play install referrer.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Content providers that initialise a tracking or ad SDK before the app's own code runs:
 * Adjust's auto-init (attribution), Google Mobile Ads, Facebook Audience Network and the
 * IronSource/LevelPlay + Vungle mediation providers.
 *
 * `com.facebook.FacebookContentProvider` is kept: it belongs to the Facebook login SDK, not
 * the ad SDK. Picasso, FileProvider and the Zendesk startup providers are app features.
 */
private val PROVIDERS_TO_DISABLE = listOf(
    "com.adjust.sdk.SystemLifecycleContentProvider",
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.ironsource.lifecycle.IronsourceLifecycleProvider",
    "com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider",
    "com.vungle.ads.VungleProvider",
)

/**
 * Services that only upload or keep alive the SDKs switched off above: Google Analytics'
 * measurement services and Google Mobile Ads' background service. Firebase Messaging (push)
 * and the Firebase component discovery stay.
 */
private val SERVICES_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.ads.AdService",
)

/**
 * Google Analytics' measurement receiver. The Facebook token receivers belong to the login
 * SDK and Firebase's instance-id receiver belongs to push, so both stay.
 */
private val RECEIVERS_TO_DISABLE = listOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

/**
 * The manifest half of [disableTrackingPatch]: pins Firebase Analytics collection off (with
 * the cannot-be-re-enabled deactivation flag), removes the advertising-ID and
 * install-referrer permissions, and disables the Adjust / ad-SDK auto-init providers plus the
 * analytics upload services and the measurement receiver.
 *
 * Facebook's app-events and advertiser-ID flags are already false in the stock manifest and
 * are left as shipped. Firebase Installations and Messaging stay enabled so push
 * notifications keep working.
 */
internal val trackingManifestPatch = patch(
    description = "Pins Firebase Analytics collection off, removes the advertising-ID and " +
        "install-referrer permissions, and disables the Adjust and ad-SDK auto-init " +
        "providers plus the analytics upload services.",
) {
    compatibleWith(DUOLINGO)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Duolingo: AndroidManifest.xml has no <application> element.",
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
                    "Duolingo: none of the advertising-ID or install-referrer permissions " +
                        "were found in AndroidManifest.xml. Re-resolve this patch against " +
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

            val disabledProviders = disable("provider", PROVIDERS_TO_DISABLE)
            if (disabledProviders == 0) {
                throw PatchException(
                    "Duolingo: none of the Adjust / ad-SDK auto-init providers were found " +
                        "in AndroidManifest.xml. Re-resolve PROVIDERS_TO_DISABLE against the " +
                        "current APK.",
                )
            }

            val disabledServices = disable("service", SERVICES_TO_DISABLE)
            val measurementServices = disable(
                "service",
                listOf(
                    "com.google.android.gms.measurement.AppMeasurementService",
                    "com.google.android.gms.measurement.AppMeasurementJobService",
                ),
            )
            if (measurementServices == 0) {
                throw PatchException(
                    "Duolingo: the Google Analytics measurement services were not found in " +
                        "AndroidManifest.xml. Re-resolve SERVICES_TO_DISABLE against the " +
                        "current APK.",
                )
            }

            disable("receiver", RECEIVERS_TO_DISABLE)
        }
    }
}

/**
 * Stops the third-party tracking in Duolingo 6.107.4: Sentry (crash reporting, performance
 * tracing and session replay to sentry.io), Adjust (install/attribution), Google Analytics
 * for Firebase, and the ad SDKs' advertising-ID collection (AdMob, Facebook Audience
 * Network, IronSource/LevelPlay, Vungle, Pangle, Moloco, Unity).
 *
 * ### What 6.107.4 actually ships
 *
 * - **Sentry** (`io.sentry.android.core`) — the app's only third-party crash reporter. The
 *   app also uses it for performance spans (`SpanTracerInitState`, `getExtendedAppStartSpan`)
 *   and screen session replay (`com.duolingo.data.sentry.replay`), all feeding
 *   `o4506106988134400.ingest.us.sentry.io`. Pure telemetry.
 * - **Adjust** (`com.adjust.sdk`) — install attribution with the app's own invite/tracker
 *   listeners (`u10` bootstraps it with the app token and `com.duolingo.core.adjust.a`). The
 *   only Adjust call sites are ad-revenue reporting and attribution reads — no app feature
 *   reads Adjust state.
 * - **Google Analytics for Firebase** — the stock manifest already pins
 *   `firebase_analytics_collection_enabled = false`, but the UMP consent flow sets Firebase
 *   consent to GRANTED for consenting users; the added deactivation meta-data makes the off
 *   state permanent. Firebase Installations and Messaging stay (push notifications).
 * - **Facebook SDK** — login and the Audience Network ad SDK in one artifact. The stock
 *   manifest already ships `AutoLogAppEventsEnabled = false` and
 *   `AdvertiserIDCollectionEnabled = false`; the login side is untouched and only the
 *   Audience Network auto-init provider is disabled.
 * - **Ad SDKs** — AdMob plus the IronSource/LevelPlay, Vungle, Pangle, Moloco and Unity
 *   mediation adapters and IAB/UID2 consent plumbing. With the AD_ID permission removed and
 *   their auto-init providers disabled, none of them can read the advertising ID; ads
 *   themselves come from the server-driven ads module, which Super users never reach.
 *
 * ### Hooks
 *
 * 1. `SentryAndroid.init` returns before `Sentry.init` — no DSN, no transports, no replay
 *    capture; every app-side `Sentry.*` call resolves to the SDK's disabled no-op scopes.
 * 2. `AdjustInstance.initSdk` returns before the activity handler is created — no attribution
 *    or ad-revenue traffic; the manifest provider disable removes the auto-start path too.
 * 3. Manifest flags and component disables cover Google Analytics, the measurement
 *    upload services/receiver, and the ad-SDK auto-init providers; the AD_ID, ads-services
 *    and install-referrer permissions are removed.
 *
 * ### What is deliberately left alone
 *
 * - **Duolingo's own event stream** (`lg1`/`b4b0`-keyed events to the Duolingo backend) —
 *   it drives app functionality (goal tracking, streaks, quests) and is first-party, not a
 *   third-party tracker.
 * - **Firebase Installations / Messaging** — push notifications depend on them.
 * - **Facebook login** — the Facebook SDK core stays.
 * - **Zendesk** — the support/help-center SDK is a feature.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops third-party tracking at the source: Sentry crash reporting, " +
        "performance tracing and session replay, Adjust install attribution, Google " +
        "Analytics for Firebase, and the ad SDKs' advertising-ID collection. Removes the " +
        "advertising-ID and install-referrer permissions. Push notifications and sign-in " +
        "keep working.",
    default = true,
) {
    compatibleWith(DUOLINGO)

    dependsOn(trackingManifestPatch, disableLoginIntegrityPatch)

    execute {
        SentryAndroidInitFingerprint.method.returnEarlyVoid()
        AdjustInitSdkFingerprint.method.returnEarlyVoid()
    }
}
