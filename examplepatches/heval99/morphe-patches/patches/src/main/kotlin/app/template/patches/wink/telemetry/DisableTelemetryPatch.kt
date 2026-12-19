package app.template.patches.wink.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WINK
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * Wink bundles Firebase Analytics (no Crashlytics, Sessions or Performance) and the Facebook SDK
 * (kept for Facebook login through Meitu's sns module).
 *
 * Adjust is left alone on purpose: Wink resolves its wink-global.go.link deep links through
 * Adjust.processAndResolveDeeplink, which only calls back from an initialised SDK (otherwise the
 * callback is cached and never fired, with no fallback in SchemeRedirectActivity), and the app
 * never calls Adjust's event or ad-revenue tracking. Meitu's first-party analytics are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and event tracking.",
) {
    compatibleWith(COMPATIBILITY_WINK)

    execute {
        // 1. Firebase Analytics, as its manifest switches would set it: deactivated, no ad ID.
        forceFirebaseManifestSwitches(
            app = "Wink",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )

        // 2. Facebook: no automatic App Events or advertiser ID, no install ping, and every App
        // Event (the core logEvent and its enqueue) is dropped. Login does not depend on them.
        FacebookAutoLogFingerprint.method.returnEarly(false)
        FacebookAdvertiserIdFingerprint.method.returnEarly(false)
        FacebookPublishInstallFingerprint.method.returnEarly()
        FacebookLogEventFingerprint.method.returnEarly()
        FacebookAppEventsEnqueueFingerprint.method.returnEarly()
    }
}
