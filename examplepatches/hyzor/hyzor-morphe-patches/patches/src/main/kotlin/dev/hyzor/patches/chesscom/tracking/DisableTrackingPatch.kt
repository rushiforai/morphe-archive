/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags and the permission-removal list are adapted from
 * the Sleep as Android and FolderSync "Disable tracking" patches in this repository, whose
 * manifest helpers come from BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches
 * (both GPLv3).
 */

package dev.hyzor.patches.chesscom.tracking

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.hyzor.patches.chesscom.misc.extension.extensionHookPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.classHolding
import dev.hyzor.patches.util.getReference
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid
import org.w3c.dom.Element

private const val STRING = "Ljava/lang/String;"
private const val MAP = "Ljava/util/Map;"

private const val ACTIVITY_PACKAGE = "Lcom/chess/useractivity/"
private const val TRACKER = "${ACTIVITY_PACKAGE}Tracker;"
private const val METRICS_API = "Lcom/chess/clientmetrics/api/ClientMetricsHelper;"
private const val METRICS_HELPER = "Lcom/chess/clientmetrics/ClientMetricsHelperImpl;"
private const val TRACKING_CATEGORY = "Lcom/chess/trackingconsent/TrackingCategory;"
private const val APPSFLYER_MANAGER = "Lcom/chess/features/appsflyer/impl/AppsFlyerManager;"
private const val UID2_IDENTITY = "Lcom/chess/internal/ads/UID2Identity;"
private const val ENGINE_PACKAGE = "Lcom/chess/compengine/"

/** WorkManager stores these names, so R8 keeps them. */
private val ENGINE_LOG_WORKERS = setOf(
    "${ENGINE_PACKAGE}UciLogUploadWorker;",
    "${ENGINE_PACKAGE}BinaryCeeLogUploadWorker;",
)

/**
 * Collection flags of the bundled Google and Facebook SDKs. Keys ending in `_deactivated` are
 * inverted (true = off).
 *
 * `firebase_data_collection_default_enabled` is left out on purpose: Firebase Messaging reads it as
 * the default for its own auto-init, so turning it off would stop the push token from refreshing.
 */
private val COLLECTION_FLAGS = mapOf(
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
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

/** Permissions that only serve the advertising ID, ad attribution and install attribution. */
private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

private fun Element.descendants(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

private val trackingManifestPatch = patch(
    description = "Turns off the collection flags of the Firebase, Google Analytics and Facebook SDKs and " +
        "removes the advertising-ID and install-referrer permissions.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.descendants("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml has no <application> element")

            val declared = application.descendants("meta-data").associateBy { it.getAttribute("android:name") }
            COLLECTION_FLAGS.forEach { (name, value) ->
                val flag = declared[name] ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                flag.setAttribute("android:value", value)
            }

            val permissions = manifest.descendants("uses-permission")
                .filter { it.getAttribute("android:name") in TRACKING_PERMISSIONS }
            if (permissions.isEmpty()) {
                throw PatchException(
                    "None of the advertising-ID or install-referrer permissions are in AndroidManifest.xml. " +
                        "Check TRACKING_PERMISSIONS against the current APK",
                )
            }
            permissions.forEach { it.parentNode.removeChild(it) }
        }
    }
}

/** The one method of [type] that [matches], or a failure that says what was looked for. */
private fun onlyMethod(
    type: String,
    role: String,
    matches: (Method) -> Boolean,
): MutableMethod = mutableClassDefBy(type).methods.filter(matches).singleOrNull()
    ?: throw PatchException("Expected one method in $type for $role. Its shape changed: check the class")

/**
 * The app's own event and metric pipeline. Everything the app logs, including its log events and
 * experiment exposures, ends in this class, which stores it and posts it in batches.
 *
 * The event method answers null, which its callers already get when the event flag is off.
 */
private fun stopActivityTracker() {
    onlyMethod(TRACKER, "logging an event") {
        it.returnType == STRING && it.parameterTypes.singleOrNull()?.startsWith(ACTIVITY_PACKAGE) == true
    }.returnEarlyNull()
    onlyMethod(TRACKER, "timing a metric") {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, "J", MAP)
    }.returnEarlyVoid()
    onlyMethod(TRACKER, "counting a metric") {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, MAP)
    }.returnEarlyVoid()
    // The suspend loop that sends what is stored, so an earlier install's backlog stays put too. Its one
    // caller only compares the result with COROUTINE_SUSPENDED.
    onlyMethod(TRACKER, "the sending loop") {
        it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 1
    }.returnEarlyNull()
}

/** The connection and move timings of live games. `clear()`, which empties the local table, stays. */
private fun stopGameMetrics() {
    val entryPoints = classDefBy(METRICS_API).methods
        .filter { it.returnType == "V" && it.name != "clear" }
        .map { it.name to it.parameterTypes.map(CharSequence::toString) }
    val hooked = mutableClassDefBy(METRICS_HELPER).methods.filter {
        (it.name to it.parameterTypes.map(CharSequence::toString)) in entryPoints
    }
    if (hooked.isEmpty() || hooked.size != entryPoints.size) {
        throw PatchException(
            "$METRICS_HELPER implements ${hooked.size} of the ${entryPoints.size} methods of $METRICS_API",
        )
    }
    hooked.forEach { it.returnEarlyVoid() }
}

/**
 * The answer to "may this category track?". Both consent states are covered: the OneTrust one, and the
 * one for accounts without a consent banner, which allows everything. Crashlytics and the ad targeting
 * follow it.
 */
private fun refuseConsent() {
    val state = classHolding("OneTrust(bannerAvailable=").superclass
        ?: throw PatchException("The OneTrust consent state has no superclass")
    val states = mutableListOf<String>()
    classDefForEach { if (it.superclass == state) states += it.type }
    if (states.size != 2) {
        throw PatchException("Expected two consent states extending $state, found $states")
    }
    states.forEach { type ->
        onlyMethod(type, "the consent of a category") {
            it.returnType == "Z" && it.parameterTypes.singleOrNull()?.toString() == TRACKING_CATEGORY
        }.returnEarly(false)
    }
}

private fun Method.queuesEngineLog() = implementation?.instructions?.any {
    it.opcode == Opcode.CONST_CLASS && it.getReference<TypeReference>()?.type in ENGINE_LOG_WORKERS
} == true

/**
 * Crashlytics' own "may I send?" check. It prefers the answer saved by an earlier run over the manifest,
 * and it runs before the consent state is known, so an updated install could still send waiting reports.
 */
private fun stopCrashlytics() {
    val check: (Method) -> Boolean = { it.returnType == "Z" && it.parameterTypes.isEmpty() }
    val arbiters = classDefByStrings("firebase_crashlytics_collection_enabled")
        .filter { classDef -> classDef.methods.count(check) == 1 }
    val arbiter = arbiters.singleOrNull()
        ?: throw PatchException("Expected one class deciding Crashlytics collection, found ${arbiters.map { it.type }}")
    onlyMethod(arbiter.type, "the Crashlytics collection check", check).returnEarly(false)
}

/** The two methods that queue an upload of the chess engine's logs. */
private fun stopEngineLogUploads() {
    val schedulers = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(ENGINE_PACKAGE)) return@classDefForEach
        classDef.methods.filter { method ->
            method.returnType == "V" && method.queuesEngineLog()
        }.forEach { schedulers += classDef.type to it }
    }
    if (schedulers.size != ENGINE_LOG_WORKERS.size) {
        throw PatchException("Expected two methods that queue engine log uploads, found ${schedulers.map { it.first }}")
    }
    schedulers.forEach { (type, scheduler) ->
        onlyMethod(type, "queueing an engine log upload") {
            it.name == scheduler.name && it.parameterTypes == scheduler.parameterTypes && it.returnType == "V"
        }.returnEarlyVoid()
    }
}

/**
 * Stops the app's analytics, crash reports and attribution where each of them starts.
 *
 * Left alone: Intercom (the support chat), the OneTrust banner, whose answer the ad SDKs also read, and
 * the ad SDKs themselves, which *No ads* keeps from loading.
 */
@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Chess.com's own usage analytics and game metrics, Crashlytics crash reports, " +
        "AppsFlyer attribution, the UID2 advertising identity, chess engine log uploads and the Firebase " +
        "and Facebook collection defaults, and removes the advertising-ID and install-referrer permissions.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch, trackingManifestPatch)

    execute {
        stopActivityTracker()
        stopGameMetrics()
        refuseConsent()
        stopCrashlytics()
        stopEngineLogUploads()

        // Starts the SDK and, on a push-token change, reports the token for uninstall tracking.
        onlyMethod(APPSFLYER_MANAGER, "starting AppsFlyer") {
            it.name == "initialize" && it.parameterTypes.isEmpty()
        }.returnEarlyVoid()
        onlyMethod(APPSFLYER_MANAGER, "reporting the push token") { method ->
            method.returnType == "V" &&
                !method.name.startsWith("on") &&
                method.parameterTypes.map(CharSequence::toString) == listOf(STRING)
        }.returnEarlyVoid()

        // The advertising identity made from the account's email address. All three void methods only set
        // or clear it.
        mutableClassDefBy(UID2_IDENTITY).methods
            .filter { it.returnType == "V" && it.parameterTypes.isEmpty() && !it.name.startsWith("<") }
            .ifEmpty { throw PatchException("$UID2_IDENTITY has no methods to turn off") }
            .forEach { it.returnEarlyVoid() }
    }
}
