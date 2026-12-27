package app.ckzorigins.patches.mono

import app.adebisi.patches.shared.collectSdkPrefixTypes
import app.adebisi.patches.shared.doomedSdkType
import app.adebisi.patches.shared.dropDoomedDelegateSurface
import app.adebisi.patches.shared.removeExactClasses
import app.adebisi.patches.shared.removeMethod
import app.adebisi.patches.shared.removeSdkPrefixes
import app.adebisi.patches.shared.removeWrapperInners
import app.adebisi.patches.shared.addStub
import app.adebisi.patches.shared.stubCodedMethods
import app.adebisi.patches.shared.requireNoRefsTo
import app.adebisi.patches.shared.rewriteConstructorToObject
import app.adebisi.patches.shared.rewriteWrapperDroppingDoomedProtos
import app.adebisi.patches.shared.stubAllMethodsExceptInit
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags

internal const val FLURRY_AGENT = "Lcom/flurry/android/FlurryAgent;"
internal const val CHARTBOOST = "Lcom/chartboost/sdk/Chartboost;"
internal const val FACEBOOK = "Lcom/facebook/android/Facebook;"
internal const val ASYNC_FACEBOOK = "Lcom/facebook/android/AsyncFacebookRunner;"
internal const val AD_LAYOUT = "Lcom/amazon/device/ads/AdLayout;"
internal const val AD_OPTS = "Lcom/amazon/device/ads/AdTargetingOptions;"
internal const val GA_INSTANCE = "Lcom/google/analytics/tracking/android/GoogleAnalytics;"
internal const val GA_TRACKER = "Lcom/google/analytics/tracking/android/Tracker;"
internal const val MOBILE_APP_TRACKER = "Lcom/mobileapptracker/MobileAppTracker;"
internal const val PH_PURCHASE = "Lcom/playhaven/src/publishersdk/content/PHPurchase;"
internal const val DISK_LRU_CACHE = "Lcom/jakewharton/DiskLruCache;"

/**
 * No KEEP shells. [rewriteTelemetryCallers] drops wrapper fields and doomed-proto
 * methods so the whole telemetry tree can go. [NOTIFICATION_RECEIVER] is deleted
 * after [A_NOTIFICATION_MANAGER] is stubbed. Helpers.GetProperty stays in bundleObb.
 */
internal val TELEMETRY_SDK_KEEP = emptySet<String>()

/**
 * Prefixes whose remaining bytecode no longer names them after [rewriteTelemetryCallers].
 * Counts are every stock class under the prefix.
 */
internal val TELEMETRY_SDK_REMOVE_PREFIXES = listOf(
    "Lcom/flurry/" to 940,
    "Lcom/tapjoy/" to 72,
    "Lcom/chartboost/" to 186,
    "Lcom/facebook/" to 17,
    "Lcom/amazon/device/ads/" to 126,
    "Lcom/kontagent/" to 66,
    "Lcom/mobileapptracker/" to 9,
    "Lcom/playhaven/" to 80,
    "Lcom/google/analytics/" to 81,
)

internal val NOTIFICATION_RECEIVER_INNERS = listOf(
    "Lcom/glu/plugins/NotificationReceiver\$1;",
    "Lcom/glu/plugins/NotificationReceiver\$2;",
    "Lcom/glu/plugins/NotificationReceiver\$3;",
    "Lcom/glu/plugins/NotificationReceiver\$3\$1;",
)

internal val TELEMETRY_SDK_PREFIXES = TELEMETRY_SDK_REMOVE_PREFIXES

internal val TELEMETRY_WRAPPERS = listOf(
    "Lcom/glu/plugins/FlurryGlu;",
    "Lcom/glu/plugins/TapjoyGlu;",
    "Lcom/glu/plugins/ChartBoostGlu;",
    "Lcom/glu/plugins/PlayHavenGlu;",
    "Lcom/glu/plugins/MobileAppTrackerGlu;",
    "Lcom/glu/plugins/FacebookGlu;",
    "Lcom/glu/plugins/GluGoogleAnalytics;",
    "Lcom/glu/plugins/KontagentGlu;",
    "Lcom/glu/plugins/AmazonGlu;",
)

internal val TELEMETRY_WRAPPER_STUB_COUNTS = mapOf(
    "Lcom/glu/plugins/FlurryGlu;" to 11,
    "Lcom/glu/plugins/TapjoyGlu;" to 38,
    "Lcom/glu/plugins/ChartBoostGlu;" to 5,
    "Lcom/glu/plugins/PlayHavenGlu;" to 6,
    "Lcom/glu/plugins/MobileAppTrackerGlu;" to 3,
    "Lcom/glu/plugins/FacebookGlu;" to 15,
    "Lcom/glu/plugins/GluGoogleAnalytics;" to 3,
    "Lcom/glu/plugins/KontagentGlu;" to 9,
    "Lcom/glu/plugins/AmazonGlu;" to 17,
)

internal val TELEMETRY_WRAPPER_REMOVED_COUNTS = mapOf(
    "Lcom/glu/plugins/FlurryGlu;" to 0,
    "Lcom/glu/plugins/TapjoyGlu;" to 0,
    "Lcom/glu/plugins/ChartBoostGlu;" to 2,
    "Lcom/glu/plugins/PlayHavenGlu;" to 1,
    "Lcom/glu/plugins/MobileAppTrackerGlu;" to 2,
    "Lcom/glu/plugins/FacebookGlu;" to 1,
    "Lcom/glu/plugins/GluGoogleAnalytics;" to 0,
    "Lcom/glu/plugins/KontagentGlu;" to 0,
    "Lcom/glu/plugins/AmazonGlu;" to 4,
)

internal const val A_NOTIFICATION_MANAGER = "Lcom/glu/plugins/ANotificationManager;"
internal const val NOTIFICATION_MANAGER_STUBBED_METHODS = 12

internal val TELEMETRY_WRAPPER_INNER_COUNTS = mapOf(
    "Lcom/glu/plugins/AmazonGlu;" to 3,
    "Lcom/glu/plugins/ChartBoostGlu;" to 1,
    "Lcom/glu/plugins/FacebookGlu;" to 8,
    "Lcom/glu/plugins/MobileAppTrackerGlu;" to 1,
    "Lcom/glu/plugins/PlayHavenGlu;" to 4,
    "Lcom/glu/plugins/TapjoyGlu;" to 9,
)

internal const val BRAND_BOOST_GLU = "Lcom/glu/plugins/BrandBoostGlu;"
internal const val AMAZON_GAME_CIRCLE = "Lcom/glu/plugins/AmazonGameCircleGlu;"
internal const val AMAZON_IAP = "Lcom/glu/plugins/amazon/AmazonIAP;"
internal const val AMAZON_IAP_OBSERVER = "Lcom/glu/plugins/amazon/AmazonIAP\$AmazonPurchaseObserver;"
internal const val AMAZON_IAP_SWITCH = "Lcom/glu/plugins/amazon/AmazonIAP\$1;"
internal const val LICENSE_CHECKER = "Lcom/google/android/vending/licensing/LicenseChecker;"

/**
 * Dead store/ad/support trees that remaining bytecode no longer names after
 * [rewriteStoreCallers]. Counts are stock classes under each prefix. Wrappers stay:
 * C# still constructs [BRAND_BOOST_GLU], [AMAZON_GAME_CIRCLE], and [AMAZON_IAP].
 */
internal val STORE_SDK_REMOVE_PREFIXES = listOf(
    "Lcom/jakewharton/" to 6,
    "Landroid/support/v4/" to 309,
    "Lcom/google/android/vending/licensing/" to 25,
    "Lcom/wildtangent/brandboost/" to 87,
    "Lcom/amazon/ags/" to 195,
    "Lcom/amazon/inapp/" to 85,
    "Lcom/google/gson/" to 148,
)

internal val STORE_WRAPPER_INNER_COUNTS = mapOf(
    BRAND_BOOST_GLU to 2,
    AMAZON_GAME_CIRCLE to 16,
)

internal const val BRAND_BOOST_STUBBED_METHODS = 7
internal const val BRAND_BOOST_REMOVED_METHODS = 2
internal const val GAME_CIRCLE_STUBBED_METHODS = 19
internal const val GAME_CIRCLE_REMOVED_METHODS = 9
internal const val AMAZON_IAP_STUBBED_METHODS = 9

private val isRemovedSdkType = doomedSdkType(
    TELEMETRY_SDK_REMOVE_PREFIXES + STORE_SDK_REMOVE_PREFIXES,
    TELEMETRY_SDK_KEEP,
)

/**
 * Java ad/analytics SDKs whose method and field string constants still hold their hosts.
 * Wrappers under `com.glu.plugins` stay; [rewriteTelemetryCallers] drops doomed fields
 * and proto methods so leftover instructions no longer name these types, then the
 * whole tree is deleted. [rewriteStoreCallers] does the same for BrandBoost,
 * GameCircle, Amazon IAP, Gson, support-v4, Play LVL, and DiskLruCache.
 * [AMAZON_IAP] itself stays; `AInAppPurchase` still does `new AmazonIAP()`.
 * Helpers.GetProperty stays in bundleObb.
 */
internal fun emptyTelemetrySdks() {
    rewriteTelemetryCallers()
    rewriteStoreCallers()
    val doomed = collectSdkPrefixTypes(TELEMETRY_SDK_REMOVE_PREFIXES).toSet()
    requireNoRefsTo(doomed)
    removeSdkPrefixes(TELEMETRY_SDK_REMOVE_PREFIXES)
    val storeDoomed = collectSdkPrefixTypes(STORE_SDK_REMOVE_PREFIXES).toSet()
    requireNoRefsTo(storeDoomed)
    removeSdkPrefixes(STORE_SDK_REMOVE_PREFIXES)
}

internal fun rewriteTelemetryCallers() {
    for (type in TELEMETRY_WRAPPERS) {
        rewriteWrapperDroppingDoomedProtos(
            type,
            stubExpected = TELEMETRY_WRAPPER_STUB_COUNTS.getValue(type),
            removeExpected = TELEMETRY_WRAPPER_REMOVED_COUNTS.getValue(type),
            isDoomed = isRemovedSdkType,
        )
        removeWrapperInners(type, TELEMETRY_WRAPPER_INNER_COUNTS[type] ?: 0)
    }
    stubAllMethodsExceptInit(A_NOTIFICATION_MANAGER, NOTIFICATION_MANAGER_STUBBED_METHODS)
    removeExactClasses(NOTIFICATION_RECEIVER_INNERS + NOTIFICATION_RECEIVER)
    stubDiskLruCachePlayHavenHook()
}

/**
 * BrandBoostGlu still holds a `BrandBoost` field, GameCircle still holds AGS clients,
 * and AmazonPurchaseObserver extends `BasePurchasingObserver`. Drop those surfaces
 * so the SDK trees have no remaining name. C# still constructs the wrappers.
 */
internal fun rewriteStoreCallers() {
    rewriteWrapperDroppingDoomedProtos(
        BRAND_BOOST_GLU,
        stubExpected = BRAND_BOOST_STUBBED_METHODS,
        removeExpected = BRAND_BOOST_REMOVED_METHODS,
        isDoomed = isRemovedSdkType,
    )
    removeWrapperInners(BRAND_BOOST_GLU, STORE_WRAPPER_INNER_COUNTS.getValue(BRAND_BOOST_GLU))
    rewriteWrapperDroppingDoomedProtos(
        AMAZON_GAME_CIRCLE,
        stubExpected = GAME_CIRCLE_STUBBED_METHODS,
        removeExpected = GAME_CIRCLE_REMOVED_METHODS,
        isDoomed = isRemovedSdkType,
    )
    removeWrapperInners(AMAZON_GAME_CIRCLE, STORE_WRAPPER_INNER_COUNTS.getValue(AMAZON_GAME_CIRCLE))
    rewriteAmazonIapSurface()
}

private fun rewriteAmazonIapSurface() {
    stubAllMethodsExceptInit(AMAZON_IAP, AMAZON_IAP_STUBBED_METHODS)
    removeExactClasses(listOf(AMAZON_IAP_SWITCH))
    mutableClassDefBy(AMAZON_IAP_OBSERVER).rewriteConstructorToObject()
    dropDoomedDelegateSurface(AMAZON_IAP_OBSERVER, isRemovedSdkType)
}

private fun stubDiskLruCachePlayHavenHook() {
    stubCodedMethods(DISK_LRU_CACHE, "createSharedDiskCache", expected = 1)
}

/**
 * [emptyTelemetrySdks] deletes Tune when telemetry is on, so this is a no-op then.
 * When telemetry is off the class is still here and Android 10 still dies on a real
 * `TelephonyManager.getDeviceId`.
 */
internal fun stubMobileAppTrackerDeviceIds() {
    val c = mutableClassDefByOrNull(MOBILE_APP_TRACKER) ?: return
    stubDeviceId(c, emptyList(), AccessFlags.PUBLIC.value)
    stubDeviceId(c, listOf("Landroid/content/Context;"), AccessFlags.PRIVATE.value)
}

private fun stubDeviceId(c: MutableClass, parameters: List<String>, access: Int) {
    val existing = c.methods.find {
        it.name == "getDeviceId" && it.parameterTypes.map { p -> p.toString() } == parameters
    }
    if (existing != null) c.removeMethod(existing)
    c.addStub(
        name = "getDeviceId",
        parameters = parameters,
        returnType = "Ljava/lang/String;",
        access = access,
        registerCount = 2 + parameters.size,
        smali = """
            const-string v0, ""
            return-object v0
        """,
    )
}
