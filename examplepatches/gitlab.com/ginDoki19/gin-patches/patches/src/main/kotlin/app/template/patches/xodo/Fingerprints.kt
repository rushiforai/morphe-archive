package app.template.patches.xodo

import app.morphe.patcher.Fingerprint

/*
 * Xodo PDF Reader 11.4.0 (111040001) fingerprints.
 *
 * Verified instruction-by-instruction against the official stock APK
 * (SHA-256 7e55f9262ed74aaf80e2ca8a211275411d6f2fba59184f64094ad0471c5b8cf6)
 * and cross-checked against the audited mod
 * (SHA-256 39669e56835df0a956b2690712df95a97ec2e2851cc128c1ae4fa0b8cd2ffd95,
 * pixeldrain sample). See notes/xodo/XODO-RE-REPORT.md for the full audit.
 *
 * 11.4.0 obfuscated-name map (R8 renames these every release):
 *   XodoProStatus      LUd/n;   (Kotlin @Metadata d2 =
 *                       Lcom/xodo/utilities/misc/XodoProStatus;)
 *     - e:Z            = loggedIn
 *     - q()Z           = isGooglePlayPro
 *     - t()Z           = isLoginAccountPro
 *     - u()Z           = isPro  <-- the single unlock gate, 30 callers
 *   Application chain: viewer.MainApplication -> viewer.Q0 -> viewer.U0
 *                       -> Jd/a -> G3/b (extends android.app.Application)
 *   The mod (ApkSignatureKillerEx, bin.ghost.yrf) redirects G3/b's
 *   superclass to its own Application subclass; classes6.dex carries it.
 *
 * Anchors that survive re-obfuscation — R8 cannot strip them:
 *   - "1GB"   : the only const-string in
 *               com.xodo.utilities.viewerpro.PostUpgradeViewerProPreference$b
 *               .a(Re/c) (storage-tier upsell card), which invokes
 *               XodoProStatus.isPro(); unique across all five dexes.
 *   - "$59.99": the only const-string in we/e$c.invokeSuspend (upgrade
 *               dialog coroutine), an independent isPro() caller, used as
 *               a cross-check anchor; unique across all five dexes.
 *
 * Kotlin @Metadata d2 values are annotation elements, NOT const-strings, so
 * they cannot anchor Morphe string fingerprints — the readable callers above
 * do the anchoring and the ProStatus type is derived at patch time from the
 * matched ->u()Z invoke reference, then cross-checked between both callers.
 */

/** `PostUpgradeViewerProPreference$b.a(Re/c)` — readable-named caller of `XodoProStatus.isPro()`. */
internal val ProStatusCallerPreference = Fingerprint(strings = listOf("1GB"))

/** `we/e$c.invokeSuspend` — second, independent caller of `isPro()` (cross-check anchor). */
internal val ProStatusCallerPrice = Fingerprint(strings = listOf("\$59.99"))

/**
 * `CompleteReaderMainActivity.onCreate` — the method that schedules
 * `XodoVerificationHelper.verifyXodo` (field report: it digests the app's
 * signing certs and natively crashes via AHBreakpadHelper 0–14 s after launch
 * when the digest mismatches). The OIDC callback scheme is app-specific and
 * R8 cannot strip it; the verification helper class itself is R8-obfuscated
 * and carries no const-strings, so its type is derived at patch time from the
 * `->g(Lviewer/CompleteReaderMainActivity;)V` invoke reference inside this
 * method.
 */
internal val TamperCheckCaller = Fingerprint(strings = listOf("xodo.login://callback"))

/** Xodo's main activity (stable, readable name) — the parameter type of `verifyXodo`. */
internal const val MAIN_ACTIVITY_TYPE = "Lviewer/CompleteReaderMainActivity;"

/**
 * Breakpad helper exposing the native tamper-crash entry point
 * (`nativeCrash(I)`) — stable `util` package name, kept as a cross-check:
 * the derived verification-helper class must reference it.
 */
internal const val BREAKPAD_HELPER_TYPE = "Lutil/AHBreakpadHelper;"

/** `G3/b.<init>` — base of Xodo's Application chain; earliest reliable init point. */
internal val ApplicationChainCtor = Fingerprint(
    definingClass = "LG3/b;",
    name = "<init>",
    returnType = "V",
)

/** `com.google.android.gms.stats.R.<init>` — zero-reference marker class, rewritten into the spoof host. */
internal val SpoofHostCtor = Fingerprint(
    definingClass = SPOOF_HOST_TYPE,
    name = "<init>",
    returnType = "V",
)

/**
 * Spoof host: the `R` constants class of a GMS module whose code is dead in
 * Xodo. Verified unreferenced by a full-corpus type census (the type token
 * appears exactly once across all five dexes — its own definition), so
 * rewriting it changes nothing else. Re-derive with the census before
 * switching hosts.
 */
internal const val SPOOF_HOST_TYPE = "Lcom/google/android/gms/stats/R;"
