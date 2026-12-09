package semicoloncolonel.mobilestream.patches.hinge.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.hinge.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.killAppsFlyer

// ─────────────────────────────────────────────────────────────────────────────
// Block analytics & tracking (OPT-IN, default OFF).
//
// Hinge 10.16.0 (static teardown 2026-12-01; 10.15.0 checked 2026-12-07): the dominant third-party tracker
// is AppsFlyer (~845 class refs) plus minimal Firebase Analytics. The shared
// host blocklist (BlockTrackers.kt) covers appsflyer.com / appsflyersdk.com, and
// the manifest kill switches disable Firebase Analytics + Meta ad-ID collection.
// Hinge keeps okhttp3.OkHttpClient + okhttp3.Interceptor public, so the
// interceptor layer attaches. The host list also blocks Split's event and
// telemetry hosts (events.split.io, telemetry.split.io: feature impressions and
// tracked events). Split's flag hosts (sdk, auth, streaming) stay open, since
// the app's features depend on them.
//
// LIMITATION specific to Hinge: most of Hinge's behavioral profiling is
// FIRST-PARTY (events to hinge.co / api.hinge.co), which is inseparable from the
// core API and is NOT blocked (doing so would break the app). So this patch is
// lower-yield on Hinge than on Bumble — it mainly neutralizes AppsFlyer + the
// Firebase/Meta kill switches.
//
// NOT touched: integrity/attestation (co.hinge.attestation Play Integrity flow,
// DexGuard, Incognia, hCaptcha, reCAPTCHA Enterprise, FaceTec liveness), Firebase Cloud
// Messaging + Remote Config, Play Billing, crash reporting, and anything behind a
// paywall. This patch removes NO paid feature.
//
// FEASIBILITY CAVEAT (see dating-apps-teardown-deep-dive.md): shipping requires a
// re-signed APK. Hinge runs a server-challenge Play Integrity flow with an
// "attestation.logout" path and a full DexGuard suite (DexGuardApkTamper,
// DexGuardHardwareAttestation). A re-signed build risks forced logout / account
// flag. UNVERIFIED — settle with an on-device throwaway test before release. Do
// not ship untested.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // AppsFlyer never starts collecting/uploading (host list also blocks it).
        killAppsFlyer()

        blockTrackers()
    }
}
