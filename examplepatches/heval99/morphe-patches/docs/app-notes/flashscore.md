# Flashscore

`eu.livesport.FlashScore_com`, `COMPATIBILITY_FLASHSCORE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-18 against Flashscore 26.9.2 (versionCode 517) supplied from
apks/flashscore. The app is obfuscated, but ads all go through Google's next-generation
Mobile Ads SDK (com.google.android.libraries.ads.mobile.sdk), whose class and method
names are stable library API; the "Disable ads" patch hooks that surface. There is no
Play Billing client at all - the subscription is validated server-side
(/api/v2/android/validate_subscription_v2), so premium cannot be unlocked client-side.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so APKM at the time. Corrected 2026-10-19: apkFileType is now APKS
(the owner's apkcube .apks source, see the field below); APKM bundles still work.

Verified 2026-10-13 against 26.10.2 (versionCode 520, owner-supplied apkcube .apks; same
CN=Pavel Cvetler / LiveSport signer as 26.9.2, v3 verifies on every split): Disable ads
applies unchanged and FlashscoreSmokeTest passes on its base APK.

Verified 2026-10-13 on both 26.9.2 (517) and 26.10.2 (520): FlashscoreSmokeTest applies all
five patches of that moment and asserts every hook (Hide betting content, added later that
day, makes six). Anchors are kept names, stable strings and shape only:
  - Disable ads, extended: the kept AdvertZone's load method ("Unsupported ad provider: ")
    goes GONE and calls the (I)V setMinHeight helper (bookmaker WebView banners too); the
    video media item (toString ", vmapResponse=", ctor (ArrayList, MediaProvider$DrmData,
    String)) gets a null VMAP, so IMA video ads never load.
  - Disable telemetry: AppsFlyerLib subclass start/logEvent/logSession/logAdRevenue;
    Crashlytics via "firebase_crashlytics_collection_enabled" (app wrapper + arbiter) and
    the wrapper ("FirebaseCrashlytics component is not present.") enable method; Apptentive
    register/engage; manifest switches for Firebase Analytics/Performance, ad ID and
    Facebook auto-logging (the Facebook SDK stays initialised for Facebook Login).
  - Disable rating prompts: the settings getBool (" using getBool!") returns false for
    CAN_SHOW_RATING_BANNER / CAN_SHOW_INAPP_RATING.
  - Block marketing popups: remote dialog (ctor "dialogSupport", show "btnGoUrl" over
    EventListActivity), FirebaseInAppMessagingDisplay.displayMessage, InAppStrip parser.
  - Disable update prompts: the SOFT/HARD dialog ("unssupported_version_reporter" class,
    "last_notify_" + Dialog.show()).
Push is untouched: no Firebase Messaging/Installations, notification or OneTrust code is
patched, and the test checks the MESSAGING_EVENT service against the stock APK.
CLI decompile (no -f) shows exactly 45 changed classes, none push-related. On the emulator
(26.10.2) the push token registers with Livesport's token service as in stock, following a
match and the per-match/global notification settings work, and list ads are gone. A
"NotificationsSettingsSportRepository 401" before token registration also occurs on stock.

2026-10-13: "Hide betting content" (default off) added and FlashscoreSmokeTest passes on
26.10.2. The app's own paid "Hide betting content" setting is dead code
(its HIDE_BETTING_CONTENT / HAS_ACTIVE_SUBSCRIPTION prefs are never written, the toggle has
no click handler, and its predicate only hides list odds), so the patch drives the
remote-config odds kill switch the app already uses for geo blocks and underage users:
the config value class (ctor "USER_PREFS_CONFIG_KEY-") routes get() through a new static
helper that answers ODDS_ENABLE, the DETAIL_ODDS_* switches and
DETAIL_SUMMARY_GAMBLING_TEXT_ENABLED with false, DETAIL_BROADCASTING_BOOKMAKERS_DISABLE and
DETAIL_ODDS_SUMMARY_IMAGES_DISABLED with true, BONUS_PROMO_GIFT_ICON_URL with "" and
LEAGUE_DETAIL_HEADER_STRIP_SPORTS_ENABLED with an empty list. The keys are the key enum's
constants (the ctor's 2nd parameter type), resolved by name from its <clinit>; all 15 exist
in both versions. The sponsored strip DTO (toString "SponsoredStripWidgetDTO(sponsoredItems=")
and the bonus strip DTO (toString prefix "BonusStripWidgetDTO(": "(bonuses=" in 26.9.2,
"(summaryBonuses=" in 26.10.2) get empty lists in their constructors. Bookmaker
AdvertZone banners stay with Disable ads; the age-verification flow itself is not touched
(only the league summary params' copy of isAgeVerified is forced false, see below).

2026-10-13, extended after the emulator still showed the league ODDS tab and the "Winner
Odds" (outright) block: neither is behind a remote-config key. The league tab bar comes from
the tab set the API sends, so the league header model (toString
"LeagueDetailHeaderModel(tournamentId=" + ", detailTabs=") routes its constructor's Set
through a new helper that drops the tab-id enum constant named ODDS. The summary only
creates the outright widget when its params' isAgeVerified is true, so the params class
(toString "LeagueDetailSummaryScreenParams(tournamentId=" + ", isAgeVerified=") stores
false there and the widget stays in its Hidden state (renders nothing). FlashscoreSmokeTest
passes on 26.10.2; the CLI-patched 26.10.2 disassembly shows both hooks.

2026-10-13: the 26.9.2 target was dropped at the owner's request; only 26.10.2 is supported.

2026-10-13 emulator run (26.10.2 full-bundle merge, all six patches, stock control): the
league ODDS tab, the match-detail odds section, the bookmaker bonus strip with its 18+ line,
the gift icon and the ad slots are gone; no crashes. List-row odds and bookmaker broadcasting
info were not shown by stock in that region, so they are untested.

2026-10-14: Disable ads also no-ops the next-gen MobileAds (and Companion) setRequestConfiguration,
setUserMutedApp and setUserControlledAppVolume, which throw without init (rule 9).

2026-11-03: 26.11.4 (versionCode 525, Play arm64 build, same signer) checked and NOT taken;
the target stays 26.10.2. Disable ads no longer holds: like 365Scores 14.9.8, R8 repackaged
the next-gen Ads SDK into ads_mobile_sdk.* (only AdActivity and 6 internal classes keep
their names), so the MobileAds, preloader and load hooks find nothing to patch, while the
app's own interstitial manager ("ads_interstitial_display_count") still runs outside
AdvertZone. Block marketing popups also drifted (the dialog show logic moved into
EventListActivity.onResume, and the InAppStrip model moved to
flashplatform/repository/inappStrip/models); both have a tested re-anchor, but the app is
held until Disable ads gets a new app-layer anchor (lead: the ADS_ENABLED remote-config key).

2026-11-04: target moved to 26.11.4 (versionCode 525, Play arm64 split merge, same signer
2c8830db...). FlashscoreSmokeTest applies all six patches. Disable ads now works at the
app layer: the remote-config value class (ctor "USER_PREFS_CONFIG_KEY-") answers the key
enum constants ADS_ENABLED and ADS_AMAZON_ENABLED with false (a second helper chained with
Hide betting content's, shared code in flashscore/shared/RemoteConfigOverrides.kt);
ADS_ENABLED gates AdvertZone, the zone-id resolver, the embedded list/news ad components and
the screens' ad states. AdvertZone still collapses itself ("Unsupported ad provider: "), the
interstitial manager (ctor prefs "ads_interstitial_display_date"/"_count") gets an empty ad
unit id from its only ()String getter (its load entry returns on an empty id), and the VMAP
response is still nulled. The SDK-name hooks were dropped (no MobileAds/preloader/load
classes are left); the SDK may still initialise, but nothing requests an ad. Block
marketing popups re-anchored: EventListActivity.onResume (holds "btnGoUrl") nulls the
dialog model read back from the "dialogSupport" helper right before its null check, and the
InAppStrip parser matches the model by simple name. Runtime not tested yet.

2026-11-05 (#128): "Use system font" (opt-in, two layers). The Compose typography holder
(four static FontListFontFamily fields for livesport, livesport_bold, livesport_extrabold and
flashscore_numbers_regular) is located by shape, and every read of those fields is replaced
with Compose's FontFamily.Default (found through its "FontFamily.Default" toString literal).
The companion resource patch "Use system font (styles)" maps the 32 @font/ references in
res/values/styles.xml to sans-serif / sans-serif-medium / sans-serif-black by weight.
Styles only: decoding the three layouts that also set a font inline would reset the layout
tree the Patch settings row patch edits. Verified: FlashscoreSmokeTest (bytecode reads and
the decoded styles), CLI without -f (aapt2 shows 0x010103ac="sans-serif" and no @font/
left in styles) and the emulator, where the league list and the match screen render the
system font with the text re-flowing at the wider metrics and no truncation. The re-encoded
table leaves every existing string value byte-identical (only sans-serif-black is added to
the pool).

2026-11-06: "Spoof signature" (the Play certificate, SHA-1 fd9fbf3b...bc1, from the v3
signing block of the base split) so Firebase Installations/FCM keep accepting the re-signed
build. "Patch settings": the shared Heval Controls host with a "Patch settings" row in the
app's Settings screen (an include of the stock arrow_row layout inserted before the version
label by a layout patch, because R8 renames ConstraintLayout.LayoutParams in this app, so the
row cannot be added with ConstraintLayout params at runtime). "Animation speed": two opt-in
features (turn off / twice as fast); the app has no Settings.Global.getFloat reads, so the
hook redirects the single ValueAnimator.getDurationScale read (Compose's motion scale) [both wrong, see 2026-12-25] and
AnimationSpeed.init (from App.onCreate, after super) scales ValueAnimator and drops the
activity transitions when animations are off. Verified: FlashscoreSmokeTest (entry call after
setContentView, layout include and re-constraint, getDurationScale redirect, registry ids),
CLI without -f, and the emulator: the row opens the screen, it lists both features, toggling
one shows the restart banner and the app restarts with the switch on and no crash.
"Force edge-to-edge" (opt-in) forces the navigation-bar colour argument at every site that
sets both system bar colours (the three Material edge-to-edge helpers) to transparent, so the
gesture pill shares the content background; the status bar and the icon appearance are left
alone. Verified by FlashscoreSmokeTest (every setNavigationBarColor call is preceded by a zero
constant in its colour register) and by the CLI; the emulator check of the visual result is
still pending.

2026-11-07 (audit fixes): "Use system font" also rewrites the three layouts that set a custom
family inline (duel_detail_header_with_tabs = the match page header, the squad row and the
tooltip), in finalize and one file at a time so the Patch settings row edit survives; its XML
half is now an unnamed dependency instead of the listed "Use system font (styles)". "Force
edge-to-edge" only matters on Android 14 and older: 26.11.4 targets API 36, and Android 15+
ignores setNavigationBarColor for such apps (description says so; not checked on a device).
"Block marketing notifications" finds HandlerInfo.process by shape (its payload type is
R8-renamed) and, like the other switches, is on once the patch is selected.

2026-11-07 (#128 feedback): "Use system font" no longer swaps the four Compose families for
FontFamily.Default (Flashscore's text styles carry no weight, so all Compose text went regular
and looked thinner than the XML views). It now hooks ResourcesCompat.getFont(int, Context)
(t5l.b, the only static (I, Context)Typeface, starts with Context.isRestricted) to return the
system font at the resource's weight (SystemFonts: extrabold 900, bold/medium 500, else 400),
matching the XML half. "Force edge-to-edge" also covers Android 15+: EventListActivity's inset
listener pads android.R.id.content by the navigation bar and leaves the page colour there
(#010a0f under a #00141e tab bar); NavigationBarStrip paints that padding in the tab bar's
colour, read from the rendered bar on each layout. Emulator (API 35, gesture nav): strip and
tab bar both #00141e, bold text still bold; while the loading overlay dims the screen the strip
stays undimmed.

2026-11-12: target moved to 26.11.6 (versionCode 527, Play arm64 split merge, same signer
2c8830db...). No anchor needed changing: the real matcher (FingerprintProbe) finds all 15
Flashscore fingerprints OK-unique on the new APK, the R8 names the notes above mention
(neb, lb6, u0q, zk3, t5l) are unchanged, FlashscoreSmokeTest passes on it, and the CLI applies
all 12 patches without -f. Disassembled: interstitial manager ()String getter returns "",
the remote-config value class carries the morpheAdsGet/morpheBettingGet helpers,
AdvertZone.s() hides the view, the InAppStrip parser returns an empty list, the update
dialog helper and the rating gate return early, EventListActivity.onResume nulls the
dialog model before its null check, HandlerInfo.process checks the switch, App.onCreate
calls AnimationSpeed.init. Runtime not tested. Known gap (found by a later disassembly check, not
caused by this update): Force edge-to-edge's helper for Android 8.0-8.1 has one branch that jumps
past the inserted transparent-colour instruction, so only one of its two paths is forced; it only
affects the navigation-bar colour on those versions. The other two helpers are fully forced. (Fixed 2026-12-22, see below.)

2026-11-14 (#128): the app has a static (Activity)V helper (re.a in 26.11.6) that, on SDK 31+,
reads Configuration.fontWeightAdjustment and writes 1 into the shared live Configuration when
it is above 1; it runs from the base activities' onCreate and onConfigurationChanged. Each
font consumer then saw 300 or 1 depending on timing, so with Bold text on the weight and width
changed between launches. "Use system font" now returns early from it (found by shape: the
only method with an iput of that field; the patch fails if there is more than one).

2026-11-14 (stage A1, 26.11.6, smoke test and CLI only, not run on a device): the remote-config key
resolver (enum constant name -> its static field) no longer scans past a register overwrite, so the
8 constants R8 left without a field (SELF_UPDATE_APP, DETAIL_ODDS_COMPARISON_IMAGES_DISABLED,
DATA_URL_*, AUDIO_COMMENT_HEADER_BUTTON_ENABLED) resolve to nothing instead of the next constant's
field; no key forced before is affected. A forced key can now sit behind a Patch settings switch
(the helper checks HevalSettings.isEnabled(id) and takes the stock path while off). "Hide betting
content" is the switch flashscore.hide_betting (restart required): it also forces the GAMBLE_RESPONSIBLY*
notice keys, and the ODDS tab filter, the isAgeVerified stores and the sponsored/bonus strip
constructors are gated too (the constructors have no local register, so each list parameter goes
through a private static morpheHevalStrip(ArrayList)ArrayList helper that returns a new empty list
while the switch is on and the argument while off). New patches,
each its own switch with restart required, traced from the config key to its UI consumer in the 26.11.6
code (runtime on a device NOT_RUN): "Hide match polls" (MATCH_POLL_ENABLED -> match-detail config
matchPollEnabled -> adds the MATCH_POLL zone to the match page; on by default) and "Hide news"
(MATCH_LIST_FS_NEWS -> the news block in the league match list, FLASHSCORE_NEWS_ENABLED -> the master
check next to it, NEWS_ENABLED -> the NEWS tab on team pages; off by default). Keys that could not be
traced to a view and were left out: BREAKING_NEWS, NEWS_INFO_BOX_ENABLED, PREMIUM_OFFERS (so no
premium-offers switch). "Disable telemetry" also stops Microsoft
Clarity (both initialize overloads and the session calls return Boolean.FALSE, sendCustomEvent and
setCustomTag return false) and forces CLARITY_ENABLED=false and CLARITY_PROJECT_ID="". Skipped on
purpose: ONBOARDING_* (first run only; ONBOARDING_CAMPAIGN is read through an inlined holder get),
AUDIO_COMMENT_* (never read) and WWW_MODAL.

2026-11-14 (26.11.6, smoke test, CLI and aapt2 dump; not run on a device): new opt-in "AMOLED black"
(build-time resource edit, read-only row in Patch settings). The dark theme is night-qualified named
colors (View and Compose read the same resources; Compose goes through R8-named token classes, so no
runtime switch). Eleven night values in res/values-night/colors.xml become #000000: background_primary,
_dualTone, _secondary, _dialog, _highlight, _input, _base, navigationHeader_primary, modalContent_primary
and the tab_bg / event_info_background_non_live night entries (they pointed at background_supportBlack,
which has no night value and is also a text/stroke color, so it is not edited). Light values untouched.
participant_logo_border and fs_support_1 (a border and a divider that followed the
recolored ones) get a night entry with the stock shade.

2026-11-14 (26.11.6, stage B1; FlashscoreSmokeTest and CLI patch without -f plus apkanalyzer; not run on a
device): new "Spoiler-free mode" (Manager default on; switches flashscore.spoiler_free, _notifications,
_lists and the list flashscore.spoiler_events, no restart). A long press on a match list row opens a
small dialog that marks the match (where the root has no click listener, a forwarding click listener keeps
the tap opening the match: AbsListView.performItemClick). Anchors, all resolved at patch time: the duel row binder is the only
instance (row, EventListDuelHolder)V method (m30.d, one return-void, p1/p2 never written); it calls
SpoilerFree.unmaskRow(p2) first and maskRow(p1, p2) before the return. The row's EventModel is the row
class's only field of the class whose toString has "EventModel{sportId=" (ig7.a -> jn7); the event id is
the String field its (String, ...) constructor stores p1 in (jn7.c). The highlighter view is the only
View field of getHighlighterHolder()'s type (br6.a). The neutral name style is the last constant of the
static (ZZ)I style picker the binder calls before setTextAppearance (l1m.g -> 0x7f150857). Pushes:
HandlerEventDuel/NoDuel/Report.isValid(NotificationConfig) return false at entry when the event id (the
String field read after ", eventId=" in the toString that has "NotificationConfig(type=", lth.n) is
marked; that field must also be one HandlerEventDuel.isValid reads. The mask covers the score, part,
penalties, sets and stage cells, the winner marks, the extra row (EventExtraRowHolder.getExtraRowLayout:
aggregate or "Penalties 5-4"), the red-card counts (EventListIndicatorsHolder.getRedCardsHome/Away), the
winner name style and the goal highlight; the score cells are masked first and each later step on its own.
Every kept getter/field SpoilerFree reaches by reflection is checked to be public. The stage-time cell
(StageTimeModel: kick-off time or live minute, no result) is left alone. Known leaks (not covered in v1):
the odds row, the live minute, the match page header (DuelViewHolder and its fillers
a33.D/r44.D/h44.D/r7e.D), the match-detail tabs, the Compose FSMatchRow lists on team and competition
pages, score text updates made outside the row binder, and system-tray FCM notification payloads that
never reach onMessageReceived.

2026-11-14 (26.11.6, stage B2; FlashscoreSmokeTest and CLI patch without -f plus apkanalyzer; not run on a
device): new "Hide competitions" (Manager default off; switch flashscore.hide_competitions and the list
flashscore.hidden_competitions, no restart). The row binder hook and the long press moved into the unnamed
flashscoreMatchRowPatch shared with Spoiler-free mode; its dialog adds "Hide this competition" / "Show this
competition". Anchors, all resolved at patch time: the event filter is the only method with the string
"FILTER_EVENTS: " (nz4.s()); its returned register (v3) is written once by new-instance ArrayList, and
CompetitionFilter.filterEvents(p0, v3) goes right after `iget-object p0, p0, nz4.a:Object; check-cast p0, gg7`
(every return-object follows, no earlier branch skips it). Favourites stay: gg7's only field of the enum
with "FILTER_MYFS" (gg7.q: ex8) is compared by enum name. Elements: "EventEntity{model=" class (na7) -> its
only EventModel field (na7.b: jn7) -> the jn7 field whose class holds one LeagueModel (jn7.e: o9c) -> o9c.c
(mhc, "LeagueModel{name='"). Key: the String field mhc's only ()Z method passes to a static (I, String)Z
(mhc.f, the pinned-league template id); fallback the id after "', id='" (mhc.a = "<sportId>;<header>",
built in di7.H). mhc.f is what the app's LeagueRowModel calls tournamentTemplateId (mhc.l = tournamentId,
mhc.e = tournamentStageId), so a hidden competition covers all its seasons and stages. Label, fixed after the
2026-11-14 emulator run (it saved "1_8bP2bXmH" as its own label because the feed's NAME, mhc.b, is empty for
list leagues): NAME_PART_1 · NAME_PART_2 (mhc.h · mhc.j, the header's prefix and name), resolved via the
feed-key enum's constant ordinals (ohc) and the holder's key switch (o9c.a); the toast shows NAME_PART_2.

2026-12-03 (26.11.6, issue #214; no AppTarget change; smoke test + real matcher OK-unique; runtime NOT_RUN):
All Games and LIVE use the Compose "new updater" lists (eventlist.* fragments), which the row binder hook never
reaches, so the long press and the masks did nothing there. Spoiler-free mode and Hide competitions now route
every sport to the legacy lists by making the new-updater gate (public final (I)Z; shape: Boolean.FALSE,
an Intrinsics call, Boolean.TRUE, ArrayList.contains x2, List.contains; stock s7h.a in 26.11.6, qeh.a in 26.12.1) return false at entry through
SpoilerFree.legacyListsWanted. Stock logic: built-in sport AND NOT in the remote list
NEW_UPDATER_DISABLED_SPORT_IDS (the two debug keys default to off and only the debug-options setters write
them; read statically, not on a device). Takes effect on the next app start or sport
change. Unverified: that the legacy lists render for every sport, the o45 navigation event, team and
competition pages (Compose rows).

2026-12-03: updated to version 26.12.1 (versionCode 530, same signer; FlashscoreSmokeTest + real matcher;
runtime NOT_RUN). Re-anchored: Disable ads' AdvertZone load (the class moved to eu/livesport/ads; found by
"Unsupported ad provider: " alone, no package pin; the interstitial unit-id getter is still the manager's
only ()String and its load entry still checks its length; the new klb.a()Z gate is true only with a
non-empty variant id and no baseline, and is left alone); Hide betting content's league summary flag (the
toString label is now ", isGamblingContentEnabled=", same field; true creates the Winner Odds widget, the
forced false hides it, as isAgeVerified did); Disable rating prompts' getBool (the old method split: the
public final instance (key)Z that logs " using getBool!" is hooked, the static "Undefined default value for "
helper is not; it is also the only caller of that helper and of Sh4.getBoolean for the settings keys).
Disable update prompts: the old SOFT/HARD dialog anchors are gone in 26.12.1 (strings
"unssupported_version_reporter" and "last_notify_"); the remaining SOFT_DIALOG_TRIGGER is the remote
marketing dialog covered by Block marketing popups.

2026-12-03 (26.12.1, three new items; smoke test + real matcher; runtime NOT_RUN):
  - Disable ads step 5: the manifest-declared Meta Audience Network provider
    (com.facebook.ads.AudienceNetworkContentProvider, kept name, new in 26.12.1) onCreate()Z returns true
    at index 0 so the SDK is not started at process start. The Vungle provider is not touched.
  - Disable update prompts (new, replaces the removed one): the app now uses the Play in-app update API.
    EventListActivity.onCreate/onResume call the update manager's getAppUpdateInfo() (lys.a in 26.12.1) and
    attach only a success listener that starts an IMMEDIATE or FLEXIBLE flow. Anchor: the ()Task method
    with a "requestUpdateInfo(%s)" CONTAINS string (the same text is in a void Runnable, ruled out by the
    return type). It returns Tasks.forException(new Exception()) at index 0, so no listener runs.
  - Enable Premium (new, Flashscore Plus): the app stores the Play purchase check ('flashscore_plus' or
    a debug flag) under the DataStore key HAS_ACTIVE_SUBSCRIPTION (enum fyn; found by that string in its
    <clinit>). The only (Z, Continuation)Object method that loads the key constant (h9l.b) gets
    `const/4 p1, 0x1` at index 0, so every write stores true; readers include the ads-enabled interface
    (ads on only without a subscription), Ldtm and Lhha. Unverified: the only proven effect is ads off
    (it overlaps Disable ads) and possibly hidden Plus offers; other Plus benefits, the Lso/DI banner
    route and whether the paywall screens react are not checked; the analytics user property now reports
    true. Server-side Plus content (if any) stays locked. Precondition: the hook only forces writes; h9l.a
    writes after the Play purchases query (or the debug flag), so if that query never answers on a device
    (no Play Store) the flag may never be written; not checked on a device. All fingerprints OK-unique on
    the real matcher (FingerprintProbe: flashscore.ads, .misc.update, .premium).

2026-12-15 (26.12.1, no AppTarget change; FlashscoreSmokeTest; runtime NOT_RUN): more remote-config keys,
forced through the existing config-value helper chain (anchor "USER_PREFS_CONFIG_KEY-"; keys by enum name
in the ml3 <clinit>). Hide news also answers false for MATCH_REPORTS_ENABLED (ml3.M), MATCH_PREVIEWS_ENABLED
(ml3.N) and BREAKING_NEWS (ml3.v0); all three use the "1"/"0" boolean parser (rt8.p / rt8.A with ze4.m) and
are read through the value's get() (stored lazies tu8.q, tu8.r, tu8.P). New "Hide TV listings" (Manager
default off, switch flashscore.hide_tv_listings) answers false for DETAIL_BROADCASTING_ENABLE (ml3.l, the
match-detail Configuration's broadcastingEnabled via ifi.c()). Left out, dead in 26.12.1:
PUSH_NOTIFICATION_NEWS_ENABLED (qu8 case 5) and DETAIL_HIGHLIGHTS_ENABLE (ou8 case 13): tu8's constructor
builds both lazies and discards them, and no other code reads either key, so a "Hide highlights" switch on
that key would change nothing.

2026-12-15 (26.12.1 / 530, same APK SHA-256 86d0abc7...d1f4, merged; signer 2c8830db... from the original
base split per provenance; FlashscoreSmokeTest; runtime NOT_RUN): Spoiler-free mode stage C. Anchors: the
match page tab, standings and match page fragments by kept class names (onCreateView returns), the header
fillers by shape D(Context, Object, Object)V plus the kept field name homeResult, the header holder by its
kept name DuelViewHolder, the stage type by the stage enum's kept names (Scheduled, Live, Finished = 3) and the
EventModel ()Z method that passes the int field to it, the league's stage and season ids by the feed-key enum
names HEADER_ID and TOURNAMENT_ID (the same switch as Hide competitions' TEMPLATE_ID).

2026-12-18 (same 26.12.1 / 530 APK and signer; FlashscoreSmokeTest; runtime NOT_RUN): new opt-in "Hide team
logos" forces PARTICIPANT_LOGO_ENABLED (ml3.t, lazy tu8.c, read by the ImageLoaderView participant loader)
false through the shared config getter; "Block marketing popups" also forces INAPP_STRIP_ENABLED (ml3.l1,
tu8.F0 via tu8.f()) false. New opt-in "Keep screen on" hooks EventListActivity.onResume/onPause (kept class,
framework names). New opt-in "Clean shared links" replaces the EXTRA_TEXT putExtra of the news share, the
only method holding the "https://flashscore.onelink.me/" template and "deep_link_sub1=" strings.

2026-12-22: updated to version 26.12.2 (versionCode 532, same signer), no patch code changed.
FlashscoreSmokeTest PASS, the real matcher found every fingerprint, CLI 2.7.0 --validate without -f applied all
24 patches, stock-vs-patched comparison reviewed. Runtime NOT_RUN.

2026-12-22: "Force edge-to-edge" missed one path: the method that sets both bar colours picks between two
colours, and one of them jumps straight to setNavigationBarColor, past the inserted 0. The insert now takes
the jump too; FlashscoreSmokeTest checks that no jump skips it.

2026-12-23: seen on the emulator (26.12.2, signed out, no Play purchase answer): with Enable Premium applied
HAS_ACTIVE_SUBSCRIPTION is never written and Settings still offers "Upgrade to Flashscore+ / Remove banner
ads", so the precondition noted on 2026-12-03 is real. Banner removal is what that offer advertises, and
Disable ads already does it; Disable ads now also hides the offer (row state SUBSCRIBE -> HIDDEN; enum found
by its three constant names, wvn; MANAGE is left alone).

2026-12-24 (same 26.12.2 / 532 APK and signer; seen on the emulator, except real alerts): ten opt-in patches. Anchors: the log text
"LeagueListDataProvider: build on UI thread" (main competition list, also used by Hide competitions now), the
event model's "is over" check (stage type 3, stage 36) and getStartTime() wrappers, the stage and alert type enums
by constant names and ids, (kotlinx LocalDateTime)String methods by the java.time getters they call, the kept
MatchLineupsParticipant* models with their data's toString labels, (Context, NotificationDataCustom)V with the
notification permission's name, and the match push handlers' one NotificationDataCustom constructor call.

2026-12-24 (26.12.2 / 532, no AppTarget change, seen on the emulator): new opt-in "Hide countries" (by continent,
"Only show picked countries", "Hide countries in one sport") on the hooks of "Hide competitions"; that one's picker
is sorted by sport and type now, and "Hide competition types" has lower leagues. The sport comes from the match
(EventModel's sport enum): the number a league's id starts with is the region.

## Until 25 December 2026, from inside the entry

The owner gets Flashscore from apkcube.com, which serves .apks split archives. The
bundle cannot choose Manager's download site (Morphe's API picks it); the preferred
format and the per-version note point users there instead. APKM still works.

## Newer notes

2026-12-25 (26.12.2 / 532): the animation note above is wrong in two places ("no Settings.Global.getFloat reads",
"Compose's motion scale"). The app reads animator_duration_scale through Settings.Global.getFloat in 9 places, and that is
what Compose follows; the one ValueAnimator.getDurationScale read belongs to androidx's springs. Until now the switches
missed all 9. They go through the extension now (AnimationSpeed.getFloat); FlashscoreAnimationSpeedSmokeTest fails if one
is read directly.

2026-12-25 (26.12.2 / 532), on the emulator with the system scale at 1: the read that Compose follows answers 1 with both
switches off, 0.5 with Faster animations and 0 with Turn off animations. Seen as the returned value during start-up (one
read), not judged by eye on a moving screen.

2026-12-26 (26.12.2, seen on the emulator): starts, no crash. "Animation speed" works: the sport picker drew 61 to 94 frames,
34 to 49 with faster and 9 to 12 with off.

2026-12-26 (26.12.2 / 532): opt-in "Only show matches between two times" (`flashscore.start_times`), a rule in ListRules beside
"Hide finished matches", so no hook of its own. Only scheduled matches and known results go by their start; live, postponed,
interrupted and unknown ones stay. The feed's start is in seconds, read in the phone's time zone. The start counts, the end does
not. A list where nothing fits stays complete (the main list would otherwise lose the whole screen). The patch checks the ids of
the stage type enum: Scheduled 1, Live 2, Finished 3. Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. On the emulator matches outside the times go and live ones stay. Cancelled and
postponed matches always stay, so a day can keep just one of them; a competition's own page still shows all its matches.

**2026-12-26.** Spoiler-free mode and Hide competitions ask for a restart now (the notes above say "no restart"): the app picks its
older or newer lists only when it starts, changes sport or rebuilds its data.

2026-12-27 (owner): "Clean shared links" is selected in Manager. Only `utm_*` parameters and the app advert go; article id, type and
language stay, and a text it does not recognise is shared unchanged (OneLinkCleanerTest).
Seen 2026-12-27: our builds list the country above the league name, stock below it; 4.0.0-dev.9 with its own preselection does so too. The app has
both row styles; probably its Remote Config choice is missing (not traced).

**Hide news with chosen words (2026-12-27, 26.12.2, list empty).** `NewsWords.keep` returns the same list, or a new one without the articles whose title has a word.
Four places: the one method that makes a section of a news page (`ux0.b`, News tab and the news of teams and competitions; the app drops a section without articles
itself, tx0 @421), the article getters of the trending (`jvh.a`) and related (`gsh.a`) blocks (the app shows neither without an article), and the match page's
news (`qs0.j`, a merged class, found by EventNewsComponentsViewState$NewsArticleMedium). The article classes are found by their toString. For lists loaded after the words
were saved. Not covered: news alerts, and an article opened from a link. With words that hide nearly everything a news page can be short until it is scrolled or refreshed.
Emulator: articles with a chosen word are gone from the News tab.
