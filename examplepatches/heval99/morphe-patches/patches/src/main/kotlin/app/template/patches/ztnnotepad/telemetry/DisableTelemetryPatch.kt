package app.template.patches.ztnnotepad.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ZTNNOTEPAD
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

internal const val APPVESTOR_STATS = "Lcom/appvestor/android/stats/AppvestorStats;"
internal const val APPVESTOR_BILLING_STATS = "Lcom/appvestor/android/billing/AppvestorBillingStats;"

// Appvestor's stats SDK (kept public names, Kotlin objects): the setup, the Firebase event bridge
// and every public void that reports an event, ad impression, click, revenue or purchase. Without
// initialise() the dispatchers would throw ("Please call initialise() before ..."), so all of them
// return at once. The SDK only reads its own state for these reports; the ad SDK and the opt-in
// flow do not call it.
internal val APPVESTOR_STATS_NO_OPS = listOf(
    "initialise",
    "listenToFirebaseEvents",
    "processEarlyFirebaseEvents",
    "sendFirebaseEvent",
    "dispatchEvent",
    "dispatchAdImpressionEvent",
    "dispatchAdClickedEvent",
    "dispatchAdViewedEvent",
    "dispatchAttributionData",
    "dispatchBillingEvent",
    "dispatchCustomRevenueEvent",
    "dispatchRetentionEventsIfNeeded",
    "onAdClicked",
    "onAdViewed",
    "onCustomRevenueOccurred",
    "reportPurchase",
    "setInitialECMPValue",
)

// Its billing companion starts the stats SDK and a purchase tracker, and reports paywall views.
internal val APPVESTOR_BILLING_NO_OPS = listOf(
    "initialise",
    "dispatchPaywallShownEvent",
    "dispatchPaywallNoSubscriptionEvent",
)

/**
 * Every concrete void of [type] named one of [names] (instance methods, or @JvmStatic ones such as
 * setInitialECMPValue; the Kotlin `$default` bridges have other names); each name must have one.
 */
private fun BytecodePatchContext.namedVoids(type: String, names: List<String>): List<MutableMethod> {
    val methods = mutableClassDefBy(type).methods.filter {
        it.name in names && it.returnType == "V" && it.implementation != null
    }
    for (name in names) {
        if (methods.none { it.name == name }) throw PatchException("Disable telemetry: no concrete void $type->$name")
    }
    return methods
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, attribution and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_ZTNNOTEPAD)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as their manifest switches would set
        // them; the app's own setCrashlyticsCollectionEnabled call cannot turn the forced getter
        // back on. Messaging, Remote Config and firebase_core are untouched.
        forceFirebaseManifestSwitches(
            app = "#Notepad",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. Meta App Events: the app's setup never runs, so the Facebook SDK stays un-initialised
        // (its manifest auto-init is off) and no logger is kept; the event helper then logs
        // "not initialized" and returns. Its two prefs readers are null-safe. The event sender
        // also returns at once as a second layer.
        MetaLoggingSetupFingerprint.method.returnEarly()
        MetaEventSendFingerprint.method.returnEarly()

        // 3. Appvestor stats: never initialised, nothing dispatched.
        namedVoids(APPVESTOR_STATS, APPVESTOR_STATS_NO_OPS).forEach { it.returnEarly() }
        namedVoids(APPVESTOR_BILLING_STATS, APPVESTOR_BILLING_NO_OPS).forEach { it.returnEarly() }
    }
}
