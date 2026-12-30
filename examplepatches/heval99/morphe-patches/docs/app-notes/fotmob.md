# FotMob

`com.mobilefootie.wc2010`, `COMPATIBILITY_FOTMOB`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

FotMob phone build. Note the Wear OS build shares the same package and its versions
look like "236.253021660w..."; the APKPure/APKMirror *latest* lookups sometimes return
the watch APK, so always check android.hardware.type.watch before using an APK.

Verified 2026-09-17 against 236.17398.20260827 (versionCode 17398) and
236.17338.20260822 (the build from issue #8) from APKMirror; both patch cleanly.
The subscription manager is R8-obfuscated; the patch anchors it on the staff-account
email strings and identifies the subscription getter structurally (see
fotmob/plus/Fingerprints.kt), so obfuscated name rotation no longer breaks it.

Verified 2026-09-18 against 237.17536.20260911 (versionCode 17536, the current APKMirror
phone build). This release swapped the storage layer under the getter (236 read
SharedPreferencesRepository.get(Z), 237 goes through a settings holder), so the getter
search is now storage-agnostic: the manager's only non-constant no-arg boolean method
that does not hold the staff email. Both old 236 targets were re-checked and still pass.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-13, 238.17794.20261012 (versionCode 17794): "Enable FotMob+" forces the
subscription manager's valid_subscription getter true and the staff check false, which
removes ads and sends More > FotMob+ to MembershipActivity instead of PaywallActivity (both
seen on the emulator). That screen still said "No active subscriptions found" and the old
patch never exposed the "Exclusive app icons" picker: MembershipActivity reads the
RevenueCat entitlements from the server, so it cannot honestly show an active plan, and
the picker was drawn only in its entitlement branches. A new step calls the picker in the
NoEntitlement branch too: the screen lambda is the only method with that literal; the
picker is the MembershipActivity (I, composer)V method its entitlement branches already
call (T, 3 calls, reads string/app_icons 0x7f1300c3), on the same activity register; the
composer type comes from the branch's end-group (Z)V call. The step is skipped (logged)
when the literal is absent, and skipped with a warning (steps 1-2 still apply) when the
screen code has another shape. RevenueCat records and the valid_subscription pref are not
faked. "Early access" is marketing text only, with no client gate to unlock.
FotMobSmokeTest passes on 238.17794 and 238.17666 (same lambda, composer dj5); 237/236
not re-checked for this step (no APK at hand). Emulator (238.17794): no paywall, the
membership screen shows the 12-icon picker, switching to Barcelona changed the launcher
alias and switching back restored it, no crashes. The staff check is not runtime-testable.

2026-10-18, 238.17794.20261012 (issue #64): "GmsCore support" (default off, no clone option:
the widget providers com.fotmob.widget.logos/.images are outside the package name) hooks the
manifest launch activity MainActivityWrapper.onCreate(Bundle) and rewrites the GMS/c2dm
constants and manifest entries for MicroG RE, so Sign in with Google (androidx.credentials Play
services provider -> Firebase Auth) can work on a re-signed build. "Spoof signature" routes
every getPackageInfo call (incl. Firebase's cert-hash helper) through the extension with the
original CN=Christer Nordvik certificate (SHA-1 5546e6c4b0c1f31b9e5a953a89a8bb6f25a2ad6f).
FotMobSmokeTest and a CLI patch + apkanalyzer check pass; rule-12 string diff: only
sw player_yellow_card loses its literal surrounding quotes. Facebook native-app login is not
covered by the spoof (the Facebook app reads the real certificate).
GmsCore support also skips the onboarding auto sign-in: in the OnboardingStartActivity
coroutine (found by its "Did not find any existing Google accounts" / "User seemingly
dismissed the automatic Google sign-in" log prefixes) it throws androidx's
NoCredentialException (TYPE_NO_CREDENTIAL constructor) right after the
google_server_client_id read, inside the try block whose NoCredentialException handler runs
(the stock no-account path), because MicroG RE ignores filterByAuthorizedAccounts and showed
its chooser uninvited at first start. The Sign in with Google button paths are unchanged.

2026-10-19 (FotMobSmokeTest on 238.17794): Enable FotMob+ now requires exactly one candidate
subscription getter (singleOrNull; none or several fail the patch). The app-icon step (step
3) is still skipped when the "No active subscriptions found" literal is absent (pre-238),
but on 238+, where the literal is present, a picker or NoEntitlement branch shape that no
longer matches now fails the whole patch instead of logging a warning, so a drifted icon
screen fails Enable FotMob+ (ad removal included) loudly.

2026-10-22: updated to version 239.17834.20261016 (versionCode 17834; same CN=Christer
Nordvik signer). 239 removed the MainActivityWrapper class: .ui.MainActivityWrapper is now a
manifest activity-alias targeting com.fotmob.android.ui.MainActivity, so GmsCore support
hooks the manifest-declared MainActivity.onCreate(Bundle) instead (unique; the checkGmsCore
invoke-static/range p0 injection is unchanged). The other anchors (staff email strings,
"No active subscriptions found", TYPE_NO_CREDENTIAL constructor, the onboarding log
prefixes) resolve unchanged; only R8 names rotated. FotMobSmokeTest passes on 239.

2026-10-22: two new patches on 239 (owner-approved), verified by FotMobSmokeTest, the
Morphe matcher (FingerprintProbe) and a CLI decompile check; runtime below.
- "Disable ads": shouldShowAds() (no-arg boolean holding the log string starting "Ads
  disabled: user is in sanctioned country", lc.f in 239) returns false, the FotMob+ path.
- "Disable telemetry": the "firebase_analytics_collection_deactivated" read answers TRUE
  (shared with Sofascore, shared/misc/telemetry), AppMeasurementSdk.logEvent(String, String,
  Bundle) returns early, the AppsFlyerLib subclass's start/logEvent/logSession/logAdRevenue
  (6 methods) return early, and in the classes holding "firebase_crashlytics_collection_
  enabled" only the synchronized no-arg boolean (the DataCollectionArbiter getter, e93.o)
  returns false; the unrelated static SDK_INT check merged into the other class is untouched.

2026-10-22: three more patches on 239 (owner-approved), verified by FotMobSmokeTest, the
Morphe matcher (FingerprintProbe: each fingerprint OK-unique) and a CLI decompile check.
- "Hide betting content" (default off, like the other apps' betting patches): the odds gate,
  a suspend (Object)Object holding the log line starting "User has disabled odds in
  settings" (am9.b in 239), returns Boolean.FALSE at once. Match odds, the odds tab (built
  only when the gate allows), the odds promo and betting card offers wait on it. The odds
  format (NO_ODDS) reader is deliberately not forced: it feeds the account settings sync and
  would push "No odds" to the user's server-side settings. Settings > Odds and its age-gate
  dialog stay reachable, user-initiated.
- "Disable rating prompts": the only method constructing RatingAppMessage
  (<init>(String), suspend (Object)Object shape, u20.a in 239) returns null, which its caller
  already treats as "no message".
- "Disable FotMob+ promo popup" (owner's name): the public static no-arg PlusPromoConfig
  reader of the "fotmobplus_promo" Remote Config key (jnb.a in 239) returns null. Both
  callers null-check it: the promo eligibility coroutine answers false and the RevenueCat
  experiment attribute is not set.

2026-10-22 runtime (emulator, ARM translation, stock control, all 8 patches): no crash or
ANR; on the match page the stock Stake/bet365 odds rows, banner and in-feed ad are gone with
no empty placeholder; GMA network lines 469 -> 0, Firebase Analytics reports deactivated.
Not reached on the emulator: the FotMob+ membership screen (no entry point in More, not
exported), the odds tab and betting cards (absent on the tested match) and the rating
prompt (shown 21-40 days after install). A second run with the 7 other patches and WITHOUT
Enable FotMob+ (the free-user path of Disable ads) also passed: no crash and no MobileAds or
ads_mobile_sdk exception on the tour, the odds row and banner gone, GMA lines 426 -> 0.

2026-11-03: "Hide countries" (opt-in, Patch settings list fotmob.hidden_countries) on
240.17974.20261023. Anchors are model/converter names R8 keeps: LiveMatchesAndLeagueRank.<init>
(match lists), LeagueConverter.convert (Leagues tab + onboarding) and the Suggestion
constructors (search); CountryFilter reads model fields by name (checked at patch time).
Smoke test, CLI without -f (all 14 FotMob patches) and jadx of every hook pass. Emulator
2026-11-03: the picker lists about 219 countries; with England hidden it is gone from the
Leagues tab and search after a restart and back after Clear all (the day's match list had no
English matches, so match lists were not observed).

2026-11-03: "Hide competitions" (opt-in, Patch settings list fotmob.hidden_competitions,
keys = league ids, a stage keyed by its ParentId; labels "country · name"; picker logo
images.fotmob.com/image_resources/logo/leaguelogo/{id}.png) on 240.17974.20261023. No new
anchors: the three Hide countries hook sites moved into one unnamed patch
(fotMobListFiltersPatch) that both list patches depend on, and each feature patch only rewrites
its patched()Z flag (CountryFilter / CompetitionFilter) to true. Seeds: the app's bundled
res/raw/available_leagues (388 leagues). Smoke test (both list patches, one filter call per
site) and CLI without -f (all 15 FotMob patches) pass. Not run on the emulator yet.

2026-11-05 (#129): "Show FotMob+ logo" (default on). The home toolbar swaps between
ic_fotmob_logo_app_bar and ic_fotmob_plus_logo_app_bar from a Boolean flow: the toolbar
refresher reads the readable shouldUseFotMobPlusLogo field (found by shape, the observer that
writes it is left alone) and a second observer sets Toolbar.setLogo from the Boolean ternary.
The patch replaces the field read with const/4 1 and nops the normal-logo branch. Verified:
FotMobSmokeTest, CLI without -f, apkanalyzer (const/4 p0,1 and nop) and the emulator showing
"FOTMOB+" in the home header. The wordmark drawables themselves are untouched.

2026-11-08: "Spoiler-free mode" phase 1 (default on; push filter in onMessageReceived, menu
items found by menu/activity_match_facts_v2 and menu/league_info, live score widget row, and the
six methods that format the live score and ask Match whether it started: a marked match
counts as not started there). One Patch settings switch per surface (notifications, match
lists, match page, widget; each off while the master is off) chooses what gets hidden, and each
hook calls its own check. Smoke test and a CLI run without -f (Applied; the six rows each call
the check for their surface and both menu hooks are present in the patched dex); not run on
a device.

2026-11-09: added "AMOLED black", a Patch settings switch (fotmob.amoled_black, restart required).
The night Base.Theme.FotMob.DayNight is left as it is (each of its ten attributes is checked
against its stock gray); a new style HevalAmoledOverlay holds the ten attributes at AMOLED values
and the extension applies it to each new dark-mode screen while the switch is on (the page
background was already @color/black and the shared gray colors are untouched). A CLI run without
-f added exactly that style to the resource table (aapt2 diff, plus the usual id renames); not run
on a device.

2026-11-11 (issue #146, 241.18134.20261030): the overlay items now reference four added colors
@color/heval_amoled_{0a0a0a,000000,141414,121212} instead of raw values. The league table row
tints itself via getColorStateList(getResourceId(cardBackgroundColor)), which threw on a raw value
and left the stats unbound. Smoke test, CLI run without -f and aapt2 dump (10 items -> 4 colors,
strings unchanged); not run on a device.

2026-11-11 (241.18134.20261030): nine more night fills (colorContainer, predictor card and sheet,
onboarding sheet, top-transfer item, segmented track and inside-card selected, FIFA rank graph,
switch track unchecked) and popupMenuBackgroundColor joined the overlay, 20 attributes in all;
each was checked against its stock night gray and is used only as a fill (predictorCardBackgroundColor has no consumer in 241 yet; onboardingBottomSheetBackground only themes the Wear onboarding sheet). No app code reads any of them.
Smoke test, CLI run without -f and aapt2 dump; not run on a device.

2026-11-22 (242.18410.20261117, owner rule of 2026-11-22): Spoiler-free mode hides a marked match's
score only while it is live. Every SpoilerFree check also reads Match.StatusOfMatch by its enum
constant name (kept; the patch checks the field and the constants) and shows the score again once
it is Finished, AfterExtraTime, AfterPenalties, AwardedWin, Aborted or Cancelled (unknown or
unreadable = live, hidden). After90Minutes ("After fulltime", the break before extra time) is not
in FotMob's own finished check (Match's X0 switch map) and stays hidden. The hooks run on every
bind; inferred from static reading, not observed: the main row's payload bind (n58.t) re-runs the
score binder on a status change, so the score comes back at the next update, and the widget and
live-update notification at their next refresh. New Patch settings row "Keep final
scores hidden" (fotmob.spoiler_keep_final, off, not in Calm mode) keeps finished matches hidden.
Fixed: the match header observer (e28, a MatchActivity holder) now answers to the match page
switch; the live-update notification's header "2 - 1 • 67'" and its "%d %s- %d" texts (score,
penalties) are masked ("? - ?") since they are built before its started check; the main row's
aggregate text (after Match's hasAggregate getter) and bold winner names (aggregate and match
status getters answer null) are hidden; the share text (MatchShareTextFingerprint, foc.e) takes
the kickoff branch. Pushes: the bundle's "status" (a MatchStatus name, MatchNotificationData
parses it with valueOf) lets the full-time push of a marked match through unless final scores
stay hidden; a missing status still blocks (which values the server sends per alert type is not
confirmed at runtime). Still not covered: team form / team-vs-team rows (ivd.w, gvd.w: the
win/draw/loss colour), the match page tabs (events hbe.o and s48, shot map t9c.o, stats), the event
share text (foc.d), the status text, and the bold winner of other rows (fa8.a) and the widget, which
(from static reading, not observed) only matter with "Keep final scores hidden" on. Same day: Hide countries/competitions also checks
the five constructors CountryFilter calls by reflection; "Hide betting content" forces only the
odds gate that FotMob's own "no odds" setting uses (wl9.b; wl9.c/d/f/g/k and the tk9/mj9 readers
are not gated, as with the setting) and its description says so; Disable ads: 242 has no legacy
com.google.android.gms.ads.MobileAds class (apkanalyzer: not found; the gms.ads package is present
with 45 methods, none of them MobileAds; the init log line is absent; ads come from the next-gen SDK), so
rule 9's shared neutraliser does not apply and no MobileAds method is no-opped; Enable FotMob+ fails loudly when
MembershipActivity exists but its "No active subscriptions found" literal is gone. Verified by
FotMobSmokeTest, SpoilerRulesTest, FingerprintProbe and a CLI run without -f; runtime NOT run (no
emulator check approved).

2026-11-27 (242.18410, #106/#107): GmsCore support got the "Push via Google Play services"
option (signInOnly, default off): only the Identity sign-in client (action
...identity.service.signin.START, Lwhg, bound through BaseGmsClient's 3-argument binding config)
goes to MicroG RE; FCM keeps the real Google Play services. Verified by FotMobSignInOnlySmokeTest and
a CLI run without -f (`-e "GmsCore support" -O signInOnly=true`; the CLI binds -O to the preceding
-e); with the option off the patched APK equals the previous bundle's except the dex holding the
gmscore extension class. Emulator 2026-11-27 (owner-approved; API 35 google_apis, Play services
24.23.35, MicroG RE 7.3.0): c2dm stays stock, FotMob's push check passes in ~3 s with the FCM token
from Google Play services, and Sign in with Google opens MicroG RE's sheet via signin.START (the
sign-in itself was not completed). Stock control: re-signed FotMob without GmsCore support passes
the same push check.

2026-11-28 (242.18410, #197): "Hide cookie banners" (opt-in; Patch settings switch
fotmob.hide_cookie_banners, on once patched). Anchor: HtmlWrapperActivity.onCreate(Bundle)
(manifest-declared, name kept), the publisher article WebView; its only
WebView.setWebViewClient call is followed by CookieBannerHider.install(webView) (extensions/
fotmob). That wraps FotMob's own client (getWebViewClient, every callback forwarded; the
R8-merged client class is shared with other WebViews and stays untouched) and, after
onPageCommitVisible and onPageFinished, runs a script that hides the OneTrust, Didomi,
Quantcast, Sourcepoint, Usercentrics, Funding Choices, Cookiebot and TrustArc containers (a
style sheet plus inline !important, re-applied by a MutationObserver) and resets html/body
overflow only while they carry a platform lock class (didomi-popup-open, sp-message-open,
qc-cmp-ui-showing, CybotCookiebotDialogActive), so a site's own modal locks stay. The Sourcepoint
container also holds its non-consent prompts (adblock or subscribe messages), which are hidden
too. Cosmetic only: no consent answer, no host blocked,
so consent-gated embeds may stay empty. Verified by FotMobSmokeTest, CookieBannersTest,
FingerprintProbe, CLI without -f and decompile (only HtmlWrapperActivity.onCreate and the Patch
settings registry change). Runtime (local emulator, US feed): with the final script (2026-11-29)
the SI (OneTrust) panel is gone, the page scrolls and renders, and the switch turns off and back
on. The Guardian (Sourcepoint) overlay was hidden and the page scrolled with the first version of
the script (2026-11-28, which also forced the unlock); the final script was not seen on a
Sourcepoint page. Switching it off brings the SI banner back without a restart. Not seen: EU-only
platforms, more publishers.

2026-11-29 (242.18410, owner-approved idea batch; static analysis plus FotMobSmokeTest, FingerprintProbe
OK-unique on every new anchor and extension unit tests; runtime NOT run, no emulator check approved):
- Shared Remote Config hook (unnamed `remoteConfigOverridesPatch`): the static public final
  (String, boolean)boolean getter (f0h.A, 24 callers; found by that shape plus its two "Got exception
  while trying to get value for key [" strings) first asks RemoteConfigOverrides.get(key): -1 runs the
  stock code, 0/1 is returned. A key is forced only while its Patch settings switch is on and registered.
- "Disable update prompts" (on): the "app_update_android" reader (f0h.D, static no-arg Object, same
  string) answers null, FotMob's own "no app update object" path (MainActivity.onCreate is its caller).
- "Hide betting content" also forces Remote Config betting_insight_enabled false (i48.invokeSuspend then
  answers BettingInsightState.NotApplicable).
- "Disable live match notification" (off): android_enable_live_update_notifications false (5 readers; at
  cai.f(Context)Z a false value jumps to the "return false" exit).
- "Hide promo cards" (on, Calm mode): the CardOffer producer (n10.a, the only method constructing the
  kept-name CardOfferAppMessage) gets a gate that nulls the result of NetworkResult.b() before its
  if-eqz, so it takes the stock "no card offer" fallback (rating/profile messages).
- "Hide social and advertising rows" (on): extension-only; ActivityHooks.onActivityResumed ->
  SettingsRows hides the SettingsActivity rows layout_social and layout_advertise_with_us (resolved by name).
- "Open articles in browser" (off): the static helper that builds the HtmlWrapperActivity intent (ko4.C;
  static (Context, 4 Strings, Z, Z, I)V holding "registerWebviewWithGoogleAds" and one
  Context.startActivity) calls ExternalArticles.start instead; an external http(s) "url" extra opens in
  the browser, anything else or no browser starts the stock intent. Not covered: the TopNewsDetailsActivity
  web intent builder (yi9.k), whose callers include push notification PendingIntents/back stacks.
  Also not covered: the SimpleHtmlWrapperActivity launcher (ko4.B: promo cards, some buttons and
  links followed inside an article page).
- "Disable telemetry" also returns early from the remote debug log evaluation (aqb.a, "Remote debug
  log evaluation: ..." string) and its upload enqueue (aqb.b, "remote_debug_log_flush").
- "Disable ads" forces show_house_ads false at the same getter at patch time (static reading only: a10
  stores the value as a flag; not seen on a device).
- "Hide cookie banners" also hooks SimpleHtmlWrapperActivity.onCreate (manifest name kept, same
  setWebViewClient shape).

2026-12-01 (242.18410, owner-approved batch; static analysis plus FotMobSmokeTest, FingerprintProbe
OK-unique on the three new anchors and MainTabsTest; runtime NOT run, no emulator check approved):
- "Hide main tabs" (opt-in, switches off): MainTabs.onResumed (from ActivityHooks) sets the
  bottom bar's menu items navigation_news / navigation_leagues / navigation_favorites invisible
  (resolved by name; the bar's Menu is found by return type because Material is R8-renamed).
  Matches and More have no switch. A hidden tab that is selected (restored state) goes to Matches.
- Unnamed tab hook: MainTabs.prepareIntent(p0) first in MainActivity's (Z)V "tab_number" method
  (i0, kept class, unique by that shape; onCreate without saved state and onNewIntent call it): a
  requested hidden tab becomes Matches. "Start on Following" (opt-in, off) puts tab_number 3 only on
  an ACTION_MAIN start whose intent has no tab_number and when Following is not hidden.
- "Hide onboarding sheets" (on): the prompt queue observer (yw7.onChanged, the "Prompt observed %s"
  string) asks PromptQueue.skips(prompt tag) before the prompt call and answers the enum constant
  HAS_NOT_TAKEN_TURN (found by its kept name in the enum's <clinit>) instead; tags dropped:
  WearOnboardingBottomSheet, video-onboarding, onboarding-dialog, card-offer (a server offer sheet, not
  onboarding: it is hidden by this switch even when "Hide promo cards" is off; the description says
  "offer pop-ups"). age-gate and the FotMob+ sheets are left alone.
  Follow-ups from the final review (hardening for the next FotMob build, none affects 242): the smoke
  test does not assert that the scratch register is dead (true on 242, every local is written before it
  is read); the HAS_NOT_TAKEN_TURN lookup takes the first sput-object after the name string (right in 242,
  would need to match the sput source to the new-instance if R8 reorders the stores); the prompt tag is
  read before the extension's try/catch; MainTabs returns silently when the bar id or its menu is missing
  and sets the three tab items visible whenever their switch is off; the notification switch only gates
  the queue prompt, not the settings toggle.
- "Hide notification permission prompt" (opt-in, off): the queue prompt that checks
  POST_NOTIFICATIONS and requests it (bg9.d, found by its (Context)Z + (Context, Activity)V static
  calls, the check verified to read that permission) answers HAS_NOT_TAKEN_TURN at once; settings
  toggles and other callers of the request helper are not touched.
Not built: Team of the Week hiding (enable_totw_v4 selects a version, not a visibility flag), Pass map
(client constant false; needs a live payload check), Predictor weekly reminder (user opt-in), AppStartPrompts
(not found), match insights (match_insights_enabled: e48 shows insights when any of that flag, the betting
flag or the server's MatchInsightsV2Config.c() is true, so the flag alone cannot be shown to hide them).

2026-12-01 (243 port, part A): R8 renamed the FIELDS of com.fotmob.models.* in 243
(the class names stay), so Spoiler-free, Hide countries and Hide competitions no longer read fields by
their old names. The patches resolve each field at patch time (fotmob/models/ModelFields.kt: by unique
type, by toString label with outlined helpers replayed, League.parentId/countryName/isSuggested by shape,
call site and position) and throw a PatchException on none or several candidates. The names are written
into the extension's FotMobModels stubs (spoilerNames/filterNames). Match.MatchStatus constants are mapped
by runtime name from <clinit>. Match getters are inlined in 243, so the hasAggregate flag and the winner
reads are hooked at their iget sites. Known limits: League.isSuggested (the second of the four consecutive
boolean fields, group flag fourth) and League.countryName (the String after parentId, cross-checked by the
LocalizationMap call site) are positional anchors, not toString labels; FotMob no longer writes a ParentId
into its favourites file in 243, so parent-league favourites are not picked up by Hide countries; the
extension's runtime lookups of the marked-match fields fail OPEN (a failed lookup reports and shows the
score), which is unreachable while the names come from the same dex but is a design limit.

2026-12-01 (243.18582 port, part B; target 243): 243 inlined
four helpers, so four anchors moved (class names of MainActivity/MatchActivity are kept):
- Tab hooks: the (Z)V tab method is gone. MainTabs.prepareIntent(activity, intent) is the first instruction
  of the onNewIntent helper (the only MainActivity (Intent)V naming "tab_number" and "matches_time"; the
  intent is a parameter there), and MainTabs.prepareOnCreate(activity, savedState) goes right after
  super.onCreate (taking over that instruction's labels) and only acts without saved state. MainTabs also
  hides the same items on the new navigationRailView (large screens).
- Disable update prompts / Disable FotMob+ promo popup: the 242 getters are inlined. Each caller reads its
  key through the shared typed Remote Config reader (invoke-static (KSerializer, String)Object, then
  check-cast of the kept model class AppUpdate / PlusPromoConfig); the cast result is set to null behind
  the switch's gate right before the caller's own null check (ConfigObjectGate.kt). Sites: AppUpdate in
  MainActivity.onCreate (string "app_update_android"); PlusPromoConfig in the RevenueCat attribute setter
  (strings "fotmobplus_promo" + "trial_popup_experiment_group") and in the eligibility coroutine (strings
  "fotmobplus_promo" + "Promo not enabled in config: %s").
- Slower live refresh: the limit's const/16 15 is hoisted to the start of the ticker; the fingerprint is
  iget MatchActivity int, if-lt, string; the helper now scales its argument (15 -> 30) so a wrong limit
  register can not become a wrong constant.
- "Start on Following" now applies only to a fresh start (prepareOnCreate); the onNewIntent helper only
  replaces a hidden tab (a plain launcher intent for the running app no longer jumps to Following).
Signatures untouched (signer verified for 243). Open: lineup goal/card/assist events (243 adds fantasy
assists to lineups) are not covered by Spoiler-free: no lineup hook exists (also true in 242), planned as a
follow-up. The navigation rail and the foldable/tablet side-by-side view are not runtime-checked.

2026-12-01 (243, batch C-I; static analysis plus FotMobSmokeTest and the extension tests, runtime NOT run):
- Match page tab list (dg8.invokeSuspend in 243, found by the eight tab key strings plus "Should show odds
  tab, building url"): the six hideable tabs' ArrayList.add(descriptor) become MatchTabs.add(list,
  descriptor, match, key), one-for-one, on the stock registers (the key register still holds the const-string
  key; the Match register is the builder's MatchFact read, dominating every add). "Hide match tabs" (opt-in)
  registers one switch per tab (Commentary "Ltc", Lineup, Table, Stats, Playoff, H2H; all off); Facts and Odds
  are never touched. Spoiler-free leaves Ltc/Lineup/Stats/Table/Playoff out while the match page switch hides
  the score. MatchActivity's tab lookups (onStart, o0, the page-selected callback) search the list by key.
- League table live overlay (i1e.w in 243, found by the string "\nposition difference " and its own-class
  Match field): the read of that field goes through SpoilerFree.tableOverlayMatch (lists switch), null for a
  hidden match, so the stock "no live match" path runs. UNCOVERED Spoiler-free surface: the table's own
  points, position and position-change indicator are untouched and the live table may fold the running
  result into them. The auto-hide applies only once the match has started (not NotStarted, Postponed,
  KickOffDelayed, Cancelled; ToBeFinished, a match stopped mid-game, counts as started; SpoilerRules.hidesTabs).
  An unreadable match status keeps the tabs (fail-open, unlike the score surfaces). Un-marking on the open
  page does not restore the tabs until the data changes or the page is reopened.
- "Keep screen on in matches" (opt-in, off): the activity hooks add FLAG_KEEP_SCREEN_ON on MatchActivity
  (the tablet/foldable two-pane match view inside MainActivity is not covered).
- Not hooked on purpose: the status text yf8.f (Context, Match, Z) returns the minute or a status word for a
  marked live match and no score, and the design keeps the minute.

2026-12-01 (243, batch C-II; static analysis plus FotMobSmokeTest, real-matcher probe OK-unique, runtime NOT run):
Spoiler-free coverage, no new switch (the existing match page, widget and lists switches decide):
- Facts tab card builder (aa8.invokeSuspend, found by its "Should show new insight card" log line; its data
  classes by the toString texts "MatchCards(match=", "OddsAdapterItems(matchOdds=", "OneTimeDownloadCards(
  matchTvCard=" and their labels): for a started marked match with hidden score Match's started check answers
  false, so the builder takes its pre-match path (no events/penalties cards = the goal lines with the running
  score, no top stats, top rated, player of the match); the highlight clips, stories, review article and odds
  item are null and the related news and betting insight list are empty. Facts is never hidden as a tab. The
  betting insight list (the continuation's List input) is masked as a precaution: it is odds-derived and not
  verified to leak. One rule for the whole hook (SpoilerFree.hidesFacts: started and hidden; an unreadable
  status keeps the tab, fail-open like the tabs). The pvp (p88.k) and preview articles (p88.l) are added only on
  the pre-match path, so they newly appear for a hidden live match. UNCOVERED: the pre-match cards that also
  show during play (match info, team form, insights card) and ga8.a0(Match) (an unidentified card added on both
  paths) were not checked for in-play text.
- Team widget (z9e.m builds ty9, "OngoingMatchUiModel(matchId="): both score strings go through
  SpoilerFree.maskScoreInTeamWidget ("?" while hidden, widget switch; no Activity needed). z9e.s (large layout)
  shows the previous FINISHED match of the TeamInfo list ("h - i" via StringBuilder.append(I) and a W/D/L result),
  a different match than the live one, so it leaks only with "Keep final scores hidden" on: UNCOVERED. z9e also
  keeps a serialised model_json of the widget model: a ty9 cached before the match was marked may show the real
  score until the next update if rendered without passing z9e.m (unverified).
- Probe coverage: the four toString lookups (MatchCards(match=, OddsAdapterItems(matchOdds=,
  OneTimeDownloadCards(matchTvCard=, OngoingMatchUiModel(matchId=) are not Fingerprint objects, so the probe
  cannot list them; the patcher's own single-match requirement in the smoke test (a real patcher run) proves
  them. The probe covers the other fingerprints (42/42 OK-unique).
- League bracket node (PlayOffBracketsMatchView, bind method by its (PlayOffMatchups, I, Z, Z, I, Z)V shape): both
  score boxes go through maskBracketScore (lists switch), asking the tie's legs (the rebuilt two-leg Match has no
  id). UNCOVERED: the Compose bracket (q6g.p / oh1.i, used by the match page Playoff tab, which is hidden for a
  marked live match) and the winner colouring.
- Share lineup (menu_share_lineup): visible only for expected (pre-match) lineups and the sheet gets only the
  teams and the match id, so no switch. Lineup goal/card/assist markers elsewhere (header, team and player
  pages, the event share text hxc.e, team-vs-team rows) are UNCOVERED and unverified.

2026-12-02 "Accent colours" (opt-in, issue #205) on 243.18582.20261126, static only, runtime NOT_RUN. FotMob's
  green is not one token. Views: only the brand attributes of Base.Theme.FotMob.DayNight (values and
  values-night), ThemeOverlay.FotMob.Dialog.Legacy and Widget.FotMob.Toolbar are repointed to new
  heval_accent / heval_accent_on_dark / heval_accent_variant colours (each stock reference is checked first); the
  shared greens fot_mob_green, accent_green and ufo_green are NOT edited because win/loss, live, rating, odds,
  home-stat, substitution and pitch attributes use them. Compose: the app theme holder's <clinit> (found by
  shape: three own-type static instances, loads both pool fields) gets the computed colours in place of the two
  pool loads, through the pool's own Color(long) converter (all read from the pool <clinit>, found by its two
  literals 0xff00985f and 0xff61df6e; FingerprintProbe OK-unique). Clubs: the 16 of Sofascore (shared table and
  math in shared/misc/theme); surfaces #e8e8e8 day, #333333 night, black night label (FotMob's night button text).
  Night keeps the stock two-green distinction: accent_green / ufo_green refs read heval_accent (night accent),
  fot_mob_green refs (not-selected state, switch track, onboarding fill) read heval_accent_variant (80% lightness,
  raised to >= 3:1 on #333333). In the dark Compose palette the switch-track slot that held #00985f gets the night
  variant (a const-wide + converter before its constructor call, the day accent restored right after), so dark clubs
  (Chelsea, Aston Villa, Newcastle) keep a visible track. KNOWN LIMIT: the Compose match row (jb8.a in 243, a
  general match row used for live, finished and postponed games) has ONE read of the theme's primary slot, in the branch
  that draws the highlighted minute/status label (the plain label reads a grey slot), so that label follows the club
  colour while the View live indicator stays green; it stays readable. Not hooked: the active palette comes from a
  CompositionLocal and cannot be checked without a device, and the hook would add branches to a 1,368-line composable. Compose slots k/lh5/mf5/ai5 of the dark
  palette follow the night accent. Release only whole apps with all planned patches done.
  LIMITS: Material You is deferred, not offered (the Compose holder is built in a Context-less static initializer and a runtime read cannot be verified without an emulator);
  the pool fields stay green for the lineup pitch, referee comparison, match difficulty and bracket; direct
  @color uses in layouts and drawables (contact and legal buttons, support header, new-updates fab, AI link icon,
  top-player card, coach win bar, attendance bar, h2h bar, pause circle, app-icon glyph) and the alpha tints
  (green_04..green_70) stay green; the dark palette's second slot that held #00985f (the Compose switch
  track) gets the night variant, see above; the light theme's bi5 slot that held #33c771 is untouched. Compose slots mapped by simulating the clinit
  (register moves), not observed on a device.

2026-12-21 (245.18750.20261204 same fixture; no AppTarget change; smoke + matcher + CLI apply, runtime NOT_RUN):
  "Default match tab" (opt-in, one choice fotmob.match_tab_<key> over the six hideable tabs; all off is stock
  Facts). Anchor: MatchActivity's fragment attach listener, the only (L, Fragment)V method with
  "Fragment attached: " and "show_lineup"; its one setCurrentItem(I) before "show_lineup" sits behind
  instance-of <Facts fragment> (the const-class before the tab builder's "Facts" key) and a MatchActivity
  ViewPager2 read. Before that call the hook checks the change id read after "show_lineup" and the two
  MatchActivity booleans read after it (notification requests keep the stock call), then passes the stock
  pager/index and MatchActivity.<adapter>.<List> (both fields copied from the listener's own reads) to
  MatchTabs.openTab, which posts setCurrentItem(chosen, false) when the list has the tab (keys remembered by
  MatchTabs.add). setCurrentItem(int, boolean) is the (IZ)V call inside ViewPager2.setCurrentItem(I).

2026-12-18 (245.18750.20261204 same fixture; no AppTarget change; static evidence only, runtime NOT_RUN):
  (1) Spoiler-free mode item 18: MatchActivity.onCreate's getBoolean("PARAM_HASSCORE") result goes through
  SpoilerFree.headerHasScore(flag, extras) (anchor: the kept class/method name plus the string and the
  getBoolean/move-result right after it), so a marked match opened from a row, the widget or a notification
  no longer shows the intent's score before the Match loads. (2) "24-hour time" (opt-in, fotmob.time_24_hour):
  every app call to DateFormat.is24HourFormat, DateFormat.getTimeFormat and DateUtils.formatDateTime goes to
  HourFormat (framework references only). (3) "Use custom font" (build-time): roboto_flex.ttf and
  roboto_medium_numbers.ttf get the user's file; optional medium/bold files are new font resources that the
  flex_* family entries of weight 500-599 / 600+ point at.

2026-12-24 (extension only, no AppTarget change; seen on the emulator): on Compose pages (Transfer Center, TV Schedule)
  the floating bar's Hide on scroll follows the finger, as those pages send no scroll events (#260).

2026-12-23 (extension only, no AppTarget change; runtime NOT_RUN): the floating bar's Hide on scroll slides over
  300 ms with an ease in and out, it looked like it vanished before; the search button stays on screen (#279).

2026-12-17 (245.18750.20261204 same fixture; no AppTarget change; runtime NOT_RUN): #260 "Navigation bar"
  page row (id fotmob.floating_navigation_bar_page, needs the floating bar), the same hxreborn
  NavigationBarPage port as Truecaller: settings in the app's heval_navigation_bar preferences, read when
  the bar is created, GlassConfig constants as defaults. Extension only; the install() hook is unchanged.

2026-12-14 (245.18750.20261204; runtime NOT_RUN, no emulator approval): "Floating navigation bar" (opt-in
  patch, switch fotmob.floating_navigation_bar off by default, restart required): one invoke-static
  FloatingNavigationBar.install(bar) right after MainActivity.onCreate's iput-object of the
  findViewById(id/bottomNavigationView) result (check-cast BottomNavigationView, after setContentView),
  with the iput's value register. At run time (Android 12L+) the bar leaves linearLayout_listColumn for a
  glass FrameLayout at the bottom of activity_main's root FrameLayout; no placeholder keeps its id (Hide
  main tabs and the Snackbar anchor find the real bar), its layer-list background is replaced by the
  surface layer (no divider), the glass hides with the bar when FotMob shows the navigation rail, the
  bottom inset FotMob's rootView insets listener gives the bar is taken off again, and scrolling lists in
  main_fragment get bottom padding (clipToPadding off) above the glass. No layout or resource edits; the
  fotmob extension keeps its default minSdk (Java 17 language level only). Glass code shared with
  Truecaller's port of hxreborn/morphe-patches 55f4dc7 (GPL-3.0, §7(b) credit kept, see NOTICE); any glass
  failure falls back to the stock bar.

2026-12-17 (issue #264, no AppTarget change, static only on 245.18750.20261204, runtime NOT_RUN): FotMob's main
screen has no profile picture, so a long press on the bottom bar's More tab (navigation_more; also on the
navigation rail) opens Patch settings; a tap stays stock, the tab's tooltip gives way. No new bytecode site: Patch
settings now depends on the activity hooks (FotMobApp.onCreate after super), and ActivityHooks.onActivityResumed
calls PatchSettingsShortcut.onResumed on every MainActivity resume (the bar can rebuild its tab views).

2026-12-23 (245.18750.20261204, no AppTarget change; smoke, matcher, CLI apply; runtime NOT_RUN): "Hide league, team and
player tabs" and "Default league, team and player tabs" (both off by default). The three pages build an
ArrayList of the match page's tab descriptors (bo5: title, key, factory, class); the list passes through
PageTabs.hide* before the page uses it. The league page looks up the tab it was opened for by key
(pf7.g, null for a plain open), which PageTabs.leagueStart fills in; the team and player observers call
PageTabs.openTeam / openPlayer right after the adapter got its tabs.

2026-12-24 (same APK, no AppTarget change, seen on the emulator except real alerts): six opt-in patches: "Hide
competition types" (women's, youth, reserves, friendlies), "Hide competitions by name", "Hide finished matches",
"Quiet hours", "Copy match details" and "Hide in line-ups" (ratings, event icons).

2026-12-24 (246.18986.20261214 on an Android 15 emulator, no account; no phone, no push, no widget, no live
match after the last change): fresh start, update from 245 with data kept, tabs, Patch settings, match page and
list, knockout bracket. Found and corrected there: Hide countries / competitions dropped followed leagues (they
read files FotMob only imports now); Spoiler-free left the result on competition and team pages, in the
two-legged tie sheet and as "Agg 5 - 4" in the match header; the pass network introduction was not skipped. All
of it was the same on 245. The tie row (246 gs8.a) is checked in the bytecode only, no screen with it was found.
Added after that: marked results also stay hidden in the last five matches, in who won a knockout tie, in red
cards of the match rows, in search and in the large team widget (item 19 to 22 in SpoilerFreeModePatch.kt).
Still showing one: the next round's box in a bracket, which names the team that went through.

2026-12-24 (246.18986.20261214, no AppTarget change): the competitions picker is sorted by type, the countries picker
by continent; "Only show picked countries" and lower leagues are new. FotMob no longer ships its leagues file
(res/raw/available_leagues), which left the competitions picker empty until the Leagues tab was opened: it now
starts with res/raw/leagues_with_transfers and takes the rest from every match list. No new hook.

## Until 25 December 2026, from inside the entry

2026-10-22: 239.17834.20261016 replaces 238.17794.20261012 (latest version only,
owner 2026-10-19); see the 2026-10-22 note above for what was verified on it.

2026-10-29: 240.17974.20261023 (versionCode 17974, APKMirror arm64/universal, same
CN=Christer Nordvik cert). StaffAccountFingerprint gained the no-arg Boolean shape:
240 has a second method holding the staff address (ks4.b(Lir4;)Z), which made the
string-only fingerprint match twice. All eight patches apply unchanged.

2026-11-02: "Use system font" (opt-in, issue #110) added on 240.17974.20261023,
verified by FotMobSmokeTest and the Morphe matcher (FingerprintProbe, both
OK-unique). It moves the app onto FotMob's own system-font path (its Burmese path):
the static <clinit> that stores `SDK_INT > 27 && language != "my"` into a boolean of
its own class (mf5 in 240) stores false, the static (Context, I, String, I)Typeface
loader that reads SDK_INT and calls both Typeface.create overloads (pae.k, 16 View
callers) returns at once (since the 2026-11-02 follow-up below, through the
extension), and the resource part sets the six font items of style
Base.Theme.FotMob.V26 (values-v26) to the base theme's sans-serif families and
TextAppearance.FotMob.Switch to sans-serif-medium.

2026-11-02 (#110 follow-up): plain sans-serif is still Roboto on devices with their
own UI font, so the patch now carries extensions/fotmob. SystemFontPatch maps
sans-serif / sans-serif-medium / sans-serif-black (and null or "") to the device font
named by the framework strings config_bodyFontFamily / config_bodyFontFamilyMedium,
and passes every call through unchanged when the device has none. The loader (pae.k)
returns SystemFontPatch.create(p2, p3); Compose's PlatformTypefacesApi28 factory
(ComposePlatformTypefaceFingerprint, a library-shape anchor) starts with
p0 = composeFamily(p0); every app-dex Typeface.create(String, int) is redirected to
SystemFontPatch.create (the extension package is excluded, so its own fallback call
stays direct). FingerprintProbe on 240: AppFontFlag (mf5.<clinit>),
ComposePlatformTypeface (n07.a) and TypefaceLoader (pae.k) each OK-unique.
Verified: FotMobSmokeTest, CLI without -f, decompile, and the emulator
with the AOSP font overlay (Source Sans) showing the device font on the match list.
Not verified: a real Pixel (Google Sans Text), other screens, OEM font changers.

2026-11-03 (owner-approved speed work + Patch settings), on 240.17974.20261023,
verified by FotMobSmokeTest and a CLI run without -f; 2026-11-03 emulator: the Patch settings row sits after Support and lists every switch, Turn off animations on runs without a crash (setDurationScale not blocked). The patched dex no longer matches Play's baseline profile (after a speed-profile compile the odex is 1.2 MB vs 26 MB stock), but cold-start medians showed no measurable difference:
- "Patch settings" (host, default on): a row after Support on SettingsActivity
  (manifest activity, name kept): onCreate calls HevalControlsEntry.addRow(this) right
  after setContentView, and the row inflates the stock settings_line_left_icon layout.
  FotMobApp.onCreate (manifest Application) registers extensions/fotmob ActivityHooks
  after super.onCreate() for the display features.
- Converted to switches (ids fotmob.<feature>, default on, Manager defaults unchanged):
  Hide betting content, Disable rating prompts, Disable FotMob+ promo popup (gates at
  index 0) and Use system font (restart; the font flag store goes through a (Z)Z value
  helper, the loader is gated, the extension checks the switch, and the resource part
  no longer edits Base.Theme.FotMob.V26 / TextAppearance.FotMob.Switch in place: it adds
  HevalSystemFontOverlay (+ HevalSystemFontSwitch/-SwitchText), applied to each
  activity's theme in onActivityCreated while the switch is on).
- New switches (opt-in): "Turn off animations" / "Faster animations" (restart; every
  app Settings.Global.getFloat(ContentResolver, String, float) - 11 methods - calls
  AnimationSpeed.getFloat, which changes only animator_duration_scale; ValueAnimator
  duration scale set by reflection on resume, API 33+ listener, API 34+ no activity
  transitions for Off; Off wins) and "Slower live refresh" (MatchActivity's 1 s ticker
  in a switch-merged Runnable, pz.run in 240: the const/16 15 before the if-lt that
  leads to "Refreshing match facts!" goes through an (I)I helper answering 30).
- Disable ads also returns true at once from AudienceNetworkContentProvider.onCreate
  and VungleProvider.onCreate (manifest names). Disable telemetry also stops the
  Remote Config realtime stream (the synchronized (J)V of the class holding
  "/namespaces/firebase:streamFetchInvalidations", p82.e), forces the
  "enable_appsflyer_sdk" read to false (rb5.invokeSuspend; AppsFlyer is never
  initialised, so click.fotmob.com OneLink deep links no longer resolve in the app;
  the firebase.test.lab check is untouched) and returns TRUE from
  EmojiCompatInitializer.create (EmojiCompat stays unconfigured).

2026-11-04: 241.18134.20261030 (versionCode 18134, Play arm64 via gplaydl, same
CN=Christer Nordvik cert) replaces 240.17974.20261023. Every fingerprint still
matches; one change: Team became a Kotlin class, so the field Hide countries /
Hide competitions read by reflection is now "id" (still serialized as "ID", so the
favourites files are unchanged). Verified: FotMobSmokeTest (all 15 patches) and a CLI
run without -f with a decompile of the hook sites. Not run on the emulator.

2026-11-18: updated to version 242.18410.20261117 (versionCode 18410, Play arm64, same
CN=Christer Nordvik cert) replaces 241.18134.20261030. Re-anchored:
- Enable FotMob+ app icons: R8 keeps the MembershipActivity in v0 in two branches and in v5
  (after move-object v5, v0) in the NoEntitlement one, so the activity register is tracked
  from the check-cast through the branch instead of read from the picker calls.
- Hide countries / competitions / Spoiler-free: League, LeagueMatches and Match became
  Kotlin classes (League rawCountryCode/id/parentId/countryName/nameNoLocalization, Match id;
  JSON names unchanged), LeagueMatches is rebuilt through (Collator, League, List, int),
  LiveMatchesAndLeagueRank.<init> gained a SystemMessage parameter.
- Spoiler-free widget: the started checks moved from the row builder into the state
  builder it calls (static (Context, Match, String)); each started check is overridden. The
  separate status label hook is gone (the status text comes from the same branches).
- Show FotMob+ logo: the two drawable ids are looked up by name (ic_fotmob_plus_logo_app_bar
  and ic_fotmob_logo_app_bar; ids moved from 0x7f0802c5 to 0x7f0802cd).
- Turn off / Faster animations: 12 getFloat callers (11 in 241), all redirected.
Verified: FotMobSmokeTest (all 18 patches), a CLI run without -f (all 18 Applied), apkanalyzer
on the picker call, the widget state builder and the logo observer, and an aapt2 string-pool
diff stock vs patched (identical). Runtime NOT_RUN (no emulator approved).

2026-12-01: updated to version 243.18582.20261126 (versionCode 18582, Play arm64, same
CN=Christer Nordvik cert; replaces 242.18410.20261117). The real Morphe matcher on 243 first found
32 of 36 fingerprints unique; the four it could not find (FotMob+ promo config getter, app update
config getter, MatchFacts refresh literal, the tab-from-intent method) were re-anchored, and R8 now
obfuscates the com.fotmob.models.* field names (see the part A note above). Verified: the full
FotMobSmokeTest on 243 and :extensions:fotmob:testDebugUnitTest (fresh runs through the guard), the
real matcher 38 of 38 fingerprints OK-unique, a CLI run without -f with every one of the 29 patches
Applied alone and together (271 methods changed, 0 removed), a register-liveness and cfg check of every
hand-written hook (scratch registers dead on every path), the resolved Spoiler-free/filter names checked
against the real 243 classes, and an aapt2 diff by resource id (no string value changed; only the
Windows case-duplicate id renames and AMOLED/font additions). Per-patch attribution was done for
patches 1-8 only. Runtime NOT_RUN (no emulator approved).

2026-12-10: updated to 245.18750.20261204 (18750, Play arm64, same signer). 2026-12-11:
re-anchored League.countryName, leagueIsSuggested and the refresh ticker; smoke 1/0 (main +
sign-in-only); CLI without -f applied all 24 (output
8B1B6382243D4DC7363A7D0452AD6E010A12999A0515C79479362ED5485CDC53); independent apply
byte-identical. Runtime NOT_RUN.

2026-12-14 (245.18750.20261204, static only, runtime NOT_RUN): "Hide match facts cards" (11 switches,
  all off) passes each Facts card through MatchFactsCards right after the builder's read (yh8.invokeSuspend,
  found by "Should show new insight card"; fields from the MatchCards / OneTimeDownloadCards toString
  labels); insights and referee are hooked where their two sources meet. Every card is null-checked or
  goes through the null-safe hp.d list helper on both paths (read from the smali). "Hide Predictor promos"
  nulls the "predictor_onboarding" object in xh8.invokeSuspend (null = no Predictor link on the poll
  card). "Start on Following" became the "Start tab" choice (Following keeps fotmob.start_on_following;
  Leagues, News added). "Disable FotMob+ promo popup" also forces fotmobplus_show_expire_sheet false
  (resubscribe sheet, mfc.b) through the RemoteConfigRules table.

2026-12-15 (245.18750.20261204, static only, runtime NOT_RUN): Spoiler-free mode hides league tables
  (owner 2026-12-14). FotMob's Table is built only by the table parser and reaches the screen only through
  LeagueTable's sub-table list and its two extra Table fields (dexindex xrefs on 245: readers bl7.a0,
  pfe.b, fi8.b0, xh8, xu5, kvd.emit, nu0, kle, ta9 and LeagueTable.a(I); copies mk7.emit and the parser).
  Every read outside the model's own methods and the LeagueTable builders goes through
  SpoilerFree.leagueTables|leagueTable1|leagueTable2 (empty / null while hidden); each reader already
  size-checks, null-checks or iterates (read from the smali), so each shows its stock "no table" state.
  Fields by anchor: LeagueTable.id after the toString label "', id=", its single List field, its two
  Table fields, Match.matchDate after ",matchDateEx:"; a Table's live matches are found at runtime by
  element type (com.fotmob.models.Match). Marks stay plain match ids; league, parent and kickoff go to
  a side record (heval_fotmob_spoiler_marks) for "Keep final scores hidden".

2026-12-24 (245.18750.20261204 -> 246.18986.20261214, signer unchanged; static only, runtime NOT_RUN):
  real matcher on both versions, 55 of 56 patterns still unique. EventShareTextFingerprint broke: the
  event share text moved into translated resources, so the method takes Resources first; re-anchored on
  " #FotMob" and the Match is found by its parameter type. The Facts builder now asks one Match check,
  j()Z = not started and not cancelled, instead of i()Z plus the status: Spoiler-free mode hooks that one
  (answer true, not false, while hidden). The knockout bracket node keeps the tie in its parameter register
  and reuses the low copy, so both score boxes take the tie from the parameter. New in 246: the FotMob rank card on the match
  page (OneTimeDownloadCards, ", fotMobRankCard="), left out by Spoiler-free mode like the other cards
  that may give the result away. Start-up popups: the same nine with the same tags as 245. The three FotMob
  smoke tests PASS; CLI --validate without -f applies all 40 patches and the default 15; the changed
  methods match those of the 245 patches on 245 (301 each, every difference traced).

## Newer notes

2026-12-25: Animation speed keeps its listener for a changed system setting alive (Android could drop it). WeakListenersTest and the
comparison pass; OUTSTANDING: runtime NOT_RUN on this change.

2026-12-25 (246.18986.20261214): new patch "Skip ad consent form", on by default; it brings Disable ads along, because it is
not proven that the ads wait for an answer.
UMP is renamed here; its loadAndShowConsentFormIfRequired is the only static void that reads "is_pub_misconfigured" and
"consent_status". It now makes the call it makes itself when no form is required (listener, null error) and returns.
- Start: MainActivity.r0 (skipped by stock on the first launch) runs the UMP consent check, whose answer calls that method.
  Nothing waits for it. The consent check still runs, so UMP keeps the status "required"; no choice is written.
- After it: FotMob's listener reads the status and IABTCF_PurposeConsents. Without an answer it logs "User has *not*
  consented to use identifiers" and sets the same Firebase consent values as after a refusal.
- The privacy row in the settings (layout_privacy_policy) runs its own check and loads the form with the other UMP call
  (loadConsentForm). That code is unchanged.
Read in the dex only; not built, matched or run when this was written.

2026-12-26 (246.18986, seen on the emulator): "Animation speed" works, one collapse drew 20 frames, 13 with faster and 4 with
off. No consent form, and the privacy row in Settings still opens it; the stock app showed no form either in two launches, so
that it is skipped is not proven here. Ads without consent: the stock app loaded and showed one, the patched one none.

2026-12-26 (246.18986.20261214): new patch "Copy match statistics" (opt-in, fotmob.copy_statistics), an entry in the match
page's menu that copies the Stats tab as a text table.
- One suspend method builds the tab's rows for the picked period (tr8.invokeSuspend; "statsMode, %s, matchResource: %s"). All
  ways through it meet at a cast of its MatchFact before it reads the shot map; there the hook hands over the rows, the
  MatchFact and the period. It runs on a background thread, so CopyStatistics keeps the rows by match id (the last four
  matches) and formats them when the entry is tapped.
- Four kinds of rows are written: headings, possession, single values and made/percent pairs. The class and field names come
  from their toString labels; the possession row has no toString and is found by its fields and its constructor. Shot map,
  attacking zones and player rows are left out. The sub-heading above the expected goals is a subclass of the heading (za6
  of gx5), so a row counts as the kind of the first known class it extends.
- All labels are FotMob's string resources, so they are translated. The values repeat what the row views do: the row's own
  words, else its number format, never below zero. The period is the text of its button.
- The entry shows once rows exist for the open match and refuses while Spoiler-free hides that match on its page.
- Stock copies a config, a debug log and one long-pressed text, never statistics.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator both
copied tables equal the screen, the entry is only there once Stats was opened, and a match hidden by Spoiler-free mode is
refused.

**2026-12-26.** The row "Hide goal alerts" is "Hide alerts for marked matches" (same id): it always dropped kick-off, line-up and card
alerts too. Section "Match filters" and the row names Hide competitions / Hide countries are the same as in the other sports apps.

**Add TV channels to calendar entries (2026-12-27, 246.18986, switch off).** One static method builds every calendar entry (`fs8.b(Context, Match, String)`:
match page and long-press menu of a match row); it sets no description. FotMob loads the TV listings of all matches for its own lists and makes a new TvSchedules
from every answer. The constructor hands itself to `CalendarTv.remember`, which keeps only the newest (weakly while the switch is off). The entry then asks its map of live
broadcasts by match id, as the app does, and takes the first three names of TvInfo's own station list: the stations the user picked, sorted by name. Stock entry when the
listings are not loaded or none of the picked stations has the match. The builder reuses its match register later, so the call sits right after the end time.
Emulator: the entry has a "TV:" line with three names.
