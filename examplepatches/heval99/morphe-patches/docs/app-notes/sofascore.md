# Sofascore

`com.sofascore.results`, `COMPATIBILITY_SOFASCORE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-11-03: "Hide countries" (opt-in, Patch settings list sofascore.hidden_countries) on
26.10.19. Anchors: the kept model getters SportCategoriesResponse/CategoriesForDateResponse
.getCategories and SearchResponse.getResults, the request lambdas calling the kept Retrofit
methods NetworkCoroutineAPI.sportLiveEvents / getIndexedEventsPage (their case's return), the
country list <clinit> (Country constructor calls, read at patch time for the picker seeds) and
ReleaseApp.onCreate; all OK-unique in FingerprintProbe. Smoke test, CLI without -f (all 18
Sofascore patches) and a disassembly of every hook pass. Emulator
2026-11-03: the picker lists ~241 entries (England, Scotland, Wales, NI separate, plus regions);
with England hidden it is gone from the Today feed, Leagues and competition search after a
restart, back after Clear all; hiding World works. Search teams carry no category, so
teams fall back to Team.getCountry(); players (whose team has no country in search) are
dropped via a team id -> country map filled from team and event results. Seeded country
names win over seen labels ("England Amateur" shares EN). Re-run on the emulator the same
day: England listed on first open, "Arsenal" shows no English teams or players, Clear all
restores them. The Live
tab had no English matches live, so it was not observed.

2026-11-03: "Hide competitions" (opt-in, Patch settings list sofascore.hidden_competitions,
keys = UniqueTournament ids, labels "category · name") on 26.10.19. The hook sites of both
list patches moved into one unnamed patch (sofascoreListFiltersPatch); new anchors there: the
kept getter UniqueTournamentGroupResponse.getUniqueTournaments (a country's competitions in
Leagues) and the request lambda calling NetworkCoroutineAPI.categoryScheduledEvents (an
expanded country of the date feed; ro3, which returns the result via move-object v0, v1).
All eight list anchors OK-unique in FingerprintProbe; smoke test, CLI without -f (all 19
Sofascore patches) and a disassembly of the new sites pass. Not run on the emulator yet.

2026-11-08: "Unlock developer options" (opt-in, off by default) on 26.10.19. The About screen's
password dialog MD5s the typed value and looks it up in a two-entry Set; the patch pins the
Set.contains result true before the if-eqz, so any password opens
DeveloperOptionsFullScreenDialog. Anchored on that (unobfuscated) dialog class plus the
Set.contains shape, not on the handler or the two hashes. The switches write local
DEV_MODE_* SharedPreferences only (sz4.G/wse.h): ADS_TEST_MODE and FORCE_MAIN_INTERSTITIAL
re-enable ad paths and FORCE_TELEMETRY undoes Disable telemetry, hence opt-in and the warning
in the description. Smoke test, CLI without -f and an apkanalyzer dump (const/16 p1, 0x1
before the branch) pass; not run on a device.

2026-11-08 Spoiler-free mode (26.10.26, phase 1): master switch plus notification, match list
and widget switches, anchored on FCMListenerService.onMessageReceived, EventActivity/
LeagueActivity onCreateOptionsMenu and their (Event)V/(UniqueTournament)V methods,
EventListScoreTextView.setText, the row binder (5+ score cells and an Event getter) and the
widget row builder (first_main/second_main ids). Smoke test only; not run on a device.

2026-11-09: added "AMOLED black" (opt-in resource patch: the night values of surface_1 and
surface_P in values-night/colors.xml, each checked against its stock value; surface_0 was
already #000000). A CLI run without -f changed exactly those two values in the resource table
(aapt2 diff, plus the usual case-twin id renames); not run on a device.

2026-11-12 comfort batch on 26.11.03 (versionCode 261103003), no runtime claims. "Compact match
lists" (opt-in resource patch): checks, then shrinks the dp values of res/layout/list_event_row.xml
(root minHeight/paddingVertical, the team name margins, the action_layout height). "Keep screen on"
(runtime switch, off): EventActivity.onResume/onPause by class, name and descriptor. "Clean shared
links" (on): the image share helper found by its three intent strings and (Context, Bitmap,
String, ?) shape, and the highlight link builder found by "utm_source" + "app referrals". "Disable
screenshot prompt" (on): every SharedPreferences.getBoolean read of PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN
(EventActivity/LeagueActivity onStart and the capture callback's two reads). Cleaned share links
point to the plain Sofascore homepage and no longer carry the match target the tracking link had;
Compact match lists shrinks the bell button to 40 dp, below the usual 48 dp touch target. All four fingerprints
OK-unique in FingerprintProbe; smoke test and a CLI run without -f pass.

2026-11-22 Spoiler-free mode now also hides scores in the Compose row model used by the main
Matches tab (coverage of the other screens, such as team, league, live, favourites and match page
lists, is expected from static analysis, not observed) on 26.11.09: the EventRowModel class is found by
its "EventRowModel(eventId=" toString constant, its only constructor masks the score fields of both
team lines and the status text (SpoilerFree.maskRow), and the mapper (found by its (int, int,
Object)Object shape plus three kept Event/FootballEvent calls) notes the Event first for competition
marks. The kickoff time stays; the winner colour, the extra info text and search are not covered.
Smoke test passes; runtime NOT run (no emulator).

2026-11-22 audit on 26.11.09 (static only, no device runtime): the patch set was verified
statically and the smoke test asserts the exact method sets. CLI run (morphe-desktop 2.1.1,
no -f, --unsigned --exclusive --continue-on-error, every one of the 30 Sofascore patches
enabled, including the default-off ones and GmsCore support / Spoof signature): 30 "Applied"
lines, no incompatibility skip, no failure. The 2026-11-18 note below says 31; the helper
resource patch "Disable Facebook telemetry" is now unnamed, which is the likely cause
(list-patches also shows the universal "Remove screenshot restriction", left off here).
Known coverage gaps, not bugs:
  - Compact match lists only reaches res/layout/list_event_row.xml, which on this version is the
    row of the Player and Manager lists; the legacy spoiler row hooks (EventListScoreTextView and
    the row binder) reach the same lists only. The main lists are Compose rows, covered by the
    Compose-row spoiler hooks above.
  - Hide countries / Hide competitions do not filter pinned or favourite leagues fetched by their
    own requests, team/player/tournament pages, the widget or notifications. Hide sports only
    changes the sport list and the selected-sport lookups (its Room queries; since 2026-11-22 also
    the selected-sport setter); screens that load a sport some other way were not traced.
  - Disable telemetry: the TikTok, APM and Aurion start paths were not verified, so those SDKs
    may still start. Crashlytics, AppMeasurementSdk.logEvent and AppsFlyer (start, logEvent,
    logSession and logAdRevenue each need at least one concrete method) fail the patch when
    they match nothing; every concrete method is changed.
  - Disable Facebook SDK: the AudienceNetworkContentProvider.onCreate bytecode step is dead on
    26.11.09 (the provider is not declared in the manifest, checked with apkanalyzer, so it never
    runs); the working part is the manifest flags that turn off Facebook auto-logging and
    advertiser-ID collection.
  - Push and Google sign-in on a re-signed build need GmsCore support + Spoof signature (and a
    MicroG); without them FCM and Firebase's signature check fail (issues #24/#25).
  - Enable Premium: AI insights follow the server's EventHeadFlags.aiInsights flag, not
    getHasPremium (see sofascore/premium/Fingerprints.kt).
Descriptions reworded the same day to match what the patches do (Disable Facebook SDK no
longer promises login, Hide countries/competitions no longer say "even favourites", Clean shared
links names image-share text and highlight links, Block marketing notifications names
banners and pop-ups, not push). Runtime on 26.11.09: NOT run (no device).

2026-11-22 Spoiler-free mode, full time (owner 2026-11-22), same target 26.11.09: a marked match
(or a match of a marked competition) is hidden only while it is not over. One shared decision,
SpoilerFree.hidesScore (Event.getStatusType() is not "finished"; an unknown status hides), now
drives the legacy list rows (markRow), the Compose rows (noteEvent decides per event id with the
status, maskRow follows that decision, the live tick copy keeps it) and the widget row. New
Patch settings option sofascore.spoiler_keep_final ("Keep final scores hidden", off, depends on
the master) keeps finished marked matches hidden until un-marked. getStatusType joins the
reflected getters the patch checks.
Phase 2, same date and target: pushes of a marked match pass only for the full-time result
(notification JSON "icon" "finish") while keep-final is off (pure rule JVM-tested; same smali
site). New switch sofascore.spoiler_match_page (on, depends on the master): every concrete
match header setEvent(Event) below the header base (found by its kept setResultView and
abstract setEvent; 4 on 26.11.09), the base's setResultView and the kept setFootballGoals
hide the result view, goal scorers and collapsed scores; the Details module base's
setVisibility override, the three period score tables (by getLayoutId layouts details_table,
darts_table_score_view, details_table_cricket and their one interface (Event)V method), the
period points graph (EventGraphPoint calls) and the share header (layout
share_match_details_modal_header) are GONE while hidden. Not covered yet: Incidents, baseball
and ice hockey period tables, football momentum, statistics, lineups, commentary, featured
players, the volleyball collapsed score while scrolling, chat messages, search, favourites
outside the Compose rows, team form, standings and the ongoing match notification. Which
screens each hook reaches, and the score reappearing at full time, is inferred statically,
not observed. Smoke test, extension unit tests and a CLI run without -f; runtime NOT run (no
emulator).

2026-11-22 on 26.11.09 (static only, runtime NOT run): Hide countries / Hide competitions also
filter the popular matches at the top of a date in the Matches tab (the request lambda calling
NetworkCoroutineAPI.getPopularEvents(String, String, String, continuation), not its head-to-head
(continuation) overload; result through CountryFilter.filterEventList before its own
return-object). The pinned leagues section (uniqueTournamentScheduledEvents per pinned league,
the same request as a league's page) stays unfiltered on purpose. Hide sports also maps the
selected-sport setter's slug through visibleSport at entry (final (String, Z)V calling
Sports.getEntries + List.contains and storing the home sport getter's static String cache), so
a deep link or notification of a hidden sport selects a visible one. Disable update prompts also
makes the Feed's update card check (static (Context)Z holding "feed_min_version" and
"PREF_FEED_UPDATE_ON_VERSION") return false. All three fingerprints OK-unique in FingerprintProbe;
smoke test, a CLI run without -f (the four patches + Patch settings: 5 Applied) and apkanalyzer
dumps of the three changed methods pass.

2026-11-23 Spoiler-free mode phase 3, same target 26.11.09 (static only, runtime NOT run: no
emulator). Match page surfaces ask one page decision, SpoilerFree.pageHides(Context) (unwrapped
to the Activity, its noted match, the sofascore.spoiler_match_page rule). Tabs: the tab builder
(MatchTabBuilderFingerprint: "DEV_MODE_SHORTEN_AI_RELEVANCE" / "PREF_AI_TAB_OPEN_COUNT" plus the
EventHeadData component1/component2 calls, OK-unique in FingerprintProbe) notes the Event after
component1() and drops Commentary, AI insights, Overs, Scorecard, Games, Lineups, Box score,
Statistics, MMA statistics, Play-by-play, Graphs and Media (by enum constant name, checked
against the tab enum's <clinit>) just before the pager adapter's (List)V call; navigateToTab
(the shared guard's site, found with a wider window) answers Boolean.FALSE for a dropped tab.
Incidents (the sports whose Details tab uses this incidents adapter and its subclasses: football,
basketball, ice hockey and the adapter's other users): the adapter fill method (the one
(List, ?, X, Z, Long)V calling a static (Context, Incident, X) row builder) gets a new empty
list for a hidden page; both period
groupings ((ArrayList, Event)LinkedHashMap reading PeriodIncident and Incident.getHomeScore$default,
one method and its override) clear their input; ShareMatchDetailsModal (kept name) passes all
seven reads of its only ()ArrayList method through shareIncidents. Search (spoiler_lists): the
one (binding, I, Event)V method loading R.string.match_result_template hides its score TextView
before its return. Class-scan finders throw unless their count is exact (no FingerprintProbe
row). The smoke test finds the tab builder as the patch does; the fill, grouping, share, search
and navigateToTab sites it finds by their SpoilerFree call, then checks their shape and that the
rest of each method equals stock. Patch order: the CLI (which orders patches itself) ran Hide
match tabs (the navigateToTab guard) before Spoiler-free mode, the smoke test applies the bundle's
patch set through the same patcher (one @Test, so no reversed-order variant), and the CLI
also ran Spoiler-free mode without the guard; Spoiler-free before the guard was judged by
reading the finder windows (the guard looks 6 instructions on, the Spoiler-free check sits after
the activity cast at +3), not run. Tabs come back at the next head refresh after full time, not
at once (inferred); likewise marking a match on its open page, or a kick-off while it is open,
changes tabs and incidents only at the next head data or incidents delivery, and un-marking a
match whose page is open brings them back only when the page is reopened (the swipe refresh is
disabled in the tab builder). The spoiler_match_page Patch settings row now reads "Hides the
score, tabs and goals of a marked match's page until full time." (id, Manager name and
description unchanged). Not covered: the esports Details game rows (an adapter filled through
the adapter base's list setter from EsportsGamesResponse) and the other Details adapters built
in EventDetailsFragment for tennis, volleyball, darts, table tennis, badminton, aussie rules and
others (26.11.09: k17, zrh, bei, ot5; not traced), baseball and ice hockey period tables, the Details tab's football momentum graph (not traced,
goal markers may remain), Standings / Knockout tabs, featured players and
FeaturedMatchView, the volleyball collapsed score while scrolling, chat text, team form (only
finished matches, matters with Keep final scores hidden), standings form, basic event data and
feed cards, the ongoing match notification. Smoke test, extension unit tests and a CLI run
without -f.

2026-11-23 on 26.11.09 (owner request; static only, runtime NOT run): new Patch settings switch
sofascore.quick_hide ("Hide from pages", off by default, no Manager patch of its own), added by
the shared list hooks, so it comes with Hide countries or Hide competitions and offers only the
actions whose list patch is in. LeagueActivity's onCreateOptionsMenu and its only
(UniqueTournament)V method get a gate at index 0 (chained with Spoiler-free's: the smoke test
and the CLI run gave Spoiler-free's gate first; the other order is the same chain by
construction, not exercised) for "Hide this competition" / "Hide country: <name>"; the Leagues
tab's country row binder (the (I, I, Object)V method of the RecyclerView.ViewHolder holding the
category_header_cell binding, which casts to the CollapsibleCategory model and reads its one
Category field; 26.11.09: ze4.e, model af4) starts with QuickHide.onCountryRow(itemView,
category) for a long press. The Leagues tab's ItemTouchHelper does not start a drag on a long
press (isLongPressDragEnabled is inlined false for its callback), so the long press is free. No
new Fingerprint: the sites are shape scans that fail unless exactly one matches. Smoke test,
extension unit tests, CLI runs without -f (four patches; Hide competitions alone) and
apkanalyzer dumps (registers 5, 5 and 22 unchanged) pass.

2026-11-24 (owner-approved, static only, runtime NOT_RUN): push notifications were failing, so
"Spoof signature" is now on by default ("Needed for match notifications and Google sign-in.";
Firebase sends the Play certificate as X-Android-Cert). "GmsCore support" stays off by default
and its description now warns "Only for phones without Google Play services; notifications stop
unless MicroG RE is installed." (it reroutes the push strings to MicroG RE). Its clone option is
gone (allowClone = false): Spoof signature covers only com.sofascore.results, so a clone
package breaks Firebase. Still NOT_RUN: the owner-reported "works with Spoof signature alone on
real Play services" versus "needs GmsCore + MicroG RE" conflict.

2026-11-29 (owner): "Glass navigation bar" (opt-in, Patch settings sofascore.glass_navigation_bar).
In a dark theme (dark or AMOLED black) the floating bottom pill and its round first-tab button get
their stock colour at 90% opacity, so the list shows faintly through. Only a dark, near-grey sRGB
colour changes: the light theme's white bar, saturated (world-cup team) colours and the shadow stay
stock (a near-black team colour would be tinted too). Anchors: the pill composable by its
"tab_bar_favorites" tag, the button by "specialHighlight" (FingerprintProbe OK-unique); inside them
the colorResource (I,L)J result and the first background (L,J,L)L call are found by shape. Smoke
test, CLI without -f and a stock/patched decompile pass. Emulator (owner-approved, final 90% build
with AMOLED black): light bar unchanged, AMOLED dark bar faintly see-through with legible icons,
the switch row and switch-off (opaque again), stock dark control, no app crash. Not seen: the plain
dark theme at 90% (an 80% build was), the collapsed bar in dark mode.

2026-11-29 (owner: "do all of them"; static only on 26.11.16, runtime NOT_RUN): idea batch. (1) "Block marketing
notifications" also blocks promo push alerts (Patch settings "Block promo alerts", on): the push receiver's
"notification" JSON is read in PromoAlerts and a push whose open.target is a promotion (subscriptions, survey,
ticket-selection, weekly-challenge-leaderboard, fantasy-competition(-create), sofascore-season, featured-tournament,
historical-season, pots-*) returns before it posts; data-only messages and url/login targets pass; the local Pro
offer reminder (EventAiInsightsAlarmReceiver, kept name) returns. (2) "Hide promo sections" gains the Remote
Config keys featured_tournament_afcon_tab_enabled, featured_tournament_popular_players_enabled and
show_world_cup_calendar (each reader reads the key through the same getBoolean and a false answer skips the
section), the text key air_cash_promotion (getString answers "", the model reads it empty) and two pop-up keys,
chat_translate_showDialog (false leaves the prompt to chat admins) and social_sign_in_prompt_countries (empty list).
Not forced: social_enabled, maintenance and update keys, functional and ad keys. (3) "Hide TV channels" (off): the
Details module adder (EventDetailsFragment's one (List, Z)V method) takes its list through DetailModules, which
drops TV_CHANNELS by enum name; the quick link builder (the (Z)ArrayList method whose first call is the quick link
enum's entries) drops TV_SCHEDULE. (4) "Hide predictions and challenges" (off): PREDICTIONS and PICKEM the same
way, WeeklyAlarmReceiver.onReceive returns and WeeklyChallengeWorker's ()Z "notification is on" check answers
false (Hide predictions does not drop the MMA_POSTMATCH_VOTING module: not confirmed as the same feature; the
2026-12-01 phase 5 below drops it on marked matches' pages only). (5) "Skip tips" (on): the reads of
PREF_SHOW_LEAGUES_TOOLTIP,
PREF_SHOW_WEEKLY_STREAK_TOOLTIP and TENNIS_SWITCHER_TOOLTIP_SHOWN answer false (the tennis key is misnamed: it
means "tooltip pending", default true, and the app writes false after showing it)
(direction read from the code after each read; each key has one reader). (6) Spoiler-free mode drops the
momentum, team form, first-leg aggregate, penalty shootout, statistics summary, best-player, ice hockey incident and
graph modules of a hidden match page through the same module hook (read at page open, so un-marking shows them
after the page is reopened). Skipped: the in-app survey (already a "Hide promo pop-ups" switch), the Pro upgrade
sheet (a paywall on tap), competition-level score push blocking (payload unknown), betting tips and motorsport odds
(no gap found in Hide betting content), MMA_POSTMATCH_VOTING, LIVE_ACTION_WIDGET and the TV hide on the push side.
Anchors: kept class names (FCMListenerService, EventDetailsFragment, the two alarm receivers, WeeklyChallengeWorker),
the module and quick link enums by their <clinit> names, the preference keys and Remote Config keys; the
FingerprintProbe found each fingerprint OK-unique. Smoke test and extension unit tests pass; a stock-versus-patched
bytecode diff showed 45 changed methods, all attributed to these hooks (no jadx decompile). The Block promo alerts
switch also blocks fantasy, weekly challenge and ticket alerts, which some users may want. Spoiler-free's module
filter drops its modules for any marked match or competition regardless of status, read at page open (un-marking
needs the page reopened).

2026-12-01 (static only on 26.11.16, runtime NOT_RUN; one target, signatures untouched): (1) Spoiler-free phase 5: the
same module hook now also drops LIVE_ACTION_WIDGET (the live match tracker web view), HIGHLIGHTED_MEDIA_ITEM,
STREAM_VIDEO, FEATURED_PLAYERS, FEATURED_ODDS, ODDS_BUTTON, MMA_POSTMATCH_VOTING, MMA_STRIKE_ZONES and
PREMATCH_STANDINGS from a hidden page (all nine names are in the module enum's <clinit>; that they show a score is read
from their names, not traced). (2) "Open links in browser" (opt-in, sofascore.open_links_in_browser): the static
(Context, String)V Custom Tabs opener (anchor: its EXTRA_DISABLE_DOWNLOAD_BUTTON string plus the void return,
(Context, String) parameters and static flag; the string alone also sits in an ad SDK's builder) gets a gate after its
data-sharing opt-out early return (kept: an opted-out user still gets nothing) and the Custom Tab's new-instance and
constructor call. ExternalLinks.open then opens an http(s) link the way the stock fallback does (the default browser of
https://example.com by package, never "android" nor Sofascore, else the system browser selector), so the link cannot
re-enter the app through its verified links; with NEW_TASK outside an activity; false falls back to the stock code. The other opener (u46.d, called from an ad session coroutine) is an ad SDK click-through, not one
of the app's own links, and is left alone. (3) "24-hour time" (opt-in, sofascore.time_24_hour): every app call to
DateFormat.is24HourFormat(Context) (35 methods) goes to HourFormat.is24HourFormat (true while on, else the framework);
the date format skeletons are not touched, so a label built from a fixed 12-hour pattern stays 12-hour.

2026-12-01 (written on 26.11.16, emulator-checked on 26.11.23 below): "Accent colours" (resource patch, off by default, no fingerprints).
Option `scheme` = one of 16 clubs (ClubColours.kt, hex from colour-reference sites, unverified against club guidelines),
"Material You (Android 12+)" or "Custom colour" (option `customColour`, #RRGGBB). Recolours the plain @color tokens
primary_default (+ _0/_10/_40/_60), primary_highlight, accent_bg_primary_tonal and primary_variant in values/colors.xml and
values-night/colors.xml (each checked against its stock value, a palette rework fails the patch; the night primary_variant
is a grey surface and stays). Surfaces (AMOLED black owns surface_1/surface_P), away_primary* (the same blue, the away team's
colour) and every meaning colour are not touched. Club/custom: computed values with the stock alpha. Day: contrast >= 4.5:1
against surface_0 (#edf1f6). Night: >= 4.5:1 against surface_P (#272c32) AND >= 3:1 for the label on the accent
(on_color_primary #fcfcfe), else the best compromise of the two, see AccentColourMath.kt. Material You: values-v31 and
values-night-v31 point at system_accent1_600 day / _400 night (700 for the day variant; tone 400 because tone 200 gives the
label 1.7:1, at the cost of 4.46:1 against the night surface); the alpha tokens are colour state lists
(res/color-v31, res/color-night-v31, android:alpha). Not followed: literal colours in drawables (73 day and 3 night
drawables carry 374df5/7a84ff bytes, mostly badge/illustration art) and a few literals in code.

2026-12-01 emulator check on 26.11.23 (Android 15 x86_64 image, the arm64 build under translation, lavapipe; the emulator
crashed on its own several times, so the screens come from separate boots): Material You, Chelsea, Chelsea + AMOLED black,
Custom #FFFF00 and Juventus on home, Profile, Settings and Search in light and dark showed no crash, no inflate error
(the colour-state-list profile gradient inflated), no unreadable text, and the live reds stayed red. Not seen: the match
page, dialogs and bottom sheets, signed-in screens, a physical phone. Juventus at night is a neutral grey (#929292), so the
selected tab label looks much like the unselected ones; that is the cost of a black-and-white club colour.

2026-12-02 (verified on 26.11.23, static only, runtime NOT_RUN; no AppTarget change): "Material You backgrounds" (resource
patch, off by default, no options, no fingerprints; Android 12+, everything in -v31 folders so Android 8-11 keeps the stock
colours). Each surface token goes to the system neutral1 palette at the same CIE L* as stock, so every contrast stays what it
is in the stock app whatever the wallpaper: day surface_0 #edf1f6 -> neutral1_50 (tone 95), surface_1 and surface_P #ffffff ->
neutral1_10 (tone 99), surface_2 #80e5e9ef -> colour state list neutral1_100 (lStar 92.2, alpha 0.502); night surface_1
#171c1f -> neutral1_900 (tone 10), surface_P and primary_variant (the dark toolbar) #272c32 -> state list neutral1_800
(lStar 17.8). Every stock value (and the kept night surface_0 #000000 and surface_2 #80000000) is checked first.
Combines with "Accent colours" (disjoint tokens; both append to values-v31 and values-night-v31, shared helper
ResourceColours.kt); refused together with "AMOLED black" (a night-v31 entry outranks values-night): the CLI patcher ran
them in the same order whatever the flag order (Manager's order untested), so the "AMOLED ran first" refusal is the one
that fired (checked end to end); the other direction (a marker file check inside "AMOLED black") is a backup checked by reading the code only. Limits:
the dark page stays black and white cannot carry a tint (day cards tone 99, the page/card gap is 4 L* instead of 5, a faint
day tint); the tinted tokens keep their contrast exactly, but white cards at tone 99 lose about 2.4% of their contrast
(no pair falls below 4.5:1), and that assumes the system palette has the nominal Material tones (true for AOSP; OEM
palettes such as One UI may differ); share cards use surface_0, so shared images get the tint; hard-coded colours (drawables
#edf1f6, #e5e9ef, #171c1f, white dialog/tab/widget backgrounds) stay; MDC default sheets and pickers may stay untinted;
the optional neutral_highlight is not mapped; colour state lists used as background drawables and as theme colours
(colorPrimary at night) are unverified on a device (inflate paths read the default colour, the accent state lists already
ran on an emulator). aapt2 stock-vs-patched diff: only the surface entries change, no string value changes; the compiled
state lists carry the framework lStar (0x01010647) and alpha attribute ids.

2026-12-05 (issue #205, static only, runtime NOT_RUN): "Material You backgrounds" gained the "Dark style"
option: "Tinted page" (default) maps the page/toolbar to neutral1_900, cards and pills to neutral2_800 and
sheets to neutral2_700; "Black page" keeps the page and surface_2 stock, cards neutral1_900 and the toolbar
neutral1_800. Neither combines with "AMOLED black".

2026-12-08 (issue #205, static only, runtime NOT_RUN): the favourites widget follows the same dark style.
The layout body and header now use new widget_background / widget_header_background colours (stock
surface_1 / primary_default; "Tinted page" accent2_800, "Black page" neutral1_900 / neutral1_800), and the
header text/icons use a qualified widget_header_foreground: stock surface_1 below Android 12 (dark on the
stock light night header) and on-primary neutral1_10 in night-v31 (white on the accent header). A darker
night-v31 widget_header_button drawable keeps the refresh chip text readable. The date drawable gets a
night-v31 variant (accent2_700 / neutral1_700); its text is stock n_lv_1 (near-white), not the red event-row
date. The Material You backgrounds bytecode part removes the provider's two setBackgroundColor calls
(body/header) and the header colour calls (five setColorFilter, updated-time setTextColor, progress
setIndeterminateTintList); the widget_stale badge and its stock surface_1 text stay. The body call's
conditional 65% alpha is not kept (the XML body is opaque). SofascoreSmokeTest checks both styles, the
qualified foreground, the header chip, the date drawable, the stale text and the single remaining
setBackgroundColor call; CLI 2.1.1 without -f applied "Disable ads" + "Material You backgrounds" and
dexindex showed the expected removals.

2026-12-08 (issue #213, static only, runtime NOT_RUN): new opt-in "Use custom font" (filePathOption
fontFile, .ttf/.otf, required): replaces all nine res/font files (optimistic_vf, roboto_medium_numbers,
sofascore_mono_regular and the six sofascore_sans weights/widths) with the chosen font bytes. Every XML
style and Compose Typeface.create load reads these resources, so one file covers the app's own text
(system/emoji fallbacks are not changed); bold, condensed and score digits use the same file.
SofascoreSmokeTest (a stock TTF as the custom file; all nine emitted fonts equal it) and CLI without -f;
runtime NOT_RUN.

2026-12-17 (issue #213 follow-up, no AppTarget change, runtime NOT_RUN): a variable font rendered at its default
weight everywhere. "Use custom font" now adds the file once as font/heval_custom_font (optional medium/bold
files as font/heval_custom_font_medium/_bold) and turns each of the nine fonts into a same-name font-family XML
(ids 0x7f090000-8 unchanged) with the resource's weight (400/500/700); a variable font gets 'wght' clamped to its
fvar axis and condensed fonts 'wdth' 75 (clamped) when the font has that axis; static files keep their OS/2
weight. SofascoreSmokeTest (stock optimistic_vf as the variable file, stock bold OTF as the bold file) checks
the ids, entries and decoded XML attributes; CLI 2.7.0 without -f (a variable TTF, wght 300-700, wdth 75-100)
and an aapt2 dump showed only the nine .xml entries and font/heval_custom_font 0x7f090009 as changes.

2026-12-14 (no AppTarget change): removed the "Hide Sevilla and Marseille promotion" switch. Its key only gates a
PromotionBannerView on the Sevilla (2833) and Marseille (1641) team pages, and Block marketing notifications already
keeps every PromotionBannerView GONE.

2026-12-14 (no AppTarget change, static only, runtime NOT_RUN): removed six more Hide promo sections switches, read
on 26.11.30 with dexindex. nba_banner (lui.e), promotion_sfl and promotion_utr (lui.f/h via lui.a): behind the
Promotions setting (Hide betting content forces it off) they only feed PromotionBannerView (lfs.E/G) and, for
SFL/UTR, the "Promotion modal" sheet; Block marketing notifications keeps that view GONE and dismisses the sheet.
featured_tournament_afcon_tab_enabled (window 2025-12-12..2026-01-21 in the AFCON enum) and
featured_tournament_popular_players_enabled (tournament 270 only): AFCON 2025 is over. should_show_world_cup (it
adds the WORLD_CUP main tab, covered by Hide main tabs' featured switch) and show_world_cup_calendar: the 2026
World Cup is over. The Sofa Season key check and the other promo switches stay.

2026-12-14 (no AppTarget change, 26.11.30; runtime NOT_RUN): four additions, anchors read with dexindex and smali.
(1) Hide betting content: every read of the one static BrandingConfig field (jz6.c; 8 reads in 8 methods: the getter
jz6.m, FeedFragment.onResume, pb5/yx coroutines, l7a.S, nue.b/c/d; the two writers are skipped) passes through
SofascoreControls.sponsorBranding, null while the switch is on; each read sits behind the reader's own branding
check whose failed path already yields null. Found by field type, not by the check's strings (u8p.z and u8p.K look
alike). (2) Hide Games tab: the reminder check gcb.d (static (Context)Z holding "games_reminders_enabled") answers
false and GamesReminderWorker.doWork returns Result.success(). (3) Skip tips: the feed home-tab prompt check hf9.B
(PRIMARY_TAB_PROMPT_DISMISSED + NUMBER_OF_FEED_OPENINGS) answers false. (4) Disable telemetry: the app's Facebook
app-event sender ak0.P (STARTS_WITH "FacebookSdk not initialized while attempting logging") returns at once; it
only logs events, Facebook Login does not use it.

2026-12-14 (no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Spoiler-free mode phase 6. The
Details module filter also drops TABLE_VIEW (period score tables of every sport) and now reveals at full time
unless final scores stay hidden; the match page tab filter also drops STANDINGS and CUP_TREE; EventDetailsFragment's
media highlight banner (anchor: the one call to a static (Context, IRecent, MediaHighlightSummaryResponse) builder,
the requireContext() and if-eqz before it) is skipped on a hidden page. Competition and team page standings parked.

2026-12-15 (no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Spoiler-free mode phase 7, new switch
sofascore.spoiler_standings (on, depends on the master). Anchor: the kept model getter
StandingsResponse.getStandings (the only reader of the table list; StandingsTable is deserialized only inside
StandingsResponse); its return passes through SpoilerStandings.standings, which drops a table while a marked
match of its competition and teams is live (row live column liveMatchWinnerCodeColumn, or last seen live), a marked
competition's table while any row is live, and both after full time only with final scores kept hidden. Marks now
store the teams, competition and kickoff next to the event id (old marks are filled in when the match is next seen).

2026-12-15 (later, same switch, static only on 26.11.30, runtime NOT_RUN): knockout trees. Anchor: the kept model
getter CupTreesResponse.getCupTrees (CupTree is deserialized only inside CupTreesResponse; component1/setCupTrees
have no app callers); SpoilerStandings.cupTrees drops a whole tree holding a marked match's tie (event id or both
teams) while the tie is live (CupTreeBlock.eventInProgress) or the match was seen live, or from kick-off on with
final scores kept hidden; a marked competition's tree while any tie is live (unknown competition counts as marked).

2026-12-17 (issue #264, no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Patch settings also opens
on a long press of the toolbar's profile picture (a tap stays stock). Anchor: the kept
MainActivity.onCreateOptionsMenu(Menu)Z and its single MenuInflater.inflate(int, Menu) into p1; right after it
PatchSettingsShortcut.addToMenu(p1) finds the menu_profile item's action view by entry name and sets the long press
(the core's ProfileShortcut). SofascoreSmokeTest checks the call, p1 and the stock findItem that follows.

2026-12-23 (26.12.07, no AppTarget change, seen on the emulator): three opt-in patches. "Hide competition, team
and player tabs" filters the list the shared page adapter gets. "Simpler match rows" takes the logo out of the
two team line constructors, the bell and the two small icons where the Compose row draws them; no match with a
live stream or fan update icon came up, so those two are static only. "Hide trending matches" answers null from
the date page's loader of its popular matches, before the request is sent.

2026-12-24 (26.12.07, no AppTarget change, seen on the emulator except real alerts): eight opt-in patches. "Hide
finished matches" and "Hide competition types" (women's, youth, friendlies) filter the lists of the Matches and Live
tabs per match; pinned leagues only follow the finished rule. "Quiet hours" and "Separate red card and penalty
alerts" act where a push becomes a notification. "Copy match details", "Hide in line-ups", "Hide player sheet
sections" and "Add the stadium to calendar entries" each change one page. The number beside a country is the
server's and still counts hidden matches.

2026-12-24 (26.12.14, no AppTarget change, seen on the emulator): the competitions picker is sorted by sport and
type, the countries picker by continent. New with "Hide countries": "Only show picked countries" and "Hide countries
in one sport"; new with "Hide competition types": lower leagues (told by name and country). No new hook. The app
names a competition only once its country is opened, so the picker fills up from there.

## Until 25 December 2026, from inside the entry

"version = null" means the patch works with the latest app target
and is expected to work with all future app targets.

It is highly recommended to always include the exact app version you developed your patches for
or the last version you have confirmed as 100% working.
History (26.07.27 to 26.09.14 were supported until 2026-10-12, see the last note):

Verified 2026-09-17: 26.08.24 (the build users reported failing with a
NullPointerException in Disable telemetry - issue #7) patches cleanly with all
5 patches. The crash came from returnEarly() being applied to an abstract
AppsFlyerLib.logEvent declaration; the fingerprint now requires an actual
method body, and the emitted bytecode was checked on this version.

Verified 2026-09-17 against com.sofascore.results 26.09.07 (versionCode 260907002,
universal, Android 12L+). This build shuffled a lot: the app-level premium gates
the old "Enable Premium" fingerprints targeted (aiInsights/removeAds/PremiumToken/
isPremium) are gone, FirebaseAnalytics.logEvent was removed, Adjust is no longer
bundled and the Facebook/Crashlytics SDK classes are R8-renamed (Crashlytics: superseded 2026-12-01, the public class is kept again). The patches were
re-anchored:
  - Disable ads: unchanged; UserAccount getForceAds/getForceHideAds/getHasServerAds
    are still unobfuscated.
  - Enable Premium: forces UserAccount.getHasPremium() and ProfileData.getHasPremium(),
    the two boxed-Boolean flags (as believed then; the 2026-11-22 audit on 26.11.09
    found no AI insights gate behind them, see sofascore/premium/Fingerprints.kt).
  - Disable telemetry: AppsFlyer Lib subclass logEvent, AppMeasurementSdk.logEvent,
    and Crashlytics (located via its collection-enabled SharedPreferences key).
  - Disable Facebook SDK: AudienceNetworkContentProvider onCreate only, plus
    manifest flags disabling FB auto-log/advertiser-ID. FacebookInitProvider
    must NOT be killed: the login screen builds FB Login handlers and crashes
    with "SDK has not been initialized" without sdkInitialize() (issue #24,
    fixed 2026-09-30; verified on 26.09.14).
The "Block marketing notifications" patch dismisses two in-app promo
sheets only; it cannot affect push. Missing match alerts on re-signed
builds traced to push delivery itself (issue #25); "GmsCore support" and
"Spoof signature" (added 2026-10-12) cover that.
  - Block marketing notifications: PromotionModal / tennis promo bottom sheet
    onViewCreated dismiss the sheet before it renders.
The "Disable Play Integrity" patch was dropped: this build does not bundle the
Play Integrity classes (the AppsFlyer SDK only references them, behind a catch),
so the patch had nothing to patch.
All 5 patches that existed then apply cleanly; SofascoreSmokeTest asserts the emitted bytecode.

Re-verified 2026-09-28 against 26.09.14 (versionCode 260914002, from
APKMirror): all 5 patches apply unchanged and the decompiled output shows
the same forced values (getHasPremium -> TRUE, ad flags false).

Verified 2026-10-07 against 26.09.28 (versionCode 260928002, APKPure bundle
merged). The tennis AI-insights promo sheet was removed in this build, so Block
marketing notifications treats it as optional (PromotionModal stays required)
and now also keeps the PromotionBannerView / PromotionalOffersBannerView
promotion banners GONE. The other four patches apply unchanged. Enable Premium's
description now states that server-served premium content (AI insights) is
not unlocked (issue #32).

2026-10-12, 26.09.28 (still the latest on APKMirror): added "GmsCore support"
(shared builder, off by default; FCM push via FCMListenerService and Google login
via androidx.credentials GetGoogleIdOption, launch activity main.start.StartActivity;
here R8 inlined isGooglePlayServicesAvailable into GoogleApiAvailabilityLight.b, so
the shared fingerprint now anchors on its signature warning) and "Spoof signature"
(CN=Sofa Score cert, SHA-1 e235776b...4d23, from the APKMirror base APK; Firebase
checks it, issues #24/#25). Block marketing notifications now also no-ops every
FirebaseInAppMessagingDisplay.displayMessage, so FIAM campaign popups never show.
Assessed and rejected: forcing UserAccount.isLoggedIn (predictions, sync, chat all
need a real server token), update/review prompts (no Play Core, no custom update
screen), odds/betting, paywall and survey/popup surfaces (server-driven). The older
targets were dropped: the new patches were only verified on 26.09.28.

2026-10-17: updated to version 26.10.05 (versionCode 261005002; signer CN=Sofa Score,
cert SHA-256 ecd3a2c9...9f841, SHA-1 unchanged). Every existing anchor stayed unique;
only R8 names moved. 26.09.28 was dropped (latest verified version only). Changes:
  - Shared GmsCore support: ensurePlayServicesAvailable is a(Context)V here (R8 dropped
    the version parameter), so the old (Context, int) fingerprint never matched; it now
    matches (Context), (Context, int) and (int, Context) and fails when missed.
  - New "Hide betting content" (off by default, like Flashscore's), anchored on
    preference keys plus shape: the static (Context, SharedPreferences)Z odds decision
    ("PREF_PROVIDER_ODDS_ENABLE"; 11 methods hold the key, only this one has the
    shape) -> false; EventHeadFlags getAdditionalOdds /
    getAdditionalOddsComparison / getRecommendedPrematchOdds (kept model) -> false; the
    static (Context)String Bet365 open-account link (URL prefix) -> null (both callers
    null-check); the static (Context)Z "PREF_PROMOTIONS_ENABLE" -> false; the static
    (Context)Z "ODDS_PROVIDERS_DISABLED" -> true (hides the dead odds settings row).
    This supersedes the "odds/betting" rejection above for these client-side gates.
  - Disable ads: getHasServerAds() false made the one-time "Active subscription"
    upgrade sheet open for everyone. Its modal-queue predicate (found through the
    "Active subscription" modal's <clinit> and the "PR_XAIST" key) now reads
    hasServerAds as true, so the sheet is never queued.
  - New "Disable rating prompts": the "Rating Info" modal predicate reads
    "ask_review_v3" as false, so the rating dialog is never queued (the modal queue
    never waits for a dismiss). This supersedes the "review prompts" rejection above:
    the dialog is the app's own (Play's review API isn't bundled).
  - The unused FacebookInitProviderFingerprint was removed.

Decompile-checked 2026-10-17 (CLI, no -f, all 10 patches Applied; every hook above,
the ServiceCheck return-void and the extension's "sign-in and notifications" text
match). Emulator 2026-10-17 (morphe-play, MicroG RE installed, stock control with the
same test key): patched cold-starts x2 with no crash; no upgrade sheet; the list and
match-page test banners are gone; the bet365 1X2 "Ad" odds block and 18+ text are
gone, there is no Odds tab, and Settings > Odds is hidden; no MicroG warning;
the C2DM register reaches MicroG RE with no error (no token logged). The battery
dialog didn't show (StartActivity finishes first; a known gap of the check).

2026-10-19 (issue list; smoke test): Disable telemetry now no-ops AppsFlyer's
start, logSession, logAdRevenue and every logEvent overload (the Flashscore
approach: every concrete void of those names on the AppsFlyerLib subclass;
previously only the 4-arg logEvent), and forces the Firebase Analytics manifest
switch "firebase_analytics_collection_deactivated" to read as true in the
bytecode (the Truecaller approach; zzal.k0 reads it through the config helper
Boolean zzal.j0(String) here, and the read's result is overwritten with
Boolean.TRUE right after its move-result-object), so measurement never starts
and the automatic first_open / session_start / screen_view events stop. No
resource patch: a manifest edit would re-encode the whole resource table.

Rule 12 (2026-10-19 audit): the resource table is still re-encoded by the
default-on Disable Facebook SDK (its manifest flags) and by GmsCore support, and
that strips the literal surrounding quotes of the Arabic (values-ar)
string/fantasy_rebuild_squad_token. Not checked at runtime. (Finding of 2026-10-19; the
2026-11-18 aapt2 diff on 26.11.09 below found no changed values, so it is open whether
the quote stripping still happens.)

2026-10-22: updated to version 26.10.12 (versionCode 261012002; APKMirror bundle,
signer CN=Sofa Score cert SHA-256 ecd3a2c9...f841, identical on APKPure). All 9 patches
apply unchanged: SofascoreSmokeTest passes, and the Morphe matcher (FingerprintProbe)
resolves 14 of 15 fingerprints uniquely - the 15th, TennisPromoSheet, is the documented
optional sheet removed in 26.09.28. 26.10.05 was dropped (latest verified version only).

2026-10-22 additions on 26.10.12 (owner-approved; all three new fingerprints OK-unique
in FingerprintProbe, asserted in SofascoreSmokeTest):
  - Disable telemetry, "Sofascore NATS analytics": the app's own first-party event
    sender (sends user_id, analytics_user_id, account id, advertising id, device info
    and geo with every event) returns early. Anchor: (String, FirebaseBundle)V shape
    plus "event_date" + "event_timestamp" (b9e.c here). The method never references
    the NATS client or the live-update connection, which stay untouched.
  - Disable telemetry, "Firebase Performance off": isPerformanceMonitoringEnabled
    (vp3.o here) returns false. Anchor: no-arg Z holding "fpr_enabled",
    "fpr_disabled_android_versions" and "com.google.firebase.perf.SdkEnabled".
  - Disable ads, "skip ad SDK start-up": ReleaseApp's no-arg void consent method
    ("ad_personalization" + "analytics_storage"; ReleaseApp is the unobfuscated
    manifest Application class) loses its single
    Thread.start() (the patch fails on any other count), so the background thread
    that sets ad consent and starts Mintegral/Unity/Moloco/Pangle/Equativ/Nimbus/
    AppHarbr and MobileAds.initialize never runs; the Firebase consent code stays
    and the shared R8 runnable's run() is untouched. Rule 9: every MobileAds static
    void is neutralised too (setAppVolume/setAppMuted come from the init listener and
    AppHarbr, openDebugMenu from the hidden developer options). The banner,
    interstitial, rewarded and IMA preroll load paths were traced: all are gated by the ad-free flags Disable ads already forces and by
    PREF_AD_ADAPTER_INITIALISED (stays false without init), so no GMA load hooks.
  - UserAccount.getDataSharingOptOut is deliberately NOT forced: it is serialized
    with the account and synced to the user's Sofascore account, so forcing it
    would change a server-side account setting, not just this device.
  Status: smoke test, Morphe matcher and CLI decompile check (all 9 patches Applied
  without -f; only the 3 new methods changed vs the earlier verification). Emulator
  (stock control, all 9 patches): no crash/ANR/MobileAds error; the stock Unity,
  Mintegral, Pangle, InMobi, Audience Network and AdMob data files and the fireperf
  settings fetch are absent in patched; live scores still update (clock and new
  incidents on a live match). Push, MicroG sign-in and the NATS transport not observed.
  The rule-9 MobileAds statics step was added after those runs: it is covered by
  SofascoreSmokeTest and a separate CLI decompile check, not by the emulator run.

2026-10-28: updated to 26.10.19 (versionCode 261019002, APKPure XAPK, armeabi-v7a
only, signer unchanged). All seven patches apply unchanged: the smoke test passes,
CLI without -f applies all seven, and the patched UserAccount gates decompile to
getForceAds=false, getForceHideAds=true, getHasServerAds=false. No emulator run (the
bundle is 32-bit ARM only).

2026-11-03: Heval Controls framework on 26.10.19 (Play arm64 fixture, vc 261019002).
Host: "Patch settings" (the UI name since 2026-11-03, was "Heval Controls") with a row
after "Preferences" in Settings (SettingsFragment's (View, Bundle)V onViewCreated
work, O here, calls HevalControlsEntry.addRow(root) first;
the row is a second ProfileClickableRowView). Runtime switches (Manager defaults kept):
  - Disable rating prompts, Hide betting content, Block marketing notifications are now
    feature patches (same names/descriptions). Rating no longer forces "ask_review_v3":
    the modal queue hook below drops "Rating Info". Betting: the same 5 sites, gated;
    the three EventHeadFlags getters have no local register, so they answer
    `flag && !isEnabled` right before their return. Marketing: the same sheets, banners
    and FIAM displays, gated (FIAM stubs that are already return-void are skipped).
  - New Hide AI insights (EventHeadFlags.getAiInsights) and Hide match tabs (7 getters:
    commentary, crowdsourcing, media, graphs, standings, cup tree, matches), plus a guard
    in navigateToTab (inlined into a Function1 lambda: the cast to the tab enum, found by
    its <clinit> names, followed by a cast to EventActivity) so a hidden tab is not added
    back.
  - New Hide promo pop-ups: the modal queue's enqueue ((descriptor)Z holding
    "last_shown_pop_up_timestamp", for the MANUAL modals) and its suspend evaluator
    ((descriptor, ...)Serializable in the same class, for the startup list) ask
    hideModal(name) first. The descriptor base is the "Rating Info" descriptor's
    superclass. Consent and Active subscription modals have no switch.
  - New Hide sports (25 switches, restart required): the Room results of
    "SELECT * FROM sport_order ..." and "SELECT sportName ... ORDER BY" (two lambdas) are
    filtered, the "isSelected = 1" results and the PREF_HOME_SPORT_V2 getter map a hidden
    selection to the first visible sport. Never empty; no DELETE exists, so no row is lost.
  - New Hide promo sections (10 Remote Config keys, restart required): Remote Config
    getBoolean (instance (String)Z reading the value handler's Patterns; the handler is
    found by "^(1|true|t|yes|y|on)$") asks hidePromoSection(key) first. What each key
    shows was read from call sites only.
FingerprintProbe: SettingsFragmentViewCreated and HomeSport OK-unique; all older ones
unchanged (TennisPromoSheet stays the documented optional miss). Smoke test green.

2026-11-03 emulator (patched build of the release batch, stock control): cold start OK, the Patch settings row sits after Preferences, Hide Tennis removed Tennis from the sport strip and picker after a restart.

2026-11-03 speed work on 26.10.19 (owner-approved):
  - Disable ads also skips the ad SDK start-up components, in bytecode (the patch has
    no resource pass): onCreate()Z of IronsourceLifecycleProvider,
    LevelPlayActivityLifecycleProvider, MBComponentLifecycleProvider and VungleProvider
    returns true, and Unity's AdsSdkInitializer.create(Context)Object returns
    Boolean.FALSE (all manifest-named, so the names are kept). An absent class is
    skipped. PicassoProvider is left alone (only stores a context; Picasso.get()
    throws without it).
  - Disable telemetry: FIAM's data-collection getter (no-arg Z holding
    "firebase_inapp_messaging_auto_data_collection_enabled" + "auto_init", p5d.T here)
    returns false, so no campaign fetch; EmojiCompatInitializer.create returns
    Boolean.FALSE (all 17 EmojiCompat.get() users are androidx code behind
    isConfigured()). AppsFlyer init is left: start/logEvent/logSession are already
    no-ops, init only sets local state in an obfuscated coroutine (with the deep-link
    subscription), and the invite-link generator reads its UID.
  - New Animation speed (opt-in; switches "Turn off animations" and "Faster
    animations", both off, restart): ReleaseApp.onCreate()V calls AnimationSpeed.init
    first, and all 12 Settings.Global.getFloat(ContentResolver, String, F) callers
    (all read "animator_duration_scale") call the extension's same-signature getFloat.
  - New Slower widget refresh (opt-in switch, off): the static (Context)V holding
    "enqueueUniquePeriodic_widget_periodic_refresh" and const-class
    WidgetPeriodicRefreshWorker (kv9.U here) passes its 1800000 interval through
    widgetRefreshInterval before the iput-wide (1 h while on; the 5 min flex stays).
  FingerprintProbe: ReleaseAppOnCreate, InAppMessagingDataCollection and
  WidgetPeriodicRefresh OK-unique. Smoke test and CLI without -f (all 17 patches) pass,
  and every changed site was checked in the patched APK. 2026-11-03 emulator: cold start OK, the Speed & battery switches are listed, Turn off animations on + restart runs without a crash; cold-start medians after speed-profile were the same as stock.

2026-11-04: updated to 26.10.26 (versionCode 261026004, Play arm64 via gplaydl, signer
unchanged ecd3a2c9...f841). R8 split ReleaseApp: it now extends an obfuscated abstract
base (ds0 here) that holds the old onCreate body and the consent method. Two fixes:
  - Disable ads: AdSdkStartupFingerprint drops the ReleaseApp defining class and adds a
    Thread.start() call filter (the shared R8 runnable's run()V holds the same consent
    strings but starts no thread); the patch fails unless the match is declared by
    ReleaseApp or one of its superclasses. ReleaseApp.onCreate (Animation speed, Hide
    countries) is still the override that calls super, so those hooks are unchanged.
  - Hide sports: the shared Room lambda now reuses the selected-sport SQL register for
    the other queries, each loading its own SQL right before its prepare call, so those
    prepare calls are no longer counted as selected-sport sites.
  New in this build: an "Aurion" ad network (com.aurion11.sirius, Remote Config
  "aurion_ads_enabled") as an extra unit of the interstitial/rewarded placements. Its
  network choice sits behind the same placement config; that it is gated by the ad-free
  flags was not traced.
  FingerprintProbe: every fingerprint OK-unique except the documented optional
  TennisPromoSheet.

2026-11-06, same build, three new patches:
  - Disable update prompts: the in-app update helper (o7o here, built with
    (ComponentActivity, I); superseded 2026-12-01: 26.11.23 takes (ComponentActivity)) returns at once from its Play Core check
    ((Context, launcher)V calling Task.addOnSuccessListener) and its flow
    ((AppUpdateInfo, launcher)V calling PendingIntent.getIntentSender). The check's
    listener forces an immediate update when Remote Config "force_update_to_version"
    is above the build (16172 on the server on 2026-11-06) or the update is 60+ days
    old; MainActivity.onStart resumes through the same flow method.
  - Hide match chat (Patch settings): the Chat button is the ExtendedFloatingActionButton
    with id floating_action_button in four layouts. The helper that shows it (static
    (EFAB, Function0)V with "PREF_CHAT_SHOW_ANIMATED_CHAT_ICON") and the button's (I)V
    motion method ask SofascoreControls.hideChatButton first; the extension keeps the
    chat button GONE with a pre-draw guard (three pages also set its visibility).
  - Hide main tabs (Patch settings): the tab list builder (static ArrayList(Context,
    String) reading "should_show_world_cup", over the tab enum naming MATCHES ..
    FANTASY) passes its result through SofascoreControls.filterMainTabs. A hidden tab's
    deep link finds no page (MainActivity's select-tab lookup gets -1 and does nothing).
  Not added (server values read on the emulator 2026-11-06): forcing hidden features
  on (team calendar, new box score, basketball rating, sort by final score, enhanced
  images are already true on the server) and "chat_translate_showDialog" (it gates the
  chat translation feature itself, not a pop-up).

2026-11-11: updated to 26.11.03 (versionCode 261103003, signer unchanged
ecd3a2c9...f841). The launcher entry changed: main.start.StartActivity is now an
<activity-alias> targeting main.MainActivity (MAIN/LAUNCHER), so GmsCore support hooks
MainActivity.onCreate(Bundle) (public final, p0 is the Activity) instead of
StartActivity.onCreate. Two more patches needed re-anchoring:
  - Hide sports: R8 split the shared Room lambda (rows + selected sport in one class,
    names + selected sport in another, names alone in a third) and every query now loads
    its SQL right before its own prepare call; a selected-sport site is a prepare call
    whose nearest preceding SQL load is the selected-sport one.
  - Unlock developer options: a Compose lambda now also opens the developer dialog behind
    an unrelated Set.contains; the password gate is picked by String.getBytes (the typed
    value is hashed) shortly before its contains call.
  Every other fingerprint resolved unchanged except the documented optional
  TennisPromoSheet (gone since 26.09.28). Smoke test passes.

2026-11-11, 26.11.03: new Patch settings switch "Turn off video autoplay" (off by
  default, Display). Anchor: the embedded YouTube player's load-or-cue helper (vmp.c in
  26.10.26, hep.c in 26.11.03), found as a static (?, Z, String, F)V holding both
  "loadVideo" and "cueVideo" (the only other "cueVideo" holder is the player's command
  runnable). The method has no local register, so the Z argument goes through a new
  (Z)Z helper on its class that answers false while the switch is on, so the player cues
  instead of loading. Block marketing notifications no longer looks for the tennis promo
  sheet (gone since 26.09.28). Manual play is unaffected (it sends "playVideo", not this
  helper). Not covered: in the Shorts viewer a swipe to the next short sends "loadVideo"
  directly, so only the first short is cued; after a player error the library's resumer
  re-cues instead of resuming. FingerprintProbe OK-unique on 26.10.26 (vmp.c); on
  26.11.03 the smoke test (real matcher, exactly one match) and dexindex; CLI patch
  without -f; not run on a device.

2026-11-18: updated to version 26.11.09 (versionCode 261109002, signer unchanged).
Re-anchored: Hide sports (queries now prepared several times per lambda class) and Slower widget refresh (the
scheduler builds PeriodicWorkRequest.Builder(Class, 30, TimeUnit.MINUTES), hooked by SofascoreControls.widgetRefreshMinutes).
Smoke test (real matcher) green; CLI without -f, all 31 patches Applied; changed sites checked
with apkanalyzer; aapt2 string diff on 26.11.09 showed no changed values (checked 2026-11-18); not run on a device.

2026-11-24: updated to version 26.11.16 (versionCode 261116002, Google Play arm64-v8a, signer
CN=Sofa Score unchanged). Two sites moved: Disable ads (the ad SDK start-up Thread.start is
now in the invokeSuspend of the coroutine the consent method launches; found by the
VunglePrivacySettings.setGDPRStatus + Thread.start calls) and Hide sports (the rows
query is held by two lambda classes, the selected-sport query by one). Smoke test (real
matcher) and CLI patch without -f checked on it; not run on a device.

2026-12-01: updated to version 26.11.23 (versionCode 261123002, APKPure arm64, developer signer
unchanged; Play still serves 26.11.16). Re-anchored, static only, runtime NOT_RUN: (1) Disable telemetry:
Crashlytics' wrapper lost its Throwable method, but the public FirebaseCrashlytics class is kept again, so
recordException (both overloads), log and setCustomKey return early on it (collection getter step kept);
new Crashlytics NDK (kept FirebaseCrashlyticsNdk): prepareNativeSession and installSignalHandler return early
so no signal handler/Crashpad is installed (hasCrashDataForCurrentSession reads a never-set session id and
answers false; Java-side safety by reading, not run). (2) Hide promo sections: the Remote Config key is now
should_show_sofa_season_2026 and the patch fails when it is gone. (3) Disable update prompts: the update
helper's constructor lost its int parameter (now (ComponentActivity)); the patch and the test accept that.
(4) Hide sports: the lambda class that holds the names query also loads the column name "sportOrder" into
the same register, so the SQL-register scan now counts only SELECT/UPDATE/DELETE/INSERT loads as reloads.
(5) New opt-in "Hide Games tab" switch (sofascore.hide_main_tab_games, default off; the main-tab list gained
a GAMES constant). Every other anchor survived with R8 renames only (the 51 fingerprints are unique on the
real matcher, all patch tests green). Verified: CLI without -f with all 39 patches applied together and each
alone, a whole-APK method diff (0 removed; the 512 changed methods all belong to patch families), the
Crashlytics/NDK, update-prompt and Hide sports sites at instruction level with their callers, and an aapt2
diff by resource id (only the accent tokens and AMOLED surfaces change; no string changes). Not covered: the
American-football drive/field views and the "Graphics" tab (layout names only) for a marked game's score; the
new Season 26 recap flow is behind the same switch as the 2026 key.

2026-12-01 on 26.11.23 (static only, runtime NOT_RUN): two new opt-in choices in Patch settings. "Start sport"
(13 sports, default Normal): the home sport getter (static (Context)String holding PREF_HOME_SPORT_V2, the main
screen ViewModel's start sport) gets StartSport.take() at index 0; its once-per-process answer is stored into
the getter's own static String cache, only while that cache is still null (cold start; a notification, deep link or restored state wins); a sport hidden by Hide sports gets no answer; the sport chip row (sport_order.isSelected) is not runtime-checked. "Date order" (day, month or
year first, default Normal): the one skeleton-to-pattern lookup (static (String, Locale)String with
Locale.Builder.setScript and ConcurrentHashMap.computeIfAbsent, i26.a) is given en-GB, en-US or sv-SE ("Year first" only changes numeric dates with a year, by CLDR reasoning, untested); literal
SimpleDateFormat patterns (80 sites) stay. Both fingerprints OK-unique on the real matcher. "System font" is
not feasible: the app ships 9 res/font files (Sofascore Sans, Optimistic, mono) loaded from XML styles and
Compose (40 Typeface.create callers, no ResourcesCompat.getFont call), with no single stable point.

2026-11-26 on 26.11.16 (issue #189, static only, runtime NOT_RUN): new opt-in Patch settings
switch "Hide gambling warning pop-up" (sofascore.hide_gambling_popup, default off): the show
method of the Spanish responsible-gambling dialog (kept class SpainGamblingMessageDialog) is
found as the only static void(Context) holding "SpainGamblingMessageDialog" and
"SPAIN_GAMBLING_MESSAGE_INDEX" and returns at index 0 while the switch is on; the smoke test
(real matcher) asserts the gate and that the stock method has none. Spain only: other countries
get inline footers. INFERRED, unresolved: the dialog's static flag q means once per process
in the code, but the reporter sees it per match.

2026-12-08 (issue #226, static only, runtime NOT_RUN): new opt-in "Hide Ticket Tracker"
(sofascore.hide_ticket_tracker, default off, restart required). FavoritesRootFragment's
tab builder passes its ArrayList (enum EVENTS, TICKET_TRACKER, TEAMS, COMPETITIONS,
ATHLETES) through SofascoreControls.filterFavoriteTabs before the pager adapter stores
it; the adapter builds both the tab strip and the pages from that list, so the pro
Ticket Tracker page and its tab disappear together. The enum is found by its <clinit>
names, the adapter call by shape, and the filter returns the list unchanged while the
switch is off. SofascoreSmokeTest (hook order) and FavoriteTabsTest (pure rule) pass;
CLI 2.1.1 without -f applied both selected patches and dexindex compare showed only the
two inserted instructions in a0()V.

2026-12-10: updated to 26.11.30 (261130002, Play arm64, same signer). 2026-12-11: re-anchored the
spoiler EventRowModelMapper, developer options and the Play update check
(ugt.e(OnSuccessListener)); SofascoreSmokeTest 1/0 (main + glass); CLI 2.1.1 with the 41-patch
options file applied all (output AE1180A1C0ABB1C37CA3689450C653989DC42D852255202A16CD0A50572F06BC);
independent apply byte-identical. Runtime NOT_RUN.

2026-12-18: updated to 26.12.07 (261207003, Play arm64 via goopdl, same signer ecd3a2c9...f841). R8 now
renames the Retrofit service (NetworkCoroutineAPI -> shg), its methods and Retrofit's annotation types:
Hide countries/competitions find the four event list requests by their endpoint path on the service
method's annotation (sport/{sport}/events/live, {date}/events/{page}, category scheduled-events,
{countryCode}/popular-events/{date}), then the single request lambda calling each. The match tab
builder is a case of the merged observer pl4.onChanged(Object)V (return type no longer pinned). The
media banner's scratch check follows branches (the next block branches before rewriting it). Hide
sports' queries moved (rows alone in jem, names alone in qzl). Long-press shortcut, fonts and glass
bar unchanged. Real probe, SofascoreSmokeTest + SofascoreGlassSmokeTest; runtime NOT_RUN.

2026-12-21 (26.12.07 same APK and signer, no AppTarget change, static only, runtime NOT_RUN): Spoiler-free
mode step 15 hides the esports block of the Details tab (best-of strip with the series score, games title
and map rows with scores and winners) on a hidden match page. Anchor: the Details observer found by the
kept EsportsGamesResponse.getGames then ESportsEvent.getBestOf calls (pm7.onChanged); the hook takes the
app's own if-gt series length skip. Real probe, SofascoreSmokeTest; CLI apply without -f.

2026-12-23 (26.12.07 same APK and signer, no AppTarget change, runtime NOT_RUN): five opt-in additions, anchors
read with dexindex and dexdump. Default player tab: PlayerActivity.onCreate's SELECT_TAB extra field (oii), the
same seed as Default team tab. Default Favorites tab: FavoritesRootFragment's (View, Bundle)V setup, after the
page callback, with the adapter lookup and pager jump the app uses to open Ticket Tracker. Hide competition
cards: the one (List, state)ArrayList builder of LeagueDetailsFragment (enum aud). Hide inbox tips: the coroutine
with "app_session" and InboxMessageType.LOCAL_WELCOME (dyc). Hide shorts and influencer videos: the feed group
method (ps9.d) beside the page loader that reads MediaType.YTShortVideo and InfluencerVideo. The competition
page's promotion banners got no switch: Block marketing notifications already keeps those views GONE.

2026-12-24: updated to 26.12.14 (261214003, Play arm64 via goopdl, same signer ecd3a2c9...f841). Every
fingerprint still matches once; only the smoke test's sport_order sites moved (the rows and names queries share
one lambda class again, dam). Spoiler-free mode now also empties the point-by-point card. Real probe,
SofascoreSmokeTest + SofascoreGlassSmokeTest, CLI apply without -f (all 61 patches that go together, and Material
You backgrounds on its own) and a stock comparison of the default patches. On the emulator: Default player tab and
hiding the player Media tab on the redesigned player page, Spoiler-free mode on live tennis, table tennis and
volleyball matches (header and Details, reopened page) and on a finished one (shown again). The Career tab's
padlocks are Sofascore Pro and server-side. The other switches were not opened on a device.

## Newer notes

2026-12-25 (26.12.14 / 261214003): Block marketing notifications closed the promo sheet with DialogFragment.dismiss(),
but R8 renames that method in this version (D()V), so the sheet would have crashed. The smoke test expected the same wrong
name. The name is now taken from the method's own code: the one that only calls dismissInternal(false, false).

2026-12-25 (26.12.14 / 261214003), the promo sheet on the emulator: it is the Swiss league ad on a page of that league
(unique tournament 215 or 216), shown when Remote Config "promotion_sfl" is true; the server did not send it, so it was
set in the app's own activated config file. Stock shows the sheet. The old patch crashed there (NoSuchMethodError in
PromotionModal.onViewCreated), the corrected one closes it and the page stays usable; with the switch off the sheet shows.
With the default patches nobody reached the crash: "Hide promo pop-ups" (switch "Promotion") drops this window before it
is queued. It took that switch off, or a selection without that patch.

2026-12-25 (26.12.14 / 261214003), "Delay alerts" (opt-in, one choice: 30 seconds, 1, 2, 3 or 5 minutes):
- What waits: pushes whose "open" target is details, highlights, lineups or event-player, the four that carry a match id
  (goals, cards, kick-off, line-ups, half time, full time, a followed player's events). News, teams, tournaments, offers
  and data-only messages pass at once.
- The whole push is held at the start of onMessageReceived and handed to that method again, instead of delaying the one
  notify call. The receiver decides on settings, channel, stacking and reading aloud before notify, and a coroutine posts
  the alert a second time with its picture, so a delayed notify would have leaked a match marked meanwhile and would have
  missed the second post.
- Wake-up: AlarmManager.setAndAllowWhileIdle and a main-thread timer, both sending FirebaseInstanceIdReceiver (manifest)
  an empty message. No new permission: exact alarms need one the user grants on a special screen. Android may deliver an
  inexact alarm up to 75 % of its distance late, so it is set at 4/7 of the wait and set again when it comes early. In
  deep sleep Android limits such alarms, so an alert can be later than chosen; the description says so.
- Held alerts are in a file in the no-backup folder. Every push and the app's start show what is due, so after a reboot or
  a force stop they come when Sofascore starts next. Order of arrival is kept (updates share an id). If the file, the
  alarm or the receiver fails, everything held is shown first and the new alert at once.
- Read-aloud alerts: the app silences the notification and starts a foreground service, which Android refuses from the
  background without a fresh push. The extension then reads the text itself.
- Not covered: a match muted while its alert waits still shows that alert; the home screen widget's refresh by push waits
  with the alert. The delay runs on the phone's clock.
- Found on the way: Spoiler-free mode let the alerts of a followed player through for a marked match (target
  event-player was missing). Fixed for every user of that switch.

2026-12-25 (26.12.14 / 261214003), "Full standings details" (opt-in):
- Stock on a phone: Short shows logo, name, played, difference, points. Full shows name, played, won, drawn, lost, goals
  ("72:31"), points, without logo and difference. The difference is skipped for every sport but handball, rugby, water
  polo, basketball and baseball; the logo needs the short table or 580 dp (the row layout's isWide, used for nothing else).
- The switch adds the difference in football, futsal and minifootball, and the logos in Full for every sport. Short, Form
  and tablets stay stock. So does the box on the match page: it has a column list of its own with the same skip.
- Two methods make a StandingsRowLayout; the other one is always short and never wide, so the patch takes the one that
  compares with 580 dp.
- Room at 360 dp, calculated from the app's own formula: the name keeps the 108 dp the app reserves for it, and a column
  goes from about 30 dp to about 20 dp, still above the app's minimum. A goals cell is then about 31 dp, too narrow for
  "102:31" at 12 sp, so the cells use the shrinking text the app itself uses at a larger font scale.
- Spoiler-free mode hides tables in StandingsResponse.getStandings, before any of this.
- Neither feature was looked at on a device in this session.

2026-12-26 (26.12.14, seen on the emulator, Android 15, every option on): starts and shows the floating bar with four tabs.
"Full standings details": logo, name, P W D L GLS Diff PTS all readable at 411 and 360 dp, nothing cut off. "Delay alerts" with
a made-up goal push: shown within 5 seconds when off, after 28 to 31 seconds at "30 seconds" with the app in the background.
Not tried: the other delays, a reboot, deep sleep, and that a news push is not delayed (our test push never appeared).

2026-12-26 (26.12.14 / 261214003), "Only show matches between two times" (opt-in, sofascore.kickoff_hours):
- A third rule of the day check behind "Hide finished matches" (MatchFilter): same four lists of the Matches tab, pinned
  leagues included. Favourites, the Live tab, the calendar's dots and search never ask it.
- Only the status types notstarted, finished, postponed and canceled are compared. Live ones (inprogress, interrupted,
  willcontinue), every other status and a match without a start stay.
- The start is read in the phone's time zone; the first time counts, the second does not. A range over midnight shows the
  evening and the early morning of the shown date, not the night that follows it.
- The range is an hours setting of Patch settings (one list entry, read with QuietHours.of), so its row shows the times.
- Stock has no such filter: its sheet knows gender, level and country.

2026-12-26 (26.12.14 / 261214003), "Copy match statistics" (opt-in, sofascore.copy_statistics):
- The statistics tab's adapter has one method that fills its list with a period (m48.y; "statisticsList",
  "DISTANCE_COVERED_SEEN_COUNTER"). It runs after loading, on a live update and for a picked period, not for the share
  sheets, which use the same adapter class. The hook hands over that period before the list is created.
- Names of statistics and periods come from the app's own translation methods (b79.P and e9p.a, found by their strings).
  The headings of the groups are translated inside a view holder only, so they are written in English with the app in English
  and left out otherwise. The names of the teams are Sofascore's plain names, like in Copy match details.
- The values are the row's own texts. The average shot distance is the one row the app converts on screen (metres or
  yards); the text has Sofascore's own value.
- MMA matches have no entry: their statistics are a tab of their own (MMA_STATISTICS), which does not use this adapter.
- Stock can only share statistics as a picture. Its plain-text copies are a chat message, a promo code and other single values.
- The table is StatsText in the Heval Controls core, shared with FotMob.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator the
times work, also past midnight, and both copied tables equal the screen. The entry showed before there were statistics,
because the page makes every item of its menu visible again when it prepares the menu; it is now only added when there is
something to copy. A country whose matches are all outside the times keeps its row and opens to nothing.

2026-12-26, saved competition sets: deferred. The present lists would have to be backed up before a set is applied, a set
needs a name, a list to pick from and a way to delete it, and an export carries only registered switches and lists (keys up to
100 characters), so sets need a change of the shared settings core. Profiles in Patch settings already switch everything at
once. First to find out on the emulator: whether pull to refresh rebuilds the Matches tab with changed hidden lists.

**Patch interactions (2026-12-26, 26.12.14).** The app keeps the selected sport twice: the home sport cache and
sport_order.isSelected. Its start coroutine (uv5, from the main ViewModel pue) writes the database only when no sport is selected there, so
with Start sport the page showed the chosen sport while the sport row marked the last used one and ignored a tap on it.
StartSport.selected answers "none" once after a start sport was given, so the stock code stores it; pue.O (tap, link,
notification) takes that back. Glass bar: the grey limit is 0x30, because Material You "Tinted page" bars are up to 46 apart.
Hide Ticket Tracker is in Bottom tabs and Start sport in Sports.
Spoiler gaps closed the same day: alerts of a marked competition's matches (EventCompetitions remembers which match belongs to it;
a match the app never listed still alerts), the text sent with a shared picture (g12.invokeSuspend) and the match card of team and
competition pages (FeaturedMatchView.h). 26.12.14 has no ongoing match notification, so the notes above that list one are out of date.
Runtime (2026-12-27, emulator, 26.12.14, no sign-in): the released dev.9 with Start sport Tennis marked Basketball in the sport row over a
tennis list, this version marks Tennis; the team page's match card showed a marked live match's score and no longer does; an update over
dev.9 kept "Only show picked countries" with its picks; a 3.6.0 backup with 208 hidden countries restored over it hides again, puts the two
shown picks aside and keeps the one-sport list; a profile brings both lists back.
Same day, both ways of the country list on screen: tick boxes react also right after a scroll, the row says what "Only show" does, and
several picks count as one change. Shared picture text and alerts of a marked competition NOT_RUN on a device.

**Low memory mode (2026-12-27, 26.12.14, experimental, switch off).** The app has one answer to "is this a weak phone?", `Lqn6;->b(Context)Z`:
true for the developer option DEV_MODE_SIMULATE_LOW_RAM, for ActivityManager.isLowRamDevice() and for a list of device names. It keeps the answer
until the app closes, so the switch needs a restart. With the switch on the method answers true first; the rest is stock. 22 methods ask it (R8 names):
- Saves: the tabs beside the open one are not built ahead (qaa.G) and pages load when they are shown (AbstractFragment.R); a smaller picture cache
  (i41.a, fy1); the news page is emptied when it is left (FeedFragment.onPause); ads are not wanted (t2p.i) and the ad companies are not set up (f41 @355).
- Leaves out: videos and shorts inside the app, they open in the browser (eg9.a0, b79.Y, rt9, MediaHighlightHeaderView, zvp); the live match
  animation (kge.a); the in-app live stream (eo7); posts from X on match and team pages (hv7.P, xrn.P); pictures in alerts (FCMListenerService @1323,
  the alert itself is shown before that). On screen the match page header is plain blue instead of the team colour.
- Tells Firebase device_low_ram = true (f41 @164, deg.b); Disable telemetry covers that.
Measured on the emulator (4 GB, cold start, 4 rounds each way in mixed order, median app memory): home 191 -> 182 MB, processor time to the
settled home page about 1.7 -> 1.4 s; match page after three tab swipes 261 -> 269 MB, so no gain there. GPU memory, battery and a phone with
little memory were not measured. Never promise a big saving in the patch text.

**Add TV channels to calendar entries (2026-12-27, 26.12.14, switch off).** The match page's TV block (f6p) keeps the name of its setter
setTvChannelsListData; it runs on the first load and after another country was picked. `CalendarTv.remember` takes the first three names of the
list and keeps one text line per match id, for the last 8 matches; no app object is held. TvType must be EVENT: a race stage has ids of its own.
The calendar button's entry already has a description, the match's link, so the line "TV: a, b, c" goes below it. Same place as "Add the stadium to
calendar entries" (`addCalendarStep`); both only add one call there, so they work alone and together. Stock entry when the block was not loaded yet, has
no channel, or "Hide TV channels" is on. A match opened before the switch was turned on must be opened again.
Emulator: the entry has the link and a "TV:" line below it.

**Hide news with chosen words (2026-12-27, 26.12.14, list empty).** Every news card comes from one suspend method, `Lnef;->e(MediaPost, Event, Z, Set,
continuation)`, that already answers null for posts it cannot show. `NewsWords.hidden` runs in front of it and looks at MediaPost.getHeader and getDescription
(Spotlight posts have no headline, only a text). The
method is resumed with a null post while a card's own request runs; that call always goes on. Callers, all read, all leave a null out: at9 (list pages,
loads on until it has five), zl3/h6a (post groups, an empty group is dropped), dt9 (feed groups), imm to h46 (top news pager), paf to qaf (media
highlights), jdf to ks.o (round highlights). So it covers Never Miss, team, player and competition media and the top news pager, for posts loaded after the
words were saved. Not covered: generated statistics cards (no headline), the competition cards above the feed,
news alerts. Emulator: posts with a chosen word in the headline are gone. A post with the word only in its text was not seen again after the fix.
