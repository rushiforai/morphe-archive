# Truecaller

`com.truecaller`, `COMPATIBILITY_TRUECALLER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-12 against com.truecaller 26.39.6 (versionCode 2639006, APKMirror bundle
merged; APKPure also ships a standalone APK). Fully R8-obfuscated outside kept model/worker
classes, so every anchor is a pref key, a kept type in the signature, or method shape:
  - Enable Premium: the "premiumLevel" tier getter (returns PremiumTierType) -> GOLD;
    isPremium() in the same class, i.e. !getBoolean("isPremiumExpired", true) (not the
    getter that also reads "isInGracePeriod") -> true; the static (PremiumFeatureStatus)Z
    gate that compares with INCLUDED -> true; the (PremiumFeature, Z)Z feature check that
    reads "disabledPremiumFeatures" -> true (it is the server kill-switch list *and* the
    availableFeatures INCLUDED lookup in one method);
    PremiumState's constructor (kept types ZLPremiumTierType;LProductKind;LPremiumScope;
    LInsuranceState;) gets isPremium = true and tier = GOLD; and the kept
    PremiumSubscriptionStatusNotificationWorker.doWork returns a work Result at once (Success
    has no no-arg constructor in this build, so the obfuscated Failure class, found by its
    "Failure {mOutputData=" toString, is used; doWork already returns it on its own paths).
  - Disable telemetry: AppStartTracker.enableTracking (kept), push(String) and
    push(String, Map) on the CleverTapManager implementation (kept interface), and every
    concrete start(Context, ...) on the AppsFlyerLib subclass.
  - Hide Assistant tab / Hide Scam feed: the feature toggles read by exact key
    "featureCallAssistant" / "featureScamFeed" (exact-match filters; the keys are prefixes
    of other toggles). featureScamFeed is the master switch for the Scam Feed tab, menu
    entry, deep link and its notification worker.
  - Use SMS for verification codes: the OtpSmsApi selection branch (GOOGLE vs SMS) of an
    R8-merged Function0 lambda; only that branch is changed, the other 28 cases are not.
  - Disable ads: the ads module never reads Premium or NO_ADS (Enable Premium's NO_ADS is
    at most partial for ads). Banner/native: every void bind method of the kept
    ads.ui.AdsContainer / AdsContainerLight / AdsSwitchView that takes the banner holder,
    a native holder or AdLayoutTypeX sets the view GONE and returns; the holder types are
    read at patch time from AdsSwitchView's (holder, AdLayoutTypeX) method and the shared
    layout-config parameter. Full-screen: see the 2026-10-14 entry below. Rewarded ads
    (WhoViewedMeAdActivity, and the rewarded flow through AdInterstitialActivity) are left
    alone: they gate a feature.
  - Disable update prompts: the in-app update manager's suspend (Activity, UpdateTrigger,
    continuation) entry, scoped by its (Activity, UpdateTrigger)CompletableFuture sibling,
    returns Boolean.FALSE; every soft and HardUpgrade Play Core flow starts there. Also the
    app's own forced-update state getter (strings "forcedUpdate_updateType" and
    "forcedUpdate_appVersion", eak.a() here) returns UpdateType.NONE, so
    forcedupdate.ui.ForcedUpdateActivity never shows a REQUIRED or DISCONTINUED page.
    SimpleForceUpdateActivity is left alone: WizardActivity only starts it when a drawable
    is missing (broken install), not from the server state.
  - GmsCore support / Spoof signature: shared builders, launch activity
    ui.TruecallerInit.onCreate, original cert CN=truecaller (SHA-1 0ac1169a...1f25e31);
    androidx.credentials routing applies (onGetCredential tests isAvailableOnDevice(int)).
Server-side and not unlocked: Who viewed / searched for me data, Identify AI, cloud call
recording, fraud insurance, the verified badge, and phone verification (server-side Play
Integrity attestation; nothing here targets Play Integrity).
Ideas taken from the GPLv3 Paresh and bufferk Truecaller patches (anchors there were for
older builds and pinned obfuscated names). Rejected: pinning a6x/pol/myw/x5x/hqa/co70/es7/
nk00 names; AttributesDTO.<init>(Z) (Gson-built, nothing outside the DTO reads isPremium in
this build); returning SMS at offset 0 of the OtpSmsApi lambda (it would break every other
merged case).

Re-verified 2026-10-14 against 26.39.6 (smoke test + jadx/smali review, not runtime-tested)
for user reports #52/#54 and request #53:
  - Enable Premium: (PremiumFeature, Z)Z now falls through to the stock check for
    CALL_ASSISTANT and FAMILY_SHARING (kept enum constants; both server-backed, and a
    forced Call Assistant let "Assistant"-handled spam calls ring through). The premium
    status sync writer (Object return, 2 params, strings "premiumHadPremiumBefore" +
    "entitledCatalogItemIds", only i3x.e here) returns kotlin.Unit (singleton field found by
    type) at once, the equivalent of the reference "SavePremiumState": its
    PremiumStatusUpdate event treated the forced isPremium plus the server's "expired" as a
    lost subscription, which reset Max spam protection to Basic, the premium blocking
    options and the call blocking method, re-enabled ads and posted "subscription expired".
  - Disable ads: interstitials are gated at the source, the ()Z check that reads exactly
    "featureInterstitialAd" (krk.e here) -> false, so placements run the user's action at
    once; finishing AdInterstitialActivity / AdRouterInterstitialActivity dropped Click to
    WhatsApp, block, details, pay and rewarded callbacks and was removed. Only
    AdAppOpeningActivity (a loading screen without a pending action, reached only from the
    gated flow) still finishes after super.onCreate.
  - Hide Premium tab / Hide Blocking tab (opt-in): the bottom bar builder ((SparseIntArray)V
    reading BottomBarButtonType.CALLS / MESSAGES, then a static ([Object)List filterNotNull
    and CollectionsKt (Iterable, I)List take) calls a new static helper per patch on the tab
    array right before filterNotNull; it nulls PREMIUM, or BLOCKING and
    FAMILY_PROTECTION_CONFIG (both labelled "Blocking"), read through the tab base class's
    BottomBarButtonType getter. Calls and Messages always stay; selecting a hidden tab
    (deep links, upsells) is a no-op in NavigationBarView.setSelectedItemId.
  - Hide family button / Restore classic call log (opt-in; the latter experimental): the
    central toggle resolver (String, FeatureState)Z that calls SharedPreferences.getBoolean
    (twins with the same signature do not) returns false for "featureFamilyProtect" /
    "featureCallLogRevamp", via a shared key -> value override helper.
  Emulator 2026-10-14 (logged out): stock, the default patches, and the default patches plus
  the four new opt-in ones all install, run onboarding and survive 3 cold starts with no
  crash. Everything past onboarding needs SMS registration, so the premium-sync fix, the
  interstitial change, the hidden tabs, the family button and the classic call log were NOT
  checked at runtime (smoke test + CLI disassembly only).

2026-10-14: updated to 26.40.5 (versionCode 2640005, merged APKMirror bundle, signer
CN=truecaller SHA-1 0ac1169a...1f25e31 as above); anchors unchanged in shape and
uniqueness, only R8 names moved: premium store qbx (W tier, Z isPremium, Y grace sibling),
feature status jb9.c0, isFeatureAvailable a4x.c, sync writer x8x.e (still ends with the
PremiumStatusUpdate event), PremiumState obx, worker Results o9q/m9q, toggle resolver fho.a
(twins ezj.a / liq.a do not call getBoolean), interstitial gate cvk.e, Call Assistant su7.c,
Scam Feed xq00.a, bottom bar builder cp6.g, update manager ybn, forced update qdk.a, OtpSmsApi
lambda dl70.invoke; kept classes (ads.ui views, AdAppOpeningActivity, AppStartTracker,
CleverTapManager, AppsFlyerLib, TruecallerInit, PremiumFeature CALL_ASSISTANT /
FAMILY_SHARING, BottomBarButtonType PREMIUM / BLOCKING / FAMILY_PROTECTION_CONFIG) unchanged.
New in 26.40.5: a MessageList ad unit (AdPlacement MessageScreen.MessageList, business inbox
list ads via ListAdConfig). It is an Ads V2 (Compose) placement, covered by Disable ads step 4
below, not by the bind hooks; not checked at runtime.

2026-10-14: GmsCore support no longer offers the Clone package name (#50): the main provider
authority is exactly "com.truecaller", the dex hard-codes content://com.truecaller, and the
com.truecaller.account type clashes, so a clone cannot install next to stock.

2026-10-18: GmsCore support and Spoof signature are on by default (owner): Google sign-in,
Drive backup and push need them on a re-signed build.

2026-10-18 (#52/#53, 26.40.5; smoke test + CLI disassembly with the default set + Hide business
  media, no -f, all Applied):
  - Disable ads overrides "featureAdsOnOfferHub" off in the resolver: no "Recommended Offers"
    row (OfferHubActivity, ads-router offer feed) and no offer hub deep link.
  - Hide business media (opt-in): the BusinessDetailsModel constructor (toString prefix
    "BusinessDetailsModel(description=" + ", brandMedia=") gets a new empty ArrayList as
    brandMedia; the static BusinessDetailsScreen (strings "BusinessDetailsScreen" +
    "BusinessDesTitle") clears its Function2 video thumbnail slot. Verified campaign cards: 7
    toggles off (featureBizVerifiedCampaigns, ...ForOutgoingCalls, ...InRevampedInCallUi,
    ...sCarouselACS, ...sDetailsView, ...sCarouselDetailsView, ...sDV3), because each surface
    ORs its own toggle with the master. featureBizPACSFeaturesRevamp can still enqueue a
    campaign prefetch (no display). Message ID campaigns are left alone.
  - Disable telemetry: every getBoolean("featureCleverTap") outside com.truecaller.qa reads
    false (SDK init, second gate, CRM push handler, CleverTapRefreshWorkAction). Firebase in
    bytecode, not the manifest: the measurement config's Boolean get(String) answers TRUE for
    firebase_analytics_collection_deactivated and FALSE for
    google_analytics_adid_collection_enabled; the Crashlytics arbiter (key + "Crashlytics
    automatic data collection ") ()Z getters return false; the Sessions manifest override
    returns FALSE.
  - tagging5 (GET /v1/tags, the caller-ID tag catalogue) is not ads and stays.
  - Backup (Google Drive via Google sign-in) has no client-side fix: it needs GmsCore support
    and MicroG RE.
  - Restore classic call log (experimental, opt-in) also keeps the classic list's swipe actions
    (right = call, left = SMS): the classic lists' shared RecyclerView setup (the one ()V method
    calling addOnItemTouchListener -> addItemDecoration -> setItemAnimator -> setHasFixedSize in
    that order) attached the swipe helper (checked by its "ItemEvent.SWIPE_START" event) only
    while "featureFavouriteContacts" was off; the read's result is forced to 0 before its
    if-nez. The toggle itself is not overridden, so the Favourites UI is unchanged. The
    redesigned (Compose) call log has no row swipe in stock 26.40.5 (its swipe-to-delete is
    coded but switched off), which explains the user report; not runtime-tested.
  - Rule 12 (GmsCore support, default on): 5 strings lose their surrounding quotes and
    string/Dismiss + string/dismiss come back as string_0x7f14030a / string_0x7f140dc9 (same
    IDs, no by-name lookup found); no control characters lost.

2026-10-19 (issue list; smoke test, not runtime-tested): Enable Premium step 4 - the
(PremiumFeature, Z)Z availability check now returns false at once for CALL_ASSISTANT and
FAMILY_SHARING instead of falling through to the stock check: with the premium state
forced, the stock check offered both as unlocked even though Truecaller's servers do not
back them (and a forced Call Assistant would let "Assistant"-handled spam calls ring
through). The stock check (with the server's kill-switch list) stays below the early
returns, unreached.

2026-10-14 (#53, 26.40.5, smoke test only, not runtime-tested):
  - Disable ads step 4: the call log's "Truecaller Premium / Upgrade for an ad-free
    experience" row is the Ads V2 call log list slot (AdPlacement CallLogScreen.ClList) drawing
    its AdPlaceholderType.Premium backfill when no ad fills it; the ads module ignores Premium.
    The Ads V2 placement check (Object return, (AdPlacement, continuation), exact string
    "featureAdsV2OnClList", ar0.a here) returns Boolean.FALSE at once. All its callers (call log
    list slot and ad positions, call log promo, message list, details view, caller ID, in-call,
    PACS) then lay out and load nothing. The global Ads V2 switch (ar0.c) is left alone.
  - Hide Messages tab (opt-in): hideBottomBarTabs now refuses only CALLS. The builder class's
    "default_tab_on_launch" getter (()BottomBarButtonType) returns CALLS; its selectTab
    ((BottomBarButtonType, Z)V calling setSelectedItemId) swaps MESSAGES for CALLS, so the
    launch tab, SMS notification / deep-link intents (ARG_FRAGMENT_ORDINAL) and the back
    button land on Calls (selecting a missing tab on a fresh start left the screen empty, and
    back kept "returning" to the old default). A new helper after the builder's
    check-cast to BottomBarView (kept) collapses the bar with fewer than two tabs (see below).

2026-10-16 (#61, 26.40.5; smoke test + CLI decompile check with the reporter's 14 patches, all
  Applied; not runtime-tested, because the Calls screen needs SMS registration): Hide Messages tab
  no longer sets the bar GONE. TruecallerInit is edge to edge and only the bar (Material
  BottomNavigationView inset listener, bottom padding += nav bar inset) pads for the navigation
  bar; the coordinator with the Calls pill and FAB ends at the bar's top (barrier), so a GONE
  bar put them behind 3-button navigation. The helper keeps the bar VISIBLE, sets its children
  (the tab menu) GONE and its minimum height to 0, saved in a new public Integer field on
  BottomBarView (morpheSavedMinHeight) and restored when two or more tabs come back.

2026-10-14 (#52, 26.40.5, smoke test + CLI disassembly, not runtime-tested): Fix T9 contact search
  (opt-in) clones the static RefreshT9MappingWorker helper ((Context)V with "RefreshT9MappingWorker.RebuildAll",
  w6j.f here) as public morpheRefreshT9Incremental with Boolean.FALSE, called right after super.onCreate in
  TruecallerInit; the unique job uses ExistingWorkPolicy.REPLACE, so launches do not stack.

2026-10-14 (#53, 26.40.5, smoke test + CLI disassembly, not runtime-tested): Hide Premium tab also hides the
  Settings "Premium" row, and Hide Wear OS settings hides "Truecaller for Wear OS": every
  CategoriesSettingsState constructor (a7a here, found by its toString prefix) stores false for
  isPremiumItemVisible / isWatchItemVisible (fields mapped through toString's outlined append order).

2026-10-15 (#53, 26.40.5; smoke test + CLI decompile check; emulator: 2 logged-out cold starts,
  no crash, no GMA init error; the Contacts-tab row and logged-in ad traffic were NOT checked at
  runtime because Truecaller needs SMS registration): Disable ads step 5 forces the
  master "ads allowed" check ()Z (strings "qaForceAds" + "adsDisabledUntil", static kt50.Y here,
  inlined AdsAvailability.shouldShowAds) to false; step 6 overrides four toggles in the resolver
  (fho.a): "featureAdsOptimisationOnListView" on (contacts yoc.<init> and classic call log g68.F
  then ask kt50.Y instead of always adding the "Explore Truecaller Premium" slot),
  "featureAdsRestrictCampaignProcessing" on (a30.a/b return null: no ads-segment-profile keywords
  or launch prefetch), "featureConfigManagementSystem" off (no ads-config-engine sync) and
  "featureEnableOfflineAds" off (no ads-router offline ads sync). All four keys are exact
  const-strings read through fho.a. tagging5 (caller ID tags) is left alone. With kt50.Y false,
  rewarded ads are off too (owner decision) and p10 skips GAM init when
  featureDisableGamInitForPremium is on; the ad load paths still start GAM themselves.

2026-10-19 (26.40.5; smoke test + CLI disassembly with the default set, no -f, all Applied;
  not runtime-tested): Disable contact upload (default on).
  - The two methods that hold the selection "data_type = ? AND data_phonebook_id NOT NULL AND
    data8 = ?" and pass it to ContentResolver.query (the FetchImContactsWorkAction branch of
    jc.a, messenger GetUsers lookup; ContactsPremiumStatusFetchWorkAction z5s.p, Premium
    presence lookup) now query with " AND 0" appended, so they read no numbers. The patch
    requires exactly 2. With no numbers, jc returns Success (o9q) and z5s.p returns Unit,
    which its work action (x6c) turns into Success, so WorkManager does not retry.
  - "featureCallAssistantNumberSync" off in the resolver (fho.a): the should-sync check
    (wv7.d) is false and the work action returns Success before wv7.c builds the
    SetWhitelistNumbersRequestDto (api/v1/users/setWhitelistNumbers). The patch fails if the
    DTO class or a resolver read of the key is gone.
  - "featureContactEditorNameSuggestion" off: NameSuggestion.isVisible is false, the editor
    hides the checkbox, and both save paths (lec, z20) enqueue the upload only when it is
    visible and checked. MOBILE_CLIENT and SURVEY suggestions, local contacts, T9, caller ID
    (/v2/search, /v2/bulk), backup and PhonebookSyncWorker are untouched.

2026-10-22: updated to 26.41.5 (versionCode 2641005, signer CN=truecaller SHA-1
0ac1169a...1f25e31 as above; replaces 26.40.5). All 36 existing fingerprints resolve with the
real matcher (33 unique, 3 multi-match by design); the toggle resolver is lmo.a now. Four new
patches, all toggle overrides at the start of a resolver, each key first required to be read
there (the patch fails otherwise). Verified by TruecallerSmokeTest, FingerprintProbe (all
37 fingerprints resolve) and a CLI decompile check (all 22 patches Applied without -f; the
Internal resolver starts with 32 key blocks, the Firebase one with 1; 378 changed methods,
all explained). Emulator: cold start of stock and patched to the registration screen, no
crash; the new patches' effects were not observed, because the Calls, after-call and home UI
need SMS registration, which the emulator cannot do. Without MicroG RE, GmsCore support makes
"Get started" fail with "Age verification failed" (stock reaches the dialer-role prompt).
(Cause corrected 2026-12-14: Spoof signature exposes a Remote Config age check; see the 2026-12-14 note below.)
  - Disable auto-launch (default on): "featureAutoAppLaunchPassive" off. That server
    experiment opens the app (VIEW deep link, FLAG_ACTIVITY_NEW_TASK) while the screen is off
    for passive users after N inactive days; off keeps everyone in the control group.
  - Disable nags (default on), off: featureDefaultDialerInterstitial,
    featureDefaultDialerPermanentSpace, featureNotificationsPermissionBanner (3 reads),
    featureDOOABanner, featureDisableBatteryOptimizationBanner,
    featurePeriodicallyCheckPermissions, featureRatingsAndReviewsSurveys,
    featureBlockSurveyFlow, featureFeedbackSurvey (Family Protection). featureReduceValueForNonDd
    is deliberately left out.
  - Hide promotions (default on), off: featurePersonalSafetyPromo (Guardians home promo),
    featureAcsWhoViewedMeBanner (after-call upsell banner), featureReferralNavDrawer,
    featureRedeemPromo (1 read with the key right before the call, 2 with the const-string
    hoisted; the read check needs one). Left out: featurePersonalSafetyMenuItem and
    featureTruecallerNewsMenuItem (catalogue only, 0 reads) and featureChatWithZipZipMenuItem
    (the Help "Chat with us" support row, not a promotion). The Firebase experiment toggle
    "DisableWVMNotifications_65487" reads TRUE in the Firebase resolver ((String,
    FeatureState)Z with an invoke-interface (String, Z)Z and no SharedPreferences reference;
    h4k.a here), so the Who-viewed-me notification check (ux90.k) bails out. A new experiment
    suffix fails the patch.
  - Hide after-call screen for contacts (opt-in, owner decision: the after-call screen never
    shows for phonebook contacts on incoming or outgoing calls): featureShowACSAllIncoming and
    featureShowACSAllOutgoing off (4 reads each). The ACS rules (gl.b here) show it for a
    phonebook contact only when the user's afterCallForPbContacts AND the matching toggle are
    on, so contacts lose it even with that setting on. Missed calls, unknown numbers and the
    user's prefs (afterCall, afterCallForPbContacts, afterCallForNonPbContacts) are untouched;
    no pref is written.

2026-10-23 (#71, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 3 new fingerprints
  OK-unique; NOT runtime-tested, the call log needs SMS registration): Show caller number in
  call log (opt-in, owner-approved). The revamped call log's row mapper ((List) public, kept
  CallLogHistoryItem.HistoryEntry enum reads ContextAction SAVE_CONTACT -> Name UNKNOWN ->
  SubtitleLabel RECORDING -> WHATSAPP_VIDEO in that order; b98.G here) builds each row with one
  invoke-direct/range HistoryEntry.<init>. Fields come from the toString labels
  ("CallLogHistoryEntryData(primaryHistoryEventId=" / "HistoryEntry(id=" prefixes, replayed
  append order through the outlined helpers; phonebookId J, normalisedNumber, countryCode,
  name, spamScoreLabel, blockReasonLabel String, isSpam, isBlocked Z) and the row constructor's
  stores; the mapper must pass the model's normalisedNumber as the row's. At the join of the
  subtitle label branches (first two instructions write two free registers, checked) a new
  static morpheCallLogSubtitle(entry, label) on the mapper's class replaces the label: for
  phonebookId 0, not blocked, non-blank name and number, the number (PhoneNumberUtils
  formatNumber with the upper-cased countryCode when it is two letters, else E.164), after
  " · " when there is a text label (the (String) label class whose superclass is the
  subtitle type and whose toString prints "Text(text="). Owner decision: resource labels
  (recording, video, WhatsApp, screening, voicemail) stay as they are, without the number.
  An Exception in the helper keeps the stock label. Only the revamped call log uses this
  mapper; "Restore classic call log" shows the classic list instead.

2026-10-23 (#77, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 3 new fingerprints
  OK-unique; NOT runtime-tested, the Premium tab needs SMS registration): Enable Premium crashed
  the app on opening the Premium tab. Cause: the tab's view model (PremiumUserTabPaywallViewModel,
  amx here) picks its screen in a suspend state chooser (amx.L) that reads isPremium (forced true
  by step 2), then the "isSubscriptionOnHoldOrPaused" pref and a PremiumLaunchContext.Static
  constant; premium and not paused built the Entitled state (toString "Entitled(subscriptionFetchResult="),
  whose subscription management view model expects a real purchase and threw in an unhandled
  viewModelScope launch on the server's FREE data. Fix (owner's choice), Enable Premium step 8:
  only in that chooser (strings "isSubscriptionOnHoldOrPaused" + an sget of the kept
  PremiumLaunchContext$Static; the patch also requires it to build the Entitled and the Paywall
  ("Paywall(subscriptionFetchResult=") states and to call the step 2 getter exactly once) the
  isPremium result is overwritten with false right after its move-result, so the tab builds the
  Paywall state (the plans) as on a stock free account. No other premium input decides the
  screen. All other isPremium readers keep the forced true. Side effect: a real subscriber who
  also enables Enable Premium sees the plans screen in the Premium tab instead of their
  subscription screen; managing the subscription in the Play Store still works.

2026-10-24 (#76, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 2 new fingerprints
  OK-unique; NOT runtime-tested, the call log needs SMS registration): Hide call log filters
  (opt-in, owner-approved). The revamped call log's filter row (chips plus the SIM selector) is
  one static Compose function (a050.e here; matched by the exact string "filtersStartPadding",
  static, void and its 11 parameter types); it returns at once, before its restart group, so it
  emits nothing in either mode (pinned, or the LazyColumn item "call_log_filters"). The selected
  filter is an in-memory StateFlow (initial NONE, reset to NONE by TruecallerInit.onCreate, never
  persisted; the SIM choice likewise), but the missed call / voicemail / assistant intent extras
  select a filter through one setter, which would leave the list filtered with no chips to undo
  it. That setter (ud8.f(FilterType) here, the (kept com.truecaller.calllog.api.FilterType)V
  call after "set_missed_filter" and FilterType.MISSED in TruecallerInit.onNewIntent; onCreate
  calls the same one) now always selects NONE, the value behind the All chip.

2026-10-26 (#90, 26.41.5; TruecallerSmokeTest + CLI decompile check, exactly these 2 methods
  change; emulator: 2 cold starts with both + Disable ads/telemetry/Enable Premium, no crash or
  linkage error; the rows themselves NOT runtime-tested, the call log and inbox need SMS
  registration; with Restore classic call log the revamped builder is not used): Hide
  frequently called contacts and Hide important senders (both opt-in). Both screens are Compose LazyColumns built in R8-merged Function1
  lambdas (invoke(Object)Object), which add each optional item as a const-string key passed to
  a static void item helper behind a branch that jumps past it. Anchors are the exact item keys:
  "frequent_contacts_id" (qh8 here; if-eqz on the row's show flag) and
  "important-senders-header" (c67 here; if-lt on importantSenders.size() against 6, the list
  read from the BusinessHomeScreenState field that its toString prints after
  ", importantSenders="). The shared skipLazyListItem inserts "goto <guard target>" right
  before the guard; it checks the key is loaded once, the guard is the nearest branch after
  the previous item that jumps past the item helper call without skipping the next item, and
  nothing else jumps into the item. The Categories row, the section titles (kc4.A here) and
  Recents are untouched.

2026-11-02 (#98): updated to 26.42.5 (versionCode 2642005, owner-supplied APKCube .apks merged
  with APKEditor, arm64; signer CN=truecaller, cert SHA-256 7712b5f2...4913ae as pinned). 26.42.5
  added a local override read (a SharedPreferences contains(key) + getBoolean(key) behind a
  flag check) to all three (String, FeatureState)Z resolvers (doo.a SharedPreferences store,
  f5k.a Firebase experiments, rpq.a default only), so the old "reads SharedPreferences" /
  "never touches SharedPreferences" split matched three and zero methods and Hide promotions
  failed on FirebaseFeatureToggleResolverFingerprint. The keys did not move (every overridden
  key is read through the same store as in 26.41.5). FeatureToggleResolverFingerprint now
  matches every concrete (String, FeatureState)Z method and every override goes into each
  resolver; requireFeatureToggleRead accepts a read through any of them.

2026-11-02 (#114, 26.42.5; TruecallerSmokeTest + CLI disassembly, NOT runtime-tested: the
  incoming call screen needs a real call): Swap call answer and decline buttons (opt-in). The
  incoming call buttons composable (iis.d here; the only static void method loading both test
  tags "rejectCallButton" and "answerCallButton") places both swipe buttons in one Box with
  the same alignment and moves them sideways with offset(x = -/+ width / 3.5). The x of the
  (Float, Float, Int, Modifier)Modifier offset call right before each tag is negated, so answer
  sits left and decline right. Each button is dragged in any direction (progress is the drag
  distance), so the gesture does not depend on the side. The PiP actions are not changed.

2026-11-02 (#113, 26.42.5; TruecallerSmokeTest + CLI without -f with all 28 patches + apkanalyzer
  disassembly of hk8/h09/tb6 invoke; patched cold start reached WizardActivity with no
  VerifyError and `cmd package compile -m verify` passed; the haptics themselves NOT
  runtime-tested, they need a real incoming call): Disable call button haptics (opt-in), three
  sources. 1) Completion: each call UI action handler dispatches new p89(CallUIHaptic.X) to
  m89.b and then reports an analytics enum; the dispatch is removed in the handlers that report
  ACCEPT or REJECT of CallUIActions, CallUIDetailsViewAction or CallUIPipActions (6 sites in
  hk8/h09, found by walking back from the enum read to the CallUIHaptic read on the same
  straight-line path; CONFIRM/REJECT must match). HANGUP and KEYPAD_END_CALL keep the same REJECT
  haptic. 2) Drag start and 3) drag vibration live in the R8-merged Function1 lambda (tb6 here)
  that the incoming call composable passes as the function references
  "onCallUiSwipeButtonDraggingStateChanged" / "onDraggingProgressChanged" (the last constructor
  argument is the switch case): the CallUIHaptic.CLICK dispatch behind "state != IDLE" is
  removed, and the progress is set to 0 right before its cmpg-float against 0.1f, so the
  handler always takes the stop path (j99.a, Vibrator.cancel) and never starts the looping
  one-shot.

2026-11-02 (#116, 26.42.5; TruecallerSmokeTest + CLI without -f + emulator with Truecaller
  holding the dialer role: the patched heads-up shows Answer left / Decline right and the left
  button answers; stock shows Decline left): Swap call answer and decline buttons now
  also swaps them in the incoming call notification. The builder (m5m.x here; the only static
  void method with "incoming_calls", "Answer" and "Decline") asks a ()Z check (sy8.a: SDK 31+,
  Firebase experiment "featureCallStyleNotifications_44143", maker/device not excluded) whether
  to build Notification.CallStyle.forIncomingCall (ry8) or its own RemoteViews class (itd).
  CallStyle fixes decline first with red/green styling, so it cannot be swapped; the reporter's
  screenshot shows that style. The check's result is forced false right after its move-result
  (the patch requires the false path to build a class whose constructor inflates RemoteViews),
  and a resource part moves @id/button_answer in front of @id/button_decline in
  res/layout/notification_call_incoming.xml (icon row, also inside the Android 12 big layout)
  and notification_call_incoming_big.xml (older text-button layout), swapping their
  layout_margin* attributes so the spacing stays. Intents are bound by id, so label, colour and
  action move together. Side effect: users who had the system call style get Truecaller's own
  notification design; the ongoing call notification is unchanged.
  #115 (Disable splash screen): not implemented. TruecallerInit's theme
  (Theme.Truecaller.Splash: windowSplashScreenBackground + BrandingImage on v31, a windowBackground
  drawable before) only styles the system starting window; tje.U setTheme()s the real theme
  before super.onCreate, and there is no SplashScreen API, keep-on-screen condition, pre-draw hold
  or timed splash activity. The Lottie "Page_SplashScreen" is a one-time onboarding wizard page.

- 2026-11-02 (26.42.5): "Patch settings" (default on; named "Heval Controls" until the
  2026-11-03 UI rename) with 12 runtime switches. Entry: a "Patch settings" row after Help on
  the main Settings screen, added by
  extensions/truecaller HevalControlsEntry.addRow(root) right after super.onViewCreated in
  CategoriesFragment.onViewCreated (kept class name + "Missing required view with ID: "; the
  row finds Help/About by the resource entry names item_help/item_about and copies Help's
  style). Converted (Manager name, description and default unchanged; each switch defaults
  on): Hide promotions, Disable nags, Disable auto-launch, Hide after-call screen for
  contacts and Hide family button (each toggle override gets the feature gate between the key
  match and the forced value, in all three resolvers); Hide business media (the toggles, a
  gate at the screen's entry, and morpheBrandMedia(list) on the model class because its
  constructor has no local register); Disable update prompts, Hide Assistant tab and Hide
  Scam feed (gate at index 0); Hide Blocking tab, Show caller number in call log and Fix T9
  contact search (stock path at index 0 of their own generated helper). Off = stock code
  path. Verified: smoke test (gate shapes, registry, manifest, entry call), CLI without -f
  (all 20 patches applied), apkanalyzer smali of onViewCreated, doo.a, the tabs helper and
  morpheBrandMedia, aapt2 manifest (provider exported=false initOrder=1000, activity
  exported=false) and string values (identical to a GmsCore-only build). Emulator (7756584):
  2 clean cold starts, InitProvider ran, the settings screen (opened directly) lists the 12
  switches with 6 Restart badges, a toggle persists, Pause all and Reset work. The Settings
  row itself needs a phone-verified account, so it is checked in bytecode only.
  The host is a hard dependency of the 12 converted patches (featurePatch dependsOn it): if
  the Settings entry anchor (CategoriesFragmentViewCreatedFingerprint) drifts, all 12 fail
  loudly, not only "Patch settings" - accepted, the target is pinned. Root Mount: the host is
  available there too (it was UNAVAILABLE, which would have taken the 12 patches away); mount
  keeps the stock manifest, so InitProvider/HevalControlsActivity are not registered, the
  engine starts lazily on the first hook, the crash guard stays off, and HevalControlsEntry
  skips its row when getActivityInfo finds no activity (features stay at their defaults).
  Rule 12 (2026-11-02): the string baseline above was GmsCore-only, so a build with ONLY
  "Patch settings" + "Disable nags" (CLI without -f, both applied) was diffed against stock:
  the aapt2 string pool is byte-identical; the only table change is 36 entry names of
  case-colliding pairs renamed to <type>_0x<id> (17 id pairs such as toolbar/toolBar,
  standard/STANDARD, plus string/dismiss + string/Dismiss), values unchanged. A GmsCore-only
  build renames exactly the same 36 entries, so it is the shared re-encode, not this patch;
  item_help/item_about keep their names.

- 2026-11-03 (26.42.5): Heval Controls phase 2, 8 more runtime switches (20 in total; Manager
  name, description and default unchanged, each switch defaults on, off = stock code path):
  Hide Messages tab (its tabs helper, the default tab getter and selectTab gated at index 0,
  and morpheShowBottomBarWithTwoTabs returns at once while off unless this process collapsed
  the bar, which it then restores) and Hide Premium tab (its tabs helper, and the Settings
  state stores isPremiumItemVisible through a (Z)Z helper r8a.morpheHide_isPremiumItemVisible)
  - both restart; Restore classic call log (gated toggle override, swipe guard through
  z78.morpheClassicCallLogSwipe(Z)Z; restart); Hide call log filters (gate at index 0 of the
  row composable g660.c and of the filter setter td8.f; restart, so an open call log screen is
  not flipped mid-composition); Hide frequently called contacts and Hide important senders
  (skipLazyListItem now emits "if-nez isEnabled, :skip_item" before the stock guard, scratch
  register from findFreeRegister: v3 in ph8.invoke, v15 in b67.invoke); Disable call button
  haptics (each answer/decline and drag-start dispatch is kept and jumped over while on, the
  drag progress goes through tb6.morpheCallButtonDragProgress(F)F); Swap call answer and
  decline buttons (offset x through iis.morpheSwapCallButtonOffset(F)F, the call style check
  through m5m.morpheSwapCallButtonsCallStyle(Z)Z). The notification layouts are no longer
  edited in place (supersedes the 2026-11-02 #116 resource note): the resource part adds
  <name>_heval_swapped copies of the 9 notification_call_incoming* layouts (the 2 button
  layouts swapped, the 7 including layouts include the swapped copies) and leaves the stock
  files untouched; the patcher assigns the new ids at encode time (0x7f0d0ae6..0aee here), so
  itd.<init> passes each of its 6 RemoteViews layout constants (checked against
  resourceId(LAYOUT, name)) through extensions/truecaller SwapCallButtons.layout(I)I, which
  answers getIdentifier(<entry name>_heval_swapped) while on and the stock id while off.
  Verified: TruecallerSmokeTest (registry of 20, every gate/skip/helper shape, stock and copy
  layouts), HevalControlsTest (skip gate, value helper), CLI without -f (defaults + all 20
  features applied), apkanalyzer smali of every site above, aapt2 resource table (9 new
  layouts, stock ids unchanged) and xmltree (stock layouts decline-first, copies answer-first,
  copy includes point at the copies). 2026-11-03 emulator (patched build of the release batch, stock control): the Patch settings screen lists all 20 switches and a toggle is stored.

2026-11-03 (#116 follow-up, 26.42.5; TruecallerSmokeTest + CLI without -f + aapt2 xmltree,
  emulator 2026-11-03: Answer left and Decline right fully inside the card at font scale 1.0 and 1.3, stock order with the switch off): with Swap call answer and decline buttons on, the Android 12+ heads-up
  clipped the bottom of Truecaller's text buttons (the system caps a decorated custom view at
  136dp, 96dp of content; notification_call_incoming_big needs ~95dp). In the
  notification_call_incoming_big_heval_swapped copy only, the button row's marginTop is 8dp
  (stock 16dp), it gets marginBottom 8dp (stock none) and its three buttons are 40dp high
  (stock @dimen/notification_call_button_big_height, 44dp, a dimen left untouched): ~91dp.
  The stock layouts and the collapsed copy (44dp icon buttons, within its 48dp) are unchanged.

2026-11-03 (#120, 26.42.5; TruecallerSmokeTest + CLI without -f + apkanalyzer smali, NOT run
  on a device: the profile menu needs a registered account): "Hide profile menu items"
  (opt-in) registers five Patch settings switches, all off by default, in "Profile menu". The
  menu (UsersHomeActivity) keeps only MenuItemUiState rows with isVisible; each of its
  constructors (toString "MenuItemUiState(item=", zrr) passes (item, isVisible) through
  zrr.morpheProfileRowVisible, which answers false for the kept MenuItem constants
  ANDROID_WATCH / INVITE_FRIENDS / CONNECT_WITH_US / HELP while their switch is on.
  MenuItemsViewState ("MenuItemsViewState(groups=", esr) drops empty groups through
  esr.morpheDropEmptyProfileGroups while any row switch is on, so no section divider is left.
  The Premium banner is the "Enabled(iconRes=" row state (fmj) titled
  usershome_premium_section_premium_member / _upgrade_to_premium (ids via resourceId; a
  builder of fmj with each id must exist): every static renderer whose first parameter is the
  row state interface (gmj) and that tests for fmj (svy.f) starts with
  fmj.morpheHidePremiumBanner, which returns the "Disabled" object (emj) instead. The Settings
  Wear OS row stays with "Hide Wear OS settings"; the featurePromptWearApp toggle is untouched.

2026-11-04: updated to version 26.43.5 (versionCode 2643005; APKMirror arm64-v8a +
  armeabi-v7a bundle merged with APKEditor, same CN=truecaller cert 7712b5f2...13ae). Two
  patches needed a fix, the rest apply unchanged:
  - Disable call button haptics: R8 outlined the onDraggingProgressChanged case of the merged
    function reference lambda (pc6) into a private b(Object)Object, so the case is now only
    invoke-direct {this, arg}, b; move-result-object; return-object. The case lookup follows
    such a delegate to a method of the lambda itself and searches its body for the 0.1f
    compare (anchors unchanged: the kept handler name, the function reference constructor
    shape and the 0.1f float compare).
  - Hide business media: BusinessDetailsModel (a57) gained a trailing contactId (Long), so the
    constructor is matched by its six leading parameters (exactly one must match); brandMedia
    is still p6.
  Verified: TruecallerSmokeTest and HevalControlsTest (18) pass; the CLI without -f applies
  all 30 Truecaller patches; apkanalyzer shows pc6.b's progress going through
  morpheCallButtonDragProgress(F)F before cmpg-float, a57.<init> starting with
  morpheBrandMedia(p6), the same overrides (26 gated) in all three resolvers (nso.a, s8k.a,
  zuq.a), CategoriesFragment.onViewCreated calling HevalControlsEntry, 6 SwapCallButtons.layout
  calls in bwd.<init>, and the profile menu helpers on jxr / oxr / opj (called from o6z.f).
  Rule 12: all 307,364 string values are identical to stock; the only table changes are the
  same 36 case-collision renames as before and the 9 _heval_swapped layouts. Not run on a
  device (owner tests on the phone after the pre-release).

2026-11-05 (#126): "Hide poor network warning" (opt-in Patch settings switch
  truecaller.hide_poor_network_warning). The call-UI tooltip mapper's SIGNAL branch (the only
  method that passes CallUITooltipViewModel$Type.SIGNAL to a tooltip constructor, 26.43.5
  Lwb9->invokeSuspend) now returns the same no-tooltip object it already returns for another
  state (Ljb9.a) while the switch is on; the call is untouched. The state class is
  R8-renamed, so the patch anchors on Type.SIGNAL and the constructor shape. Smoke test + CLI
  without -f + apkanalyzer verified; no runtime call is possible on the emulator.

2026-11-05 (#125): "Turn off Ad Campaign Analytics" (opt-in). Privacy Center's
  biz_privacy_vc_events preference is read with a true fallback in three places (the settings
  row state, the verified-campaign clickstream gate and the carousel clickstream gate); the
  patch passes false as the fallback of each read, so the toggle starts off and stays
  user-changeable (the putBoolean writer is untouched). Smoke test verified.

2026-11-06 (#125 follow-up, "Privacy tab"): "Privacy defaults" adds five switches under a new
Privacy category that force the privacy-preserving fallback of the Privacy Center toggles:
availability_disabled -> true, showProfileViewNotifications / fraudMessageLoggingOptIn /
supernovaOptIn / verifiedBusinessCallLogsOptIn -> false. Each switch gates every boolean read
of its key (the generic getBoolean(settings, key, fallback) helper and plain
SharedPreferences.getBoolean(String, boolean); the putBoolean writers are untouched), so a
stored choice still wins. The two "profiles privately" toggles have no local preference key
and are not covered. Smoke test asserts a gate on every read of the five keys; CLI without -f
applied the patch and apkanalyzer shows the gate in dh.b.

2026-11-07 (audit fix): Privacy defaults matched every boolean read whose key register had the
same number, so unrelated reads were gated (m53.d backup_enabled / blockCallNotification,
ay5.c and fhj.b featureAvailability), and it used the shared fallback register as its gate
scratch, changing later reads and Privacy Center state (mfi.c u4y.y/F, i5y) even with the switch
off. Now each key gates only the first read after its load, the fallback goes through a
per-switch (Z)Z helper and the register is restored after the read (overrideFallback: the
literal again, or a saved free local). "Don't share fraud messages" was dropped: every read
already falls back to false. Turn off Ad Campaign Analytics uses the same restore (its zero
reached mfi.c's move/from16 v16, v8). Smoke test + CLI without -f; the patched m53.d/ay5.c/mfi.c
were disassembled: only the privacy reads carry a helper.

2026-11-07 (#134): "Show caller number in call log" has a second switch, "Also for contacts"
(truecaller.show_caller_number_contacts, off by default): the subtitle helper skips its
phonebookId == 0 test while it is on, so saved contacts get the number after the label too.
A separate row for the number is not done (the row is one subtitle line). Smoke test only; the
revamped call log needs a registered account, so it was not seen on the emulator.

2026-11-06: "Block marketing notifications" (opt-in). Push types are dispatched by string:
FS_NEWS, EVENT_CHANGE, OPEN_RACE_STAGE, NEWS_ARTICLE, USER_DATA_SYNC and INFO; INFO is the
generic promotional push (URL + big picture). HandlerInfo.process is the only place that
posts it, so the switch gates it to return-void. Smoke test asserts the gate and the stock
body; CLI without -f applied it and apkanalyzer shows the gate. (The earlier "harness cannot
see this class" note was a stale bundle: a rebuilt bundle passes.)

2026-11-08 (26.43.5): Hide promotions also gates the per-context referral (String)Z gate
(anchored on "featureReferralNavigationDrawer" + "featureGoPro" + getBoolean), Disable nags adds
featureInvalidProfileNotification, new opt-in "Disable Who viewed me" (featureWhoViewedMe), and
Disable telemetry reads four first-party reporting toggles as off. Smoke test only; not run on a device.

2026-11-16 (26.44.6, issue #163): Hide promotions also gates FeedbackItemView$DisplaySource
.shouldShowShare() and .shouldShowInviteFriends() (kept names, plain enum methods, answer false),
so the "Share Truecaller with your friends" card above Search history goes; shouldShowFeedback
(rate us) stays stock. Smoke test + CLI checked; runtime NOT_RUN.

2026-11-18 (issue #167, written on 26.44.6, verified on 26.45.5): new "Hide surveys" (switch truecaller.hide_surveys, on by default,
  no restart). The surveys ("Did we show the right name?" and the like) come from the server with the
  contact (ContactSurveyEntity), so there is no text to anchor on. The patch makes the survey
  eligibility check (Z, (state, ContactSurveyEntity, SurveyConfig): frequency and per-number
  cooldown passed; matched by the two kept parameter types and the Z return, OK-unique in the
  probe; g740.O in 26.45.5) answer false. Its only callers are the survey start and the "has a
  survey" check (g740.e0),
  which the legacy details view fragment, the Compose survey view model and the block and
  after-call hosts use, so surveys stop in every context, not only on the details screen. The
  Compose details list still adds its Survey component (statically traced, not seen on a
  device). "Share this name with Truecaller?" is not in the APK's strings or resources, so
  it is taken to be a server survey; DetailsViewComponent.Feedback (resource "Suggest a better
  name") is untouched. Smoke test + CLI checked; runtime NOT_RUN.

2026-11-12: updated to 26.44.6 (versionCode 2644006, Google Play arm64 merged, same signer). Probe:
every fingerprint unique as before except the bottom bar builder, which no longer builds a tab
array: the tab list now comes from a new assembler call (isFamilyAdmin, MemberRole, three badge
counts, flag -> List), already cut to five tabs. The builder is matched by that call shape; the
Hide Premium / Blocking / Messages tab helpers now filter the finished list (a hidden tab no
longer lets a sixth one move up). Smoke test + CLI without -f; not run on a device.

2026-11-12 (#150): "Hide inbox cards" (opt-in Patch settings switch truecaller.hide_inbox_cards,
  no restart). The Messages inbox's LazyColumn builder (26.44.6 Le7d.invoke; matched by the
  "filteringMessagesBanner" key plus the BannerItem getFilterType / isCleared and ArrayList.isEmpty
  calls, OK-unique in the probe) checks isEmpty() on the banner list filtered by the current
  filter and isCleared() before the card carousel (item key 1111111); the skip gate sits right
  before that if-nez and jumps to its target. The other inbox banners are untouched. Smoke test +
  CLI without -f + apkanalyzer verified; not run on a device.

2026-11-14 (#158, 26.44.6): "Tap call history to call" (opt-in switch truecaller.tap_call_history_to_call,
  no restart). The revamped call log sends row events to one R8-merged Function1 dispatcher
  (Lpc6;->invoke). Its ItemClick case (type from the unique "ItemClick(id=" toString; the dispatcher
  is the invoke(Object)Object that does instance-of ItemClick and new-instance of a class printing
  "ViewProfile(normalisedNumber=", two classes print it) calls the view model's (String)Z selection
  check, then builds ViewProfile. The gate sits before the if-eqz on that result: while on and not
  selecting, it calls the view model's (String, Z)V call method (the call button's, matched by that
  shape plus the CallLogAction.CALLBACK read, unique) with (id, false) and jumps to the branch's
  selection path. Other events and selection mode stay stock. Smoke test + CLI without -f verified;
  not run on a device.

2026-11-18: updated to version 26.45.5 (versionCode 2645005). Source: APKMirror bundle (.apkm,
  arm64 + v7a splits) merged with APKEditor; signer unchanged (CN=truecaller, same SHA-256), so
  apkFileType stays APKM and the signatures hash is kept. Probe: every fingerprint as before except
  the call log filter row, which gained a selected FilterType (kept type) and a click lambda and
  now has 14 parameters (ya.e). Smoke test + CLI without -f (36 patches Applied); runtime NOT_RUN.

2026-11-24 (#181, 26.45.5): "Hide after-call screen for contacts" also covers the server-driven
  FullscreenAcsConfig (Firebase fullscreenAcsConfig_26137; kept class and getter names, class
  com.truecaller.incallui.utils.FullscreenAcsConfig). Its phonebook getters (Unlocked: IncomingAccept,
  IncomingDismiss, IncomingDismissNotification, Outgoing; Locked: IncomingAccept, IncomingDismiss,
  Outgoing) are the answer for a saved contact that the callers act on without ever reaching the
  rules the two featureShowACS* toggles gate. While the feature is on they answer FacsBehavior.DO_NOTHING
  through a static helper added to the config class (the getters have no free register). *PbMissed and
  the non-phonebook getters are untouched. Not covered: the WhatsApp after-call and the PACS
  reminder notifications (not traced). Smoke test + CLI without -f verified; runtime NOT_RUN.

2026-11-25 (#181, 26.45.5): the same feature now also counts a number that Android's contacts lookup
  finds as a saved contact, because Contact.k0() (a phonebook id on Truecaller's own store) is false
  for a contact saved without a country code. Found by shape and log text: the caller-ID rules method
  ("ACS for phonebook contacts is disabled or ACS for all incoming ..." log text, HistoryEvent,
  FilterMatch, Z, Z -> Z) and the FacsBehavior method (string afterCallForPbContacts + a
  FullscreenAcsConfig getter call). Three of the four Contact no-arg boolean tests (both in the rules method, the first in the behaviour method) get their result
  passed through a helper added to HistoryEvent at the join where the null-contact path meets it
  (rules: both tests; behaviour: the first, the isPhonebook flag); the helper calls the extension
  AfterCallSavedContacts.isSaved(normalizedNumber, rawNumber) (HistoryEvent fields found through its
  toString labels), which needs READ_CONTACTS. Verified: bytecode only (smoke test + CLI without -f);
  runtime NOT_RUN.

2026-11-27 (#181, 26.45.5): entry hook in the same rules method: HistoryEvent.morpheSuppressAcs (added;
  reads type/contact/normalizedNumber/rawNumber by toString labels, Contact test found in the rules)
  -> AfterCallSavedContacts.shouldSuppress returns false early for a saved contact; missed calls (type 3)
  only with the opt-in switch "Also hide after-call for missed calls from contacts". Log.d tag
  Morphe-Truecaller, no numbers. The default-dialer full-screen path (FullscreenAcsConfig getUnlockedPbMissed /
  getLockedPbMissed) answers DO_NOTHING through a second config helper only while both switches are on
  (AfterCallSavedContacts.hideMissedBehavior). On that default-dialer path the config picks its
  phonebook branch from Truecaller's own contact match only, so a contact found only by Android's
  lookup can still get the full-screen screen there. Verified: bytecode only; runtime NOT_RUN.

2026-11-27 (#153, 26.45.5): Disable nags also skips the call-log promo cards "Missed Call Notifications" and
  "Ring silent": the three cooldown reads (const-string key_missed_call_notif_promo_last_time x2 /
  key_dnd_promo_last_time x1 + (String)Z call + move-result, found by shape; the (String)V writers are left)
  pass their result through NagPromos.hideCooldownPromo. Bytecode only; runtime NOT_RUN.

2026-11-26 (#166, #153, 26.45.5): Disable nags also hides the Settings banner "Set Truecaller as your
  default caller ID app": the banner picker (the only method returning the kept BannerType enum; its
  first ()Z call before the CALLER_ID constant) asks a check of its own class (SDK 30+, CALL_SCREENING
  role available and not held) that now answers false behind the Disable nags gate, so the picker
  falls through to the other banners; role state and call handling are untouched. Hide promotions
  also overrides "featureVerifiedBusinessAwareness" and "featureBizPriorityCallAwareness" (the
  "Introducing Verified Business Caller ID" bottom sheet and its call log card) to off through the
  toggle resolvers. Verified: bytecode only (smoke test + CLI without -f); runtime NOT_RUN.

2026-11-26 (#187, 26.45.5): GmsCore support no longer rewrites the Google account type in the
  contact editor. The shared string rewrite turns every exact "com.google" into "app.revanced" ("app.morphe" since 2026-12-24), which
  made the editor's "Save to" list (AccountManager.getAccountsByType("com.google") in an
  ArrayList-returning no-arg method, uc.B) find no real Google account and broke its default-account
  mapper (the method comparing "phoneAccount" and "com.google", uc.D), so "Save to Google account"
  vanished and saving could fail ("Error while inserting contact"). A third site, the contact details
  loader (vi1.invokeSuspend: reads the contacts provider's account_type/account_name and compares with
  "com.google"), keeps it too. All three are found by shape (strings, plus the getAccountsByType call
  for the list) and keep "com.google"; the sign-in/backup lookups (fsd.I, ksd.f5: GET_ACCOUNTS check,
  then getAccountsByType) and library sites stay rewritten. Verified: smoke test (each site found in
  the emitted dex; 365Scores smoke test unchanged) + CLI without -f and a dexindex check of the
  patched APK: exactly those three methods still hold "com.google". INFERRED, not proven: the
  Android 16 failure path (list falling back to Phone only while a cloud default account exists).
  Runtime NOT_RUN.

2026-11-28 (#171, 26.45.5): new "Hide subscription offers" (a Patch settings switch, default on, no restart).
  Anchor: toString() of the Settings > Premium screen's state data class (string prefix
  "PremiumSettingsState(", p2y). R8 outlines the toString, so the toStringFields helper maps the labels
  "shouldHideUpgradeCategory=" and "isUpgradeButtonEnabled=" to their boolean fields. Every constructor
  store of the first goes through a helper that answers true and of the second one that answers false
  while the switch is on, so the fragment hides the Upgrade category (plan purchase buttons) and the
  status card's Upgrade button. Manage subscription in Google Play, Cancel web subscription, Refund
  policy, support, Redeem promo and plan details stay. The Premium tab paywall and
  "featureHidePlanCardsInPaywall" are untouched. Verified: real matcher probe (OK-unique), smoke test,
  CLI without -f and decompile (only the state's constructor and the Patch settings registry change).
  Runtime NOT_RUN (Settings > Premium needs a phone-verified account).

2026-11-28: updated to version 26.46.7 (versionCode 2646007). Source: Play bundle merged with APKEditor;
  signer unchanged (CN=truecaller, same SHA-256), apkFileType and signatures kept. Real matcher probe:
  63 fingerprints OK-unique after two fingerprints and two shape checks were re-anchored: Hide business media (R8 narrowed the
  screen's video slot parameter from Function2 to an implementor, so that parameter is now matched as
  any object type; the strings "BusinessDetailsScreen"/"BusinessDesTitle" are unchanged), Show caller
  number in call log (the row mapper became public final, so the access flags are no longer pinned) and
  Hide important senders (R8 added an if-nez on List.isEmpty() of the same list between the
  `if-lt size, 6` guard and the item; the guard check now walks back past branches that share the
  skip target to the if-lt and verifies the extra branch is that isEmpty test). "Tap call history to
  call" was re-anchored (the selection branch may face either way; the exit is the selection-true
  target, checked against the ViewProfile path's exit) and passes the smoke test. Disable nags also
  skips the call-log card "Identify WhatsApp Calls" (#153): the ()Z check holding
  "key_whats_app_in_call_log_notif_promo_last_time" plus SharedPreferences.getLong answers false.
  Runtime NOT_RUN.

2026-12-12 (#208): "Show Truecaller name for saved contacts" (added 2026-12-08, id
  truecaller.show_alt_name_saved_contacts) was removed: the field it surfaced is the saved contact's
  own name, and no Truecaller name for a saved contact exists on the client. Do not reuse the id.

2026-12-12 (#234, 26.48.7; static analysis, runtime NOT_RUN): Disable nags also turns off the
  recurring "Your profile and settings are now here" call-log tabs tooltip: the toggle
  "featureCtTabsMigrationTooltip" (read through the toggle resolver by the coachmark's show-flow)
  reads as off, so the show/step combine ends in the DONE state.

2026-12-12 (#232, 26.48.7; static analysis, runtime NOT_RUN): "Hide after-call screen for contacts"
  also gates the shared launcher. Every after-call screen is shown through the one class that
  implements the kept interface com.truecaller.acs.AfterCallScreen (yl1), by its two
  (AfterCallHistoryEvent)V methods (found by interface, exactly two required). The WhatsApp caller-ID
  path and the reminder notification receiver reach them without passing the rules hook. Index 0 of
  each: null event or null HistoryEvent continues as stock, else HistoryEvent.morpheSuppressAcs
  (the same decision as the rules entry hook) true returns before anything is shown.
  Fixture for both (#234, #232): Play merged 26.48.7, base sha256 0b888a9a246390c444f53956bd5113e5804f6eb20709509fca17e10c91a88805.
  FingerprintProbe on it: 70 rows, 66 OK-unique, 4 known multi-matches, 0 missing.

2026-12-14 (#165, 26.48.7; runtime NOT_RUN): "Floating navigation bar" (opt-in, id
  truecaller.floating_navigation_bar, restart required): one invoke-static
  FloatingNavigationBar.install(bar) right after TruecallerInit.onCreate's single iput-object into
  BottomBarView (after setContentView). At run time the bar moves into a glass FrameLayout and a GONE,
  save-disabled placeholder with the bar's id and stock layout params keeps the constraints; no layout
  or resource edits. Glass code ported from hxreborn/morphe-patches 55f4dc7 (GPL-3.0, §7(b) credit
  kept, see NOTICE). Real probe OK-unique, smoke test, CLI without -f + full comparison; any glass
  failure falls back to the stock bar. The emulator cannot reach the main screen (phone verification).

2026-12-14 (26.48.7; correction to the 2026-10-22 line "Without MicroG RE, GmsCore support makes 'Get
  started' fail with 'Age verification failed'"): an emulator bisect showed the cause is Spoof signature
  (pulled in by GmsCore support). With the original certificate Firebase Remote Config fetches and turns
  on "featureAgeVerification_MBF_90" (stock default ENABLED_ALPHA_DEBUG, so off in release builds without
  Remote Config); the sign-up gate (tuw.invokeSuspend) then runs Play's age signals check (q8x.c), and with
  a stub or unreachable Play Store the check throws an error code that the mapper (q8x.a(I)) turns into
  "Age verification failed" (-1,-2,-4..-7), "Something went wrong" (-3,-8,0,-100) or "Update required"
  (-10), only for US/BR users. Fix (narrow, owner 2026-12-14): an unnamed dependency of Truecaller's Spoof
  signature (misc/ageverification) puts `goto` to the mapper's own pass branch (the switch default and
  not-US/BR target, bn1.a) at index 0, so any error passes as it does stock elsewhere; the userStatus
  success path and the toggle stay stock. Anchors: the class whose <clinit> holds Play's error names
  (PLAY_STORE_NOT_FOUND, PLAY_STORE_VERSION_OUTDATED, APP_NOT_OWNED, SDK_VERSION_OUTDATED), its public
  final (I)L method with "US"/"BR"; the patch checks the switch default and the country branch agree.
  Verified: real probe OK-unique (2/2), TruecallerAgeSignalsSmokeTest, CLI 2.7.0 without -f + full
  comparison (only q8x.a changed vs the v3.4.0-dev.11 defaults), emulator en-US / SIM us: "Get started"
  reaches the phone-number page with Spoof signature only, with the defaults, and with defaults + the bar.

2026-12-14 (#249, 26.48.7 same fixture; bytecode only, runtime NOT_RUN): "Hide inbox categories"
  (truecaller.hide_inbox_categories, Messages, patch off by default, switch on once patched).
  Business Home only (the Messages tab's Compose list, s77.invoke, found by its item key
  "available-filters"); the classic inbox's filter chips are not touched. Before the stock
  filters.isEmpty() if-nez the builder also asks BusinessHomeScreenState.morpheHideInboxCategories
  (reads the recents field, mapped through toString ", recents="; extension InboxCategories), so
  the tiles are skipped only while the switch is on and Recents is non-empty. With no recents the
  "View all" link is not shown and the tiles stay. The filters list itself is unchanged.

2026-12-14 (owner survey, 26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): Disable telemetry
  step 9 makes the first-party analytics tracker drop every event (found by its constructor's exact
  CoroutineName "Analytics" + CoroutineScope; track(event) and dispatch(result) return-void, the suspending
  track returns the kotlin.Unit instance), and step 8 reads seven more reporting toggles as off
  (featureTrackWearables_50625, trackOtherVerificationApps_62593, featureViewImpressionPixels,
  featureFireClickCoordinateEventPixel, featureDiagnosticContactDataCollection, featureBackgroundWorkMetrics,
  featureLogSharedPrefsStats). Hide promotions adds ShowSocialProofBanner_60490 and EnableACSPremiumPromo_45105,
  Hide family button featureFamilyPlan, Disable nags featureMessagingShortcutNudge, Hide Assistant tab the two
  EnableAssistantHintFor*Calls experiments (all through the shared toggle override, read check included).
  Parked keys and the reasons: docs/patch-candidates.md (owner survey 2026-12-14).
  Verified 2026-12-15: CLI 2.7.0 without -f 16/16; vs the batch build exactly 7 methods changed (the three
  toggle resolvers with 13 new forced-off keys each, the tracker's three methods, the controls registry text);
  resources identical. The dispatch early return also drops the tracker's Firebase logEvent branch.

2026-12-15 (#254, #249; owner-delegated; no AppTarget change, runtime NOT_RUN): every patch with a
  Patch settings switch is now selected by default, and its switch starts off unless listed as on
  below, so a fresh install is stock until the user turns a feature on (supersedes the "opt-in" /
  "switch on once patched" wording above). Audit: each hook asks the switch at run time and keeps the
  stock path or value while it is off. Patch default false -> true and switch default on -> off:
  Hide Assistant tab, Hide Blocking tab, Hide Premium tab, Hide Scam feed, Hide family button, Hide You
  tab, Hide Messages tab, Hide after-call screen for contacts, Hide business media, Hide call log
  filters, Hide frequently called contacts, Hide important senders, Hide inbox categories, Hide
  subscription offers, Restore classic call log, Show caller number in call log, Floating navigation
  bar, Hide poor network warning, Disable call button haptics, Fix T9 contact search. Patch default
  false -> true, switches already off: Hide inbox cards, Swap call answer and decline buttons (its
  resource dependency only adds *_heval_swapped layout copies; the stock layouts stay in use while the
  switch is off), Tap call history to call, Disable Who viewed me, Hide profile menu items (six row
  switches). Unchanged, patch and switch on: Hide promotions, Disable nags, Disable auto-launch, Disable
  update prompts, Hide surveys, Privacy defaults (four switches). Unchanged and still opt-in (no
  switch, build-time change): Turn off Ad Campaign Analytics, Use SMS for verification codes. A switch
  the user never touched has no stored value and follows the new default, so users who had one of
  these patches on must turn its switch on once after repatching.

2026-12-15 (#232): new "Return to call log after calls" (selected by default, switch off): while on,
  the experiment toggles showDVPostInAppCall_53449 and showDVPostPSTNCallFromACS_56352 read false, so
  the contact details page no longer opens after calls placed from Truecaller (the stock Play build does
  it for accounts in the experiment). TruecallerSmokeTest, CLI without -f and the full comparison (the same
  gated check in all 3 toggle resolvers, plus the controls row) verified; runtime NOT_RUN.

2026-12-24 (extension only, no AppTarget change; runtime NOT_RUN, it needs an account; the same code works in FotMob): on Compose pages (Messages, the newer Calls)
  the floating bar's Hide on scroll follows the finger, as those pages send no scroll events (#260).

2026-12-23 (extension only, no AppTarget change; runtime NOT_RUN): the floating bar starts on Android 12 instead
  of 12L (#260), and Hide on scroll slides over 300 ms with an ease in and out (#279).

2026-12-17 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): #260 "Navigation bar" page row
  (Heval Controls page kind, id truecaller.floating_navigation_bar_page, needs the floating bar): opens the
  hxreborn NavigationBarPage port (commit 51cd782) with a live preview; glass, labels, selection and size
  are saved in the app's heval_navigation_bar preferences and read when the bar is created (GlassConfig
  constants are the defaults, so the untouched bar is unchanged). Its Show labels switch replaces the
  "Hide floating bar labels" switch (id no longer registered; a saved choice is not carried over).
  Extension only, no new hook: the existing install() call is unchanged.

2026-12-17 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): new switches, patch selected and
  switch off: "Hide Search in Truecaller" (#257; ProcessTextMenu.apply(this) right after the single
  setContentView(View) of TruecallerInit.onCreate, so the GmsCore check keeps index 0, disables/defaults ProcessTextActivity through PackageManager, no manifest edit),
  "Hide ad controls in Privacy Center" (#252; skip gate on the static row builder call taking the kept
  PrivacySettings$Activity$ControlAds singleton, matched by field type), "Hide floating bar labels" (#260,
  extension only; replaced the same day by the Navigation bar page below). Patch settings: SearchBarView.onAttachedToWindow calls addAvatarShortcut(p0) after super
  (#264, long press on id/avatar). The floating bar hides floatingToolbarGradient (#262). "Turn off Ad
  Campaign Analytics" passes the fallback through a per-class (Z)Z switch helper, and "Use SMS for
  verification codes" gates the GOOGLE load in the OtpSmsApi selection branch (scratch = the load's own
  register); both selected by default with switches off (#256; supersedes "still opt-in" above).

2026-12-18 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): new "Hide Verify on LinkedIn"
  (#252; Profile menu category, patch selected, switch off). The profile screen's sticky promo card is
  drawn only while LinkedInStickyPromoViewState.isVisible is true; the state class is found by its
  toString prefix "LinkedInStickyPromoViewState(" (field via toStringFields), and its single (Z)V
  constructor passes p1 through LinkedInPromo.linkedInPromoVisible(Z)Z first. No R8 names are used, so
  the anchor should carry to newer builds (not yet checked on one). "Get verified" (a separate action row) is untouched.

2026-12-20 (26.49.9): added Plain caller announcement (Patch settings switch, off by default): Announce caller
ID speaks the app's own "Call from %s" (string/VisiblePushCallerIdTitle, every locale) instead of the Truecaller
sentence. TruecallerAnnounceSmokeTest + TruecallerSmokeTest PASS; AnnounceCallerIdSpeak fingerprint OK-unique;
CLI without -f + full comparison (1 changed + 1 added method). Runtime NOT_RUN (needs a signed-in Truecaller and
an incoming call).

2026-12-24 (26.49.9 same fixture; no AppTarget change): added "Block number patterns" (#259; words row, empty by
default) at the one return of the blocking engine's number series step (parameters (int, String, String, List),
returns ArrayList, reads ActionSource.BLACKLISTED_WILDCARD), and "Show the time on older calls" (off by default) at
the row builder's one static (Context, long)String call (row class by its "CallLogHistoryEntryData(" toString).
TruecallerCallsSmokeTest. Runtime NOT_RUN (needs a signed-in Truecaller).

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 26.47.6 (2647006, Play arm64 split, same signer). The
important-senders guard now reaches the field through move-object; TruecallerSmokeTest
and CLI without -f verified; runtime NOT_RUN.

2026-12-09: updated to 26.48.7 (2648007; APKPure XAPK, sha256 2b0e189a...53ae35 received,
  merged base 4b94ea8f...263a; signer unchanged 7712b5f2...13ae, arm64-v8a). The official
  apk.truecaller.com/truecaller.apk still served 26.47.6 on 2026-12-09. Full
  FingerprintProbe: 68/72 OK-unique and 4 expected multi-match (FeatureToggleResolver 3,
  CleverTap 6, AnalyticsAdid 2, PhonebookMobileNumbersQuery 2), 0 missing after re-anchoring
  the call-log row mapper (nf8.l(List, boolean), last check-cast) and the phonebook-contact
  factory (b69.a(rc9)w69, q69 constructor). TruecallerSmokeTest 1/0; CLI 2.1.1 without -f
  applied 38 selected patches; independent bytecode verification PASS for both changed
  methods; runtime NOT_RUN.

2026-12-18: updated to 26.49.9 (2649009; Play arm64 split set via goopdl, received
  a4c990d2...d1e2, merged base caf45489...7e3e; signer unchanged 7712b5f2...13ae). Full
  FingerprintProbe: 73/77 OK-unique, the same 4 multi-match as before (FeatureToggleResolver 3,
  CleverTap 6, AnalyticsAdid 2, PhonebookMobileNumbersQuery 2), 0 missing. Only change: the
  Messages tab builder now reads importantSenders.size()/isEmpty() through
  invoke-interface/range (list above v15), which "Hide important senders" now accepts.
  "Hide Verify on LinkedIn" carried over unchanged. All 3 Truecaller smoke tests pass; CLI
  2.7.0 without -f (--validate) applied all 46 patches; runtime NOT_RUN.

2026-12-19 (#268): GmsCore support also forces the Firebase toggle "backupGoogleLoginCredManager_61687"
off, so Drive backup keeps the GoogleSignIn token path, which asks MicroG RE for a fresh token per
request. The Credential Manager path builds the Drive client from a one-hour access token it never
renews, then marks backup "sign-in required" and keeps the stale client after a new sign-in.
TruecallerSmokeTest asserts the resolver override and the key read; CLI without -f applied the defaults.
Runtime NOT_RUN (needs a real Google sign-in).

2026-12-20: two Privacy switches (both off until turned on), from a Morphe request-board request for read
receipts and typing. Hide typing status: the chat typing sender (kvn.d, the only builder of SendUserTyping)
returns null, its no-stub answer. Private read receipts: the report sender (psn.t, the only caller of
SendReport) answers SUCCESS without sending for every type except RECEIVED, so delivery ticks still go out;
incoming read reports keep being stored while the stock "Read receipts" setting is on. Smoke tests, the real
probe (both OK-unique), CLI without -f (48 default patches) and the method comparisons pass. Runtime on
morphe-test: both switches show under Patch settings > Privacy and toggle; the chat behaviour itself is
NOT_RUN (needs two signed-in Truecaller accounts).

## Newer notes

2026-12-25 (#278, 26.49.9; extension only, no AppTarget change; smoke test, CLI apply and comparison PASS on 2026-12-26; runtime NOT_RUN, it needs a phone
with an account on Android 10 or 11): the floating bar also runs before Android 12, drawn solid because there is no blur (GlassConfig.drawsSolid, below API 31).
The version check in install() is gone; MIN_SDK is the extension's own minSdk (23). Truecaller's own minimum is not
known here: Play gave no listing data, and the held file says 32, which belongs to the device it was fetched for.
- Newer calls, read from the compiled classes against api-versions.xml: RenderEffect, RenderNode and RuntimeShader only
  in GlassBackdrop, GlassLens, LensLayer and GlassRim, created only after a check for Android 12 in the same method. Without a check of their own
  were the insets by type (30) and WindowInsets.inset (29) in placeAboveSystemBars and Canvas.clipOutRect (26); each
  now has the older call beside it.
- Navigation bar page before Android 12: Style is greyed out on Tinted, Blur radius and Refraction stay greyed out, the
  Preset dialog lists Default and Material only, and Bar opacity starts at 100% and still works. A saved Frosted style or
  blur is kept but not used.
- From Android 12 on the values and drawing paths are the same. FotMob has the same shared glass files, its
  GlassConfig.drawsSolid is always false and its bar still starts on 12L.

2026-12-25 (#268, 26.49.9, read-only in the dex, runtime NOT_RUN): the forced toggle covers the whole backup path. Its one
reader (fcm.u) is asked by the worker, the settings and both sign-in flows, and with it off all of them get the GoogleSignIn
class (eiq). That one asks for a token on each Drive request (yo40.m), and on a 401 clears it and tries once more. The only
other way to a Drive client (olm.h) is the Credential Manager class behind the toggle.
- The scope is drive.appdata, not drive.file: drive.file needs the QA setting backupForceRootFolder. Look for
  drive.appdata in a MicroG log.
- What still switches backup off (backupSignInRequired on, backup_enabled off): a second 401, any 403 that is not a
  storage quota, or a token refusal other than a network error. The next sign-in signs out of Google first.
- No fix without the reporter's log: DriveBackupLog ("Morphe-DriveBackup") names the refusal, is in 4.0.0-dev.2 and
  newer, and the reporter was on 3.6.0-dev.7. If the refusal comes from Google's servers it is out of scope.

2026-12-25 (#304): 411f88c1 (4.0.0-dev.3 and newer) is the fix. The two views we add to the main screen with an id, the
placeholder and the glass view, both drop a saved state. The other ids we set are in the page preview, on Patch settings' own
screen, where only plain Android views save a state.

2026-12-26 (26.49.9): not run on the emulator. It holds a copy signed with another key, and installing ours would delete that
copy and its data.

2026-12-26 (26.49.9; unit and smoke tests, CLI apply without -f and the stock comparison pass; runtime NOT_RUN, it needs
an account): "Group calls" (off by default),
one choice for the new call log: per person, per person and day, or no grouping.
- Stock has two groupers. The day one joins neighbouring calls with the same number, direction, video flag, SIM and day; the
  person one joins every loaded call of a number. Assistant, voicemail and recorded calls stay single in both. An experiment
  picks one at first use (VariantB: day, everything else: person). The app's own "Group calls" setting is left out while the
  new call log is on (isGroupCallsVisible), so there is no stock choice.
- Hooks: before the last test of the factory that returns a grouper, and the one call to the grouper in the method that logs
  "Merged into ". No grouping makes each row with the static method the day grouper starts a row with, so a row is a stock
  row with one call. The coroutine class with both groupings (b46) is shared by unrelated code and is not touched.
- Read with single rows: the counter shows only above 1, delete uses the ids in the row (so only that call goes), selection
  and tap look a row up by its first call id, paging counts loaded calls. The "save contact" hint needs two calls in a row,
  so it shows less often without grouping. The query joins contacts and could return a call twice; the helper keeps the first.
- "Restore classic call log" shows the classic list, which has its own setting; these choices then do nothing.
- The list needs a registered account, so the emulator only shows start-up and the setting.

2026-12-26 (26.49.9; unit and smoke tests, CLI apply without -f and the stock comparison pass; runtime NOT_RUN, it needs
an account): "Hide in recent apps" (off by
default). Truecaller never calls setRecentsScreenshotEnabled. RecentsPreview is registered first in TruecallerApp.onCreate,
only on Android 13 and newer, and tells the system on create, resume and pause, only when the answer changes. No FLAG_SECURE,
so screenshots still work.

**Patch interactions (2026-12-26, 26.49.9).** Hide promotions no longer reads DisableWVMNotifications_65487 as on: it stopped every
profile view notification, also for users who turned them on in Privacy Center. "No profile view notifications" (Privacy
defaults) now decides alone. With Hide promotions but without that row the notification is back (stock default on). Smoke tests PASS, runtime NOT_RUN.
**2026-12-27.** "Group calls" and "Hide in recent apps" are selected in Manager like every patch whose switch starts off (#254).

2026-12-27 (#268, 26.49.9, reporter on 4.0.0-dev.10): the log names the failure: the TLS handshake with Drive is refused, "Trust anchor for
certification path not found", so no token or sign-in problem that time. The socket is MicroG's Conscrypt (installed by ProviderInstaller), the trust
check is Android's own; Truecaller's network_security_config has no pins or own roots, and our patches change neither that
config nor the trust check. The reporter uses AdGuard and will try without its HTTPS filtering. Runtime of the new log line NOT_RUN. Open: a filter on the
phone that inspects HTTPS, or a wrong certificate on the MicroG path. DriveBackupLog now writes subject and issuer of the refused certificates.
