package app.template.patches.tv2nyheder.misc.telemetry

// Chartbeat (com.chartbeat.androidsdk) is the only usage analytics SDK and Bugsnag
// (com.bugsnag.android) the only crash reporter in the app.
//   - Chartbeat starts from Tracker.setupTracker (the app's own wrapper calls it), which starts the
//     ping service, the foreground tracker and the engagement timer. Tracker keeps its name.
//   - Bugsnag is handled by the shared disableBugsnagDelivery (its HTTP delivery is found by shape).

/** The Chartbeat tracker whose setupTracker overloads start every reporter. */
internal const val CHARTBEAT_TRACKER = "Lcom/chartbeat/androidsdk/Tracker;"
