/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.2.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.nova.shared.Constants.NOVA_LAUNCHER
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyBoxedBoolean
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid

/**
 * Stops Nova's telemetry and ad-mediation traffic without touching the manifest, so it works on
 * its own or alongside [removeInternetPatch].
 *
 * Four hooks, in the order they matter:
 *
 * 1. **The consent gate** (`q0.t.i(Context)`) is forced to `false`. This is the single switch
 *    the app itself uses: it stops the Firebase Analytics/Crashlytics re-enable in
 *    `NovaApplication.onCreate`, makes `q0.t.k()` report "not consented" to Amplitude and
 *    Firebase, and short-circuits the session-replay/reporting paths. It does *not* rely on the
 *    network being blocked, which is why the two patches are independent.
 * 2. **Amplitude is never initialised** — the initialiser returns before it creates the
 *    instance, so no Session Replay plugin is loaded even if something else re-enables consent.
 * 3. **The Novalytics raw upload** returns `true` without a request. That value means "the
 *    batch was handled", which makes the worker delete the local file instead of retrying;
 *    returning `false` would schedule a WorkManager retry against a removed permission.
 * 4. **The ad-mediation fetch** returns `null`, so no ad-unit mapping is cached.
 *
 * ### No functional degradation
 *
 * Every hook here silences a reporter; none of them changes what the launcher does. That rule is
 * deliberate, and it is why Firebase's own Remote Config fetch is **not** touched: Nova reads
 * feature flags from it, so forcing it to fail would silently pin those flags to the bundled
 * defaults — a functional change. Cutting the network is [removeInternetPatch]'s job, and that
 * patch is off by default precisely because it does degrade function (weather, Nova Now, Sesame,
 * Nova AI, update checks). The cost of staying functional is that the Firebase SDK's own
 * plumbing still runs: `FirebaseInitProvider` initialises `FirebaseApp`, and the Remote Config
 * fetch plus its Firebase Installations registration still reach Google. Those are
 * infrastructure calls, not analytics: GA4 and Crashlytics collection stay off because the
 * client objects `jy.c.b`/`jy.c.d` are never created.
 *
 * That last point also covers the third collection-enable site, `tw.u.a(Context)`, which reads
 * the raw opt-in preference rather than the consent predicate. It calls `zzq(...)` and
 * `setCrashlyticsCollectionEnabled(...)` only when `jy.c.b`/`jy.c.d` are non-null, so with this
 * patch applied it is inert.
 *
 * The bundled Sentry SDK is left alone: the APK ships it but never calls `Sentry.init`.
 */
@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops Nova's telemetry and ad traffic at the source: the analytics consent " +
        "gate that re-enables Firebase Analytics and Crashlytics, Amplitude (including Session " +
        "Replay), the Novalytics raw-data upload, and the ad-mediation configuration fetch. " +
        "Nothing the launcher does changes; for a fully offline launcher use the internet patch.",
    default = true,
) {
    compatibleWith(NOVA_LAUNCHER)

    execute {
        AnalyticsConsentFingerprint.method.returnEarly(false)

        AmplitudeInitFingerprint.method.returnEarlyVoid()

        NovalyticsRawUploadFingerprint.method.returnEarlyBoxedBoolean(true)

        MediationConfigFingerprint.method.returnEarlyNull()
    }
}
