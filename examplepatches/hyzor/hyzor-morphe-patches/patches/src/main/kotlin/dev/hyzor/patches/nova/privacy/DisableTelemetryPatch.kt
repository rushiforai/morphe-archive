/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.7.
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
 * 1. **The consent gate** (`g40.x2.k0(Context)`) is forced to `true`, i.e. "consent not
 *    granted". Up to 9.0.2 that predicate returned "consented" and the patch forced it to
 *    `false`; 9.0.5 inverted it, and 9.0.7 factored the positive form into `l(Context)`
 *    (`optIn && !k0`), which every collection site now calls. Forcing `k0()` to `true` makes
 *    `l()` permanently `false`, so the app applies its own declined state (`g40.x2.m(Context)`
 *    turns GA4, Crashlytics, Amplitude and the reporting flag off). It does *not* rely on the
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
 * infrastructure calls, not analytics: GA4 and Crashlytics collection stay off because
 * `g40.x2.m()` writes the declined state, and because the GA4/Crashlytics clients
 * (`u10/c.b`/`u10/c.d`) are only created behind `l()` — in `NovaApplication.onCreate` and in
 * `m()` itself — so with `k0()` forced they are never created at all.
 *
 * 9.0.7 also has a third collection-enable site, `vz/w.a(Context)` (called at the tail of the
 * applier `m()`), which reads the raw opt-in preference and re-applies it to the GA4 and
 * Crashlytics singletons. It is left alone for the same reason as in 9.0.5's `uw.y.a` — it is
 * the launcher's own consent application, not a reporter — and it stays inert because both
 * writes are null-guarded and the clients they would touch are only created behind `l()`.
 * Its Amplitude-initialiser argument, by contrast, does use `l()`, so it is covered by the
 * consent hook directly (and by the Amplitude hook regardless).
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
        // "Consent not granted": the app's own declined state at every site that derives
        // collection from consent.
        ConsentNotGrantedFingerprint.method.returnEarly(true)

        AmplitudeInitFingerprint.method.returnEarlyVoid()

        NovalyticsRawUploadFingerprint.method.returnEarlyBoxedBoolean(true)

        MediationConfigFingerprint.method.returnEarlyNull()
    }
}
