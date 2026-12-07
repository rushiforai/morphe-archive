/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.5.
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
 * 1. **The consent gate** (`db.t.k0(Context)`) is forced to `true`, i.e. "consent not granted".
 *    Up to 9.0.2 that predicate returned "consented" and the patch forced it to `false`; 9.0.5
 *    inverted it and inlined the positive form at its two collection sites, so the hook now
 *    returns `true` and the effect is the same: the app applies its own declined state
 *    (`db.t.r(Context)` turns GA4, Crashlytics, Amplitude and the reporting flag off). It does
 *    *not* rely on the network being blocked, which is why the two patches are independent.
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
 * `db.t.r()` writes `zzq(false)` and `setCrashlyticsCollectionEnabled(false)`, and because the
 * `uy.c.b`/`uy.c.d` clients are only created in `onCreate`'s Korea-only branch.
 *
 * 9.0.5 also has a third collection-enable site, `uw.y.a(Context)`, which reads the raw opt-in
 * preference and re-applies it. It is left alone for the same reason as in 9.0.2 — it is the
 * launcher's own consent application, not a reporter — and it stays inert for GA4 because the
 * `uy.c.b`/`uy.c.d` clients it would touch are only created inside `onCreate`'s Korea-only
 * branch. On a Korea-configured device that branch can create them (and enable collection)
 * before `db.t.r()` disables it again; the remaining hooks above do not depend on either.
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
