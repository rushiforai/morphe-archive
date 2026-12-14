package app.template.patches.tv2nyheder.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TV2NYHEDER
import app.template.patches.shared.misc.telemetry.disableBugsnagDelivery

/**
 * TV 2 Nyheder reports usage to Chartbeat and crashes to Bugsnag. Chartbeat is stopped at its
 * Tracker.setupTracker entry (both overloads), so the ping service, the foreground tracker and the
 * engagement timer never start. Bugsnag is started from NyhedscenterApplication.onCreate (since
 * 2026.12.1-10191; before that from its ContentProvider) and MainActivity reads the client later, so
 * the SDK must keep its client: instead its single HTTP delivery method reports DELIVERED at once and
 * nothing is sent. TV 2's own backend calls and the ad stack are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_TV2NYHEDER)

    execute {
        // 1. Chartbeat: both setupTracker overloads return at once.
        val tracker = mutableClassDefBy(CHARTBEAT_TRACKER)
        val setups = tracker.methods.filter {
            it.name == "setupTracker" && it.returnType == "V" && it.implementation != null
        }
        if (setups.isEmpty()) throw PatchException("Disable telemetry: no Chartbeat Tracker.setupTracker")
        setups.forEach { it.returnEarly() }

        // 2. Bugsnag: the HTTP delivery returns DELIVERED without a request.
        disableBugsnagDelivery()
    }
}
