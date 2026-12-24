package semicoloncolonel.mobilestream.patches.carrotweather.privacy

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.carrotweather.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

// ─────────────────────────────────────────────────────────────────────────────
// CARROT Weather 2.5.2 carries no advertising SDK and no third-party analytics
// or crash-reporting SDK. There are no banner, interstitial, or promo units to
// strip, and no Firebase Analytics, Crashlytics, Amplitude, Segment, AppsFlyer,
// Adjust, Sentry, or similar tracker to neutralize. The app also has no PairIP
// and no Play Integrity gate.
//
// Its one usage-analytics surface is Parse Analytics, which reports to the
// app's own backend (meetcarrot.com). Every public entry point
// (ParseAnalytics.trackAppOpenedInBackground and trackEventInBackground) runs
// through ParseAnalyticsController, which builds a ParseRESTAnalyticsCommand and
// queues it. Both controller methods now return an immediately completed
// Task<Void> and queue nothing, so app-open and event reporting stops.
//
// This is surgical: Parse Analytics is a separate API from the ParseObject,
// ParseQuery, ParseUser, and ParseCloud calls the app uses for the account,
// settings sync, and the Premium entitlement, so none of those are touched.
//
// The shared host blocklist runs too, as the standard defense-in-depth layer.
// The app contacts no known tracker hosts, so in practice it blocks nothing
// here. Google Play Services' own library-usage telemetry is left to DNS.
// ─────────────────────────────────────────────────────────────────────────────

private const val ANALYTICS_CONTROLLER = "Lcom/parse/ParseAnalyticsController;"
private val TRACKING_METHODS = setOf("trackAppOpenedInBackground", "trackEventInBackground")

// An immediately completed Task<Void>, so callers that chain on the result do
// not block or fail while nothing is sent.
private const val RETURN_EMPTY_TASK =
    "const/4 v0, 0x0\n" +
        "invoke-static {v0}, Lcom/parse/boltsinternal/Task;->forResult(Ljava/lang/Object;)Lcom/parse/boltsinternal/Task;\n" +
        "move-result-object v0\n" +
        "return-object v0"

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's Parse usage analytics, which reports your app opens and in-app events.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val tracking = mutableClassDefBy(ANALYTICS_CONTROLLER).methods
            .filter { it.name in TRACKING_METHODS }
        if (tracking.size < TRACKING_METHODS.size) {
            throw PatchException("Parse analytics methods not found in $ANALYTICS_CONTROLLER")
        }
        tracking.forEach { it.returnEarly(RETURN_EMPTY_TASK) }

        blockTrackers()
    }
}
