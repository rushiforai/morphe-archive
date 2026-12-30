# CamScanner

`com.intsig.camscanner`, `COMPATIBILITY_CAMSCANNER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-28 against com.intsig.camscanner 7.29.6.2611250000 (versionCode 72961),
merged Play split set (base + arm64 + en, 174 MB). Signer CN=IntSig, OU=IntSig Information
Co.,Ltd, cert SHA-256 7fb4c4f789b7258fc63d300a8e94f393a6a8ec2f29d86dd0cafd1f36347ea23f.
CamScanner is a split-only APKM; the merged base is used for the smoke test.
  Disable ads:       AppInterceptor / PositionInterceptor / ItemHolderInterceptor /
                     SourceInterceptor, the (Context, Object, Object)Z bridge that every
                     ad request checks.
  Enable Premium:    AccountPreference reads the local vip status "qp3sdjd79xhdas02sd",
                     the vip boolean "qp3sdjd30renew02sd", the expiry
                     "tkreds3sdvv22ccsx3xd3"; VipUtil reads "5c65f9ecd002f4af". The local
                     subscription gates are forced; cloud credits and server-side
                     conversions stay remote. (2026-11-28) The account_state getter (the
                     "is an account logged in" check) and KEY_SYNC are no longer forced:
                     with them true a signed-out app showed "The login information has
                     expired" ~7 s after launch (emulator; the stock re-signed build did not).
  Remove PDF watermark: ShareRightsUtil.checkWatermarkHidden (the
                     "checkWatermarkHidden -> watermarkFreeSwitch = " log anchor).
  (Hide piracy warning, PirateAppControl.O8 and Oo08, removed 2026-12-27: see the end of this file.)
  Disable telemetry:  LogAgent.Init overloads, CamScanner's own log agent.
                     2026-12-04 (issue #204): LogAgent.record(JSONObject) also returns early.
                     Without an agent it throws on every event, and the What's New dialog path
                     (NewFeaturesRemindControl -> LogAgent.pageView on the main looper) did not
                     catch it: uncaught crash after launch for a signed-out user (reporter's
                     CustomExceptionHandler log, 7.29.6). Static analysis, runtime NOT_RUN.
  GmsCore support (2026-11-28, off by default): the app signs in with the legacy Google
                     sign-in (id token to CamScanner's server), which Play services ties to
                     the original certificate. Anchors: MainActivity.onCreate (manifest
                     launcher), the sign-in start action
                     com.google.android.gms.auth.api.signin.service.START
                     (getStartServiceAction) and com.google.android.gms.auth.GOOGLE_SIGN_IN
                     (SignInHubActivity and its intent builder). signInOnly scope names both,
                     so "Push via Google Play services" keeps FCM on real Play services.
                     allowClone false: the provider authorities com.intsig.provider.* are
                     outside the package, the dex hard-codes content://com.intsig.provider.*
                     URIs and the Firebase config is registered for com.intsig.camscanner
                     (no clone was built). Since 2026-12-26 it brings Spoof signature and Spoof install source along (#287); push through
                     MicroG RE (whole-app mode) was not runtime-tested.
  Fix cloud sync (2026-12-03, issue #207): SyncThread has a private R8-renamed ()Z guard
                     (pinned by class, shape and the salt "some_entrance_hide") that md5s the
                     installed signature plus the salt and returns true (= skip the document
                     sync, SyncThread.O00 returns early) unless it matches one of two
                     original-certificate hashes; a re-signed build never syncs. The patch
                     forces it false. Static analysis only: the sync request itself was not
                     found to carry the signature. Runtime NOT_RUN: if the list is still empty
                     after this patch, the server or native code may validate it too, which
                     needs a logcat to tell. The duplicate guards in AccountUtil and
                     CaptureModeMenuFactory only hide menu entrances and are left alone.
  Spoof signature / Spoof install source (2026-12-16, issue #228, both on by default):
                     a zero-patch re-signed 7.30.5 still loops then errors on scan and fails
                     crop (reporter matrix and Weegley); a relocated decompile shows
                     CamScanner hashes its own signature in AppHelper (getPackageInfo ->
                     PackageInfo.signatures) and reads the installer in IntentUtil. Doom's
                     working build applies Spoof app signature + Spoof install source.
                     Spoof signature uses the shared builder with the original IntSig
                     certificate (DER from META-INF/BNDLTOOL.RSA; SHA-1 3573b53f...df854,
                     SHA-256 matches the Compatibility signer), routing every dex
                     getPackageInfo call through the extension. Spoof install source replaces
                     every present installer getter result with com.android.vending (2 for
                     InstallSourceInfo.getPackageSource), with an installerPackageName option
                     defaulting to Google Play. 15/15 present installer getter call sites are
                     patched (12 PackageManager + 3 InstallSourceInfo); absent
                     getUpdateOwnerPackageName/SessionInfo/getPackageSource variants are
                     future-proofing. The dex route alone did not reach the signature checks
                     that libscannercs.so and libnative-encrypt.so make through JNI (#228).
  Spoof signature (2026-12-16, #228): CsApplication.attachBaseContext also wraps
                     PackageInfo.CREATOR, so PackageInfo read by native code is spoofed too
                     (libnative-encrypt.so checks it before signing the Magic Pro request).
                     Contributor (PR #266) reports a device run on 7.30.5 (Android 16): Magic
                     Pro, import and camera crop work, also after an update over
                     v3.5.0-dev.3; page edge detection (libscannercs.so) was not tested.
                     Ours: smoke, CLI without -f and a targeted bytecode check; runtime NOT_RUN.
  Dead filters (2026-12-22, #287): the native scan engine checks the signature when it starts, so
                     a build patched without Spoof signature has no working filter. A selection
                     saved before 3.5.0 leaves it out, so the ads, premium, watermark, piracy, telemetry and sync patches bring
both spoofs along, and since 2026-12-26 GmsCore support too. Runtime NOT_RUN.
Smoke-tested, CLI without -f and decompiled. Runtime (2026-11-28, local emulator): no relogin
dialog after launch, Prestige shown in Me, email login screen opens; with GmsCore support
(whole-app mode) Sign in with Google opens MicroG RE's account picker (MicroG RE was installed, so the
install prompt was not exercised; the account was not chosen).

## Until 25 December 2026, from inside the entry

2026-12-18: updated to 7.31.0.2612020000 (73101, Play arm64-v8a, same signer). CamScannerSmokeTest, sign-in-only smoke and CLI without -f with full comparison verified; runtime NOT_RUN.

2026-12-24: updated to version 7.31.5.2612090000 (versionCode 73151, same signer). Smoke test and real
matcher pass; CLI without -f applied the default patches. Stock comparison of the defaults: 222 methods in
165 classes, manifest unchanged. Runtime NOT_RUN.

## Newer notes

2026-12-26 (7.31.5): "Disable nags" (off by
default). MainDialogAction gets every start-up dialog and queues it or leaves it out ("Not In Main Home, Don't add"); the
listed ones are now left out before that, and the queue shows the rest.
- Left out: CheckNpsControl (survey), EduBenefitControl and EduGroupControl (education), PdfDefGuideControl (default PDF
  app), CheckShowDiscountPurchaseV2Control (discount), CheckExpiredVipActivityControl and CancelRenewRecallControl (win-back
  offers). None sets anything another dialog waits for. CheckExpiredVipActivityControl also asks the server for its gift
  when it shows, so that offer is not taken up; the other places that show it are stock.
- Kept on purpose: GpFirstPremiumGiftControl and GpWebPurchaseGiftControl. Both hand a paying user a gift that comes with the
  purchase, and the first one claims it from the server when it opens. PremiumPerceptionControl and VipLevelUpgradeControl
  set state even when they are not shown. Consent, security, frozen account, permissions, failed subscription and login stay.
- Rating dialog: GpGuideMarkControl's check answers no. Its two callers go on as on any other day: after sharing the normal
  steps follow, and the "rate us" link of a web page opens the store.
- Not covered: the survey after sharing an exam paper for the second time (ShareHelper, QuestionDialogUtil).
- Needs both spoof patches like the others (#287).
- Unit and smoke tests, CLI apply without -f and the stock comparison pass. Emulator, with prepared app data: the education
  offer comes in 5 of 5 starts without the patch and in none of 2 with it; the rating dialog after sharing comes without it
  and not with it. Notification, camera and photo requests still come, scan and import work. The survey, default PDF app,
  discount, win-back and education group dialogs could not be made to appear (NOT_RUN), nor the GDPR, security and frozen
  account ones.

2026-12-27 (owner): "Disable nags" is selected in Manager. It leaves out seven listed start-up dialogs; consent, security, frozen
account, permissions, failed subscription, login guide and claimed gifts stay, and so does a dialog the list does not know.
Runtime (2026-12-27, emulator, 7.31.5, no sign-in), three builds: re-signed stock shows "This CamScanner copy is not genuine" at the second
start; our default patches with and without "Hide piracy warning" never show it (2 and 3 restarts). Import, automatic borders, filter and
saving work in both of ours; crop, a second filter and opening the editor were tried without it. Camera, cloud sync and sign-in NOT_RUN.

2026-12-27 (owner): "Hide piracy warning" is removed. Since #287 the other CamScanner patches bring Spoof signature and Spoof install source
along, and with them the app does not call itself a copy (test above). The patch also held back the "rate us" dialog, which Disable nags
does, and the survey after sharing an exam paper for the second time, which can come up now (PaperUtil asks the same check).
