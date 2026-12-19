package app.template.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.ALL_BLOCKING_COMPATIBILITY
import org.w3c.dom.Element
import java.util.logging.Logger

private val logger = Logger.getLogger("BlockAnalytics")

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Third-party SDK entry points that only report to the vendor, and the void methods on them that
 * are safe to turn into no-ops. Matched by class (or direct subclass, because AppsFlyer's public
 * class is abstract), so the patch is not tied to one app version. A class an app does not ship is
 * simply skipped. Nothing here returns a value the app could be waiting on.
 */
private val SDK_ENTRY_POINTS: Map<String, Set<String>> = mapOf(
    "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf(
        "logEvent", "setUserId", "setUserProperty", "setCurrentScreen", "setDefaultEventParameters",
        "setSessionTimeoutDuration", "setConsent",
    ),
    "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" to setOf(
        "log", "recordException", "setCustomKey", "setCustomKeys", "setUserId", "sendUnsentReports",
    ),
    "Lcom/appsflyer/AppsFlyerLib;" to setOf(
        "logEvent", "start", "logSession", "trackEvent", "setCustomerUserId", "setAdditionalData",
        "sendPushNotificationData", "updateServerUninstallToken", "trackLocation",
    ),
    "Lcom/facebook/appevents/AppEventsLogger;" to setOf(
        "logEvent", "logPurchase", "logProductItem", "logPushNotificationOpen", "logSdkEvent",
        "flush", "activateApp", "setUserID", "updateUserProperties", "setUserData",
    ),
    "Lcom/amazon/aps/shared/APSAnalytics;" to setOf(
        "init", "logEvent", "processCriticalEvent", "processEvent",
    ),
    "Lcom/amazon/aps/shared/util/APSNetworkManager;" to setOf(
        "uploadEvent", "uploadFatalEvent",
    ),
    "Lcom/amazon/device/ads/AmazonOOAdRegistration;" to setOf(
        "registerApp", "identifyAmazonUserUsingMAP", "identifyAmazonUserUsingSessionId",
    ),
    "Lcom/amazon/client/metrics/nexus/EventUploadService;" to setOf(
        "onHandleIntent",
    ),
    "Lcom/amazon/mShop/metrics/api/MShopEventLogger;" to setOf(
        "log",
    ),
)

/**
 * Switches the SDKs read at start-up to off through their documented manifest flags. These stop
 * collection before any code of the app runs, which the method stubs alone cannot do.
 */
private val MANIFEST_FLAGS: Map<String, String> = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_deferred_deep_link_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/**
 * Permissions that only exist to feed advertising and attribution. Without them the advertising
 * ID reads as all zeros, so nothing can be tied back to the device.
 */
private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Components that exist only to display ads or to upload measurement data. A component the app
 * does not declare is skipped. Providers are removed (so nothing starts at launch); activities,
 * services and receivers are disabled rather than removed so a stray reference cannot crash the app.
 */
private val AD_PROVIDERS = setOf("com.google.android.gms.ads.MobileAdsInitProvider")
private val TELEMETRY_COMPONENT_PREFIXES = listOf(
    "com.google.android.gms.measurement.",
    "com.google.android.gms.analytics.",
    "com.google.android.gms.ads.AdService",
    "com.google.android.gms.ads.AdActivity",
    "com.google.android.gms.ads.OutOfContextTestingActivity",
    "com.google.android.gms.ads.NotificationHandlerActivity",
    "com.appsflyer.SingleInstallBroadcastReceiver",
    "com.appsflyer.MultipleInstallBroadcastReceiver",
    "com.amazon.client.metrics.nexus.",
    "com.flipkart.android.campaignmanager.ReferrerReceiver",
    "com.myntra.android.analytics.MYNInstallReceiver",
)

private fun Element.androidAttr(name: String): String =
    getAttributeNS(ANDROID_NS, name).ifEmpty { getAttribute("android:$name") }

private fun Element.setAndroidAttr(name: String, value: String) {
    if (hasAttribute("android:$name") || !hasAttributeNS(ANDROID_NS, name)) {
        setAttribute("android:$name", value)
    } else {
        setAttributeNS(ANDROID_NS, "android:$name", value)
    }
}

private fun Element.removeAndroidAttr(name: String) {
    removeAttribute("android:$name")
    removeAttributeNS(ANDROID_NS, name)
}

@Suppress("unused")
val blockAnalyticsPatch = patch(
    name = "Block analytics and tracking",
    description = "Removes ad-ID, AdServices and install-referrer permissions, disables AdMob " +
        "start-up and measurement components, and turns Firebase Analytics, Crashlytics, " +
        "Performance, AppsFlyer, Facebook App Events, and Amazon APS/Nexus metrics into no-ops. " +
        "Shopping, login, payments, push notifications and the stores' own sponsored listings " +
        "are not touched.",
    default = false,
) {
    compatibleWith(*ALL_BLOCKING_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val permissions = doc.getElementsByTagName(tag)
                for (i in permissions.length - 1 downTo 0) {
                    val element = permissions.item(i) as? Element ?: continue
                    if (element.androidAttr("name") in AD_PERMISSIONS) element.parentNode.removeChild(element)
                }
            }

            val application = doc.getElementsByTagName("application").item(0) as Element

            val providers = doc.getElementsByTagName("provider")
            for (i in providers.length - 1 downTo 0) {
                val element = providers.item(i) as? Element ?: continue
                if (element.androidAttr("name") in AD_PROVIDERS) element.parentNode.removeChild(element)
            }
            for (tag in listOf("service", "receiver", "activity")) {
                val components = doc.getElementsByTagName(tag)
                for (i in 0 until components.length) {
                    val element = components.item(i) as? Element ?: continue
                    val name = element.androidAttr("name")
                    if (TELEMETRY_COMPONENT_PREFIXES.any { name.startsWith(it) }) {
                        element.setAndroidAttr("enabled", "false")
                    }
                }
            }
            val children = application.childNodes
            val existing = (0 until children.length)
                .mapNotNull { children.item(it) as? Element }
                .filter { it.tagName == "meta-data" }
                .associateBy { it.androidAttr("name") }

            for ((name, value) in MANIFEST_FLAGS) {
                val element = existing[name] ?: doc.createElement("meta-data").also {
                    it.setAndroidAttr("name", name)
                    application.appendChild(it)
                }
                // A flag the app sets from a resource is replaced by the literal value.
                element.removeAndroidAttr("resource")
                element.setAndroidAttr("value", value)
            }
        }

        var stubbed = 0
        classDefForEach { classDef ->
            val names = SDK_ENTRY_POINTS[classDef.type] ?: SDK_ENTRY_POINTS[classDef.superclass] ?: return@classDefForEach
            val targets = classDef.methods.filter {
                it.name in names && it.returnType == "V" && it.implementation != null
            }
            if (targets.isEmpty()) return@classDefForEach

            val mutable = mutableClassDefBy(classDef)
            for (target in targets) {
                val signature = target.parameterTypes.map { it.toString() }
                mutable.methods.first {
                    it.name == target.name && it.returnType == "V" &&
                        it.parameterTypes.map { type -> type.toString() } == signature
                }.addInstructions(0, "return-void")
                stubbed++
            }
        }
        logger.info("Block analytics and tracking: stubbed $stubbed SDK methods")
    }
}
