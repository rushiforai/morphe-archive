# Eyecon

`com.eyecon.global`, `COMPATIBILITY_EYECON`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-29 against com.eyecon.global 4.2026.11.25.2040 (versionCode 809), an
owner-supplied split set merged into one APK; the signer (CN=Yuval Samson, O=Eyecon Global
Ltd) was confirmed against an APKPure copy. No PairIP or DexGuard; R8-obfuscated, so every
anchor is a string or method shape.
  - Enable Premium: the cached entitlement getter (Boolean in, Boolean out, logs
    "isPremiumFromCache_ false, local cache not valid") returns Boolean.TRUE; the free-premium
    check (the static ()Z beside the "SP_KEY_LAST_DATE_FOR_FREE_PREMIUM" <clinit>, which
    compares a long field with currentTimeMillis) and the one-off purchase check (static
    (I)Z logging "Did purchase ") return true. That unlocks the locally gated Ai chat, Talk
    to me, Whatsapp Id and Custom background flags. Server-side limits: the AI replies, and
    the caller-ID and reverse lookups, stay on Eyecon's servers.
  - Disable ads: the ad-free phase gate ("duration_without_ads_v2") and the popup/after-call
    gate ("duration_without_popup_and_aftercall") answer true; the Google Mobile Ads loads and
    the app-open, interstitial and rewarded preloader starts, the Meta Audience Network loads
    and the Instabridge loader ("ensureIsInitialized"/"use_IB_ad_loading", "ad_load_nativemed"),
    the in-call popup entry ("showAdIfNeeded canceled, not IN_CALL_SCENE") and the house-ad
    activity are neutered. MobileAds.initialize is kept (rule 9).
  - Disable telemetry: Firebase Analytics (deactivated flag, ad ID), Sessions and Performance
    through forceFirebaseManifestSwitches; Crashlytics through an Eyecon-local anchor (the
    synchronized ()Z holding "FirebaseCrashlytics" and calling Log.isLoggable returns false,
    because R8 stripped the log line the shared search needs). Singular (kept
    com.singular.sdk.Singular): every init/event/eventJSON/revenue/customRevenue Z overload
    returns false, the adRevenue, FCM/GCM token, user-id and lifecycle hooks return at once.
    Amplitude: the static enable check ("calculateEnable result = true, countryCode") returns
    false and the session replay start ("startSessionReplay:", String) returns. The call-log
    upload worker (kept EyeconAnalyticsWorker): the scheduler ("scheduleTask canceled,
    disabled by remote") returns and doWork() answers Result.success() first. Eyecon's own
    analytics hub and the Instabridge config SDK (A/B config) are left alone: the hub fans out to
    the SDKs cut above (its third sink was not identified). The TikTok Business SDK is bundled
    (com.tiktok.TikTokBusinessSdk, app events, crash handler) but nothing in the app calls
    initializeSdk or builds a TTConfig, so it stays dormant and is not patched. The Meta core SDK
    is bundled with AutoLogAppEventsEnabled, AdvertiserIDCollectionEnabled and AutoInitEnabled
    false in the manifest; an explicit app-events call path was not ruled out.
  - Disable nags: the "showRateUs" dialog builder returns false; the popup entry ("showPopup
    canceled, isRateUsDone true, for ") cancels on its first call, the static isRateUsDone()
    ("eia_done", required by the patch), which is forced true. That in-app state also gates the
    outgoing-call and page-view campaign popups (invite / cash offers), so those stop too;
    nothing else reads it. The Google review listener ("loadGoogleReviewPopup,
    success") returns; SmsMainFragment's promo refresh (the V,(Z) method holding
    "default_sms_promo_card_enabled") reads the card and full-screen promo flags as false.
  - 2026-12-01, three more patches on the same build (real Morphe probe: each fingerprint
    OK-unique; smoke test on the emitted bytecode; runtime NOT_RUN):
    "Disable contact upload" (off by default; same name as Truecaller's): the static (String)Z
    upload gate holding
    "shouldUploadContactsListToServer[%s]: not Google Play - RC ignored, allow upload" returns
    false. Its two callers (DBContacts.j0, which then takes the app's own "uploads_disabled"
    branch, and the single-contact add runnable "AddressBook.addNameToServer") skip the
    addcontacts.jsp bulk upload. NOT blocked (checked in the code, not patched): per-contact
    picapproval.jsp (the contact's phone number) from DBContacts.j0, removecontacts.jsp,
    notifyaddcontact.jsp and the SMS history upload; requests queued before the patch are replayed.
    Caller-ID lookups (getnames.jsp) are separate requests and untouched; the effect on
    server-side results for users who never upload is unknown.
    "Hide AI chat button" (off by default): in MainFragment's no-argument void method that reads
    View.isFocused then View.setVisibility, the result of the first static ()Z check (the
    AI-chat availability flag, which also gates Premium AI features and a deep link, so it is
    not patched itself) is forced to 0 right after its move-result, so the stock GONE branch
    runs; the patch fails unless that result feeds an if-eqz/if-nez on the same register.
    "Disable update prompts" (on by default): the one-parameter instance V method holding
    "queryForUpdate canceled, disabled by remote" returns at once, the app's own exit when
    remote config turns update checks off.
  - 2026-12-01, batch 2 on the same build (resource patches, all off by default; runtime NOT_RUN;
    signatures untouched): "Hide SMS tab", "Hide ID+ tab", "Hide Spam tab" add
    android:visibility="gone" to EIB_sms / EIB_id / EIB_spam in res/layout/activity_main_new.xml
    (the only main layout) after checking the bar LL_bottom_navigation still holds exactly
    EIB_home, EIB_sms, EB_keypad, EIB_id, EIB_spam, EIB_premium. The views stay in the layout:
    MainActivity looks them up by id, wires their click handlers and moves EIB_spam inside the
    bar by child index. Nothing in the smali sets their visibility (checked); deep links and
    the "after language / font / theme change" flow (which re-opens the settings fragment with
    the Spam button as its anchor) can still open the fragments. Home and the keypad cannot be
    hidden. "Start on tab" was NOT done (it would need to know which tab is hidden).
    "AMOLED black": EyeconAppDarkTheme (the default dark theme, theme_id 2, DARK in the theme
    enum) is an empty style on EyeconBaseDarkTheme in res/values/styles.xml; the patch checks the
    stock values and gives it #000000 for bg_00, b00, bg_05, b02, activitys_bg, bg_01, bg_04 and
    dialer_bg (bg_03, bar_bg, popup_bg, input_bg, info_block_bg stay grey on purpose). The
    wallpaper themes (EyeconBaseDarkTheme.ImageAsBackground, its .TransparentBackground and
    everything below them) and EyeconDarkGreenTheme.TransparentBackground inherit from it, so
    they get their stock values back for the attributes they do not set; the patch fails unless
    the children of EyeconAppDarkTheme and of its .TransparentBackground are exactly the expected
    ones. Black after the patch: EyeconAppDarkTheme and EyeconAppDarkTheme.TransparentBackground
    (its own transparent activitys_bg stays); Dark green, the base theme and the light theme keep
    their effective values (smoke test: aapt2 table, stock vs patched, default configuration only).
    Edge: on Android 8.0 (API 26) the (v26) variant of EyeconAppDarkTheme.TransparentBackground
    has no activitys_bg, so the wallpaper and Dark green transparent variants take activitys_bg
    from EyeconAppDarkTheme (black) there. The attribute ids are read from code only by b00 (a
    fallback colour) and bg_00 (one colour lookup).
    Windows patching renames 16 case-duplicate resource names (8 case-only duplicate groups, e.g.
    ET_search/et_search, Incoming_Call/incoming_call) to id_0x.../string_0x...; numeric ids and
    string values are unchanged, no by-name lookup was found in the dex; native libs, assets and
    server-driven names were not checked.
  - 2026-12-02 (issue request, no AppTarget change; runtime NOT_RUN): "Hide Premium tab" (off by
    default). EIB_premium is GONE in the layout and is only shown by MainActivity's no-argument
    void instance method holding "home_screen_keypad_btn_location" and "above_bottom_bar" (remote
    setting: keypad above the bar, Premium takes its slot), so a layout patch would not stick.
    Before each return-void of that method the patch inserts
    findViewById(id/EIB_premium).setVisibility(8); it fails unless the method is not static, still
    loads the id (resolved from the resource table) and has a findViewById(int) call, a
    return-void and two free registers. Only users on that variant see the tab at all.
  - 2026-12-03: a "Quiet caller ID notification" patch (new channel ids at IMPORTANCE_MIN for the three
    foreground-service channels) was written and verified at bytecode level, then NOT shipped: every one of those
    notifications is posted through startForeground, and Android 13 to 16 (NotificationManagerService, checked in
    the AOSP source) raises a foreground-service notification from MIN to LOW unless the user locked the channel
    importance, so the patch would report Applied and change nothing a user can see (rule 6).
  - 2026-12-03: updated to 4.2026.11.30.1453 (versionCode 811, was 4.2026.11.25.2040 / 809). Signer
    unchanged (CN=Yuval Samson). All 21 fingerprints are OK-unique on the real matcher; R8 renamed
    classes only (the ad-free gate is now Ll7/l;->l(), the channel helper Lge/D0;->A), no anchor
    changed. New in this build: the CloudX ad SDK (io.cloudx plus Vungle, Pangle, Moloco, Meta,
    InMobi, DigitalTurbine and BidMachine adapters, MRAID/VAST activities; wrapper Lo7/r) and the
    READ_BASIC_PHONE_STATE permission. CloudX banner / MREC / native views are created only from
    the bid flow (the shared bid entry, found by its callers only, is skipped whenever the ad-free
    gate answers true), so the forced gate in "Disable ads" stops CloudX loads and creation without
    Enable Premium (static check of the callers of CloudX.createBanner/createMREC/
    createNativeAdLoader). The SDK start at application start (CloudX.initialize, behind the remote
    "cloudx_bidding_enabled" flag and an app key, like the Meta, Moloco and Google starts) is NOT
    behind that gate and stays untouched, together with the CloudX SDK's own telemetry; not hooked.
    Runtime NOT_RUN.
  - The app reports its signing-certificate hash to Eyecon's server when remote config enables
    it; the effect on a re-signed build is unknown. Runtime NOT_RUN.

2026-12-22: updated to version 4.2026.12.18.1733 (versionCode 818, Play arm64, same signer), no patch code
changed. EyeconSmokeTest PASS, CLI 2.7.0 --validate without -f applied all 15 patches (83 changed methods in 41
classes). Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-11: updated to 4.2026.12.10.0946 (815, Play arm64, same signer). EyeconSmokeTest 1/0;
CLI 2.1.1 without -f applied all twelve (output 372E168E85A1C961887CA8186FB99BCFE7E38C7E79D4E005B06095F0D858839F);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

2026-12-13: updated to 4.2026.12.10.1545 (816, Play arm64, same signer). The bottom bar gained a Rewards
button (EIB_rewards, gone in the stock layout, shown from MainActivity.onCreate); the tab patches' expected
bar list includes it and leaves it untouched. EyeconSmokeTest PASS, FingerprintProbe 21/21 OK-unique, CLI 2.7.0
without -f applied every patch, full stock-vs-patched comparison and semantic review PASS. Runtime NOT_RUN.

2026-12-14 (same build, issue #206): "Hide Rewards tab" (off by default). EIB_rewards is GONE in the layout and
only shown by the keypad-position method (the one Hide Premium tab patches, found here by "rewards_tab_enabled",
read nowhere else but the remote-config defaults): the remote flag shows Rewards, sets EIB_spam GONE and moves
the keypad above the bar. The patch forces the flag's move-result register to 0 right after the read, so the app
builds its Rewards-off bar (Spam back, keypad from its own setting); the bar is a weight-1 LinearLayout, no gap.
Deep links can still open the Rewards screen.
Same day, "Hide Spam tab" fixed: the 2026-12-01 note "Nothing in the smali sets their visibility" no longer holds
for 816. The keypad-position method (called from onCreate and onActivityResult) sets EIB_spam VISIBLE whenever the
Rewards flag is off, which undid the layout edit at runtime. Hide Spam tab keeps the layout edit (covers the time
before that method runs) and now also inserts findViewById(id/EIB_spam).setVisibility(8) before each return-void
of it, through the same helper as Hide Premium tab (v0/v1 only, locals dead at a return; both steps can sit in
front of one return in either order). No other code sets EIB_spam's visibility (field and id xrefs checked);
HistoryFragment and the Spam-fragment highlight read getVisibility and fall back to their non-Spam branch.
The keypad-position fingerprint is now KeypadPositionFingerprint (was PremiumTabFingerprint, same anchors).
EyeconSmokeTest PASS with Premium + Spam + Rewards applied together (both GONE steps before every return-void,
the forced flag, every other instruction of the method identical to stock); FingerprintProbe on eyecon.ui:
KeypadPositionFingerprint, RewardsTabFingerprint and AiButtonFingerprint OK-unique. (With the flag on, W0 also
shows Premium.) Morphe CLI 2.7.0 without -f (--validate) applied defaults + Spam, + Premium + Rewards, and Spam
alone; whole-APK comparison vs stock and vs the v3.4.0-dev.11 build (same selection): only MainActivity.W0
differs from dev.11 (the Spam GONE steps and the forced Rewards flag), resources identical to dev.11.
Runtime NOT_RUN.

2026-12-15 (same build, issue #239): "Disable contact upload" gap closed. DBContacts' server sync
(ContactsServerSyncFingerprint: kept class DBContacts, (String, ArrayList x3, Z)V, "DBContacts.updateServer:")
posted the removed contacts (removecontacts.jsp, number@name pairs) before it asks the upload gate: when p3 is
not empty it builds a Runnable over p3 and hands it to a static (executor, int, Runnable)V dispatch. The patch
removes only that dispatch call (found as the call right after the constructor that carries the move-object copy
of p3, before the log string; void, no result read, no branch target), so no register changes; the Runnable
class itself (an R8-merged 18-case switch) is not hooked. New opt-in "Skip contacts consent prompt": the kept
RegistrationActivity's ()Z check reading "SP_KEY_DID_EYECON_CONSENT_APPROVED" (ConsentPromptCheckFingerprint)
returns false, the answer after consent; its three callers (A0, a0, b0) then take their stock go-on branch.
Unlike Continue, this skips the Pakistan-only GPS region request that the dialog's continuation runs, and the
consent key stays unset. EyeconSmokeTest PASS (server sync = stock minus that call, same registers and branch
targets; consent check forced false, callers branch if-eqz on it); FingerprintProbe 24/24 OK-unique; CLI 2.7.0
without -f 7/7, and the whole APK vs the previous verified build with the same selection changes only
DBContacts.j0 (one dispatch call removed, branch targets kept) and RegistrationActivity.O0 (returns false);
resources identical to stock. Runtime NOT_RUN.

2026-12-17: updated to version 4.2026.12.14.1611 (Play arm64 build, versionCode 817, same signer). R8 now
puts a const of another register between the AI check's move-result and its branch; Hide AI chat button
skips that const (only when it leaves the check register alone). CLI 2.7.0 without -f applied the five
default patches (77 changed methods in 35 classes). EyeconSmokeTest PASS with the fix; with Hide AI chat button selected too, 78 methods (the ad-free gates are now l7/l.o and l7/l.r). Runtime NOT_RUN.

2026-12-24: updated to version 4.2026.12.21.1423 (versionCode 819, same signer). Smoke test and real matcher
pass; CLI without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison
of the defaults: 77 methods in 35 classes, manifest unchanged. Opened on the emulator without a crash; the
patched features were not tried there.

## Newer notes

2026-12-27 (owner): "Disable contact upload" stays unselected until a device test shows caller ID still works. Emulator, same day: with it and
stock both open to the registration page and declare the same call screening service. Caller ID itself needs an account: NOT_RUN.

2026-12-27: updated to version 4.2026.12.24.1446 (versionCode 820, Play, same signer). Smoke test passes; CLI without -f applied the 5 default
patches (77 changed methods, as before) and all 15 (83), manifest unchanged. Runtime NOT_RUN.
