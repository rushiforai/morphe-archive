package app.artur9010.patches.glovo.telemetry

import app.artur9010.patches.shared.Constants.COMPATIBILITY_GLOVO
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import org.w3c.dom.Node

/**
 * Collection flags for the trackers Glovo bundles. These are read by the SDKs themselves, so they
 * also cover code paths that are not reached through the app's own wrappers.
 */
private val MANIFEST_FLAGS = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_data_collection_default_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/** Auto-initialising analytics provider; removing it prevents Datadog RUM from starting. */
private const val DATADOG_RUM_PROVIDER = "com.datadog.android.rum.DdRumContentProvider"

/** Adjust tracks installs, sessions, events and attribution. */
private const val ADJUST = "Lcom/adjust/sdk/Adjust;"
private val ADJUST_METHODS = setOf(
    "initSdk",
    "trackEvent",
    "trackAdRevenue",
    "trackThirdPartySharing",
    "trackMeasurementConsent",
    "trackPlayStoreSubscription",
    "setReferrer",
    "setPushToken",
    "setExternalDeviceIdInDelay",
    "addGlobalCallbackParameter",
    "addGlobalPartnerParameter",
    "removeGlobalCallbackParameter",
    "removeGlobalPartnerParameter",
    "removeGlobalCallbackParameters",
    "removeGlobalPartnerParameters",
    "onPause",
    "onResume",
)

/** Delivery Hero's own analytics pipeline. */
private const val PERSEUS = "Lcom/deliveryhero/perseus/Perseus;"
private val PERSEUS_METHODS = setOf("execute", "updateSessionLastUsedDate")

/** Firebase Analytics event sink. */
private const val APP_MEASUREMENT = "Lcom/google/android/gms/measurement/AppMeasurement;"
private const val LOG_EVENT_INTERNAL = "logEventInternal"

/** Firebase's collection toggle, in case the app re-enables what the manifest disables. */
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Performance and Sessions, Google " +
        "Analytics events, Adjust attribution/events, Perseus analytics and Datadog RUM. Push " +
        "notifications and Firebase Messaging keep working. No residential-proxy SDK is present " +
        "in this app version.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GLOVO)

    execute {
        disableManifestCollection()
        stubMethods(ADJUST, ADJUST_METHODS)
        stubMethods(PERSEUS, PERSEUS_METHODS)
        stubMethods(APP_MEASUREMENT, setOf(LOG_EVENT_INTERNAL))

        // These two are R8-renamed. Keep the app's own calls from turning collection back on.
        stubMethods(FIREBASE_ANALYTICS, setOf("b"))
        stubMethods(CRASHLYTICS, setOf("a"))
    }
}

private fun disableManifestCollection() {
    document("AndroidManifest.xml").use { manifest ->
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("AndroidManifest.xml has no <application>")

        val metaData = application.getElementsByTagName("meta-data")
        val entries = (0 until metaData.length).map { metaData.item(it) as Element }
        MANIFEST_FLAGS.forEach { (name, value) ->
            val entry = entries.firstOrNull { it.getAttribute("android:name") == name }
                ?: manifest.createElement("meta-data").also { created ->
                    created.setAttribute("android:name", name)
                    application.appendChild(created)
                }
            entry.setAttribute("android:value", value)
        }

        // Remove the Datadog RUM initialiser provider.
        val providers = application.getElementsByTagName("provider")
        (0 until providers.length)
            .map { providers.item(it) as Element }
            .firstOrNull { it.getAttribute("android:name") == DATADOG_RUM_PROVIDER }
            ?.let { provider ->
                (provider.parentNode as? Node)?.removeChild(provider)
            }
    }
}

/**
 * Stubs the named void-returning methods of a class when it is present. Third-party SDKs come and
 * go between app releases, so a missing class or method is not an error.
 */
private fun stubMethods(classType: String, methodNames: Set<String>) {
    val classDef = mutableClassDefByOrNull(classType) ?: return
    classDef.methods
        .filter { it.name in methodNames && it.returnType == "V" }
        .forEach { method ->
            method.addInstructions(0, "    return-void")
        }
}
