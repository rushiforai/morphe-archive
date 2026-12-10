package app.jc3901.patches.expedia.privacy

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.PRIVACY_SDK
import app.jc3901.patches.expedia.shared.SETTINGS
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.jc3901.patches.expedia.shared.denyConsent
import app.jc3901.patches.expedia.shared.methodOf
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Permissions that only serve advertising: the advertising ID and Android's ad services. */
private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    // The same, once GmsCore support has moved it to MicroG-RE.
    "app.revanced.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/** Google's data transport (Firelog) backend that uploads to firebaselogging-pa.googleapis.com. */
private const val CCT_BACKEND = "backend:com.google.android.datatransport.cct.CctBackendFactory"

private const val KEY = "block_tracking"

private val blockTrackingResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val permission = permissions.item(i) as Element
                if (permission.getAttribute("android:name") in AD_PERMISSIONS) {
                    permission.parentNode.removeChild(permission)
                }
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            val metaData = application.getElementsByTagName("meta-data")
            fun setMetaData(name: String, value: String) {
                val existing = (0 until metaData.length).map { metaData.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:name") == name }
                val element = existing ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                element.setAttribute("android:value", value)
            }
            // Firebase and Google Analytics, switched off for good so consent code can't turn
            // them back on.
            setMetaData("firebase_analytics_collection_deactivated", "true")
            setMetaData("firebase_analytics_collection_enabled", "false")
            setMetaData("google_analytics_adid_collection_enabled", "false")
            // Crashlytics crash reports, Firebase Sessions and Firebase Performance Monitoring.
            setMetaData("firebase_crashlytics_collection_enabled", "false")
            setMetaData("firebase_sessions_enabled", "false")
            setMetaData("firebase_performance_collection_deactivated", "true")
            // Facebook SDK: no automatic app events, no advertising ID. Facebook sign-in still works.
            setMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            setMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")

            // Google's data transport sends Crashlytics, Sessions, Performance and FCM delivery
            // logs through its "cct" backend. Without the backend, whatever is queued is dropped.
            val allMetaData = document.getElementsByTagName("meta-data")
            for (i in allMetaData.length - 1 downTo 0) {
                val element = allMetaData.item(i) as Element
                if (element.getAttribute("android:name") == CCT_BACKEND) {
                    element.parentNode.removeChild(element)
                }
            }
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Stops analytics and marketing trackers: AppsFlyer, Quantum Metric session recording, Datadog, " +
            "Firebase and Google Analytics, Crashlytics, Firebase Performance, Facebook app events and Google Engage. " +
            "Answers Expedia's \"performance\" and \"social media\" cookie questions with no, and removes the " +
            "advertising ID permissions. Sign-in, payment and anti-fraud checks are left alone. Can be switched off " +
            "in Patch settings (the Firebase switches and permissions stay as patched).",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(blockTrackingResourcePatch, patchSettingsPatch)

    execute {
        addSetting(KEY)

        // Expedia asks OneTrust before starting trackers (Quantum Metric and Firebase Analytics
        // check "performance"). Always answer no for "performance" and "social media".
        // "Targeting" (marketing) stays as you chose, because Expedia ties its push notifications
        // to it; the "Decline marketing consent" patch answers that one with no as well.
        denyConsent(KEY, listOf("PERFORMANCE", "SOCIAL_MEDIA"))

        // Ads personalisation (Google ad ID, ad services): never allowed.
        methodOf(PRIVACY_SDK, "isAdvertisingAllowed").returnEarlyIfOn(KEY)

        // AppsFlyer (install attribution and marketing events, with your device ID as customer
        // ID): never set up or started. Deep links from AppsFlyer campaign links stop working.
        methodOf("Lcom/expedia/analytics/appsflyer/AppsFlyerInitializer;", "initialize").returnEarlyIfOn(KEY)
        methodOf("Lcom/expedia/analytics/appsflyer/AppsFlyerInitializer;", "startSDK").returnEarlyIfOn(KEY)

        // Quantum Metric records your sessions (taps, scrolls, screens) for replay. Never start it,
        // whatever consent says.
        methodOf("Lcom/expedia/bookings/appstartup/QuantumInitializer;", "startQuantum").returnEarlyIfOn(KEY)

        // Datadog RUM and tracing (every screen, tap and network call, tagged with your device ID).
        // Without its SDK set up, Datadog's calls do nothing.
        methodOf("Lcom/expedia/bookings/metrics/DatadogInitializer;", "initSdk").returnEarlyIfOn(KEY)
        methodOf("Lcom/expedia/bookings/metrics/DatadogInitializer;", "enableRum").returnEarlyIfOn(KEY)
        methodOf("Lcom/expedia/bookings/metrics/DatadogInitializer;", "enableTracing").returnEarlyIfOn(KEY)

        // Facebook SDK: it is still set up (for Facebook sign-in) but always as "not consented":
        // no automatic events, no advertiser ID, no deferred app links.
        methodOf("Lcom/expedia/bookings/account/FacebookInitializer;", "applyConsent", listOf("Z"))
            .addInstructions(
                0,
                """
                    invoke-static { p1 }, $SETTINGS->facebookConsent(Z)Z
                    move-result p1
                """
            )

        // Google Engage publishes your recent searches and trips to Google (Play Store and home
        // screen "continue" cards). Don't publish anything.
        methodOf("Lcom/expedia/bookings/engagement/google/GoogleEngagePublishManager;", "initialize").returnEarlyIfOn(KEY)
    }
}
