package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    private const val FLASHSCORE_SOURCE_NOTE = "Download the .apks from apkcube.com"

    // Shared hardening pass 2026-10-19 (smoke tests; no app changed behaviour on purpose):
    //   - GmsCore support (shared builder): clearMatch() also on each app's launch-activity
    //     onCreate and early-return fingerprints, so a second patch run in one process re-resolves
    //     them; early-return targets must have a body and return V or Z (else the patch fails).
    //     routeGoogleIdRequestsToBeginSignIn counts its isAvailableOnDevice rewrites and fails
    //     when onGetCredential has a body and the Identity Credentials client (action
    //     com.google.android.gms.identitycredentials.service.START) is present but nothing was
    //     rewritten. Rewrites: FotMob 3; Shazam, Sofascore and Truecaller 1; 365Scores 0 (no client).
    //   - OsmAnd, OneFootball, Pocket Color Wheel and SoundHound: lookups that were optional are
    //     now required (a missing class or getter fails the patch).
    //   - FotMob Enable FotMob+: the subscription getter is singleOrNull(), and on 238+ the
    //     app-icon step fails the patch instead of warning (see COMPATIBILITY_FOTMOB).
    //   - 365Scores Disable update prompts: the two update extras are compared as a set of keys,
    //     not a count.
    //   - Configuration rule (owner, 2026-10-19): every Compatibility lists only the latest
    //     verified target, the one its smoke test runs against.

    // Signatures (2026-10-25, patcher 2.0): each Compatibility lists the SHA-256 of the signing
    // certificate of its verified target APK (apksigner on the APK, or the original base split
    // recorded when a bundle was merged; Firefox from Mozilla's own 158.0 build). Morphe Manager
    // 2.x warns, with an option to go on, when a picked APK is signed by none of them; on
    // Android 10 and older it skips the check. On an app update, check the signer and keep or
    // replace the hash.

    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-11-03: "Hide countries" (opt-in, Patch settings list sofascore.hidden_countries) on
    // 26.10.19. Anchors: the kept model getters SportCategoriesResponse/CategoriesForDateResponse
    // .getCategories and SearchResponse.getResults, the request lambdas calling the kept Retrofit
    // methods NetworkCoroutineAPI.sportLiveEvents / getIndexedEventsPage (their case's return), the
    // country list <clinit> (Country constructor calls, read at patch time for the picker seeds) and
    // ReleaseApp.onCreate; all OK-unique in FingerprintProbe. Smoke test, CLI without -f (all 18
    // Sofascore patches) and a disassembly of every hook pass. Emulator
    // 2026-11-03: the picker lists ~241 entries (England, Scotland, Wales, NI separate, plus regions);
    // with England hidden it is gone from the Today feed, Leagues and competition search after a
    // restart, back after Clear all; hiding World works. Search teams carry no category, so
    // teams fall back to Team.getCountry(); players (whose team has no country in search) are
    // dropped via a team id -> country map filled from team and event results. Seeded country
    // names win over seen labels ("England Amateur" shares EN). Re-run on the emulator the same
    // day: England listed on first open, "Arsenal" shows no English teams or players, Clear all
    // restores them. The Live
    // tab had no English matches live, so it was not observed.
    // 2026-11-03: "Hide competitions" (opt-in, Patch settings list sofascore.hidden_competitions,
    // keys = UniqueTournament ids, labels "category · name") on 26.10.19. The hook sites of both
    // list patches moved into one unnamed patch (sofascoreListFiltersPatch); new anchors there: the
    // kept getter UniqueTournamentGroupResponse.getUniqueTournaments (a country's competitions in
    // Leagues) and the request lambda calling NetworkCoroutineAPI.categoryScheduledEvents (an
    // expanded country of the date feed; ro3, which returns the result via move-object v0, v1).
    // All eight list anchors OK-unique in FingerprintProbe; smoke test, CLI without -f (all 19
    // Sofascore patches) and a disassembly of the new sites pass. Not run on the emulator yet.
    // 2026-11-08: "Unlock developer options" (opt-in, off by default) on 26.10.19. The About screen's
    // password dialog MD5s the typed value and looks it up in a two-entry Set; the patch pins the
    // Set.contains result true before the if-eqz, so any password opens
    // DeveloperOptionsFullScreenDialog. Anchored on that (unobfuscated) dialog class plus the
    // Set.contains shape, not on the handler or the two hashes. The switches write local
    // DEV_MODE_* SharedPreferences only (sz4.G/wse.h): ADS_TEST_MODE and FORCE_MAIN_INTERSTITIAL
    // re-enable ad paths and FORCE_TELEMETRY undoes Disable telemetry, hence opt-in and the warning
    // in the description. Smoke test, CLI without -f and an apkanalyzer dump (const/16 p1, 0x1
    // before the branch) pass; not run on a device.
    // 2026-11-08 Spoiler-free mode (26.10.26, phase 1): master switch plus notification, match list
    // and widget switches, anchored on FCMListenerService.onMessageReceived, EventActivity/
    // LeagueActivity onCreateOptionsMenu and their (Event)V/(UniqueTournament)V methods,
    // EventListScoreTextView.setText, the row binder (5+ score cells and an Event getter) and the
    // widget row builder (first_main/second_main ids). Smoke test only; not run on a device.
    // 2026-11-09: added "AMOLED black" (opt-in resource patch: the night values of surface_1 and
    // surface_P in values-night/colors.xml, each checked against its stock value; surface_0 was
    // already #000000). A CLI run without -f changed exactly those two values in the resource table
    // (aapt2 diff, plus the usual case-twin id renames); not run on a device.
    // 2026-11-12 comfort batch on 26.11.03 (versionCode 261103003), no runtime claims. "Compact match
    // lists" (opt-in resource patch): checks, then shrinks the dp values of res/layout/list_event_row.xml
    // (root minHeight/paddingVertical, the team name margins, the action_layout height). "Keep screen on"
    // (runtime switch, off): EventActivity.onResume/onPause by class, name and descriptor. "Clean shared
    // links" (on): the image share helper found by its three intent strings and (Context, Bitmap,
    // String, ?) shape, and the highlight link builder found by "utm_source" + "app referrals". "Disable
    // screenshot prompt" (on): every SharedPreferences.getBoolean read of PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN
    // (EventActivity/LeagueActivity onStart and the capture callback's two reads). Cleaned share links
    // point to the plain Sofascore homepage and no longer carry the match target the tracking link had;
    // Compact match lists shrinks the bell button to 40 dp, below the usual 48 dp touch target. All four fingerprints
    // OK-unique in FingerprintProbe; smoke test and a CLI run without -f pass.
    // 2026-11-22 Spoiler-free mode now also hides scores in the Compose row model used by the main
    // Matches tab (coverage of the other screens, such as team, league, live, favourites and match page
    // lists, is expected from static analysis, not observed) on 26.11.09: the EventRowModel class is found by
    // its "EventRowModel(eventId=" toString constant, its only constructor masks the score fields of both
    // team lines and the status text (SpoilerFree.maskRow), and the mapper (found by its (int, int,
    // Object)Object shape plus three kept Event/FootballEvent calls) notes the Event first for competition
    // marks. The kickoff time stays; the winner colour, the extra info text and search are not covered.
    // Smoke test passes; runtime NOT run (no emulator).
    // 2026-11-22 audit on 26.11.09 (static only, no device runtime): the patch set was verified
    // statically and the smoke test asserts the exact method sets. CLI run (morphe-desktop 2.1.1,
    // no -f, --unsigned --exclusive --continue-on-error, every one of the 30 Sofascore patches
    // enabled, including the default-off ones and GmsCore support / Spoof signature): 30 "Applied"
    // lines, no incompatibility skip, no failure. The 2026-11-18 note below says 31; the helper
    // resource patch "Disable Facebook telemetry" is now unnamed, which is the likely cause
    // (list-patches also shows the universal "Remove screenshot restriction", left off here).
    // Known coverage gaps, not bugs:
    //   - Compact match lists only reaches res/layout/list_event_row.xml, which on this version is the
    //     row of the Player and Manager lists; the legacy spoiler row hooks (EventListScoreTextView and
    //     the row binder) reach the same lists only. The main lists are Compose rows, covered by the
    //     Compose-row spoiler hooks above.
    //   - Hide countries / Hide competitions do not filter pinned or favourite leagues fetched by their
    //     own requests, team/player/tournament pages, the widget or notifications. Hide sports only
    //     changes the sport list and the selected-sport lookups (its Room queries; since 2026-11-22 also
    //     the selected-sport setter); screens that load a sport some other way were not traced.
    //   - Disable telemetry: the TikTok, APM and Aurion start paths were not verified, so those SDKs
    //     may still start. Crashlytics, AppMeasurementSdk.logEvent and AppsFlyer (start, logEvent,
    //     logSession and logAdRevenue each need at least one concrete method) fail the patch when
    //     they match nothing; every concrete method is changed.
    //   - Disable Facebook SDK: the AudienceNetworkContentProvider.onCreate bytecode step is dead on
    //     26.11.09 (the provider is not declared in the manifest, checked with apkanalyzer, so it never
    //     runs); the working part is the manifest flags that turn off Facebook auto-logging and
    //     advertiser-ID collection.
    //   - Push and Google sign-in on a re-signed build need GmsCore support + Spoof signature (and a
    //     MicroG); without them FCM and Firebase's signature check fail (issues #24/#25).
    //   - Enable Premium: AI insights follow the server's EventHeadFlags.aiInsights flag, not
    //     getHasPremium (see sofascore/premium/Fingerprints.kt).
    // Descriptions reworded the same day to match what the patches do (Disable Facebook SDK no
    // longer promises login, Hide countries/competitions no longer say "even favourites", Clean shared
    // links names image-share text and highlight links, Block marketing notifications names
    // banners and pop-ups, not push). Runtime on 26.11.09: NOT run (no device).
    // 2026-11-22 Spoiler-free mode, full time (owner 2026-11-22), same target 26.11.09: a marked match
    // (or a match of a marked competition) is hidden only while it is not over. One shared decision,
    // SpoilerFree.hidesScore (Event.getStatusType() is not "finished"; an unknown status hides), now
    // drives the legacy list rows (markRow), the Compose rows (noteEvent decides per event id with the
    // status, maskRow follows that decision, the live tick copy keeps it) and the widget row. New
    // Patch settings option sofascore.spoiler_keep_final ("Keep final scores hidden", off, depends on
    // the master) keeps finished marked matches hidden until un-marked. getStatusType joins the
    // reflected getters the patch checks.
    // Phase 2, same date and target: pushes of a marked match pass only for the full-time result
    // (notification JSON "icon" "finish") while keep-final is off (pure rule JVM-tested; same smali
    // site). New switch sofascore.spoiler_match_page (on, depends on the master): every concrete
    // match header setEvent(Event) below the header base (found by its kept setResultView and
    // abstract setEvent; 4 on 26.11.09), the base's setResultView and the kept setFootballGoals
    // hide the result view, goal scorers and collapsed scores; the Details module base's
    // setVisibility override, the three period score tables (by getLayoutId layouts details_table,
    // darts_table_score_view, details_table_cricket and their one interface (Event)V method), the
    // period points graph (EventGraphPoint calls) and the share header (layout
    // share_match_details_modal_header) are GONE while hidden. Not covered yet: Incidents, baseball
    // and ice hockey period tables, football momentum, statistics, lineups, commentary, featured
    // players, the volleyball collapsed score while scrolling, chat messages, search, favourites
    // outside the Compose rows, team form, standings and the ongoing match notification. Which
    // screens each hook reaches, and the score reappearing at full time, is inferred statically,
    // not observed. Smoke test, extension unit tests and a CLI run without -f; runtime NOT run (no
    // emulator).
    // 2026-11-22 on 26.11.09 (static only, runtime NOT run): Hide countries / Hide competitions also
    // filter the popular matches at the top of a date in the Matches tab (the request lambda calling
    // NetworkCoroutineAPI.getPopularEvents(String, String, String, continuation), not its head-to-head
    // (continuation) overload; result through CountryFilter.filterEventList before its own
    // return-object). The pinned leagues section (uniqueTournamentScheduledEvents per pinned league,
    // the same request as a league's page) stays unfiltered on purpose. Hide sports also maps the
    // selected-sport setter's slug through visibleSport at entry (final (String, Z)V calling
    // Sports.getEntries + List.contains and storing the home sport getter's static String cache), so
    // a deep link or notification of a hidden sport selects a visible one. Disable update prompts also
    // makes the Feed's update card check (static (Context)Z holding "feed_min_version" and
    // "PREF_FEED_UPDATE_ON_VERSION") return false. All three fingerprints OK-unique in FingerprintProbe;
    // smoke test, a CLI run without -f (the four patches + Patch settings: 5 Applied) and apkanalyzer
    // dumps of the three changed methods pass.
    // 2026-11-23 Spoiler-free mode phase 3, same target 26.11.09 (static only, runtime NOT run: no
    // emulator). Match page surfaces ask one page decision, SpoilerFree.pageHides(Context) (unwrapped
    // to the Activity, its noted match, the sofascore.spoiler_match_page rule). Tabs: the tab builder
    // (MatchTabBuilderFingerprint: "DEV_MODE_SHORTEN_AI_RELEVANCE" / "PREF_AI_TAB_OPEN_COUNT" plus the
    // EventHeadData component1/component2 calls, OK-unique in FingerprintProbe) notes the Event after
    // component1() and drops Commentary, AI insights, Overs, Scorecard, Games, Lineups, Box score,
    // Statistics, MMA statistics, Play-by-play, Graphs and Media (by enum constant name, checked
    // against the tab enum's <clinit>) just before the pager adapter's (List)V call; navigateToTab
    // (the shared guard's site, found with a wider window) answers Boolean.FALSE for a dropped tab.
    // Incidents (the sports whose Details tab uses this incidents adapter and its subclasses: football,
    // basketball, ice hockey and the adapter's other users): the adapter fill method (the one
    // (List, ?, X, Z, Long)V calling a static (Context, Incident, X) row builder) gets a new empty
    // list for a hidden page; both period
    // groupings ((ArrayList, Event)LinkedHashMap reading PeriodIncident and Incident.getHomeScore$default,
    // one method and its override) clear their input; ShareMatchDetailsModal (kept name) passes all
    // seven reads of its only ()ArrayList method through shareIncidents. Search (spoiler_lists): the
    // one (binding, I, Event)V method loading R.string.match_result_template hides its score TextView
    // before its return. Class-scan finders throw unless their count is exact (no FingerprintProbe
    // row). The smoke test finds the tab builder as the patch does; the fill, grouping, share, search
    // and navigateToTab sites it finds by their SpoilerFree call, then checks their shape and that the
    // rest of each method equals stock. Patch order: the CLI (which orders patches itself) ran Hide
    // match tabs (the navigateToTab guard) before Spoiler-free mode, the smoke test applies the bundle's
    // patch set through the same patcher (one @Test, so no reversed-order variant), and the CLI
    // also ran Spoiler-free mode without the guard; Spoiler-free before the guard was judged by
    // reading the finder windows (the guard looks 6 instructions on, the Spoiler-free check sits after
    // the activity cast at +3), not run. Tabs come back at the next head refresh after full time, not
    // at once (inferred); likewise marking a match on its open page, or a kick-off while it is open,
    // changes tabs and incidents only at the next head data or incidents delivery, and un-marking a
    // match whose page is open brings them back only when the page is reopened (the swipe refresh is
    // disabled in the tab builder). The spoiler_match_page Patch settings row now reads "Hides the
    // score, tabs and goals of a marked match's page until full time." (id, Manager name and
    // description unchanged). Not covered: the esports Details game rows (an adapter filled through
    // the adapter base's list setter from EsportsGamesResponse) and the other Details adapters built
    // in EventDetailsFragment for tennis, volleyball, darts, table tennis, badminton, aussie rules and
    // others (26.11.09: k17, zrh, bei, ot5; not traced), baseball and ice hockey period tables, the Details tab's football momentum graph (not traced,
    // goal markers may remain), Standings / Knockout tabs, featured players and
    // FeaturedMatchView, the volleyball collapsed score while scrolling, chat text, team form (only
    // finished matches, matters with Keep final scores hidden), standings form, basic event data and
    // feed cards, the ongoing match notification. Smoke test, extension unit tests and a CLI run
    // without -f.
    // 2026-11-23 on 26.11.09 (owner request; static only, runtime NOT run): new Patch settings switch
    // sofascore.quick_hide ("Hide from pages", off by default, no Manager patch of its own), added by
    // the shared list hooks, so it comes with Hide countries or Hide competitions and offers only the
    // actions whose list patch is in. LeagueActivity's onCreateOptionsMenu and its only
    // (UniqueTournament)V method get a gate at index 0 (chained with Spoiler-free's: the smoke test
    // and the CLI run gave Spoiler-free's gate first; the other order is the same chain by
    // construction, not exercised) for "Hide this competition" / "Hide country: <name>"; the Leagues
    // tab's country row binder (the (I, I, Object)V method of the RecyclerView.ViewHolder holding the
    // category_header_cell binding, which casts to the CollapsibleCategory model and reads its one
    // Category field; 26.11.09: ze4.e, model af4) starts with QuickHide.onCountryRow(itemView,
    // category) for a long press. The Leagues tab's ItemTouchHelper does not start a drag on a long
    // press (isLongPressDragEnabled is inlined false for its callback), so the long press is free. No
    // new Fingerprint: the sites are shape scans that fail unless exactly one matches. Smoke test,
    // extension unit tests, CLI runs without -f (four patches; Hide competitions alone) and
    // apkanalyzer dumps (registers 5, 5 and 22 unchanged) pass.
    // 2026-11-24 (owner-approved, static only, runtime NOT_RUN): push notifications were failing, so
    // "Spoof signature" is now on by default ("Needed for match notifications and Google sign-in.";
    // Firebase sends the Play certificate as X-Android-Cert). "GmsCore support" stays off by default
    // and its description now warns "Only for phones without Google Play services; notifications stop
    // unless MicroG RE is installed." (it reroutes the push strings to MicroG RE). Its clone option is
    // gone (allowClone = false): Spoof signature covers only com.sofascore.results, so a clone
    // package breaks Firebase. Still NOT_RUN: the owner-reported "works with Spoof signature alone on
    // real Play services" versus "needs GmsCore + MicroG RE" conflict.
    // 2026-11-29 (owner): "Glass navigation bar" (opt-in, Patch settings sofascore.glass_navigation_bar).
    // In a dark theme (dark or AMOLED black) the floating bottom pill and its round first-tab button get
    // their stock colour at 90% opacity, so the list shows faintly through. Only a dark, near-grey sRGB
    // colour changes: the light theme's white bar, saturated (world-cup team) colours and the shadow stay
    // stock (a near-black team colour would be tinted too). Anchors: the pill composable by its
    // "tab_bar_favorites" tag, the button by "specialHighlight" (FingerprintProbe OK-unique); inside them
    // the colorResource (I,L)J result and the first background (L,J,L)L call are found by shape. Smoke
    // test, CLI without -f and a stock/patched decompile pass. Emulator (owner-approved, final 90% build
    // with AMOLED black): light bar unchanged, AMOLED dark bar faintly see-through with legible icons,
    // the switch row and switch-off (opaque again), stock dark control, no app crash. Not seen: the plain
    // dark theme at 90% (an 80% build was), the collapsed bar in dark mode.
    // 2026-11-29 (owner: "do all of them"; static only on 26.11.16, runtime NOT_RUN): idea batch. (1) "Block marketing
    // notifications" also blocks promo push alerts (Patch settings "Block promo alerts", on): the push receiver's
    // "notification" JSON is read in PromoAlerts and a push whose open.target is a promotion (subscriptions, survey,
    // ticket-selection, weekly-challenge-leaderboard, fantasy-competition(-create), sofascore-season, featured-tournament,
    // historical-season, pots-*) returns before it posts; data-only messages and url/login targets pass; the local Pro
    // offer reminder (EventAiInsightsAlarmReceiver, kept name) returns. (2) "Hide promo sections" gains the Remote
    // Config keys featured_tournament_afcon_tab_enabled, featured_tournament_popular_players_enabled and
    // show_world_cup_calendar (each reader reads the key through the same getBoolean and a false answer skips the
    // section), the text key air_cash_promotion (getString answers "", the model reads it empty) and two pop-up keys,
    // chat_translate_showDialog (false leaves the prompt to chat admins) and social_sign_in_prompt_countries (empty list).
    // Not forced: social_enabled, maintenance and update keys, functional and ad keys. (3) "Hide TV channels" (off): the
    // Details module adder (EventDetailsFragment's one (List, Z)V method) takes its list through DetailModules, which
    // drops TV_CHANNELS by enum name; the quick link builder (the (Z)ArrayList method whose first call is the quick link
    // enum's entries) drops TV_SCHEDULE. (4) "Hide predictions and challenges" (off): PREDICTIONS and PICKEM the same
    // way, WeeklyAlarmReceiver.onReceive returns and WeeklyChallengeWorker's ()Z "notification is on" check answers
    // false (Hide predictions does not drop the MMA_POSTMATCH_VOTING module: not confirmed as the same feature; the
    // 2026-12-01 phase 5 below drops it on marked matches' pages only). (5) "Skip tips" (on): the reads of
    // PREF_SHOW_LEAGUES_TOOLTIP,
    // PREF_SHOW_WEEKLY_STREAK_TOOLTIP and TENNIS_SWITCHER_TOOLTIP_SHOWN answer false (the tennis key is misnamed: it
    // means "tooltip pending", default true, and the app writes false after showing it)
    // (direction read from the code after each read; each key has one reader). (6) Spoiler-free mode drops the
    // momentum, team form, first-leg aggregate, penalty shootout, statistics summary, best-player, ice hockey incident and
    // graph modules of a hidden match page through the same module hook (read at page open, so un-marking shows them
    // after the page is reopened). Skipped: the in-app survey (already a "Hide promo pop-ups" switch), the Pro upgrade
    // sheet (a paywall on tap), competition-level score push blocking (payload unknown), betting tips and motorsport odds
    // (no gap found in Hide betting content), MMA_POSTMATCH_VOTING, LIVE_ACTION_WIDGET and the TV hide on the push side.
    // Anchors: kept class names (FCMListenerService, EventDetailsFragment, the two alarm receivers, WeeklyChallengeWorker),
    // the module and quick link enums by their <clinit> names, the preference keys and Remote Config keys; the
    // FingerprintProbe found each fingerprint OK-unique. Smoke test and extension unit tests pass; a stock-versus-patched
    // bytecode diff showed 45 changed methods, all attributed to these hooks (no jadx decompile). The Block promo alerts
    // switch also blocks fantasy, weekly challenge and ticket alerts, which some users may want. Spoiler-free's module
    // filter drops its modules for any marked match or competition regardless of status, read at page open (un-marking
    // needs the page reopened).
    // 2026-12-01 (static only on 26.11.16, runtime NOT_RUN; one target, signatures untouched): (1) Spoiler-free phase 5: the
    // same module hook now also drops LIVE_ACTION_WIDGET (the live match tracker web view), HIGHLIGHTED_MEDIA_ITEM,
    // STREAM_VIDEO, FEATURED_PLAYERS, FEATURED_ODDS, ODDS_BUTTON, MMA_POSTMATCH_VOTING, MMA_STRIKE_ZONES and
    // PREMATCH_STANDINGS from a hidden page (all nine names are in the module enum's <clinit>; that they show a score is read
    // from their names, not traced). (2) "Open links in browser" (opt-in, sofascore.open_links_in_browser): the static
    // (Context, String)V Custom Tabs opener (anchor: its EXTRA_DISABLE_DOWNLOAD_BUTTON string plus the void return,
    // (Context, String) parameters and static flag; the string alone also sits in an ad SDK's builder) gets a gate after its
    // data-sharing opt-out early return (kept: an opted-out user still gets nothing) and the Custom Tab's new-instance and
    // constructor call. ExternalLinks.open then opens an http(s) link the way the stock fallback does (the default browser of
    // https://example.com by package, never "android" nor Sofascore, else the system browser selector), so the link cannot
    // re-enter the app through its verified links; with NEW_TASK outside an activity; false falls back to the stock code. The other opener (u46.d, called from an ad session coroutine) is an ad SDK click-through, not one
    // of the app's own links, and is left alone. (3) "24-hour time" (opt-in, sofascore.time_24_hour): every app call to
    // DateFormat.is24HourFormat(Context) (35 methods) goes to HourFormat.is24HourFormat (true while on, else the framework);
    // the date format skeletons are not touched, so a label built from a fixed 12-hour pattern stays 12-hour.
    // 2026-12-01 (written on 26.11.16, emulator-checked on 26.11.23 below): "Accent colours" (resource patch, off by default, no fingerprints).
    // Option `scheme` = one of 16 clubs (ClubColours.kt, hex from colour-reference sites, unverified against club guidelines),
    // "Material You (Android 12+)" or "Custom colour" (option `customColour`, #RRGGBB). Recolours the plain @color tokens
    // primary_default (+ _0/_10/_40/_60), primary_highlight, accent_bg_primary_tonal and primary_variant in values/colors.xml and
    // values-night/colors.xml (each checked against its stock value, a palette rework fails the patch; the night primary_variant
    // is a grey surface and stays). Surfaces (AMOLED black owns surface_1/surface_P), away_primary* (the same blue, the away team's
    // colour) and every meaning colour are not touched. Club/custom: computed values with the stock alpha. Day: contrast >= 4.5:1
    // against surface_0 (#edf1f6). Night: >= 4.5:1 against surface_P (#272c32) AND >= 3:1 for the label on the accent
    // (on_color_primary #fcfcfe), else the best compromise of the two, see AccentColourMath.kt. Material You: values-v31 and
    // values-night-v31 point at system_accent1_600 day / _400 night (700 for the day variant; tone 400 because tone 200 gives the
    // label 1.7:1, at the cost of 4.46:1 against the night surface); the alpha tokens are colour state lists
    // (res/color-v31, res/color-night-v31, android:alpha). Not followed: literal colours in drawables (73 day and 3 night
    // drawables carry 374df5/7a84ff bytes, mostly badge/illustration art) and a few literals in code.
    // 2026-12-01 emulator check on 26.11.23 (Android 15 x86_64 image, the arm64 build under translation, lavapipe; the emulator
    // crashed on its own several times, so the screens come from separate boots): Material You, Chelsea, Chelsea + AMOLED black,
    // Custom #FFFF00 and Juventus on home, Profile, Settings and Search in light and dark showed no crash, no inflate error
    // (the colour-state-list profile gradient inflated), no unreadable text, and the live reds stayed red. Not seen: the match
    // page, dialogs and bottom sheets, signed-in screens, a physical phone. Juventus at night is a neutral grey (#929292), so the
    // selected tab label looks much like the unselected ones; that is the cost of a black-and-white club colour.
    // 2026-12-02 (verified on 26.11.23, static only, runtime NOT_RUN; no AppTarget change): "Material You backgrounds" (resource
    // patch, off by default, no options, no fingerprints; Android 12+, everything in -v31 folders so Android 8-11 keeps the stock
    // colours). Each surface token goes to the system neutral1 palette at the same CIE L* as stock, so every contrast stays what it
    // is in the stock app whatever the wallpaper: day surface_0 #edf1f6 -> neutral1_50 (tone 95), surface_1 and surface_P #ffffff ->
    // neutral1_10 (tone 99), surface_2 #80e5e9ef -> colour state list neutral1_100 (lStar 92.2, alpha 0.502); night surface_1
    // #171c1f -> neutral1_900 (tone 10), surface_P and primary_variant (the dark toolbar) #272c32 -> state list neutral1_800
    // (lStar 17.8). Every stock value (and the kept night surface_0 #000000 and surface_2 #80000000) is checked first.
    // Combines with "Accent colours" (disjoint tokens; both append to values-v31 and values-night-v31, shared helper
    // ResourceColours.kt); refused together with "AMOLED black" (a night-v31 entry outranks values-night): the CLI patcher ran
    // them in the same order whatever the flag order (Manager's order untested), so the "AMOLED ran first" refusal is the one
    // that fired (checked end to end); the other direction (a marker file check inside "AMOLED black") is a backup checked by reading the code only. Limits:
    // the dark page stays black and white cannot carry a tint (day cards tone 99, the page/card gap is 4 L* instead of 5, a faint
    // day tint); the tinted tokens keep their contrast exactly, but white cards at tone 99 lose about 2.4% of their contrast
    // (no pair falls below 4.5:1), and that assumes the system palette has the nominal Material tones (true for AOSP; OEM
    // palettes such as One UI may differ); share cards use surface_0, so shared images get the tint; hard-coded colours (drawables
    // #edf1f6, #e5e9ef, #171c1f, white dialog/tab/widget backgrounds) stay; MDC default sheets and pickers may stay untinted;
    // the optional neutral_highlight is not mapped; colour state lists used as background drawables and as theme colours
    // (colorPrimary at night) are unverified on a device (inflate paths read the default colour, the accent state lists already
    // ran on an emulator). aapt2 stock-vs-patched diff: only the surface entries change, no string value changes; the compiled
    // state lists carry the framework lStar (0x01010647) and alpha attribute ids.
    // 2026-12-05 (issue #205, static only, runtime NOT_RUN): "Material You backgrounds" gained the "Dark style"
    // option: "Tinted page" (default) maps the page/toolbar to neutral1_900, cards and pills to neutral2_800 and
    // sheets to neutral2_700; "Black page" keeps the page and surface_2 stock, cards neutral1_900 and the toolbar
    // neutral1_800. Neither combines with "AMOLED black".
    // 2026-12-08 (issue #205, static only, runtime NOT_RUN): the favourites widget follows the same dark style.
    // The layout body and header now use new widget_background / widget_header_background colours (stock
    // surface_1 / primary_default; "Tinted page" accent2_800, "Black page" neutral1_900 / neutral1_800), and the
    // header text/icons use a qualified widget_header_foreground: stock surface_1 below Android 12 (dark on the
    // stock light night header) and on-primary neutral1_10 in night-v31 (white on the accent header). A darker
    // night-v31 widget_header_button drawable keeps the refresh chip text readable. The date drawable gets a
    // night-v31 variant (accent2_700 / neutral1_700); its text is stock n_lv_1 (near-white), not the red event-row
    // date. The Material You backgrounds bytecode part removes the provider's two setBackgroundColor calls
    // (body/header) and the header colour calls (five setColorFilter, updated-time setTextColor, progress
    // setIndeterminateTintList); the widget_stale badge and its stock surface_1 text stay. The body call's
    // conditional 65% alpha is not kept (the XML body is opaque). SofascoreSmokeTest checks both styles, the
    // qualified foreground, the header chip, the date drawable, the stale text and the single remaining
    // setBackgroundColor call; CLI 2.1.1 without -f applied "Disable ads" + "Material You backgrounds" and
    // dexindex showed the expected removals.
    // 2026-12-08 (issue #213, static only, runtime NOT_RUN): new opt-in "Use custom font" (filePathOption
    // fontFile, .ttf/.otf, required): replaces all nine res/font files (optimistic_vf, roboto_medium_numbers,
    // sofascore_mono_regular and the six sofascore_sans weights/widths) with the chosen font bytes. Every XML
    // style and Compose Typeface.create load reads these resources, so one file covers the app's own text
    // (system/emoji fallbacks are not changed); bold, condensed and score digits use the same file.
    // SofascoreSmokeTest (a stock TTF as the custom file; all nine emitted fonts equal it) and CLI without -f;
    // runtime NOT_RUN.
    // 2026-12-17 (issue #213 follow-up, no AppTarget change, runtime NOT_RUN): a variable font rendered at its default
    // weight everywhere. "Use custom font" now adds the file once as font/heval_custom_font (optional medium/bold
    // files as font/heval_custom_font_medium/_bold) and turns each of the nine fonts into a same-name font-family XML
    // (ids 0x7f090000-8 unchanged) with the resource's weight (400/500/700); a variable font gets 'wght' clamped to its
    // fvar axis and condensed fonts 'wdth' 75 (clamped) when the font has that axis; static files keep their OS/2
    // weight. SofascoreSmokeTest (stock optimistic_vf as the variable file, stock bold OTF as the bold file) checks
    // the ids, entries and decoded XML attributes; CLI 2.7.0 without -f (a variable TTF, wght 300-700, wdth 75-100)
    // and an aapt2 dump showed only the nine .xml entries and font/heval_custom_font 0x7f090009 as changes.
    // 2026-12-14 (no AppTarget change): removed the "Hide Sevilla and Marseille promotion" switch. Its key only gates a
    // PromotionBannerView on the Sevilla (2833) and Marseille (1641) team pages, and Block marketing notifications already
    // keeps every PromotionBannerView GONE.
    // 2026-12-14 (no AppTarget change, static only, runtime NOT_RUN): removed six more Hide promo sections switches, read
    // on 26.11.30 with dexindex. nba_banner (lui.e), promotion_sfl and promotion_utr (lui.f/h via lui.a): behind the
    // Promotions setting (Hide betting content forces it off) they only feed PromotionBannerView (lfs.E/G) and, for
    // SFL/UTR, the "Promotion modal" sheet; Block marketing notifications keeps that view GONE and dismisses the sheet.
    // featured_tournament_afcon_tab_enabled (window 2025-12-12..2026-01-21 in the AFCON enum) and
    // featured_tournament_popular_players_enabled (tournament 270 only): AFCON 2025 is over. should_show_world_cup (it
    // adds the WORLD_CUP main tab, covered by Hide main tabs' featured switch) and show_world_cup_calendar: the 2026
    // World Cup is over. The Sofa Season key check and the other promo switches stay.
    // 2026-12-14 (no AppTarget change, 26.11.30; runtime NOT_RUN): four additions, anchors read with dexindex and smali.
    // (1) Hide betting content: every read of the one static BrandingConfig field (jz6.c; 8 reads in 8 methods: the getter
    // jz6.m, FeedFragment.onResume, pb5/yx coroutines, l7a.S, nue.b/c/d; the two writers are skipped) passes through
    // SofascoreControls.sponsorBranding, null while the switch is on; each read sits behind the reader's own branding
    // check whose failed path already yields null. Found by field type, not by the check's strings (u8p.z and u8p.K look
    // alike). (2) Hide Games tab: the reminder check gcb.d (static (Context)Z holding "games_reminders_enabled") answers
    // false and GamesReminderWorker.doWork returns Result.success(). (3) Skip tips: the feed home-tab prompt check hf9.B
    // (PRIMARY_TAB_PROMPT_DISMISSED + NUMBER_OF_FEED_OPENINGS) answers false. (4) Disable telemetry: the app's Facebook
    // app-event sender ak0.P (STARTS_WITH "FacebookSdk not initialized while attempting logging") returns at once; it
    // only logs events, Facebook Login does not use it.
    // 2026-12-14 (no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Spoiler-free mode phase 6. The
    // Details module filter also drops TABLE_VIEW (period score tables of every sport) and now reveals at full time
    // unless final scores stay hidden; the match page tab filter also drops STANDINGS and CUP_TREE; EventDetailsFragment's
    // media highlight banner (anchor: the one call to a static (Context, IRecent, MediaHighlightSummaryResponse) builder,
    // the requireContext() and if-eqz before it) is skipped on a hidden page. Competition and team page standings parked.
    // 2026-12-15 (no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Spoiler-free mode phase 7, new switch
    // sofascore.spoiler_standings (on, depends on the master). Anchor: the kept model getter
    // StandingsResponse.getStandings (the only reader of the table list; StandingsTable is deserialized only inside
    // StandingsResponse); its return passes through SpoilerStandings.standings, which drops a table while a marked
    // match of its competition and teams is live (row live column liveMatchWinnerCodeColumn, or last seen live), a marked
    // competition's table while any row is live, and both after full time only with final scores kept hidden. Marks now
    // store the teams, competition and kickoff next to the event id (old marks are filled in when the match is next seen).
    // 2026-12-15 (later, same switch, static only on 26.11.30, runtime NOT_RUN): knockout trees. Anchor: the kept model
    // getter CupTreesResponse.getCupTrees (CupTree is deserialized only inside CupTreesResponse; component1/setCupTrees
    // have no app callers); SpoilerStandings.cupTrees drops a whole tree holding a marked match's tie (event id or both
    // teams) while the tie is live (CupTreeBlock.eventInProgress) or the match was seen live, or from kick-off on with
    // final scores kept hidden; a marked competition's tree while any tie is live (unknown competition counts as marked).
    // 2026-12-17 (issue #264, no AppTarget change, static only on 26.11.30, runtime NOT_RUN): Patch settings also opens
    // on a long press of the toolbar's profile picture (a tap stays stock). Anchor: the kept
    // MainActivity.onCreateOptionsMenu(Menu)Z and its single MenuInflater.inflate(int, Menu) into p1; right after it
    // PatchSettingsShortcut.addToMenu(p1) finds the menu_profile item's action view by entry name and sets the long press
    // (the core's ProfileShortcut). SofascoreSmokeTest checks the call, p1 and the stock findItem that follows.
    val COMPATIBILITY_SOFASCORE = Compatibility(
        name = "Sofascore", // App name as it appears in the Android launcher.
        packageName = "com.sofascore.results",
        apkFileType = ApkFileType.APKM, // Preferred or recommended file type.
        appIconColor = 0x384CF4, // Icon color in Morphe Manager.
        signatures = setOf("ecd3a2c9902adbef2653b105924a97f1755bbebb93c5f2b2a1fb56c7b009f841"), // CN=Sofa Score, O=SofaScore
        targets = listOf(
            // "version = null" means the patch works with the latest app target
            // and is expected to work with all future app targets.
            //
            // It is highly recommended to always include the exact app version you developed your patches for
            // or the last version you have confirmed as 100% working.
            // History (26.07.27 to 26.09.14 were supported until 2026-10-12, see the last note):
            // Verified 2026-09-17: 26.08.24 (the build users reported failing with a
            // NullPointerException in Disable telemetry - issue #7) patches cleanly with all
            // 5 patches. The crash came from returnEarly() being applied to an abstract
            // AppsFlyerLib.logEvent declaration; the fingerprint now requires an actual
            // method body, and the emitted bytecode was checked on this version.
            // Verified 2026-09-17 against com.sofascore.results 26.09.07 (versionCode 260907002,
            // universal, Android 12L+). This build shuffled a lot: the app-level premium gates
            // the old "Enable Premium" fingerprints targeted (aiInsights/removeAds/PremiumToken/
            // isPremium) are gone, FirebaseAnalytics.logEvent was removed, Adjust is no longer
            // bundled and the Facebook/Crashlytics SDK classes are R8-renamed (Crashlytics: superseded 2026-12-01, the public class is kept again). The patches were
            // re-anchored:
            //   - Disable ads: unchanged; UserAccount getForceAds/getForceHideAds/getHasServerAds
            //     are still unobfuscated.
            //   - Enable Premium: forces UserAccount.getHasPremium() and ProfileData.getHasPremium(),
            //     the two boxed-Boolean flags (as believed then; the 2026-11-22 audit on 26.11.09
            //     found no AI insights gate behind them, see sofascore/premium/Fingerprints.kt).
            //   - Disable telemetry: AppsFlyer Lib subclass logEvent, AppMeasurementSdk.logEvent,
            //     and Crashlytics (located via its collection-enabled SharedPreferences key).
            //   - Disable Facebook SDK: AudienceNetworkContentProvider onCreate only, plus
            //     manifest flags disabling FB auto-log/advertiser-ID. FacebookInitProvider
            //     must NOT be killed: the login screen builds FB Login handlers and crashes
            //     with "SDK has not been initialized" without sdkInitialize() (issue #24,
            //     fixed 2026-09-30; verified on 26.09.14).
            // The "Block marketing notifications" patch dismisses two in-app promo
            // sheets only; it cannot affect push. Missing match alerts on re-signed
            // builds traced to push delivery itself (issue #25); "GmsCore support" and
            // "Spoof signature" (added 2026-10-12) cover that.
            //   - Block marketing notifications: PromotionModal / tennis promo bottom sheet
            //     onViewCreated dismiss the sheet before it renders.
            // The "Disable Play Integrity" patch was dropped: this build does not bundle the
            // Play Integrity classes (the AppsFlyer SDK only references them, behind a catch),
            // so the patch had nothing to patch.
            // All 5 patches that existed then apply cleanly; SofascoreSmokeTest asserts the emitted bytecode.
            // Re-verified 2026-09-28 against 26.09.14 (versionCode 260914002, from
            // APKMirror): all 5 patches apply unchanged and the decompiled output shows
            // the same forced values (getHasPremium -> TRUE, ad flags false).
            // Verified 2026-10-07 against 26.09.28 (versionCode 260928002, APKPure bundle
            // merged). The tennis AI-insights promo sheet was removed in this build, so Block
            // marketing notifications treats it as optional (PromotionModal stays required)
            // and now also keeps the PromotionBannerView / PromotionalOffersBannerView
            // promotion banners GONE. The other four patches apply unchanged. Enable Premium's
            // description now states that server-served premium content (AI insights) is
            // not unlocked (issue #32).
            // 2026-10-12, 26.09.28 (still the latest on APKMirror): added "GmsCore support"
            // (shared builder, off by default; FCM push via FCMListenerService and Google login
            // via androidx.credentials GetGoogleIdOption, launch activity main.start.StartActivity;
            // here R8 inlined isGooglePlayServicesAvailable into GoogleApiAvailabilityLight.b, so
            // the shared fingerprint now anchors on its signature warning) and "Spoof signature"
            // (CN=Sofa Score cert, SHA-1 e235776b...4d23, from the APKMirror base APK; Firebase
            // checks it, issues #24/#25). Block marketing notifications now also no-ops every
            // FirebaseInAppMessagingDisplay.displayMessage, so FIAM campaign popups never show.
            // Assessed and rejected: forcing UserAccount.isLoggedIn (predictions, sync, chat all
            // need a real server token), update/review prompts (no Play Core, no custom update
            // screen), odds/betting, paywall and survey/popup surfaces (server-driven). The older
            // targets were dropped: the new patches were only verified on 26.09.28.
            // 2026-10-17: updated to version 26.10.05 (versionCode 261005002; signer CN=Sofa Score,
            // cert SHA-256 ecd3a2c9...9f841, SHA-1 unchanged). Every existing anchor stayed unique;
            // only R8 names moved. 26.09.28 was dropped (latest verified version only). Changes:
            //   - Shared GmsCore support: ensurePlayServicesAvailable is a(Context)V here (R8 dropped
            //     the version parameter), so the old (Context, int) fingerprint never matched; it now
            //     matches (Context), (Context, int) and (int, Context) and fails when missed.
            //   - New "Hide betting content" (off by default, like Flashscore's), anchored on
            //     preference keys plus shape: the static (Context, SharedPreferences)Z odds decision
            //     ("PREF_PROVIDER_ODDS_ENABLE"; 11 methods hold the key, only this one has the
            //     shape) -> false; EventHeadFlags getAdditionalOdds /
            //     getAdditionalOddsComparison / getRecommendedPrematchOdds (kept model) -> false; the
            //     static (Context)String Bet365 open-account link (URL prefix) -> null (both callers
            //     null-check); the static (Context)Z "PREF_PROMOTIONS_ENABLE" -> false; the static
            //     (Context)Z "ODDS_PROVIDERS_DISABLED" -> true (hides the dead odds settings row).
            //     This supersedes the "odds/betting" rejection above for these client-side gates.
            //   - Disable ads: getHasServerAds() false made the one-time "Active subscription"
            //     upgrade sheet open for everyone. Its modal-queue predicate (found through the
            //     "Active subscription" modal's <clinit> and the "PR_XAIST" key) now reads
            //     hasServerAds as true, so the sheet is never queued.
            //   - New "Disable rating prompts": the "Rating Info" modal predicate reads
            //     "ask_review_v3" as false, so the rating dialog is never queued (the modal queue
            //     never waits for a dismiss). This supersedes the "review prompts" rejection above:
            //     the dialog is the app's own (Play's review API isn't bundled).
            //   - The unused FacebookInitProviderFingerprint was removed.
            // Decompile-checked 2026-10-17 (CLI, no -f, all 10 patches Applied; every hook above,
            // the ServiceCheck return-void and the extension's "sign-in and notifications" text
            // match). Emulator 2026-10-17 (morphe-play, MicroG RE installed, stock control with the
            // same test key): patched cold-starts x2 with no crash; no upgrade sheet; the list and
            // match-page test banners are gone; the bet365 1X2 "Ad" odds block and 18+ text are
            // gone, there is no Odds tab, and Settings > Odds is hidden; no MicroG warning;
            // the C2DM register reaches MicroG RE with no error (no token logged). The battery
            // dialog didn't show (StartActivity finishes first; a known gap of the check).
            // 2026-10-19 (issue list; smoke test): Disable telemetry now no-ops AppsFlyer's
            // start, logSession, logAdRevenue and every logEvent overload (the Flashscore
            // approach: every concrete void of those names on the AppsFlyerLib subclass;
            // previously only the 4-arg logEvent), and forces the Firebase Analytics manifest
            // switch "firebase_analytics_collection_deactivated" to read as true in the
            // bytecode (the Truecaller approach; zzal.k0 reads it through the config helper
            // Boolean zzal.j0(String) here, and the read's result is overwritten with
            // Boolean.TRUE right after its move-result-object), so measurement never starts
            // and the automatic first_open / session_start / screen_view events stop. No
            // resource patch: a manifest edit would re-encode the whole resource table.
            // Rule 12 (2026-10-19 audit): the resource table is still re-encoded by the
            // default-on Disable Facebook SDK (its manifest flags) and by GmsCore support, and
            // that strips the literal surrounding quotes of the Arabic (values-ar)
            // string/fantasy_rebuild_squad_token. Not checked at runtime. (Finding of 2026-10-19; the
            // 2026-11-18 aapt2 diff on 26.11.09 below found no changed values, so it is open whether
            // the quote stripping still happens.)
            // 2026-10-22: updated to version 26.10.12 (versionCode 261012002; APKMirror bundle,
            // signer CN=Sofa Score cert SHA-256 ecd3a2c9...f841, identical on APKPure). All 9 patches
            // apply unchanged: SofascoreSmokeTest passes, and the Morphe matcher (FingerprintProbe)
            // resolves 14 of 15 fingerprints uniquely - the 15th, TennisPromoSheet, is the documented
            // optional sheet removed in 26.09.28. 26.10.05 was dropped (latest verified version only).
            // 2026-10-22 additions on 26.10.12 (owner-approved; all three new fingerprints OK-unique
            // in FingerprintProbe, asserted in SofascoreSmokeTest):
            //   - Disable telemetry, "Sofascore NATS analytics": the app's own first-party event
            //     sender (sends user_id, analytics_user_id, account id, advertising id, device info
            //     and geo with every event) returns early. Anchor: (String, FirebaseBundle)V shape
            //     plus "event_date" + "event_timestamp" (b9e.c here). The method never references
            //     the NATS client or the live-update connection, which stay untouched.
            //   - Disable telemetry, "Firebase Performance off": isPerformanceMonitoringEnabled
            //     (vp3.o here) returns false. Anchor: no-arg Z holding "fpr_enabled",
            //     "fpr_disabled_android_versions" and "com.google.firebase.perf.SdkEnabled".
            //   - Disable ads, "skip ad SDK start-up": ReleaseApp's no-arg void consent method
            //     ("ad_personalization" + "analytics_storage"; ReleaseApp is the unobfuscated
            //     manifest Application class) loses its single
            //     Thread.start() (the patch fails on any other count), so the background thread
            //     that sets ad consent and starts Mintegral/Unity/Moloco/Pangle/Equativ/Nimbus/
            //     AppHarbr and MobileAds.initialize never runs; the Firebase consent code stays
            //     and the shared R8 runnable's run() is untouched. Rule 9: every MobileAds static
            //     void is neutralised too (setAppVolume/setAppMuted come from the init listener and
            //     AppHarbr, openDebugMenu from the hidden developer options). The banner,
            //     interstitial, rewarded and IMA preroll load paths were traced: all are gated by the ad-free flags Disable ads already forces and by
            //     PREF_AD_ADAPTER_INITIALISED (stays false without init), so no GMA load hooks.
            //   - UserAccount.getDataSharingOptOut is deliberately NOT forced: it is serialized
            //     with the account and synced to the user's Sofascore account, so forcing it
            //     would change a server-side account setting, not just this device.
            //   Status: smoke test, Morphe matcher and CLI decompile check (all 9 patches Applied
            //   without -f; only the 3 new methods changed vs the earlier verification). Emulator
            //   (stock control, all 9 patches): no crash/ANR/MobileAds error; the stock Unity,
            //   Mintegral, Pangle, InMobi, Audience Network and AdMob data files and the fireperf
            //   settings fetch are absent in patched; live scores still update (clock and new
            //   incidents on a live match). Push, MicroG sign-in and the NATS transport not observed.
            //   The rule-9 MobileAds statics step was added after those runs: it is covered by
            //   SofascoreSmokeTest and a separate CLI decompile check, not by the emulator run.
            // 2026-10-28: updated to 26.10.19 (versionCode 261019002, APKPure XAPK, armeabi-v7a
            // only, signer unchanged). All seven patches apply unchanged: the smoke test passes,
            // CLI without -f applies all seven, and the patched UserAccount gates decompile to
            // getForceAds=false, getForceHideAds=true, getHasServerAds=false. No emulator run (the
            // bundle is 32-bit ARM only).
            // 2026-11-03: Heval Controls framework on 26.10.19 (Play arm64 fixture, vc 261019002).
            // Host: "Patch settings" (the UI name since 2026-11-03, was "Heval Controls") with a row
            // after "Preferences" in Settings (SettingsFragment's (View, Bundle)V onViewCreated
            // work, O here, calls HevalControlsEntry.addRow(root) first;
            // the row is a second ProfileClickableRowView). Runtime switches (Manager defaults kept):
            //   - Disable rating prompts, Hide betting content, Block marketing notifications are now
            //     feature patches (same names/descriptions). Rating no longer forces "ask_review_v3":
            //     the modal queue hook below drops "Rating Info". Betting: the same 5 sites, gated;
            //     the three EventHeadFlags getters have no local register, so they answer
            //     `flag && !isEnabled` right before their return. Marketing: the same sheets, banners
            //     and FIAM displays, gated (FIAM stubs that are already return-void are skipped).
            //   - New Hide AI insights (EventHeadFlags.getAiInsights) and Hide match tabs (7 getters:
            //     commentary, crowdsourcing, media, graphs, standings, cup tree, matches), plus a guard
            //     in navigateToTab (inlined into a Function1 lambda: the cast to the tab enum, found by
            //     its <clinit> names, followed by a cast to EventActivity) so a hidden tab is not added
            //     back.
            //   - New Hide promo pop-ups: the modal queue's enqueue ((descriptor)Z holding
            //     "last_shown_pop_up_timestamp", for the MANUAL modals) and its suspend evaluator
            //     ((descriptor, ...)Serializable in the same class, for the startup list) ask
            //     hideModal(name) first. The descriptor base is the "Rating Info" descriptor's
            //     superclass. Consent and Active subscription modals have no switch.
            //   - New Hide sports (25 switches, restart required): the Room results of
            //     "SELECT * FROM sport_order ..." and "SELECT sportName ... ORDER BY" (two lambdas) are
            //     filtered, the "isSelected = 1" results and the PREF_HOME_SPORT_V2 getter map a hidden
            //     selection to the first visible sport. Never empty; no DELETE exists, so no row is lost.
            //   - New Hide promo sections (10 Remote Config keys, restart required): Remote Config
            //     getBoolean (instance (String)Z reading the value handler's Patterns; the handler is
            //     found by "^(1|true|t|yes|y|on)$") asks hidePromoSection(key) first. What each key
            //     shows was read from call sites only.
            // FingerprintProbe: SettingsFragmentViewCreated and HomeSport OK-unique; all older ones
            // unchanged (TennisPromoSheet stays the documented optional miss). Smoke test green.
            // 2026-11-03 emulator (patched build of the release batch, stock control): cold start OK, the Patch settings row sits after Preferences, Hide Tennis removed Tennis from the sport strip and picker after a restart.
            // 2026-11-03 speed work on 26.10.19 (owner-approved):
            //   - Disable ads also skips the ad SDK start-up components, in bytecode (the patch has
            //     no resource pass): onCreate()Z of IronsourceLifecycleProvider,
            //     LevelPlayActivityLifecycleProvider, MBComponentLifecycleProvider and VungleProvider
            //     returns true, and Unity's AdsSdkInitializer.create(Context)Object returns
            //     Boolean.FALSE (all manifest-named, so the names are kept). An absent class is
            //     skipped. PicassoProvider is left alone (only stores a context; Picasso.get()
            //     throws without it).
            //   - Disable telemetry: FIAM's data-collection getter (no-arg Z holding
            //     "firebase_inapp_messaging_auto_data_collection_enabled" + "auto_init", p5d.T here)
            //     returns false, so no campaign fetch; EmojiCompatInitializer.create returns
            //     Boolean.FALSE (all 17 EmojiCompat.get() users are androidx code behind
            //     isConfigured()). AppsFlyer init is left: start/logEvent/logSession are already
            //     no-ops, init only sets local state in an obfuscated coroutine (with the deep-link
            //     subscription), and the invite-link generator reads its UID.
            //   - New Animation speed (opt-in; switches "Turn off animations" and "Faster
            //     animations", both off, restart): ReleaseApp.onCreate()V calls AnimationSpeed.init
            //     first, and all 12 Settings.Global.getFloat(ContentResolver, String, F) callers
            //     (all read "animator_duration_scale") call the extension's same-signature getFloat.
            //   - New Slower widget refresh (opt-in switch, off): the static (Context)V holding
            //     "enqueueUniquePeriodic_widget_periodic_refresh" and const-class
            //     WidgetPeriodicRefreshWorker (kv9.U here) passes its 1800000 interval through
            //     widgetRefreshInterval before the iput-wide (1 h while on; the 5 min flex stays).
            //   FingerprintProbe: ReleaseAppOnCreate, InAppMessagingDataCollection and
            //   WidgetPeriodicRefresh OK-unique. Smoke test and CLI without -f (all 17 patches) pass,
            //   and every changed site was checked in the patched APK. 2026-11-03 emulator: cold start OK, the Speed & battery switches are listed, Turn off animations on + restart runs without a crash; cold-start medians after speed-profile were the same as stock.
            // 2026-11-04: updated to 26.10.26 (versionCode 261026004, Play arm64 via gplaydl, signer
            // unchanged ecd3a2c9...f841). R8 split ReleaseApp: it now extends an obfuscated abstract
            // base (ds0 here) that holds the old onCreate body and the consent method. Two fixes:
            //   - Disable ads: AdSdkStartupFingerprint drops the ReleaseApp defining class and adds a
            //     Thread.start() call filter (the shared R8 runnable's run()V holds the same consent
            //     strings but starts no thread); the patch fails unless the match is declared by
            //     ReleaseApp or one of its superclasses. ReleaseApp.onCreate (Animation speed, Hide
            //     countries) is still the override that calls super, so those hooks are unchanged.
            //   - Hide sports: the shared Room lambda now reuses the selected-sport SQL register for
            //     the other queries, each loading its own SQL right before its prepare call, so those
            //     prepare calls are no longer counted as selected-sport sites.
            //   New in this build: an "Aurion" ad network (com.aurion11.sirius, Remote Config
            //   "aurion_ads_enabled") as an extra unit of the interstitial/rewarded placements. Its
            //   network choice sits behind the same placement config; that it is gated by the ad-free
            //   flags was not traced.
            //   FingerprintProbe: every fingerprint OK-unique except the documented optional
            //   TennisPromoSheet.
            // 2026-11-06, same build, three new patches:
            //   - Disable update prompts: the in-app update helper (o7o here, built with
            //     (ComponentActivity, I); superseded 2026-12-01: 26.11.23 takes (ComponentActivity)) returns at once from its Play Core check
            //     ((Context, launcher)V calling Task.addOnSuccessListener) and its flow
            //     ((AppUpdateInfo, launcher)V calling PendingIntent.getIntentSender). The check's
            //     listener forces an immediate update when Remote Config "force_update_to_version"
            //     is above the build (16172 on the server on 2026-11-06) or the update is 60+ days
            //     old; MainActivity.onStart resumes through the same flow method.
            //   - Hide match chat (Patch settings): the Chat button is the ExtendedFloatingActionButton
            //     with id floating_action_button in four layouts. The helper that shows it (static
            //     (EFAB, Function0)V with "PREF_CHAT_SHOW_ANIMATED_CHAT_ICON") and the button's (I)V
            //     motion method ask SofascoreControls.hideChatButton first; the extension keeps the
            //     chat button GONE with a pre-draw guard (three pages also set its visibility).
            //   - Hide main tabs (Patch settings): the tab list builder (static ArrayList(Context,
            //     String) reading "should_show_world_cup", over the tab enum naming MATCHES ..
            //     FANTASY) passes its result through SofascoreControls.filterMainTabs. A hidden tab's
            //     deep link finds no page (MainActivity's select-tab lookup gets -1 and does nothing).
            //   Not added (server values read on the emulator 2026-11-06): forcing hidden features
            //   on (team calendar, new box score, basketball rating, sort by final score, enhanced
            //   images are already true on the server) and "chat_translate_showDialog" (it gates the
            //   chat translation feature itself, not a pop-up).
            // 2026-11-11: updated to 26.11.03 (versionCode 261103003, signer unchanged
            // ecd3a2c9...f841). The launcher entry changed: main.start.StartActivity is now an
            // <activity-alias> targeting main.MainActivity (MAIN/LAUNCHER), so GmsCore support hooks
            // MainActivity.onCreate(Bundle) (public final, p0 is the Activity) instead of
            // StartActivity.onCreate. Two more patches needed re-anchoring:
            //   - Hide sports: R8 split the shared Room lambda (rows + selected sport in one class,
            //     names + selected sport in another, names alone in a third) and every query now loads
            //     its SQL right before its own prepare call; a selected-sport site is a prepare call
            //     whose nearest preceding SQL load is the selected-sport one.
            //   - Unlock developer options: a Compose lambda now also opens the developer dialog behind
            //     an unrelated Set.contains; the password gate is picked by String.getBytes (the typed
            //     value is hashed) shortly before its contains call.
            //   Every other fingerprint resolved unchanged except the documented optional
            //   TennisPromoSheet (gone since 26.09.28). Smoke test passes.
            // 2026-11-11, 26.11.03: new Patch settings switch "Turn off video autoplay" (off by
            //   default, Display). Anchor: the embedded YouTube player's load-or-cue helper (vmp.c in
            //   26.10.26, hep.c in 26.11.03), found as a static (?, Z, String, F)V holding both
            //   "loadVideo" and "cueVideo" (the only other "cueVideo" holder is the player's command
            //   runnable). The method has no local register, so the Z argument goes through a new
            //   (Z)Z helper on its class that answers false while the switch is on, so the player cues
            //   instead of loading. Block marketing notifications no longer looks for the tennis promo
            //   sheet (gone since 26.09.28). Manual play is unaffected (it sends "playVideo", not this
            //   helper). Not covered: in the Shorts viewer a swipe to the next short sends "loadVideo"
            //   directly, so only the first short is cued; after a player error the library's resumer
            //   re-cues instead of resuming. FingerprintProbe OK-unique on 26.10.26 (vmp.c); on
            //   26.11.03 the smoke test (real matcher, exactly one match) and dexindex; CLI patch
            //   without -f; not run on a device.
            // 2026-11-18: updated to version 26.11.09 (versionCode 261109002, signer unchanged).
            // Re-anchored: Hide sports (queries now prepared several times per lambda class) and Slower widget refresh (the
            // scheduler builds PeriodicWorkRequest.Builder(Class, 30, TimeUnit.MINUTES), hooked by SofascoreControls.widgetRefreshMinutes).
            // Smoke test (real matcher) green; CLI without -f, all 31 patches Applied; changed sites checked
            // with apkanalyzer; aapt2 string diff on 26.11.09 showed no changed values (checked 2026-11-18); not run on a device.
            // 2026-11-24: updated to version 26.11.16 (versionCode 261116002, Google Play arm64-v8a, signer
            // CN=Sofa Score unchanged). Two sites moved: Disable ads (the ad SDK start-up Thread.start is
            // now in the invokeSuspend of the coroutine the consent method launches; found by the
            // VunglePrivacySettings.setGDPRStatus + Thread.start calls) and Hide sports (the rows
            // query is held by two lambda classes, the selected-sport query by one). Smoke test (real
            // matcher) and CLI patch without -f checked on it; not run on a device.
            // 2026-12-01: updated to version 26.11.23 (versionCode 261123002, APKPure arm64, developer signer
            // unchanged; Play still serves 26.11.16). Re-anchored, static only, runtime NOT_RUN: (1) Disable telemetry:
            // Crashlytics' wrapper lost its Throwable method, but the public FirebaseCrashlytics class is kept again, so
            // recordException (both overloads), log and setCustomKey return early on it (collection getter step kept);
            // new Crashlytics NDK (kept FirebaseCrashlyticsNdk): prepareNativeSession and installSignalHandler return early
            // so no signal handler/Crashpad is installed (hasCrashDataForCurrentSession reads a never-set session id and
            // answers false; Java-side safety by reading, not run). (2) Hide promo sections: the Remote Config key is now
            // should_show_sofa_season_2026 and the patch fails when it is gone. (3) Disable update prompts: the update
            // helper's constructor lost its int parameter (now (ComponentActivity)); the patch and the test accept that.
            // (4) Hide sports: the lambda class that holds the names query also loads the column name "sportOrder" into
            // the same register, so the SQL-register scan now counts only SELECT/UPDATE/DELETE/INSERT loads as reloads.
            // (5) New opt-in "Hide Games tab" switch (sofascore.hide_main_tab_games, default off; the main-tab list gained
            // a GAMES constant). Every other anchor survived with R8 renames only (the 51 fingerprints are unique on the
            // real matcher, all patch tests green). Verified: CLI without -f with all 39 patches applied together and each
            // alone, a whole-APK method diff (0 removed; the 512 changed methods all belong to patch families), the
            // Crashlytics/NDK, update-prompt and Hide sports sites at instruction level with their callers, and an aapt2
            // diff by resource id (only the accent tokens and AMOLED surfaces change; no string changes). Not covered: the
            // American-football drive/field views and the "Graphics" tab (layout names only) for a marked game's score; the
            // new Season 26 recap flow is behind the same switch as the 2026 key.
            // 2026-12-01 on 26.11.23 (static only, runtime NOT_RUN): two new opt-in choices in Patch settings. "Start sport"
            // (13 sports, default Normal): the home sport getter (static (Context)String holding PREF_HOME_SPORT_V2, the main
            // screen ViewModel's start sport) gets StartSport.take() at index 0; its once-per-process answer is stored into
            // the getter's own static String cache, only while that cache is still null (cold start; a notification, deep link or restored state wins); a sport hidden by Hide sports gets no answer; the sport chip row (sport_order.isSelected) is not runtime-checked. "Date order" (day, month or
            // year first, default Normal): the one skeleton-to-pattern lookup (static (String, Locale)String with
            // Locale.Builder.setScript and ConcurrentHashMap.computeIfAbsent, i26.a) is given en-GB, en-US or sv-SE ("Year first" only changes numeric dates with a year, by CLDR reasoning, untested); literal
            // SimpleDateFormat patterns (80 sites) stay. Both fingerprints OK-unique on the real matcher. "System font" is
            // not feasible: the app ships 9 res/font files (Sofascore Sans, Optimistic, mono) loaded from XML styles and
            // Compose (40 Typeface.create callers, no ResourcesCompat.getFont call), with no single stable point.
            // 2026-11-26 on 26.11.16 (issue #189, static only, runtime NOT_RUN): new opt-in Patch settings
            // switch "Hide gambling warning pop-up" (sofascore.hide_gambling_popup, default off): the show
            // method of the Spanish responsible-gambling dialog (kept class SpainGamblingMessageDialog) is
            // found as the only static void(Context) holding "SpainGamblingMessageDialog" and
            // "SPAIN_GAMBLING_MESSAGE_INDEX" and returns at index 0 while the switch is on; the smoke test
            // (real matcher) asserts the gate and that the stock method has none. Spain only: other countries
            // get inline footers. INFERRED, unresolved: the dialog's static flag q means once per process
            // in the code, but the reporter sees it per match.
            // 2026-12-08 (issue #226, static only, runtime NOT_RUN): new opt-in "Hide Ticket Tracker"
            // (sofascore.hide_ticket_tracker, default off, restart required). FavoritesRootFragment's
            // tab builder passes its ArrayList (enum EVENTS, TICKET_TRACKER, TEAMS, COMPETITIONS,
            // ATHLETES) through SofascoreControls.filterFavoriteTabs before the pager adapter stores
            // it; the adapter builds both the tab strip and the pages from that list, so the pro
            // Ticket Tracker page and its tab disappear together. The enum is found by its <clinit>
            // names, the adapter call by shape, and the filter returns the list unchanged while the
            // switch is off. SofascoreSmokeTest (hook order) and FavoriteTabsTest (pure rule) pass;
            // CLI 2.1.1 without -f applied both selected patches and dexindex compare showed only the
            // two inserted instructions in a0()V.
            // 2026-12-10: updated to 26.11.30 (261130002, Play arm64, same signer). 2026-12-11: re-anchored the
    // spoiler EventRowModelMapper, developer options and the Play update check
    // (ugt.e(OnSuccessListener)); SofascoreSmokeTest 1/0 (main + glass); CLI 2.1.1 with the 41-patch
    // options file applied all (output AE1180A1C0ABB1C37CA3689450C653989DC42D852255202A16CD0A50572F06BC);
    // independent apply byte-identical. Runtime NOT_RUN.
    // 2026-12-18: updated to 26.12.07 (261207003, Play arm64 via goopdl, same signer ecd3a2c9...f841). R8 now
    // renames the Retrofit service (NetworkCoroutineAPI -> shg), its methods and Retrofit's annotation types:
    // Hide countries/competitions find the four event list requests by their endpoint path on the service
    // method's annotation (sport/{sport}/events/live, {date}/events/{page}, category scheduled-events,
    // {countryCode}/popular-events/{date}), then the single request lambda calling each. The match tab
    // builder is a case of the merged observer pl4.onChanged(Object)V (return type no longer pinned). The
    // media banner's scratch check follows branches (the next block branches before rewriting it). Hide
    // sports' queries moved (rows alone in jem, names alone in qzl). Long-press shortcut, fonts and glass
    // bar unchanged. Real probe, SofascoreSmokeTest + SofascoreGlassSmokeTest; runtime NOT_RUN.
            AppTarget(
                version = "26.12.07",
                versionCode = 261207003
            )
        )
    )

    // FotMob phone build. Note the Wear OS build shares the same package and its versions
    // look like "236.253021660w..."; the APKPure/APKMirror *latest* lookups sometimes return
    // the watch APK, so always check android.hardware.type.watch before using an APK.
    // Verified 2026-09-17 against 236.17398.20260827 (versionCode 17398) and
    // 236.17338.20260822 (the build from issue #8) from APKMirror; both patch cleanly.
    // The subscription manager is R8-obfuscated; the patch anchors it on the staff-account
    // email strings and identifies the subscription getter structurally (see
    // fotmob/plus/Fingerprints.kt), so obfuscated name rotation no longer breaks it.
    // Verified 2026-09-18 against 237.17536.20260911 (versionCode 17536, the current APKMirror
    // phone build). This release swapped the storage layer under the getter (236 read
    // SharedPreferencesRepository.get(Z), 237 goes through a settings holder), so the getter
    // search is now storage-agnostic: the manager's only non-constant no-arg boolean method
    // that does not hold the staff email. Both old 236 targets were re-checked and still pass.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-13, 238.17794.20261012 (versionCode 17794): "Enable FotMob+" forces the
    // subscription manager's valid_subscription getter true and the staff check false, which
    // removes ads and sends More > FotMob+ to MembershipActivity instead of PaywallActivity (both
    // seen on the emulator). That screen still said "No active subscriptions found" and the old
    // patch never exposed the "Exclusive app icons" picker: MembershipActivity reads the
    // RevenueCat entitlements from the server, so it cannot honestly show an active plan, and
    // the picker was drawn only in its entitlement branches. A new step calls the picker in the
    // NoEntitlement branch too: the screen lambda is the only method with that literal; the
    // picker is the MembershipActivity (I, composer)V method its entitlement branches already
    // call (T, 3 calls, reads string/app_icons 0x7f1300c3), on the same activity register; the
    // composer type comes from the branch's end-group (Z)V call. The step is skipped (logged)
    // when the literal is absent, and skipped with a warning (steps 1-2 still apply) when the
    // screen code has another shape. RevenueCat records and the valid_subscription pref are not
    // faked. "Early access" is marketing text only, with no client gate to unlock.
    // FotMobSmokeTest passes on 238.17794 and 238.17666 (same lambda, composer dj5); 237/236
    // not re-checked for this step (no APK at hand). Emulator (238.17794): no paywall, the
    // membership screen shows the 12-icon picker, switching to Barcelona changed the launcher
    // alias and switching back restored it, no crashes. The staff check is not runtime-testable.
    // 2026-10-18, 238.17794.20261012 (issue #64): "GmsCore support" (default off, no clone option:
    // the widget providers com.fotmob.widget.logos/.images are outside the package name) hooks the
    // manifest launch activity MainActivityWrapper.onCreate(Bundle) and rewrites the GMS/c2dm
    // constants and manifest entries for MicroG RE, so Sign in with Google (androidx.credentials Play
    // services provider -> Firebase Auth) can work on a re-signed build. "Spoof signature" routes
    // every getPackageInfo call (incl. Firebase's cert-hash helper) through the extension with the
    // original CN=Christer Nordvik certificate (SHA-1 5546e6c4b0c1f31b9e5a953a89a8bb6f25a2ad6f).
    // FotMobSmokeTest and a CLI patch + apkanalyzer check pass; rule-12 string diff: only
    // sw player_yellow_card loses its literal surrounding quotes. Facebook native-app login is not
    // covered by the spoof (the Facebook app reads the real certificate).
    // GmsCore support also skips the onboarding auto sign-in: in the OnboardingStartActivity
    // coroutine (found by its "Did not find any existing Google accounts" / "User seemingly
    // dismissed the automatic Google sign-in" log prefixes) it throws androidx's
    // NoCredentialException (TYPE_NO_CREDENTIAL constructor) right after the
    // google_server_client_id read, inside the try block whose NoCredentialException handler runs
    // (the stock no-account path), because MicroG RE ignores filterByAuthorizedAccounts and showed
    // its chooser uninvited at first start. The Sign in with Google button paths are unchanged.
    // 2026-10-19 (FotMobSmokeTest on 238.17794): Enable FotMob+ now requires exactly one candidate
    // subscription getter (singleOrNull; none or several fail the patch). The app-icon step (step
    // 3) is still skipped when the "No active subscriptions found" literal is absent (pre-238),
    // but on 238+, where the literal is present, a picker or NoEntitlement branch shape that no
    // longer matches now fails the whole patch instead of logging a warning, so a drifted icon
    // screen fails Enable FotMob+ (ad removal included) loudly.
    // 2026-10-22: updated to version 239.17834.20261016 (versionCode 17834; same CN=Christer
    // Nordvik signer). 239 removed the MainActivityWrapper class: .ui.MainActivityWrapper is now a
    // manifest activity-alias targeting com.fotmob.android.ui.MainActivity, so GmsCore support
    // hooks the manifest-declared MainActivity.onCreate(Bundle) instead (unique; the checkGmsCore
    // invoke-static/range p0 injection is unchanged). The other anchors (staff email strings,
    // "No active subscriptions found", TYPE_NO_CREDENTIAL constructor, the onboarding log
    // prefixes) resolve unchanged; only R8 names rotated. FotMobSmokeTest passes on 239.
    // 2026-10-22: two new patches on 239 (owner-approved), verified by FotMobSmokeTest, the
    // Morphe matcher (FingerprintProbe) and a CLI decompile check; runtime below.
    // - "Disable ads": shouldShowAds() (no-arg boolean holding the log string starting "Ads
    //   disabled: user is in sanctioned country", lc.f in 239) returns false, the FotMob+ path.
    // - "Disable telemetry": the "firebase_analytics_collection_deactivated" read answers TRUE
    //   (shared with Sofascore, shared/misc/telemetry), AppMeasurementSdk.logEvent(String, String,
    //   Bundle) returns early, the AppsFlyerLib subclass's start/logEvent/logSession/logAdRevenue
    //   (6 methods) return early, and in the classes holding "firebase_crashlytics_collection_
    //   enabled" only the synchronized no-arg boolean (the DataCollectionArbiter getter, e93.o)
    //   returns false; the unrelated static SDK_INT check merged into the other class is untouched.
    // 2026-10-22: three more patches on 239 (owner-approved), verified by FotMobSmokeTest, the
    // Morphe matcher (FingerprintProbe: each fingerprint OK-unique) and a CLI decompile check.
    // - "Hide betting content" (default off, like the other apps' betting patches): the odds gate,
    //   a suspend (Object)Object holding the log line starting "User has disabled odds in
    //   settings" (am9.b in 239), returns Boolean.FALSE at once. Match odds, the odds tab (built
    //   only when the gate allows), the odds promo and betting card offers wait on it. The odds
    //   format (NO_ODDS) reader is deliberately not forced: it feeds the account settings sync and
    //   would push "No odds" to the user's server-side settings. Settings > Odds and its age-gate
    //   dialog stay reachable, user-initiated.
    // - "Disable rating prompts": the only method constructing RatingAppMessage
    //   (<init>(String), suspend (Object)Object shape, u20.a in 239) returns null, which its caller
    //   already treats as "no message".
    // - "Disable FotMob+ promo popup" (owner's name): the public static no-arg PlusPromoConfig
    //   reader of the "fotmobplus_promo" Remote Config key (jnb.a in 239) returns null. Both
    //   callers null-check it: the promo eligibility coroutine answers false and the RevenueCat
    //   experiment attribute is not set.
    // 2026-10-22 runtime (emulator, ARM translation, stock control, all 8 patches): no crash or
    // ANR; on the match page the stock Stake/bet365 odds rows, banner and in-feed ad are gone with
    // no empty placeholder; GMA network lines 469 -> 0, Firebase Analytics reports deactivated.
    // Not reached on the emulator: the FotMob+ membership screen (no entry point in More, not
    // exported), the odds tab and betting cards (absent on the tested match) and the rating
    // prompt (shown 21-40 days after install). A second run with the 7 other patches and WITHOUT
    // Enable FotMob+ (the free-user path of Disable ads) also passed: no crash and no MobileAds or
    // ads_mobile_sdk exception on the tour, the odds row and banner gone, GMA lines 426 -> 0.
    // 2026-11-03: "Hide countries" (opt-in, Patch settings list fotmob.hidden_countries) on
    // 240.17974.20261023. Anchors are model/converter names R8 keeps: LiveMatchesAndLeagueRank.<init>
    // (match lists), LeagueConverter.convert (Leagues tab + onboarding) and the Suggestion
    // constructors (search); CountryFilter reads model fields by name (checked at patch time).
    // Smoke test, CLI without -f (all 14 FotMob patches) and jadx of every hook pass. Emulator
    // 2026-11-03: the picker lists about 219 countries; with England hidden it is gone from the
    // Leagues tab and search after a restart and back after Clear all (the day's match list had no
    // English matches, so match lists were not observed).
    // 2026-11-03: "Hide competitions" (opt-in, Patch settings list fotmob.hidden_competitions,
    // keys = league ids, a stage keyed by its ParentId; labels "country · name"; picker logo
    // images.fotmob.com/image_resources/logo/leaguelogo/{id}.png) on 240.17974.20261023. No new
    // anchors: the three Hide countries hook sites moved into one unnamed patch
    // (fotMobListFiltersPatch) that both list patches depend on, and each feature patch only rewrites
    // its patched()Z flag (CountryFilter / CompetitionFilter) to true. Seeds: the app's bundled
    // res/raw/available_leagues (388 leagues). Smoke test (both list patches, one filter call per
    // site) and CLI without -f (all 15 FotMob patches) pass. Not run on the emulator yet.
    // 2026-11-05 (#129): "Show FotMob+ logo" (default on). The home toolbar swaps between
    // ic_fotmob_logo_app_bar and ic_fotmob_plus_logo_app_bar from a Boolean flow: the toolbar
    // refresher reads the readable shouldUseFotMobPlusLogo field (found by shape, the observer that
    // writes it is left alone) and a second observer sets Toolbar.setLogo from the Boolean ternary.
    // The patch replaces the field read with const/4 1 and nops the normal-logo branch. Verified:
    // FotMobSmokeTest, CLI without -f, apkanalyzer (const/4 p0,1 and nop) and the emulator showing
    // "FOTMOB+" in the home header. The wordmark drawables themselves are untouched.
    // 2026-11-08: "Spoiler-free mode" phase 1 (default on; push filter in onMessageReceived, menu
    // items found by menu/activity_match_facts_v2 and menu/league_info, live score widget row, and the
    // six methods that format the live score and ask Match whether it started: a marked match
    // counts as not started there). One Patch settings switch per surface (notifications, match
    // lists, match page, widget; each off while the master is off) chooses what gets hidden, and each
    // hook calls its own check. Smoke test and a CLI run without -f (Applied; the six rows each call
    // the check for their surface and both menu hooks are present in the patched dex); not run on
    // a device.
    // 2026-11-09: added "AMOLED black", a Patch settings switch (fotmob.amoled_black, restart required).
    // The night Base.Theme.FotMob.DayNight is left as it is (each of its ten attributes is checked
    // against its stock gray); a new style HevalAmoledOverlay holds the ten attributes at AMOLED values
    // and the extension applies it to each new dark-mode screen while the switch is on (the page
    // background was already @color/black and the shared gray colors are untouched). A CLI run without
    // -f added exactly that style to the resource table (aapt2 diff, plus the usual id renames); not run
    // on a device.
    // 2026-11-11 (issue #146, 241.18134.20261030): the overlay items now reference four added colors
    // @color/heval_amoled_{0a0a0a,000000,141414,121212} instead of raw values. The league table row
    // tints itself via getColorStateList(getResourceId(cardBackgroundColor)), which threw on a raw value
    // and left the stats unbound. Smoke test, CLI run without -f and aapt2 dump (10 items -> 4 colors,
    // strings unchanged); not run on a device.
    // 2026-11-11 (241.18134.20261030): nine more night fills (colorContainer, predictor card and sheet,
    // onboarding sheet, top-transfer item, segmented track and inside-card selected, FIFA rank graph,
    // switch track unchecked) and popupMenuBackgroundColor joined the overlay, 20 attributes in all;
    // each was checked against its stock night gray and is used only as a fill (predictorCardBackgroundColor has no consumer in 241 yet; onboardingBottomSheetBackground only themes the Wear onboarding sheet). No app code reads any of them.
    // Smoke test, CLI run without -f and aapt2 dump; not run on a device.
    // 2026-11-22 (242.18410.20261117, owner rule of 2026-11-22): Spoiler-free mode hides a marked match's
    // score only while it is live. Every SpoilerFree check also reads Match.StatusOfMatch by its enum
    // constant name (kept; the patch checks the field and the constants) and shows the score again once
    // it is Finished, AfterExtraTime, AfterPenalties, AwardedWin, Aborted or Cancelled (unknown or
    // unreadable = live, hidden). After90Minutes ("After fulltime", the break before extra time) is not
    // in FotMob's own finished check (Match's X0 switch map) and stays hidden. The hooks run on every
    // bind; inferred from static reading, not observed: the main row's payload bind (n58.t) re-runs the
    // score binder on a status change, so the score comes back at the next update, and the widget and
    // live-update notification at their next refresh. New Patch settings row "Keep final
    // scores hidden" (fotmob.spoiler_keep_final, off, not in Calm mode) keeps finished matches hidden.
    // Fixed: the match header observer (e28, a MatchActivity holder) now answers to the match page
    // switch; the live-update notification's header "2 - 1 • 67'" and its "%d %s- %d" texts (score,
    // penalties) are masked ("? - ?") since they are built before its started check; the main row's
    // aggregate text (after Match's hasAggregate getter) and bold winner names (aggregate and match
    // status getters answer null) are hidden; the share text (MatchShareTextFingerprint, foc.e) takes
    // the kickoff branch. Pushes: the bundle's "status" (a MatchStatus name, MatchNotificationData
    // parses it with valueOf) lets the full-time push of a marked match through unless final scores
    // stay hidden; a missing status still blocks (which values the server sends per alert type is not
    // confirmed at runtime). Still not covered: team form / team-vs-team rows (ivd.w, gvd.w: the
    // win/draw/loss colour), the match page tabs (events hbe.o and s48, shot map t9c.o, stats), the event
    // share text (foc.d), the status text, and the bold winner of other rows (fa8.a) and the widget, which
    // (from static reading, not observed) only matter with "Keep final scores hidden" on. Same day: Hide countries/competitions also checks
    // the five constructors CountryFilter calls by reflection; "Hide betting content" forces only the
    // odds gate that FotMob's own "no odds" setting uses (wl9.b; wl9.c/d/f/g/k and the tk9/mj9 readers
    // are not gated, as with the setting) and its description says so; Disable ads: 242 has no legacy
    // com.google.android.gms.ads.MobileAds class (apkanalyzer: not found; the gms.ads package is present
    // with 45 methods, none of them MobileAds; the init log line is absent; ads come from the next-gen SDK), so
    // rule 9's shared neutraliser does not apply and no MobileAds method is no-opped; Enable FotMob+ fails loudly when
    // MembershipActivity exists but its "No active subscriptions found" literal is gone. Verified by
    // FotMobSmokeTest, SpoilerRulesTest, FingerprintProbe and a CLI run without -f; runtime NOT run (no
    // emulator check approved).
    // 2026-11-27 (242.18410, #106/#107): GmsCore support got the "Push via Google Play services"
    // option (signInOnly, default off): only the Identity sign-in client (action
    // ...identity.service.signin.START, Lwhg, bound through BaseGmsClient's 3-argument binding config)
    // goes to MicroG RE; FCM keeps the real Google Play services. Verified by FotMobSignInOnlySmokeTest and
    // a CLI run without -f (`-e "GmsCore support" -O signInOnly=true`; the CLI binds -O to the preceding
    // -e); with the option off the patched APK equals the previous bundle's except the dex holding the
    // gmscore extension class. Emulator 2026-11-27 (owner-approved; API 35 google_apis, Play services
    // 24.23.35, MicroG RE 7.3.0): c2dm stays stock, FotMob's push check passes in ~3 s with the FCM token
    // from Google Play services, and Sign in with Google opens MicroG RE's sheet via signin.START (the
    // sign-in itself was not completed). Stock control: re-signed FotMob without GmsCore support passes
    // the same push check.
    // 2026-11-28 (242.18410, #197): "Hide cookie banners" (opt-in; Patch settings switch
    // fotmob.hide_cookie_banners, on once patched). Anchor: HtmlWrapperActivity.onCreate(Bundle)
    // (manifest-declared, name kept), the publisher article WebView; its only
    // WebView.setWebViewClient call is followed by CookieBannerHider.install(webView) (extensions/
    // fotmob). That wraps FotMob's own client (getWebViewClient, every callback forwarded; the
    // R8-merged client class is shared with other WebViews and stays untouched) and, after
    // onPageCommitVisible and onPageFinished, runs a script that hides the OneTrust, Didomi,
    // Quantcast, Sourcepoint, Usercentrics, Funding Choices, Cookiebot and TrustArc containers (a
    // style sheet plus inline !important, re-applied by a MutationObserver) and resets html/body
    // overflow only while they carry a platform lock class (didomi-popup-open, sp-message-open,
    // qc-cmp-ui-showing, CybotCookiebotDialogActive), so a site's own modal locks stay. The Sourcepoint
    // container also holds its non-consent prompts (adblock or subscribe messages), which are hidden
    // too. Cosmetic only: no consent answer, no host blocked,
    // so consent-gated embeds may stay empty. Verified by FotMobSmokeTest, CookieBannersTest,
    // FingerprintProbe, CLI without -f and decompile (only HtmlWrapperActivity.onCreate and the Patch
    // settings registry change). Runtime (local emulator, US feed): with the final script (2026-11-29)
    // the SI (OneTrust) panel is gone, the page scrolls and renders, and the switch turns off and back
    // on. The Guardian (Sourcepoint) overlay was hidden and the page scrolled with the first version of
    // the script (2026-11-28, which also forced the unlock); the final script was not seen on a
    // Sourcepoint page. Switching it off brings the SI banner back without a restart. Not seen: EU-only
    // platforms, more publishers.
    // 2026-11-29 (242.18410, owner-approved idea batch; static analysis plus FotMobSmokeTest, FingerprintProbe
    // OK-unique on every new anchor and extension unit tests; runtime NOT run, no emulator check approved):
    // - Shared Remote Config hook (unnamed `remoteConfigOverridesPatch`): the static public final
    //   (String, boolean)boolean getter (f0h.A, 24 callers; found by that shape plus its two "Got exception
    //   while trying to get value for key [" strings) first asks RemoteConfigOverrides.get(key): -1 runs the
    //   stock code, 0/1 is returned. A key is forced only while its Patch settings switch is on and registered.
    // - "Disable update prompts" (on): the "app_update_android" reader (f0h.D, static no-arg Object, same
    //   string) answers null, FotMob's own "no app update object" path (MainActivity.onCreate is its caller).
    // - "Hide betting content" also forces Remote Config betting_insight_enabled false (i48.invokeSuspend then
    //   answers BettingInsightState.NotApplicable).
    // - "Disable live match notification" (off): android_enable_live_update_notifications false (5 readers; at
    //   cai.f(Context)Z a false value jumps to the "return false" exit).
    // - "Hide promo cards" (on, Calm mode): the CardOffer producer (n10.a, the only method constructing the
    //   kept-name CardOfferAppMessage) gets a gate that nulls the result of NetworkResult.b() before its
    //   if-eqz, so it takes the stock "no card offer" fallback (rating/profile messages).
    // - "Hide social and advertising rows" (on): extension-only; ActivityHooks.onActivityResumed ->
    //   SettingsRows hides the SettingsActivity rows layout_social and layout_advertise_with_us (resolved by name).
    // - "Open articles in browser" (off): the static helper that builds the HtmlWrapperActivity intent (ko4.C;
    //   static (Context, 4 Strings, Z, Z, I)V holding "registerWebviewWithGoogleAds" and one
    //   Context.startActivity) calls ExternalArticles.start instead; an external http(s) "url" extra opens in
    //   the browser, anything else or no browser starts the stock intent. Not covered: the TopNewsDetailsActivity
    //   web intent builder (yi9.k), whose callers include push notification PendingIntents/back stacks.
    //   Also not covered: the SimpleHtmlWrapperActivity launcher (ko4.B: promo cards, some buttons and
    //   links followed inside an article page).
    // - "Disable telemetry" also returns early from the remote debug log evaluation (aqb.a, "Remote debug
    //   log evaluation: ..." string) and its upload enqueue (aqb.b, "remote_debug_log_flush").
    // - "Disable ads" forces show_house_ads false at the same getter at patch time (static reading only: a10
    //   stores the value as a flag; not seen on a device).
    // - "Hide cookie banners" also hooks SimpleHtmlWrapperActivity.onCreate (manifest name kept, same
    //   setWebViewClient shape).
    // 2026-12-01 (242.18410, owner-approved batch; static analysis plus FotMobSmokeTest, FingerprintProbe
    // OK-unique on the three new anchors and MainTabsTest; runtime NOT run, no emulator check approved):
    // - "Hide main tabs" (opt-in, switches off): MainTabs.onResumed (from ActivityHooks) sets the
    //   bottom bar's menu items navigation_news / navigation_leagues / navigation_favorites invisible
    //   (resolved by name; the bar's Menu is found by return type because Material is R8-renamed).
    //   Matches and More have no switch. A hidden tab that is selected (restored state) goes to Matches.
    // - Unnamed tab hook: MainTabs.prepareIntent(p0) first in MainActivity's (Z)V "tab_number" method
    //   (i0, kept class, unique by that shape; onCreate without saved state and onNewIntent call it): a
    //   requested hidden tab becomes Matches. "Start on Following" (opt-in, off) puts tab_number 3 only on
    //   an ACTION_MAIN start whose intent has no tab_number and when Following is not hidden.
    // - "Hide onboarding sheets" (on): the prompt queue observer (yw7.onChanged, the "Prompt observed %s"
    //   string) asks PromptQueue.skips(prompt tag) before the prompt call and answers the enum constant
    //   HAS_NOT_TAKEN_TURN (found by its kept name in the enum's <clinit>) instead; tags dropped:
    //   WearOnboardingBottomSheet, video-onboarding, onboarding-dialog, card-offer (a server offer sheet, not
    //   onboarding: it is hidden by this switch even when "Hide promo cards" is off; the description says
    //   "offer pop-ups"). age-gate and the FotMob+ sheets are left alone.
    //   Follow-ups from the final review (hardening for the next FotMob build, none affects 242): the smoke
    //   test does not assert that the scratch register is dead (true on 242, every local is written before it
    //   is read); the HAS_NOT_TAKEN_TURN lookup takes the first sput-object after the name string (right in 242,
    //   would need to match the sput source to the new-instance if R8 reorders the stores); the prompt tag is
    //   read before the extension's try/catch; MainTabs returns silently when the bar id or its menu is missing
    //   and sets the three tab items visible whenever their switch is off; the notification switch only gates
    //   the queue prompt, not the settings toggle.
    // - "Hide notification permission prompt" (opt-in, off): the queue prompt that checks
    //   POST_NOTIFICATIONS and requests it (bg9.d, found by its (Context)Z + (Context, Activity)V static
    //   calls, the check verified to read that permission) answers HAS_NOT_TAKEN_TURN at once; settings
    //   toggles and other callers of the request helper are not touched.
    // Not built: Team of the Week hiding (enable_totw_v4 selects a version, not a visibility flag), Pass map
    // (client constant false; needs a live payload check), Predictor weekly reminder (user opt-in), AppStartPrompts
    // (not found), match insights (match_insights_enabled: e48 shows insights when any of that flag, the betting
    // flag or the server's MatchInsightsV2Config.c() is true, so the flag alone cannot be shown to hide them).
    // 2026-12-01 (243 port, part A): R8 renamed the FIELDS of com.fotmob.models.* in 243
    // (the class names stay), so Spoiler-free, Hide countries and Hide competitions no longer read fields by
    // their old names. The patches resolve each field at patch time (fotmob/models/ModelFields.kt: by unique
    // type, by toString label with outlined helpers replayed, League.parentId/countryName/isSuggested by shape,
    // call site and position) and throw a PatchException on none or several candidates. The names are written
    // into the extension's FotMobModels stubs (spoilerNames/filterNames). Match.MatchStatus constants are mapped
    // by runtime name from <clinit>. Match getters are inlined in 243, so the hasAggregate flag and the winner
    // reads are hooked at their iget sites. Known limits: League.isSuggested (the second of the four consecutive
    // boolean fields, group flag fourth) and League.countryName (the String after parentId, cross-checked by the
    // LocalizationMap call site) are positional anchors, not toString labels; FotMob no longer writes a ParentId
    // into its favourites file in 243, so parent-league favourites are not picked up by Hide countries; the
    // extension's runtime lookups of the marked-match fields fail OPEN (a failed lookup reports and shows the
    // score), which is unreachable while the names come from the same dex but is a design limit.
    // 2026-12-01 (243.18582 port, part B; target 243): 243 inlined
    // four helpers, so four anchors moved (class names of MainActivity/MatchActivity are kept):
    // - Tab hooks: the (Z)V tab method is gone. MainTabs.prepareIntent(activity, intent) is the first instruction
    //   of the onNewIntent helper (the only MainActivity (Intent)V naming "tab_number" and "matches_time"; the
    //   intent is a parameter there), and MainTabs.prepareOnCreate(activity, savedState) goes right after
    //   super.onCreate (taking over that instruction's labels) and only acts without saved state. MainTabs also
    //   hides the same items on the new navigationRailView (large screens).
    // - Disable update prompts / Disable FotMob+ promo popup: the 242 getters are inlined. Each caller reads its
    //   key through the shared typed Remote Config reader (invoke-static (KSerializer, String)Object, then
    //   check-cast of the kept model class AppUpdate / PlusPromoConfig); the cast result is set to null behind
    //   the switch's gate right before the caller's own null check (ConfigObjectGate.kt). Sites: AppUpdate in
    //   MainActivity.onCreate (string "app_update_android"); PlusPromoConfig in the RevenueCat attribute setter
    //   (strings "fotmobplus_promo" + "trial_popup_experiment_group") and in the eligibility coroutine (strings
    //   "fotmobplus_promo" + "Promo not enabled in config: %s").
    // - Slower live refresh: the limit's const/16 15 is hoisted to the start of the ticker; the fingerprint is
    //   iget MatchActivity int, if-lt, string; the helper now scales its argument (15 -> 30) so a wrong limit
    //   register can not become a wrong constant.
    // - "Start on Following" now applies only to a fresh start (prepareOnCreate); the onNewIntent helper only
    //   replaces a hidden tab (a plain launcher intent for the running app no longer jumps to Following).
    // Signatures untouched (signer verified for 243). Open: lineup goal/card/assist events (243 adds fantasy
    // assists to lineups) are not covered by Spoiler-free: no lineup hook exists (also true in 242), planned as a
    // follow-up. The navigation rail and the foldable/tablet side-by-side view are not runtime-checked.
    // 2026-12-01 (243, batch C-I; static analysis plus FotMobSmokeTest and the extension tests, runtime NOT run):
    // - Match page tab list (dg8.invokeSuspend in 243, found by the eight tab key strings plus "Should show odds
    //   tab, building url"): the six hideable tabs' ArrayList.add(descriptor) become MatchTabs.add(list,
    //   descriptor, match, key), one-for-one, on the stock registers (the key register still holds the const-string
    //   key; the Match register is the builder's MatchFact read, dominating every add). "Hide match tabs" (opt-in)
    //   registers one switch per tab (Commentary "Ltc", Lineup, Table, Stats, Playoff, H2H; all off); Facts and Odds
    //   are never touched. Spoiler-free leaves Ltc/Lineup/Stats/Table/Playoff out while the match page switch hides
    //   the score. MatchActivity's tab lookups (onStart, o0, the page-selected callback) search the list by key.
    // - League table live overlay (i1e.w in 243, found by the string "\nposition difference " and its own-class
    //   Match field): the read of that field goes through SpoilerFree.tableOverlayMatch (lists switch), null for a
    //   hidden match, so the stock "no live match" path runs. UNCOVERED Spoiler-free surface: the table's own
    //   points, position and position-change indicator are untouched and the live table may fold the running
    //   result into them. The auto-hide applies only once the match has started (not NotStarted, Postponed,
    //   KickOffDelayed, Cancelled; ToBeFinished, a match stopped mid-game, counts as started; SpoilerRules.hidesTabs).
    //   An unreadable match status keeps the tabs (fail-open, unlike the score surfaces). Un-marking on the open
    //   page does not restore the tabs until the data changes or the page is reopened.
    // - "Keep screen on in matches" (opt-in, off): the activity hooks add FLAG_KEEP_SCREEN_ON on MatchActivity
    //   (the tablet/foldable two-pane match view inside MainActivity is not covered).
    // - Not hooked on purpose: the status text yf8.f (Context, Match, Z) returns the minute or a status word for a
    //   marked live match and no score, and the design keeps the minute.
    // 2026-12-01 (243, batch C-II; static analysis plus FotMobSmokeTest, real-matcher probe OK-unique, runtime NOT run):
    // Spoiler-free coverage, no new switch (the existing match page, widget and lists switches decide):
    // - Facts tab card builder (aa8.invokeSuspend, found by its "Should show new insight card" log line; its data
    //   classes by the toString texts "MatchCards(match=", "OddsAdapterItems(matchOdds=", "OneTimeDownloadCards(
    //   matchTvCard=" and their labels): for a started marked match with hidden score Match's started check answers
    //   false, so the builder takes its pre-match path (no events/penalties cards = the goal lines with the running
    //   score, no top stats, top rated, player of the match); the highlight clips, stories, review article and odds
    //   item are null and the related news and betting insight list are empty. Facts is never hidden as a tab. The
    //   betting insight list (the continuation's List input) is masked as a precaution: it is odds-derived and not
    //   verified to leak. One rule for the whole hook (SpoilerFree.hidesFacts: started and hidden; an unreadable
    //   status keeps the tab, fail-open like the tabs). The pvp (p88.k) and preview articles (p88.l) are added only on
    //   the pre-match path, so they newly appear for a hidden live match. UNCOVERED: the pre-match cards that also
    //   show during play (match info, team form, insights card) and ga8.a0(Match) (an unidentified card added on both
    //   paths) were not checked for in-play text.
    // - Team widget (z9e.m builds ty9, "OngoingMatchUiModel(matchId="): both score strings go through
    //   SpoilerFree.maskScoreInTeamWidget ("?" while hidden, widget switch; no Activity needed). z9e.s (large layout)
    //   shows the previous FINISHED match of the TeamInfo list ("h - i" via StringBuilder.append(I) and a W/D/L result),
    //   a different match than the live one, so it leaks only with "Keep final scores hidden" on: UNCOVERED. z9e also
    //   keeps a serialised model_json of the widget model: a ty9 cached before the match was marked may show the real
    //   score until the next update if rendered without passing z9e.m (unverified).
    // - Probe coverage: the four toString lookups (MatchCards(match=, OddsAdapterItems(matchOdds=,
    //   OneTimeDownloadCards(matchTvCard=, OngoingMatchUiModel(matchId=) are not Fingerprint objects, so the probe
    //   cannot list them; the patcher's own single-match requirement in the smoke test (a real patcher run) proves
    //   them. The probe covers the other fingerprints (42/42 OK-unique).
    // - League bracket node (PlayOffBracketsMatchView, bind method by its (PlayOffMatchups, I, Z, Z, I, Z)V shape): both
    //   score boxes go through maskBracketScore (lists switch), asking the tie's legs (the rebuilt two-leg Match has no
    //   id). UNCOVERED: the Compose bracket (q6g.p / oh1.i, used by the match page Playoff tab, which is hidden for a
    //   marked live match) and the winner colouring.
    // - Share lineup (menu_share_lineup): visible only for expected (pre-match) lineups and the sheet gets only the
    //   teams and the match id, so no switch. Lineup goal/card/assist markers elsewhere (header, team and player
    //   pages, the event share text hxc.e, team-vs-team rows) are UNCOVERED and unverified.
    // 2026-12-02 "Accent colours" (opt-in, issue #205) on 243.18582.20261126, static only, runtime NOT_RUN. FotMob's
    //   green is not one token. Views: only the brand attributes of Base.Theme.FotMob.DayNight (values and
    //   values-night), ThemeOverlay.FotMob.Dialog.Legacy and Widget.FotMob.Toolbar are repointed to new
    //   heval_accent / heval_accent_on_dark / heval_accent_variant colours (each stock reference is checked first); the
    //   shared greens fot_mob_green, accent_green and ufo_green are NOT edited because win/loss, live, rating, odds,
    //   home-stat, substitution and pitch attributes use them. Compose: the app theme holder's <clinit> (found by
    //   shape: three own-type static instances, loads both pool fields) gets the computed colours in place of the two
    //   pool loads, through the pool's own Color(long) converter (all read from the pool <clinit>, found by its two
    //   literals 0xff00985f and 0xff61df6e; FingerprintProbe OK-unique). Clubs: the 16 of Sofascore (shared table and
    //   math in shared/misc/theme); surfaces #e8e8e8 day, #333333 night, black night label (FotMob's night button text).
    //   Night keeps the stock two-green distinction: accent_green / ufo_green refs read heval_accent (night accent),
    //   fot_mob_green refs (not-selected state, switch track, onboarding fill) read heval_accent_variant (80% lightness,
    //   raised to >= 3:1 on #333333). In the dark Compose palette the switch-track slot that held #00985f gets the night
    //   variant (a const-wide + converter before its constructor call, the day accent restored right after), so dark clubs
    //   (Chelsea, Aston Villa, Newcastle) keep a visible track. KNOWN LIMIT: the Compose match row (jb8.a in 243, a
    //   general match row used for live, finished and postponed games) has ONE read of the theme's primary slot, in the branch
    //   that draws the highlighted minute/status label (the plain label reads a grey slot), so that label follows the club
    //   colour while the View live indicator stays green; it stays readable. Not hooked: the active palette comes from a
    //   CompositionLocal and cannot be checked without a device, and the hook would add branches to a 1,368-line composable. Compose slots k/lh5/mf5/ai5 of the dark
    //   palette follow the night accent. Release only whole apps with all planned patches done.
    //   LIMITS: Material You is deferred, not offered (the Compose holder is built in a Context-less static initializer and a runtime read cannot be verified without an emulator);
    //   the pool fields stay green for the lineup pitch, referee comparison, match difficulty and bracket; direct
    //   @color uses in layouts and drawables (contact and legal buttons, support header, new-updates fab, AI link icon,
    //   top-player card, coach win bar, attendance bar, h2h bar, pause circle, app-icon glyph) and the alpha tints
    //   (green_04..green_70) stay green; the dark palette's second slot that held #00985f (the Compose switch
    //   track) gets the night variant, see above; the light theme's bi5 slot that held #33c771 is untouched. Compose slots mapped by simulating the clinit
    //   (register moves), not observed on a device.
    // 2026-12-18 (245.18750.20261204 same fixture; no AppTarget change; static evidence only, runtime NOT_RUN):
    //   (1) Spoiler-free mode item 18: MatchActivity.onCreate's getBoolean("PARAM_HASSCORE") result goes through
    //   SpoilerFree.headerHasScore(flag, extras) (anchor: the kept class/method name plus the string and the
    //   getBoolean/move-result right after it), so a marked match opened from a row, the widget or a notification
    //   no longer shows the intent's score before the Match loads. (2) "24-hour time" (opt-in, fotmob.time_24_hour):
    //   every app call to DateFormat.is24HourFormat, DateFormat.getTimeFormat and DateUtils.formatDateTime goes to
    //   HourFormat (framework references only). (3) "Use custom font" (build-time): roboto_flex.ttf and
    //   roboto_medium_numbers.ttf get the user's file; optional medium/bold files are new font resources that the
    //   flex_* family entries of weight 500-599 / 600+ point at.
    // 2026-12-17 (245.18750.20261204 same fixture; no AppTarget change; runtime NOT_RUN): #260 "Navigation bar"
    //   page row (id fotmob.floating_navigation_bar_page, needs the floating bar), the same hxreborn
    //   NavigationBarPage port as Truecaller: settings in the app's heval_navigation_bar preferences, read when
    //   the bar is created, GlassConfig constants as defaults. Extension only; the install() hook is unchanged.
    // 2026-12-14 (245.18750.20261204; runtime NOT_RUN, no emulator approval): "Floating navigation bar" (opt-in
    //   patch, switch fotmob.floating_navigation_bar off by default, restart required): one invoke-static
    //   FloatingNavigationBar.install(bar) right after MainActivity.onCreate's iput-object of the
    //   findViewById(id/bottomNavigationView) result (check-cast BottomNavigationView, after setContentView),
    //   with the iput's value register. At run time (Android 12L+) the bar leaves linearLayout_listColumn for a
    //   glass FrameLayout at the bottom of activity_main's root FrameLayout; no placeholder keeps its id (Hide
    //   main tabs and the Snackbar anchor find the real bar), its layer-list background is replaced by the
    //   surface layer (no divider), the glass hides with the bar when FotMob shows the navigation rail, the
    //   bottom inset FotMob's rootView insets listener gives the bar is taken off again, and scrolling lists in
    //   main_fragment get bottom padding (clipToPadding off) above the glass. No layout or resource edits; the
    //   fotmob extension keeps its default minSdk (Java 17 language level only). Glass code shared with
    //   Truecaller's port of hxreborn/morphe-patches 55f4dc7 (GPL-3.0, §7(b) credit kept, see NOTICE); any glass
    //   failure falls back to the stock bar.
    // 2026-12-17 (issue #264, no AppTarget change, static only on 245.18750.20261204, runtime NOT_RUN): FotMob's main
    // screen has no profile picture, so a long press on the bottom bar's More tab (navigation_more; also on the
    // navigation rail) opens Patch settings; a tap stays stock, the tab's tooltip gives way. No new bytecode site: Patch
    // settings now depends on the activity hooks (FotMobApp.onCreate after super), and ActivityHooks.onActivityResumed
    // calls PatchSettingsShortcut.onResumed on every MainActivity resume (the bar can rebuild its tab views).
    val COMPATIBILITY_FOTMOB = Compatibility(
        name = "FotMob",
        packageName = "com.mobilefootie.wc2010",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00985F,
        signatures = setOf("99eb36651caf7752dc34770ee1afbf5b5f4e07a906243904104eb5acc9ffbaf4"), // CN=Christer Nordvik, O=Score Service
        targets = listOf(
            // 2026-10-22: 239.17834.20261016 replaces 238.17794.20261012 (latest version only,
            // owner 2026-10-19); see the 2026-10-22 note above for what was verified on it.
            // 2026-10-29: 240.17974.20261023 (versionCode 17974, APKMirror arm64/universal, same
            // CN=Christer Nordvik cert). StaffAccountFingerprint gained the no-arg Boolean shape:
            // 240 has a second method holding the staff address (ks4.b(Lir4;)Z), which made the
            // string-only fingerprint match twice. All eight patches apply unchanged.
            // 2026-11-02: "Use system font" (opt-in, issue #110) added on 240.17974.20261023,
            // verified by FotMobSmokeTest and the Morphe matcher (FingerprintProbe, both
            // OK-unique). It moves the app onto FotMob's own system-font path (its Burmese path):
            // the static <clinit> that stores `SDK_INT > 27 && language != "my"` into a boolean of
            // its own class (mf5 in 240) stores false, the static (Context, I, String, I)Typeface
            // loader that reads SDK_INT and calls both Typeface.create overloads (pae.k, 16 View
            // callers) returns at once (since the 2026-11-02 follow-up below, through the
            // extension), and the resource part sets the six font items of style
            // Base.Theme.FotMob.V26 (values-v26) to the base theme's sans-serif families and
            // TextAppearance.FotMob.Switch to sans-serif-medium.
            // 2026-11-02 (#110 follow-up): plain sans-serif is still Roboto on devices with their
            // own UI font, so the patch now carries extensions/fotmob. SystemFontPatch maps
            // sans-serif / sans-serif-medium / sans-serif-black (and null or "") to the device font
            // named by the framework strings config_bodyFontFamily / config_bodyFontFamilyMedium,
            // and passes every call through unchanged when the device has none. The loader (pae.k)
            // returns SystemFontPatch.create(p2, p3); Compose's PlatformTypefacesApi28 factory
            // (ComposePlatformTypefaceFingerprint, a library-shape anchor) starts with
            // p0 = composeFamily(p0); every app-dex Typeface.create(String, int) is redirected to
            // SystemFontPatch.create (the extension package is excluded, so its own fallback call
            // stays direct). FingerprintProbe on 240: AppFontFlag (mf5.<clinit>),
            // ComposePlatformTypeface (n07.a) and TypefaceLoader (pae.k) each OK-unique.
            // Verified: FotMobSmokeTest, CLI without -f, decompile, and the emulator
            // with the AOSP font overlay (Source Sans) showing the device font on the match list.
            // Not verified: a real Pixel (Google Sans Text), other screens, OEM font changers.
            // 2026-11-03 (owner-approved speed work + Patch settings), on 240.17974.20261023,
            // verified by FotMobSmokeTest and a CLI run without -f; 2026-11-03 emulator: the Patch settings row sits after Support and lists every switch, Turn off animations on runs without a crash (setDurationScale not blocked). The patched dex no longer matches Play's baseline profile (after a speed-profile compile the odex is 1.2 MB vs 26 MB stock), but cold-start medians showed no measurable difference:
            // - "Patch settings" (host, default on): a row after Support on SettingsActivity
            //   (manifest activity, name kept): onCreate calls HevalControlsEntry.addRow(this) right
            //   after setContentView, and the row inflates the stock settings_line_left_icon layout.
            //   FotMobApp.onCreate (manifest Application) registers extensions/fotmob ActivityHooks
            //   after super.onCreate() for the display features.
            // - Converted to switches (ids fotmob.<feature>, default on, Manager defaults unchanged):
            //   Hide betting content, Disable rating prompts, Disable FotMob+ promo popup (gates at
            //   index 0) and Use system font (restart; the font flag store goes through a (Z)Z value
            //   helper, the loader is gated, the extension checks the switch, and the resource part
            //   no longer edits Base.Theme.FotMob.V26 / TextAppearance.FotMob.Switch in place: it adds
            //   HevalSystemFontOverlay (+ HevalSystemFontSwitch/-SwitchText), applied to each
            //   activity's theme in onActivityCreated while the switch is on).
            // - New switches (opt-in): "Turn off animations" / "Faster animations" (restart; every
            //   app Settings.Global.getFloat(ContentResolver, String, float) - 11 methods - calls
            //   AnimationSpeed.getFloat, which changes only animator_duration_scale; ValueAnimator
            //   duration scale set by reflection on resume, API 33+ listener, API 34+ no activity
            //   transitions for Off; Off wins) and "Slower live refresh" (MatchActivity's 1 s ticker
            //   in a switch-merged Runnable, pz.run in 240: the const/16 15 before the if-lt that
            //   leads to "Refreshing match facts!" goes through an (I)I helper answering 30).
            // - Disable ads also returns true at once from AudienceNetworkContentProvider.onCreate
            //   and VungleProvider.onCreate (manifest names). Disable telemetry also stops the
            //   Remote Config realtime stream (the synchronized (J)V of the class holding
            //   "/namespaces/firebase:streamFetchInvalidations", p82.e), forces the
            //   "enable_appsflyer_sdk" read to false (rb5.invokeSuspend; AppsFlyer is never
            //   initialised, so click.fotmob.com OneLink deep links no longer resolve in the app;
            //   the firebase.test.lab check is untouched) and returns TRUE from
            //   EmojiCompatInitializer.create (EmojiCompat stays unconfigured).
            // 2026-11-04: 241.18134.20261030 (versionCode 18134, Play arm64 via gplaydl, same
            // CN=Christer Nordvik cert) replaces 240.17974.20261023. Every fingerprint still
            // matches; one change: Team became a Kotlin class, so the field Hide countries /
            // Hide competitions read by reflection is now "id" (still serialized as "ID", so the
            // favourites files are unchanged). Verified: FotMobSmokeTest (all 15 patches) and a CLI
            // run without -f with a decompile of the hook sites. Not run on the emulator.
            // 2026-11-18: updated to version 242.18410.20261117 (versionCode 18410, Play arm64, same
            // CN=Christer Nordvik cert) replaces 241.18134.20261030. Re-anchored:
            // - Enable FotMob+ app icons: R8 keeps the MembershipActivity in v0 in two branches and in v5
            //   (after move-object v5, v0) in the NoEntitlement one, so the activity register is tracked
            //   from the check-cast through the branch instead of read from the picker calls.
            // - Hide countries / competitions / Spoiler-free: League, LeagueMatches and Match became
            //   Kotlin classes (League rawCountryCode/id/parentId/countryName/nameNoLocalization, Match id;
            //   JSON names unchanged), LeagueMatches is rebuilt through (Collator, League, List, int),
            //   LiveMatchesAndLeagueRank.<init> gained a SystemMessage parameter.
            // - Spoiler-free widget: the started checks moved from the row builder into the state
            //   builder it calls (static (Context, Match, String)); each started check is overridden. The
            //   separate status label hook is gone (the status text comes from the same branches).
            // - Show FotMob+ logo: the two drawable ids are looked up by name (ic_fotmob_plus_logo_app_bar
            //   and ic_fotmob_logo_app_bar; ids moved from 0x7f0802c5 to 0x7f0802cd).
            // - Turn off / Faster animations: 12 getFloat callers (11 in 241), all redirected.
            // Verified: FotMobSmokeTest (all 18 patches), a CLI run without -f (all 18 Applied), apkanalyzer
            // on the picker call, the widget state builder and the logo observer, and an aapt2 string-pool
            // diff stock vs patched (identical). Runtime NOT_RUN (no emulator approved).
            // 2026-12-01: updated to version 243.18582.20261126 (versionCode 18582, Play arm64, same
            // CN=Christer Nordvik cert; replaces 242.18410.20261117). The real Morphe matcher on 243 first found
            // 32 of 36 fingerprints unique; the four it could not find (FotMob+ promo config getter, app update
            // config getter, MatchFacts refresh literal, the tab-from-intent method) were re-anchored, and R8 now
            // obfuscates the com.fotmob.models.* field names (see the part A note above). Verified: the full
            // FotMobSmokeTest on 243 and :extensions:fotmob:testDebugUnitTest (fresh runs through the guard), the
            // real matcher 38 of 38 fingerprints OK-unique, a CLI run without -f with every one of the 29 patches
            // Applied alone and together (271 methods changed, 0 removed), a register-liveness and cfg check of every
            // hand-written hook (scratch registers dead on every path), the resolved Spoiler-free/filter names checked
            // against the real 243 classes, and an aapt2 diff by resource id (no string value changed; only the
            // Windows case-duplicate id renames and AMOLED/font additions). Per-patch attribution was done for
            // patches 1-8 only. Runtime NOT_RUN (no emulator approved).
            // 2026-12-10: updated to 245.18750.20261204 (18750, Play arm64, same signer). 2026-12-11:
    // re-anchored League.countryName, leagueIsSuggested and the refresh ticker; smoke 1/0 (main +
    // sign-in-only); CLI without -f applied all 24 (output
    // 8B1B6382243D4DC7363A7D0452AD6E010A12999A0515C79479362ED5485CDC53); independent apply
    // byte-identical. Runtime NOT_RUN.
            // 2026-12-14 (245.18750.20261204, static only, runtime NOT_RUN): "Hide match facts cards" (11 switches,
            //   all off) passes each Facts card through MatchFactsCards right after the builder's read (yh8.invokeSuspend,
            //   found by "Should show new insight card"; fields from the MatchCards / OneTimeDownloadCards toString
            //   labels); insights and referee are hooked where their two sources meet. Every card is null-checked or
            //   goes through the null-safe hp.d list helper on both paths (read from the smali). "Hide Predictor promos"
            //   nulls the "predictor_onboarding" object in xh8.invokeSuspend (null = no Predictor link on the poll
            //   card). "Start on Following" became the "Start tab" choice (Following keeps fotmob.start_on_following;
            //   Leagues, News added). "Disable FotMob+ promo popup" also forces fotmobplus_show_expire_sheet false
            //   (resubscribe sheet, mfc.b) through the RemoteConfigRules table.
            // 2026-12-15 (245.18750.20261204, static only, runtime NOT_RUN): Spoiler-free mode hides league tables
            //   (owner 2026-12-14). FotMob's Table is built only by the table parser and reaches the screen only through
            //   LeagueTable's sub-table list and its two extra Table fields (dexindex xrefs on 245: readers bl7.a0,
            //   pfe.b, fi8.b0, xh8, xu5, kvd.emit, nu0, kle, ta9 and LeagueTable.a(I); copies mk7.emit and the parser).
            //   Every read outside the model's own methods and the LeagueTable builders goes through
            //   SpoilerFree.leagueTables|leagueTable1|leagueTable2 (empty / null while hidden); each reader already
            //   size-checks, null-checks or iterates (read from the smali), so each shows its stock "no table" state.
            //   Fields by anchor: LeagueTable.id after the toString label "', id=", its single List field, its two
            //   Table fields, Match.matchDate after ",matchDateEx:"; a Table's live matches are found at runtime by
            //   element type (com.fotmob.models.Match). Marks stay plain match ids; league, parent and kickoff go to
            //   a side record (heval_fotmob_spoiler_marks) for "Keep final scores hidden".
            AppTarget(
                version = "245.18750.20261204",
                versionCode = 18750
            )
        )
    )

    // Verified 2026-09-18 against com.myfitnesspal.android 26.37.0 (versionCode 51401) from
    // APKPure. 26.37.0 removed the old local `SubscriptionPreferences.getPremiumPlusEnabled`
    // gate; premium is now server-driven through queryenvoy `FeatureState` objects
    // (feature + entitlement + tier). The patch overrides the two enum-companion parsers
    // (Entitlement -> Entitled, Tier -> PremiumPlus), which is the single conversion point
    // for every feature state deserialized from the server.
    // Re-verified 2026-09-28 against 26.38.0 (versionCode 51448) from APKPure: the same
    // companion parsers still match and the patched output returns Entitled/PremiumPlus.
    // Verified 2026-10-07 against 26.39.0 (versionCode 51509, APKPure base split): all
    // patches apply unchanged; MyFitnessPalSmokeTest passes.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // Verified 2026-10-14 against 26.41.0 (versionCode 51589, APKPure XAPK merged, arm64; the
    // owner keeps only the latest verified version). Enable Premium+ now finds both parsers by
    // shape (static (String) -> Entitlement/Tier on the enum's companion, reading its Unknown
    // fallback) instead of the R8 names `$a`/`a`; the entitlement enums are unchanged. 26.41.0 adds
    // the Datadog SDK (RUM, crash/ANR, network tracing): the new Disable Datadog telemetry makes
    // the app's DatadogRumStartDecision function (kept return type + SkipReason.FLAG_DISABLED
    // branch) always return Skip(FLAG_DISABLED), so the SDK core is never initialized.
    // MyFitnessPalSmokeTest passes.
    // Emulator 2026-10-14 (26.41.0, logged out): no crash. The app never logs Datadog start-up, so the
    // Datadog skip is verified in bytecode only.
    // 2026-10-25: updated to version 26.42.0 (versionCode 51610; APKPure XAPK merged, same
    // signer); MyFitnessPalSmokeTest passes; CLI (no -f) changes only the Entitlement/Tier
    // parsers and the Datadog start decision. Emulator not re-run for this bump.
    val COMPATIBILITY_MYFITNESSPAL = Compatibility(
        name = "MyFitnessPal",
        packageName = "com.myfitnesspal.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0072BC,
        signatures = setOf(
            "e391b8490556f1066d25f55a93a38b989d581545032c60ebab99b37bee2fdc28", // Google Play app signing key (CN=Android, O=Google Inc.)
            "e2f39185315095611b23f9602cef6332a89db8960ee76a45fb41eeef4975d95d" // CN=MyFitnessPal LLC (older builds, rotation lineage)
        ),
        // 2026-10-28: updated to 26.43.0 (versionCode 51626, arm64-v8a). Both patches apply
        // unchanged: smoke test green, CLI without -f applied both, and the patched Datadog start
        // decision decompiles to Skip(FLAG_DISABLED).
        // 2026-11-04: updated to 26.44.0 (versionCode 51651; Play arm64 split bundle merged, same
        // signer). Both patches apply unchanged: smoke test green and CLI without -f applied both.
        // 2026-11-11: updated to 26.45.0 (versionCode 51670): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-22: updated to 26.46.0 (versionCode 51691, Google Play). Signer changed: the Play-delivered
        // base APK is signed by the Google Play app signing key (SHA-256 e391b849...dc28, CN=Android, O=Google
        // Inc.) and its v3 block also carries the old MyFitnessPal LLC cert (rotation lineage), so both are
        // listed. Smoke test passes, no anchor changes. APK from Play. apksigner lineage confirms Signer #1 e2f39185 then #2 e391b849.
        // Smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.
        // 2026-12-03: updated to 26.47.0 (versionCode 51732, same signer cert). 26.47.0 removed the Datadog
        // SDK entirely (no com/datadog classes, no datadog strings), so the Disable Datadog telemetry patch
        // was dropped. Enable Premium+ anchors (Entitlement/Tier companion parsers) are unchanged and
        // OK-unique on the real matcher. Runtime not run.
        // 2026-12-03: new Disable telemetry on 26.47.0. Firebase Analytics/ad ID, Sessions, Performance and the
        // Crashlytics arbiter (library key strings; the arbiter getter is the ()Z call after the registrar
        // lambda's monitor-enter, its log line is stripped), Amplitude (Amplitude.process, "Logged event with
        // type: "), the Facebook SDK event funnel ("KillSwitch is enabled..." string) and every concrete
        // AppsFlyerLib start, logEvent, setCustomerIdAndLogSession, logSession, logAdRevenue and
        // updateServerUninstallToken override (9 methods, found by superclass; deep link calls untouched, so
        // OneLink deep-link resolution after the patch is UNTESTED at runtime). Left alone: Braze (renamed, no stable API anchor; its custom events are in-app message
        // triggers and its pipeline carries campaign delivery, so analytics is not cleanly separable) and
        // Firebase Remote Config / Installations / Messaging, Split feature flags. Ads (not patched): Google
        // Mobile Ads with Fyber, Vungle, Amazon APS and IMA mediation, no UMP.
        // Verified 2026-12-03 on 26.47.0: fresh smoke test, CLI without -f accepted, 19-method whole-APK diff
        // (2 entitlement parsers + 8 Disable telemetry methods outside AppsFlyer + 9 AppsFlyer) equals the expected set. Runtime NOT_RUN.
        // 2026-12-03: new Disable ads on 26.47.0. R8 renamed most of the Google Mobile Ads classes, so the
        // shared GMA load hooks do not fit; instead the app's own ad gate is forced. Every ad decision asks the
        // local entitlement check `hasFeature(Feature.AdFree)` (shape: returns Boolean, takes the queryenvoy
        // Feature enum, compares the lookup with Entitlement.Entitled via if-ne; the sibling check compares with
        // Hidden). It is moved into a static helper that answers true for Feature.AdFree and runs the stock lookup
        // for every other feature (the check method has no free register for an inline test). Second, the Flow
        // collector that maps the server feature map to the ad-free Boolean (anchor: emit() reading
        // Feature.AdFree then Entitlement.Entitled, unique) emits true on its not-entitled branch; that state
        // feeds the MfpActivity banner gate, the ad view models and the food editor banner. Works without
        // Enable Premium+: only the ad gate (and its upsell entry points) reads as ad-free, no other feature
        // check or server state changes. Both fingerprints OK-unique on the real matcher. Left alone:
        // MobileAds.initialize (classic GMA loads without it), the AdView load calls (they sit behind the gate;
        // not run on a device), Entitlement.Hidden visibility. Known residual: the ad-free flow is a stateIn
        // with an initial false, so a cold start may attempt one ad before the feature map first arrives.
        // Verified 2026-12-03: fresh smoke test (all three patches together), CLI without -f (alone and combined),
        // whole-APK method diff alone = 3 entries (the check, the new helper, the collector's emit). Runtime NOT_RUN.
        // 2026-12-11: updated to 26.49.0 (51812, Play arm64-v8a, same signer). MyFitnessPalSmokeTest 1/0;
        // CLI 3/3 (output 15F7C882698F6F803FD6C47526F75223DB9A9046E15234A165137617CB1A094D); independent
        // verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.
        // 2026-12-17: updated to version 26.50.0 (Play arm64 build, versionCode 51889, same signer).
        // MyFitnessPalSmokeTest PASS; CLI 2.7.0 without -f; full comparison: 21 changed methods + 1 helper, the same
        // set as 26.49.0. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 51889))
    )

    // Verified 2026-09-18 against club.boxbox.android 5.4.9 (versionCode 251, the current
    // APKMirror build) from APKMirror. The telemetry and interstitial patches used to call
    // returnEarly() on the first fingerprint match only - on 5.4.9 that hit an abstract
    // AppsFlyer declaration (patcher NPE) and the overridden showAd overload, leaving the
    // terminal showAd(String, String, Activity) alive. Both now patch every concrete match
    // by class scan; bytecode-verified in BoxBoxSmokeTest.
    // Verified 2026-10-07 against 5.4.16 (versionCode 260, APKPure XAPK merged, arm64 only).
    // A decompile check found two silent no-ops, present since 5.4.9: Enable Premium's
    // "block launchBillingFlow" step matched nothing (no method returns BillingResult in
    // either build) and was removed - EntitlementInfo.isActive() alone is the gate; and
    // FirebaseAnalytics has no logEvent left (R8 inlines it into the app's call sites), so
    // Disable telemetry now neuters the measurement service's
    // logEvent(String, String, Bundle, Z, Z, J) on both AppMeasurementDynamiteService and the
    // R8-renamed Binder proxy (mandatory anchor on the service). The ads patch, the AppsFlyer
    // and Crashlytics branches apply unchanged; BoxBoxSmokeTest passes on 5.4.9 and 5.4.16.
    // Runtime check 2026-10-08 (emulator, 5.4.16): app runs without crashes, but "Get Pro"
    // upsells still show and RevenueCat logs "Entitlement missing; keeping existing plan" -
    // Enable Premium is NOT confirmed working at runtime (bytecode change only).
    // Re-anchored 2026-10-13 for 5.4.17 (versionCode 261, merged universal), which replaced
    // AppLovin with Google Mobile Ads. Disable ads now forces AppConfigModel.isAdsEnabled to
    // false in its constructor (class found by its data-class toString "AppConfigModel(" +
    // ", isAdsEnabled="; Boolean from 5.4.16, primitive boolean in 5.4.9) - every placement
    // checks "plan == Free && isAdsEnabled" - plus optional GMA hooks (MobileAds init, the
    // static full-screen load with "AdRequest cannot be null.", BaseAdView.loadAd with "#008")
    // and the optional AppLovin MaxInterstitialAd no-op. Enable Premium never worked for
    // never-subscribed accounts: the app reads entitlements["Pro_Android"], which is null (not
    // inactive) for them, so forcing EntitlementInfo.isActive() left the plan on Free. It now
    // forces the plan enum (enum <clinit> "Free"/"Pro") to Pro where PlanDataStore (<clinit>
    // "plans_data_store"/"plan_type") decodes the cached ordinal via entries.get(I) (all three
    // versions), and in 5.4.17's static plan-returning store methods (live RevenueCat check and
    // cache read). BoxBoxSmokeTest passes on 5.4.9 (APKMirror bundle, re-downloaded),
    // 5.4.16 and 5.4.17; CLI-patched and decompile-checked on 5.4.16 and 5.4.17. Emulator
    // (5.4.17, logged out): the "AD" promo card and the Standings ad slot are gone with no
    // gap and AdMob never initializes; "Get Pro" and the paywall are gone, a Pro-locked widget
    // shows "Add" instead of "Unlock" and the app logs plan Pro; no crashes. The "PRO" labels
    // in the widget list stay. Signed-in features were not tried; server-side
    // UserProfiles.isPro is untouched.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-19: older targets 5.4.9, 5.4.16 dropped (latest version only, owner); BoxBoxSmokeTest
    // runs against 5.4.17.
    // 2026-10-25: updated to version 5.4.18 (versionCode 262; APKPure XAPK merged, arm64-v8a, same
    // signer); BoxBoxSmokeTest passes on patcher 2.0.0 after one fix. R8 moved the inlined
    // MobileAds.initialize out of MobileAds (which now only has setPlugin and stop) into the app's
    // consent-gated ad init helper, a static-only class whose "can request ads" flow starts false,
    // so Disable ads step 3 now also returns early from every static void carrying the SDK's
    // "Initializing on calling thread" log (InlinedMobileAdsInitFingerprint) to keep GMA
    // uninitialised as on 5.4.17; the helper's privacy-options flow then also stays false.
    // FullScreenAdLoadFingerprint now anchors on the SDK's "Context cannot be null." and "#008" main
    // thread checks: R8 dropped "AdRequest cannot be null." from the RewardedAd, RewardedInterstitialAd
    // and AppOpenAd loads (reached only from GMA's ad inspector test handler), so all four
    // full-screen loads return early, mandatory when GMA is bundled. The other anchors are
    // unchanged. Emulator vs stock (5.4.18, before the full-screen load re-anchor): starts, no
    // ads, Pro unlocked, the "Ad privacy choices" row is gone (expected: the privacy-options flow
    // stays false); ad loads after consent not tried. The rewarded, rewarded-interstitial and
    // app-open load hooks are verified in bytecode only (CLI, 19 methods changed).
    val COMPATIBILITY_BOXBOX = Compatibility(
        name = "BoxBox",
        packageName = "club.boxbox.android",
        apkFileType = ApkFileType.APKM, // bundle-only on APKMirror and APKPure (checked 2026-10-07)
        appIconColor = 0xFF0000,
        signatures = setOf("ea97f13707620039a2c9d8ab8f3122304e1dedb58ea87b131845e0b14b8d7518"), // Google Play app signing key
        targets = listOf(
            // 2026-11-16: updated to version 5.4.19 (versionCode 263, same signer); smoke test + CLI verified.
            // 2026-12-07: updated to 5.4.21 (265, Play arm64-v8a, same signer). BoxBoxSmokeTest passed;
            // CLI without -f applied Disable ads, Disable telemetry and Enable Premium; runtime NOT_RUN.
            AppTarget(version = "5.4.21", versionCode = 265)
        )
    )

    // Verified 2026-08-19 against 365scores.apkm v14.8.8 (universal, Android 7.0+).
    // App uses Google Mobile Ads (AdMob) loaded via the Blaze GAM SDK wrapper.
    // MobileAds.initialize(Landroid/content/Context;)V and the (Context, Listener)
    // overload are both present unobfuscated in com.google.android.gms.ads.MobileAds.
    // Ad SDKs observed: Google Mobile Ads, Unity, InMobi, Vungle, Mintegral,
    // ByteDance Pangle, Meta Audience Network (all GAM-mediated).
    // Re-verified 2026-09-17 on 14.9.4 with morphe-cli -f: Disable ads still applies.
    // Re-verified 2026-09-28 on 14.9.5 (versionCode 1495, APKPure): both initialize
    // overloads are empty in the decompiled output.
    // Verified 2026-10-07 against 14.9.6 (versionCode 1496, APKPure XAPK merged): Disable
    // ads applies unchanged; Scores365SmokeTest passes.
    // 2026-10-12, 14.9.6 (still the latest on APKMirror and APKPure): Disable ads also forces
    // every concrete showAdsForContext()/isBannerNeedToBeShown() app ad gate to false. Added
    // "Enable Premium" (EntitlementState constructor forces adsFree/tipster/plus/
    // delayedNotifications/notificationSounds true and its feature getters return true, since
    // the startup cache is read with Gson and skips the constructor; entitlements come from the
    // 365 purchase gateway and are only mapped locally; the Remove ads screen reads its grace
    // start key "iabc_fnrts" under another name, because the forced state starts a grace period
    // that would make it show the purchase screen), "Disable update prompts" (BaseActivity and
    // BaseActionBarActivity onCreate no longer find the ForceUpdateDialog/NewVersionPopup
    // extras) and "GmsCore support" (shared builder, off by default; social login uses
    // play-services-auth GoogleSignIn, push uses FCM; signing cert SHA-1 47f994bd...f1a1 read
    // from the APKMirror bundle's v2/v3 block; launch activity com.scores365.ui.Splash; pulls in
    // "Spoof signature", which routes every getPackageInfo call through the signature extension
    // so Firebase's X-Android-Cert carries the original certificate and its API key stops
    // answering 403 API_KEY_ANDROID_APP_BLOCKED). Ideas
    // from github.com/0xtalos/365score-patches; its FirebaseAnalytics.logEvent hook has no
    // target in 14.9.6 (R8 removed the method), so no telemetry patch here. 14.9.4 and 14.9.5
    // were dropped from the targets: the new patches were only verified on 14.9.6. The GmsCore
    // "Clone" option renames the package, which Spoof signature does not follow (it spoofs
    // com.scores365 only), so keep Clone off when notifications matter.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-17: updated to version 14.9.7 (versionCode 1497, APKMirror bundle arm64-v8a +
    // armeabi-v7a 480-640dpi, merged; signer CN=Roe Aharoni, O=365 Scores, SHA-1 47f994bd...f1a1,
    // the same key, with a Play source stamp). Every anchor is unchanged and unique; only R8 names
    // moved (the GMS common holder is now common/a; the ServiceCheck (int, Context) shape still
    // matches). 14.9.6 dropped (latest verified version only). CLI decompile-checked (every hook,
    // nothing dropped). Emulator 2026-10-17 (morphe-play with MicroG RE, stock control on the same
    // test key): no crash in 2 cold starts; the InMobi banners, in-list ad rows and sponsored
    // match creative are gone with no gap; the stock re-signed build gets Firebase Installations
    // 403 API_KEY_ANDROID_APP_BLOCKED (push broken) while the patched one initialises Firebase
    // without it; following a match works. The battery-optimisation dialog leaks from the
    // finishing Splash (known GmsCore-check gap; no crash).
    // Rule 12, 2026-10-19 (CLI, no -f, default set plus GmsCore support, all Applied; aapt2 dump
    // resources stock vs patched, PUBLIC flags ignored): no string, plural or array value changes
    // and no entry is lost. Only the case-twin ids subTitle/subtitle, tvSubTitle/tvSubtitle and
    // tvToolTipText/tvTooltipText come back as id_0x... names (same IDs).
    // 2026-12-17 (issue #264, no AppTarget change, static only on 15.0.4, runtime NOT_RUN): Patch settings also opens
    // on a long press of the dashboard top bar's profile picture (iv_top_profile_avatar) or the logo beside it
    // (iv_app_logo, for when the picture is hidden); taps stay stock. Anchor: the kept
    // DashboardTopBarBrandView.onAttachedToWindow()V, right after its single super call (p0, the brand view).
    // Scores365SmokeTest checks the call, p0 and the stock flag read that follows.
    val COMPATIBILITY_365SCORES = Compatibility(
        name = "365Scores",
        packageName = "com.scores365",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107,
        signatures = setOf("08ab809258f8d7c0ac7451033d6b12c8ca70053ab4f37942fc988cb6571b963b"), // CN=Roe Aharoni, O=365 Scores
        // 2026-10-28: updated to 14.9.8 (versionCode 1498, APKPure arm64-v8a, same signer). 14.9.8
        // replaced the classic Google Mobile Ads SDK with the next-gen Ads SDK, which is compiled
        // into the app and R8-renamed to ads_mobile_sdk.*: there is no MobileAds.initialize and no
        // BaseAdView/AdLoader/InterstitialAd/RewardedAd/AppOpenAd left, so the old GMA hooks cannot
        // anchor. Disable ads now works at the app layer: EntitlementRepository's "ads removed" gate
        // (the ()Z logging "isUserAdsRemoved=", uej.e in 14.9.8) and its sibling that reads
        // forceShowAds + IsUserRemovedAdsPackageBuying (uej.a) both answer true, and every
        // per-activity showAdsForContext/isBannerNeedToBeShown gate still answers false. Every
        // banner, interstitial, in-feed/MPU, AllScores and betting-promo path checks those gates,
        // so the app now behaves as ad-free and the betting promos (BPMB) are blocked too. The
        // per-activity presence check uses GameCenterBaseActivity (BaseActionBarActivity was renamed
        // u41). Disable update prompts anchors on the onCreate(Bundle) shape (both extras) instead
        // of the two class names.
        // 2026-11-03: updated to 14.9.9 (versionCode 1499, Play arm64 build via gplaydl, same
        // signer). All five patches apply unchanged (the ads-removed gate is oij.e in 14.9.9):
        // Scores365SmokeTest passes and the smoke test applies all five; a CLI run without -f applied the three default ones. 2026-11-03 emulator on 14.9.9 (patched build of the release batch, stock control): two cold starts, no crash.
        // 2026-11-03: updated to 15.0.0 (versionCode 1500, Play arm64 build via gplaydl, same
        // signer 08ab8092...963b). All five patches apply unchanged (the ads-removed gate is wij.e,
        // the two update readers are x41/y41.onCreate): Scores365SmokeTest passes and a CLI run
        // without -f with all five enabled applied them; the gates, readers, EntitlementState and Splash hook
        // decompile as patched. Rule 12 (aapt2, with GmsCore support): no value changes, only the
        // same three case-twin id pairs come back as id_0x... names. 2026-11-03 emulator: two patched cold starts, no crash.
        // 2026-11-08: added "Spoiler-free mode" (phase 1: notification handler prologue, match and
        // competition page toggles, list row formatter + binder, ScoreBoxView header; extensions/scores365
        // store with one switch per surface). Smoke test only; not run on a device.
        // 2026-11-09: the app now has Patch settings: a "Patch settings" row ends the Settings page's
        // list (built like the dev-only "Change Server" row, id 0x5EE7; the row click handler asks
        // SettingsEntry first), and Spoiler-free mode's master and five surfaces are Patch settings
        // switches (the marks still live in the extension's own store). Smoke test and a CLI run without
        // -f applied it and the patched list builder, click hook and registry were inspected; not run on a
        // device. Rule 12 (aapt2): only the case-twin id pairs (subTitle/subtitle, tvSubTitle/tvSubtitle,
        // tvToolTipText/tvTooltipText) come back as id_0x... names.
        // 2026-11-09: added "Hide competitions" and "Hide countries" (Patch settings lists; GamesObj.getGames()
        // and getCompetitions() return a filtered copy via extensions/scores365 ListFilters). Smoke test and a CLI
        // run without -f applied them and the patched getters were inspected; not run on a device.
        // 2026-11-09: added "AMOLED black" (opt-in resource patch: five dark_theme_* colors in values/colors.xml,
        // each checked against its stock value; the dark background was already #000000). A CLI run without
        // -f changed exactly those five values in the resource table (aapt2 diff); not run on a device.
        // 2026-11-12: updated to 15.0.1 (versionCode 1501, Play arm64 merged, same signer). Probe: all nine
        // fingerprints OK-unique, all patches apply unchanged; smoke + CLI without -f; not run on a device.
        // 2026-11-22: updated to 15.0.2 (versionCode 1502, Play, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 277-method whole-APK diff (mapped to the intended and rebuilt methods) done; not run on a device.
        // 2026-11-27: updated to 15.0.3 (versionCode 1503, Play, same signer). Scores365 + clone smoke tests and CLI without -f done; not run on a device.
        // 2026-12-10: updated to 15.0.4 (versionCode 1504, Play, same signer). 2026-12-11: re-anchored
    // the settings builder/click; the premium grace-key rename was removed; smoke 1/0 both; CLI
    // without -f applied all 10 (output
    // 650554549AF1F79F996F53EA98FB6AE64651C8F772DD8F9B056B84134041458B); independent apply
    // byte-identical. Runtime NOT_RUN.
        // 2026-12-20 (15.0.4, no target change): new Disable nags (the static popup gate called by the decision method
        // with MIN_DAYS_RATE_US_MSG / WIZARD_POPUP_ACTIVATION / EncourageMe answers false for RateUs, TournamentPromotion
        // and EncourageOnboarding; the my_scores_sorting_switch_popup_shown read is forced true; the Play in-app update
        // branch stays) and Hide main tabs (Patch settings switches for News, Following, Picks, Betting and Promotion:
        // the getMenuItems builder's returns are filtered, a hidden selected or deep-linked tab takes the stock Scores
        // path). MainTabsTest passes. Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a
        // stock-vs-patched comparison pass. Emulator: all five switches leave only Scores (after rotation, theme and recreation
        // too), no crash; the rate-us, promotion and wizard pop-ups were not triggered (session-gated).
        targets = listOf(
            AppTarget(version = "15.0.4", versionCode = 1504)
        )
    )

    // Verified 2026-08-20 against livescore.apk v9.9.1 (universal, Android 7.0+).
    // AdsRemovalSettings.areAdsDisabled()Z is the single ad gate checked by
    // BannerManagerImpl, InterstitialAdsUseCase, MpuAdsConfig, HeroPlacementUseCase,
    // CoverageSponsorshipSettings and AnnouncementBannerUseCase. Class and method
    // are un-obfuscated in com.livescore.ads.config.
    // Re-verified 2026-09-17 on 10.1 with morphe-cli -f: Disable ads still applies.
    // Verified 2026-10-07 against 10.2.1 (versionCode 2188, APKPure): Disable ads applies
    // unchanged; LivescoreSmokeTest passes.
    // 2026-10-14: updated to 10.3.1 (versionCode 2226, single APK, signer CN=Sebastian/O=Cloeme
    // as on 10.3); anchors unchanged: AdsRemovalSettings.areAdsDisabled()Z keeps its name, body and
    // the same six callers. Only the latest verified version is supported.
    // Emulator 2026-10-14 (10.3.1): no banner, interstitial or gap (stock shows a test banner and an
    // interstitial); no crash. The bookmaker "Match odds" sponsor card (AD tag) is an app widget and stays.
    // 2026-10-17: updated to version 10.3.2 (versionCode 2230, APKMirror universal APK, same signer
    // CN=Sebastian/O=Cloeme, cert SHA-256 82bf3a1c...2ebb). The manifest, SDKs and betting code are
    // unchanged; AdsRemovalSettings.areAdsDisabled()Z is still unique with the same six callers.
    // 10.3.1 dropped (latest verified version only). Smoke-tested and decompile-checked 2026-10-17
    // (CLI, no -f: only areAdsDisabled changes, to return true). Emulator 2026-10-17 (stock control):
    // stock shows a Disney+ test banner, a bet365 test banner and an interstitial; patched shows
    // none and no gap; the bet365 "Match odds" widget stays; no crash in 2 cold starts.
    // 2026-11-07: updated to 10.4.1 (Play build via gplaydl, versionCode 2260, same signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start, onboarding and the
    // favourites screen respond, no crash log.
    // 2026-11-14 (10.4.1): added "Hide betting content" (off by default), "Disable telemetry" and a Disable ads
    // backstop; smoke + CLI without -f, runtime NOT_RUN (owner declined emulator run 2026-11-14). Anchors:
    // - Betting: UserSelfRestrictedHelperImpl (unobfuscated; pinned by class, name and descriptor, because a
    //   name-only match also hits the interface and UserSelfRestrictedHelperEmpty). The per-feature gate
    //   isUserBettingSelfRestrictionPassed(String) answers false for every key except the exempt non-betting
    //   ones (lsm_vote_widget, global_navigation, global_shocks, event_shocks, live_section_shocks,
    //   shocks_notifications, ls6); isAdultAndNotSelfRestricted() reads false (side effect: surveys hide too)
    //   and getBettingAdsHidden() reads true (no gambling ad targeting), so the app's own "betting ads" setting
    //   stays on even if switched off. OddsStateController, the odds toggles and getEnabledOverride are
    //   untouched. Known gaps: the ls6 key also covers the bet-builder game (its welcome-offer card stays), and
    //   global_navigation lets any betting tab in the nav bar through.
    // - Telemetry: UniversalAnalyticsImpl funnel (track, fireScreenViewEvent-*, updateIdentify-*, trackDeeplink,
    //   trackMSClarityEvent, trackScreen) returns early; FirebaseAnalyticsImpl.enable(Z), SegmentAnalytics.enable(ZZ),
    //   AmplitudeAnalytics.enableAnalytics(ZZ) and PermutiveAnalytics.enable(Z) get false arguments (enableAnalytics
    //   is left alone, it hands the Segment anonymous id to push); Firebase manifest switches via
    //   forceFirebaseManifestSwitches (analytics, Crashlytics, Sessions, Performance); AppsFlyerLib subclass
    //   start/logEvent/logSession/sendAdRevenue/sendAdImpression; com.microsoft.clarity.Clarity statics. FCM, Firebase
    //   Installations, XtremePush and AppsFlyer's updateServerUninstallToken stay.
    // - Ads: GMA_LOAD_HOOKS backstop (MobileAds.initialize untouched, no MAX in this APK) and every concrete
    //   BlazeIMA.enableAds / BlazeGAM.enableCustomNativeAds overload. Possible further step: BannerManagerImpl
    //   init/warmUp (left alone).
    val COMPATIBILITY_LIVESCORE = Compatibility(
        name = "Livescore",
        packageName = "com.livescore",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC8102E,
        signatures = setOf("82bf3a1c6498d93a22c4fe6ab8f272d5a8495093a8e04a66b0b1c92cdcd12ebb"), // CN=Sebastian, O=Cloeme
        // 2026-11-22: updated to version 10.5.1 (versionCode 2280, same signer; APK from APKPure, signer matches,
        // Play still served 10.4.1). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed. Runtime not run.
        // 2026-12-10: updated to 10.6 (versionCode 2304, Play, same signer); smoke test passed; CLI 2.1.1
        // without -f applied all 3 patches (output 561806DA99B98CC99166EA2EDC548AB54EC6B9F34E80701CF897D95150CAB060);
        // independent apply byte-identical, only the intended 55 methods changed. Runtime NOT_RUN.
        // 2026-12-20 (10.6, no target change): new Disable nags (FeedbackPopupUseCase, LoginPromptPopupUseCase and
        // EducateUserPopupUseCase handlePopup, WhatsNewDialogExtKt.showWhatsNewMEVDialog and the sportsbook
        // SystemReviewFlowProvider.requestSystemReview return at once; tooltips, Language, Settings What's new, sync-app
        // and ecosystem dialogs stay) and Disable update prompts (ConfigSessionUseCase.isAppUpdateRequired: the
        // isTimeToShowUpdateDialog result is forced false, forced updates stay). Smoke test, real matcher (new fingerprints
        // OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: launches without a crash; the
        // gated prompt itself was not reached.
        targets = listOf(AppTarget(version = "10.6", versionCode = 2304))
    )

    // Verified 2026-08-20 against FishBuddy v11.0.84 (Android 7.0+, split bundle).
    // Premium gate is User.hasPremium()Z (no.fishbuddy.app.data.models.User),
    // reads the server-populated `roles` HashMap for the "premium" entitlement.
    // Subscription managed via RevenueCat (no ad SDKs). Class + method names
    // un-obfuscated.
    // Re-verified 2026-09-17 on 11.0.101 with morphe-cli -f: Enable Premium still applies.
    // Verified 2026-10-07 against 11.0.125 (versionCode 110125, APKPure): Enable Premium
    // applies unchanged; FishBuddySmokeTest passes.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM.
    // 2026-10-19: older target 11.0.101 dropped (latest version only, owner); FishBuddySmokeTest
    // runs against 11.0.125.
    // 2026-10-25: updated to version 11.0.137 (versionCode 110137; APKPure XAPK merged, same
    // signer); FishBuddySmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-11-25: updated to version 11.0.153 (versionCode 110153; Google Play via gplaydl, arm64-v8a,
    // same signer). User.hasPremium() bytecode is identical to 11.0.137 (roles HashMap "premium" read).
    // The app ships as a split bundle (APKM), not a universal APK.
    // 2026-11-28: updated to 11.0.156 (110156), Play, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.
    // 2026-12-03: updated to 11.0.158 (110158), Play, same signer; User.hasPremium()Z identical to 11.0.156 (dexindex similarity 1.0,
    // class and method names are not obfuscated). OK-unique on the real matcher; smoke test and CLI without -f verified (one changed method); runtime not run. The only com.google.android.gms.ads code
    // is the advertising-ID client the Firebase SDKs use; no ad-serving SDK (no MobileAds, no ca-app-pub id) was found.
    // 2026-12-03: Disable telemetry added (anchors on 11.0.158): LogRocket session replay (com.logrocket.core, kept package; the init is the
    // one static void calling LogRocketCore.<init>, which FishBuddyApplication.attachBaseContext reaches through the SDK start helper only
    // when the user has not opted out, so a skipped init is a state the app handles); Firebase Analytics/ad ID, Crashlytics and Sessions
    // through the shared manifest-switch helper (Performance is not bundled; Messaging, Installations, Remote Config, Auth, Firestore
    // and App Check untouched); Mapbox Maps' Java telemetry (MapTelemetryImpl senders; the native Mapbox layer is not covered).
    // Left alone: Adjust (com.adjust.sdk is bundled but Adjust.initSdk and every AdjustConfig constructor have no callers in the app, so it
    // never starts; the app only calls enable/endFirstSessionDelay/getAdid after consent, which stay queued without init) and RevenueCat
    // (entitlement and billing, Enable Premium relies on User.hasPremium). Runtime not run.
    // Disable telemetry also stops LogRocket's startup provider (com.logrocket.core.ApplicationInitProvider.onCreate()Z returns true
    // at once: no uncaught-exception wrapper, no upload of leftover crash files; nothing depends on it while the core never initialises).
    // Verified 2026-12-03 on 11.0.158: fresh smoke test, CLI without -f accepted, whole-APK diff equals the expected set (13 methods
    // plus the provider onCreate); the native Mapbox layer is not covered. Runtime NOT_RUN.
    val COMPATIBILITY_FISHBUDDY = Compatibility(
        name = "FishBuddy",
        packageName = "no.fishbuddy_playground.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0288D1,
        signatures = setOf("dad0c2bd5066aeaf984967fd562e98ec7b4cced799ec9aab2a256d930eff389a"), // Google Play app signing key
        targets = listOf(
            AppTarget(version = "11.0.158", versionCode = 110158)
        )
    )

    // Verified 2026-08-19 against brave.apkm v1.93.136, re-anchored 2026-09-18 against
    // v1.95.104 (versionCode 429510404, the current APKMirror build). All Brave Origin
    // anchor strings and non-obfuscated classes (BraveOriginPreferences,
    // BraveOriginSettingsLauncherHelper, profiles/Profile) are present. Obfuscated class
    // names rotate between versions, but every fingerprint is string/shape-based so it
    // resolves at patch time. 1.95.104 swapped the parameter order of the package/product
    // pref writer from (Profile, String) to (String, Profile), which broke the fingerprint
    // pinning v1.93.136; the patch matches the new order and is bytecode-verified in
    // BraveSmokeTest.
    // 2026-11-07: updated to 1.99.55 (versionCode 429905504, GitHub "Latest" release
    // Bravearm64Universal.apk, same signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start, new tab page,
    // Settings and its search (Brave Origin listed), no crash log - the first run of the real arm64
    // build (the emulator only runs the x86_64 one).
    val COMPATIBILITY_BRAVE = Compatibility(
        name = "Brave Browser",
        packageName = "com.brave.browser",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        signatures = setOf("9c2db70513515fdbfbbc585b3edf3d7123d4dc67c94ffd306361c1d79bbf18ac"), // CN=Chris Lacy, O=Digital Ashes
        targets = listOf(
            // History (1.95.104 and 1.96.61 were targets until 2026-10-19, see the last note):
            // Verified 2026-10-07 against com.brave.browser 1.96.61 (versionCode 429606104,
            // APKMirror bundle merged with APKEditor). Two Origin log messages were reworded
            // ("getIsSubscriptionActive prefs are unavailable", "requestCredentialSummary
            // profile is null or destroyed"), which broke the full-string anchors; both now
            // match by prefix. All other anchors (pref keys, policy strings, Origin
            // preferences shape) were unchanged. BraveSmokeTest passes on 1.95.104 and 1.96.61.
            // Also 2026-10-07: the Origin "Privacy preserving analytics" and "Statistics
            // reporting" switches only wrote a SharedPreferences key nothing read (P3A and the
            // usage ping are native). The listener now also writes brave.p3a.enabled /
            // brave.stats.reporting_enabled through LocalStatePrefs + PrefService (real class
            // names, shape-matched methods). CLI-applied and decompile-checked on 1.95.104 and
            // 1.96.61; runtime-checked on 1.96.61 (switch flips the native pref).
            // Also 2026-10-19 (issue list; smoke test + jadx/dexdump review of all three stock
            // builds, not runtime-tested): the Origin "Web discovery project" switch only wrote
            // a SharedPreferences key nothing read too (no Java gatekeeper). Its native pref is
            // profile-scoped ("brave.web_discovery_enabled" - the same pref the Search engines
            // screen's "send_web_discovery" switch writes, through owl.a(ChromeBaseSettingsFragment.H0)
            // in 1.97.56, sdl.a / ffl.a in 1.95.104 / 1.96.61), so the listener's branch now writes
            // it through the fragment's Profile field and that (BrowserContextHandle)PrefService
            // helper, resolved from the Search engines writer by its two strings and the call
            // shape; the Profile field is resolved by its type on the Origin preferences class.
            // Verified 2026-10-07 against 1.97.56 (versionCode 429705604, GitHub release
            // Bravearm64Universal.apk): all patches apply unchanged; BraveSmokeTest passes.
            // Rule 12 (2026-10-19 audit): the Brave Origin resource patch (XML defaults) re-encodes
            // the resource table, which strips the literal surrounding quotes of the Arabic
            // (values-ar) 0_resource_name_obfuscated value "%1$s" و"%2$s" (it comes back as
            // %1$s" و"%2$s). Cosmetic: a quote mark in one Arabic string.
            // 2026-10-19: older targets 1.95.104, 1.96.61 dropped (latest version only, owner);
            // BraveSmokeTest runs against 1.97.56. No versionCode: Brave's arm64 and x86_64
            // builds of one version carry different versionCodes.
            // 2026-10-23: target moved 1.97.56 -> 1.98.60 (versionCode 429806004, GitHub release
            // Bravearm64Universal.apk). The Origin restart snackbar the policy-write callback
            // calls is now (II)V (title and message string ids, p5()V before): the listener
            // rewrite reads both ids from the `const` loads before that one call site (anchor:
            // "Failed to set policy value for " plus the single BraveOriginPreferences void call)
            // and loads them into two free locals found by a liveness check. All policy keys,
            // pref keys and the other Origin anchors are unchanged. The new 1.98 activation flow
            // (the "Ready to activate" snackbar and the Skus activation limit) is untested; on a
            // fresh install it is not reached, because step 6 forces the token check that sets
            // the O0 lock flag false. BraveSmokeTest passes on 1.98.60; CLI-applied without -f
            // and decompile-checked on the arm64 build (25 methods + 1 helper, all 9 Origin
            // defaults true, no string value changed). Emulator (x86_64 BraveMonox64 1.98.60,
            // stock control): Origin opens without the paywall, all switches ON, toggling shows
            // the "Changing Brave features" restart snackbar, brave_origin_off_* prefs are written,
            // the activation flow does not appear, no crash.
            // 2026-10-29: 1.98.62 (versionCode 429806204, GitHub Bravearm64Universal.apk). The
            // update-scout row said 1.100.36, but that tag is a Nightly build
            // (com.brave.browser_nightly); the stable "Latest" release is 1.98.62, so that is the
            // target. Brave Origin applies unchanged.
            // 2026-11-03: updated to 1.98.63 (versionCode 429806304, GitHub "Latest" release
            // Bravearm64Universal.apk, same signer); Brave Origin applies unchanged; smoke + CLI
            // without -f.
            // 2026-11-03 (#121): "DNS filter" (opt-in; options dohUrl, default CleanBrowsing
            // Family, and dohMode strict|fallback). Chromium's PolicyProvider.notifySettingsAvailable
            // (Bundle) (R8-merged, 1.98.63: bbf.a; found by the "#notifySettingsAvailable()" log
            // prefix + (Bundle)V shape) puts the enterprise policies DnsOverHttpsMode
            // ("secure", or "automatic" for fallback) and DnsOverHttpsTemplates (the URL) into
            // every non-null policy bundle before Chromium reads it, so the Secure DNS screen is
            // managed and locked and Brave says it is managed by an organisation. The app
            // restriction getters are untouched (no managed first run). Strict means nothing
            // resolves while the resolver is unreachable. Verified on 1.98.63 by BraveSmokeTest
            // (default and fallback options); not runtime-tested.
            // 2026-11-12: updated to 1.99.56 (versionCode 429905604, Google Play arm64 merged, same signer). Probe:
            // every Origin, DNS filter, Disable ads and Disable telemetry fingerprint OK-unique, all patches apply
            // unchanged; smoke + CLI without -f; not run on a device.
            // 2026-11-16: updated to 1.99.57 (versionCode 429905704, same signer); smoke test + CLI verified.
            // 2026-11-22: updated to 1.100.58 (versionCode 430005804, APKMirror arm64-v8a bundle merged, same signer); BraveSmokeTest passes.
            // 2026-11-27: updated to 1.100.59 (versionCode 430005904, same signer, Play split merge base + chrome + on_demand + config.en).
            // Brave/BravePortA/BravePortB/Userscripts smoke tests and the CLI without -f verified; not run on a device.
            // 2026-12-07: updated to 1.100.62 (Play arm64 split merge, same signer). BraveSmokeTest,
            // the five focused Brave smoke tests and the CLI without -f verified; runtime NOT_RUN.
            // 2026-12-13: updated to 1.101.63 (versionCode 430106304, GitHub release Bravearm64Universal.apk, sha256
            // 6732b972, same signer). The NTP and promo code now read prefs through SharedPreferencesManager
            // readInt/readBoolean instead of SharedPreferences getInt/getBoolean, which broke "Hide promotional
            // prompts" and "Bookmark speed dial"; both now hook the new reads. The page menu copies its model into
            // the factory range (move-object/from16), which the Userscripts row clone now mirrors. Verified: all six
            // Brave smoke tests, FingerprintProbe, CLI without -f for all 18 Brave patches with a full stock-vs-
            // patched comparison. Runtime on morphe-test with the x86_64 build of the same version (stock control):
            // no VPN callout in Settings, no rate dialog with qa_force_rate_dialog set, speed dial kept with Show
            // top sites off. Userscripts runtime NOT_RUN: the x86_64 build lays out its Exit row differently, so
            // the clone refuses it there (the arm64 build is verified at bytecode level).
            // 2026-12-17 (#263): the Origin switch binder skipped Brave's native read, so a switch turned off
            // showed on again (XML default) when the page reopened while the feature stayed off. The binder now
            // sets the switch from the listener's brave_origin_off_<policy> key before returning; setChecked is
            // TwoStatePreference's (Z)V found by shape above ChromeSwitchPreference (reads, then stores its
            // argument into, the same own boolean field). All eight Brave smoke tests and the CLI without -f
            // (Origin + News, and all 21 Brave patches) pass on the GitHub Universal and the Play/Mono build of
            // 1.101.63. FingerprintProbe is OK-unique except the known double PlainTextShareFingerprint match; it
            // does not cover the binder or the setChecked lookup, which BraveSmokeTest asserts. Stock-vs-patched
            // comparison on the GitHub build (only the binder changes); on Mono only the binder was compared.
            // Runtime NOT_RUN.
            // 2026-12-18: updated to 1.101.66 (versionCode 430106604, GitHub release Bravearm64Universal.apk, sha256
            // 9a07414d, same signer). No code changes: all eight Brave smoke tests pass, FingerprintProbe OK-unique except
            // the known double PlainTextShareFingerprint match (both sites patched), the CLI without -f applies all 20
            // Brave patches, and the stock-vs-patched comparison changes the same 49 methods as on 1.101.63 (same
            // stock bodies after R8 renames). Runtime NOT_RUN.
            // 2026-12-19: updated to version 1.101.67 (versionCode 430106704, GitHub release Bravearm64Universal.apk,
            // same signer). No code changes: all eight Brave smoke tests pass, FingerprintProbe OK-unique except the
            // known double PlainTextShareFingerprint match (both sites patched), and the CLI without -f applied all
            // 21 Brave patches together. Runtime NOT_RUN.
            AppTarget(version = "1.101.67"),
        )
    )

    // Same app, used by the experimental Brave patches (Disable telemetry, Disable ads, Userscripts,
    // Hide promotional prompts, Stop promo notifications, Turn off Brave News, Block motion sensors, Stop background
    // sync wakeups, Preserve last active tab, Strip tracking parameters, Force copy and paste, Force picture-in-picture,
    // Force max refresh rate, Strip menu and settings bloat, AMOLED black theme, Bookmark speed dial), so Morphe Manager
    // flags them as experimental.
    // 2026-11-27 (Brave batch A): Stop promo notifications .. Preserve last active tab are new on 1.100.58, all opt-in. Anchors: the retention alarm scheduler by
    // its strings ("dormant_users_days_14", "notification_type") and shape with any-object parameters (R8 narrows Context
    // on some builds), the tips opt-in promo by "Chrome.TipsNotifications.OptInShowCount", the News check by
    // "brave.news.disabled_by_policy", the kept Chromium classes PlatformSensorProvider and
    // BackgroundSyncBackgroundTaskScheduler, and ChromeTabbedActivity ()Z by "brave_new_tab_page_opening_screen".
    // Verified: BravePortASmokeTest and the CLI without -f; NOT run on a device.
    // Original Brave patches: researched
    // 2026-10-07 against 1.96.61 (versionCode 429606104): smoke-tested, CLI-applied and
    // decompile-checked, and runtime-checked on the emulator with the x86_64 1.96.61 build
    // (no crashes; P3A/usage ping off, crash consent false, no promoCode, normal NTP). Anchors
    // are unobfuscated (JNI/manifest-kept) class names, pref keys and method shape. Not yet
    // field-tested by users.
    // 2026-11-07: updated to 1.99.55 together with the stable entry; all patches apply unchanged; smoke + CLI without -f.
    // 2026-11-12: updated to 1.99.56 together with the stable entry; all patches apply unchanged; smoke + CLI without -f.
    // 2026-11-23: "Userscripts" (opt-in, extensions/bravemonkey; fixed menu id 0x0b3a1001, title looked up by name at runtime) added on 1.100.58. Anchors, all matched by shape or
    // kept strings: SplitChromeApplication.onCreate (install); the TabWebContentsObserver primary-main-frame load
    // callback, (Page, L, GURL, Z, I)V with the (Tab, GURL)V observer dispatch and a TabImpl field read (page loaded,
    // the TabImpl register is read, not overwritten); the page menu builder ("add_to_playlist_button" +
    // "customizable_brave_menu_item_id_"), whose Exit row is cloned for the new row; the menu row factory
    // (Context, L, I, I, I, Z)PropertyModel; BraveActivity.onMenuOrKeyboardAction (TimerDialogFragment string).
    // Verified: BraveUserscriptsSmokeTest on 1.100.58 and the CLI without -f. NOT verified: runtime on a device or
    // emulator (menu row look without an icon, click, script injection, install links) - pending.
    // 2026-11-27 (Brave batch B): six opt-in patches added on 1.100.58, all anchored on kept
    // names, strings or method shape (no R8 names), extension extensions/brave. "Strip tracking parameters": the
    // (ClipData)V that calls ClipboardManager.setPrimaryClip, the static Intent builder with the kept
    // "org.chromium.chrome.browser.share_origin" extra (every return-object) and the two static (Context, String)V
    // ACTION_SEND text helpers. "Force copy and paste" and "Force picture-in-picture": built-in page scripts run through
    // the Userscripts load path (the primary-main-frame load callback by shape, one shared hook; enabled from
    // SplitChromeApplication.onCreate). "Force max refresh rate": WindowAndroid (F)V with the "Refresh rate not
    // supported" string; the modes list and Window getter are read from its code. "Strip menu and settings bloat": the page
    // menu builder (Userscripts' anchor) calls its own static (model, int[])V row remover with ids looked up by name
    // (id/brave_wallet_id ...), and BraveMainPreferencesBase's update method ("features_section") removes the bloat rows
    // with Brave's own (String)V remover before each return. "AMOLED black theme": the (Context, TypedValue)I color
    // resolver (code only: color resource names are collapsed in this build, so no resource patch and rule 12 does not
    // apply). Verified: BravePortBSmokeTest (all six together with Userscripts), extension unit tests and the CLI without
    // -f. NOT verified at runtime on a device or emulator.
    // 2026-11-30 (#201): "Bookmark speed dial" (opt-in, extensions/brave SpeedDial*) on 1.100.59: a grid of the Mobile
    // bookmarks folder below the Most Visited tiles; at the top level the non-empty Bookmarks bar and Other bookmarks
    // follow as folder tiles. Hook: BraveNewTabPageLayout.onFinishInflate, right BEFORE the Most Visited ViewStub
    // result is stored in the layout's ViewGroup field: SpeedDial.wrapTiles(layout, view) returns a vertical wrapper
    // (tiles + grid) and the field stores it, because Brave's NTP adapter moves that field's view out of the hidden
    // ntp_main_layout into its RecyclerView as an item (a grid added beside the tiles stayed hidden). The patch fails
    // unless the field is a ViewGroup/View (a narrower type would crash the NTP on the injected cast); background
    // handling changed later the same day (see below). Renamed members are written into
    // the SpeedDialHost stubs at patch time: the layout's only Profile/TabImpl fields; BookmarkModel's static
    // (Profile)BookmarkModel; BookmarkBridge's unique (BookmarkId)BookmarkItem, (BookmarkId)ArrayList, (BookmarkId)V,
    // (Runnable)V; the Mobile folder getters = the 6th/7th (Bookmarks bar = 1st, account bar 2nd as fallback, Other = 3rd) of the 7 ()BookmarkId calls in the static
    // (BookmarkModel, BookmarkId)I classifier next to the add-bookmark helper ("enhanced_bookmark_last_used_parent_folder"
    // + "Bookmarks.AddBookmarkType"), i.e. getMobileFolderId / getAccountMobileFolderId (JNI switch order matches);
    // BookmarkItem title/url/isFolder fields via the kept createBookmarkItem; the GURL spec field via the kept
    // GURL.init; LargeIconBridge by its (GURL, I, I, LargeIconCallback)Z method and (BrowserContextHandle) ctor.
    // Tab load reuses TabBridge (Tab method taking LoadUrlParams, transition AUTO_BOOKMARK). Verified on arm64
    // 1.100.59: BraveSpeedDialSmokeTest, extension unit tests, FingerprintProbe (11 new fingerprints, 1 match each),
    // CLI without -f and a full stock/patched method diff (only onFinishInflate changed outside the extension).
    // Runtime on the morphe-test emulator with the x86_64 1.100.59 build: bookmarks saved to Mobile show as tiles
    // (Mobile getter confirmed), tap loads in the same tab, long-press Open in new tab / Delete / Edit in bookmark
    // manager (opens in Mobile bookmarks) work, dark mode readable, no crash. NOT exercised at runtime: folder
    // navigation and the back row, the Bookmarks bar / Other bookmarks tiles, deleting a folder. Limitation at the
    // time: with Brave's "Show top sites" off the Most Visited item, and so the grid, was not shown (lifted below).
    // 2026-11-30 (#201 feedback, dark bar behind the whole grid): the NTP adapter's bind (onBindViewHolder, Top Sites
    // item) calls setBackgroundResource(#66000000 card, 12dp corners, one config) on the item view every bind, in
    // every theme and wallpaper mode, and onFinishInflate calls setPadding(0,0,0,0) on it; with the wrapper as item
    // view both hit the wrapper. The wrapper is now SpeedDial$Wrapper, which hands setBackgroundResource,
    // setBackgroundDrawable (where setBackground/Color end) and setPadding to the tiles row, so the card covers the tiles as in stock
    // and the grid sits on the NTP background; the earlier background move in wrapTiles is gone. Grid labels, hint
    // and back row copy the tile titles' shadow at render (Brave sets one only with a background image). Verified: smoke test, CLI without -f
    // (only onFinishInflate changed outside the extension), and morphe-test with the x86_64 1.100.59 build against a
    // stock control: the card sits behind the tiles row only in light/dark with background image on/off, grid text
    // readable, no crash. Then the "Show top sites" note above was confirmed at runtime (item and grid both went);
    // lifted by the next note.
    // 2026-11-30 (#201, speed dial without "Show top sites"): the NTP's two reads of the default SharedPreferences
    // key "show_top_sites" (the setup runnable he2.run, strings show_top_sites/show_brave_stats/recyclerview_*; and
    // the pref listener ne2.onSharedPreferenceChanged, strings brave_news_change_source/kNewTabPageShowToday/...;
    // anchor = const-string then SharedPreferences.getBoolean(String, Z) within 2 resp. 8 instructions) get
    // `const/16 <result>, 1` after the move-result, so the adapter always keeps the Most Visited item. The tiles
    // row sits in its own FrameLayout holder inside SpeedDial$Wrapper, which reads the real key (PreferenceManager
    // default file, same as Brave's) and listens for changes while attached. The settings switch, its read, and
    // Brave's "Hide widget" writer are unchanged. Verified: smoke test, FingerprintProbe (13 OK-unique), CLI without
    // -f (only those two methods and onFinishInflate changed outside the extension), and morphe-test x86_64 1.100.59
    // vs stock: OFF hides the tiles row and card and keeps the grid (settings switch and Hide widget, live on an
    // open NTP and on a new tab), ON brings it back, light/dark, scroll and landscape fine, no crash. Brave News
    // feed with top sites off not exercised (the feed did not load on the emulator). Known edges: with top sites
    // off and no Mobile bookmarks the item shows the grid's empty hint (stock shows nothing); if wrapTiles ever
    // fails (it falls back to the bare tiles view) the forced reads would leave the tiles row shown with the
    // setting off. Static: yh2.J returns early on an unchanged value, so the forced true on pref changes is a no-op.
    // 2026-12-13 (issue #237): opt-in "Keep toolbar visible" on 1.101.63. TabBrowserControlsConstraintsHelper's constraints
    // getter (k5j.a()I, found from its update method: kept cc.input OffsetTag/BrowserControlsOffsetTagModifications plus the
    // J.N.VIIOOZ JNI call) maps BOTH (hide on scroll) to SHOWN before its return; HIDDEN (HTML5 video fullscreen) passes
    // through. Smoke test, FingerprintProbe OK-unique, CLI 2.7.0 without -f, full comparison (the only changed method) and
    // semantic review PASS; runtime NOT_RUN.
    // 2026-12-20: four patches added on 1.101.67 (430106704), all smoke test + FingerprintProbe OK-unique + CLI 2.7.0
    // without -f + full comparison (exactly the 10 intended methods changed; manifest and resource values unchanged;
    // after the last incognito/wallpaper hardening the final bundle was re-applied and each target method re-compared):
    //   - "Auto-hide toolbar with accessibility services" (default on): the LockedByTabState method (pyj.t()I) now calls
    //     AccessibilityState's touch-exploration check instead of touch-or-gesture-service, so screen readers keep the
    //     pinned toolbar and other services no longer pin it. Runtime NOT_RUN (no gesture-capable service on the emulator).
    //   - "Allow incognito screenshots" (opt-in): the three window controllers that read Chromium's kept
    //     IncognitoScreenshot feature clear FLAG_SECURE instead of adding it; every Activity.setRecentsScreenshotEnabled
    //     wrapper (one in the arm64 build, two in the x86_64 build) is forced on. Sync code, wallet and password screens
    //     keep FLAG_SECURE. Applies together with the universal "Remove screenshot restriction" (smoke test, bundle
    //     order); the other order holds by code reading (the universal patch never redirects Window.clearFlags).
    //     Runtime PASS on morphe-test x86_64 (430106708): Private tab window has no SECURE flag, screencap shows the
    //     page (stock: black), recents shows its preview.
    //   - "Four-column new tab tiles" (opt-in): the show_background_image gate before MostVisitedTilesLayout's grid flag
    //     write is a nop. Runtime PASS on morphe-test x86_64: 4-column grid vs stock single row, also with Bookmark speed dial.
    //   - "Custom new tab wallpaper" (opt-in, build-time image as assets/heval_ntp_wallpaper): the bundled catalog image's
    //     BitmapFactory.decodeResource goes to the extension, the native image callbacks fall back to the catalog, the
    //     photo credit is cleared. Runtime PASS on x86_64: test image shown (pixel-sampled), no credit, cold start and
    //     rotation, Brave's "Show background images" switch still hides and restores it, no OOM in logcat.
    val COMPATIBILITY_BRAVE_EXPERIMENTAL = Compatibility(
        name = "Brave Browser",
        packageName = "com.brave.browser",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        signatures = setOf("9c2db70513515fdbfbbc585b3edf3d7123d4dc67c94ffd306361c1d79bbf18ac"), // CN=Chris Lacy, O=Digital Ashes
        targets = listOf(
            // Verified 2026-10-07 against 1.97.56 (versionCode 429705604, GitHub release
            // Bravearm64Universal.apk): the experimental patches apply unchanged; BraveSmokeTest
            // passes. Not runtime-tested on this version.
            // 2026-10-19: older target 1.96.61 dropped (latest version only, owner).
            // 2026-10-23: target moved 1.97.56 -> 1.98.60 (versionCode 429806004, GitHub release
            // Bravearm64Universal.apk). Disable telemetry applies unchanged. Hide promotional
            // prompts: the rate-dialog check now matches any one object parameter ("L"), because
            // in the x86_64 BraveMonox64 build R8 narrowed its Context parameter to an obfuscated
            // ChromeTabbedActivity superclass and the old (Context)Z fingerprint failed there (the
            // arm64 builds, including the Play AAB, keep Context). Do not pin Context again. The
            // sponsored-image factory createBrandedWallpaper was renamed
            // createNewTabTakeoverWallpaper (same parameters), so Disable ads now matches it by
            // shape: the only NTPBackgroundImagesBridge method returning Wallpaper.
            // Verified: BraveSmokeTest passes; all three patches Applied without -f on both the
            // arm64 Universal and the x86_64 Mono build; decompile-checked on arm64. Emulator
            // (x86_64): the Settings VPN callout card is gone and nothing crashes. The system
            // "Set Brave as your default browser app?" role dialog on the very first start still
            // shows, as in stock: it is Brave's one-off first-run request, not the recurring
            // default-browser dialog this patch skips (that one needs many app opens, not
            // reproduced). Sponsored new tab images never appeared on the emulator, so Disable ads
            // is verified in bytecode only.
            // 2026-10-29: target moved 1.98.60 -> 1.98.62 (versionCode 429806204, GitHub release
            // Bravearm64Universal.apk). All three experimental patches apply unchanged without -f;
            // BraveSmokeTest passes.
            // 2026-11-03: updated to 1.98.63 (versionCode 429806304, GitHub "Latest" release
            // Bravearm64Universal.apk), all three experimental patches apply unchanged; smoke +
            // CLI without -f.
            // 2026-11-12: updated to 1.99.56 (versionCode 429905604); all three experimental patches apply
            // unchanged; smoke + CLI without -f.
            // 2026-11-16: updated to 1.99.57 (versionCode 429905704, same signer); smoke test + CLI verified.
            // 2026-11-22: updated to 1.100.58 (versionCode 430005804, same signer) together with the stable entry (APKMirror arm64-v8a bundle merged); BraveSmokeTest passes.
            AppTarget(
                // 2026-11-27: updated to 1.100.59 (versionCode 430005904, same signer) together with the stable entry; all 11 new experimental
                // patches, Userscripts and the older ones verified by the four Brave smoke tests and the CLI without -f; not run on a device.
                // Combined run: all 18 Brave patches enabled at once (incl. Brave Origin) apply in one CLI run without -f, no conflicts.
                // Brave Origin and Turn off Brave News share BraveNewsPolicyFingerprint (News forces true in finalize); BraveNewsOriginSmokeTest.
                // 2026-12-07: updated to 1.100.62 together with the stable entry; all six Brave
                // smoke tests and the combined CLI without -f verified; runtime NOT_RUN.
                // 2026-12-13: updated to 1.101.63 together with the stable entry (see there).
                // 2026-12-17: "Fullscreen mode" added (#237) and "Keep toolbar visible" moved onto the same shared
                // constraints hook; anchors: the constraints helper (kept OffsetTag types + J.N.VIIOOZ), the kept
                // CompositorViewHolder, SplitChromeApplication.onCreate and the page-menu fingerprints. Fullscreen,
                // Keep toolbar visible and Userscripts smoke tests pass on the GitHub Universal and the Play build;
                // FingerprintProbe OK-unique on both; runtime NOT_RUN.
                // 2026-12-17 (#250 follow-up): Turn off Brave News applies on the Play/Mono build too (alone, with
                // the #263 reporter's patch set and with every Brave patch; CLI 2.7.0 without -f), so the reported
                // failure did not reproduce here. All Brave smoke tests now take MORPHE_BRAVE_APK and pass on both
                // builds; runtime NOT_RUN.
                // 2026-12-18: updated to 1.101.66 together with the stable entry (see there).
                // 2026-12-19: updated to 1.101.67 together with the stable entry (see there).
                version = "1.101.67",
                isExperimental = true,
            ),
        )
    )

    // Verified 2026-08-30 against easynotes..._1.3.59.0819-10565 .apkm from APKMirror
    // (arm64-v8a + armeabi-v7a, Android 6.0+ / minSdk 23). App code is NOT obfuscated:
    // 3,589 readable classes under notes.easy.android.mynotes.
    //
    // Entitlement is entirely local — there is no license server. Everything routes through
    // three public static booleans on notes.easy.android.mynotes.App:
    //   isVip()Z       38 call sites - master gate for premium assets (fonts, backgrounds,
    //                  stickers, drawing tools). Per-asset flags such as DrawPatternRes.isVip()
    //                  are only consulted *inside* an `if (!App.isVip())` check.
    //   isAdFree()Z    4 call sites  - gates banner loading in utils/AdManager
    //                  (e.g. the "notes_edit_banner" unit) and App$AppOpenAdManager.
    //   isGoogleVip()Z drives the "Google VIP" badge only.
    //
    // Both isVip() and isGoogleVip() reduce to
    //   userConfig.getHasBuyed() || userConfig.getHasSubscribe()
    // with isVip() additionally early-outing on getBillingMonthlyTestOpen() (false) and
    // isReferralVip() (true). State lives in SharedPreferences via constant/UserConfig
    // (keys has_buyed, has_subscribe, has_m_subscribe, has_y_subscribe).
    //
    // Important: billing/BillingManager runs queryPurchaseState() on startup and its
    // callbacks (BillingManager$5/$7/$8) write those prefs back from whatever Play reports,
    // so a non-payer gets them reset to false. That is why we patch the *consumers*
    // (App.isVip/isAdFree) rather than the writers — forced return values ignore the reset.
    //
    // SKUs: BILLING_MONTH / BILLING_YEAR / BILLING_LIFETIME / BILLING_MONTH_TO_YEAR /
    // BILLING_UP_TO_LIFETIME (analytics suffixes "1m", "1y", "lifetime").
    // Ad SDKs: Google Mobile Ads (app-open), Meta Audience Network, PubMatic.
    // Re-verified 2026-09-17 on 1.3.61.0907 with morphe-cli -f: both patches still apply.
    val COMPATIBILITY_EASYNOTES = Compatibility(
        name = "EasyNotes",
        packageName = "easynotes.notes.notepad.notebook.privatenotes.note",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00ACFF,
        signatures = setOf("6591e7c2a62f9db462192e5417921fb74ecfd72f660e5270ef512b9a5fa4267a"), // CN=gulooloo, O=gulooloo
        targets = listOf(
            // Verified 2026-10-07 against 1.3.63.0921 (versionCode 10569, APKPure XAPK
            // merged): both patches apply unchanged; EasyNotesSmokeTest passes.
            // 2026-10-19: older target 1.3.61.0907 dropped (latest version only, owner).
            // 2026-10-25: updated to version 1.3.64.0929 (versionCode 10570; APKPure XAPK merged,
            // same signer); EasyNotesSmokeTest passes on patcher 2.0.0; anchors unchanged.
            // 2026-11-22: updated to 1.3.66.1117 (versionCode 10573, same signer); EasyNotesSmokeTest passes, anchors unchanged. APK from Play via gplay; smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.
            // 2026-12-07: updated to 1.3.67.1118 (10574, Play arm64-v8a, same signer). EasyNotesSmokeTest passed;
            // CLI without -f applied Disable ads and Enable Premium; runtime NOT_RUN.
            // 2026-12-16: new Disable telemetry on 1.3.67.1118 (same APK and signer): shared Firebase
            // manifest-switch helper (Analytics, Crashlytics, Sessions; Performance not bundled) plus
            // Facebook App Events (FacebookSdk getAutoLogAppEventsEnabled / getAdvertiserIDCollectionEnabled
            // false, publishInstallAsync, the core logEvent by shape + kill-switch log line and the
            // "fb_mobile_activate_app" enqueue return early). EasyNotesSmokeTest,
            // FingerprintProbe (8 OK-unique), CLI without -f and the full stock-vs-patched comparison (9
            // methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
            // 2026-12-17: updated to version 1.3.68.1207 (Play arm64 build, versionCode 10575, same signer).
            // EasyNotesSmokeTest PASS; CLI 2.7.0 without -f; full comparison: 12 changed methods (9 telemetry + 3 App
            // gates), manifest and resources unchanged. Runtime NOT_RUN.
            AppTarget(
                version = "1.3.68.1207",
                versionCode = 10575
            )
        )
    )

    // Verified 2026-09-17 against eu.faircode.email 1.2337 (versionCode 2337) from APKPure.
    // FairEmail is FOSS and not obfuscated: the pro entitlement is a single SharedPreferences
    // boolean ("pro") read through ActivityBilling.isPro(Context). The billing client rewrites
    // the pref from Play on launch, so the patch forces the getter instead of the pref.
    // Note: Gmail OAuth cannot work on a re-signed build. FairEmail gets Gmail tokens through
    // AccountManager and Google only issues them to packages signed with the certificates
    // registered for the OAuth client (the Play/GitHub builds). For Gmail accounts use an app
    // password instead (Gmail requires 2FA for that); non-Google accounts are unaffected.
    // Verified 2026-10-07 against 1.2338 (versionCode 2338, APKPure): all patches apply
    // unchanged; FairEmailSmokeTest passes.
    // 2026-10-19: older target 1.2337 dropped (latest version only, owner).
    // 2026-10-25: updated to version 1.2339 (versionCode 2339, GitHub release, same signer);
    // FairEmailSmokeTest passes; CLI (no -f) changes only ActivityBilling.isPro. 1.2338 is kept
    // as the version-diff fixture.
    // 2026-11-13: updated to version 1.2341 (versionCode 2341, same signer, cert SHA-256 unchanged);
    // Enable Pro anchor (ActivityBilling.isPro(Context)) re-verified by the smoke test and a CLI run without -f.
    // 2026-11-27: updated to version 1.2342 (versionCode 2342, same signer, cert SHA-256 unchanged); smoke test and CLI without -f verified.
    // 2026-12-03: updated to version 1.2343 (versionCode 2343, GitHub release, same signer, cert SHA-256 unchanged).
    // ActivityBilling.isPro(Context) is unchanged (dexindex similarity 1.0). The real matcher found it unique on the Google Play
    // build of this version (R8-minified, bundles the Play Billing client, same signer); the verified GitHub release build passed
    // the smoke test and a CLI run without -f (one changed method). The patch forces the getter, so the billing client rewriting
    // the "pro" pref does not matter. Runtime not run.
    // 2026-12-13: updated to version 1.2344 (versionCode 2344, Google Play build, same signer). FairEmailSmokeTest PASS,
    // FingerprintProbe OK-unique, CLI 2.7.0 without -f changed only ActivityBilling.isPro (full comparison and semantic review
    // PASS). Runtime NOT_RUN.
    val COMPATIBILITY_FAIREMAIL = Compatibility(
        name = "FairEmail",
        packageName = "eu.faircode.email",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        signatures = setOf("e02067249f5a350e0ec703fe9df4dd682e0291a09f0c2e041050bbe7c064f5c9"), // O=FairCode
        targets = listOf(
            AppTarget(version = "1.2344", versionCode = 2344)
        )
    )

    // Verified 2026-09-17 against org.kman.AquaMail 2.7.0 (versionCode 200700061) from
    // APKPure. LicenseManager computes a licence level (0 free / 10-20 Pro / 30 migration /
    // 40 Pro+ subscription) and LockFeatures answers the per-feature locks; both classes and
    // methods are unobfuscated. The UI reads getLicenseLevel() directly, so the patch forces
    // the level to 40 as well as the derived booleans.
    // Issue #16 (reported against bundle 1.3.1, the free version still displayed): the
    // account list, the prefs license line and the account-limit logic all gate on
    // getLicenseData() != null, which is null on a free install, so the forced getters
    // were never consulted past that gate. getLicenseData() now returns a licensed
    // snapshot instead (state licensed, confirm deadline + expiry far future; the
    // snapshot's R8-renamed fields are discovered structurally from the licensed checks
    // themselves). Re-verified against the same APK on 2026-10-06 - AquaMailSmokeTest
    // asserts the snapshot prefix in the emitted bytecode.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM.
    // 2026-10-29: updated to version 2.8.1 (versionCode 200801029, arm64 Play build via gplaydl,
    // merged split bundle, same signer O=Hypnotica). Enable Premium applies unchanged: smoke test
    // green and CLI without -f applied it.
    // 2026-11-25: updated to version 2.8.2 (versionCode 200802033, arm64 Play build via gplaydl, same
    // signer O=Hypnotica). Disassembled LicenseManager, LicenseData and LockFeatures in 2.8.1 and 2.8.2:
    // LicenseData and LockFeatures are identical and LicenseManager differs in 56 of 3507 lines (the first 20 read were R8-renamed call sites; the rest were not read).
    // 2026-12-15: Disable telemetry and Disable ads added on the same 2.8.2 APK (SHA-256 3a767992..., signer
    // da3a9396... per provenance, unchanged). Telemetry: Firebase Analytics/Crashlytics/Sessions switches
    // (shared helper); the two privacy prefs (prefsAnalyticsEnable, prefsCrashReportsEnable) read false in
    // the methods holding the "TrackersHelper" tag; the AppsFlyer init/start method (log "AppsFlyer will NOT
    // be initialized") and the Adjust.onCreate wrapper ("sandbox"/"production") return early. Ads:
    // PromoManager_Market's static ads-allowed check (one debug flag + the free-user check found by the
    // UnlockerMarket/UnlockerPayPro strings) returns false and the AppExitAdActivity companion's
    // (Activity)Z show check (calls LicenseManager.isLicensedVersion) returns false. AquaMailSmokeTest asserts every
    // step; FingerprintProbe 13 OK-unique plus the TrackersHelper fingerprint matching its 3 intended methods
    // (matchAll, guarded to one class); CLI without -f and the full stock-vs-patched comparison (11 methods
    // changed, manifest and resources unchanged) verified; runtime NOT_RUN.
    val COMPATIBILITY_AQUAMAIL = Compatibility(
        name = "Aqua Mail",
        packageName = "org.kman.AquaMail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00B0FF,
        signatures = setOf("da3a93962f82949130f2869637f7abbd0d8f4fff3527a089b06a1078acb7d684"), // CN=Kostya Vasilyev, O="Hypnotica, Inc."
        // 2026-12-17 updated to 2.8.3 (200803038): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 20 intended premium, telemetry and ad hooks only. Runtime NOT_RUN.
        // 2026-12-20 (2.8.3, no target change): new Clean tracking links (extension aquamail.mpe, LinkCleaner with unit
        // tests): the static (String, Activity, MailAccount, Uri)V link dispatcher (strings
        // com.android.browser.application_id / create_new_tab / "Activity for %s not found: %s" + a chrometabs call)
        // cleans its Uri first; it serves message taps and the long-press Open item. utm_* and click ids go, Outlook
        // Safe Links and Google redirects are unwrapped. Copy/share link items stay raw. Smoke test, real matcher (new
        // fingerprints OK-unique) and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Emulator: launches without a crash; link cleaning NOT_RUN (needs a mail account).
        targets = listOf(AppTarget(version = "2.8.3", versionCode = 200803038))
    )

    // Verified 2026-09-17 against com.wunderground.android.weather 6.20.1
    // (versionCode 2019070035) from APKPure. The ad-free purchase is evaluated locally by the
    // Adobe Airlock SDK ("ads.Ad Free" entitlement); the getters in AirlockValueUtil,
    // PremiumHelper and WUApplication are unobfuscated. FeatureManager.initAdManagers() reads the
    // raw Airlock feature and starts the ad SDKs, so it is also neutered (2026-10-10, issue #45:
    // ads came back after a few launches when only the getters were forced).
    // 2026-12-15: Disable telemetry added on the same 6.20.1 APK (SHA-256 28a5f9ae..., signer
    // unchanged; WeatherUndergroundSmokeTest, FingerprintProbe 18/18, CLI without -f and full
    // comparison (18 changed methods = targets)): Firebase Analytics, Crashlytics
    // and Sessions switches (shared helper); both AppsFlyer wrappers' startTracking/trackEvent
    // return early; the mParticle service's suspend entry points (start, started, logEvent,
    // login, register, logout, reset, setDeviceLocation, setUserAttributes) return Unit, so
    // the app never starts mParticle (its only app reader of MParticle.getInstance() is null-checked;
    // mParticle marketing push is no longer registered);
    // BeaconKit StandardBeaconService.sendBeacons returns an empty BeaconResults. Anchors are the
    // unobfuscated wrapper/library class and method names. Airlock, the privacy kit, weather alert
    // push (push_library) and Remove ads are untouched. Runtime NOT_RUN.
    val COMPATIBILITY_WUNDERGROUND = Compatibility(
        name = "Weather Underground",
        packageName = "com.wunderground.android.weather",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf("baea216abcdbf01625d10a858453c1c879e451ba5c4dda3eca77c08c6e20c8cd"), // CN=John Celenza, O=Weather Underground
        // 2026-12-20 (6.20.1, no target change): new Disable rating prompts (SmartRatingsDialog.showInitialDialog, the
        // only entry to the smart-ratings dialogs, returns at once; the launch counter stays stock). Smoke test, real matcher
        // (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: two cold
        // launches without a crash; first-run screen only, so the pop-ups were not reached.
        targets = listOf(AppTarget(version = "6.20.1", versionCode = 2019070035))
    )

    // Verified 2026-09-17 against com.monefy.app.lite 1.22.11 (versionCode 2229) from APKPure.
    // The app code is R8-obfuscated but the entitlement helpers are readable:
    // the master pro check (pro-app package id or cached IAP flag), the cached IAP flag the
    // RevenueCat callback writes, and the subscription-expired state. The 2026-09-17 patch
    // pinned their R8 names (gh.o / GeneralSettingsProvider.F / zt.p).
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // Re-anchored 2026-10-19 on 1.22.11 (MonefySmokeTest + CLI disassembly): no R8 names. The
    // master pro check is the public static ()Z on the Application class (ClearCashApplication,
    // R8-renamed gh) holding "com.monefy.app.pro"; GeneralSettingsProvider's ()Z holding
    // "KEY_GOOGLE_PLAY_MONEFY_PRO_IN_APP_BOUGHT" is forced true; the ()Z holding
    // "KEY_MONEFY_PRO_SUBSCRIPTION_EXPIRED" (DefaultSettingsProviderImpl, R8 zt) is forced false.
    // Each must match exactly once.
    val COMPATIBILITY_MONEFY = Compatibility(
        name = "Monefy",
        packageName = "com.monefy.app.lite",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x8BC34A,
        signatures = setOf("1648cbbe1517389ffbf1d6e0dd911dab52656d53ed01be670f9caf112dbeb85e"), // CN=Monefy App, O=www.monefy.me
        // 2026-11-16: updated to version 1.23.0 (versionCode 2230, same signer); smoke test + CLI verified.
        // Source changed from APKPure (armeabi-v7a only) to the Google Play arm64 build.
        // 2026-11-29: updated to 1.23.2 (2232), Play arm64-v8a, same signer; anchors unchanged (dexindex diff: the master
        // check and subscription getter were renamed by R8, all still 1 match), smoke-tested and CLI without -f; runtime NOT_RUN.
        // 2026-12-03: updated to 1.23.4 (2234), owner-supplied XAPK merged (arm64-v8a), same signer. R8 renamed the master check (o -> t) and the
        // subscription getter (pt -> lu); the three premium fingerprints are OK-unique on the real matcher (1 match each). No ad SDK is bundled
        // (only the GMS-internal AdvertisingIdClient), so there is no Disable ads. Disable telemetry added: Firebase Analytics, Sessions and
        // Performance forced off through the shared manifest-switch helper (no Crashlytics; the Performance reader here is ConfigResolver.j(), which
        // calls the separate deactivated reader, so the helper gained that shape), plus an early return of SentryAndroid.init anchored on its
        // "Fatal error during SentryAndroid.init(...)" log string (only SentryInitProvider calls it; the app's own Sentry.capture* calls hit the
        // no-op hub). Smoke test and CLI without -f passed on 1.23.4 (whole-APK method diff = the 3 premium methods + 5 telemetry methods); runtime NOT_RUN.
        // 2026-12-07: updated to 1.23.6 (2237, Play arm64-v8a, same signer). MonefySmokeTest passed on 1.23.6;
        // CLI without -f applied Enable Premium and Disable telemetry (10 classes changed); runtime NOT_RUN.
        // 2026-12-11: updated to 1.23.7 (2238, Play arm64-v8a, same signer). MonefySmokeTest 1/0;
        // CLI 2.1.1 without -f applied both (output 53FB4B98F1E393D4ADC43F7EF07ED83D4FA51ABE3C9E5ADFDD33047D4F1223BB);
        // premium checks forced (t()/F() true, j() false), Sentry init return-void; anchors unchanged. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.23.7", versionCode = 2238))
    )

    // Verified 2026-09-18 against Flashscore 26.9.2 (versionCode 517) supplied from
    // apks/flashscore. The app is obfuscated, but ads all go through Google's next-generation
    // Mobile Ads SDK (com.google.android.libraries.ads.mobile.sdk), whose class and method
    // names are stable library API; the "Disable ads" patch hooks that surface. There is no
    // Play Billing client at all - the subscription is validated server-side
    // (/api/v2/android/validate_subscription_v2), so premium cannot be unlocked client-side.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so APKM at the time. Corrected 2026-10-19: apkFileType is now APKS
    // (the owner's apkcube .apks source, see the field below); APKM bundles still work.
    // Verified 2026-10-13 against 26.10.2 (versionCode 520, owner-supplied apkcube .apks; same
    // CN=Pavel Cvetler / LiveSport signer as 26.9.2, v3 verifies on every split): Disable ads
    // applies unchanged and FlashscoreSmokeTest passes on its base APK.
    // Verified 2026-10-13 on both 26.9.2 (517) and 26.10.2 (520): FlashscoreSmokeTest applies all
    // five patches of that moment and asserts every hook (Hide betting content, added later that
    // day, makes six). Anchors are kept names, stable strings and shape only:
    //   - Disable ads, extended: the kept AdvertZone's load method ("Unsupported ad provider: ")
    //     goes GONE and calls the (I)V setMinHeight helper (bookmaker WebView banners too); the
    //     video media item (toString ", vmapResponse=", ctor (ArrayList, MediaProvider$DrmData,
    //     String)) gets a null VMAP, so IMA video ads never load.
    //   - Disable telemetry: AppsFlyerLib subclass start/logEvent/logSession/logAdRevenue;
    //     Crashlytics via "firebase_crashlytics_collection_enabled" (app wrapper + arbiter) and
    //     the wrapper ("FirebaseCrashlytics component is not present.") enable method; Apptentive
    //     register/engage; manifest switches for Firebase Analytics/Performance, ad ID and
    //     Facebook auto-logging (the Facebook SDK stays initialised for Facebook Login).
    //   - Disable rating prompts: the settings getBool (" using getBool!") returns false for
    //     CAN_SHOW_RATING_BANNER / CAN_SHOW_INAPP_RATING.
    //   - Block marketing popups: remote dialog (ctor "dialogSupport", show "btnGoUrl" over
    //     EventListActivity), FirebaseInAppMessagingDisplay.displayMessage, InAppStrip parser.
    //   - Disable update prompts: the SOFT/HARD dialog ("unssupported_version_reporter" class,
    //     "last_notify_" + Dialog.show()).
    // Push is untouched: no Firebase Messaging/Installations, notification or OneTrust code is
    // patched, and the test checks the MESSAGING_EVENT service against the stock APK.
    // CLI decompile (no -f) shows exactly 45 changed classes, none push-related. On the emulator
    // (26.10.2) the push token registers with Livesport's token service as in stock, following a
    // match and the per-match/global notification settings work, and list ads are gone. A
    // "NotificationsSettingsSportRepository 401" before token registration also occurs on stock.
    // 2026-10-13: "Hide betting content" (default off) added and FlashscoreSmokeTest passes on
    // 26.10.2. The app's own paid "Hide betting content" setting is dead code
    // (its HIDE_BETTING_CONTENT / HAS_ACTIVE_SUBSCRIPTION prefs are never written, the toggle has
    // no click handler, and its predicate only hides list odds), so the patch drives the
    // remote-config odds kill switch the app already uses for geo blocks and underage users:
    // the config value class (ctor "USER_PREFS_CONFIG_KEY-") routes get() through a new static
    // helper that answers ODDS_ENABLE, the DETAIL_ODDS_* switches and
    // DETAIL_SUMMARY_GAMBLING_TEXT_ENABLED with false, DETAIL_BROADCASTING_BOOKMAKERS_DISABLE and
    // DETAIL_ODDS_SUMMARY_IMAGES_DISABLED with true, BONUS_PROMO_GIFT_ICON_URL with "" and
    // LEAGUE_DETAIL_HEADER_STRIP_SPORTS_ENABLED with an empty list. The keys are the key enum's
    // constants (the ctor's 2nd parameter type), resolved by name from its <clinit>; all 15 exist
    // in both versions. The sponsored strip DTO (toString "SponsoredStripWidgetDTO(sponsoredItems=")
    // and the bonus strip DTO (toString prefix "BonusStripWidgetDTO(": "(bonuses=" in 26.9.2,
    // "(summaryBonuses=" in 26.10.2) get empty lists in their constructors. Bookmaker
    // AdvertZone banners stay with Disable ads; the age-verification flow itself is not touched
    // (only the league summary params' copy of isAgeVerified is forced false, see below).
    // 2026-10-13, extended after the emulator still showed the league ODDS tab and the "Winner
    // Odds" (outright) block: neither is behind a remote-config key. The league tab bar comes from
    // the tab set the API sends, so the league header model (toString
    // "LeagueDetailHeaderModel(tournamentId=" + ", detailTabs=") routes its constructor's Set
    // through a new helper that drops the tab-id enum constant named ODDS. The summary only
    // creates the outright widget when its params' isAgeVerified is true, so the params class
    // (toString "LeagueDetailSummaryScreenParams(tournamentId=" + ", isAgeVerified=") stores
    // false there and the widget stays in its Hidden state (renders nothing). FlashscoreSmokeTest
    // passes on 26.10.2; the CLI-patched 26.10.2 disassembly shows both hooks.
    // 2026-10-13: the 26.9.2 target was dropped at the owner's request; only 26.10.2 is supported.
    // 2026-10-13 emulator run (26.10.2 full-bundle merge, all six patches, stock control): the
    // league ODDS tab, the match-detail odds section, the bookmaker bonus strip with its 18+ line,
    // the gift icon and the ad slots are gone; no crashes. List-row odds and bookmaker broadcasting
    // info were not shown by stock in that region, so they are untested.
    // 2026-10-14: Disable ads also no-ops the next-gen MobileAds (and Companion) setRequestConfiguration,
    // setUserMutedApp and setUserControlledAppVolume, which throw without init (rule 9).
    // 2026-11-03: 26.11.4 (versionCode 525, Play arm64 build, same signer) checked and NOT taken;
    // the target stays 26.10.2. Disable ads no longer holds: like 365Scores 14.9.8, R8 repackaged
    // the next-gen Ads SDK into ads_mobile_sdk.* (only AdActivity and 6 internal classes keep
    // their names), so the MobileAds, preloader and load hooks find nothing to patch, while the
    // app's own interstitial manager ("ads_interstitial_display_count") still runs outside
    // AdvertZone. Block marketing popups also drifted (the dialog show logic moved into
    // EventListActivity.onResume, and the InAppStrip model moved to
    // flashplatform/repository/inappStrip/models); both have a tested re-anchor, but the app is
    // held until Disable ads gets a new app-layer anchor (lead: the ADS_ENABLED remote-config key).
    // 2026-11-04: target moved to 26.11.4 (versionCode 525, Play arm64 split merge, same signer
    // 2c8830db...). FlashscoreSmokeTest applies all six patches. Disable ads now works at the
    // app layer: the remote-config value class (ctor "USER_PREFS_CONFIG_KEY-") answers the key
    // enum constants ADS_ENABLED and ADS_AMAZON_ENABLED with false (a second helper chained with
    // Hide betting content's, shared code in flashscore/shared/RemoteConfigOverrides.kt);
    // ADS_ENABLED gates AdvertZone, the zone-id resolver, the embedded list/news ad components and
    // the screens' ad states. AdvertZone still collapses itself ("Unsupported ad provider: "), the
    // interstitial manager (ctor prefs "ads_interstitial_display_date"/"_count") gets an empty ad
    // unit id from its only ()String getter (its load entry returns on an empty id), and the VMAP
    // response is still nulled. The SDK-name hooks were dropped (no MobileAds/preloader/load
    // classes are left); the SDK may still initialise, but nothing requests an ad. Block
    // marketing popups re-anchored: EventListActivity.onResume (holds "btnGoUrl") nulls the
    // dialog model read back from the "dialogSupport" helper right before its null check, and the
    // InAppStrip parser matches the model by simple name. Runtime not tested yet.
    // 2026-11-05 (#128): "Use system font" (opt-in, two layers). The Compose typography holder
    // (four static FontListFontFamily fields for livesport, livesport_bold, livesport_extrabold and
    // flashscore_numbers_regular) is located by shape, and every read of those fields is replaced
    // with Compose's FontFamily.Default (found through its "FontFamily.Default" toString literal).
    // The companion resource patch "Use system font (styles)" maps the 32 @font/ references in
    // res/values/styles.xml to sans-serif / sans-serif-medium / sans-serif-black by weight.
    // Styles only: decoding the three layouts that also set a font inline would reset the layout
    // tree the Patch settings row patch edits. Verified: FlashscoreSmokeTest (bytecode reads and
    // the decoded styles), CLI without -f (aapt2 shows 0x010103ac="sans-serif" and no @font/
    // left in styles) and the emulator, where the league list and the match screen render the
    // system font with the text re-flowing at the wider metrics and no truncation. The re-encoded
    // table leaves every existing string value byte-identical (only sans-serif-black is added to
    // the pool).
    // 2026-11-06: "Spoof signature" (the Play certificate, SHA-1 fd9fbf3b...bc1, from the v3
    // signing block of the base split) so Firebase Installations/FCM keep accepting the re-signed
    // build. "Patch settings": the shared Heval Controls host with a "Patch settings" row in the
    // app's Settings screen (an include of the stock arrow_row layout inserted before the version
    // label by a layout patch, because R8 renames ConstraintLayout.LayoutParams in this app, so the
    // row cannot be added with ConstraintLayout params at runtime). "Animation speed": two opt-in
    // features (turn off / twice as fast); the app has no Settings.Global.getFloat reads, so the
    // hook redirects the single ValueAnimator.getDurationScale read (Compose's motion scale) and
    // AnimationSpeed.init (from App.onCreate, after super) scales ValueAnimator and drops the
    // activity transitions when animations are off. Verified: FlashscoreSmokeTest (entry call after
    // setContentView, layout include and re-constraint, getDurationScale redirect, registry ids),
    // CLI without -f, and the emulator: the row opens the screen, it lists both features, toggling
    // one shows the restart banner and the app restarts with the switch on and no crash.
    // "Force edge-to-edge" (opt-in) forces the navigation-bar colour argument at every site that
    // sets both system bar colours (the three Material edge-to-edge helpers) to transparent, so the
    // gesture pill shares the content background; the status bar and the icon appearance are left
    // alone. Verified by FlashscoreSmokeTest (every setNavigationBarColor call is preceded by a zero
    // constant in its colour register) and by the CLI; the emulator check of the visual result is
    // still pending.
    // 2026-11-07 (audit fixes): "Use system font" also rewrites the three layouts that set a custom
    // family inline (duel_detail_header_with_tabs = the match page header, the squad row and the
    // tooltip), in finalize and one file at a time so the Patch settings row edit survives; its XML
    // half is now an unnamed dependency instead of the listed "Use system font (styles)". "Force
    // edge-to-edge" only matters on Android 14 and older: 26.11.4 targets API 36, and Android 15+
    // ignores setNavigationBarColor for such apps (description says so; not checked on a device).
    // "Block marketing notifications" finds HandlerInfo.process by shape (its payload type is
    // R8-renamed) and, like the other switches, is on once the patch is selected.
    // 2026-11-07 (#128 feedback): "Use system font" no longer swaps the four Compose families for
    // FontFamily.Default (Flashscore's text styles carry no weight, so all Compose text went regular
    // and looked thinner than the XML views). It now hooks ResourcesCompat.getFont(int, Context)
    // (t5l.b, the only static (I, Context)Typeface, starts with Context.isRestricted) to return the
    // system font at the resource's weight (SystemFonts: extrabold 900, bold/medium 500, else 400),
    // matching the XML half. "Force edge-to-edge" also covers Android 15+: EventListActivity's inset
    // listener pads android.R.id.content by the navigation bar and leaves the page colour there
    // (#010a0f under a #00141e tab bar); NavigationBarStrip paints that padding in the tab bar's
    // colour, read from the rendered bar on each layout. Emulator (API 35, gesture nav): strip and
    // tab bar both #00141e, bold text still bold; while the loading overlay dims the screen the strip
    // stays undimmed.
    // 2026-11-12: target moved to 26.11.6 (versionCode 527, Play arm64 split merge, same signer
    // 2c8830db...). No anchor needed changing: the real matcher (FingerprintProbe) finds all 15
    // Flashscore fingerprints OK-unique on the new APK, the R8 names the notes above mention
    // (neb, lb6, u0q, zk3, t5l) are unchanged, FlashscoreSmokeTest passes on it, and the CLI applies
    // all 12 patches without -f. Disassembled: interstitial manager ()String getter returns "",
    // the remote-config value class carries the morpheAdsGet/morpheBettingGet helpers,
    // AdvertZone.s() hides the view, the InAppStrip parser returns an empty list, the update
    // dialog helper and the rating gate return early, EventListActivity.onResume nulls the
    // dialog model before its null check, HandlerInfo.process checks the switch, App.onCreate
    // calls AnimationSpeed.init. Runtime not tested. Known gap (found by a later disassembly check, not
    // caused by this update): Force edge-to-edge's helper for Android 8.0-8.1 has one branch that jumps
    // past the inserted transparent-colour instruction, so only one of its two paths is forced; it only
    // affects the navigation-bar colour on those versions. The other two helpers are fully forced.
    // 2026-11-14 (#128): the app has a static (Activity)V helper (re.a in 26.11.6) that, on SDK 31+,
    // reads Configuration.fontWeightAdjustment and writes 1 into the shared live Configuration when
    // it is above 1; it runs from the base activities' onCreate and onConfigurationChanged. Each
    // font consumer then saw 300 or 1 depending on timing, so with Bold text on the weight and width
    // changed between launches. "Use system font" now returns early from it (found by shape: the
    // only method with an iput of that field; the patch fails if there is more than one).
    // 2026-11-14 (stage A1, 26.11.6, smoke test and CLI only, not run on a device): the remote-config key
    // resolver (enum constant name -> its static field) no longer scans past a register overwrite, so the
    // 8 constants R8 left without a field (SELF_UPDATE_APP, DETAIL_ODDS_COMPARISON_IMAGES_DISABLED,
    // DATA_URL_*, AUDIO_COMMENT_HEADER_BUTTON_ENABLED) resolve to nothing instead of the next constant's
    // field; no key forced before is affected. A forced key can now sit behind a Patch settings switch
    // (the helper checks HevalSettings.isEnabled(id) and takes the stock path while off). "Hide betting
    // content" is the switch flashscore.hide_betting (restart required): it also forces the GAMBLE_RESPONSIBLY*
    // notice keys, and the ODDS tab filter, the isAgeVerified stores and the sponsored/bonus strip
    // constructors are gated too (the constructors have no local register, so each list parameter goes
    // through a private static morpheHevalStrip(ArrayList)ArrayList helper that returns a new empty list
    // while the switch is on and the argument while off). New patches,
    // each its own switch with restart required, traced from the config key to its UI consumer in the 26.11.6
    // code (runtime on a device NOT_RUN): "Hide match polls" (MATCH_POLL_ENABLED -> match-detail config
    // matchPollEnabled -> adds the MATCH_POLL zone to the match page; on by default) and "Hide news"
    // (MATCH_LIST_FS_NEWS -> the news block in the league match list, FLASHSCORE_NEWS_ENABLED -> the master
    // check next to it, NEWS_ENABLED -> the NEWS tab on team pages; off by default). Keys that could not be
    // traced to a view and were left out: BREAKING_NEWS, NEWS_INFO_BOX_ENABLED, PREMIUM_OFFERS (so no
    // premium-offers switch). "Disable telemetry" also stops Microsoft
    // Clarity (both initialize overloads and the session calls return Boolean.FALSE, sendCustomEvent and
    // setCustomTag return false) and forces CLARITY_ENABLED=false and CLARITY_PROJECT_ID="". Skipped on
    // purpose: ONBOARDING_* (first run only; ONBOARDING_CAMPAIGN is read through an inlined holder get),
    // AUDIO_COMMENT_* (never read) and WWW_MODAL.
    // 2026-11-14 (26.11.6, smoke test, CLI and aapt2 dump; not run on a device): new opt-in "AMOLED black"
    // (build-time resource edit, read-only row in Patch settings). The dark theme is night-qualified named
    // colors (View and Compose read the same resources; Compose goes through R8-named token classes, so no
    // runtime switch). Eleven night values in res/values-night/colors.xml become #000000: background_primary,
    // _dualTone, _secondary, _dialog, _highlight, _input, _base, navigationHeader_primary, modalContent_primary
    // and the tab_bg / event_info_background_non_live night entries (they pointed at background_supportBlack,
    // which has no night value and is also a text/stroke color, so it is not edited). Light values untouched.
    // participant_logo_border and fs_support_1 (a border and a divider that followed the
    // recolored ones) get a night entry with the stock shade.
    // 2026-11-14 (26.11.6, stage B1; FlashscoreSmokeTest and CLI patch without -f plus apkanalyzer; not run on a
    // device): new "Spoiler-free mode" (Manager default on; switches flashscore.spoiler_free, _notifications,
    // _lists and the list flashscore.spoiler_events, no restart). A long press on a match list row opens a
    // small dialog that marks the match (where the root has no click listener, a forwarding click listener keeps
    // the tap opening the match: AbsListView.performItemClick). Anchors, all resolved at patch time: the duel row binder is the only
    // instance (row, EventListDuelHolder)V method (m30.d, one return-void, p1/p2 never written); it calls
    // SpoilerFree.unmaskRow(p2) first and maskRow(p1, p2) before the return. The row's EventModel is the row
    // class's only field of the class whose toString has "EventModel{sportId=" (ig7.a -> jn7); the event id is
    // the String field its (String, ...) constructor stores p1 in (jn7.c). The highlighter view is the only
    // View field of getHighlighterHolder()'s type (br6.a). The neutral name style is the last constant of the
    // static (ZZ)I style picker the binder calls before setTextAppearance (l1m.g -> 0x7f150857). Pushes:
    // HandlerEventDuel/NoDuel/Report.isValid(NotificationConfig) return false at entry when the event id (the
    // String field read after ", eventId=" in the toString that has "NotificationConfig(type=", lth.n) is
    // marked; that field must also be one HandlerEventDuel.isValid reads. The mask covers the score, part,
    // penalties, sets and stage cells, the winner marks, the extra row (EventExtraRowHolder.getExtraRowLayout:
    // aggregate or "Penalties 5-4"), the red-card counts (EventListIndicatorsHolder.getRedCardsHome/Away), the
    // winner name style and the goal highlight; the score cells are masked first and each later step on its own.
    // Every kept getter/field SpoilerFree reaches by reflection is checked to be public. The stage-time cell
    // (StageTimeModel: kick-off time or live minute, no result) is left alone. Known leaks (not covered in v1):
    // the odds row, the live minute, the match page header (DuelViewHolder and its fillers
    // a33.D/r44.D/h44.D/r7e.D), the match-detail tabs, the Compose FSMatchRow lists on team and competition
    // pages, score text updates made outside the row binder, and system-tray FCM notification payloads that
    // never reach onMessageReceived.
    // 2026-11-14 (26.11.6, stage B2; FlashscoreSmokeTest and CLI patch without -f plus apkanalyzer; not run on a
    // device): new "Hide competitions" (Manager default off; switch flashscore.hide_competitions and the list
    // flashscore.hidden_competitions, no restart). The row binder hook and the long press moved into the unnamed
    // flashscoreMatchRowPatch shared with Spoiler-free mode; its dialog adds "Hide this competition" / "Show this
    // competition". Anchors, all resolved at patch time: the event filter is the only method with the string
    // "FILTER_EVENTS: " (nz4.s()); its returned register (v3) is written once by new-instance ArrayList, and
    // CompetitionFilter.filterEvents(p0, v3) goes right after `iget-object p0, p0, nz4.a:Object; check-cast p0, gg7`
    // (every return-object follows, no earlier branch skips it). Favourites stay: gg7's only field of the enum
    // with "FILTER_MYFS" (gg7.q: ex8) is compared by enum name. Elements: "EventEntity{model=" class (na7) -> its
    // only EventModel field (na7.b: jn7) -> the jn7 field whose class holds one LeagueModel (jn7.e: o9c) -> o9c.c
    // (mhc, "LeagueModel{name='"). Key: the String field mhc's only ()Z method passes to a static (I, String)Z
    // (mhc.f, the pinned-league template id); fallback the id after "', id='" (mhc.a = "<sportId>;<header>",
    // built in di7.H). mhc.f is what the app's LeagueRowModel calls tournamentTemplateId (mhc.l = tournamentId,
    // mhc.e = tournamentStageId), so a hidden competition covers all its seasons and stages. Label, fixed after the
    // 2026-11-14 emulator run (it saved "1_8bP2bXmH" as its own label because the feed's NAME, mhc.b, is empty for
    // list leagues): NAME_PART_1 · NAME_PART_2 (mhc.h · mhc.j, the header's prefix and name), resolved via the
    // feed-key enum's constant ordinals (ohc) and the holder's key switch (o9c.a); the toast shows NAME_PART_2.
    // 2026-12-03 (26.11.6, issue #214; no AppTarget change; smoke test + real matcher OK-unique; runtime NOT_RUN):
    // All Games and LIVE use the Compose "new updater" lists (eventlist.* fragments), which the row binder hook never
    // reaches, so the long press and the masks did nothing there. Spoiler-free mode and Hide competitions now route
    // every sport to the legacy lists by making the new-updater gate (public final (I)Z; shape: Boolean.FALSE,
    // an Intrinsics call, Boolean.TRUE, ArrayList.contains x2, List.contains; stock s7h.a in 26.11.6, qeh.a in 26.12.1) return false at entry through
    // SpoilerFree.legacyListsWanted. Stock logic: built-in sport AND NOT in the remote list
    // NEW_UPDATER_DISABLED_SPORT_IDS (the two debug keys default to off and only the debug-options setters write
    // them; read statically, not on a device). Takes effect on the next app start or sport
    // change. Unverified: that the legacy lists render for every sport, the o45 navigation event, team and
    // competition pages (Compose rows).
    // 2026-12-03: updated to version 26.12.1 (versionCode 530, same signer; FlashscoreSmokeTest + real matcher;
    // runtime NOT_RUN). Re-anchored: Disable ads' AdvertZone load (the class moved to eu/livesport/ads; found by
    // "Unsupported ad provider: " alone, no package pin; the interstitial unit-id getter is still the manager's
    // only ()String and its load entry still checks its length; the new klb.a()Z gate is true only with a
    // non-empty variant id and no baseline, and is left alone); Hide betting content's league summary flag (the
    // toString label is now ", isGamblingContentEnabled=", same field; true creates the Winner Odds widget, the
    // forced false hides it, as isAgeVerified did); Disable rating prompts' getBool (the old method split: the
    // public final instance (key)Z that logs " using getBool!" is hooked, the static "Undefined default value for "
    // helper is not; it is also the only caller of that helper and of Sh4.getBoolean for the settings keys).
    // Disable update prompts: the old SOFT/HARD dialog anchors are gone in 26.12.1 (strings
    // "unssupported_version_reporter" and "last_notify_"); the remaining SOFT_DIALOG_TRIGGER is the remote
    // marketing dialog covered by Block marketing popups.
    // 2026-12-03 (26.12.1, three new items; smoke test + real matcher; runtime NOT_RUN):
    //   - Disable ads step 5: the manifest-declared Meta Audience Network provider
    //     (com.facebook.ads.AudienceNetworkContentProvider, kept name, new in 26.12.1) onCreate()Z returns true
    //     at index 0 so the SDK is not started at process start. The Vungle provider is not touched.
    //   - Disable update prompts (new, replaces the removed one): the app now uses the Play in-app update API.
    //     EventListActivity.onCreate/onResume call the update manager's getAppUpdateInfo() (lys.a in 26.12.1) and
    //     attach only a success listener that starts an IMMEDIATE or FLEXIBLE flow. Anchor: the ()Task method
    //     with a "requestUpdateInfo(%s)" CONTAINS string (the same text is in a void Runnable, ruled out by the
    //     return type). It returns Tasks.forException(new Exception()) at index 0, so no listener runs.
    //   - Enable Premium (new, Flashscore Plus): the app stores the Play purchase check ('flashscore_plus' or
    //     a debug flag) under the DataStore key HAS_ACTIVE_SUBSCRIPTION (enum fyn; found by that string in its
    //     <clinit>). The only (Z, Continuation)Object method that loads the key constant (h9l.b) gets
    //     `const/4 p1, 0x1` at index 0, so every write stores true; readers include the ads-enabled interface
    //     (ads on only without a subscription), Ldtm and Lhha. Unverified: the only proven effect is ads off
    //     (it overlaps Disable ads) and possibly hidden Plus offers; other Plus benefits, the Lso/DI banner
    //     route and whether the paywall screens react are not checked; the analytics user property now reports
    //     true. Server-side Plus content (if any) stays locked. Precondition: the hook only forces writes; h9l.a
    //     writes after the Play purchases query (or the debug flag), so if that query never answers on a device
    //     (no Play Store) the flag may never be written; not checked on a device. All fingerprints OK-unique on
    //     the real matcher (FingerprintProbe: flashscore.ads, .misc.update, .premium).
    // 2026-12-15 (26.12.1, no AppTarget change; FlashscoreSmokeTest; runtime NOT_RUN): more remote-config keys,
    // forced through the existing config-value helper chain (anchor "USER_PREFS_CONFIG_KEY-"; keys by enum name
    // in the ml3 <clinit>). Hide news also answers false for MATCH_REPORTS_ENABLED (ml3.M), MATCH_PREVIEWS_ENABLED
    // (ml3.N) and BREAKING_NEWS (ml3.v0); all three use the "1"/"0" boolean parser (rt8.p / rt8.A with ze4.m) and
    // are read through the value's get() (stored lazies tu8.q, tu8.r, tu8.P). New "Hide TV listings" (Manager
    // default off, switch flashscore.hide_tv_listings) answers false for DETAIL_BROADCASTING_ENABLE (ml3.l, the
    // match-detail Configuration's broadcastingEnabled via ifi.c()). Left out, dead in 26.12.1:
    // PUSH_NOTIFICATION_NEWS_ENABLED (qu8 case 5) and DETAIL_HIGHLIGHTS_ENABLE (ou8 case 13): tu8's constructor
    // builds both lazies and discards them, and no other code reads either key, so a "Hide highlights" switch on
    // that key would change nothing.
    // 2026-12-15 (26.12.1 / 530, same APK SHA-256 86d0abc7...d1f4, merged; signer 2c8830db... from the original
    // base split per provenance; FlashscoreSmokeTest; runtime NOT_RUN): Spoiler-free mode stage C. Anchors: the
    // match page tab, standings and match page fragments by kept class names (onCreateView returns), the header
    // fillers by shape D(Context, Object, Object)V plus the kept field name homeResult, the header holder by its
    // kept name DuelViewHolder, the stage type by the stage enum's kept names (Scheduled, Live, Finished = 3) and the
    // EventModel ()Z method that passes the int field to it, the league's stage and season ids by the feed-key enum
    // names HEADER_ID and TOURNAMENT_ID (the same switch as Hide competitions' TEMPLATE_ID).
    // 2026-12-18 (same 26.12.1 / 530 APK and signer; FlashscoreSmokeTest; runtime NOT_RUN): new opt-in "Hide team
    // logos" forces PARTICIPANT_LOGO_ENABLED (ml3.t, lazy tu8.c, read by the ImageLoaderView participant loader)
    // false through the shared config getter; "Block marketing popups" also forces INAPP_STRIP_ENABLED (ml3.l1,
    // tu8.F0 via tu8.f()) false. New opt-in "Keep screen on" hooks EventListActivity.onResume/onPause (kept class,
    // framework names). New opt-in "Clean shared links" replaces the EXTRA_TEXT putExtra of the news share, the
    // only method holding the "https://flashscore.onelink.me/" template and "deep_link_sub1=" strings.
    val COMPATIBILITY_FLASHSCORE = Compatibility(
        name = "Flashscore",
        packageName = "eu.livesport.FlashScore_com",
        // The owner gets Flashscore from apkcube.com, which serves .apks split archives. The
        // bundle cannot choose Manager's download site (Morphe's API picks it); the preferred
        // format and the per-version note point users there instead. APKM still works.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        signatures = setOf("2c8830db33069e1beb410e5f37ea0949b4c5852fde108c6e3895738e07226550"), // CN=Pavel Cvetler, O=LiveSport s.r.o.
        targets = listOf(
            AppTarget(version = "26.12.1", versionCode = 530, description = FLASHSCORE_SOURCE_NOTE),
        )
    )

    // Verified 2026-09-18 against OneFootball 15.142.0 (versionCode 1044958885) from APKMirror.
    // The app code is obfuscated; all ads run through Google Mobile Ads
    // (com.google.android.gms.ads), so the "Disable ads" patch hooks that stable library
    // surface (initialize, every load/loadAd and the app-open preloader). No premium tier
    // was found in the readable code - the patch targets ads only.
    // Verified 2026-10-07 against 15.145.0 (versionCode 1044999406, APKMirror): Disable ads
    // applies unchanged; OneFootballSmokeTest passes.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-17: updated to version 15.146.0 (versionCode 1045009496, APKMirror bundle arm64-v8a +
    // armeabi-v7a, merged). Signer CN=Appsolute, OU=SD, SHA-256 5099231f...56ab (the same cert as the
    // 15.145.0 file), with a Play source stamp. Every GMA anchor is unchanged and unique.
    // 15.142.0 and 15.145.0 dropped (latest verified version only). Smoke-tested and CLI
    // decompile-checked (all 27 GMA hooks, nothing dropped). Emulator 2026-10-17: not usable.
    // Stock and patched both crash at start in native code (JuceInvocationHandler, the same pc)
    // under ARM translation, so ads and push were not checked at runtime. Airship registered a
    // channel on both re-signed builds; whether Firebase push needs Spoof signature is still open.
    // (Superseded 2026-10-23: 15.147.0 starts fine on the emulator, stock and patched; see below.)
    val COMPATIBILITY_ONEFOOTBALL = Compatibility(
        name = "OneFootball",
        packageName = "de.motain.iliga",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C853,
        signatures = setOf("5099231f83f0f6d011f15287f37fe37b6392f97b9908f6f44ea6cb86d44356ab"), // CN=Appsolute, OU=SD
        // 2026-12-20 (15.155.0, no target change): new Disable rating prompts (ShowReviewReminder.onStart returns at once),
        // Hide main tabs (build-time options; gotos over the chosen tab blocks in
        // BottomNavigationConfiguratorImpl.showDefaultBottomNavigation, a saved hidden tab falls back to HOME in
        // OnefootballActivity.getBottomNavigationActiveTab), Default match tab (a null or OVERVIEW page type in
        // Activities$MatchOverview.newIntent becomes the chosen one, so notifications and links that name Overview
        // also open it) and Clean shared links (utm_* parameters dropped from match, video and deep-link shares).
        // Hide main tabs only acts on the native bar: with the server flag flutter_bottom_navigation on, the Flutter
        // container is used instead. Start tab not built: the launcher, not getBottomNavigationActiveTab, picks the
        // first screen. Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched
        // comparison pass (Clean shared links fixed to clean both match-link builds, bundle 1c9660e5). Emulator: native bar
        // live, TV tab gone, matches open on Line-up, no crash.
        targets = listOf(
            // 2026-10-23: updated to version 15.147.0 (versionCode 1045019512; APKMirror bundle,
            // every ABI; signer CN=Appsolute OU=SD, cert SHA-256
            // 5099231f83f0f6d011f15287f37fe37b6392f97b9908f6f44ea6cb86d44356ab, confirmed by APKPure).
            // All GMA load/init hooks are unchanged (dexindex diff vs 15.146.0) and
            // OneFootballSmokeTest passes; 15.146.0 dropped (latest verified version only).
            // Emulator (stock control): no crash; the Home banner ad and all GMA traffic are gone.
            // The in-feed "Ad Break" slot (home and match page) stayed as an empty skeleton box.
            // 2026-10-24: Disable ads also (1) makes both native ad component parsers
            // (AdvertisingComponentParser / AdvertisingPlaceholderComponentParser.parse) return
            // null, so ComponentParserRegistry leaves those components out (anchors: parse shape
            // (String, I, ComponentModel, protobuf Any) -> ComponentModel plus the generated
            // Ads$AdComponentProperties / Ads$PlaceholderAdComponentProperties parseFrom call), and
            // (2) answers the Flutter getAdData / getOMPAdData bridge calls with the app's own
            // result.error("Ad Blocked") at once (handle(MethodCall, Result)V holding the channel
            // method name), so Dart no longer waits on a load that never ends. OneFootballSmokeTest
            // asserts both; CLI (no -f) Applied, 32 methods changed and all intended (decompile).
            // Emulator vs stock: no crash, no Google ad traffic, match page ad slots gone with no
            // gap, Home banner gone. Known limit: the Home feed's "Ad Break" card keeps its grey
            // skeleton. It is a Dart-only placeholder (feed fetched and decorated in Dart; stock
            // shows the same skeleton on any no-fill) and no native lever removes it. Other Dart
            // feeds (e.g. a competition News feed) were not rechecked and likely behave the same.
            // 2026-11-03: updated to version 15.148.0 (versionCode 1045029590; owner-supplied
            // APKCube .apks merged, arm64-v8a; same signer CN=Appsolute OU=SD, 5099231f...56ab).
            // Disable ads applies unchanged: every GMA hook, both ad component parsers and both
            // Flutter bridge handlers still match. OneFootballSmokeTest passes; CLI (no -f)
            // Applied and the changed methods decompile as intended. 15.147.0 dropped (latest
            // verified version only). 2026-11-03 emulator: stock and patched both hit a splash ANR under emulator load (not the patch); no crash.
            // 2026-11-11: updated to version 15.150.0 (versionCode 1045049820; Google Play, arm64-v8a
            // split bundle merged; signer CN=Appsolute OU=SD, cert SHA-256 5099231f...56ab, matches).
            // R8 renamed the protobuf Any class (com.google.protobuf.Any -> Lkq0;) that both ad
            // component parsers take as their fourth parameter, so those two fingerprints now
            // accept any object type there (the rest of the parse shape and the generated
            // Ads$...ComponentProperties.parseFrom call are unchanged); both match uniquely again.
            // The getAdData / getOMPAdData handlers are unchanged. The Google Mobile Ads SDK is not:
            // 15.150.0 ships it R8-compacted (84 classes against 661): InterstitialAd, RewardedAd,
            // AppOpenAd and AdLoader are renamed, AppOpenAdPreloader is gone, and MobileAds.initialize /
            // openDebugMenu are renamed (a / b). Disable ads is reworked on stable anchors: the shared
            // Flutter google_mobile_ads plugin hook (all eight concrete loads report NO_FILL), every MobileAds
            // static void neutered (no names required; a static void taking Context must exist), and the
            // native loads found by signature (void taking an AdRequest / AdManagerAdRequest inside
            // com.google.android.gms.ads, static void (Context, String, request, ...) anywhere; the
            // BaseAdView and AdManagerAdView loadAd are required). Smoke test passes; CLI (no -f)
            // Applied, 24 classes changed, MobileAds / BaseAdView / AdLoader disassembled (apkanalyzer).
            // 15.148.0 dropped (latest verified version only). Not run on an emulator.
            // 2026-11-14: added "Disable telemetry" and "Hide betting content" (default off) on 15.150.0.
            // Telemetry anchors: PreferencesImpl.isTrackingOptedOut() forced true (silences the Adjust
            // and Firebase destinations of TrackingImpl and opts RudderStack out); the Adjust public
            // statics that send data (trackEvent, trackAdRevenue, ..., onResume/onPause, setPushToken,
            // setReferrer, processDeeplink, enable) return early while the listener-taking ones stay,
            // and initSdk calls Adjust.disable() first, because a never-initialised Adjust queues
            // getAdid / getAttribution callbacks and never answers them; comScore Analytics.start();
            // the Firebase manifest switches (Analytics, Crashlytics, Sessions, Performance) in
            // bytecode; the three Flutter tracking channels (logEvent, trackXpaEvent,
            // trackMatchesStreamFilterEvent) answer success(0) like stock; Facebook App Events (the
            // core logEvent by shape (String, Double, Bundle, Z, UUID) plus "app_events_killswitch",
            // and the App Events enqueue, a second layer behind it, by "fb_mobile_activate_app"). Push (FCM,
            // Airship, firebase_core) is untouched. Known gaps: the native Avo Inspector calls, Airship
            // custom events (left alone for push), the Facebook activateApp / publishInstall path
            // (not hooked; auto-logging is already off in the manifest), and the native odds poll (DefaultBettingRepository), which the betting patch
            // does not stop. Betting: the "betting_card_enabled" and "legacy_betting_card_enabled"
            // flags read off through AllRemoteFeatureFlags.getFeatureFlagValueByFeatureFlagKeyAsString
            // (Flutter) and AbstractFeatureFlag.getValue (native); the visible effect is unproven at
            // runtime. Runtime NOT_RUN (owner declined emulator run 2026-11-14).
            // 2026-11-18: updated to version 15.151.0 (versionCode 1045059947, same signer).
            // 2026-11-25: updated to version 15.152.0 (versionCode 1045068677; Google Play, arm64-v8a
            // split bundle merged; signer CN=Appsolute OU=SD, cert SHA-256 5099231f...56ab, matches).
            // Disable ads, Disable telemetry and Hide betting content apply with no patch code change (smoke test plus a per-class stock-vs-patched apkanalyzer diff of the 45 changed classes);
            // 15.151.0 dropped (latest verified version only). Runtime NOT_RUN.
            // 2026-12-07: updated to 15.153.1 (1045087335, Play arm64-v8a, same signer). OneFootballSmokeTest passed;
            // CLI without -f applied Disable ads, Disable telemetry and Hide betting content; runtime NOT_RUN.
            // 2026-12-17: updated to 15.155.0 (1045100638, Play arm64-v8a, same signer), no patch code change. OneFootballSmokeTest
            // (both tests) PASS, FingerprintProbe 14/14 OK-unique, CLI 2.7.0 without -f applied all four patches; full comparison: 99 methods
            // changed, all intended (GMA/Flutter ad loads and parsers, Adjust/comScore/Facebook/Firebase/Flutter tracking handlers, betting flags,
            // Exact times redirects), manifest unchanged, only the baseline profiles differ. Runtime NOT_RUN.
            AppTarget(version = "15.155.0", versionCode = 1045100638)
        )
    )

    // Verified 2026-09-18 against net.osmand 5.4.5 (versionCode 5405) from APKMirror.
    // Not obfuscated: InAppPurchaseHelper.isPurchased(String) walks the purchase list and
    // InAppPurchaseHelperImpl answers the cached local entitlement getters. applyPurchases()
    // derives the OSMAND_PRO_PURCHASED / OSMAND_MAPS_PURCHASED / LIVE_UPDATES_PURCHASED
    // settings from those same getters, so forcing them also stops the writer resetting them.
    // Verified 2026-10-07 against 5.4.9 (versionCode 5409, APKPure XAPK merged): all patches
    // apply unchanged; OsmAndSmokeTest passes.
    // Verified 2026-10-13 against 5.4.10 (versionCode 5410; same signing certificate as 5.4.9):
    // OsmAndSmokeTest passes unchanged (commit 4884eb6).
    // 2026-10-19: the entitlement getter lookups are now required (a missing one fails the patch).
    // 2026-10-19: older targets 5.4.5, 5.4.9 dropped (latest version only, owner).
    // 2026-10-24: updated to version 5.4.11 (versionCode 5411; APKPure XAPK merged, arm64-v8a
    // only; signer CN=Victor Shcherb, cert SHA-256 d192f4ff...5bed27, matches the expected
    // developer cert). isPurchased and the five InAppPurchaseHelperImpl getters are unchanged
    // (dexindex). Enable Premium now also forces InAppPurchaseUtils.isAndroidAutoAvailable(
    // OsmandApplication) true (GitHub #79): it is a separate gate, true only for 10 days after
    // install/update and then only for developer/paid builds or saved *_PURCHASED settings
    // (filled after an inventory cycle), so Android Auto showed RequestPurchaseScreen. Callers:
    // NavigationSession.onCreateScreen/onPurchaseDone, IntentHelper.parseContentIntent,
    // MapViewWithLayers.setupRenderingView. Kept (not obfuscated) name, mandatory lookup.
    // Android Auto lists sideloaded apps only with its "Unknown sources" developer setting on.
    // OsmAndSmokeTest passes; CLI (no -f) Applied, the 7 forced methods decompile-verified (no
    // other method changed). Emulator vs stock: starts, Free-version banner gone, Weather
    // unlocked. Android Auto not runtime-tested (needs a head unit), bytecode only. 5.4.10
    // dropped (latest version only).
    val COMPATIBILITY_OSMAND = Compatibility(
        name = "OsmAnd",
        packageName = "net.osmand",
        apkFileType = ApkFileType.APKM, // bundle-only on APKMirror and APKPure (checked 2026-10-07)
        appIconColor = 0x7CB342,
        signatures = setOf("d192f4fffff2fae37f2821e4ca44f4cbe2483e7ffa24a8472043f685dd5bed27"), // CN=Victor Shcherb, OU=OsmAnd
        targets = listOf(
            AppTarget(version = "5.4.11", versionCode = 5411)
        )
    )

    // Verified 2026-09-19 against com.jetappfactory.jetaudio 13.1.2 (versionCode 261320)
    // from APKMirror. Purchase state lives in one obfuscated class (default-package "uy",
    // compiled from JInAppInfo.java) holding per-plugin static booleans. The class is
    // located by its unique inline literal (IAB: QueryInventory info: ...) instead of its rotating
    // name. Leaf boolean getters (no args or a Context) are forced true; the compound
    // getters and the inverted upsell check OR those leaves and flip by themselves.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    val COMPATIBILITY_JETAUDIO = Compatibility(
        name = "jetAudio",
        packageName = "com.jetappfactory.jetaudio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF6D00,
        signatures = setOf("6bd7d17bd3553400ef40222f4a7cd4cee0c0b276e97e3ce831baa7f1d0b71b4b"), // CN=JetAudio Team, O=JetAppFactory
        // 2026-11-03: updated to 13.2.0 (versionCode 261370, Play build via gplaydl, same
        // signer), Enable Pro applies unchanged; smoke + CLI without -f.
        // 2026-11-03 emulator: two patched cold starts reach the main screen, no crash.
        targets = listOf(AppTarget(version = "13.2.0", versionCode = 261370))
    )

    // Verified 2026-09-27 against com.futbin 27.02 (versionCode 7002, user-supplied
    // APKPure APK). The app code is obfuscated, but all ads run through Google Mobile
    // Ads (the app's own `x.cv3` ad manager only calls the GMA surface, and the Nimbus
    // mediation SDK renders AdMob through it), so the "Disable ads" patch hooks that
    // stable library surface (initialize, every load/loadAd and the app-open
    // preloader). Futbin+ premium is account-linked (Play purchase is linked to the
    // Futbin account server-side), so premium is out of reach - ads only.
    // 2026-10-13: the "27.5" (versionCode 7005) target added 2026-10-07 was REMOVED. That APK
    // (Aptoide user store "superpocket") is a rebuilt repack, not a Futbin release: signed by
    // CN=Jx Clarynx (cert SHA-256 bd6515d3...fc6b) instead of FUTBIN (1cf7ff75...e904), with
    // an injected classes7.dex whose exported launcher activity fetches remote JSON, collects
    // device/carrier info and shows WebView overlays (adware). Genuine releases are numbered
    // 27.05, 27.06; check the FUTBIN signer before using any Futbin APK.
    // 2026-10-14 re-verified on genuine builds (signer O=FUTBIN, 1cf7ff75...e904): 27.02 (7002),
    // 27.05 (7005), 27.06 (7006). The "only GMA" claim above was wrong. Nimbus also renders through
    // its own Moloco/Mintegral/Vungle demand: the GAM controller falls back to a Nimbus interstitial
    // when it has no GAM one. The squad builder shows an Anzu video panel that only premium hides.
    // GMA-only hooks also left in-list ad slots visible (empty). "Disable ads" now forces the app's
    // isAdAllowed preference ("preferences.ad.allowed.key") to false, so every placement hides
    // itself and the SDKs are never started. It also no-ops, by log-line prefix (R8 names rotate:
    // x.cv3 -> x.nk4), the FbApplication GAM/Nimbus init ("Ad Log -> int GAM"), the GAM
    // interstitial show, Nimbus init and its interstitial/bottom/in-feed requests. It forces the
    // premium branch of the Anzu init ("Ad Log -> init Anzu") and keeps the GMA hooks. Every hook is
    // mandatory. The app calls no MobileAds static besides initialize. Smoke test and CLI
    // disassembly pass on all three. Emulator 2026-10-14 (27.06, 2 GB and 4 GB AVDs): the patched
    // app starts and stays up with no crash; the stock app logs "Initialized AdMob" and the patched
    // app starts no ad SDK. Neither stock nor patched gets past the first GlobalActivity screen on
    // this emulator (pause timeout on stock too), so the screens with ads, the squad-builder panel
    // and interstitials were NOT checked at runtime. Only 27.06 is supported now (owner request).
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-17: updated to version 27.08 (versionCode 7008, APKPure single universal APK; not on
    // APKMirror). Signer O=FUTBIN, 1cf7ff75...e904 (genuine, no injected dex or new components).
    // Every anchor is unchanged and unique (R8 renames only: nk4->bt4, tm7->rz7, jw8->tb9); the new
    // Club Import screens add no ad paths. 27.06 dropped (latest verified version only).
    // Smoke-tested and CLI decompile-checked on 27.08 (every hook, nothing dropped). Not runtime-
    // tested, same as 27.06: on the emulator the app doesn't get past its first screen.
    // 2026-11-04: updated to version 27.10 (versionCode 7010; Play base APK with all four ABIs,
    // signer O=FUTBIN 1cf7ff75...e904). Disable ads applies unchanged (owner: keep the current
    // patches); FutbinSmokeTest green and CLI without -f applied it.
    // 2026-11-07: updated to 27.11 (Play build via gplaydl, versionCode 7011, same O=FUTBIN signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start to the comment-rules
    // agreement, no crash log; the main screen (where the FUTBIN signer check sits) was not reached.
    // 2026-11-11: updated to 27.13 (Play build via gplaydl, versionCode 7013, same O=FUTBIN signer
    // 1cf7ff75...e904). The Nimbus in-feed wrapper (log line "GAM -> Nimbus -> In-Feed
    // loadInFeedBanner") is gone; the in-feed manager now calls a (view, callback)Z Nimbus request
    // that builds the "in_feed_300_250_banner" request, so the hook anchors on that placement string
    // and forces false (the caller then reports "Nimbus not initialized"). All other anchors are
    // unchanged. Smoke test and CLI without -f verified on 27.13.
    val COMPATIBILITY_FUTBIN = Compatibility(
        name = "Futbin",
        packageName = "com.futbin",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x26A69A,
        signatures = setOf("1cf7ff75f2e364c2e671321af98f86d35979fe8f3575da508b90d530df75e904"), // CN=Dirk Duncan, O=FUTBIN
        // 2026-11-18: updated to version 27.14 (versionCode 7014, same O=FUTBIN signer).
        // 2026-11-22: updated to version 27.15 (versionCode 7015, same signer). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed. Runtime not run.
        // 2026-11-25: updated to version 27.17 (versionCode 7017, Play via gplaydl, same signer). no patch code changed (only R8 names rotated, anchors are strings and shapes); smoke test passed; CLI 2.1.1 without -f applied Disable ads. Runtime not run.
        // 2026-12-07: updated to 27.18 (7018, Play arm64-v8a, same signer). 27.18 moved the Nimbus in-feed
        // anchor into the request builder and replaced the Anzu premium branch with AnzuAds.isInitialized();
        // both fingerprints were re-anchored. FutbinSmokeTest passed; CLI without -f applied Disable ads; runtime NOT_RUN.
        // 2026-12-10: updated to 27.19 (7019, Play arm64-v8a, same signer); no patch code changed
        // (anchors are strings/shapes). FutbinSmokeTest passed; CLI without -f applied Disable ads
        // (output 23E3308EE413A00A3247CDF41FE76709D242BA9A16D9A73458D5645000F0AA60); independent
        // apply byte-identical, 35 intended methods. Runtime NOT_RUN.
        // 2026-12-15: added Disable telemetry: forceFirebaseManifestSwitches (Analytics deactivated TRUE + ad ID
        // FALSE, Crashlytics arbiter getter false; Sessions/Performance absent), anchored on the Firebase key
        // strings and the arbiter log line, plus the app's comScore starter (publisher ID "7161055" with
        // Analytics.getConfiguration and Analytics.start calls) returning at once. OneSignal untouched.
        // FutbinSmokeTest asserts the forced reads and the starter (stock body behind the return); FingerprintProbe
        // (8 OK-unique), CLI without -f and the full stock-vs-patched comparison (4 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-17 updated to 27.20 (7020): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 39 intended ad and telemetry hooks only. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "27.20", versionCode = 7020))
    )

    // Verified 2026-09-27 against com.pocketcolorwheel.PCW 3.26 (versionCode 57,
    // user-supplied APKPure APK). The free app has no premium gate: no billing client,
    // no license checks and no references to the separate Pro package - it monetizes
    // purely through Google Mobile Ads initialized from `ApplicationClass.onCreate`.
    // The "Disable ads" patch hooks that stable library surface (initialize, every
    // load/loadAd and the app-open preloader). The Pro app
    // (com.pocketcolorwheelpro.pro) is a standalone paid listing that mirrors do not
    // serve, so there is nothing to verify against it.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-12-03: updated to version 3.27 (versionCode 58, Play split set merged; signer is Play app signing, same
    // cert hash as before). Disable ads has no Fingerprint objects: every GMA library class and method it hooks is
    // unchanged by dexindex diff, and the smoke test passed on 3.27. No new ad, telemetry or billing SDK; Firebase,
    // Google Analytics and UMP were already there; UMP consent is left alone. Runtime not run.
    // 2026-12-03: added Disable telemetry (Firebase Analytics + ad id via forceFirebaseManifestSwitches, keyed on the SDK's
    // manifest-flag strings, so R8 renames don't matter): 1 deactivated reader and 2 ad-id readers forced. The only telemetry SDK:
    // no Crashlytics, Sessions, Performance, Sentry, AppsFlyer, Facebook, Adjust etc. strings; the helper fails the patch if
    // Crashlytics, Sessions or Performance appears (requireAbsent guards only those). Smoke test (fresh) and CLI without -f
    // verified; whole-APK method diff: 31 changed methods (28 ads, 3 telemetry), all intended; runtime not run.
    val COMPATIBILITY_PCW = Compatibility(
        name = "Pocket Color Wheel",
        packageName = "com.pocketcolorwheel.PCW",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9C27B0,
        signatures = setOf("fb2ba2a7e820705bd774b02f9c34b36a51bb6d0ebdbc81ff2d67b97ad39fd46c"), // Google Play app signing key
        targets = listOf(AppTarget(version = "3.27", versionCode = 58))
    )

    // Checked 2026-11-13 against com.camerasideas.trimmer 1.722.1225 (versionCode 1225, Google
    // Play arm64-v8a split set merged; signer CN=CameraIdeas, cert SHA-256 0920a104...8d74).
    // The app was dropped on 2026-10-09 (issue #44) because every re-signed build was SIGKILLed
    // by a native signature/anti-debug gate. morphe-patcher's rawResourcePatch can rewrite a
    // native library, so that blocker is now handled in-patch.
    //   - Disable native signature check (rawResourcePatch): libisvideoengine.so verifies the
    //     signing certificate and checks for a debugger at load time and calls
    //     kill(getpid(), SIGKILL) when either fails. The single "mov w1, #9; bl kill@plt" call
    //     (unique in the library) is replaced with a NOP, so the gate returns 1 instead of
    //     killing the process. Only the arm64 library is patched (see the 2026-11-26 note).
    //   - Enable Premium: client-side. store/billing/d.d(Context)Z reads the "SubscribePro" /
    //     "com.camerasideas.trimmer.vip" preferences, User.expireType and the fup/redeem package
    //     flags; 82 call sites use it (editor gates, export watermark, template locks, ads). It
    //     returns true now. Server-side Pro services (cloud/AI) can still be refused by InShot.
    //   - Disable ads: the app mediates through AppLovin MAX (all formats; the Unity/IronSource/
    //     Vungle/Mintegral/Pangle/InMobi classes are MAX adapters) and also loads Google Mobile
    //     Ads directly through its own banner/interstitial/rewarded wrappers. The app's placement
    //     switch (mobileads/a, boolean(String), the path a Pro user takes) is forced false, and
    //     the GMA + MAX load/show entry points are neutered with MAX views kept GONE.
    //   - Disable telemetry: Firebase Analytics (two app emitters reach the Analytics collector)
    //     and Crashlytics (59 recordException call sites plus automatic capture); both emitters
    //     return at once, every public void FirebaseCrashlytics method is a no-op, and the
    //     manifest collection switches are forced off. Firebase Messaging is not used. Tencent
    //     xlog is local logging (no upload path), and the bundled libapminsighta/b.so are not
    //     referenced by any dex class.
    // Smoke-tested and bytecode-verified; the native kill site is asserted in the emitted APK.
    // NOT run on a device.
    // 2026-11-25: updated to version 1.730.1226 (versionCode 1226; Google Play arm64-v8a merge,
    // same signer). All four patches' anchors re-verified by YouCutSmokeTest, including the single
    // "mov w1, #9; bl kill" site in libisvideoengine.so. The Pro gate moved from store/billing/d
    // to store/billing/c (same d(Context)Z, 82 callers); the Disable ads anchor now matches any
    // static boolean(Context) in the billing package instead of the class name.
    // 2026-11-26 (#190): multi-ABI APKs (APKMirror bundle with armeabi-v7a copies) are now
    // accepted; only the arm64 library is patched and the v7a copy is left as is (a 64-bit device
    // never loads it). 32-bit-only devices are unsupported. Runtime NOT_RUN; the multi-ABI case
    // is verified with a synthetic APK (arm64 base + dummy v7a entry), not the real APKMirror bundle.
    val COMPATIBILITY_YOUCUT = Compatibility(
        name = "YouCut",
        packageName = "com.camerasideas.trimmer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE91E63,
        signatures = setOf("0920a10484a7528eb20e8662b91c01f7263cbf725a06dc507c99e3267eb38d74"),
        targets = listOf(AppTarget(version = "1.730.1226", versionCode = 1226))
    )

    // Verified 2026-10-06 against com.flyersoft.moonreader 10.7 (versionCode 1007000,
    // universal APK from APKPure). All ads run through the app's own unobfuscated ad
    // manager com.flyersoft.components.MrAd, whose private static no-arg boolean
    // disableAds() gates every ad path: the MrAd constructor returns before
    // initializing the ad SDK (AdMob + Facebook Audience Network) when it is true,
    // and the interstitial/exit/rewarded show paths consult it first. MrAd is the
    // only app class that touches the ad SDK, so forcing that one consumer true
    // disables banner, interstitial, exit and native ads. isProVersion only
    // distinguishes the separate paid Pro listing (backup suffixes .mrpro/.mrstd).
    // (The 2026-10-06 note "no in-app premium gate; ads-only" was wrong: see 2026-12-15.)
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-25: updated to version 10.8 (versionCode 1008000; APKPure XAPK merged, same signer);
    // MoonReaderSmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-12-15: added Enable Premium on the same 10.8 APK. The free app has an in-app Pro
    // subscription: static A.isPro() (isProVersion || subscribeAdFree, the latter saved on the
    // device by ActivityMain.saveSubscribeResult) is the only Pro gate, with 40 callers, and every
    // A.showBuyDialog caller checks it first. The patch forces isPro() true (anchor: kept class
    // com.flyersoft.tools.A + name isPro, static ()Z); the isProVersion field and its 8 readers
    // (backup suffixes, file names, wording) stay stock. Moon+ bundles no analytics or crash SDK
    // (only the ad SDK's internal measurement proxy), so there is no Disable telemetry.
    // MoonReaderSmokeTest and the real matcher verified; CLI 2.7.0 without -f applied it and the full comparison
    // shows only A.isPro changed (no isProVersion reader touched). Runtime NOT_RUN.
    // 2026-12-15: the fixture is now the Google Play arm64-v8a build of 10.8 (sha256 a738dbf4...6596, same signer;
    // the old APKPure XAPK was armeabi-v7a only); MoonReaderSmokeTest and the real matcher (2/2 OK-unique) pass on it.
    // 2026-12-20 (10.8): Disable ads step 2: MobileAdsInitProvider.attachInfo only calls super and returns, so the ad
    // SDK no longer starts at launch. MoonReaderSmokeTest PASS; FingerprintProbe 3/3 OK-unique; CLI without -f + full
    // comparison (2 methods). Runtime stock vs patched: launch, rotation, background, no crash. Telemetry: still no
    // analytics or crash SDK.
    val COMPATIBILITY_MOONREADER = Compatibility(
        name = "Moon+ Reader",
        packageName = "com.flyersoft.moonreader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x283593,
        signatures = setOf("5ac646ebc68017e4cc582b11b1c2ae5d29b15d9b0ac3a54fc60972417b41c9ad"), // CN=Seany Zhou
        targets = listOf(AppTarget(version = "10.8", versionCode = 1008000))
    )

    // Verified 2026-10-10 against com.foobnix.pdf.reader 9.4.20 (versionCode 7175) from APKPure.
    // No PairIP and no billing library in the free app. Ads are Google Mobile Ads, gated by
    // AppsConfig.isShowAdsInApp(Context) (MobileAds init, interstitial/banner/reward checks) and
    // ADS.isRewardActivated() (the interstitial, banner and reward show paths). The Pro build is a
    // separate paid listing, so this patch is ads-only.
    // 2026-11-04: updated to version 10.0.22 (versionCode 7536; Play download via gplaydl, a single
    // arm64 APK, same CN=Ivan Ivanenko signer). 10.0 is R8-obfuscated (AppsConfig/ADS renamed and
    // merged, the GMA public API renamed, the banner path gone), so the gates are found by their
    // log lines: isShowAdsInApp is the (Context)Z logging "no-ads old device..." before its Pro app
    // package check "com.foobnix.pro.pdf.reader" (it gates MobileAds init in LibreraApp.onCreate and every rewarded
    // and interstitial load in AdsFragmentActivity.onResume), and every ()Z logging
    // "isRewardActivated" is forced true (ADS's own, now static, plus the copy R8 inlined into
    // AdsFragmentActivity). LibreraSmokeTest asserts both; CLI without -f applies it. Not
    // runtime-tested.
    val COMPATIBILITY_LIBRERA = Compatibility(
        name = "Librera",
        packageName = "com.foobnix.pdf.reader",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        signatures = setOf("cdf4e1c31c41a55ed72896bf443ce56d50fb34bb933e3189b3ddc2609c90d8f9"), // CN=Ivan Ivanenko
        // 2026-11-11: updated to 10.0.31 (versionCode 7572): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-25: updated to version 10.1.18 (versionCode 7688, Play via gplaydl, arm64 APK): signer unchanged
        // (CN=Ivan Ivanenko). dexindex scan vs 10.0.35: "no-ads old device" still one (Context)Z, the
        // "isRewardActivated" ()Z still two (obfuscated names rotated; the isShowAdsInApp body differs only
        // in branch polarity); LibreraSmokeTest passed, CLI patch without -f applied and the three changed
        // methods were disassembled (apkanalyzer). Not runtime-tested.
        // 2026-12-03: updated to version 10.2.23 (versionCode 7796, Play, arm64 APK, same signer). Both fingerprints
        // were renamed by R8 only (bodies identical): "no-ads old device" OK-unique on the real matcher, "isRewardActivated"
        // two matches as designed (ADS copy + the copy inlined into AdsFragmentActivity). No new ad, billing or
        // telemetry SDK (dexindex xrefs). Smoke test; runtime not run.
        // 2026-12-13: updated to 10.2.39 (7860, Play arm64, same signer). The ad gate now takes a ContextWrapper (e8.b),
        // so IsShowAdsInApp matches its parameter by the android.content.Context prefix. LibreraSmokeTest, FingerprintProbe
        // (IsShowAdsInApp OK-unique, IsRewardActivated two matches by design), CLI without -f and a full stock-vs-patched
        // comparison (3 methods changed, no new ad or analytics SDK, resources identical) verified; runtime NOT_RUN.
        // 2026-12-17 updated to 10.2.51 (7908): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 3 intended ad hooks only. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "10.2.51", versionCode = 7908))
    )

    // Verified 2026-10-10 against com.alarmclock.xtreme.free 26.06.0 (versionCode 70004221) from
    // APKPure. Split base (requiredSplitTypes), so the bundle is APKM. No PairIP. The ad-free
    // entitlement is ShopFeature AD_FREE, read through the shop data's d(ShopFeature) check
    // (the implementation takes the "feature" argument and returns Z). Ad SDKs: GMS ads, Vungle,
    // Facebook Audience Network and Unity Ads. Only the AD_FREE entitlement is forced true, so the
    // paid all-in-one and other shop features are not unlocked.
    // Re-anchored 2026-10-19 on 26.06.0 (AlarmClockSmokeTest + CLI disassembly): the entitlement
    // check is the concrete (ShopFeature)Z holding "feature" that is the only implementation of
    // its interface method (l9.d implementing in7.d, 35 call sites); the three
    // sd0$a.a(ShopFeature) candidates share an interface with 3 implementations and are
    // excluded. No method name is pinned (the d(ShopFeature) name above is the R8 name).
    val COMPATIBILITY_ALARMCLOCK = Compatibility(
        name = "Alarm Clock Xtreme",
        packageName = "com.alarmclock.xtreme.free",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF44336,
        signatures = setOf("7638e4e83b50c513ec1eb886301a451b6f0751cf470ec9921e916a6818203359"), // CN=Irene Duke
        targets = listOf(AppTarget(version = "26.06.0", versionCode = 70004221))
    )

    // Verified 2026-10-14 against com.appgenix.bizcal 2.55.7 (versionCode 255702): owner-supplied
    // apkcube bundle, base and every split signed by the developer (CN=Michael Kopplin, O=Mikado
    // Software, SHA-256 53d3dc3f...) with a Google Play source stamp, merged with APKEditor. Only
    // distributed as a split bundle, so APKM. No PairIP, LVL or Play Integrity; app code readable.
    // Disable ads: AdsUtil.showAdsForUser(Context) and showAdsAccordingToFirebase(Context) (the
    // "ads or Pro" dialog flag) forced false, plus the FairBid backstop in StoreUtil
    // (initializeMobileAds / preloadInterstitialAd / showInterstitialAd, pinned by their FairBid and
    // Interstitial calls) and the Facebook AudienceNetworkContentProvider.onCreate.
    // Disable telemetry: Fyber's crash-handler provider, the two PushNotificationsUtil promo-push
    // methods, FirebaseAnalytics.logEvent/setUserId/setUserProperty, AppMeasurementSdk.logEvent, the
    // Crashlytics reporting API plus its collection arbiter (found by its pref key), and the
    // firebase_analytics_collection_deactivated manifest switch; Firebase init and Remote Config
    // are left running. Unlock Pro (owner-supplied reference
    // o0b/morphe-patches): SettingsHelper$ProStatus.getCompleteProStatus / getForceProStatus
    // forced true, which every ProUtil feature gate reads first; billing is untouched.
    // Emulator 2026-10-14 (2.55.7, all three patches): no crash, no ads or ads-or-Pro dialog, no Go
    // Pro drawer item, location autocomplete unlocked, events persist across views/rotation/restart;
    // Firebase logs "App measurement deactivated via the manifest".
    // Rule 12, 2026-10-19 (CLI, no -f, default set = Disable ads + Disable telemetry + Unlock Pro,
    // all Applied; aapt2 dump resources stock vs patched, PUBLIC flags ignored): no entry lost, no
    // control character or string_0x name. Changes: the literal surrounding quotes go from the
    // German (de) gopro_simple_review_1..4_quote testimonials and from the hu/sv string_in_quotes
    // "%1$s" (cosmetic; the Go Pro screen is behind Unlock Pro anyway); 10 date-picker
    // multipliers (string/circle_radius_multiplier, *_radius_multiplier_*, text_size_multiplier_*,
    // ...) come back as the same text typed as strings instead of floats (getString returns the
    // same text); dimen go_pro_activity_premium_batch_50_width sw720dp 274.921875dp ->
    // 274.914062dp (float precision); the case-twin ids detail_Lunar_event_times /
    // detail_lunar_event_times become id_0x7f0a02eb / id_0x7f0a0324 (same IDs; the names appear
    // in the dex only in the string pool with the other R.id names; not checked further).
    // 2026-10-25: updated to version 2.55.8 (versionCode 255800; APKPure XAPK merged, same signer);
    // BusinessCalendarSmokeTest passes on patcher 2.0.0; anchors unchanged. The emulator and rule 12
    // checks above were run on 2.55.7 only.
    // 2026-11-12: updated to version 2.56.0 (versionCode 256001; same signer). All 13 fingerprints
    // are OK-unique on the real matcher and BusinessCalendarSmokeTest passes; bytecode only.
    val COMPATIBILITY_BUSINESSCALENDAR = Compatibility(
        name = "Business Calendar 2",
        packageName = "com.appgenix.bizcal",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688,
        signatures = setOf("53d3dc3f50ea8256ea27768bc0c6c24d44c1dcf8b478fa08496a721658a21a8f"), // CN=Michael Kopplin, O=Mikado Software
        // 2026-12-20 (2.56.0, no target change): new Disable rating prompts: StoreUtil.showRateUsDialog()Z (constant
        // true in the Play build; only caller RateUsDialogFragment.showDialog from MainActivity.onCreate) returns
        // false. Unlock Pro does not cover it. Smoke test, real matcher (new fingerprints OK-unique) and CLI apply
        // without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Emulator: launches without a crash; the prompt is date-gated.
        targets = listOf(AppTarget(version = "2.56.0", versionCode = 256001))
    )

    // Verified 2026-10-11 against app.expert.player 11.2.0 (versionCode 306) from APKPure's XAPK
    // (base + arm64 and locale splits, merged with APKEditor). Flutter app: its logic and premium
    // checks are native Dart (libapp.so), which bytecode patches cannot change. PairIP license
    // layer only (com.pairip.licensecheck; no VMRunner/SignatureCheck): Disable ads no-ops
    // LicenseClient.checkLicense(Context), which otherwise kills a non-Play install (a pre-rule
    // licence bypass the owner kept, 2026-10-19). (The earlier "No PairIP" note was wrong.)
    // Re-verified 2026-10-19 (smoke test, CLI without -f, apkanalyzer): Disable ads no longer
    // blocks MobileAds.initialize (Dart awaits its listener; the 2026-10-11 patch no-op'ed the
    // FlutterMobileAdsWrapper init thread's run()). Every google_mobile_ads plugin load (anchors:
    // the load* channel strings in onMethodCall, the onAdFailedToLoad event strings, the "Ad for
    // following adId already exists" trackAd string) reports NO_FILL to Dart through a
    // morpheFailLoad helper on the AdInstanceManager, and the GMA load entry points (BaseAdView /
    // AdManagerAdView.loadAd, AdLoader.loadAd(s), the static full-screen loads) return at once as
    // a backstop. Dart uses banner, interstitial, rewarded-interstitial and app-open ads
    // (libapp.so channel names). Not run on a device.
    // 2026-10-25: updated to version 11.3.0 (versionCode 309; APKPure XAPK merged, same signer);
    // ExpertPlayerSmokeTest passes on patcher 2.0.0 after one fix. Disable ads anchors unchanged.
    // Enable Premium (opt-in) pinned RevenueCat's EntitlementInfo by its R8 name (G5.M in 11.2.0,
    // d6.J now) and failed to match; it now finds the class by RevenueCat's toString literal
    // "EntitlementInfo(identifier='" and takes its only (String, Z isActive, ...) constructor,
    // which still forces isActive (p2) true. No R8 name is pinned any more.
    val COMPATIBILITY_EXPERTPLAYER = Compatibility(
        name = "TV Smarters Player Expert",
        packageName = "app.expert.player",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf(
            "78601372350f222eed7007cd300a115fd215dacd7b2352c5077d6db026b4168a", // Google Play app signing key (11.6.3)
            "d27f7ca42f2fa8952c535d92368d6a60c2b62e8f0af206de5768d10d488041b0", // O=IPTV, official direct build (owner-trusted 2026-12-09)
        ),
        // 2026-12-10: updated to 11.9.0 (versionCode 323) from the official
        // https://iptv-expert.app/apk redirect (single APK, 204,093,322 bytes, sha256
        // 6af4bd20...e301, arm64-v8a/armeabi-v7a/x86_64, targetSdk 36). The direct build is signed
        // O=IPTV (d27f7ca4...41b0), not the Play key; the owner trusted it on 2026-12-09, and both
        // certs stay accepted. It has no com.pairip classes, so Disable ads skips the license step
        // when the fingerprint is absent. FingerprintProbe: EntitlementInfo toString OK-unique;
        // PairIP absent. ExpertPlayerSmokeTest 2/0; CLI 2.1.1 without -f Applied both; independent
        // bytecode verification PASS (outputs byte-identical); runtime NOT_RUN.
        // 2026-12-16: Enable Premium fix on 11.9.0 (323). Forcing EntitlementInfo.isActive alone
        // does nothing for a never-purchased account because RevenueCat has no EntitlementInfo
        // entries to mark active, so EntitlementInfos' active map stayed empty. The patch now also
        // injects a synthetic active "premium" EntitlementInfo into both the all and active maps
        // from the EntitlementInfos(Map, Verification) constructor; the constructor is found by
        // shape (Map first parameter plus an isActive field read of EntitlementInfo), and the two
        // helpers are added to the toString-resolved EntitlementInfo class, so no R8 name is pinned.
        // Smoke PASS; CLI 2.7.0 without -f Applied Enable Premium; bytecode comparison PASS; runtime
        // NOT_RUN (Dart premium UI unverified).
        targets = listOf(AppTarget(version = "11.9.0", versionCode = 323))
    )

    // Verified 2026-09-29 against com.streema.simpleradio 6.2.0 (versionCode 872,

    // APKPure universal). App code is not obfuscated. Premium state is entirely local:
    // SimpleRadioBaseActivity.isPremium() returns mIabService.isInitialized() &&
    // mIabService.c(), and the IAB service (b9/j) answers c() from SharedPreferences
    // ("iab_premium" boolean OR "iab_subscription_date_end" timestamp in the future).
    // Ads run through AppLovin MAX mediation (the SDK init key is inline) plus Google
    // Mobile Ads (AdMob native/interstitial), so "Disable ads" hooks those stable
    // library surfaces (MobileAds.initialize overloads, MaxInterstitialAd loadAd/showAd).
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-13 "Disable ads" fix, smoke-tested on 6.2.0 (872) and 6.2.4 (895, split base).
    // Before: the banner hook targeted AdView, which has no loadAd, so it matched nothing and
    // banners kept loading while the patch reported Applied; AdManager interstitials (the
    // path every non-"admob" AdsExperiment bucket takes), rewarded, rewarded-interstitial,
    // app-open and MAX banner/rewarded/app-open/native loads were not hooked at all. Now every
    // listed entry point is mandatory (missing class or method = patch failure): GMA
    // BaseAdView.loadAd, AdManagerAdView.loadAd, AdLoader.loadAd/loadAds, static load() on
    // InterstitialAd, AdManagerInterstitialAd, RewardedAd, RewardedInterstitialAd, AppOpenAd;
    // MAX loadAd on MaxInterstitialAd/MaxAdView/MaxRewardedAd/MaxAppOpenAd/MaxNativeAdLoader
    // plus every MaxInterstitialAd.showAd. GMA/MAX names are unobfuscated in both versions.
    // Prebid (6.2.4 only, obfuscated) is not hooked: the app blocks on its demand future with
    // an untimed get(), and the AdManagerInterstitialAd.load no-op already stops the ad.
    // 2026-10-14 crash fix: with MobileAds.initialize a no-op (released patch too), the ads
    // manager's MobileAds.setAppVolume(0f) threw IllegalStateException on every cold start while
    // Remote Config "android_ump_enabled" was not active (fresh install), with or without Enable
    // Premium. Every concrete static void on MobileAds now returns early and
    // putPublisherFirstPartyIdEnabled answers false. New anchor for the empty native "Ad" row in
    // the station lists: the AdsExperiment Boolean stored after "android_search_nativeads_show"
    // (getter s2() on 6.2.0, x2() on 6.2.4) answers false. Smoke test (both patches, one run)
    // passes on 6.2.0 (872) and 6.2.4 (895); 6.2.4 CLI-patched without -f and disassembly
    // checked. Emulator 2026-10-14 (6.2.4, fresh installs, Disable ads alone and with Enable
    // Premium, 3-4 cold starts each incl. after UMP consent): no crash and no "must be called
    // prior" exception; no "Ad" card (stock shows it at the top of Recommended); audio plays and
    // survives background/return; no interstitial; Enable Premium hides the paywall and the
    // Premium tab. 6.2.0 dropped: only the latest verified version is supported.
    // 2026-10-14: updated to 6.3.0 (versionCode 899, merged bundle, same developer signer as
    // 6.2.4); anchors unchanged: SimpleRadioBaseActivity.isPremium, the "iab_premium" IAB service
    // (still ta/j), every listed GMA/MAX entry point and MobileAds static, and the AdsExperiment
    // Boolean after "android_search_nativeads_show" (loader s2(), getter x2() as on 6.2.4). The app
    // code differs from 6.2.4 only by renumbered lambdas and two Dagger injector classes.
    // Emulator 2026-10-14 (6.3.0, fresh installs, both patches): no crash incl. after consent, no "Ad" card,
    // no Premium tab or paywall, audio plays.
    val COMPATIBILITY_SIMPLERADIO = Compatibility(
        name = "Simple Radio",
        packageName = "com.streema.simpleradio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF6D00,
        signatures = setOf("e9dc74df7439ad7a73c7cb916b7dd5697281e0a3f6bfac93208ec7bd9f70725a"), // OU=Streema
        // 2026-11-11: updated to 6.3.1 (versionCode 901): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-12-07: updated to 6.3.2 (908, Play arm64-v8a, same signer). SimpleRadioSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-16: new Disable telemetry on 6.3.2 (same APK and signer): shared Firebase manifest-switch
        // helper on the R8-shrunk Analytics, Crashlytics, Sessions and Performance readers plus Facebook
        // App Events (FacebookSdk getAutoLogAppEventsEnabled / getAdvertiserIDCollectionEnabled false,
        // publishInstallAsync, the core logEvent by shape + kill-switch log line and the
        // "fb_mobile_activate_app" enqueue return early); AppLovin MAX untouched. SimpleRadioSmokeTest,
        // FingerprintProbe (7 OK-unique), CLI without -f and the full stock-vs-patched comparison (10
        // methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "6.3.2", versionCode = 908))
    )

    // Verified 2026-09-29 against com.Project100Pi.themusicplayer 3.2.0.0_release_2
    // (versionCode 32001, APKPure universal). Premium state is a static boolean flag
    // in an R8-obfuscated holder class (`v7/g` here) next to a list X (corrected 2026-10-19:
    // X is the owned background-pack ids "1".."5", not a purchase list): a() = all five packs
    // owned, b() = flag && a() (the combo), and 32 reads in 25 classes use the flag directly.
    // Purchases (remove_ads / combo SKUs) set the flag via c(Z);
    // a temp-ad-free resetter clears it when the trial timestamp expires. The patch
    // forces a()/b() true, neuters the resetter and seeds the flag true in <clinit>,
    // so every consumer sees premium without touching Play Billing.
    // Ads run through AppLovin MAX mediation plus Google Mobile Ads, so "Disable ads"
    // hooks those stable library surfaces (until 2026-10-19: MobileAds.initialize overloads,
    // GMA loads, MaxInterstitialAd loadAd/showAd; see below).
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-19: Enable Premium also forces every sput-boolean to the flag to true: the
    // cold-start prefs loader (run from MyApplication.onCreate) stored the "isAdFree" pref into it
    // on every launch, overwriting the <clinit> seed, and c(Z) could clear it. The prefs-loader
    // write ("isAdFree" anchor) is required. Disable ads rewritten on mandatory hooks
    // (shared/misc/ads/MaxGmaAdHooks.kt): AppLovinSdk initialize/initializeSdk (the app's
    // initializeSdk listener only enables ad preloads), GMA BaseAdView/AdManagerAdView/AdLoader
    // and full-screen static loads, MAX MaxAdView loadAd/startAutoRefresh plus the full-screen
    // MAX loadAd/showAd; MaxAdView kept GONE. GMA RewardedAd.load reports an immediate failure so
    // the remove-ads sheet's "watch a video ad" spinner ends with the app's own error toast.
    // MobileAds statics are neutralised as a guard only (the app never calls initialize).
    // Smoke-tested and CLI-verified (no -f, smali checked) on 3.2.0.0_release_2; not
    // runtime-tested.
    // 2026-10-25: updated to version 3.2.1.0_release_1 (versionCode 32101; APKPure XAPK merged,
    // same signer); PiMusicPlayerSmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-11-11: updated to version 3.2.3.0_release_1 (versionCode 32301; Play arm64 build via
    // gplaydl, same signer); anchors unchanged; PiMusicPlayerSmokeTest passes.
    // 2026-12-16: new Disable telemetry on 3.2.3.0_release_1 (same signer): the shared Firebase
    // switches for Analytics (deactivated/ad-ID reads in zzag), Crashlytics (unshrunk
    // DataCollectionArbiter, log-line search), Sessions (LocalOverrideSettings.getSessionEnabled)
    // and Performance (ConfigResolver collection reader); no other tracker in the dex.
    // PiMusicPlayerSmokeTest asserts each switch and the stock bodies; no Fingerprint declarations (matcher N/A);
    // CLI without -f and the full stock-vs-patched comparison (5 methods changed, manifest and resources
    // unchanged) verified; runtime NOT_RUN.
    val COMPATIBILITY_PIMUSICPLAYER = Compatibility(
        name = "Pi Music Player",
        packageName = "com.Project100Pi.themusicplayer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3F51B5,
        signatures = setOf("f1b56e1d0e7901712e4ed9be385a34b7a11b696c60c9f458cf804ae3cf0f8636"), // CN=100PiDevs, O=Team100Pi
        targets = listOf(AppTarget(version = "3.2.3.0_release_1", versionCode = 32301))
    )

    // Verified 2026-10-05 against com.shazam.android 16.62.0 (versionCode 1606200,
    // APKPure universal). No ad SDK, no billing client, no shields in the dex, so
    // the only patchable surface is telemetry: FirebaseAnalytics.logEvent(String,
    // Bundle) is public and concrete, and FirebaseCrashlytics is fully public
    // (isCrashlyticsCollectionEnabled/recordException/log). No premium gate exists
    // (Apple-owned free app).
    // Verified 2026-10-11 against the same build: "Open in YouTube (Music)" rows come
    // from server config (streamingproviders[]: packagename + intent:// song/artist/album
    // URIs with package=<stock>;). Every consumer reads the StreamingProvider data class
    // (R8 Hn.u), found by its unique toString string "StreamingProvider(streamingProviderId=";
    // its only constructor (obj, String x5, Z) is hooked so p3..p6 pass through the shazam
    // extension's remap(). Cross-checked against the config parser (List-returning, strings
    // "packageName(...)"/"songUri(...)"/"albumUri(...)") constructing that class. The
    // manifest's <queries> lists only the stock packages (targetSdk 36), so the patch adds
    // the Morphe packages there too. Version names carry a build suffix ("16.62.0-261001");
    // the old bare "16.62.0" target made Manager/CLI skip Shazam patches (fixed 2026-10-11).
    // 16.62.1-261006 (APKMirror bundle, merged) verified 2026-10-11: both patches' smoke
    // test + CLI without -f, and on the emulator with Morphe YouTube 21.20.405 / YT Music
    // 9.18.50 + MicroG RE the rows open the Morphe apps (START pkg=app.morphe.android.*).
    // Shazam ships as a bundle only (requiredSplitTypes base__abi,base__density).
    // 2026-10-18 (issue #62): "Spoof signature" (on by default; original cert CN=Tony Miller, O=Shazam
    // Entertainment Ltd., SHA-1 b804e188301813b5d8d47d0bb2280607c16fd8b6, from the APKMirror
    // 16.63.0-261008 bundle) fixes account sign-in on the patched app and also makes the bundled
    // Spotify Auth SDK's SpotifyNativeAuthUtil.startAuthActivity() return false, so Spotify login
    // uses the SDK's WebView page (the Spotify app rejects the re-signed caller). "GmsCore support"
    // (off; launcher SplashActivity.onCreate) for Google sign-in/FCM; it also makes the sign-in use
    // case (found by "prefkey_should_attempt_silent_sign_in" + (Context, String, Z, continuation))
    // return false when silent, so MicroG RE shows no uninvited chooser on the Library tab or the
    // login screen. Rule 12: 0 of 19,925 string values changed. Smoke + CLI (no -f) verified on
    // 16.63.0 only.
    // 2026-10-19 (issue list; smoke test, not runtime-tested): Disable telemetry also forces
    // the Crashlytics DataCollectionArbiter's no-arg boolean getters (16.63.0:
    // isAutomaticDataCollectionEnabled and its isFirebaseDataCollectionDefaultEnabled fallback,
    // found by the "firebase_crashlytics_collection_enabled" key the class reads) to false, the
    // Business Calendar approach: IdManager, the settings controller and the
    // CrashlyticsAppQualitySessionsSubscriber call the arbiter directly, so forcing only
    // FirebaseCrashlytics.isCrashlyticsCollectionEnabled (kept) never stopped collection.
    // GmsCore support no longer offers the Clone package name: the dex hard-codes the original
    // package name in behaviour checks (SplashActivity.onStart branches on
    // "com.shazam.android", and Apple's AMS kit pairs "com.shazam.android" with its
    // signing-certificate allowlist), so a clone takes broken paths.
    // 2026-10-19: older targets 16.62.1-261006, 16.62.0-261001 dropped (latest version only,
    // owner); ShazamSmokeTest ran against 16.63.0-261008 then (now 16.64.0-261015, see the target).
    // 2026-10-19 (issue #62, reporter's video): Spotify's login page no longer works in the SDK
    // 1.2.3 WebView dialog (the email step resets, Facebook lands on the account page instead of
    // redirecting with ?code=, Google refuses WebViews). Spoof signature's Spotify part now hooks
    // WebViewAuthHandler.start to open the login in a browser tab (default browser if it supports
    // Custom Tabs, else the first that does, else any browser, never com.spotify.music) through
    // the shazam extension's SpotifyBrowserLoginPatch; the manifest gains the exported
    // SpotifyRedirectReceiverActivity for shazam-spotifyoauth://spotifylogincallback, which brings
    // the SDK LoginActivity back (CLEAR_TOP|SINGLE_TOP) and hands the redirect (or a cancel when
    // the tab is closed) to the SDK's own completion listener. The WebView dialog stays as the
    // fallback when no browser exists. Smoke test + CLI (no -f, smali + manifest checked, rule 12:
    // 0 of 19,925 strings changed). Emulator (Chrome, via the shazam://spotifyconnect deep link):
    // Custom Tab on accounts.spotify.com, Back clears the tab and LoginActivity with Shazam's
    // "Connection failed" toast, an ?error= redirect clears the task back to MainActivity; no
    // crash. A real login (code exchange) was not tested: it needs a Spotify account.
    // 2026-11-27 (issue #48): "Open in Morphe YouTube apps" gained a third option, "Spotify package"
    // (empty = stock Spotify), so "Open in Spotify" can open a modified Spotify client. Spotify is one
    // of the server-config StreamingProviders (id "spotify", next to applemusic in the provider config's
    // syncable set) built through the
    // same hooked constructor, so the hook's remap() also swaps com.spotify.music (bare package or
    // `package=com.spotify.music;` in the intent URIs) when the target is installed; the Spotify auth
    // SDK, the login patch and the "Connect to Spotify" sheet item (which checks for the stock
    // package) still talk to the real Spotify. Package options are now trimmed and
    // checked in execute with a clear PatchException (the old validator made the CLI log a warning and
    // silently keep the default, and rejected a value with a stray space); one shared resolver feeds
    // the extension getters and the <queries> entries so blank values agree. Verified statically
    // (smoke test with non-default and blank options, CLI no -f); the Spotify provider strings come
    // from the server config, which was not seen at runtime, so the Spotify remap is unproven there.
    // 2026-11-28 (#48 follow-up): Manager handed one option the package twice on two lines; a value
    // that repeats one package across spaces or line breaks (no-break spaces included) now counts as
    // that package, and different values are rejected naming both (ShazamPackageOptionTest).
    // 2026-12-06: "Hide promotions" on 17.2.0-261126 hides the Apple Music and Apple Music Classical offers.
    // Each hook is found by a stable string (data class toString prefix or SharedPreferences key) and must
    // match exactly once. (1) Library card AppleMusicUpsellCardItem (R8 a10): its only builder, the card use
    // case next to "my_shazam_am_upsell_dismissed", returns null before new-instance; both callers already
    // put the latest Shazam first on null. (2) Full-screen preview offer (PreviewUpsellActivity, text from
    // the server's targeted upsell): its eligibility check (keys "preview_upsell_*") boxes false. (3) "Open
    // song in" sheet banner: the sheet state constructor (BottomSheetDefaultStreamingProviderSelectorUiModel)
    // gets null for its AppleMusicUpsellUiModel; the app buttons are untouched. (4) Apple Music Classical:
    // the song page sheet check ("apple_music_classical_upsell_dismissed_post_release") and the tooltip check
    // ("apple_music_classical_tooltip_dismissed") box false, and the home card source returns an empty list
    // before new-instance AppleMusicClassicalAnnouncement. The targeted upsell's highlightsCard and
    // playerUpNext texts are parsed but read nowhere in this build. Smoke test asserts every hook (and fails
    // without the patch). Device A/B on cleared app data (Nothing Phone 2a, Android 16, Manager 2.11.0-dev.2,
    // with the other four Shazam patches, same steps, signed out): the 3.3.0 build shows the Library card,
    // the sheet banner, the preview offer on the first preview, the Classical sheet on a classical song
    // page (search), the Classical tooltip on reopening it, and the Classical home card after a real
    // classical Shazam; the patched build shows none of them (the Library slot gets Shazam's own sign-in
    // card, the home slot the quick tile card), and its installed bytecode carries all hooks. The tooltip
    // only follows a closed Classical sheet, so on the patched build its own forced false is covered by the
    // smoke test only. No crash or VerifyError. Not tested: Apple Music connected (none of these is shown).
    val COMPATIBILITY_SHAZAM = Compatibility(
        name = "Shazam",
        packageName = "com.shazam.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0088FF,
        signatures = setOf("bffeb14903fbc92fffe6404a3654098a3f85c81a3513afd5dceac121cd678d1c"), // CN=Tony Miller, O=Shazam Entertainment Ltd.
        targets = listOf(
            // 2026-10-23: updated to version 16.64.0-261015 (versionCode 1606400; APKMirror bundle;
            // signer CN=Tony Miller / Shazam Entertainment Ltd., cert SHA-256
            // bffeb14903fbc92fffe6404a3654098a3f85c81a3513afd5dceac121cd678d1c, SHA-1 b804e188...d8b6,
            // unchanged). The real matcher resolves all 11 Shazam fingerprints uniquely (4 R8
            // renames only) and ShazamSmokeTest passes; 16.63.0 dropped (latest verified only).
            // 2026-10-28: updated to 16.65.0-261022 (versionCode 1606500, arm64-v8a, same signer).
            // 2026-11-04: updated to 16.66.0-261029 (versionCode 1606600; Play arm64 split bundle
            // merged, same signer). All four patches apply unchanged: smoke test green and CLI
            // without -f applied them.
            // 2026-11-11: updated to 16.67.0-261105 (versionCode 1606700): all fingerprints unique on the real matcher; smoke test passed.
            // 2026-11-18: updated to version 16.68.0-261112 (versionCode 1606800, same signer).
            // 2026-11-27: updated to version 17.0.3-261124 (versionCode 1700030, Play arm64 split bundle
            // merged, same signer). The provider toString/constructor anchors are unchanged in shape
            // (R8 renames only). The old config-parser cross-check string anchor ("packageName(...)"
            // etc.) is gone, so the check now finds the parser structurally (the one no-arg method
            // returning List that does new-instance + <init> of the provider class; exactly one or the
            // patch fails). Smoke test (default, custom and blank options) + CLI without -f verified.
            // 2026-12-03: updated to version 17.2.0-261126 (versionCode 1700200, Play arm64 split bundle merged, same
            // signer). dexindex vs 17.0.3: every anchor survives (R8 renames of the sign-in and provider classes
            // only; the Spotify/Firebase library anchors are unchanged). No new ad, billing or analytics SDK beyond
            // the Firebase already patched. All 10 fingerprints OK-unique on the real matcher; smoke test and CLI without -f (all four patches, plus Open in with custom options) verified; runtime not run.
            // 2026-12-11: updated to 17.3.0-261203 (1700300, Play arm64, same signer). ShazamSmokeTest 1/0;
            // CLI 5/5 (output 83AADF8A0DED04C22A6B96567C70597BA9D8F9F2AA779787B15F0BDF5798B381); independent
            // verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.
            AppTarget(version = "17.3.0-261203", versionCode = 1700300),
        )
    )

    // Verified 2026-10-05 against com.podcast.podcasts 9.17.0 (versionCode 260909124,
    // APKPure universal). The app code is partly obfuscated; all ads run through a
    // heavy mediation stack (GMA, AppLovin MAX, Meta Audience Network, InMobi, Vungle
    // strings, Pangle, Huawei), so "Disable ads" hooks those stable library surfaces
    // (initialize/init, every load/loadAd and the MAX terminal showAd overload).
    // No premium patch: the only ad-free path is Firebase invite referral state
    // (server-driven); no local purchase gate was found (no queryPurchases /
    // onPurchasesUpdated in app code).
    // 2026-10-12: the real versionName carries a build suffix; the bare version made
    // Manager/CLI treat the patches as incompatible.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-19: Disable ads now runs Castbox's mandatory hook set (same Castbox code base and
    // ad stack): the old "AdView" hook matched nothing and the MAX banners (MaxAdView loadAd x4 +
    // startAutoRefresh in its banner helpers, Explorer, Downloads) were unhooked.
    // AppLovinSdk.initialize is neutered (its listener only mutes and sets the user id); MaxAdView
    // kept GONE. Smoke-tested and CLI-verified (no -f, smali checked) on 9.17.0; not
    // runtime-tested.
    // 2026-12-15: new "Disable telemetry" on 9.17.0-260909124 (held APK = target): Firebase
    // Analytics/Crashlytics/Sessions manifest switches forced in the bytecode (shared helper; no
    // Performance in this build), the app's event logger sinks (event, value event, screen,
    // screen time, setUserProperty; found by their bundle keys and shapes) return at once, and
    // Facebook app events are off (AppEventsLoggerImpl.logEvent funnel returns,
    // getAutoLogAppEventsEnabled false). The logger's first-launch/ad-free window methods stay
    // stock. Smoke test and real matcher (its own and the shared Facebook fingerprints) run on 9.17.0;
    // CLI 2.7.0 without -f applied it and the full comparison shows 11 changed methods = targets.
    // Runtime NOT_RUN.
    val COMPATIBILITY_PODCASTREPUBLIC = Compatibility(
        name = "Podcast Republic",
        packageName = "com.podcast.podcasts",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF5722,
        signatures = setOf("5efb79c6024b970c74f30a2012aa63cb018140966a397e709bcb11f74fd7de01"), // CN=Yoga Monkey, O=Guru
        // 2026-12-20 (9.17.0, no target change): new Disable rating prompts (the shared Castbox rater fingerprints plus
        // the automatic share dialog and pop-up of AudioSubPlayerActivity / FeedItemDetailSlidingDrawer) and Skip launch
        // splash screen (MainPresenter.checkLaunchSplashScreen, found by splash_display_interval / MainActivityPrefs /
        // prefSplashLastLaunchTime, answers false, so the ad-only FirstScreenAdsActivity is not started). Smoke test, real
        // matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: launches
        // without a crash; the gated prompt itself was not reached.
        targets = listOf(AppTarget(version = "9.17.0-260909124", versionCode = 260909124))
    )

    // Verified 2026-10-05 against fm.castbox.audiobook.radio.podcast 11.26.1
    // (versionCode 260915290, APKPure universal). App code is not obfuscated. All ads
    // run through a heavy mediation stack (GMA, AppLovin MAX, Meta Audience Network,
    // InMobi, Vungle strings, Pangle, Huawei), so "Disable ads" hooks those stable
    // library surfaces (initialize/init, every load/loadAd and the MAX terminal
    // showAd overload).
    // No premium patch: premium reads server-synced vip lists (UserProperties filled
    // from the account backend) and local purchases are RSA-verified in
    // BillingRepository, so there is no client-side gate to force.
    // 2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
    // APKPure-Uptodown XAPK), so apkFileType is APKM.
    // 2026-10-12: the real versionName carries a build suffix; the bare version made
    // Manager/CLI treat the patches as incompatible.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-10-19: Disable ads rewritten on mandatory hooks (shared/misc/ads/MaxGmaAdHooks.kt,
    // shared with Podcast Republic). The old "AdView" hook matched nothing (loadAd lives on
    // BaseAdView / AdManagerAdView) and the app's own AppLovin MAX banners/MRECs (MaxAdView
    // loadAd + startAutoRefresh) were never hooked. Now: AppLovinSdk.initialize (app-called; its
    // listener only mutes), Meta AN initialize, InMobi init, MobileAds statics (initialize
    // required, rule 9), GMA BaseAdView/AdManagerAdView/AdLoader loads plus the interstitial,
    // rewarded, rewarded-interstitial and app-open static loads, MAX MaxAdView
    // loadAd/startAutoRefresh, MaxInterstitialAd/MaxRewardedAd/MaxAppOpenAd loadAd+showAd and
    // MaxNativeAdLoader.loadAd; every MaxAdView is kept GONE (setVisibility override + every
    // constructor). Smoke-tested and CLI-verified (no -f, smali checked) on 11.26.1; not
    // runtime-tested.
    // 2026-10-25: updated to version 11.27.0-261014339 (versionCode 261014339; APKPure XAPK merged,
    // same signer); CastboxSmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-12-15: new "Disable telemetry" on 11.27.0-261014339 (held APK = target): Firebase
    // Analytics/Crashlytics/Sessions/Performance manifest switches forced in the bytecode (shared
    // helper), the app's event logger's two sinks (Firebase + Facebook bundles; found by
    // "extend_session"/"item_category"/"fb_content_type" and their shapes) and
    // CastBoxEventLogger.setUserProperty return at once, and Facebook app events are off
    // (AppEventsLoggerImpl.logEvent funnel returns, getAutoLogAppEventsEnabled false). Adjust's
    // wrapper is empty; the app's Remote Config event blocker is untouched. Smoke test and real
    // matcher run on 11.27.0; CLI 2.7.0 without -f applied it and the full comparison shows 10 changed
    // methods = targets. Runtime NOT_RUN.
    val COMPATIBILITY_CASTBOX = Compatibility(
        name = "Castbox",
        packageName = "fm.castbox.audiobook.radio.podcast",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF44336,
        signatures = setOf("5efb79c6024b970c74f30a2012aa63cb018140966a397e709bcb11f74fd7de01"), // CN=Yoga Monkey, O=Guru
        // 2026-12-20 (11.27.0, no target change): new Disable rating prompts (the app rater's gate, the one Z method
        // holding rater_show_time / rater_last_rate / rater_remind_times, answers false and its dialog returns at once;
        // Play in-app review is only reached from that dialog). Fingerprints shared with Podcast Republic. Smoke test, real
        // matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Runtime NOT_RUN:
        // the 11.27.0 fixture is an armeabi-v7a-only merge the emulator cannot install.
        targets = listOf(AppTarget(version = "11.27.0-261014339", versionCode = 261014339))
    )

    // Verified 2026-10-07 against com.melodis.midomiMusicIdentifier.freemium 10.5.8
    // (versionCode 21134, APKPure universal). NOTE the package: the free app is
    // com.melodis.midomiMusicIdentifier.freemium - the com.melodis.soundhound.android
    // name the candidates doc previously guessed does not exist. The app code is
    // R8-obfuscated, but every ad runs through the full public Google Mobile Ads API
    // (banner AdView, native AdLoader, interstitial, rewarded, rewarded-interstitial,
    // app-open, Ad Manager banner/interstitial, GMA preloading) plus Meta Audience
    // Network, so the patch hooks those stable library surfaces: the SDKs never
    // initialize, preload never starts and every load/loadAd/loadAds becomes a no-op.
    // No PairIP or other shields in the dex. Play Billing is present for the Pro
    // subscription but the premium gates are obfuscated; premium deep-dive parked -
    // ads only.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    // 2026-12-15: Disable telemetry added on the same 10.5.8 APK (SHA-256 68d63438..., signer
    // unchanged; SoundHoundSmokeTest, FingerprintProbe 8/8, CLI without -f and full comparison
    // (12 changed methods = targets)): Firebase Analytics, Crashlytics and
    // Sessions switches (shared helper); the first-party logger's LoggerBase.log returns early and
    // FileUploader.uploadFile answers true without sending (queued files are dropped, the logger
    // service still gets its completion notice); LoggerMgr.setLLProfileAttribute (both overloads)
    // returns early; the update check's partner list (UpdateInformation.getPartners) is empty and
    // its "partners" makeRequest is a nop, while the update request/response stays stock; the
    // Facebook SDK's auto app events and advertiser id flags answer false. Anchors are the kept
    // com.soundhound.logger / appcommon class and method names and the public Facebook API. The
    // Localytics SDK itself keeps running (it registers and shows the app's push notifications), so its
    // own sessions, the customer id and two other profile writers (media provider, play count) still
    // reach Localytics. Runtime NOT_RUN.
    val COMPATIBILITY_SOUNDHOUND = Compatibility(
        name = "SoundHound",
        packageName = "com.melodis.midomiMusicIdentifier.freemium",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        signatures = setOf("56d8b2577bea4cb34487e6c60225f1e3f0abc39e24fd34e45769876ebb062a3c"), // O=Melodis
        targets = listOf(AppTarget(version = "10.5.8", versionCode = 21134))
    )

    // Verified 2026-10-07 against one.cricket.app 26.08.01 (versionCode 90, APKPure base
    // split). The app ships as a split bundle: libnative-lib.so (loaded by the ad loaders'
    // static initializers and by MyApplication for its API URLs) lives in the ABI split,
    // so users must patch the full APKM/XAPK. App classes keep their names but R8 renames
    // their methods, so the ad wrappers (one/cricket/app/ads/*) are matched by class +
    // parameter shape; AppOpenManager.onStart keeps its name (@OnLifecycleEvent). The
    // other bundled networks (Mintegral, IronSource, Vungle, ...) are only reached via
    // AdMob mediation, so the AdMob loads are the backstop. No premium tier exists (no
    // billing code). No PairIP.
    // 2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).
    val COMPATIBILITY_ONECRICKET = Compatibility(
        name = "OneCricket",
        packageName = "one.cricket.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0D47A1,
        signatures = setOf("6e795e00c60134f927a1a8d61677926fadac536befce84d617358def4ae8a4d9"), // CN=OneCricket, O=OneCricket
        targets = listOf(AppTarget(version = "26.10.01", versionCode = 91))
    )

    // Verified 2026-10-07 against com.gregacucnik.fishingpoints 4.7.3 (versionCode 410,
    // APKPure). Premium is client-side: RevenueCat entitlements are pushed into four tier
    // flags on AppClass (the Application, name kept), and every gate plus the ad manager
    // reads aggregate getters that OR those flags (A/B/K in this build, R8-renamed, found by
    // shape). The forecast/weather API sends no entitlement, so the unlock is real. Ads
    // (AdMob + Pangle/Meta mediation) are skipped for premium users. Play Integrity is only
    // the Billing library's transitive dependency and gates nothing. No PairIP.
    // 2026-10-25: updated to version 4.8.0 (versionCode 411; APKPure APK, same signer);
    // FishingPointsSmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-11-11: updated to version 4.8.1 (versionCode 412; Play build via gplaydl, same signer);
    // anchors unchanged; FishingPointsSmokeTest passes.
    // 2026-12-02, 4.8.2: added "Spoof signature" (on by default) and "GmsCore support" (opt-in, no
    // clone) for the blank map after re-signing (issue #212). The map key
    // (com.google.android.geo.API_KEY) is validated by Google Play services against the real signing
    // certificate, so only MicroG RE's Maps module draws it; same recipe as GPS Map Camera. Anchors:
    // the manifest-kept launcher com.gregacucnik.fishingpoints.onboarding.WelcomeActivity.onCreate
    // (name + Bundle parameter), every PackageManager.getPackageInfo call, and the GmsCore string
    // constants; the spoofed certificate is the developer's (SHA-1 0e6e3acf...fe42) read from the
    // APK's v2 block. No other certificate path exists in the dex (no hasSigningCertificate,
    // checkSignatures or getPackageArchiveInfo; getInstallSourceInfo/getInstallerPackageName only
    // read the installer). Verified 2026-12-02: smoke test (all three patches together);
    // WelcomeActivityOnCreateFingerprint OK-unique on the real matcher (FingerprintProbe); the shared
    // GooglePlayUtility/ServiceCheck fingerprints are proven by the smoke test's exactly-one asserts
    // (GmsTestSupport), not by a probe row; CLI without -f Applied for each patch and both; the resource table keeps
    // every string value (aapt2 dump) with only the expected manifest additions (meta-data,
    // <queries>, c2dm renames); decompile check of the changed methods (all 112 stock getPackageInfo
    // callers redirected or returned early, credential routing, manifest, string values identical).
    // GmsCore support also moves push (FCM) to MicroG RE, so push needs
    // MicroG RE. NOT verified (no runtime): the base map under MicroG RE (expected from GPS Map
    // Camera), satellite/hybrid, the chart TileOverlay, radar, Play Billing/RevenueCat restore and
    // Google sign-in under MicroG. "Enable Premium" is unaffected.
    val COMPATIBILITY_FISHINGPOINTS = Compatibility(
        name = "Fishing Points",
        packageName = "com.gregacucnik.fishingpoints",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        signatures = setOf("4e8e4f711a222f9c9c75b4fa1560bb3cb09d7a25b1ce26db1808b2b0e042ca15"), // CN=Grega Cucnik
        // 2026-11-16: updated to version 4.8.2 (versionCode 413, same signer); smoke test + CLI verified.
        // 2026-12-13: updated to 4.8.3 (414, Play arm64 via the gplay source, same signer). FishingPointsSmokeTest,
        // FingerprintProbe, CLI without -f for all three patches (GmsCore support enabled explicitly) and a full
        // stock-vs-patched comparison (218 methods changed, all intended; manifest only the GmsCore additions) verified;
        // runtime NOT_RUN.
        // 2026-12-15, 4.8.3: added "Disable ads" (ad manager's consent entry and SDK starter return at once, found
        // from the AdMob app-ID coroutine; Audience Network provider off) and "Disable telemetry" (Firebase switches,
        // Adjust initSdk/trackEvent, Amplitude opt-out reads, Facebook auto-log/advertiser-ID getters, core logEvent and
        // install ping; CleverTap kept for push). FishingPointsSmokeTest, FingerprintProbe (8 OK-unique), CLI without -f
        // and the full stock-vs-patched comparison (16 methods changed, all intended; no resource change from these
        // patches) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.8.3", versionCode = 414))
    )

    // Verified 2026-10-07 against com.onesports.score 4.3.1 (versionCode 296, APKPure split
    // bundle merged). VIP is server-authoritative but cached: the server's vip int/expiry are
    // written to MMKV and every client gate reads UserPreference (name kept): a "logged in AND
    // vip == 1" getter and the raw vip int getter, both R8-renamed and found by shape. Forcing
    // them unlocks the VIP UI and removes ads (ad fragments hide for VIP). Premium data the
    // server delivers (predictions, dropping odds) is validated server-side and stays gated.
    // Also covered by rushiranpise/morphe-patches (coverage is informational only).
    // 2026-10-13: 4.3.2 (versionCode 297, merged arm64) verified, patch unchanged; AiScoreSmokeTest
    // passes. 4.3.2 adds direct AdMob units (an AdMob/MAX network switch) next to AppLovin MAX
    // in the match-detail banner, stats-detail banner and match-list native row, but each sits
    // in the same VIP-gated block as the MAX path: the match-detail runnable checks a field set
    // from UserPreference's VIP gate in onCreate, the stats activity checks the gate before
    // posting its banner runnable, and the list builder inserts native-ad rows only when the
    // gate (passed as a "no ads" flag) is false. No GMA hooks are needed.
    // 2026-10-14, 4.3.2: added "Spoof signature" (shared builder, on by default) for the reported
    // "goal alerts never arrive". AiScore's Firebase API key (project aiscore-abb71) is restricted
    // to the original signing cert (CN=onescore, SHA-1 d34738b4...a84c, read from the bundle's
    // v2/v3 block), so a re-signed build gets 403 API_KEY_ANDROID_APP_BLOCKED from Firebase
    // Installations, FCM never gets a token and AppFcmTokenWorker never reports one (POST
    // v1/app/device/report/fcm). FIS builds X-Android-Cert through AndroidUtilsLight and the
    // R8-renamed PackageManagerWrapper's getPackageInfo(String, 0x40); the patch routes every
    // PackageManager.getPackageInfo call through the signature extension. Push is plain FCM and
    // the VIP patch is unrelated. FotMob's key is unrestricted, which is why it needs no spoof.
    // No GmsCore patch (works with Play services). Spoof signature was only verified on 4.3.2.
    // Emulator 2026-10-14 (Play services, fresh installs): Enable Premium alone -> FIS 403
    // API_KEY_ANDROID_APP_BLOCKED, PersistedInstallation Status 4, no FCM token; with Spoof
    // signature -> Status 3 with an auth token, "Token successfully retrieved", an FCM token in
    // appid.xml and AppFcmTokenWorker SUCCEEDED. VIP badge unlocked in both; no crashes.
    // 2026-11-14, 4.3.2: added "Disable ads" and "Disable telemetry" (bytecode and manifest checked
    // with the real matcher and the smoke test; runtime NOT_RUN). Ads: the ad manager class is the
    // one holding the "mDisplayAds" string; its only ()Z method with the 86400000L literal is the
    // ads-allowed gate (returns false) and its only (J, object, Boolean, I) -> object method is the
    // house-ad factory (returns null), plus the AppLovin MAX load/show hooks and a GONE MaxAdView.
    // The VIP gate that Enable Premium forces is untouched; GMA classic is obfuscated and
    // MobileAds.initialize is never called, so no GMA hooks. Telemetry: the one method holding the
    // "FirebaseLogEvent" string (static void (Bundle, String), the Firebase/Facebook/TikTok event
    // funnel) returns early; TikTokBusinessSdk.initializeSdk(TTConfig, TTInitCallback) fails its
    // callback (-1, "disabled") and returns, so the app's init coroutine still completes; the
    // manifest meta-data switches turn off Analytics, ad ID, Crashlytics, Performance and the
    // Facebook auto-logging. FCM, Installations, Auth and Remote Config are left alone.
    val COMPATIBILITY_AISCORE = Compatibility(
        name = "AiScore",
        packageName = "com.onesports.score",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00C853,
        signatures = setOf("175a57de17de7811434710e42b2afbbf8e60811e54a6e570b740fa7bb4c6906f"), // CN=onescore, O=onescore
        // 2026-11-16: updated to version 4.3.3 (versionCode 298, same signer); smoke test + CLI verified.
        targets = listOf(AppTarget(version = "4.3.3", versionCode = 298))
    )

    // Verified 2026-10-07 against com.resultadosfutbol.mobile 6.6.0 (versionCode 23005536,
    // APKPure). The blocklist previously had this app under the wrong package
    // (com.besoccer). PairIP license check only (no VM shield): the manifest Application is
    // com.pairip.application.Application, whose attachBaseContext only calls
    // LicenseClient.checkLicense, so that one call is neutralised for re-signed builds. The
    // ad-free subscription is server-validated (backend returns an empty AdsConfig for
    // subscribers) and the app's ad engine is obfuscated, so ads are removed at the SDK.
    // (Until 2026-10-19 that meant the AppLovin MAX, Unity, Meta and Vungle inits; see below.)
    // Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).
    // 2026-10-19, 6.6.0 (dex-verified): every ad goes through Google's next-gen Mobile Ads SDK
    // (com.google.android.libraries.ads.mobile.sdk). AppLovin, Fyber, Moloco, Meta, Unity, Vungle
    // and Verve are only its mediation adapters and app code never calls MAX, so the old
    // MAX/Unity/Meta/Vungle hooks were dropped. Disable ads no-ops MobileAds and its Companion's
    // initialize plus every void that throws without init (rule 9), forces
    // putPublisherFirstPartyIdEnabled false, and returns early from every void load / loadAd /
    // loadFromAdResponse on AdView and on BannerAd, InterstitialAd, RewardedAd,
    // RewardedInterstitialAd, AppOpenAd and NativeAdLoader and their Companions. Anchors are the
    // SDK's public names, kept by R8. A patch-time scan fails if any app call into MobileAds or a
    // load lands on an unpatched method. The init listener never fires, so the app's own
    // "MobileAds initialised" flag stays false and every ad path takes its built-in
    // not-initialised branch (the one it uses when no WebView is available): app-open and
    // interstitial/rewarded fail at once and the user action continues, banner and native slots
    // wait at most 30 s. Smoke test and CLI disassembly pass; not runtime-tested.
    // 2026-11-03: target moved to 6.7.1 (versionCode 23005545, Play arm64 build via gplaydl, same
    // signing certificate). Both patches apply unchanged: BeSoccerSmokeTest passes (the app still
    // makes the same nine next-gen SDK calls) and a CLI run without -f applied both; checkLicense
    // and the MobileAds/load methods disassemble to an immediate return. 2026-11-03 emulator (patched build of the release batch, stock control): two cold starts, no crash.
    // 2026-11-11: updated to the 6.7.1 rebuild with versionCode 23005546 (Play arm64 via gplaydl, same
    // signer); anchors unchanged; BeSoccerSmokeTest passes.
    // 2026-12-14: updated to version 6.8.0 (versionCode 23005556, Play merged, same signer); smoke test passes,
    // FingerprintProbe N/A (no Fingerprint declarations), CLI 2.7.0 without -f applied both patches with --validate;
    // comparison: 53 of 53 targeted methods changed (MobileAds and Companion, every void ad load,
    // LicenseClient.checkLicense), no other method changed.
    // 2026-12-16: new Disable telemetry on 6.8.0 (same APK). Firebase manifest switches through the shared
    // helper (Analytics deactivated + ad ID off, Sessions and Performance off); the Crashlytics arbiter's
    // log line is stripped, so its getter is the synchronized instance ()Z with Log.isLoggable("FirebaseCrashlytics")
    // in the class holding the collection key. AppsFlyer (public names): start, logEvent, logSession and
    // logAdRevenue return on every AppsFlyerLib implementation; updateServerUninstallToken stays for push.
    // Facebook (R8-renamed): the App Events core logEvent (parameter shape + "app_events_killswitch")
    // returns, and UserSettings' auto-log getter ("auto_log_app_events_enabled") and advertiser ID getter
    // (the static ()Z reading the field <clinit> fills with the AdvertiserIDCollectionEnabled key) answer
    // false. The bundled TikTok SDK is never initialised by the app. BeSoccerSmokeTest asserts every step
    // with stock bodies behind each early return; FingerprintProbe OK-unique, CLI without -f and the full
    // stock-vs-patched comparison (15 methods changed, manifest and resources unchanged) verified;
    // runtime NOT_RUN.
    val COMPATIBILITY_BESOCCER = Compatibility(
        name = "BeSoccer",
        packageName = "com.resultadosfutbol.mobile",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D32,
        signatures = setOf("97f9d6deb3d9d3ca623528b77dddc530c49516c90e948628e0354bb530cc3b6f"), // CN=Alejandro Sanchez Blanes, O=Resultados-Futbol.com
        targets = listOf(AppTarget(version = "6.8.0", versionCode = 23005556))
    )

    // Verified 2026-10-07 against com.rawcam.app 1.4.3 (versionCode 55, APKPure split bundle
    // merged). Method adapted from the WaggBR and franticg33k Native Camera patches (GPL-3.0,
    // last targeting 1.4.2): premium is the local "is_premium" flag in "rawcam_prefs". 1.4.3
    // moved the read/write into shared helpers o()/p(SharedPreferences, String, Z), so the
    // patch persists true right before the CameraViewModel constructor reads the flag (instead
    // of flipping the read's default register, which R8 may reuse) and forces the setter's
    // argument true. PairIP license check only (Application wrapper, no VM shield). No ads.
    // Device-tested 2026-10-07 by the owner on a Galaxy S25 Ultra (Android 17, arm64-only;
    // Play Store 1.4.3 base + splits, base patched, all re-signed): app starts without the
    // license wall and all premium features work. Note APKPure's bundle only carries the
    // armeabi-v7a split, which arm64-only phones cannot install.
    // Verified 2026-10-13 against 1.4.4 (versionCode 56; same signing certificate as 1.4.3):
    // NativeCameraSmokeTest passes unchanged (commit 4884eb6); not device-tested on 1.4.4.
    // Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).
    // 2026-10-19: older target 1.4.3 dropped (latest version only, owner).
    // 2026-10-23: target moved to 1.4.5 (versionCode 57; APKPure, same signing certificate).
    // The premium class and setter were renamed by R8 (R1/q -> R1/r, U -> W); the "is_premium" +
    // "rawcam_prefs" anchors and the PairIP LicenseClient.checkLicense still match uniquely.
    // Smoke test and CLI decompile (no -f; exactly the 3 hooked methods change) pass; not run on
    // the emulator (the APKPure bundle is armeabi-v7a only, which the emulator cannot install).
    val COMPATIBILITY_NATIVECAMERA = Compatibility(
        name = "Native Camera",
        packageName = "com.rawcam.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD0BCFF,
        signatures = setOf("e6cb3d3dc3c31c4ffbcc5a2b95d71875c1861ee2b17ddc3e591471c274bd9768"), // Google Play app signing key
        targets = listOf(
            // 2026-11-16: updated to version 1.4.8 (versionCode 60, same signer; APKPure XAPK, now arm64-v8a, so
            // the armeabi-v7a-only remarks above no longer apply); smoke test + CLI verified, including the PairIP
            // licence-check bypass. The premium setter now has 24 registers, so its forced argument uses const/16.
            AppTarget(version = "1.4.8", versionCode = 60)
        )
    )

    // Verified 2026-10-07 against com.ztnstudio.notepad 5.4.3.19019 (versionCode 19019,
    // APKPure split bundle merged). App classes keep their names, methods are R8-renamed.
    // Premium: every gate reads UserPremiumData's premium getter (b() here, found by shape)
    // and some also BuyAdFreePreferenceHelper's "isPurchased" getter. Ads: the bundled
    // Calldorado SDK (in-app ad manager started unconditionally, plus the after-call screen);
    // its public start/startInAppAdManager entry points are neutralised. RevenueCat + Play
    // Billing handle purchases. No PairIP.
    // 2026-10-25: 5.4.4.19080 (versionCode 19080, APKPure, same signer) NOT adopted: it drops the
    // Calldorado core SDK (no com.calldorado.Calldorado class, so Disable ads fails loudly). Ads now
    // run through Appvestor's ad SDK (com.appvestor.adssdk AvAds: AppLovin MAX + Google Mobile Ads),
    // started with the appvestor data partners from the app's ThirdPartyManager; only Calldorado's
    // lookup/opt-in/in-app-update modules remain. Disable ads needs new research and a runtime check.
    // 2026-12-16: Disable telemetry added on 5.4.4.19080 (same APK and signer): Firebase Analytics,
    // Crashlytics and Sessions manifest switches forced (shared helper; no Performance); the app's Meta
    // logging setup (log line "Initialised (isLoggingEnabled=", (Application)V) and event sender ("Logging
    // Meta event: ") return at once, so the Facebook SDK (manifest auto-init off) never initialises; and
    // every Appvestor stats/billing-stats setup and dispatch void (kept public names) returns at once.
    // ZtnNotepadSmokeTest; matcher/CLI/runtime state in docs/patch-candidates.md (round 4).
    val COMPATIBILITY_ZTNNOTEPAD = Compatibility(
        name = "#Notepad",
        packageName = "com.ztnstudio.notepad",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107,
        signatures = setOf("d7508eb3c26f90cbf457dc823b6008f4927d78bf0e64edcde5472fff9564bde5"), // O=ZTN Studios
        targets = listOf(AppTarget(version = "5.4.4.19080", versionCode = 19080))
    )

    // Superseded 2026-12-03: the hooks and the "Enable Premium" description below are the 1.46.9 state;
    // 1.48.3 ships Disable ads (RN module surface) + Disable telemetry only, see the target notes.
    // Verified 2026-10-12 against net.smartwod.timer 1.46.9 (versionCode 10000399, APKMirror
    // bundle merged, all four ABIs). React Native + Hermes; no PairIP or packer. Ads are Google
    // Mobile Ads 23.6.0 only, driven from JS through react-native-google-mobile-ads. "Disable
    // ads" hooks stable library API: MobileAds.initialize (both overloads), startPreload and the
    // setAppMuted/setAppVolume/openDebugMenu calls that throw without init; every concrete
    // load/loadAd/loadAds on BaseAdView, AdLoader, Interstitial/Rewarded/RewardedInterstitial/
    // AppOpen and the AdManager variants; and the RN module's initialize(Promise)
    // (io.invertase.googlemobileads, kept for RN reflection) resolves an empty adapter list.
    // UMP consent is untouched. Premium (2026-10-12): the Hermes JS decides it from
    // react-native-iap's getAvailableItemsByType("inapp"/"subs") results and only checks each
    // entry's productId (no state/signature/token/server check), revoking premium whenever the
    // product is missing. "Enable Premium" hooks RNIapModule.getAvailableItemsByType (class and
    // @ReactMethod name kept for RN reflection) to call the smartwod extension, which resolves
    // net.smartwod.timer.premium.lifetime (Premium+) and inapp.adfree as acknowledged purchases
    // ("subs" stays empty) without touching Play Billing. The JS only runs that check after
    // initConnection succeeds, which needs Play Services and a reachable Play Store; that path
    // is left unpatched.
    // Runtime 2026-10-12 (Play-certified API 35 emulator): patched app starts cleanly, drawer
    // shows "Premium+ / Lifetime", MIX unlocked, no banner on the AMRAP screen (stock shows a
    // filled banner + paywall); no crashes or JS errors.
    val COMPATIBILITY_SMARTWOD = Compatibility(
        name = "SmartWOD Timer",
        packageName = "net.smartwod.timer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x333333,
        signatures = setOf("0c002344faaad0e17db0deca425519632476f7d2d9ebda4fb99f6828d9c73f99"), // Google Play app signing key
        // 2026-11-03: updated to 1.47.1 (versionCode 10000403, Play arm64 build via gplaydl, same
        // Play signer), both patches apply unchanged; smoke + CLI without -f. Its newer GMA has one
        // AppOpenAd.load overload instead of three (the patch already neuters every overload; only
        // the smoke test's expected count changed).
        // 2026-12-03: "Disable ads" re-anchored for 1.48.3 (versionCode 10000419, same signer),
        // where R8 renames the Google Mobile Ads SDK classes (MobileAds statics, AdLoader,
        // InterstitialAd, ... lose their com.google.android.gms.ads names). The patch now hooks
        // the react-native-google-mobile-ads module surface (io.invertase.googlemobileads, kept
        // for RN reflection): initialize(Promise) resolves, the shared full-screen module's
        // load() sends the library's own "error" ad event and show() rejects, native load()
        // rejects, banner requestAd() returns, and the MobileAds-forwarding setters settle.
        // 2026-12-03: target moved to 1.48.3. Enable Premium (and its smartwod extension) was
        // dropped: 1.48.3 replaced react-native-iap with RevenueCat, so the old anchor has no
        // successor. The RevenueCat entitlement investigation was stopped by the safety filter and
        // not completed; the owner (2026-12-03, "you decide") chose to ship 1.48.3 with Disable ads
        // + Disable telemetry only, so the billing path is untouched because the work was not
        // finished, not because that is a design choice. Smoke test (fresh, 2026-12-03) + CLI
        // without -f + whole-APK method diff verified; runtime not run. New "Disable telemetry":
        // Firebase Analytics (+ ad ID), Crashlytics and Sessions are forced off through the shared
        // Firebase switches (library strings as anchors; the io.invertase analytics/crashlytics RN
        // modules sit on those SDKs, so their promises still resolve; the RN Crashlytics
        // sendUnsentReports() returns early so queued reports are never uploaded); Firebase Performance is not
        // bundled; RevenueCat's own reporting is the billing path and is left alone. Runtime NOT run.
        targets = listOf(AppTarget(version = "1.48.3", versionCode = 10000419))
    )

    // Verified 2026-10-12 against me.bluemail.mail 2.2.408 (versionCode 47587, APKMirror bundle
    // merged, arm64-v8a + armeabi-v7a). Native K-9-based mail app (com.trtf.blue) with a React
    // Native + Hermes layer. Ads are Google Mobile Ads only, driven from JS through
    // react-native-google-mobile-ads; the native app code never calls GMA directly. "Disable ads"
    // hooks stable library API: MobileAds.initialize (the only overload R8 kept) and the
    // setAppMuted/setAppVolume/openDebugMenu calls that throw without init; every concrete
    // load/loadAd on BaseAdView, AdLoader, Interstitial/Rewarded/RewardedInterstitial/AppOpen and
    // AdManagerInterstitialAd; and the RN module's initialize(Promise)
    // (io.invertase.googlemobileads, kept for RN reflection) resolves an empty adapter list.
    // UMP consent is untouched. The premium/ad-free entitlement is server-side
    // (hasServerAdFreeEntitlement, verifyPurchaseWithProvider), not patched.
    // Not runtime-tested: the APK ships only ARM libs with extractNativeLibs=false, so even the
    // stock app dies at startup on the x86_64 emulator (libreactnative.so not found). Bytecode
    // verified only; the same GMA/RN design was runtime-checked on SmartWOD.
    // 2026-11-07: updated to 2.2.424 (Play arm64 build via gplaydl, versionCode 48313, same signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start to the welcome screen
    // (no account), no crash log.
    val COMPATIBILITY_BLUEMAIL = Compatibility(
        name = "BlueMail",
        packageName = "me.bluemail.mail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x006CEF,
        signatures = setOf("46cc9dad502c7581cb5fa56c1e7ea092db8f31948f4a6af2388fcf9391c41af6"), // O=BlueMail
        // 2026-11-11: updated to 2.2.426 (versionCode 48449): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-16: updated to version 2.2.432 (versionCode 48659, same signer); smoke test + CLI verified.
        // 2026-11-20: updated to version 2.2.436 (versionCode 48765, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.
        // 2026-11-27: updated to version 2.2.440 (versionCode 48923, same signer). Smoke test + CLI without -f done; runtime not run.
        // 2026-12-03: updated to version 2.2.448 (versionCode 49135, Play arm64 split bundle merged, same signer). The RN initialize
        // fingerprint is OK-unique on the real matcher and every GMA overload count equals the smoke test's expectation (dexindex diff);
        // no new ad SDK. Smoke test and CLI without -f verified (15 changed methods, all intended); runtime not run.
        // 2026-12-03: added Disable telemetry: Firebase Analytics + ad id, Crashlytics, Sessions and Performance forced off in the SDK
        // readers (forceFirebaseManifestSwitches, anchored on manifest-flag strings). No RN analytics/crashlytics module is bundled
        // (io.invertase.firebase has only the app preferences), so no Promise hooks; no other analytics SDK strings; mail sync/push untouched.
        // Smoke test (fresh) and CLI without -f verified; whole-APK method diff: 20 changed methods (15 ads, 5 telemetry), all
        // intended; runtime not run.
        // 2026-12-07: updated to 2.2.450 (49225, Play arm64-v8a, same signer). BlueMailSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-11: updated to 2.2.454 (49395, Play arm64-v8a, same signer). BlueMailSmokeTest 1/0;
        // CLI 2/2 (output 594EE8F18818D08ED8B811E82312DC55B284DF9E4B27D3FDABBF4DE9C2013AC8); independent
        // verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.
        // 2026-12-14: updated to version 2.2.456 (versionCode 49517, Play merged, same signer). BlueMailSmokeTest passes,
        // real probe PASS, CLI 2.7.0 without -f applied both patches; full comparison 20/20 methods, none unintended;
        // independent semantic review PASS. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.2.456", versionCode = 49517))
    )

    // Verified 2026-10-12 against com.truecaller 26.39.6 (versionCode 2639006, APKMirror bundle
    // merged; APKPure also ships a standalone APK). Fully R8-obfuscated outside kept model/worker
    // classes, so every anchor is a pref key, a kept type in the signature, or method shape:
    //   - Enable Premium: the "premiumLevel" tier getter (returns PremiumTierType) -> GOLD;
    //     isPremium() in the same class, i.e. !getBoolean("isPremiumExpired", true) (not the
    //     getter that also reads "isInGracePeriod") -> true; the static (PremiumFeatureStatus)Z
    //     gate that compares with INCLUDED -> true; the (PremiumFeature, Z)Z feature check that
    //     reads "disabledPremiumFeatures" -> true (it is the server kill-switch list *and* the
    //     availableFeatures INCLUDED lookup in one method);
    //     PremiumState's constructor (kept types ZLPremiumTierType;LProductKind;LPremiumScope;
    //     LInsuranceState;) gets isPremium = true and tier = GOLD; and the kept
    //     PremiumSubscriptionStatusNotificationWorker.doWork returns a work Result at once (Success
    //     has no no-arg constructor in this build, so the obfuscated Failure class, found by its
    //     "Failure {mOutputData=" toString, is used; doWork already returns it on its own paths).
    //   - Disable telemetry: AppStartTracker.enableTracking (kept), push(String) and
    //     push(String, Map) on the CleverTapManager implementation (kept interface), and every
    //     concrete start(Context, ...) on the AppsFlyerLib subclass.
    //   - Hide Assistant tab / Hide Scam feed: the feature toggles read by exact key
    //     "featureCallAssistant" / "featureScamFeed" (exact-match filters; the keys are prefixes
    //     of other toggles). featureScamFeed is the master switch for the Scam Feed tab, menu
    //     entry, deep link and its notification worker.
    //   - Use SMS for verification codes: the OtpSmsApi selection branch (GOOGLE vs SMS) of an
    //     R8-merged Function0 lambda; only that branch is changed, the other 28 cases are not.
    //   - Disable ads: the ads module never reads Premium or NO_ADS (Enable Premium's NO_ADS is
    //     at most partial for ads). Banner/native: every void bind method of the kept
    //     ads.ui.AdsContainer / AdsContainerLight / AdsSwitchView that takes the banner holder,
    //     a native holder or AdLayoutTypeX sets the view GONE and returns; the holder types are
    //     read at patch time from AdsSwitchView's (holder, AdLayoutTypeX) method and the shared
    //     layout-config parameter. Full-screen: see the 2026-10-14 entry below. Rewarded ads
    //     (WhoViewedMeAdActivity, and the rewarded flow through AdInterstitialActivity) are left
    //     alone: they gate a feature.
    //   - Disable update prompts: the in-app update manager's suspend (Activity, UpdateTrigger,
    //     continuation) entry, scoped by its (Activity, UpdateTrigger)CompletableFuture sibling,
    //     returns Boolean.FALSE; every soft and HardUpgrade Play Core flow starts there. Also the
    //     app's own forced-update state getter (strings "forcedUpdate_updateType" and
    //     "forcedUpdate_appVersion", eak.a() here) returns UpdateType.NONE, so
    //     forcedupdate.ui.ForcedUpdateActivity never shows a REQUIRED or DISCONTINUED page.
    //     SimpleForceUpdateActivity is left alone: WizardActivity only starts it when a drawable
    //     is missing (broken install), not from the server state.
    //   - GmsCore support / Spoof signature: shared builders, launch activity
    //     ui.TruecallerInit.onCreate, original cert CN=truecaller (SHA-1 0ac1169a...1f25e31);
    //     androidx.credentials routing applies (onGetCredential tests isAvailableOnDevice(int)).
    // Server-side and not unlocked: Who viewed / searched for me data, Identify AI, cloud call
    // recording, fraud insurance, the verified badge, and phone verification (server-side Play
    // Integrity attestation; nothing here targets Play Integrity).
    // Ideas taken from the GPLv3 Paresh and bufferk Truecaller patches (anchors there were for
    // older builds and pinned obfuscated names). Rejected: pinning a6x/pol/myw/x5x/hqa/co70/es7/
    // nk00 names; AttributesDTO.<init>(Z) (Gson-built, nothing outside the DTO reads isPremium in
    // this build); returning SMS at offset 0 of the OtpSmsApi lambda (it would break every other
    // merged case).
    // Re-verified 2026-10-14 against 26.39.6 (smoke test + jadx/smali review, not runtime-tested)
    // for user reports #52/#54 and request #53:
    //   - Enable Premium: (PremiumFeature, Z)Z now falls through to the stock check for
    //     CALL_ASSISTANT and FAMILY_SHARING (kept enum constants; both server-backed, and a
    //     forced Call Assistant let "Assistant"-handled spam calls ring through). The premium
    //     status sync writer (Object return, 2 params, strings "premiumHadPremiumBefore" +
    //     "entitledCatalogItemIds", only i3x.e here) returns kotlin.Unit (singleton field found by
    //     type) at once, the equivalent of the reference "SavePremiumState": its
    //     PremiumStatusUpdate event treated the forced isPremium plus the server's "expired" as a
    //     lost subscription, which reset Max spam protection to Basic, the premium blocking
    //     options and the call blocking method, re-enabled ads and posted "subscription expired".
    //   - Disable ads: interstitials are gated at the source, the ()Z check that reads exactly
    //     "featureInterstitialAd" (krk.e here) -> false, so placements run the user's action at
    //     once; finishing AdInterstitialActivity / AdRouterInterstitialActivity dropped Click to
    //     WhatsApp, block, details, pay and rewarded callbacks and was removed. Only
    //     AdAppOpeningActivity (a loading screen without a pending action, reached only from the
    //     gated flow) still finishes after super.onCreate.
    //   - Hide Premium tab / Hide Blocking tab (opt-in): the bottom bar builder ((SparseIntArray)V
    //     reading BottomBarButtonType.CALLS / MESSAGES, then a static ([Object)List filterNotNull
    //     and CollectionsKt (Iterable, I)List take) calls a new static helper per patch on the tab
    //     array right before filterNotNull; it nulls PREMIUM, or BLOCKING and
    //     FAMILY_PROTECTION_CONFIG (both labelled "Blocking"), read through the tab base class's
    //     BottomBarButtonType getter. Calls and Messages always stay; selecting a hidden tab
    //     (deep links, upsells) is a no-op in NavigationBarView.setSelectedItemId.
    //   - Hide family button / Restore classic call log (opt-in; the latter experimental): the
    //     central toggle resolver (String, FeatureState)Z that calls SharedPreferences.getBoolean
    //     (twins with the same signature do not) returns false for "featureFamilyProtect" /
    //     "featureCallLogRevamp", via a shared key -> value override helper.
    //   Emulator 2026-10-14 (logged out): stock, the default patches, and the default patches plus
    //   the four new opt-in ones all install, run onboarding and survive 3 cold starts with no
    //   crash. Everything past onboarding needs SMS registration, so the premium-sync fix, the
    //   interstitial change, the hidden tabs, the family button and the classic call log were NOT
    //   checked at runtime (smoke test + CLI disassembly only).
    // 2026-10-14: updated to 26.40.5 (versionCode 2640005, merged APKMirror bundle, signer
    // CN=truecaller SHA-1 0ac1169a...1f25e31 as above); anchors unchanged in shape and
    // uniqueness, only R8 names moved: premium store qbx (W tier, Z isPremium, Y grace sibling),
    // feature status jb9.c0, isFeatureAvailable a4x.c, sync writer x8x.e (still ends with the
    // PremiumStatusUpdate event), PremiumState obx, worker Results o9q/m9q, toggle resolver fho.a
    // (twins ezj.a / liq.a do not call getBoolean), interstitial gate cvk.e, Call Assistant su7.c,
    // Scam Feed xq00.a, bottom bar builder cp6.g, update manager ybn, forced update qdk.a, OtpSmsApi
    // lambda dl70.invoke; kept classes (ads.ui views, AdAppOpeningActivity, AppStartTracker,
    // CleverTapManager, AppsFlyerLib, TruecallerInit, PremiumFeature CALL_ASSISTANT /
    // FAMILY_SHARING, BottomBarButtonType PREMIUM / BLOCKING / FAMILY_PROTECTION_CONFIG) unchanged.
    // New in 26.40.5: a MessageList ad unit (AdPlacement MessageScreen.MessageList, business inbox
    // list ads via ListAdConfig). It is an Ads V2 (Compose) placement, covered by Disable ads step 4
    // below, not by the bind hooks; not checked at runtime.
    // 2026-10-14: GmsCore support no longer offers the Clone package name (#50): the main provider
    // authority is exactly "com.truecaller", the dex hard-codes content://com.truecaller, and the
    // com.truecaller.account type clashes, so a clone cannot install next to stock.
    // 2026-10-18: GmsCore support and Spoof signature are on by default (owner): Google sign-in,
    // Drive backup and push need them on a re-signed build.
    // 2026-10-18 (#52/#53, 26.40.5; smoke test + CLI disassembly with the default set + Hide business
    //   media, no -f, all Applied):
    //   - Disable ads overrides "featureAdsOnOfferHub" off in the resolver: no "Recommended Offers"
    //     row (OfferHubActivity, ads-router offer feed) and no offer hub deep link.
    //   - Hide business media (opt-in): the BusinessDetailsModel constructor (toString prefix
    //     "BusinessDetailsModel(description=" + ", brandMedia=") gets a new empty ArrayList as
    //     brandMedia; the static BusinessDetailsScreen (strings "BusinessDetailsScreen" +
    //     "BusinessDesTitle") clears its Function2 video thumbnail slot. Verified campaign cards: 7
    //     toggles off (featureBizVerifiedCampaigns, ...ForOutgoingCalls, ...InRevampedInCallUi,
    //     ...sCarouselACS, ...sDetailsView, ...sCarouselDetailsView, ...sDV3), because each surface
    //     ORs its own toggle with the master. featureBizPACSFeaturesRevamp can still enqueue a
    //     campaign prefetch (no display). Message ID campaigns are left alone.
    //   - Disable telemetry: every getBoolean("featureCleverTap") outside com.truecaller.qa reads
    //     false (SDK init, second gate, CRM push handler, CleverTapRefreshWorkAction). Firebase in
    //     bytecode, not the manifest: the measurement config's Boolean get(String) answers TRUE for
    //     firebase_analytics_collection_deactivated and FALSE for
    //     google_analytics_adid_collection_enabled; the Crashlytics arbiter (key + "Crashlytics
    //     automatic data collection ") ()Z getters return false; the Sessions manifest override
    //     returns FALSE.
    //   - tagging5 (GET /v1/tags, the caller-ID tag catalogue) is not ads and stays.
    //   - Backup (Google Drive via Google sign-in) has no client-side fix: it needs GmsCore support
    //     and MicroG RE.
    //   - Restore classic call log (experimental, opt-in) also keeps the classic list's swipe actions
    //     (right = call, left = SMS): the classic lists' shared RecyclerView setup (the one ()V method
    //     calling addOnItemTouchListener -> addItemDecoration -> setItemAnimator -> setHasFixedSize in
    //     that order) attached the swipe helper (checked by its "ItemEvent.SWIPE_START" event) only
    //     while "featureFavouriteContacts" was off; the read's result is forced to 0 before its
    //     if-nez. The toggle itself is not overridden, so the Favourites UI is unchanged. The
    //     redesigned (Compose) call log has no row swipe in stock 26.40.5 (its swipe-to-delete is
    //     coded but switched off), which explains the user report; not runtime-tested.
    //   - Rule 12 (GmsCore support, default on): 5 strings lose their surrounding quotes and
    //     string/Dismiss + string/dismiss come back as string_0x7f14030a / string_0x7f140dc9 (same
    //     IDs, no by-name lookup found); no control characters lost.
    // 2026-10-19 (issue list; smoke test, not runtime-tested): Enable Premium step 4 - the
    // (PremiumFeature, Z)Z availability check now returns false at once for CALL_ASSISTANT and
    // FAMILY_SHARING instead of falling through to the stock check: with the premium state
    // forced, the stock check offered both as unlocked even though Truecaller's servers do not
    // back them (and a forced Call Assistant would let "Assistant"-handled spam calls ring
    // through). The stock check (with the server's kill-switch list) stays below the early
    // returns, unreached.
    // 2026-10-14 (#53, 26.40.5, smoke test only, not runtime-tested):
    //   - Disable ads step 4: the call log's "Truecaller Premium / Upgrade for an ad-free
    //     experience" row is the Ads V2 call log list slot (AdPlacement CallLogScreen.ClList) drawing
    //     its AdPlaceholderType.Premium backfill when no ad fills it; the ads module ignores Premium.
    //     The Ads V2 placement check (Object return, (AdPlacement, continuation), exact string
    //     "featureAdsV2OnClList", ar0.a here) returns Boolean.FALSE at once. All its callers (call log
    //     list slot and ad positions, call log promo, message list, details view, caller ID, in-call,
    //     PACS) then lay out and load nothing. The global Ads V2 switch (ar0.c) is left alone.
    //   - Hide Messages tab (opt-in): hideBottomBarTabs now refuses only CALLS. The builder class's
    //     "default_tab_on_launch" getter (()BottomBarButtonType) returns CALLS; its selectTab
    //     ((BottomBarButtonType, Z)V calling setSelectedItemId) swaps MESSAGES for CALLS, so the
    //     launch tab, SMS notification / deep-link intents (ARG_FRAGMENT_ORDINAL) and the back
    //     button land on Calls (selecting a missing tab on a fresh start left the screen empty, and
    //     back kept "returning" to the old default). A new helper after the builder's
    //     check-cast to BottomBarView (kept) collapses the bar with fewer than two tabs (see below).
    // 2026-10-16 (#61, 26.40.5; smoke test + CLI decompile check with the reporter's 14 patches, all
    //   Applied; not runtime-tested, because the Calls screen needs SMS registration): Hide Messages tab
    //   no longer sets the bar GONE. TruecallerInit is edge to edge and only the bar (Material
    //   BottomNavigationView inset listener, bottom padding += nav bar inset) pads for the navigation
    //   bar; the coordinator with the Calls pill and FAB ends at the bar's top (barrier), so a GONE
    //   bar put them behind 3-button navigation. The helper keeps the bar VISIBLE, sets its children
    //   (the tab menu) GONE and its minimum height to 0, saved in a new public Integer field on
    //   BottomBarView (morpheSavedMinHeight) and restored when two or more tabs come back.
    // 2026-10-14 (#52, 26.40.5, smoke test + CLI disassembly, not runtime-tested): Fix T9 contact search
    //   (opt-in) clones the static RefreshT9MappingWorker helper ((Context)V with "RefreshT9MappingWorker.RebuildAll",
    //   w6j.f here) as public morpheRefreshT9Incremental with Boolean.FALSE, called right after super.onCreate in
    //   TruecallerInit; the unique job uses ExistingWorkPolicy.REPLACE, so launches do not stack.
    // 2026-10-14 (#53, 26.40.5, smoke test + CLI disassembly, not runtime-tested): Hide Premium tab also hides the
    //   Settings "Premium" row, and Hide Wear OS settings hides "Truecaller for Wear OS": every
    //   CategoriesSettingsState constructor (a7a here, found by its toString prefix) stores false for
    //   isPremiumItemVisible / isWatchItemVisible (fields mapped through toString's outlined append order).
    // 2026-10-15 (#53, 26.40.5; smoke test + CLI decompile check; emulator: 2 logged-out cold starts,
    //   no crash, no GMA init error; the Contacts-tab row and logged-in ad traffic were NOT checked at
    //   runtime because Truecaller needs SMS registration): Disable ads step 5 forces the
    //   master "ads allowed" check ()Z (strings "qaForceAds" + "adsDisabledUntil", static kt50.Y here,
    //   inlined AdsAvailability.shouldShowAds) to false; step 6 overrides four toggles in the resolver
    //   (fho.a): "featureAdsOptimisationOnListView" on (contacts yoc.<init> and classic call log g68.F
    //   then ask kt50.Y instead of always adding the "Explore Truecaller Premium" slot),
    //   "featureAdsRestrictCampaignProcessing" on (a30.a/b return null: no ads-segment-profile keywords
    //   or launch prefetch), "featureConfigManagementSystem" off (no ads-config-engine sync) and
    //   "featureEnableOfflineAds" off (no ads-router offline ads sync). All four keys are exact
    //   const-strings read through fho.a. tagging5 (caller ID tags) is left alone. With kt50.Y false,
    //   rewarded ads are off too (owner decision) and p10 skips GAM init when
    //   featureDisableGamInitForPremium is on; the ad load paths still start GAM themselves.
    // 2026-10-19 (26.40.5; smoke test + CLI disassembly with the default set, no -f, all Applied;
    //   not runtime-tested): Disable contact upload (default on).
    //   - The two methods that hold the selection "data_type = ? AND data_phonebook_id NOT NULL AND
    //     data8 = ?" and pass it to ContentResolver.query (the FetchImContactsWorkAction branch of
    //     jc.a, messenger GetUsers lookup; ContactsPremiumStatusFetchWorkAction z5s.p, Premium
    //     presence lookup) now query with " AND 0" appended, so they read no numbers. The patch
    //     requires exactly 2. With no numbers, jc returns Success (o9q) and z5s.p returns Unit,
    //     which its work action (x6c) turns into Success, so WorkManager does not retry.
    //   - "featureCallAssistantNumberSync" off in the resolver (fho.a): the should-sync check
    //     (wv7.d) is false and the work action returns Success before wv7.c builds the
    //     SetWhitelistNumbersRequestDto (api/v1/users/setWhitelistNumbers). The patch fails if the
    //     DTO class or a resolver read of the key is gone.
    //   - "featureContactEditorNameSuggestion" off: NameSuggestion.isVisible is false, the editor
    //     hides the checkbox, and both save paths (lec, z20) enqueue the upload only when it is
    //     visible and checked. MOBILE_CLIENT and SURVEY suggestions, local contacts, T9, caller ID
    //     (/v2/search, /v2/bulk), backup and PhonebookSyncWorker are untouched.
    // 2026-10-22: updated to 26.41.5 (versionCode 2641005, signer CN=truecaller SHA-1
    // 0ac1169a...1f25e31 as above; replaces 26.40.5). All 36 existing fingerprints resolve with the
    // real matcher (33 unique, 3 multi-match by design); the toggle resolver is lmo.a now. Four new
    // patches, all toggle overrides at the start of a resolver, each key first required to be read
    // there (the patch fails otherwise). Verified by TruecallerSmokeTest, FingerprintProbe (all
    // 37 fingerprints resolve) and a CLI decompile check (all 22 patches Applied without -f; the
    // Internal resolver starts with 32 key blocks, the Firebase one with 1; 378 changed methods,
    // all explained). Emulator: cold start of stock and patched to the registration screen, no
    // crash; the new patches' effects were not observed, because the Calls, after-call and home UI
    // need SMS registration, which the emulator cannot do. Without MicroG RE, GmsCore support makes
    // "Get started" fail with "Age verification failed" (stock reaches the dialer-role prompt).
    // (Cause corrected 2026-12-14: Spoof signature exposes a Remote Config age check; see the 2026-12-14 note below.)
    //   - Disable auto-launch (default on): "featureAutoAppLaunchPassive" off. That server
    //     experiment opens the app (VIEW deep link, FLAG_ACTIVITY_NEW_TASK) while the screen is off
    //     for passive users after N inactive days; off keeps everyone in the control group.
    //   - Disable nags (default on), off: featureDefaultDialerInterstitial,
    //     featureDefaultDialerPermanentSpace, featureNotificationsPermissionBanner (3 reads),
    //     featureDOOABanner, featureDisableBatteryOptimizationBanner,
    //     featurePeriodicallyCheckPermissions, featureRatingsAndReviewsSurveys,
    //     featureBlockSurveyFlow, featureFeedbackSurvey (Family Protection). featureReduceValueForNonDd
    //     is deliberately left out.
    //   - Hide promotions (default on), off: featurePersonalSafetyPromo (Guardians home promo),
    //     featureAcsWhoViewedMeBanner (after-call upsell banner), featureReferralNavDrawer,
    //     featureRedeemPromo (1 read with the key right before the call, 2 with the const-string
    //     hoisted; the read check needs one). Left out: featurePersonalSafetyMenuItem and
    //     featureTruecallerNewsMenuItem (catalogue only, 0 reads) and featureChatWithZipZipMenuItem
    //     (the Help "Chat with us" support row, not a promotion). The Firebase experiment toggle
    //     "DisableWVMNotifications_65487" reads TRUE in the Firebase resolver ((String,
    //     FeatureState)Z with an invoke-interface (String, Z)Z and no SharedPreferences reference;
    //     h4k.a here), so the Who-viewed-me notification check (ux90.k) bails out. A new experiment
    //     suffix fails the patch.
    //   - Hide after-call screen for contacts (opt-in, owner decision: the after-call screen never
    //     shows for phonebook contacts on incoming or outgoing calls): featureShowACSAllIncoming and
    //     featureShowACSAllOutgoing off (4 reads each). The ACS rules (gl.b here) show it for a
    //     phonebook contact only when the user's afterCallForPbContacts AND the matching toggle are
    //     on, so contacts lose it even with that setting on. Missed calls, unknown numbers and the
    //     user's prefs (afterCall, afterCallForPbContacts, afterCallForNonPbContacts) are untouched;
    //     no pref is written.
    // 2026-10-23 (#71, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 3 new fingerprints
    //   OK-unique; NOT runtime-tested, the call log needs SMS registration): Show caller number in
    //   call log (opt-in, owner-approved). The revamped call log's row mapper ((List) public, kept
    //   CallLogHistoryItem.HistoryEntry enum reads ContextAction SAVE_CONTACT -> Name UNKNOWN ->
    //   SubtitleLabel RECORDING -> WHATSAPP_VIDEO in that order; b98.G here) builds each row with one
    //   invoke-direct/range HistoryEntry.<init>. Fields come from the toString labels
    //   ("CallLogHistoryEntryData(primaryHistoryEventId=" / "HistoryEntry(id=" prefixes, replayed
    //   append order through the outlined helpers; phonebookId J, normalisedNumber, countryCode,
    //   name, spamScoreLabel, blockReasonLabel String, isSpam, isBlocked Z) and the row constructor's
    //   stores; the mapper must pass the model's normalisedNumber as the row's. At the join of the
    //   subtitle label branches (first two instructions write two free registers, checked) a new
    //   static morpheCallLogSubtitle(entry, label) on the mapper's class replaces the label: for
    //   phonebookId 0, not blocked, non-blank name and number, the number (PhoneNumberUtils
    //   formatNumber with the upper-cased countryCode when it is two letters, else E.164), after
    //   " · " when there is a text label (the (String) label class whose superclass is the
    //   subtitle type and whose toString prints "Text(text="). Owner decision: resource labels
    //   (recording, video, WhatsApp, screening, voicemail) stay as they are, without the number.
    //   An Exception in the helper keeps the stock label. Only the revamped call log uses this
    //   mapper; "Restore classic call log" shows the classic list instead.
    // 2026-10-23 (#77, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 3 new fingerprints
    //   OK-unique; NOT runtime-tested, the Premium tab needs SMS registration): Enable Premium crashed
    //   the app on opening the Premium tab. Cause: the tab's view model (PremiumUserTabPaywallViewModel,
    //   amx here) picks its screen in a suspend state chooser (amx.L) that reads isPremium (forced true
    //   by step 2), then the "isSubscriptionOnHoldOrPaused" pref and a PremiumLaunchContext.Static
    //   constant; premium and not paused built the Entitled state (toString "Entitled(subscriptionFetchResult="),
    //   whose subscription management view model expects a real purchase and threw in an unhandled
    //   viewModelScope launch on the server's FREE data. Fix (owner's choice), Enable Premium step 8:
    //   only in that chooser (strings "isSubscriptionOnHoldOrPaused" + an sget of the kept
    //   PremiumLaunchContext$Static; the patch also requires it to build the Entitled and the Paywall
    //   ("Paywall(subscriptionFetchResult=") states and to call the step 2 getter exactly once) the
    //   isPremium result is overwritten with false right after its move-result, so the tab builds the
    //   Paywall state (the plans) as on a stock free account. No other premium input decides the
    //   screen. All other isPremium readers keep the forced true. Side effect: a real subscriber who
    //   also enables Enable Premium sees the plans screen in the Premium tab instead of their
    //   subscription screen; managing the subscription in the Play Store still works.
    // 2026-10-24 (#76, 26.41.5; TruecallerSmokeTest + FingerprintProbe, the 2 new fingerprints
    //   OK-unique; NOT runtime-tested, the call log needs SMS registration): Hide call log filters
    //   (opt-in, owner-approved). The revamped call log's filter row (chips plus the SIM selector) is
    //   one static Compose function (a050.e here; matched by the exact string "filtersStartPadding",
    //   static, void and its 11 parameter types); it returns at once, before its restart group, so it
    //   emits nothing in either mode (pinned, or the LazyColumn item "call_log_filters"). The selected
    //   filter is an in-memory StateFlow (initial NONE, reset to NONE by TruecallerInit.onCreate, never
    //   persisted; the SIM choice likewise), but the missed call / voicemail / assistant intent extras
    //   select a filter through one setter, which would leave the list filtered with no chips to undo
    //   it. That setter (ud8.f(FilterType) here, the (kept com.truecaller.calllog.api.FilterType)V
    //   call after "set_missed_filter" and FilterType.MISSED in TruecallerInit.onNewIntent; onCreate
    //   calls the same one) now always selects NONE, the value behind the All chip.
    // 2026-10-26 (#90, 26.41.5; TruecallerSmokeTest + CLI decompile check, exactly these 2 methods
    //   change; emulator: 2 cold starts with both + Disable ads/telemetry/Enable Premium, no crash or
    //   linkage error; the rows themselves NOT runtime-tested, the call log and inbox need SMS
    //   registration; with Restore classic call log the revamped builder is not used): Hide
    //   frequently called contacts and Hide important senders (both opt-in). Both screens are Compose LazyColumns built in R8-merged Function1
    //   lambdas (invoke(Object)Object), which add each optional item as a const-string key passed to
    //   a static void item helper behind a branch that jumps past it. Anchors are the exact item keys:
    //   "frequent_contacts_id" (qh8 here; if-eqz on the row's show flag) and
    //   "important-senders-header" (c67 here; if-lt on importantSenders.size() against 6, the list
    //   read from the BusinessHomeScreenState field that its toString prints after
    //   ", importantSenders="). The shared skipLazyListItem inserts "goto <guard target>" right
    //   before the guard; it checks the key is loaded once, the guard is the nearest branch after
    //   the previous item that jumps past the item helper call without skipping the next item, and
    //   nothing else jumps into the item. The Categories row, the section titles (kc4.A here) and
    //   Recents are untouched.
    // 2026-11-02 (#98): updated to 26.42.5 (versionCode 2642005, owner-supplied APKCube .apks merged
    //   with APKEditor, arm64; signer CN=truecaller, cert SHA-256 7712b5f2...4913ae as pinned). 26.42.5
    //   added a local override read (a SharedPreferences contains(key) + getBoolean(key) behind a
    //   flag check) to all three (String, FeatureState)Z resolvers (doo.a SharedPreferences store,
    //   f5k.a Firebase experiments, rpq.a default only), so the old "reads SharedPreferences" /
    //   "never touches SharedPreferences" split matched three and zero methods and Hide promotions
    //   failed on FirebaseFeatureToggleResolverFingerprint. The keys did not move (every overridden
    //   key is read through the same store as in 26.41.5). FeatureToggleResolverFingerprint now
    //   matches every concrete (String, FeatureState)Z method and every override goes into each
    //   resolver; requireFeatureToggleRead accepts a read through any of them.
    // 2026-11-02 (#114, 26.42.5; TruecallerSmokeTest + CLI disassembly, NOT runtime-tested: the
    //   incoming call screen needs a real call): Swap call answer and decline buttons (opt-in). The
    //   incoming call buttons composable (iis.d here; the only static void method loading both test
    //   tags "rejectCallButton" and "answerCallButton") places both swipe buttons in one Box with
    //   the same alignment and moves them sideways with offset(x = -/+ width / 3.5). The x of the
    //   (Float, Float, Int, Modifier)Modifier offset call right before each tag is negated, so answer
    //   sits left and decline right. Each button is dragged in any direction (progress is the drag
    //   distance), so the gesture does not depend on the side. The PiP actions are not changed.
    // 2026-11-02 (#113, 26.42.5; TruecallerSmokeTest + CLI without -f with all 28 patches + apkanalyzer
    //   disassembly of hk8/h09/tb6 invoke; patched cold start reached WizardActivity with no
    //   VerifyError and `cmd package compile -m verify` passed; the haptics themselves NOT
    //   runtime-tested, they need a real incoming call): Disable call button haptics (opt-in), three
    //   sources. 1) Completion: each call UI action handler dispatches new p89(CallUIHaptic.X) to
    //   m89.b and then reports an analytics enum; the dispatch is removed in the handlers that report
    //   ACCEPT or REJECT of CallUIActions, CallUIDetailsViewAction or CallUIPipActions (6 sites in
    //   hk8/h09, found by walking back from the enum read to the CallUIHaptic read on the same
    //   straight-line path; CONFIRM/REJECT must match). HANGUP and KEYPAD_END_CALL keep the same REJECT
    //   haptic. 2) Drag start and 3) drag vibration live in the R8-merged Function1 lambda (tb6 here)
    //   that the incoming call composable passes as the function references
    //   "onCallUiSwipeButtonDraggingStateChanged" / "onDraggingProgressChanged" (the last constructor
    //   argument is the switch case): the CallUIHaptic.CLICK dispatch behind "state != IDLE" is
    //   removed, and the progress is set to 0 right before its cmpg-float against 0.1f, so the
    //   handler always takes the stop path (j99.a, Vibrator.cancel) and never starts the looping
    //   one-shot.
    // 2026-11-02 (#116, 26.42.5; TruecallerSmokeTest + CLI without -f + emulator with Truecaller
    //   holding the dialer role: the patched heads-up shows Answer left / Decline right and the left
    //   button answers; stock shows Decline left): Swap call answer and decline buttons now
    //   also swaps them in the incoming call notification. The builder (m5m.x here; the only static
    //   void method with "incoming_calls", "Answer" and "Decline") asks a ()Z check (sy8.a: SDK 31+,
    //   Firebase experiment "featureCallStyleNotifications_44143", maker/device not excluded) whether
    //   to build Notification.CallStyle.forIncomingCall (ry8) or its own RemoteViews class (itd).
    //   CallStyle fixes decline first with red/green styling, so it cannot be swapped; the reporter's
    //   screenshot shows that style. The check's result is forced false right after its move-result
    //   (the patch requires the false path to build a class whose constructor inflates RemoteViews),
    //   and a resource part moves @id/button_answer in front of @id/button_decline in
    //   res/layout/notification_call_incoming.xml (icon row, also inside the Android 12 big layout)
    //   and notification_call_incoming_big.xml (older text-button layout), swapping their
    //   layout_margin* attributes so the spacing stays. Intents are bound by id, so label, colour and
    //   action move together. Side effect: users who had the system call style get Truecaller's own
    //   notification design; the ongoing call notification is unchanged.
    //   #115 (Disable splash screen): not implemented. TruecallerInit's theme
    //   (Theme.Truecaller.Splash: windowSplashScreenBackground + BrandingImage on v31, a windowBackground
    //   drawable before) only styles the system starting window; tje.U setTheme()s the real theme
    //   before super.onCreate, and there is no SplashScreen API, keep-on-screen condition, pre-draw hold
    //   or timed splash activity. The Lottie "Page_SplashScreen" is a one-time onboarding wizard page.
    // - 2026-11-02 (26.42.5): "Patch settings" (default on; named "Heval Controls" until the
    //   2026-11-03 UI rename) with 12 runtime switches. Entry: a "Patch settings" row after Help on
    //   the main Settings screen, added by
    //   extensions/truecaller HevalControlsEntry.addRow(root) right after super.onViewCreated in
    //   CategoriesFragment.onViewCreated (kept class name + "Missing required view with ID: "; the
    //   row finds Help/About by the resource entry names item_help/item_about and copies Help's
    //   style). Converted (Manager name, description and default unchanged; each switch defaults
    //   on): Hide promotions, Disable nags, Disable auto-launch, Hide after-call screen for
    //   contacts and Hide family button (each toggle override gets the feature gate between the key
    //   match and the forced value, in all three resolvers); Hide business media (the toggles, a
    //   gate at the screen's entry, and morpheBrandMedia(list) on the model class because its
    //   constructor has no local register); Disable update prompts, Hide Assistant tab and Hide
    //   Scam feed (gate at index 0); Hide Blocking tab, Show caller number in call log and Fix T9
    //   contact search (stock path at index 0 of their own generated helper). Off = stock code
    //   path. Verified: smoke test (gate shapes, registry, manifest, entry call), CLI without -f
    //   (all 20 patches applied), apkanalyzer smali of onViewCreated, doo.a, the tabs helper and
    //   morpheBrandMedia, aapt2 manifest (provider exported=false initOrder=1000, activity
    //   exported=false) and string values (identical to a GmsCore-only build). Emulator (7756584):
    //   2 clean cold starts, InitProvider ran, the settings screen (opened directly) lists the 12
    //   switches with 6 Restart badges, a toggle persists, Pause all and Reset work. The Settings
    //   row itself needs a phone-verified account, so it is checked in bytecode only.
    //   The host is a hard dependency of the 12 converted patches (featurePatch dependsOn it): if
    //   the Settings entry anchor (CategoriesFragmentViewCreatedFingerprint) drifts, all 12 fail
    //   loudly, not only "Patch settings" - accepted, the target is pinned. Root Mount: the host is
    //   available there too (it was UNAVAILABLE, which would have taken the 12 patches away); mount
    //   keeps the stock manifest, so InitProvider/HevalControlsActivity are not registered, the
    //   engine starts lazily on the first hook, the crash guard stays off, and HevalControlsEntry
    //   skips its row when getActivityInfo finds no activity (features stay at their defaults).
    //   Rule 12 (2026-11-02): the string baseline above was GmsCore-only, so a build with ONLY
    //   "Patch settings" + "Disable nags" (CLI without -f, both applied) was diffed against stock:
    //   the aapt2 string pool is byte-identical; the only table change is 36 entry names of
    //   case-colliding pairs renamed to <type>_0x<id> (17 id pairs such as toolbar/toolBar,
    //   standard/STANDARD, plus string/dismiss + string/Dismiss), values unchanged. A GmsCore-only
    //   build renames exactly the same 36 entries, so it is the shared re-encode, not this patch;
    //   item_help/item_about keep their names.
    // - 2026-11-03 (26.42.5): Heval Controls phase 2, 8 more runtime switches (20 in total; Manager
    //   name, description and default unchanged, each switch defaults on, off = stock code path):
    //   Hide Messages tab (its tabs helper, the default tab getter and selectTab gated at index 0,
    //   and morpheShowBottomBarWithTwoTabs returns at once while off unless this process collapsed
    //   the bar, which it then restores) and Hide Premium tab (its tabs helper, and the Settings
    //   state stores isPremiumItemVisible through a (Z)Z helper r8a.morpheHide_isPremiumItemVisible)
    //   - both restart; Restore classic call log (gated toggle override, swipe guard through
    //   z78.morpheClassicCallLogSwipe(Z)Z; restart); Hide call log filters (gate at index 0 of the
    //   row composable g660.c and of the filter setter td8.f; restart, so an open call log screen is
    //   not flipped mid-composition); Hide frequently called contacts and Hide important senders
    //   (skipLazyListItem now emits "if-nez isEnabled, :skip_item" before the stock guard, scratch
    //   register from findFreeRegister: v3 in ph8.invoke, v15 in b67.invoke); Disable call button
    //   haptics (each answer/decline and drag-start dispatch is kept and jumped over while on, the
    //   drag progress goes through tb6.morpheCallButtonDragProgress(F)F); Swap call answer and
    //   decline buttons (offset x through iis.morpheSwapCallButtonOffset(F)F, the call style check
    //   through m5m.morpheSwapCallButtonsCallStyle(Z)Z). The notification layouts are no longer
    //   edited in place (supersedes the 2026-11-02 #116 resource note): the resource part adds
    //   <name>_heval_swapped copies of the 9 notification_call_incoming* layouts (the 2 button
    //   layouts swapped, the 7 including layouts include the swapped copies) and leaves the stock
    //   files untouched; the patcher assigns the new ids at encode time (0x7f0d0ae6..0aee here), so
    //   itd.<init> passes each of its 6 RemoteViews layout constants (checked against
    //   resourceId(LAYOUT, name)) through extensions/truecaller SwapCallButtons.layout(I)I, which
    //   answers getIdentifier(<entry name>_heval_swapped) while on and the stock id while off.
    //   Verified: TruecallerSmokeTest (registry of 20, every gate/skip/helper shape, stock and copy
    //   layouts), HevalControlsTest (skip gate, value helper), CLI without -f (defaults + all 20
    //   features applied), apkanalyzer smali of every site above, aapt2 resource table (9 new
    //   layouts, stock ids unchanged) and xmltree (stock layouts decline-first, copies answer-first,
    //   copy includes point at the copies). 2026-11-03 emulator (patched build of the release batch, stock control): the Patch settings screen lists all 20 switches and a toggle is stored.
    // 2026-11-03 (#116 follow-up, 26.42.5; TruecallerSmokeTest + CLI without -f + aapt2 xmltree,
    //   emulator 2026-11-03: Answer left and Decline right fully inside the card at font scale 1.0 and 1.3, stock order with the switch off): with Swap call answer and decline buttons on, the Android 12+ heads-up
    //   clipped the bottom of Truecaller's text buttons (the system caps a decorated custom view at
    //   136dp, 96dp of content; notification_call_incoming_big needs ~95dp). In the
    //   notification_call_incoming_big_heval_swapped copy only, the button row's marginTop is 8dp
    //   (stock 16dp), it gets marginBottom 8dp (stock none) and its three buttons are 40dp high
    //   (stock @dimen/notification_call_button_big_height, 44dp, a dimen left untouched): ~91dp.
    //   The stock layouts and the collapsed copy (44dp icon buttons, within its 48dp) are unchanged.
    // 2026-11-03 (#120, 26.42.5; TruecallerSmokeTest + CLI without -f + apkanalyzer smali, NOT run
    //   on a device: the profile menu needs a registered account): "Hide profile menu items"
    //   (opt-in) registers five Patch settings switches, all off by default, in "Profile menu". The
    //   menu (UsersHomeActivity) keeps only MenuItemUiState rows with isVisible; each of its
    //   constructors (toString "MenuItemUiState(item=", zrr) passes (item, isVisible) through
    //   zrr.morpheProfileRowVisible, which answers false for the kept MenuItem constants
    //   ANDROID_WATCH / INVITE_FRIENDS / CONNECT_WITH_US / HELP while their switch is on.
    //   MenuItemsViewState ("MenuItemsViewState(groups=", esr) drops empty groups through
    //   esr.morpheDropEmptyProfileGroups while any row switch is on, so no section divider is left.
    //   The Premium banner is the "Enabled(iconRes=" row state (fmj) titled
    //   usershome_premium_section_premium_member / _upgrade_to_premium (ids via resourceId; a
    //   builder of fmj with each id must exist): every static renderer whose first parameter is the
    //   row state interface (gmj) and that tests for fmj (svy.f) starts with
    //   fmj.morpheHidePremiumBanner, which returns the "Disabled" object (emj) instead. The Settings
    //   Wear OS row stays with "Hide Wear OS settings"; the featurePromptWearApp toggle is untouched.
    // 2026-11-04: updated to version 26.43.5 (versionCode 2643005; APKMirror arm64-v8a +
    //   armeabi-v7a bundle merged with APKEditor, same CN=truecaller cert 7712b5f2...13ae). Two
    //   patches needed a fix, the rest apply unchanged:
    //   - Disable call button haptics: R8 outlined the onDraggingProgressChanged case of the merged
    //     function reference lambda (pc6) into a private b(Object)Object, so the case is now only
    //     invoke-direct {this, arg}, b; move-result-object; return-object. The case lookup follows
    //     such a delegate to a method of the lambda itself and searches its body for the 0.1f
    //     compare (anchors unchanged: the kept handler name, the function reference constructor
    //     shape and the 0.1f float compare).
    //   - Hide business media: BusinessDetailsModel (a57) gained a trailing contactId (Long), so the
    //     constructor is matched by its six leading parameters (exactly one must match); brandMedia
    //     is still p6.
    //   Verified: TruecallerSmokeTest and HevalControlsTest (18) pass; the CLI without -f applies
    //   all 30 Truecaller patches; apkanalyzer shows pc6.b's progress going through
    //   morpheCallButtonDragProgress(F)F before cmpg-float, a57.<init> starting with
    //   morpheBrandMedia(p6), the same overrides (26 gated) in all three resolvers (nso.a, s8k.a,
    //   zuq.a), CategoriesFragment.onViewCreated calling HevalControlsEntry, 6 SwapCallButtons.layout
    //   calls in bwd.<init>, and the profile menu helpers on jxr / oxr / opj (called from o6z.f).
    //   Rule 12: all 307,364 string values are identical to stock; the only table changes are the
    //   same 36 case-collision renames as before and the 9 _heval_swapped layouts. Not run on a
    //   device (owner tests on the phone after the pre-release).
    // 2026-11-05 (#126): "Hide poor network warning" (opt-in Patch settings switch
    //   truecaller.hide_poor_network_warning). The call-UI tooltip mapper's SIGNAL branch (the only
    //   method that passes CallUITooltipViewModel$Type.SIGNAL to a tooltip constructor, 26.43.5
    //   Lwb9->invokeSuspend) now returns the same no-tooltip object it already returns for another
    //   state (Ljb9.a) while the switch is on; the call is untouched. The state class is
    //   R8-renamed, so the patch anchors on Type.SIGNAL and the constructor shape. Smoke test + CLI
    //   without -f + apkanalyzer verified; no runtime call is possible on the emulator.
    // 2026-11-05 (#125): "Turn off Ad Campaign Analytics" (opt-in). Privacy Center's
    //   biz_privacy_vc_events preference is read with a true fallback in three places (the settings
    //   row state, the verified-campaign clickstream gate and the carousel clickstream gate); the
    //   patch passes false as the fallback of each read, so the toggle starts off and stays
    //   user-changeable (the putBoolean writer is untouched). Smoke test verified.
    // 2026-11-06 (#125 follow-up, "Privacy tab"): "Privacy defaults" adds five switches under a new
    // Privacy category that force the privacy-preserving fallback of the Privacy Center toggles:
    // availability_disabled -> true, showProfileViewNotifications / fraudMessageLoggingOptIn /
    // supernovaOptIn / verifiedBusinessCallLogsOptIn -> false. Each switch gates every boolean read
    // of its key (the generic getBoolean(settings, key, fallback) helper and plain
    // SharedPreferences.getBoolean(String, boolean); the putBoolean writers are untouched), so a
    // stored choice still wins. The two "profiles privately" toggles have no local preference key
    // and are not covered. Smoke test asserts a gate on every read of the five keys; CLI without -f
    // applied the patch and apkanalyzer shows the gate in dh.b.
    // 2026-11-07 (audit fix): Privacy defaults matched every boolean read whose key register had the
    // same number, so unrelated reads were gated (m53.d backup_enabled / blockCallNotification,
    // ay5.c and fhj.b featureAvailability), and it used the shared fallback register as its gate
    // scratch, changing later reads and Privacy Center state (mfi.c u4y.y/F, i5y) even with the switch
    // off. Now each key gates only the first read after its load, the fallback goes through a
    // per-switch (Z)Z helper and the register is restored after the read (overrideFallback: the
    // literal again, or a saved free local). "Don't share fraud messages" was dropped: every read
    // already falls back to false. Turn off Ad Campaign Analytics uses the same restore (its zero
    // reached mfi.c's move/from16 v16, v8). Smoke test + CLI without -f; the patched m53.d/ay5.c/mfi.c
    // were disassembled: only the privacy reads carry a helper.
    // 2026-11-07 (#134): "Show caller number in call log" has a second switch, "Also for contacts"
    // (truecaller.show_caller_number_contacts, off by default): the subtitle helper skips its
    // phonebookId == 0 test while it is on, so saved contacts get the number after the label too.
    // A separate row for the number is not done (the row is one subtitle line). Smoke test only; the
    // revamped call log needs a registered account, so it was not seen on the emulator.
    // 2026-11-06: "Block marketing notifications" (opt-in). Push types are dispatched by string:
    // FS_NEWS, EVENT_CHANGE, OPEN_RACE_STAGE, NEWS_ARTICLE, USER_DATA_SYNC and INFO; INFO is the
    // generic promotional push (URL + big picture). HandlerInfo.process is the only place that
    // posts it, so the switch gates it to return-void. Smoke test asserts the gate and the stock
    // body; CLI without -f applied it and apkanalyzer shows the gate. (The earlier "harness cannot
    // see this class" note was a stale bundle: a rebuilt bundle passes.)
    // 2026-11-08 (26.43.5): Hide promotions also gates the per-context referral (String)Z gate
    // (anchored on "featureReferralNavigationDrawer" + "featureGoPro" + getBoolean), Disable nags adds
    // featureInvalidProfileNotification, new opt-in "Disable Who viewed me" (featureWhoViewedMe), and
    // Disable telemetry reads four first-party reporting toggles as off. Smoke test only; not run on a device.
    // 2026-11-16 (26.44.6, issue #163): Hide promotions also gates FeedbackItemView$DisplaySource
    // .shouldShowShare() and .shouldShowInviteFriends() (kept names, plain enum methods, answer false),
    // so the "Share Truecaller with your friends" card above Search history goes; shouldShowFeedback
    // (rate us) stays stock. Smoke test + CLI checked; runtime NOT_RUN.
    // 2026-11-18 (issue #167, written on 26.44.6, verified on 26.45.5): new "Hide surveys" (switch truecaller.hide_surveys, on by default,
    //   no restart). The surveys ("Did we show the right name?" and the like) come from the server with the
    //   contact (ContactSurveyEntity), so there is no text to anchor on. The patch makes the survey
    //   eligibility check (Z, (state, ContactSurveyEntity, SurveyConfig): frequency and per-number
    //   cooldown passed; matched by the two kept parameter types and the Z return, OK-unique in the
    //   probe; g740.O in 26.45.5) answer false. Its only callers are the survey start and the "has a
    //   survey" check (g740.e0),
    //   which the legacy details view fragment, the Compose survey view model and the block and
    //   after-call hosts use, so surveys stop in every context, not only on the details screen. The
    //   Compose details list still adds its Survey component (statically traced, not seen on a
    //   device). "Share this name with Truecaller?" is not in the APK's strings or resources, so
    //   it is taken to be a server survey; DetailsViewComponent.Feedback (resource "Suggest a better
    //   name") is untouched. Smoke test + CLI checked; runtime NOT_RUN.
    // 2026-11-12: updated to 26.44.6 (versionCode 2644006, Google Play arm64 merged, same signer). Probe:
    // every fingerprint unique as before except the bottom bar builder, which no longer builds a tab
    // array: the tab list now comes from a new assembler call (isFamilyAdmin, MemberRole, three badge
    // counts, flag -> List), already cut to five tabs. The builder is matched by that call shape; the
    // Hide Premium / Blocking / Messages tab helpers now filter the finished list (a hidden tab no
    // longer lets a sixth one move up). Smoke test + CLI without -f; not run on a device.
    // 2026-11-12 (#150): "Hide inbox cards" (opt-in Patch settings switch truecaller.hide_inbox_cards,
    //   no restart). The Messages inbox's LazyColumn builder (26.44.6 Le7d.invoke; matched by the
    //   "filteringMessagesBanner" key plus the BannerItem getFilterType / isCleared and ArrayList.isEmpty
    //   calls, OK-unique in the probe) checks isEmpty() on the banner list filtered by the current
    //   filter and isCleared() before the card carousel (item key 1111111); the skip gate sits right
    //   before that if-nez and jumps to its target. The other inbox banners are untouched. Smoke test +
    //   CLI without -f + apkanalyzer verified; not run on a device.
    // 2026-11-14 (#158, 26.44.6): "Tap call history to call" (opt-in switch truecaller.tap_call_history_to_call,
    //   no restart). The revamped call log sends row events to one R8-merged Function1 dispatcher
    //   (Lpc6;->invoke). Its ItemClick case (type from the unique "ItemClick(id=" toString; the dispatcher
    //   is the invoke(Object)Object that does instance-of ItemClick and new-instance of a class printing
    //   "ViewProfile(normalisedNumber=", two classes print it) calls the view model's (String)Z selection
    //   check, then builds ViewProfile. The gate sits before the if-eqz on that result: while on and not
    //   selecting, it calls the view model's (String, Z)V call method (the call button's, matched by that
    //   shape plus the CallLogAction.CALLBACK read, unique) with (id, false) and jumps to the branch's
    //   selection path. Other events and selection mode stay stock. Smoke test + CLI without -f verified;
    //   not run on a device.
    // 2026-11-18: updated to version 26.45.5 (versionCode 2645005). Source: APKMirror bundle (.apkm,
    //   arm64 + v7a splits) merged with APKEditor; signer unchanged (CN=truecaller, same SHA-256), so
    //   apkFileType stays APKM and the signatures hash is kept. Probe: every fingerprint as before except
    //   the call log filter row, which gained a selected FilterType (kept type) and a click lambda and
    //   now has 14 parameters (ya.e). Smoke test + CLI without -f (36 patches Applied); runtime NOT_RUN.
    // 2026-11-24 (#181, 26.45.5): "Hide after-call screen for contacts" also covers the server-driven
    //   FullscreenAcsConfig (Firebase fullscreenAcsConfig_26137; kept class and getter names, class
    //   com.truecaller.incallui.utils.FullscreenAcsConfig). Its phonebook getters (Unlocked: IncomingAccept,
    //   IncomingDismiss, IncomingDismissNotification, Outgoing; Locked: IncomingAccept, IncomingDismiss,
    //   Outgoing) are the answer for a saved contact that the callers act on without ever reaching the
    //   rules the two featureShowACS* toggles gate. While the feature is on they answer FacsBehavior.DO_NOTHING
    //   through a static helper added to the config class (the getters have no free register). *PbMissed and
    //   the non-phonebook getters are untouched. Not covered: the WhatsApp after-call and the PACS
    //   reminder notifications (not traced). Smoke test + CLI without -f verified; runtime NOT_RUN.
    // 2026-11-25 (#181, 26.45.5): the same feature now also counts a number that Android's contacts lookup
    //   finds as a saved contact, because Contact.k0() (a phonebook id on Truecaller's own store) is false
    //   for a contact saved without a country code. Found by shape and log text: the caller-ID rules method
    //   ("ACS for phonebook contacts is disabled or ACS for all incoming ..." log text, HistoryEvent,
    //   FilterMatch, Z, Z -> Z) and the FacsBehavior method (string afterCallForPbContacts + a
    //   FullscreenAcsConfig getter call). Three of the four Contact no-arg boolean tests (both in the rules method, the first in the behaviour method) get their result
    //   passed through a helper added to HistoryEvent at the join where the null-contact path meets it
    //   (rules: both tests; behaviour: the first, the isPhonebook flag); the helper calls the extension
    //   AfterCallSavedContacts.isSaved(normalizedNumber, rawNumber) (HistoryEvent fields found through its
    //   toString labels), which needs READ_CONTACTS. Verified: bytecode only (smoke test + CLI without -f);
    //   runtime NOT_RUN.
    // 2026-11-27 (#181, 26.45.5): entry hook in the same rules method: HistoryEvent.morpheSuppressAcs (added;
    //   reads type/contact/normalizedNumber/rawNumber by toString labels, Contact test found in the rules)
    //   -> AfterCallSavedContacts.shouldSuppress returns false early for a saved contact; missed calls (type 3)
    //   only with the opt-in switch "Also hide after-call for missed calls from contacts". Log.d tag
    //   Morphe-Truecaller, no numbers. The default-dialer full-screen path (FullscreenAcsConfig getUnlockedPbMissed /
    //   getLockedPbMissed) answers DO_NOTHING through a second config helper only while both switches are on
    //   (AfterCallSavedContacts.hideMissedBehavior). On that default-dialer path the config picks its
    //   phonebook branch from Truecaller's own contact match only, so a contact found only by Android's
    //   lookup can still get the full-screen screen there. Verified: bytecode only; runtime NOT_RUN.
    // 2026-11-27 (#153, 26.45.5): Disable nags also skips the call-log promo cards "Missed Call Notifications" and
    //   "Ring silent": the three cooldown reads (const-string key_missed_call_notif_promo_last_time x2 /
    //   key_dnd_promo_last_time x1 + (String)Z call + move-result, found by shape; the (String)V writers are left)
    //   pass their result through NagPromos.hideCooldownPromo. Bytecode only; runtime NOT_RUN.
    // 2026-11-26 (#166, #153, 26.45.5): Disable nags also hides the Settings banner "Set Truecaller as your
    //   default caller ID app": the banner picker (the only method returning the kept BannerType enum; its
    //   first ()Z call before the CALLER_ID constant) asks a check of its own class (SDK 30+, CALL_SCREENING
    //   role available and not held) that now answers false behind the Disable nags gate, so the picker
    //   falls through to the other banners; role state and call handling are untouched. Hide promotions
    //   also overrides "featureVerifiedBusinessAwareness" and "featureBizPriorityCallAwareness" (the
    //   "Introducing Verified Business Caller ID" bottom sheet and its call log card) to off through the
    //   toggle resolvers. Verified: bytecode only (smoke test + CLI without -f); runtime NOT_RUN.
    // 2026-11-26 (#187, 26.45.5): GmsCore support no longer rewrites the Google account type in the
    //   contact editor. The shared string rewrite turns every exact "com.google" into "app.revanced", which
    //   made the editor's "Save to" list (AccountManager.getAccountsByType("com.google") in an
    //   ArrayList-returning no-arg method, uc.B) find no real Google account and broke its default-account
    //   mapper (the method comparing "phoneAccount" and "com.google", uc.D), so "Save to Google account"
    //   vanished and saving could fail ("Error while inserting contact"). A third site, the contact details
    //   loader (vi1.invokeSuspend: reads the contacts provider's account_type/account_name and compares with
    //   "com.google"), keeps it too. All three are found by shape (strings, plus the getAccountsByType call
    //   for the list) and keep "com.google"; the sign-in/backup lookups (fsd.I, ksd.f5: GET_ACCOUNTS check,
    //   then getAccountsByType) and library sites stay rewritten. Verified: smoke test (each site found in
    //   the emitted dex; 365Scores smoke test unchanged) + CLI without -f and a dexindex check of the
    //   patched APK: exactly those three methods still hold "com.google". INFERRED, not proven: the
    //   Android 16 failure path (list falling back to Phone only while a cloud default account exists).
    //   Runtime NOT_RUN.
    // 2026-11-28 (#171, 26.45.5): new "Hide subscription offers" (a Patch settings switch, default on, no restart).
    //   Anchor: toString() of the Settings > Premium screen's state data class (string prefix
    //   "PremiumSettingsState(", p2y). R8 outlines the toString, so the toStringFields helper maps the labels
    //   "shouldHideUpgradeCategory=" and "isUpgradeButtonEnabled=" to their boolean fields. Every constructor
    //   store of the first goes through a helper that answers true and of the second one that answers false
    //   while the switch is on, so the fragment hides the Upgrade category (plan purchase buttons) and the
    //   status card's Upgrade button. Manage subscription in Google Play, Cancel web subscription, Refund
    //   policy, support, Redeem promo and plan details stay. The Premium tab paywall and
    //   "featureHidePlanCardsInPaywall" are untouched. Verified: real matcher probe (OK-unique), smoke test,
    //   CLI without -f and decompile (only the state's constructor and the Patch settings registry change).
    //   Runtime NOT_RUN (Settings > Premium needs a phone-verified account).
    // 2026-11-28: updated to version 26.46.7 (versionCode 2646007). Source: Play bundle merged with APKEditor;
    //   signer unchanged (CN=truecaller, same SHA-256), apkFileType and signatures kept. Real matcher probe:
    //   63 fingerprints OK-unique after two fingerprints and two shape checks were re-anchored: Hide business media (R8 narrowed the
    //   screen's video slot parameter from Function2 to an implementor, so that parameter is now matched as
    //   any object type; the strings "BusinessDetailsScreen"/"BusinessDesTitle" are unchanged), Show caller
    //   number in call log (the row mapper became public final, so the access flags are no longer pinned) and
    //   Hide important senders (R8 added an if-nez on List.isEmpty() of the same list between the
    //   `if-lt size, 6` guard and the item; the guard check now walks back past branches that share the
    //   skip target to the if-lt and verifies the extra branch is that isEmpty test). "Tap call history to
    //   call" was re-anchored (the selection branch may face either way; the exit is the selection-true
    //   target, checked against the ViewProfile path's exit) and passes the smoke test. Disable nags also
    //   skips the call-log card "Identify WhatsApp Calls" (#153): the ()Z check holding
    //   "key_whats_app_in_call_log_notif_promo_last_time" plus SharedPreferences.getLong answers false.
    //   Runtime NOT_RUN.
    // 2026-12-12 (#208): "Show Truecaller name for saved contacts" (added 2026-12-08, id
    //   truecaller.show_alt_name_saved_contacts) was removed: the field it surfaced is the saved contact's
    //   own name, and no Truecaller name for a saved contact exists on the client. Do not reuse the id.
    // 2026-12-12 (#234, 26.48.7; static analysis, runtime NOT_RUN): Disable nags also turns off the
    //   recurring "Your profile and settings are now here" call-log tabs tooltip: the toggle
    //   "featureCtTabsMigrationTooltip" (read through the toggle resolver by the coachmark's show-flow)
    //   reads as off, so the show/step combine ends in the DONE state.
    // 2026-12-12 (#232, 26.48.7; static analysis, runtime NOT_RUN): "Hide after-call screen for contacts"
    //   also gates the shared launcher. Every after-call screen is shown through the one class that
    //   implements the kept interface com.truecaller.acs.AfterCallScreen (yl1), by its two
    //   (AfterCallHistoryEvent)V methods (found by interface, exactly two required). The WhatsApp caller-ID
    //   path and the reminder notification receiver reach them without passing the rules hook. Index 0 of
    //   each: null event or null HistoryEvent continues as stock, else HistoryEvent.morpheSuppressAcs
    //   (the same decision as the rules entry hook) true returns before anything is shown.
    //   Fixture for both (#234, #232): Play merged 26.48.7, base sha256 0b888a9a246390c444f53956bd5113e5804f6eb20709509fca17e10c91a88805.
    //   FingerprintProbe on it: 70 rows, 66 OK-unique, 4 known multi-matches, 0 missing.
    // 2026-12-14 (#165, 26.48.7; runtime NOT_RUN): "Floating navigation bar" (opt-in, id
    //   truecaller.floating_navigation_bar, restart required): one invoke-static
    //   FloatingNavigationBar.install(bar) right after TruecallerInit.onCreate's single iput-object into
    //   BottomBarView (after setContentView). At run time the bar moves into a glass FrameLayout and a GONE,
    //   save-disabled placeholder with the bar's id and stock layout params keeps the constraints; no layout
    //   or resource edits. Glass code ported from hxreborn/morphe-patches 55f4dc7 (GPL-3.0, §7(b) credit
    //   kept, see NOTICE). Real probe OK-unique, smoke test, CLI without -f + full comparison; any glass
    //   failure falls back to the stock bar. The emulator cannot reach the main screen (phone verification).
    // 2026-12-14 (26.48.7; correction to the 2026-10-22 line "Without MicroG RE, GmsCore support makes 'Get
    //   started' fail with 'Age verification failed'"): an emulator bisect showed the cause is Spoof signature
    //   (pulled in by GmsCore support). With the original certificate Firebase Remote Config fetches and turns
    //   on "featureAgeVerification_MBF_90" (stock default ENABLED_ALPHA_DEBUG, so off in release builds without
    //   Remote Config); the sign-up gate (tuw.invokeSuspend) then runs Play's age signals check (q8x.c), and with
    //   a stub or unreachable Play Store the check throws an error code that the mapper (q8x.a(I)) turns into
    //   "Age verification failed" (-1,-2,-4..-7), "Something went wrong" (-3,-8,0,-100) or "Update required"
    //   (-10), only for US/BR users. Fix (narrow, owner 2026-12-14): an unnamed dependency of Truecaller's Spoof
    //   signature (misc/ageverification) puts `goto` to the mapper's own pass branch (the switch default and
    //   not-US/BR target, bn1.a) at index 0, so any error passes as it does stock elsewhere; the userStatus
    //   success path and the toggle stay stock. Anchors: the class whose <clinit> holds Play's error names
    //   (PLAY_STORE_NOT_FOUND, PLAY_STORE_VERSION_OUTDATED, APP_NOT_OWNED, SDK_VERSION_OUTDATED), its public
    //   final (I)L method with "US"/"BR"; the patch checks the switch default and the country branch agree.
    //   Verified: real probe OK-unique (2/2), TruecallerAgeSignalsSmokeTest, CLI 2.7.0 without -f + full
    //   comparison (only q8x.a changed vs the v3.4.0-dev.11 defaults), emulator en-US / SIM us: "Get started"
    //   reaches the phone-number page with Spoof signature only, with the defaults, and with defaults + the bar.
    // 2026-12-14 (#249, 26.48.7 same fixture; bytecode only, runtime NOT_RUN): "Hide inbox categories"
    //   (truecaller.hide_inbox_categories, Messages, patch off by default, switch on once patched).
    //   Business Home only (the Messages tab's Compose list, s77.invoke, found by its item key
    //   "available-filters"); the classic inbox's filter chips are not touched. Before the stock
    //   filters.isEmpty() if-nez the builder also asks BusinessHomeScreenState.morpheHideInboxCategories
    //   (reads the recents field, mapped through toString ", recents="; extension InboxCategories), so
    //   the tiles are skipped only while the switch is on and Recents is non-empty. With no recents the
    //   "View all" link is not shown and the tiles stay. The filters list itself is unchanged.
    // 2026-12-14 (owner survey, 26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): Disable telemetry
    //   step 9 makes the first-party analytics tracker drop every event (found by its constructor's exact
    //   CoroutineName "Analytics" + CoroutineScope; track(event) and dispatch(result) return-void, the suspending
    //   track returns the kotlin.Unit instance), and step 8 reads seven more reporting toggles as off
    //   (featureTrackWearables_50625, trackOtherVerificationApps_62593, featureViewImpressionPixels,
    //   featureFireClickCoordinateEventPixel, featureDiagnosticContactDataCollection, featureBackgroundWorkMetrics,
    //   featureLogSharedPrefsStats). Hide promotions adds ShowSocialProofBanner_60490 and EnableACSPremiumPromo_45105,
    //   Hide family button featureFamilyPlan, Disable nags featureMessagingShortcutNudge, Hide Assistant tab the two
    //   EnableAssistantHintFor*Calls experiments (all through the shared toggle override, read check included).
    //   Parked keys and the reasons: docs/patch-candidates.md (owner survey 2026-12-14).
    //   Verified 2026-12-15: CLI 2.7.0 without -f 16/16; vs the batch build exactly 7 methods changed (the three
    //   toggle resolvers with 13 new forced-off keys each, the tracker's three methods, the controls registry text);
    //   resources identical. The dispatch early return also drops the tracker's Firebase logEvent branch.
    // 2026-12-15 (#254, #249; owner-delegated; no AppTarget change, runtime NOT_RUN): every patch with a
    //   Patch settings switch is now selected by default, and its switch starts off unless listed as on
    //   below, so a fresh install is stock until the user turns a feature on (supersedes the "opt-in" /
    //   "switch on once patched" wording above). Audit: each hook asks the switch at run time and keeps the
    //   stock path or value while it is off. Patch default false -> true and switch default on -> off:
    //   Hide Assistant tab, Hide Blocking tab, Hide Premium tab, Hide Scam feed, Hide family button, Hide You
    //   tab, Hide Messages tab, Hide after-call screen for contacts, Hide business media, Hide call log
    //   filters, Hide frequently called contacts, Hide important senders, Hide inbox categories, Hide
    //   subscription offers, Restore classic call log, Show caller number in call log, Floating navigation
    //   bar, Hide poor network warning, Disable call button haptics, Fix T9 contact search. Patch default
    //   false -> true, switches already off: Hide inbox cards, Swap call answer and decline buttons (its
    //   resource dependency only adds *_heval_swapped layout copies; the stock layouts stay in use while the
    //   switch is off), Tap call history to call, Disable Who viewed me, Hide profile menu items (six row
    //   switches). Unchanged, patch and switch on: Hide promotions, Disable nags, Disable auto-launch, Disable
    //   update prompts, Hide surveys, Privacy defaults (four switches). Unchanged and still opt-in (no
    //   switch, build-time change): Turn off Ad Campaign Analytics, Use SMS for verification codes. A switch
    //   the user never touched has no stored value and follows the new default, so users who had one of
    //   these patches on must turn its switch on once after repatching.
    // 2026-12-15 (#232): new "Return to call log after calls" (selected by default, switch off): while on,
    //   the experiment toggles showDVPostInAppCall_53449 and showDVPostPSTNCallFromACS_56352 read false, so
    //   the contact details page no longer opens after calls placed from Truecaller (the stock Play build does
    //   it for accounts in the experiment). TruecallerSmokeTest, CLI without -f and the full comparison (the same
    //   gated check in all 3 toggle resolvers, plus the controls row) verified; runtime NOT_RUN.
    // 2026-12-17 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): #260 "Navigation bar" page row
    //   (Heval Controls page kind, id truecaller.floating_navigation_bar_page, needs the floating bar): opens the
    //   hxreborn NavigationBarPage port (commit 51cd782) with a live preview; glass, labels, selection and size
    //   are saved in the app's heval_navigation_bar preferences and read when the bar is created (GlassConfig
    //   constants are the defaults, so the untouched bar is unchanged). Its Show labels switch replaces the
    //   "Hide floating bar labels" switch (id no longer registered; a saved choice is not carried over).
    //   Extension only, no new hook: the existing install() call is unchanged.
    // 2026-12-17 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): new switches, patch selected and
    //   switch off: "Hide Search in Truecaller" (#257; ProcessTextMenu.apply(this) right after the single
    //   setContentView(View) of TruecallerInit.onCreate, so the GmsCore check keeps index 0, disables/defaults ProcessTextActivity through PackageManager, no manifest edit),
    //   "Hide ad controls in Privacy Center" (#252; skip gate on the static row builder call taking the kept
    //   PrivacySettings$Activity$ControlAds singleton, matched by field type), "Hide floating bar labels" (#260,
    //   extension only; replaced the same day by the Navigation bar page below). Patch settings: SearchBarView.onAttachedToWindow calls addAvatarShortcut(p0) after super
    //   (#264, long press on id/avatar). The floating bar hides floatingToolbarGradient (#262). "Turn off Ad
    //   Campaign Analytics" passes the fallback through a per-class (Z)Z switch helper, and "Use SMS for
    //   verification codes" gates the GOOGLE load in the OtpSmsApi selection branch (scratch = the load's own
    //   register); both selected by default with switches off (#256; supersedes "still opt-in" above).
    // 2026-12-18 (26.48.7 same fixture; no AppTarget change; runtime NOT_RUN): new "Hide Verify on LinkedIn"
    //   (#252; Profile menu category, patch selected, switch off). The profile screen's sticky promo card is
    //   drawn only while LinkedInStickyPromoViewState.isVisible is true; the state class is found by its
    //   toString prefix "LinkedInStickyPromoViewState(" (field via toStringFields), and its single (Z)V
    //   constructor passes p1 through LinkedInPromo.linkedInPromoVisible(Z)Z first. No R8 names are used, so
    //   the anchor should carry to newer builds (not yet checked on one). "Get verified" (a separate action row) is untouched.
    // 2026-12-20 (26.49.9): added Plain caller announcement (Patch settings switch, off by default): Announce caller
    // ID speaks the app's own "Call from %s" (string/VisiblePushCallerIdTitle, every locale) instead of the Truecaller
    // sentence. TruecallerAnnounceSmokeTest + TruecallerSmokeTest PASS; AnnounceCallerIdSpeak fingerprint OK-unique;
    // CLI without -f + full comparison (1 changed + 1 added method). Runtime NOT_RUN (needs a signed-in Truecaller and
    // an incoming call).
    val COMPATIBILITY_TRUECALLER = Compatibility(
        name = "Truecaller",
        packageName = "com.truecaller",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0087FF,
        signatures = setOf("7712b5f255f2c85b8b164519116ac4381bb9a3582dcdd2b73ac06ee7464913ae"), // CN=truecaller
        // 2026-12-07: updated to 26.47.6 (2647006, Play arm64 split, same signer). The
        // important-senders guard now reaches the field through move-object; TruecallerSmokeTest
        // and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-09: updated to 26.48.7 (2648007; APKPure XAPK, sha256 2b0e189a...53ae35 received,
        //   merged base 4b94ea8f...263a; signer unchanged 7712b5f2...13ae, arm64-v8a). The official
        //   apk.truecaller.com/truecaller.apk still served 26.47.6 on 2026-12-09. Full
        //   FingerprintProbe: 68/72 OK-unique and 4 expected multi-match (FeatureToggleResolver 3,
        //   CleverTap 6, AnalyticsAdid 2, PhonebookMobileNumbersQuery 2), 0 missing after re-anchoring
        //   the call-log row mapper (nf8.l(List, boolean), last check-cast) and the phonebook-contact
        //   factory (b69.a(rc9)w69, q69 constructor). TruecallerSmokeTest 1/0; CLI 2.1.1 without -f
        //   applied 38 selected patches; independent bytecode verification PASS for both changed
        //   methods; runtime NOT_RUN.
        // 2026-12-18: updated to 26.49.9 (2649009; Play arm64 split set via goopdl, received
        //   a4c990d2...d1e2, merged base caf45489...7e3e; signer unchanged 7712b5f2...13ae). Full
        //   FingerprintProbe: 73/77 OK-unique, the same 4 multi-match as before (FeatureToggleResolver 3,
        //   CleverTap 6, AnalyticsAdid 2, PhonebookMobileNumbersQuery 2), 0 missing. Only change: the
        //   Messages tab builder now reads importantSenders.size()/isEmpty() through
        //   invoke-interface/range (list above v15), which "Hide important senders" now accepts.
        //   "Hide Verify on LinkedIn" carried over unchanged. All 3 Truecaller smoke tests pass; CLI
        //   2.7.0 without -f (--validate) applied all 46 patches; runtime NOT_RUN.
        // 2026-12-19 (#268): GmsCore support also forces the Firebase toggle "backupGoogleLoginCredManager_61687"
        // off, so Drive backup keeps the GoogleSignIn token path, which asks MicroG RE for a fresh token per
        // request. The Credential Manager path builds the Drive client from a one-hour access token it never
        // renews, then marks backup "sign-in required" and keeps the stale client after a new sign-in.
        // TruecallerSmokeTest asserts the resolver override and the key read; CLI without -f applied the defaults.
        // Runtime NOT_RUN (needs a real Google sign-in).
        // 2026-12-20: two Privacy switches (both off until turned on), from a Morphe request-board request for read
        // receipts and typing. Hide typing status: the chat typing sender (kvn.d, the only builder of SendUserTyping)
        // returns null, its no-stub answer. Private read receipts: the report sender (psn.t, the only caller of
        // SendReport) answers SUCCESS without sending for every type except RECEIVED, so delivery ticks still go out;
        // incoming read reports keep being stored while the stock "Read receipts" setting is on. Smoke tests, the real
        // probe (both OK-unique), CLI without -f (48 default patches) and the method comparisons pass. Runtime on
        // morphe-test: both switches show under Patch settings > Privacy and toggle; the chat behaviour itself is
        // NOT_RUN (needs two signed-in Truecaller accounts).
        targets = listOf(AppTarget(version = "26.49.9", versionCode = 2649009))
    )

    // Verified 2026-10-13 against com.hevy 3.1.16 (versionCode 3325935, XAPK base + arm64 + en +
    // mdpi splits merged with APKEditor). Hevy is React Native on Hermes: the Pro logic is Hermes
    // bytecode (HBC v96) in assets/index.android.bundle, which ships in the base split, so patch a
    // merged APK. No expo-updates or CodePush, so no OTA bundle replaces the patched one.
    //   - Unlock Pro (rawResourcePatch): hevy/pro/HermesBytecode parses the HBC header, function
    //     headers and string table; the locator resolves the string ids of
    //     "isProStatusOverrideEnabled", "is_pro" and "isWithinProOfflineGracePeriod" and requires
    //     exactly one function whose bytecode holds all three as operands: HevyProStore's isPro
    //     getter (#32111 at 0x11b9d9c in this build, cross-checked with hermes-dec 0.1.7). Its first
    //     4 bytes become LoadConstTrue r0; Ret r0 (length-preserving; the footer SHA-1 is not checked
    //     at runtime). arandomhooman's fixed byte signature (isWithinProOfflineGracePeriod prologue, 3.1.0)
    //     no longer matches. Server-side limits (cloud-backed Pro features, Hevy Coach) stay locked.
    //   - Block telemetry & trackers (ported from kveld9): RNSentryModuleImpl.initNativeSdk
    //     resolves true without SentryAndroid.init; Adjust PackageHandler addPackage/
    //     sendFirstPackage, Facebook AppEventQueue.flush and Amplitude AndroidContextProvider.prefetch
    //     return at once; isLimitAdTrackingEnabled and Branch.isTrackingDisabled -> true; Amplitude
    //     getLegacyEvents resolves an empty array; SentryInitProvider/SentryPerformanceProvider are
    //     disabled in the manifest. Firebase Messaging, push and RevenueCat are untouched.
    // The bundle's trailing 20-byte SHA-1 is recomputed after the edit. HevySmokeTest asserts the
    // rewritten getter, the footer and every telemetry hook; a CLI decompile (no -f) shows only the
    // getter's first bytes and the 6 telemetry classes changed. On the emulator the patched bundle
    // loads through Hermes and the app reaches its welcome screen like stock (no crash or JS
    // error); Pro screens need an account and were not reached.
    // Verified 2026-10-14 against 3.2.0 (versionCode 3364731, XAPK merged, arm64; the owner keeps
    // only the latest verified version). The bundle is still HBC v96; the three strings still
    // pick exactly one function, the isPro getter (#33380 at 0x122b846, same 99-byte body as
    // 3.1.16), and no new function reads is_pro or bypasses it. The bigger RevenueCat SDK is
    // only reached from JS (no app-side native entitlement check). All telemetry hooks and both
    // Sentry providers are unchanged; HevySmokeTest passes.
    // Emulator 2026-10-14 (3.2.0): not runtime-tested; the merged APK fails to load libreactnative.so on the
    // x86_64 emulator for stock and patched alike. Smoke test and CLI (bundle bytes + SHA-1 footer) pass.
    // 2026-10-25: updated to version 3.2.2 (versionCode 3398745; APKPure XAPK merged, same signer).
    // Unlock Pro is unchanged (the three strings still pick one getter). 3.2.2 R8-renames the
    // Sentry, Facebook, Amplitude and Branch SDK classes, so Block telemetry & trackers is
    // re-anchored: Sentry on the RNSentryModule.initNativeSdk bridge method (the renamed Impl's
    // only caller); Facebook on AppEventQueue.flushAndWait (V6.n.n) by the APP_EVENTS_FLUSHED /
    // _NUM_EVENTS_FLUSHED intent strings, which every flush path reaches; Branch.isTrackingDisabled
    // (Mg.e.r0) as the ()Z the RNBranchModule.isTrackingDisabled bridge method calls. Amplitude's
    // isLimitAdTrackingEnabled and prefetch are gone (unused, removed by R8), so the two ad-ID
    // readers (a$a.t by the getAdvertisingIdInfo/isLimitAdTrackingEnabled reflection strings,
    // a$a.s by limit_ad_tracking/advertising_id) return null instead. Adjust PackageHandler and
    // Amplitude getLegacyEvents are unchanged by name. FingerprintProbe: all three new fingerprints
    // OK-unique; HevySmokeTest passes. CLI (no -f) applies both patches: exactly 8 methods change
    // (the hooks above), the Hermes bundle Pro bytes + SHA-1 footer, and the two Sentry providers
    // are disabled; no string value changed (rule 12). flushAndWait is broader than the old flush
    // hook (the timer and event-count flushes reach it too). Not runtime-tested: libreactnative.so
    // still doesn't load on the x86_64 emulator.
    // 2026-11-07: updated to 3.2.5 (Play arm64 build via gplaydl, versionCode 3431793, same signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start to sign-up (no account),
    // no crash log.
    val COMPATIBILITY_HEVY = Compatibility(
        name = "Hevy",
        packageName = "com.hevy",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x101012,
        signatures = setOf("add9aa0d804a1a14a04119d44fa7cb4cc229c86322991eda526f5455d11580ef"), // Google Play app signing key
        // 2026-11-11: updated to 3.2.6 (versionCode 3440487): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-13: updated to 3.2.7.1 (versionCode 3449157, same signer). The old 3.2.2 anchors
        // (Mg.e.r0, a$a.t / a$a.s) were replaced by two re-anchors in "Block telemetry & trackers":
        // Amplitude CachedInfo <init> (strings getAdvertisingIdInfo / limit_ad_tracking, both ad-ID
        // readers inlined) has its trackAdid flag (first Z iget of the outer provider class tested by
        // the next branch) forced to 0; Branch has no isTrackingDisabled any more, so the tracking
        // field (stored from "bnc_tracking_state" in the Branch constructor) is read directly and
        // every iget-boolean of it (10 reads in 10 methods, incl. the RN bridge isTrackingDisabled)
        // is forced to true, so the reload that R8 inlined into onActivityStopped (a store) can no
        // longer turn tracking back on after the app goes to the background. Verified: FingerprintProbe on
        // the real matcher, smoke test, CLI without -f, apkanalyzer disassembly.
        // 2026-11-22: updated to version 3.2.8 (versionCode 3461877, same signer). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed (Hermes bundle isPro getter, two Sentry manifest providers, dex hooks); aapt2 string values unchanged. Runtime not run.
        // 2026-11-27: updated to version 3.3.0 (versionCode 3474951). The Facebook SDK is gone from 3.3.0, so step 3 of
        // "Block telemetry & trackers" was removed. Smoke test passed; CLI without -f applied every patch. Runtime not run. 3.2.8 dropped.
        // 2026-12-11: Play now serves 3.5.0 (3507000), but its Hermes bytecode is v99; the patch
        // parser supported only v96 (HermesBytecode.kt), so 3.5.0 was blocked.
        // 2026-12-15: updated to 3.5.0 (versionCode 3507000, goopdl arm64-v8a, same signer). The bundle
        // is Hermes V1 bytecode v99, so HermesBytecode now reads v96 and v99 (anything else fails):
        // v99 has a 12-byte SmallFuncHeader (offset:25 paramCount:5 loopDepth:2 | size:14 name:8
        // numberRegs:5 nonPtrRegs:5 | frameSize, caches, flags), a 36-byte large header found at
        // (name << 24) | offset, and 20 header u32 fields; the string table is unchanged. Format from
        // facebook/hermes tag hermes-v260318099.0.0 (a2004344) vs the v96 tag
        // hermes-2025-09-01-RNv0.82.0 (265ef62f). v99 opcodes: LoadConstTrue 0x95, Ret 0x76, so
        // Unlock Pro writes 95 00 76 00. The three strings still pick exactly one function, "get
        // isPro" (#19848 at 0x1379bfe, 95 bytes, not shared), which still reads the override,
        // subscription.is_pro and the grace period and returns booleans in r0. Telemetry anchors
        // unchanged. Smoke test and real matcher passed; CLI 2.7.0 without -f applied both patches and the full
        // comparison shows only the getter's 4 bytes + SHA-1 footer, the 15 dex hook methods and the 2 Sentry manifest
        // attributes changed. Runtime not run. 3.3.0 dropped.
        // 2026-12-15: Block telemetry no longer edits the manifest; SentryInitProvider/SentryPerformanceProvider
        // onCreate return true at once instead. Any resource patch re-encodes the whole resource table, which
        // renamed four long react-navigation drawable names (the header back icon React Native finds by name).
        // HevySmokeTest, CLI without -f and the full stock-vs-patched comparison (17 methods changed: the 15 earlier
        // telemetry hooks and the two Sentry onCreate; manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-19: updated to version 3.6.0 (versionCode 3507525, Play, same signer). The Branch SDK is gone
        // from the app (no io.branch classes or bnc_ strings), so Block telemetry & trackers drops its Branch
        // tracking-state step; HevySmokeTest fails if Branch comes back. Smoke test and FingerprintProbe pass,
        // CLI without -f applied the default patches. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "3.6.0", versionCode = 3507525))
    )

    // Verified 2026-10-13 against easy.launcher 1.10.28 (versionCode 11028, the owner's APKMirror
    // bundle merged, 4 ABIs, minSdk 32). Play title "Easy Launcher"; the launcher label
    // (string/app_name) is "Easy Homescreen". App code is R8-renamed, but the com.eet.* packages,
    // kept model/worker/service classes, log lines and preference keys anchor every patch:
    //   - Disable ads: the static (Context)Z gate reading "ads.enabled" + "INSIDE_WALDO" -> false;
    //     in com.eet.core.ads.consent the "initializeMobileAdsSdk: " (GMA next-gen + CloudX start)
    //     and "requestConsentInfoUpdate: activity=" (UMP form) methods return at once; in
    //     com.eet.core.ads.activity the app-open loadAd ("loadAd: new ad wrapper created for key, ")
    //     returns and showAd ("showAd: failed to show ad, ") only runs its Function0 callback; the
    //     native cache's "replenishAds: size=" step returns; AdFreeViewModel.isAdsEnabled -> false.
    //   - Disable telemetry: every concrete logEvent/logException/setUserId/setUserProperties/
    //     setUserProperty/setCustomKey/dropBreadcrumb/sendScreenshot on all 8 AnalyticsService
    //     subclasses; AmplitudeAnalyticsService.initializeAmplitude; the Rudderstack constructor's
    //     write-key length reads 0 (its own "key empty" guard skips init); Singular.init (both
    //     overloads) -> false; BrazePushService.initialize returns Unit; Firebase
    //     setCrashCollectionEnabled always passes false; manifest switches for Crashlytics,
    //     Analytics, ad ID, deferred deep links and Facebook auto-init / advertiser ID. Remote
    //     Config, FCM, Firebase Installations and com.eet.core.push are untouched.
    //   - Disable rating prompts: the review observer's onResume ("app_launch_count_for_review" +
    //     "getDaysSinceInstall: error") returns; the "isUserPrimedForReview -> true" and
    //     "shouldRequestAppReview -> true" checks -> false.
    //   - Disable promotions: getEnabled/getActionCardEnabled/getSuggestEnabled of the GetJar and
    //     SportsPass Banner/Icon/Tile/Search remote configs -> false; CpaOffersActionCardProvider
    //     .isEnabled -> false; ImePromoHandler.pitchIme returns.
    //   - Disable default launcher reminder (off by default): in HomeRoleReminderWorker's work
    //     method the role-held check (the helper method that calls RoleManager.isRoleHeld) reads
    //     true, so the worker takes its "already held" path.
    //   - Hide sponsored content (off by default): SponsoredLinksResponse.getData,
    //     SponsoredSites.getSponsoredSites, SponsoredPostsResponse.getArticles and
    //     SponsoredLinkSuggestionProvider.getSuggestions return emptyList().
    // No premium patch: the paywall is dead code in this build. PremiumActivity is abstract with
    // no subclass and is not in the manifest; the declared PremiumBottomSheetDialog is never
    // started; BillingViewModel is only registered with Koin and never injected, and
    // BillingWorker / PurchasesBillingWorker are never enqueued. App Check / Play Integrity and
    // RootBeer are deliberately not touched. EasyLauncherSmokeTest asserts every hook, and a CLI
    // decompile (no -f) shows exactly 30 changed classes, none in the push stack. On the emulator
    // the patched launcher starts with no crash, the ad consent form and the news-feed native ad
    // are gone, the feed still shows articles with "Hide sponsored content" on, and the app-open
    // path still opens its destination. Known limit: the Braze SDK still initialises and registers
    // for push through another path; its event logging is blocked by the AnalyticsService no-ops.
    // 2026-11-07: updated to 1.10.31 (Play arm64 build via gplaydl, versionCode 11031, same signer).
    // R8 now renames the Kotlin runtime too (Continuation is Leasy/launcher/xo2;, kotlin.Unit is renamed), so
    // the HomeRoleReminderWorker.doWork, SponsoredLinkSuggestionProvider.getSuggestions and
    // BrazePushService.initialize fingerprints pin only the Continuation slot's kind ("L"), and Braze's
    // Unit is found by its "kotlin.Unit" toString (as in Niagara). SportsPass merged its banner, icon,
    // tile and new folder configs into SportsPassRemoteConfig.SportsPassEntryConfig, which Disable
    // promotions now forces off. FingerprintProbe: all 20 fingerprints unique; smoke + CLI without -f.
    // Runtime not run yet; smoke test and CLI run only.
    val COMPATIBILITY_EASYLAUNCHER = Compatibility(
        name = "Easy Homescreen",
        packageName = "easy.launcher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x212121,
        signatures = setOf("b85f085f998a77c5feedc1ddc5c75c51b68bb1a0e0c7881cd924130c9f7bb45a"), // Google Play app signing key
        // 2026-10-29: updated to 1.10.29 (versionCode 11029, arm64-v8a, same Play signer). Amplitude
        // was removed from the app (no com.amplitude classes, no AmplitudeAnalyticsService), so the
        // telemetry patch no longer hooks it; the other five patches apply unchanged. Smoke test
        // green and CLI without -f applied all six.
        // 2026-11-13: updated to 1.10.33 (versionCode 11033, same Play signer). No re-anchor needed:
        // EasyLauncherSmokeTest green on the new APK and the CLI without -f applied all six patches
        // (28 changed classes). Spot-disassembled: ads gate returns false, rating prompt gates
        // return false, promo configs and sponsored getters forced. Runtime not run.
        // 2026-11-27: updated to 1.10.35 (versionCode 11035, same Play signer); smoke test and CLI without -f verified.
        // 2026-12-11: updated to 1.10.36 (versionCode 11036, same Play signer). EasyLauncherSmokeTest 1/0;
        // CLI 2.1.1 without -f applied all six (output A0E8BECD386D4A57631D41E9C2A682ECC7D260404840657F28EDF313C616DA9C);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        // 2026-12-15: updated to 1.10.37 (versionCode 11037, same Play signer, goopdl arm64-v8a, sha256 533f9018...0982).
        // FingerprintProbe 21/21 OK-unique; EasyLauncherSmokeTest 1/0; CLI 2.7.0 without -f applied 6/6; full comparison
        // 78 changed methods = the 78 targets, manifest edits as intended; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.10.37", versionCode = 11037))
    )

    // Verified 2026-10-13 against in.cricketexchange.app.cricketexchange 26.10.06 (versionCode
    // 667, APKMirror bundle merged with APKEditor: BNDLTOOL-signed, all four ABIs). App classes
    // keep their names, methods are R8-renamed. Premium (ad-free) is client-side: the server's
    // plan is cached as "expiry_date" in the "payment" prefs, and two checks compare it with
    // today, both meaning "expired, show ads": MyApplication's no-arg boolean getter (found by
    // "expiry_date" + "0000-00-00" + Date.after; ~160 call sites incl. the ad managers, app-open,
    // floating score and the adsVisibility flags passed between screens) and HomeActivity's
    // static copy (the "payment" + "expiry_date" + Date.after method that stores it; default true
    // in <clinit>). Enable Premium forces both to false. The purchase screen reads the prefs
    // itself and still shows no plan; FanCode stream entitlements are server-side. Disable ads
    // is a library-level backstop: GMA next-gen load entry points (kept classes, matched by
    // load-callback parameter), Parth Ads AdRequest (CREX's own exchange) public loads and Meta
    // AdView.loadAd. No PairIP, no signature check (libnative-lib.so only returns config
    // strings); Play Integrity is only used by Cashfree, AppsFlyer, Firebase Auth and reCAPTCHA.
    // Emulator (logged out, both patches): stock showed test-fill ads (in-feed native, bottom
    // banner, an interstitial while switching tabs); the patched app showed none on Home, the
    // live match screen, Series, stats/points table, Social and Videos, with no gaps, and no
    // interstitial over 12 tab switches. The pinned floating score starts the Premium service
    // with no ad; no crashes. The menu's "CREX PREMIUM" row opens a login sheet. Live/Upcoming
    // tabs and the quiz were not reached.
    // 2026-10-17: updated to version 26.10.07 (versionCode 668, APKMirror universal bundle,
    // merged). Signer CN=Purushotam Rawat, cert SHA-256 b9e623fa...ea07 (the same as 26.10.06).
    // Every anchor is unchanged and the anchored method bodies are identical. 26.10.06 dropped
    // (latest verified version only). CLI decompile-checked (30 hooks, nothing dropped). Emulator
    // 2026-10-17 (stock control): stock shows GMA test banners, native cards on Series and a
    // PubMatic ad in the Live list; patched shows none with no gaps, and ad network events drop from
    // 277 to 3; no crash. A plain re-signed build gets no Firebase 403, so no notification fix is
    // needed (no FCM token line was seen either way).
    // 2026-11-07: updated to 26.11.01 (Play arm64 build via gplaydl, versionCode 674, same signer
    // CN=Purushotam Rawat), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start, onboarding skipped, home
    // with live scores and no ad slots, no crash log.
    val COMPATIBILITY_CREX = Compatibility(
        name = "CREX",
        packageName = "in.cricketexchange.app.cricketexchange",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x262626,
        signatures = setOf("b9e623fa79aeb566d3388d717d074da7ae4e63160440d24f89c5c0f2af37ea07"), // CN=Purushotam Rawat
        // 2026-10-28: updated to 26.10.09 (versionCode 673, arm64-v8a, same signer). Enable Premium
        // and Disable ads apply unchanged: smoke test green and CLI without -f applied both.
        // 2026-11-20: updated to version 26.11.04 (versionCode 679, same signer). Re-anchored Disable
        // ads: R8 removed the interface-level static load on the GMA next-gen InterstitialAd, AppOpenAd
        // and NativeAdLoader (their Companion keeps it), so each format now needs a load on at least
        // one of its owners (still matched by the load-callback parameter). Parth AdRequest now has 9
        // public load methods (was 14: R8 merged the overloads and the integrated-prediction and
        // prediction-polls loaders no longer sit on it). Those two widgets load through their own app
        // classes (ads.IntegratedPredictionAdLoader and ads.PredictionPollsAdLoader, kept names, one
        // (Activity, Context, JSONObject)V load each: new com.parth.ads.a, then parthadex.com
        // getAdForAdUnit); they are the only constructors of com.parth.ads.a (dexindex xrefs) and are
        // now neutered too. Smoke test + CLI without -f + whole-APK method diff of the real APK; runtime not run.
        // 2026-11-22: updated to 26.11.07 (versionCode 682, APKPure because Play only has 26.11.04, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 23-method whole-APK diff done; not run on a device.
        // 2026-11-25: updated to version 26.11.08 (versionCode 684, Play arm64 via gplaydl, same signer). Smoke test and CLI without -f; not run on a device.
        // 2026-12-07: updated to 26.12.01 (685, Play arm64-v8a, same signer). CrexSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-10: updated to 26.12.02 (686, Play arm64-v8a, same signer); smoke test passed; CLI
        // without -f applied all patches (output E42BFD69AE5BF6A5C01DE209E57D85EBE9FEB48315AA14F9A4074522475AEDBF);
        // independent apply byte-identical, 38 intended methods; merged split set keeps the original
        // signer in provenance. Runtime NOT_RUN.
        // 2026-12-13: updated to 26.12.04 (688). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (main-session); runtime NOT_RUN.
        targets = listOf(AppTarget(version = "26.12.04", versionCode = 688))
    )

    // Added 2026-10-14 on owner request ("the ads mess with the UI"). Verified
    // against cc.dreamspark.intervaltimer 2.3.30 (versionCode 239030, single APK, no native code,
    // signer CN=Su-Au Hwang O=dreamspark.cc). The only entitlement is "ad-free" (adbuster), synced
    // from the server into two R8-renamed JSON models, AppInstallation and User. Disable ads forces
    // both ad-state ()I getters to 3 (ad-free). They are found by the models' JSON field names
    // ("config_ads", "local_ads_time", "local_ads_off" plus "device" or "token") and the 3/2/1
    // returns. Every ad path reads them: the native-ad slot map and the only MobileAds.initialize
    // call, the workout-finished banner and the toolbar's "Remove ads" item (its dialog's only
    // entry point). Disable telemetry sets the Firebase Analytics, ad ID and Crashlytics manifest
    // switches. IntervalTimerSmokeTest asserts both getters and the manifest. Emulator 2026-10-14:
    // 3 fresh-install cold starts with no crash, no ad row or gap and no "Remove ads" toolbar item;
    // a workout runs and counts down. Pause, the finish screen, sounds and an explicit config
    // re-sync were not checked.
    // 2026-11-11: updated to 2.3.31 (versionCode 239031, Play, same O=dreamspark.cc signer). The User
    // model (id, token, config_ads, config_*) lost the rewarded-ad window fields ("local_ads_time",
    // "local_ads_off") and its ad-state getter lost the "2" branch (3 ad-free, 1 ads, 0 unknown), so
    // the User anchor is now JSON fields "config_ads" + "token" with literals 3 and 1; AppInstallation
    // keeps its old anchor ("device" + the three ad fields, literals 3/2/1). The old User getter name
    // is not referenced. Smoke test and CLI without -f verified on 2.3.31.
    val COMPATIBILITY_INTERVALTIMER = Compatibility(
        name = "Interval Timer",
        packageName = "cc.dreamspark.intervaltimer",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x607D8B,
        signatures = setOf("3de6afd771d45215b2fed0573cf27a726a78ec4d151b04efb1c0ce160fa96a48"), // CN=Su-Au Hwang, O=dreamspark.cc
        targets = listOf(AppTarget(version = "2.3.31", versionCode = 239031))
    )

    // Added 2026-10-14 on owner request (ads only: premium is an account role from
    // the server's /api/mv4, so it cannot be unlocked locally). Verified against
    // com.astrapaging.vff 6.7.8 (versionCode 678, APKPure XAPK merged, arm64-v8a only, signer
    // CN=Astra Paging Ltd.). Capacitor/Angular hybrid; PairIP license check only (no VMRunner /
    // libpairipcore): Disable license check no-ops LicenseClient.checkLicense(Context). Disable
    // ads works on the kept Capacitor plugin com.izosa.advert.AdvertPlugin (its classpath is in
    // capacitor.plugins.json): every @PluginMethod(PluginCall) handler (show, hide, resize,
    // fullscreen) resolves the call and returns, so no consent form, no SDK start, no WebView
    // wrap and no banner; the method calling MobileAds.initialize returns at once; and every
    // MobileAds static void is a no-op (rule 9). The web layer reserves no banner space.
    // VesselFinderSmokeTest asserts every hook.
    // Emulator 2026-10-14 (6.7.8): stock re-signed shows the PairIP licence error; patched launches to
    // the map with no paywall, no consent form, no banner or bottom strip; panning, a vessel page and
    // the login form work; 3 cold starts, no crash.
    // Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).
    // Updated to version 6.8.0 (680) 2026-11-25: Google Play arm64 build, signer matches the hash
    // below; the same anchors (LicenseClient.checkLicense, AdvertPlugin handlers, MobileAds statics)
    // are asserted by VesselFinderSmokeTest. Runtime not re-run on 6.8.0.
    // 2026-12-16: new Disable telemetry on 6.8.0 (same signer): Firebase Analytics switches (the only
    // Firebase telemetry SDK bundled) plus every @PluginMethod handler of the kept Capacitor plugin
    // com.getcapacitor.community.firebaseanalytics.FirebaseAnalytics (the web layer sends the login
    // e-mail as user id, user properties and events) resolves its call and returns; load() stays
    // stock. VesselFinderSmokeTest asserts both steps and the stock bodies; no Fingerprint declarations
    // (matcher N/A); CLI without -f and the full stock-vs-patched comparison (13 methods changed: the 10
    // handlers, 2 analytics reads and the existing licence hook; manifest and resources unchanged)
    // verified; runtime NOT_RUN.
    val COMPATIBILITY_VESSELFINDER = Compatibility(
        name = "VesselFinder",
        packageName = "com.astrapaging.vff",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x112D5A,
        signatures = setOf("d24b40de530cd622a604740c9dd036475ee6acfb326d29e34a06adcd1f6c6a1f"), // CN=Astra Paging Ltd., O=Astra Paging Ltd.
        targets = listOf(AppTarget(version = "6.8.0", versionCode = 680))
    )

    // Current verified target: see `targets` below and its dated update notes. The notes up to
    // 2026-10-25 are history.
    // History: added 2026-10-14 from a user request (ads only: subscribers see ads too, and the paywall
    // is decided server-side, so it is out of scope). Verified then against wsj.reader_sp 6.43.0.33886
    // (versionCode 643003886, universal APK, signer CN=Wall Street Journal Digital Network, no
    // packer or PairIP). Disable ads anchors on kept class names and method shape only, never on
    // the hashed Compose / value-class suffixes: every SectionAdPlacementStrategy implementation
    // returns no ad indices (section, markets, For You, Magazine feeds), ArticleAdPlacementStrategy's
    // (II)Z answers false (inline article ads), AdManagerAdViewStore only ever publishes Unit so
    // any other slot (stock quote page) composes nothing and never requests, AdPaddingDefaults'
    // vertical padding is 0, UACModule keeps its empty ad title lambda (its static setter is a
    // no-op, so no "ADVERTISEMENT" caption over the emptied quote-page slot; found by emulator
    // run 2026-10-14), the native-ads-in-sections/articles and Ozone flags are false,
    // DJMobileAds.initialize plus every MobileAds static void are no-ops (rule 9), GMA
    // BaseAdView / AdManagerAdView / AdLoader loads are no-ops, and video pre-rolls are gone
    // (VideoPlayerAdsHandler returns a null IMA ad tag and loader, MediaItem.Builder drops ad
    // configurations). Megaphone podcast ads are server-side and not covered. WsjSmokeTest
    // asserts every hook.
    // Emulator 2026-10-14 (corrected 2026-10-19; an earlier line here said "not yet run on an
    // emulator"): per commit 7e83ebb the patched app showed no ads, ad skeletons or gaps and did
    // not crash, and that run found the quote page's "ADVERTISEMENT" caption fixed above. The
    // screens it opened are not recorded, except the stock quote page; video pre-rolls are not
    // recorded as checked.
    // 2026-10-25: updated to version 15.11.0.42207 (versionCode 700042207; APKPure universal APK,
    // same signer). Section ads were reworked: SectionAdPlacementStrategy is now a class behind
    // com.dowjones.advertisement.SectionAdPlacementStrategyContract, fed by a remote placement
    // registry, so step 1 now empties every contract implementation's getAdSlotConfigList(I, Z,
    // SectionAdPlacementModel) (SectionAdViewmodel is its only caller). Two new ad surfaces are
    // covered: live coverage (LiveCoveragePlacementStrategy's only (I)Z, shouldInsertAdBeforeCard,
    // answers false) and the Discover vertical video feed (every store to DiscoverScreenViewModel's
    // only int field, the DiscoverAds ad frequency read by onFeedData, stores 0, so no
    // DiscoverVideoInterstitialAd page is inserted; its AdLoader load is also a no-op). Steps 2-8
    // anchors are unchanged. WsjSmokeTest asserts every hook; CLI (no -f) changes exactly the 38
    // hooked methods and nothing else (injected instruction counts match the snippets).
    // Emulator 2026-10-25 (15.11, signed out, consent declined): stock shows "ADVERTISEMENT" slots
    // on Home, Markets and a quote page; patched shows none and no gaps; the Media vertical video
    // feed (10 videos) had no ad page or pre-roll in either build; no crash. Articles and live
    // coverage were not reached (paywall without an account), so steps 2 and 9 are bytecode-only.
    // 2026-12-20 (15.15.0): added Hide prediction markets, Disable rating prompts (Airship rate-app action), Disable
    // nags (Braze pop-ups, campaign bar, welcome tour) and Incognito reading (opt-in, experimental: the related-articles
    // request drops the Cxense id; Piano requests are unchanged). WsjSmokeTest PASS; FingerprintProbe 23/23 OK-unique;
    // CLI without -f + full comparison (10 methods). Runtime stock vs patched: launch, rotation, background, no crash
    // (nags and prediction markets not reached without an account).
    val COMPATIBILITY_WSJ = Compatibility(
        name = "The Wall Street Journal",
        packageName = "wsj.reader_sp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000, // Black WSJ logotype on a #F7F7F7 adaptive-icon background.
        signatures = setOf("23bb0cd3b5fbc3fdd4f869b2c423ef79ea25ff7c54b06ea29ccd49472f66451f"), // CN=Wall Street Journal Digital Network, O=The Wall Street Journal
        // 2026-10-29: updated to 15.12.0.42675 (versionCode 700042675, arm64-v8a, same signer).
        // Disable ads applies unchanged: smoke test green and CLI without -f applied it.
        // 2026-11-12: updated to 15.13.0.44249 (versionCode 710044249, arm64, same signer). The
        // patch has no Fingerprint objects, so WsjSmokeTest and a CLI run (no -f) are the evidence;
        // bytecode only. Step 1 needed a fix: SectionAdPlacementStrategyContract.getAdSlotConfigList
        // gained a leading String sectionId, so it is now matched by its (I, Z, model) tail.
        // 2026-12-03: updated to version 15.14.0.44975 (versionCode 710044975, Play, same signer). Disable ads has no
        // Fingerprint objects and every step is mandatory and loud; only Urban Airship (push) was upgraded, no new ad SDK.
        // Smoke test and CLI without -f verified (17 classes, 38 changed methods, all intended ad targets); runtime not run.
        // 2026-12-15: added Disable telemetry on the same 15.14.0.44975 APK. Each SDK is started by a Hilt-provided
        // com.dowjones.consent.component.*Component through ConsentCompliance.initialize(granted); the patch makes the
        // 13 analytics/crash reporters behind the Adobe, AppsFlyer, Comscore, Heartbeat, Parsely, Permutive (3),
        // Snowplow and Firebase Analytics/Crashlytics/Performance/Indexing components take granted = false (first
        // instruction of each reporter's only initialize(Z)V, anchored by kept class + name + (Z)V), so they follow
        // the app's own "declined" path. The components stay stock: Comscore and Permutive pass the same boolean on to
        // ConsentManager.updateConsentValue. AppsFlyer has no start outside its reporter (the session-ready listener
        // and the start coroutine check the same flag). Firebase's manifest switches are also forced off in the
        // bytecode (analytics, Crashlytics, Sessions, Performance). Not touched: Airship, OpenWeb, Puzzlr, Statsig,
        // Braze/Content Cards, the Piano component (it is bound to the paywall repository DjPianoRepository), the ad ID,
        // Amazon TAM, Megaphone, Ozone. WsjSmokeTest asserts every hook against the stock code; real matcher run;
        // CLI 2.7.0 without -f applied it; the full comparison shows exactly 18 changed methods (the 13 reporters and the
        // 5 Firebase switches). Runtime NOT_RUN.
        // 2026-12-18: updated to version 15.15.0.46456 (versionCode 710046456, Play, same signer). The Discover feed
        // moved its ad-page insertion from onFeedData into a new buildFeed method, so step 10 now checks that a view
        // model method reads the ad frequency and builds the DiscoverFeedItem.Ad pages; the frequency stores still
        // get 0. Smoke test green, real matcher finds every telemetry fingerprint unique, CLI without -f applied both
        // patches, and the full comparison changes exactly 56 methods (38 ads, 18 telemetry), all intended.
        // Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "15.15.0.46456", versionCode = 710046456))
    )

    // Verified 2026-10-14 against me.piebridge.brevent 4.2.31.1 (versionCode 539, APKPure).
    // Donationware: donors pay via Play or WeChat/Alipay ("Brefoil"), the server (jianyv.com,
    // pinned by CON's trust manager) returns a token parsed into fields of the Application
    // class, and every feature tier reads one count source: the no-arg int getter whose body
    // holds the 1185657756 XOR mask (decompiled as ui/I.v() = (P() ? mask ^ H : 0) + x()).
    // Tier gates compare v() + w() against 5 (dynamic GMS + suspend, Q.Y1()) and 3 (further
    // settings, Q.z4()), both XOR-masked with the same constant. The patch forces that one
    // getter to 10, lifting every tier; the getter is located structurally (no-arg ()I with
    // the mask literal), so R8 letter-name rotation cannot break it, and a changed mask fails
    // loudly.
    // No PairIP or self-signature check; the adb-started server checks only the calling UID,
    // so a re-signed build still activates. DONOR CAVEAT: the token parse ties validation to
    // fields a re-signed build cannot produce, so genuine donors' tokens stop being consulted
    // (the count is forced); donors who want their donation recognized should use the official
    // build. Runtime test pending (needs adb activation on the emulator).
    // Enable Premium (the donor-tier unlock) is a pre-rule exception to the no-licence-bypass
    // rule that the owner kept (2026-10-19).
    val COMPATIBILITY_BREVENT = Compatibility(
        name = "Brevent",
        packageName = "me.piebridge.brevent",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0288D1,
        signatures = setOf("b7ab38fa38c82ef3cb28b1f9044c0360794abf109bcb2ce97e8ad939d736bd1f"), // CN=Liu DongMiao, O=piebridge.me
        // 2026-12-11: updated to 4.2.32.1 (541, Play arm64-v8a, same signer). The Brefoil XOR mask rotated
        // to -811809598; BreventSmokeTest 1/0; CLI 1/1 (output
        // DFA1ECBFBE6611F765FE8726C5A655119FF81A56A182B199E9ECB4A5B0FDF534); independent verification
        // PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.2.32.1", versionCode = 541))
    )

    // Added 2026-10-14 on owner request (ads, analytics, upgrade banners); restored
    // 2026-10-19 with a native-encryption bypass. Verified against com.fyxtech.muslim 3.5.4
    // (versionCode 149, apkcube bundle merged, arm64-v8a only, developer signer CN=athan O=yalla,
    // SHA-256 5d8c442d...ee0c; first written for 3.5.0). Premium membership is server-side
    // (protobuf membership state and privileges from the server) and is not faked. Disable ads
    // answers "has AUTHORITY_TYPE_NO_ADS" (that privilege only) in the single class implementing
    // the kept router interface IWalletExport, for its (AuthorityType)Z and StateFlow forms: every
    // ad placement, the splash ad and the feed ad units consult it. In 3.5.4 the (AuthorityType)Z
    // form has no local register, so it is cloned with the library's
    // cloneMutableAndPreserveParameters first. The open-page ad gate (the instance
    // (LocResourceOpenPageUiModel)Z that reads "ad_new_user_first_show_days", inline in 3.5.0,
    // through a static ()Z helper in 3.5.4) answers false, so the launcher never waits on the ad
    // platform. BaseAdView/AdLoader/InterstitialAd/AppOpenAd loads are no-ops. Rewarded ads (SSV,
    // the free path to make-up prayers, golds and point rewards) and MobileAds.initialize are
    // deliberately kept; AppLovin/Pangle/Unity/Meta are GMA mediation adapters only. Disable
    // telemetry: Firebase Analytics/Crashlytics manifest switches, the (String, Bundle) logEvent of
    // the measurement client FirebaseAnalytics holds (its field type; 3.5.4 inlines
    // FirebaseAnalytics.logEvent into the callers), AppMeasurementSdk logs, the concrete
    // AppsFlyerLib subclass (start/log*/init; setCustomerIdAndLogSession only where the SDK still
    // has it) and Adjust initSdk/trackEvent/trackAdRevenue. Hide premium banners:
    // InfoStreamUnit.hasMembershipInfo() answers false (home-feed membership card) and the Me
    // screen's VipCardView is kept GONE.
    //
    // Re-signing used to kill the app: AthanEncryption.<clinit> loads libagora-ey.so, the native
    // library rejects the changed signing certificate, KvInitializer dies in a background thread
    // with NoClassDefFoundError, and the process exits. "Fix native encryption check" skips that
    // initializer and replaces every Java call to its String getters with the values dumped from
    // the developer-signed build through the JNI methods. The library is never loaded. The k27
    // PKCS#8 RSA private key for the Yami mini-program signature check is deliberately omitted;
    // its call site returns an empty key, so Yami fails closed. The core app (prayer times, Qibla,
    // Quran/Hadith, ad and telemetry hooks) does not use it.
    // Disable ads, Disable telemetry, Hide premium banners and Hide feed clutter depend on the
    // bypass patch. Hide feed clutter answers false from six InfoStreamUnit accessors (LoginGuide,
    // Nearby, PostInfo, Store, FirstRecharge, WatchAdWinRewards), so the feed builder drops those
    // server units without a gap; the Ad-Free buttons, Ask AI search, Me-screen rows and bottom
    // navigation tabs are not InfoStream units and stay (issue #93's remaining items).
    // Native anti-debug markers (TracerPid/frida in libagora-ey.so, ptrace in libapminsightb.so)
    // are SDK self-protection and are not touched; on the Java side the signing cert is only
    // reported (Facebook app events, the app's SecModel log), never enforced.
    // WeMuslimSmokeTest asserts every hook plus the bypass. The full Morphe build was
    // emulator-tested 2026-10-19: the app starts, the consent flow is accepted, the home screen
    // renders with all navigation, the Quran opens, there are no AndroidRuntime or libc fatal
    // errors, and the ad and telemetry SDKs log no activity. The Yami mini-program (the path whose
    // RSA key is deliberately empty) was not exercised; it fails closed.
    // 2026-11-04: updated to version 3.5.5 (versionCode 151; Play arm64 split bundle merged, same
    // signer). Every patch applies unchanged: WeMuslimSmokeTest green and CLI without -f applied
    // them. AthanEncryption is called from 16 methods, as in 3.5.4, and only through getters
    // with a dumped value (the patch fails on any other), and k29/k30 still equal the Firebase
    // project_id/google_api_key resources. The other
    // dumped values are stored obfuscated in libagora-ey.so, but that library is byte-identical in
    // 3.5.4 and 3.5.5 (arm64 SHA-256 0c51b2c3...a089, both Play builds), so the dumped values still
    // hold. Not run on the emulator.
    // 2026-11-07 (#135, same 3.5.5 build, still the Play latest): Hide feed clutter also drops the
    // AdTower unit (WatchAdTowerRewardsViewHolder, the second "Claim Rewards by Watching Ads" card
    // that kept showing); new opt-in "Hide activity banners" drops ActivityBanner units (event and
    // promo banners such as "Lucky Egg Smash"); Hide premium banners also empties
    // GetMembershipDiscountPopupRes.getInfosList() (the membership discount / free-trial pop-up).
    // (The Egg and Rebates shortcuts: see 2026-11-11 below.) Smoke test only; the units are
    // server-driven and may be region-gated, so they were not seen on the emulator.
    // 2026-11-11 (#135, same 3.5.5 build): Hide activity banners also forces
    // LocationResourceProto$LocationConf.hasHomePopupConf / hasNewHomePopupConf / hasHomeStickyConf /
    // hasNewHomeStickyConf to false. Small Function1 filters (invoke-virtual on those accessors) pick the
    // LocationResources for the home pop-up ("SMASH & WIN") and the floating sticky icon (Smash / GIFTS),
    // so both placements stay empty; the only other reader is LocResourceTrack (analytics; an unmatched
    // conf falls through without throwing). If R8 ever inlines locationConfCase_ checks into the filters,
    // this silently stops working: re-check the filters on every update. Smoke test, CLI without -f and
    // the patched bytecode verified; not run on the emulator (server-driven).
    // 2026-11-11 (#135, same 3.5.5 build): new opt-in "Hide shortcut promotions" (extensions/wemuslim).
    // HomeStreamListView.setDiscoverData(List) (kept name; the only sink of the Home/Prayer shortcut
    // grid, also feeding the folder dialog) first passes its list through ShortcutFilter.filterDiscover,
    // which rebuilds DiscoverResourceUiModelWithFolder entries by reflection (kept names) without
    // entries whose ResourceUiModel.getJumpUrl() (also URL-encoded inside a deep link) points at
    // activity.wemuapp.com/...smash-egg... ("Egg"), h5.wemuapp.com/front/ota/... ("Rebates") or
    // *.trip.com ("Trip."), drops a folder whose own link matches or that is left empty, and collapses
    // a one-child folder like the app does; on any reflection failure the list is passed on unchanged.
    // The link patterns are static-only (from research, not from captured server data) until confirmed
    // on a device: the filter logs every grid entry at debug level (tag Morphe-WeMuslim; type, id,
    // host/path, never the query). Smoke test, unit tests and CLI without -f verified. Owner-approved
    // emulator run (morphe-test, logged out): the server sent no Egg/Rebates/Trip entries even to the
    // control, the grid showed the app's local default tiles and the filter logged nothing, so runtime is
    // inconclusive and the patterns stay static-only. The /front/ota/ rule would also hide any other page
    // under that path; if every server entry were dropped the app shows its local default grid.
    // 2026-11-11 (#135, same 3.5.5 build): new opt-in "Hide Ummah tab". The data class AvailableModule
    // (hasUmmah, hasSocial; lk0 in 3.5.5, found by its toString text "AvailableModule(hasUmmah=") gets
    // const/4 p1, 0x0 at the start of its <init>(ZZ)V, so hasUmmah is always false: MainActivity skips
    // the Ummah page and MainBottomNavigationLayout hides its nav item (tabs are matched by type, not
    // index). Smoke test, CLI without -f and the patched bytecode verified; on the emulator (vs a control
    // with only the encryption fix) the patched build launches, the Ummah tab is gone, no crash.
    // 2026-11-26 (#135, same 3.5.5 build): new opt-in "Hide Messages tab" and "Hide Me tab extras";
    // bytecode only (smoke test, CLI without -f, apkanalyzer of each changed method), runtime NOT_RUN.
    // Messages: the bottom-bar tab model (R8 name ecc; found by its type-to-string method returning
    // "home"/"worship"/"ummah"/"message"/"me") has its visible flag stored false for type 3 at the end of
    // <init>(I)V; the layout then numbers pages by visible tabs and ignores a hidden tab's select, and the
    // MainActivity pager builder (anchored by the string "messageTab") no longer adds the message page
    // (the ArrayList.add after that string is removed), so Me keeps its index (pages are looked up by type
    // string). The unread dot (msgMainTabRedDotView) is forced GONE in the count setter (inline smali)
    // and once in the layout's binding step (extensions/wemuslim ViewHider.gone right after the dot is
    // read; both Messages and Me extras patches merge extensions/wemuslim). The tab-click lambda's `list.size() > 5` check only rebuilds a list that is
    // too long, so a four-tab list never reaches it. Me extras: FriendsNumberView, MeMainBadgeCardView and
    // ImportantFuncView (kept custom views of me_fragment_main) are forced GONE like VipCardView (shared
    // forceViewGone; MeMainBadgeCardView's constructor reuses p0, so it is hidden through ViewHider.gone
    // right after its super call; whether anything is constrained to vBadgeCard was not checked); the settings row, the RecyclerView menu rows, login header, prayer reminder check and
    // FAQ stay. New opt-in "Hide Ad-Free button": DailyGoldsView (kept FrameLayout, @id/daily_golds_view in the
    // Home and Prayer layouts, no branch ever hides it) is forced GONE with the same forceViewGone helper;
    // cost: for paying members the crown, member-detail link and Giving Box claim chip go too (the Giving Box
    // stays reachable through the Me row). New opt-in "Hide Me tab rows" (#135, 2026-11-27, 3.5.5 static): the Me
    // tab's menu rows come from one list built in the Me view model constructor (found by its router paths
    // me/setting + miniapp/list + wallet/donation, one ArrayList.add per row; the list is only searched by row
    // type; the Me binding has no Messages row); every add to the list stored in the view model's ArrayList field
    // except the one after "me/setting" is removed, and the login / profile header container
    // (CollapsingMeasureHeightConstraintLayout, only used by me_fragment_main) is forced GONE with forceViewGone, which
    // also keeps the collapsed header (collapsedUserLoginContainer) from ever showing. The "Log in" prompt card
    // (cvLoginPrompt, re-shown by account-state code) is removed from its parent in MeFragmentMainBinding's constructor
    // through extensions/wemuslim ViewHider.remove. It also pulls in "Hide Me tab extras". It does NOT hide VipCardView
    // (only "Hide premium banners" does). Cost: the toolbar keeps a status bar + 44dp spacer. A "Me tab opens
    // Settings" variant was assessed and not built: Settings is an Activity, tab clicks and programmatic
    // selection (deep link, state restore) share one MainBottomNavigationLayout dispatch method, and the label
    // sits in the obfuscated tab model. NOT examined: the runtime.
    val COMPATIBILITY_WEMUSLIM = Compatibility(
        name = "WeMuslim",
        packageName = "com.fyxtech.muslim",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00A63B,
        signatures = setOf("5d8c442d9373ce3ce62410957a6ae3ab3a559097ff1e83f59888cf78fcdbee0c"), // CN=athan, O=yalla
        targets = listOf(AppTarget(version = "3.5.5", versionCode = 151))
    )

    // Added 2026-10-14 on owner request: ads only. Pro and paywalled content are
    // server-side (entitlements and isPremium arrive from the server). First verified against
    // 14.6.2 (versionCode 637). Updated 2026-12-18 to com.divum.MoneyControl 14.6.4
    // (versionCode 639, Play arm64-v8a, signer CN=Ganapathy, O=Divum Corporate Services). App
    // classes keep their names, members are R8-renamed. No single local ad-free gate exists: the
    // "ad_free" entitlement only hides the app wall and a few Pro rows, the interstitial checks
    // the Pro flag, and ad-free users simply get a menu ad config without slots. Disable ads
    // therefore makes every lookup on the ad repository return null (the class the menu's
    // ad-config parser, found by its slot-key strings "native_ad"/"splash_top"/"splash_bottom"/
    // "dfp_custom", hands its HashMap to; lookups = instance-of + Map.get shape), redirects
    // Utility's sticky-ad "show" to "hide" (log prefixes "Utility hideAndShowAds Visibility
    // VISIBLE/GONE"), nulls the BannerAd video_preroll_url/tv_preroll_url getters (every video
    // screen then skips the IMA preroll), and hides Taboola's TBLClassicUnit on fetchContent.
    // 14.6.4 moved the app, the JJT SDK and the google_mobile_ads Flutter plugin from the classic
    // GMA SDK to the next-gen one (com.google.android.libraries.ads.mobile.sdk; the classic
    // classes left are only the mediation-adapter layer), so the GMA backstops now no-op the
    // next-gen loads (Interstitial/Rewarded/RewardedInterstitial/AppOpen ad and NativeAdLoader,
    // static entry and Companion, found by their load-callback parameter) without calling back,
    // hide the banner AdView on its (BannerAdRequest, AdLoadCallback) load, and make the shared
    // AdPreloader start answer false. The silent loads were re-checked 2026-12-18: no Java caller
    // waits on them (Utility's interstitial is fire-and-forget, JJT's interstitial handler is
    // never created, JJT banners only reset a flag). The Flutter screens' banner/native ads
    // report NO_FILL to Dart via the shared google_mobile_ads plugin hook (same anchors as
    // 433/Expert Player). MobileAds initialize is kept (the Flutter plugin and the JJT SDK wait
    // on its listener), so rule 9 does not apply. MoneycontrolSmokeTest asserts every hook. Not
    // yet run on an emulator; the Akamai BAP SDK reports the signing-cert hash in its sensor
    // data, so check that the re-signed build still loads the news feed.
    val COMPATIBILITY_MONEYCONTROL = Compatibility(
        name = "Moneycontrol",
        packageName = "com.divum.MoneyControl",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0066A1,
        // Experimental (owner decision 2026-10-14): shipped without a device test because the
        // emulator is blocked by Akamai even on the original app.
        signatures = setOf("032e7418eec3fc2935e7235dca5abb40f180f57b616977499b24634c96b26064"), // CN=Ganapathy, O=Divum Corporate Services
        targets = listOf(AppTarget(version = "14.6.4", versionCode = 639, isExperimental = true))
    )

    // Verified 2026-10-15 against projekt.launcher 2.2.7 (versionCode 20207, APKMirror bundle
    // merged with APKEditor; signer O=projekt, SHA-256 b83ad17c...f603, same bytes on APKPure).
    // Launcher label "hyperion". No PairIP, packer or self-signature check; no ad SDKs (Firebase
    // Analytics/Crashlytics only). App code is R8-renamed into hype/* and the premium-related
    // strings are encrypted, so Enable Premium anchors on shape: the holder class is the one whose
    // static (Context, String, String, String)String token signer calls SecretKeySpec.<init>,
    // Mac.getInstance and Base64.encodeToString (the app's only Mac user) and whose <clinit> seeds
    // the premium MutableStateFlow<Boolean> from Boolean.FALSE. Every premium reader collects that
    // one flow. The patch seeds it TRUE, loads 1 into the boolean App.onCreate boxes with
    // Boolean.valueOf before its cold-start write into the flow (found by the flow's
    // sget-object + (Object, Object)Z compare-and-set shape), and makes the holder's static
    // no-arg reset (the void that writes FALSE into the flow) return at once. The token signer,
    // the shared StateFlow class, Firebase and the Launcher Key AIDL are untouched.
    // HyperionSmokeTest asserts all three hooks. The CLI (no -f) rewrites exactly two classes
    // (App and the holder), and apkanalyzer shows the TRUE seed, the return-void reset and
    // const/4 1 before valueOf; a full stock-vs-patched smali diff confirms only those two classes
    // change. Emulator (morphe-test, API 35): stock shows the "plus users" upgrade dialog on
    // Typography; patched opens it with no badge or dialog, and premium survives a force-stop
    // and a reboot. No crashes.
    // 2026-10-25: updated to version 2.2.13 (versionCode 20213; APKPure XAPK merged, same signer);
    // HyperionSmokeTest passes on patcher 2.0.0; anchors unchanged.
    // 2026-11-07: updated to 2.2.16 (Play arm64 build via gplaydl, versionCode 20216, same signer), all patches apply unchanged; smoke + CLI without -f.
    // Runtime not run yet; smoke test and CLI run only.
    val COMPATIBILITY_HYPERION = Compatibility(
        name = "Hyperion Launcher",
        packageName = "projekt.launcher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3C59AD, // Mid-point of the icon's blue-to-indigo background gradient.
        signatures = setOf("b83ad17c73dc062be4dc188f2b91e7f7632f69f85f962616e6866effe43bf603"), // O=projekt
        // 2026-11-18: updated to version 2.2.17 (versionCode 20217, same signer).
        // 2026-11-20: updated to version 2.2.19 (versionCode 20219, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.
        // 2026-12-07: updated to 2.2.20 (20220, Play arm64-v8a, same signer). The reset filter was broadened to the new boolean setter; HyperionSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-15: Disable telemetry added on 2.2.20 (Firebase Analytics, Crashlytics, Sessions via forceFirebaseManifestSwitches;
        // the arbiter getter is the single synchronized ()Z of the class whose constructor reads the Crashlytics key, log line
        // stripped). HyperionSmokeTest, FingerprintProbe (2 OK-unique), CLI without -f and the full comparison (5 methods changed,
        // manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-17 updated to 2.2.22 (20222): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 8 intended premium and telemetry hooks only. Runtime NOT_RUN.
        // 2026-12-20 (2.2.22, no target change): new Extend grid and icon size ranges. The Grid page factory (literals
        // 70/130 + the "grid" key) and the four page factories that load string/iconography_drawer_icon_size_title get
        // new bounds in the Kotlin IntProgression(III) calls' own registers ("Step must be non-zero." anchors the
        // class), with the stock values restored after each call because R8 shares the registers: desktop/drawer
        // columns and rows 4..12 -> 3..16 (not 2: Launcher3 drops items that no longer fit), dock icons 4..8 -> 2..10,
        // icon size 60..140 -> 40..200; row height, dock pages and label size stay. integer/iconography_size_min/max
        // 60/140 -> 40/200 widens the runtime coerceIn. No clamp on the grid prefs. Smoke test, real matcher (new
        // fingerprints OK-unique) and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // aapt2 dump resources, stock vs patched: only integer/iconography_size_min/max change; the duplicate
        // xml/accessibility_service_config names come back as xml/xml_0x7f160000 / _0x7f16001b (same ids and file, no
        // lookup by name in the dex).
        // Emulator: sliders reach 3-16 / dock 2-10 (stock 4-12 / 4-8), a 3x3 grid with a 2-icon dock relays the home
        // screen, icons resize at 40% and 200%.
        targets = listOf(AppTarget(version = "2.2.22", versionCode = 20222))
    )

    // Checked 2026-11-21 against ginlemon.flowerfree 6.6 build 026 (versionCode 660260; Play arm64
    // split set merged with APKEditor, signer CN=vincenzo colucci, SHA-256 dbc3effb...2de60).
    // App code is R8-renamed (ginlemon.flower.App, Lz99, Ld74...), so every anchor is a library API,
    // a stable string or a shape. Disable telemetry: (1) the no-arg boolean method that reads a
    // FirebaseAnalytics field and calls Boolean.valueOf is the inlined
    // setAnalyticsCollectionEnabled(userChoice); false is loaded into its argument register before
    // the call, so Firebase and the app's own flag stay off at start and on every preference change;
    // (2) FirebaseAnalytics.logEvent, the only (String, Bundle) void in the kept class, returns at
    // once; (3) Crashlytics' renamed setCrashlyticsCollectionEnabled(boolean) (the (Z)V holding
    // "firebase_crashlytics_collection_enabled" next to SharedPreferences.Editor.putBoolean) gets
    // its parameter overwritten with false. Hide promotions: the remote-config data class is found
    // by its toString prefix "SLConfig(isDefaultConfig="; its single constructor (one build path
    // for the default and the fetched config) gets isRatingActivityEnabled,
    // isScheduledPromoEnabled, isSeasonalPromoEnabled, showSurveyTip and enableProBanner set to
    // false and periodicPromoSchedule set to "" at entry. The property-to-parameter map is derived
    // at patch time from the toString labels and checked against the constructor types (026 and 029,
    // checked in the 029 decompile: p6, p12, p13, p25, p28 and p16). The schedule reader tests length() > 0 before parsing, so ""
    // is safe. The Play review prompt is gated by isRatingActivityEnabled (its guard returns false when the flag is false), so it needs no hook.
    // Spoof signature (a dependency of both patches): App.onCreate starts a coroutine that reads
    // getPackageInfo(pkg, GET_SIGNATURES).signatures[0], takes its SHA-1 and, when it equals neither
    // 0C6F28FE... nor DFAAB993DE750D7B5430BBD4217472311D94F9D0, logs "Not genuine apk..." and calls
    // System.exit(0), so a re-signed build would close at start. The Play certificate read from the
    // v3 block (SHA-256 dbc3effb...) has SHA-1 dfaab993de750d7b5430bbd4217472311d94f9d0, the second
    // constant, so the shared spoof satisfies the check. The other signature reader, a static int
    // method that calls getPackageInfo("ginlemon.flower.slcompanionapp", 0x40), inspects the
    // companion app, not this one, so the spoof (own package only) leaves it alone.
    // Enable Premium: ported from MrCool-888/mrcool-patches (GPL-3.0), adapted from
    // hoo-dles/morphe-patches (copyright 2026 Hoo-dles, GPL-3.0). The PurchasableItems holder's
    // static initializer gets the "lifetime" item set to true through its own setter and fires
    // "ginlemon.action.hasPremiumAccessChanged", so feature gates, the licence provider and widgets
    // see one consistent Pro state; the Play Billing refresh's revoke flag is forced false, because
    // a sideloaded app gets no purchases and the stock refresh would clear that state again.
    // Fix Galaxy Buds3 Pro widget: ported from the same project. Samsung's provider still points at
    // the One UI 6/7 configure activity, which redirects without forwarding the launcher's result,
    // so both stock config launches are replaced with a helper that starts
    // WidgetSettingActivityUI85 directly on One UI >= 80500 (Buds package, same profile, activity
    // exported/enabled), otherwise falls back. The size publisher is wrapped for Buds so only the
    // current measurement is reported (min = max = current) and the invalidation coroutine keeps
    // the last usable size; other widgets keep the stock path. Runtime NOT_RUN (needs a Galaxy
    // device with Buds3 Pro + One UI 8.5/9); smoke test, CLI and decompile only.
    // No ad SDK in dex (only the gms ads-identifier from Firebase measurement; no
    // MobileAds/AdView/MAX); Disable ads not applicable and not shipped.
    // Runtime not run (NOT_RUN); smoke test, CLI without -f and apkanalyzer only.
    // 2026-11-30: updated to 6.6 build 029 (versionCode 660290), the build issue #196 asked for, now
    // served by Google Play (fetched with goopdl, device profile B1 = Galaxy S25 Ultra; Play split set
    // merged with APKEditor, same signer dbc3effb...2de60). Telemetry, promotions and the signature
    // spoof apply unchanged. The ported Enable Premium and Buds widget fingerprints pinned R8 names
    // (Lk19;, Lhec;, Laz4;, Laac;) that 029 renamed; they now match by shape plus stable strings
    // ("billing_legacy_grants", "Cannot update widget size", "appWidgetSizes" in invokeSuspend), each
    // unique in 029. The licence refresh's revoke flag is now v18, which const/4 cannot address (rule
    // 11; the one-instruction snippet failed with "Collection is empty"), so const/16 is used through
    // the checked helper. Smoke test, CLI without -f and decompile pass on 029; runtime NOT_RUN.
    val COMPATIBILITY_SMARTLAUNCHER = Compatibility(
        name = "Smart Launcher",
        packageName = "ginlemon.flowerfree",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3, // Smart Launcher's blue
        signatures = setOf("dbc3effb13da2f7447a07f29b9e9c605e301d001196301897a1656c75b22de60"), // CN=vincenzo colucci
        // 2026-12-07: updated to 6.6 build 030 (660300, Play arm64-v8a, same signer). SmartLauncherSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-15 (#196): opt-in "Hide hidden apps entry" (built 2026-11-27, unshipped until now): both drawer
        // menu builders drop the Hidden apps entry (the Compose button stays as "Exit" while the list is open) and
        // holding the drawer title for 2 s opens the list through DrawerPanel's own opener, so the PIN/biometric
        // gate still applies. Drawer fingerprints OK-unique in the real probe; SmartLauncherSmokeTest and the
        // HoldGesture unit test pass; runtime NOT_RUN.
        // 2026-12-19: updated to version 6.6 build 031 (versionCode 660310, Play, same signer). The widget
        // reconfiguration launch moved from a lambda invoke() into a plain R8-named method, so
        // WidgetReconfigurationFingerprint now takes the one app caller outside AppWidgetEncapsulationActivity;
        // the Drawer constructor has 19 registers (p0 = v16), so Hide hidden apps entry copies this to v1 first.
        // Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.
        // 2026-12-20: three additions on 6.6 build 031, each changing one constant argument (set before the call,
        // restored after it). Longer calendar look-ahead: the calendar widget's "Number of days to show" slider
        // (7..21 in steps of 7, default 14) ends at 91; found by string/prefCalendarLookaheadDaysTitle, not an R8 name.
        // (The registry's pref_calendar_look_ahead_hours default is read only by a change listener and was a no-op;
        // not used.) Shorter random wallpaper interval: the refresh period row's minimum 3600 s becomes 900 s
        // (WorkManager's shortest period). Hide promotions also starts the feed's Beaky News banner and tip dismissed.
        // Smoke test, the real probe (new fingerprints OK-unique), CLI without -f and the method comparisons pass.
        // Runtime on morphe-test: the slider stops at 91 and the widget at 56 days lists events 20 and 45 days out
        // (stock 14 days: none); the period dialog accepts 15 minutes and rejects 10 ("between 15 minutes and 30
        // days"). The Beaky banner did not show even with both flags false (feed conditions), so it is not observed.
        // Experimental options are already unlocked in stock by long-pressing Version info: no patch.
        targets = listOf(AppTarget(version = "6.6 build 031", versionCode = 660310))
    )

    // Written 2026-10-15/16 against com.guardian 6.238.23405 (versionCode 23405), the STABLE
    // build: an owner-supplied APKCube bundle merged into one APK. The bundle's base.apk is signed
    // by Guardian (CN=Android, O=Guardian News and Media, SHA-256 4965429e...9e7d) with a Play
    // stamp; the merged APK's own signature no longer verifies (expected after the merge). No
    // packer, PairIP or app signature check. R8 renames the app's own classes in this build
    // (com.guardian.* and com.theguardian.* included), so every anchor is a string, a kept
    // library/Retrofit/app class name or a method shape.
    // Disable article limit (scope: no limit wall, warm-up prompt or offline wall; the free
    // sign-in gate is kept): GetMeterApiState, the only caller of the kept Retrofit
    // RetrofitApi.message (cross-checked by "Failed to get metering message for articleId: "),
    // returns None(shouldTrackArticleView=false) at entry (the None class is found by its
    // toString), so no meter request is made and no article view is counted. GetMeteringStateImpl
    // (the only (String, continuation) caller of it, cross-checked by the SignInWall and
    // OfflineWall singletons and "sign_in_date_key") returns that None instead of the
    // OfflineWall; its SignInWall branch is untouched.
    // Disable ads: the single GMA load method (strings "preparing ad request: %s", "No consent
    // given for google ads", "Forced ad failure"; AdManagerAdView second parameter) reports a
    // LoadAdError to the view's AdListener and returns before the GMA request and the Amazon APS
    // bid, like its own consent path; ShouldLoadAds (no-arg Z reading a RemoteSwitches$Companion$Key
    // and isPremium()) answers false. MobileAds, isPremium and UserTier are untouched.
    // GuardianSmokeTest asserts all four hooks.
    // Disable telemetry (added 2026-10-16, same build): SdkManager's gate, the only concrete
    // (Sdk)Z method that reads the Sdk's RemoteSwitches$Companion$Key field and calls isPremium()
    // (the Sdk data class is found by its "Sdk(remoteSwitchKey=" toString), answers false, the
    // app's own no-consent path: InitializeAvailableSdks deinitialises every SDK and Comscore,
    // Nielsen, Adjust, Braze, Permutive, Confiant, APS and Teads never start (Braze marketing
    // pushes and in-app messages go too). The Ophan uploader ((NativeAppSubmission)V with
    // "https://ophan.theguardian.com/mob" and "Ophan submission failed") returns at once, so the
    // worker drops the queued events. In the kept FirebaseAnalytics class the only instance (Z)V
    // (setAnalyticsCollectionEnabled) loads false first and the only (Bundle, String)V (logEvent)
    // returns at once; in Crashlytics (R8-renamed, found by getInstance's "FirebaseCrashlytics
    // component is not present.") the only instance (Z)V loads false first and the only
    // (String)V (log) returns at once. The push "received" beacon (the (Object)Object method
    // with the mobile-events notification/received URL) returns Boolean.FALSE before the request;
    // the notification is shown before it runs. The manifest gains
    // firebase_analytics_collection_deactivated=true. FCM, Remote Config, Sourcepoint, the
    // consent check and AcquisitionEventsService are untouched. GuardianSmokeTest asserts every
    // hook and the meta-data.
    // Decompile-checked 2026-10-16: a CLI build (no -f) with all three patches, every hooked
    // method and the manifest flag match. Resource names come out renamed (e.g. appBar).
    // Emulator 2026-10-16 (stock control, same test key): cold starts, onboarding, Settings and
    // Advanced Settings all render; FA logs "deactivated via the manifest", Adjust stays
    // disabled. The Sourcepoint consent screen shows on fresh installs of both builds; the
    // server decides (pv-data msgId 1511924). A WebView SIGSEGV in libmonochrome_64 at the same
    // pc hits stock too (environment). The emulator gets no ads and stock showed no meter
    // wall in about 11 articles, so ad removal and the article limit are verified in bytecode
    // only. FCM fails with the same 403 on stock (environment).
    // 2026-10-25: updated to version 6.239.23439 (versionCode 23439; APKPure XAPK merged,
    // armeabi-v7a, same signer); GuardianSmokeTest passes; CLI (no -f) applies all 3 patches,
    // 11 methods plus the manifest change, no string values changed (rule 12). The resource
    // rebuild renames 4 case-colliding id names (appBar/appbar, checkBox/checkbox) to id_0x...;
    // no code looks them up by name. Emulator not re-run for this bump.
    // 2026-11-04: updated to version 6.241.23504 (versionCode 23504; Play download via gplaydl,
    // base + arm64 config splits merged, same signer 4965429e...). Since 6.240 R8 renames most of
    // the GMA SDK (LoadAdError is lt7, AdListener tc, onAdFailedToLoad tc.b, BaseAdView.loadAd b),
    // so the old prologue failed on "Could not find class LoadAdError". The app's ad funnel is
    // unchanged: the single load method (hl0.f(jd, AdManagerAdView), same three strings) still
    // makes the app's only Amazon APS request (DTBAdRequest) and the only GMA load; its callers are
    // AdvertCardView, the interstitial page and the article MPU runnable. Disable ads step 1 now
    // reads the error type, its 5-arg constructor, getAdListener and the listener's failure method
    // from the method's own "No consent given for google ads" block and builds the same prologue
    // from them; every AdListener subclass ignores the error code. ShouldLoadAds (h8c.a) is
    // unchanged. FingerprintProbe: all ten guardian fingerprints OK-unique. GuardianSmokeTest
    // passes (it reads the types the same way); CLI (no -f) applies all 3 patches; apkanalyzer
    // shows the prologue (getAdListener on p2, new lt7(3, "Ads disabled", ...), tc.b, return-void)
    // and h8c.a returning false. Emulator not run.
    // 2026-11-16: added Spoof signature (issue #164, notifications do not work). Firebase
    // Installations sends the app's signing-certificate SHA-1 as X-Android-Cert, so the re-signed build
    // most likely gets 403 API_KEY_ANDROID_APP_BLOCKED and Pushy never gets an FCM token. The 2026-10-16
    // emulator note above saw the same 403 on its stock control, which was re-signed with the test key,
    // so its "(environment)" attribution is superseded by this cause. News alerts go FCM -> Pushy and
    // Disable telemetry is not on that path (only the received beacon); Braze-delivered marketing
    // pushes stay off while Disable telemetry is on. The shared builder routes every getPackageInfo call through the signature
    // extension with the original Guardian cert (SHA-256 4965429e...a9e7d, matches signatures above).
    // Cause analysis is static; runtime is NOT_RUN (no owner-approved emulator run).
    // 2026-11-25: updated to version 6.242.23548 (versionCode 23548; Play download via gplaydl,
    // arm64 merge, same signer 4965429e...). GuardianSmokeTest passes (no separate old-vs-new dexindex diff was run; only obfuscated names rotated);
    // CLI (no -f) applies all 3 patches + Spoof signature. Emulator not run.
    // 2026-12-03: updated to version 6.243.23599 (versionCode 23599, same signer cert 4965429e...).
    // FingerprintProbe: all ten guardian fingerprints OK-unique (R8 renames only; PushReceivedBeacon
    // body changed but is still unique). Disable article limit step 2 re-anchored: GetMeteringStateImpl
    // gained a List parameter, (String, ContinuationImpl) -> (String, ArrayList, ContinuationImpl), so
    // its shape check is now String first, continuation last, two or more parameters (GetMeterApiState
    // stays two). GuardianSmokeTest passes. Runtime NOT run.
    val COMPATIBILITY_GUARDIAN = Compatibility(
        name = "The Guardian",
        packageName = "com.guardian",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x052962, // Guardian navy.
        signatures = setOf("4965429ead99251c84c2d557d4e6f36c7bc3b35c1ea18e1996bcca13e55a9e7d"), // CN=Android, O=Guardian News and Media
        // 2026-12-13: updated to 6.244.23684 (23684). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.
        // 2026-12-17: updated to version 6.244.23717 (versionCode 23717, same signer). The remote-switch key class moved from
        // com.guardian.util.switches.RemoteSwitches$Companion$Key to com.theguardian.remoteswitches.RemoteSwitches$Key, so ShouldLoadAds and the
        // SdkManager gate fingerprints (and the smoke test) now use the new name. GuardianSmokeTest PASS, FingerprintProbe 10/10 OK-unique, CLI 2.7.0
        // without -f applied all four patches; full comparison: 89 methods changed, all intended (getPackageInfo routed through the spoof extension,
        // ad load + ShouldLoadAds, metering, Firebase/Crashlytics/Ophan/push beacon/SDK gate), manifest gains only the analytics-deactivated
        // switch; the aapt2 resource dump differs only by the Windows case-insensitive id renames (rule 12). Runtime NOT_RUN.
        // 2026-12-20 (6.244.23717, no target change): new Disable nags (the active-messages lambda passes its result
        // list through a new private static helper before the toSet return, which drops MessageIds of the chosen
        // build-time categories: onboarding, tooltips, cards, promos and the review request on, notification prompts
        // off; all 41 names mapped, LegacyPostContentOnboarding and MyGTabVisits stay stock, GuardianSmokeTest fails
        // on an unmapped name). Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a
        // stock-vs-patched comparison pass. Emulator: launches without a crash; the gated prompt itself was not reached.
        targets = listOf(AppTarget(version = "6.244.23717", versionCode = 23717))
    )

    // Updated 2026-10-23 to com.yahoo.mobile.client.android.sportacular 12.26.1 (versionCode
    // 11168590): owner-supplied apkcube bundle, merged, arm64-v8a only; signer CN=Yahoo! mobile CA,
    // O=Yahoo! Inc., cert SHA-256
    // d3f1fb1b2c81e096e3f5809a503afda0cfaf56b9d39dedc656ee2660acef614c, the same as the APKMirror
    // 12.10.3 bundle. Disable ads is unchanged (all three anchors still match once). Hide betting
    // promotions is re-anchored: 12.26.1 removed SportsbookPromotionHelper (and the
    // sponsored-moments promotion path) that the old fingerprint called for, and R8 now renames
    // BettingImageBannerCtrl (12.26.1: ui/card/bettingimagebanner/control/a). The same CardCtrl data
    // override (M2(Object)) is now found by shape: (Object)V, the "placement" key it passes to the
    // betting-promo data service, and a call into the kept CardCtrl base class. It returns at once,
    // so the server bettingPromo banner (now its only source) is never requested. Status 2026-10-23
    // on 12.26.1: YahooSportsSmokeTest passes, FingerprintProbe has all four fingerprints
    // OK-unique, and the CLI (no -f) applies both patches. A whole-APK dexindex diff shows exactly
    // the 6 target methods changed in 4 classes (ad card setData GONE, the 3 sponsored-moments
    // getters false, getAdTagUri null, M2 return-void); manifest and resources are byte-identical.
    // Emulator (ARM translation, stock control): no crash; the Home, Scores and game-page ad cards
    // are gone with no empty slot and the IMA SDK no longer loads; the game video still plays.
    // Not runtime-tested: the BetMGM banner (it never appears on the emulator, stock included) and
    // a video pre-roll (the Watch video is region-blocked, SS-202, in both builds).
    // Verified 2026-10-15 against 12.10.3
    // (versionCode 11166823, APKMirror bundle merged; signer CN=Yahoo! mobile CA, O=Yahoo! Inc.,
    // SHA-256 d3f1fb1b...614c, same as 12.9.2). No packer, PairIP or billing. App view/controller
    // and Verizon Media player class names are kept; members and helper classes are R8-renamed.
    // Disable ads: SportsAdCardView's typed setData (the view behind every ad card, the webview
    // top pencil and the video-screen ad) sets GONE and returns before it builds or loads the ad
    // view; the sponsored-moments config manager (found by its "stream_taboola_ad_enabled" and
    // "sponsored_moments_use_gam_ads" keys) answers false from every public no-arg boolean getter
    // (Taboola native pencil, Taboola stream ads, GAM pencils); SapiMediaItem.getAdTagUri returns
    // null, so no IMA pre-roll is requested. MobileAds, the SponsoredMoments initializer and the
    // generic config delegate are untouched. Not covered: ads inside web articles (server-side
    // pages), the sponsor splash and sponsored comments.
    // Hide betting promotions (12.10.3 anchor, replaced above): BettingImageBannerCtrl's data
    // method (the caller of SportsbookPromotionHelper.shouldShowBettingImageBanner) returns at
    // once, so the BetMGM banner view stays GONE (it hides itself in its constructor) and neither
    // promotion source is fetched. Odds, the Sportsbook hub and the six-pack betting prompt are untouched.
    // YahooSportsSmokeTest asserts all four hooks. CLI (no -f) applies both patches and a full
    // smali diff shows only the four target classes change. Emulator (morphe-test): stock shows
    // ad cards (V) on home, scores, game, team and news and 19-57 IMA log lines around video;
    // patched has every SportsAdCardView GONE, no ad containers, 0 IMA log lines, and videos
    // play. No BetMGM banner appeared on either build, so Hide betting promotions is
    // bytecode-verified only.
    // 2026-11-03: target moved to 12.27.0 (versionCode 11168613, Play arm64 build via gplaydl, same
    // signer). R8 now renames SapiMediaItem's methods (getAdTagUri is X2()) but keeps its field
    // names, so the ad-tag getter is found by shape: the only no-arg String method reading the
    // adTagUri field. The other three anchors are unchanged. YahooSportsSmokeTest passes, a CLI
    // run without -f applied both patches, and X2() disassembles to const/4 0 + return-object.
    // 2026-11-03 emulator (patched build of the release batch, stock control): two cold starts, no crash.
    val COMPATIBILITY_YAHOO_SPORTS = Compatibility(
        name = "Yahoo Sports",
        packageName = "com.yahoo.mobile.client.android.sportacular",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2, // Yahoo purple.
        signatures = setOf("d3f1fb1b2c81e096e3f5809a503afda0cfaf56b9d39dedc656ee2660acef614c"), // CN=Yahoo! mobile CA, O=Yahoo! Inc.
        // 2026-11-11: updated to 12.28.1 (versionCode 11168679): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-20: updated to version 12.29.0 (versionCode 11168702, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.
        // 2026-12-10: updated to 12.30.0 (versionCode 11168768, Play, same signer); smoke test passed;
        // CLI without -f applied all patches (output 904A9B9C259AB04A59DDDF3D0A1D20945824723756AF17C4658A4B3677241FA1);
        // independent apply byte-identical, 6 intended methods; merged split set keeps the original
        // signer in provenance. Runtime NOT_RUN.
        // 2026-12-19: updated to version 12.31.0 (versionCode 11168802, Play, same signer). R8 inlined the
        // taboolaStreamAdEnabled getter into the Taboola stream ad view, so Disable ads now forces that inline
        // read false (the view then takes its own hide path); the config manager keeps two getters (Taboola
        // native pencil, useGamAds), both forced false. Smoke test, the matcher (CLI --validate), CLI without -f and the
        // stock-vs-patched comparison pass. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "12.31.0", versionCode = 11168802))
    )

    // Smoke-tested 2026-10-15 against com.pzolee.bluetoothscanner 1.9.3 (versionCode 93, APKPure
    // single APK, the only source checked; signer CN=Zoltan Pallagi, SHA-256 62799dca...0e380).
    // Launcher label "Bluetooth Scanner". The whole app, GMA included, is R8-renamed. Disable ads:
    // MainActivity's MobileAds init-complete listener (1.9.3: ib0.a(q40)), the one place that loads
    // both the banner and the interstitial, returns at once. It is found by the live interstitial
    // unit "ca-app-pub-9043738977093939/5919566899" plus its (one param)V shape and its check-cast
    // to the kept GMA AdView (the unit's only other holder, the no-arg reload after a dismissed
    // interstitial, has neither). The banner AdView is GONE in the layout and only its onAdLoaded
    // makes it VISIBLE; both interstitial shows are null-guarded. MobileAds.initialize is untouched.
    // BluetoothFinderSmokeTest asserts the hook. CLI (no -f) changes only that class. Emulator:
    // stock shows a live "Test Ad" banner; patched has myAdView GONE and no ad requests, and
    // scanning, Settings and Filters work. The interstitial trigger was not reached at runtime.
    val COMPATIBILITY_BLUETOOTH_FINDER = Compatibility(
        name = "Bluetooth Scanner",
        packageName = "com.pzolee.bluetoothscanner",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1084F7, // The icon's Bluetooth blue (on black).
        signatures = setOf("62799dcaf6986c6c512397a1d0bcb7f2f212685f3f97f8c5f3f5084f8df0e380"), // CN=Zoltan Pallagi
        // 2026-11-13: updated to 1.9.4 (versionCode 94, same signer). No re-anchor needed:
        // BluetoothFinderSmokeTest green on the new APK, the CLI without -f applied Disable ads and
        // changed 1 class, and the disassembled listener (still ib0.a(q40)) starts with return-void.
        // Runtime not run on 1.9.4.
        // 2026-12-13: updated to 1.9.5 (95). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.9.5", versionCode = 95))
    )

    // Smoke-tested 2026-10-15 against com.macdom.ble.blescanner 4.8 (versionCode 74, single APK,
    // same file on APKMirror and APKPure; signer CN=Ashok Domadiya, SHA-256 bdfa4f78...0a977).
    // App class names are kept; ads use the next-gen GMA SDK. Disable ads: AdmobBanner (found by
    // its live unit "ca-app-pub-9113721270828121/8819258755") loadBanner(Context, RelativeLayout)
    // sets the container GONE and returns, which covers all 6 banner screens.
    // AdmobInterstitial (live unit "ca-app-pub-9113721270828121/2787645901")
    // loadInterstitialAds(Context) returns at once, and HomeActivity's no-arg caller of it
    // (4.8: loadInterADS) returns before it creates the AdmobInterstitial, so the field stays null
    // and showAd/showAdForHelp/showAdHistoryData open the radar, help or export screen directly.
    // The show paths, MobileAds initialization, UMP consent and billing are untouched.
    // BleScannerSmokeTest asserts all three hooks and the unchanged showInterstitialAds. CLI (no -f)
    // changes only AdmobBanner, AdmobInterstitial and HomeActivity. Emulator (after answering the
    // UMP form, which ads wait for): stock shows "Test Ad" banners in all six containers and 8
    // /mads/gma requests; patched has every container GONE, 0 ad requests, and Radar and Help
    // open at once.
    val COMPATIBILITY_BLE_SCANNER = Compatibility(
        name = "BLE Scanner",
        packageName = "com.macdom.ble.blescanner",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E59A8, // Mid-point of the icon's blue gradient.
        signatures = setOf("bdfa4f78a08ea34576beba64605359c93df8ae7b6b53f896741af52d3a8a0977"), // CN=Ashok Domadiya
        // 2026-12-11: updated to 4.9 (76, Play, same signer). BleScannerSmokeTest 1/0; CLI 2.1.1
        // without -f applied Disable ads (output 8F199643EDBD286B6CA186ACA2CCD390D5C0470556BB2B955E0EF9997B87AD5B);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.9", versionCode = 76))
    )

    // Smoke-tested 2026-10-15 against ru.wasiliysoft.ircodefindernec "14.17.0 build 206 InAPP"
    // (versionCode 206, APKPure XAPK merged with APKEditor, arm64-v8a only). Signer: v3 lineage
    // from a Play-generated key (bd76d6d6...4849) to CN=Vitaliy Vasilchenko, O=WasiliySoft, SHA-256
    // 79131c22...c2c3 for SDK 33+ (Play app signing key upgrade); Play source stamp. No packer or
    // shield. The app is R8-renamed; ads are Yandex Mobile Ads 8.3.0 (Google only through Yandex
    // mediation), whose class and method names are kept. Disable ads:
    //   - Banners: the banner helper's constructor (14.17.0: m6.<init>(String, LinearLayout, Z, I),
    //     the only place a BannerAdView is built; found by that shape plus its
    //     BannerAdSize$a.sticky and BannerAdView.<init> calls) sets the container GONE and returns
    //     right after storing it, after the super call. That covers all four units
    //     (R-M-10827245-1/2/3 on PagerFragment, SmartScanActivity, ScanActivity and
    //     NotFoundIrServiceActivity). Its destroy method null-checks the banner and the job, and
    //     the refresh coroutine is only launched from the skipped tail.
    //   - Interstitial: the suspend loader (14.17.0: xd2.a(Activity, String, long, Continuation),
    //     the only place an InterstitialAdLoader is built; found by its "InterstitialAdLoadResult"
    //     log tag, the InterstitialAdLoader.<init> call and its (?, String, long, ?) shape) returns
    //     kotlin.Unit at once, like its own load-failure path. Unit (14.17.0: lp5) is found by
    //     its toString "kotlin.Unit"; null is the fallback. MainActivity's R-M-10827245-5 is never
    //     loaded.
    // The Yandex SDK init, the PREF_PREMIUM / billing logic and Play Integrity are untouched.
    // CloudActivity sends a Play Integrity token with cloud catalogue requests, so the server
    // may reject re-signed builds there; that is a signing effect, not caused by the patch.
    // 2026-12-15: "Disable telemetry" added on the same 14.17.0 APK: shared forceFirebaseManifestSwitches
    // (Analytics deactivated/ad-ID reads, the Crashlytics key holder's only synchronized ()Z getter since
    // R8 stripped the log line, the Sessions override; no Performance), and AppMetrica's kept static API:
    // both AppMetricaLibraryAdapter.activate overloads (the Yandex ads SDK's anonymous activation with
    // session auto-tracking), AppMetricaLibraryAdapter.reportEvent and AppMetrica.activate return at once.
    // Not covered: the ads SDK's own stats reporter. It calls activateReporter and then getReporter, and
    // getReporter activates the reporter with a default config by itself, so an activateReporter hook
    // would change nothing; getReporter must return a usable IReporter, so it is left alone.
    // 2026-12-15 Disable telemetry: IrCodeFinderSmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (9 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
    // IrCodeFinderSmokeTest asserts the ads and telemetry hooks. 2026-10-15 CLI (no -f, Disable ads) changed only m6
    // and xd2. Emulator: stock shows Yandex "Test Ad" banners on the Remotes and Excluded tabs and on
    // the no-IR notice; patched has ad_container GONE, no BannerAdView, and no crash across
    // rotations. The scan screens need IR hardware and were not reached; the interstitial did not
    // show on either build.
    val COMPATIBILITY_IR_CODE_FINDER = Compatibility(
        name = "IrCode Finder",
        packageName = "ru.wasiliysoft.ircodefindernec",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688, // The icon's teal background.
        signatures = setOf("79131c22b4d86ad2ab256d9fca57e7b7ffea7b84b09a67b4b26226ac7d92c2c3"), // CN=Vitaliy Vasilchenko, O=WasiliySoft
        targets = listOf(AppTarget(version = "14.17.0 build 206 InAPP", versionCode = 206))
    )

    // Verified 2026-10-15 against app.prolauncher "v2.4.2" (versionCode 269, APKPure XAPK
    // merged with APKEditor, arm64-v8a only). Signer: the Play app-signing key (CN=Android,
    // O=Google Inc., SHA-256 07fd559f...6da7) with a Play source stamp, so there is no developer
    // certificate to compare. No licence protection: no PairIP, LVL, Play Integrity or signature
    // self-check. Enable Premium: isPro is computed from the RevenueCat entitlements
    // "entitlement_id_pro" / "entitlement_id_pro_lifetime" (or the local 3-day trial) and kept in
    // two places, each read by its own set of gates: (1) the IS_PRO SharedPreferences boolean,
    // read through an obfuscated getter `getBoolean("IS_PRO", false) || trial` (~70 call sites:
    // Interrupt switch, swipe gestures, app categories, the Pro/Pro Membership entries), and (2) the
    // kept data class app.prolauncher.data.SubscriberInfo (isPro() / component1(), ~13 Compose
    // readers). The first version forced only (2) and unlocked nothing at runtime. Both now return
    // true: (1) found by the "IS_PRO" key plus shape (no-arg Z, SharedPreferences.getBoolean),
    // (2) by the kept class name plus shape. RevenueCat and the stored pref are untouched.
    // ProLauncherSmokeTest asserts all three methods. 2026-10-15: CLI build (no -f) decompile-
    // checked (x9.u0.q, isPro, component1 = const/4 1; return); emulator-5554 re-signed stock vs
    // patched: stock shows the Pro sheet for Interrupt, Swipe left and app categories; patched
    // toggles Interrupt (3 apps), opens the swipe-gesture choices, adds a category, and the Pro
    // item / Pro Membership row show the subscriber "Pro Member" sheet. Same after a cold start; no
    // crashes.
    // 2026-10-25: updated to version v2.4.3 (versionCode 271; APKPure XAPK merged, same signer);
    // ProLauncherSmokeTest passes on patcher 2.0.0 after one fix. v2.4.3 added a second no-arg Z
    // reader of "IS_PRO", the "trial just ended" check (trial started, trial over, not Pro, within a
    // day of the trial end; it drives the once-a-day trial sheet in ComposeMainActivity.onResume),
    // so the IS_PRO fingerprint matched twice. It now also requires the no-arg Z trial-check call
    // right after the getBoolean read, which only the Pro getter has; the trial-ended check is left
    // alone. SubscriberInfo anchors unchanged.
    val COMPATIBILITY_PRO_LAUNCHER = Compatibility(
        name = "Pro Launcher",
        packageName = "app.prolauncher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111, // The icon's near-black background (white glyph).
        signatures = setOf("07fd559fb0d1e34ee71433f11e1ca05945a069f8009d7214f74c3770a6bd6da7"), // Google Play app signing key
        // 2026-11-25: updated to version v2.4.5 (versionCode 276, Play via gplaydl, same signer); smoke test + CLI verified. The IS_PRO prefs getter class rotated (4 readers, plus a fifth read in MyApp.onCreate that the patch does not touch); the fingerprint still matches once and the three changed methods were disassembled.
        // 2026-12-15: added Disable telemetry (forceFirebaseManifestSwitches: Crashlytics arbiter getter false,
        // Sessions local override FALSE; no Analytics or Performance in the dex, the helper fails if they appear).
        // R8 stripped the arbiter log line and inlined its key read into the registrar, so the getter is found
        // by its own shape (synchronized instance ()Z with the "FirebaseCrashlytics" tag and Log.isLoggable;
        // its class is R8-merged, so it is never the anchor). ProLauncherSmokeTest asserts both hooks;
        // FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (2 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-19: updated to version v2.4.6 (versionCode 279, Play, same signer), no patch code changed.
        // Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "v2.4.6", versionCode = 279))
    )

    // Verified 2026-10-26 against bitpit.launcher 1.16.33 (versionCode 1639, owner-supplied
    // universal APK from APKCube; signer CN=Peter Huber, SHA-256 ccb91800...98ed, the same cert as
    // the APKPure 1.16.28 build). App code and the bundled androidx/Kotlin/Firebase classes are
    // R8-renamed into b/*; the WorkManager worker classes keep their names. Disable telemetry:
    //   - The six telemetry workers (GdprConsentSyncWorker, RetentionEventsWorker, the three
    //     Singular report workers and UsageReportUploadWorker) return Result.success() at entry
    //     from their renamed doWork (each one's only instance (1 arg)Object method). Success is
    //     found by its "Success {mOutputData=" toString; success() is its superclass's only static
    //     no-arg method returning it.
    //   - The Singular request sender (the only method with the "attribution" path string, shape
    //     (String, L, KSerializer, L)Object) returns Unit at entry; Unit is the class whose
    //     toString is "kotlin.Unit", and its INSTANCE field is the sender's own sget-object.
    //   - The app's Crashlytics enable method (()V, UUID.randomUUID + putString of
    //     "bitpit.launcher.key.CRASHLYTICS_USER_ID", in the class whose constructor throws
    //     "FirebaseCrashlytics component is not present.") returns at once.
    //   - The "firebase_analytics_collection_deactivated" read answers TRUE (shared
    //     forceAnalyticsDeactivated, bytecode only, no resource re-encode): the app turns
    //     collection on after its terms screen, and the deactivated switch overrides that.
    // NiagaraSmokeTest asserts all four steps. The CLI (no -f) applies it and exactly these 9
    // methods change; resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (x86_64,
    // stock re-signed vs patched, analytics allowed): Firebase Analytics logged 28 events in stock
    // and 0 patched ("deactivated via the manifest"); the consent-sync and Singular workers succeed
    // at once without sending, the follow-up Singular workers are never queued, no retries, no
    // crash, the launcher works. Side effect: the consent choice is no longer synced to Niagara's
    // server. HTTP traffic was not captured (the app does not log requests), and a local
    // crashlytics.installation.id is still created.
    // Enable Premium (2026-10-27): Niagara keeps its Pro entitlement as a three-boolean account
    // state (1.16.33: b/gzD9a0YbOD6gO7InQ4, toString "E(1=%s, 2=%s)") that the account JWT parse
    // builds from the "pro" claim and "flg" bit 0x20000 (a free/no-claim state is
    // (false,false,true), a Pro claim is (true,true,false)). The first flag is the Pro switch read
    // by ~100 methods (settings header, feature gates); the second is the account access switch
    // AccessDeniedActivity finishes on; the third is the app's own trial/no-claim value. The patch
    // finds the account record constructor (UUID, String, String, <flags>, com.auth0.android.jwt.*),
    // takes the flags type from its 4th parameter, checks it is three booleans with equals and a
    // (Z,Z,Z) constructor, and loads 1 into the constructor's first two parameters at entry. The
    // JWT parse, the DataStore and the Play Billing publishers are left alone, so the third flag
    // keeps the value the app built. NiagaraSmokeTest asserts the two constants and that the rest
    // of the constructor is the stock body. The CLI (no -f) applies it with Disable telemetry;
    // resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (x86_64, stock re-signed
    // vs patched, same data): stock's Niagara settings header shows "Free version" and the Pro
    // screen offers the trial; patched shows no "Free version" line and the Pro screen reads
    // "Thank you for your support." (Discover features / Manage membership), no crash, the home
    // screen works. Account sync is server-backed and still needs a real account.
    // 2026-11-03: updated to version 1.16.34 (versionCode 1640; Google Play arm64 splits via
    // gplaydl, merged; same CN=Peter Huber cert ccb91800...98ed). Both patches apply unchanged:
    // NiagaraSmokeTest passes all five steps (the account state is now b/yqYBor9KUlEcq5s13TeGY4W4Qv1i),
    // and the CLI (no -f) applies Disable telemetry + Enable Premium; apkanalyzer shows the six
    // workers' doWork returning Result.success(), the Singular sender returning Unit, the
    // Crashlytics enable method's return-void, the analytics read forced to Boolean.TRUE and the
    // (Z,Z,Z) constructor starting with const/4 p1/p2 = 1; resources.arsc and AndroidManifest.xml
    // stay byte-identical. 2026-11-03 emulator: cold starts OK, settings no longer say "Free version", the Pro screen says "Thank you for your support."
    // 2026-11-04: updated to version 1.16.35 (versionCode 1641; APKPure universal APK with all four
    // ABIs, since Google Play still served 1.16.34 to our account; same CN=Peter Huber cert
    // ccb91800...98ed). Both patches apply unchanged: NiagaraSmokeTest passes, the CLI (no -f)
    // applies Disable telemetry + Enable Premium, apkanalyzer shows the six workers' doWork
    // returning Result.success(), the Singular sender returning Unit, the Crashlytics enable
    // method's return-void, the analytics read forced to Boolean.TRUE and the account state's
    // (Z,Z,Z) constructor (now b/U1OKOurdkv) starting with const/4 p1/p2 = 1; resources.arsc and
    // AndroidManifest.xml stay byte-identical. Not run on a device yet.
    // 2026-11-05 (issue #123): added "Fix home screen numbers tile" (1.16.35 manager
    // b/SW2hvp9pUKPwwbUGc7p, builder qy3WTYmS4Jdr8PX6cXmVN, handler
    // ebDxmR22bhI68maS9WEy4N9l(Tip)Z). The Channels diagnostic tip's message is a fingerprint of
    // the channel widgets' concatenated hashCode() integers and was shown as a tile of giant
    // numbers; the handler now answers false. The patch finds the manager, builder and handler by
    // shape (no obfuscated names). NiagaraSmokeTest asserts the handler returns false and that the
    // stock handler was const-true. Emulator (fresh 1.16.35, patched build): cold start OK and the
    // normal onboarding tips still show; the diagnostic tile did not appear on a fresh install (it
    // needs the user's state/remote config), so its disappearance was not observed at runtime.
    // 2026-11-22 (issue #173): added "Raise widget stack limit" (opt-in, needs Enable Premium; 1.16.37).
    // Both anchors are in the same R8-renamed class and found by shape: the suspend add method (the
    // only one with the "Widget stack at " string; iget-boolean Pro flag, if-eqz, const/4 4 is the
    // Pro maximum, replaced by const/16 0x14) and the stack-full pre-check (same class; (List,Z,object)
    // returning Object; List.size, move-result, const/4 4, if-lt): its const stays (the register is
    // also passed on as a selector) and add-int/lit8 size,size,-16 goes right before the if-lt.
    // The limit of 20 is a chosen value, not an app constant. NiagaraSmokeTest asserts both edits.
    // Runtime NOT run: whether more than 4 widgets survive restart, backup/restore and sync is
    // unverified, and the home-screen stack, adapter, restore and popup widget paths were not read.
    // 2026-12-20 (1.16.41): added Custom weather provider (opt-in; Open-Meteo, no account or key; the extension runs
    // Niagara's own store/cache write by name inside a try, so a network, Open-Meteo or parse error falls back to
    // Niagara's own service; extension module niagara with unit tests) and Open Breezy Weather (opt-in:
    // tapping the weather opens Breezy Weather when installed). NiagaraWeatherSmokeTest PASS; FingerprintProbe 8/8
    // OK-unique; :extensions:niagara unit tests 5/5. CLI 2.7.0 without -f + full comparison on the final bundle: exactly
    // the fetch method and the Breezy launch method change, the extension classes are added, resources identical.
    // Runtime on morphe-test (with Enable Premium, fixed location Copenhagen): the home screen shows the temperature,
    // the weather2 cache holds the Open-Meteo answer, the forecast sheet shows hourly and daily points; with no network
    // the extension logged the failure and Niagara simply had no weather (no crash). Breezy not installed: the long
    // press starts nothing, no crash. Open-Meteo is named in the patch description (CC BY 4.0 attribution).
    val COMPATIBILITY_NIAGARA = Compatibility(
        name = "Niagara Launcher",
        packageName = "bitpit.launcher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x03004C, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("ccb918002c40334b416899258de4f730a36c5d38821b3cb6fcb8c15a4b8198ed"), // CN=Peter Huber
        // 2026-11-11: updated to 1.16.36 (versionCode 1642): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-20: updated to version 1.16.37 (versionCode 1643, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.
        // 2026-12-02: updated to version 1.16.39 (versionCode 1645, same signer, Play universal APK). The 6 Fingerprint objects are unique on the real matcher (FingerprintProbe); the class-scoped widget stack-full fingerprint and the numbers-tile handler/manager/builder (found by shape inside the patches) are covered by NiagaraSmokeTest, not by the probe. Smoke test + CLI without -f + decompile check; runtime not run.
        // 2026-12-03: updated to version 1.16.40 (versionCode 1646, same CN=Peter Huber signer; APK from the developer's GitHub release, Play still listed 1.16.39). R8 renamed most targets but the shape fingerprints still match. Enable Premium re-anchored: the account record constructor changed (4 params now), so the patch anchors on the static JWT parse method (strings "pro", "flg", "eml", "sid") and reads the flags class from its invoke-direct <init>(Z,Z,Z)V call. NiagaraSmokeTest asserts the flags constructor starts with const/4 p1/p2 = 1 and is otherwise stock. Runtime NOT_RUN.
        // 2026-12-17: updated to version 1.16.41 (versionCode 1648, same CN=Peter Huber signer, Play). NiagaraSmokeTest PASS, FingerprintProbe 6/6
        // OK-unique, CLI 2.7.0 without -f applied all four patches; full comparison: 13 methods changed, all intended (6 telemetry workers, Singular
        // sender, Crashlytics enable, Firebase switch read, Pro flags constructor, numbers-tile handler, widget stack add/full check), manifest
        // unchanged, only the baseline profiles differ; semantic review done. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.16.41", versionCode = 1648))
    )

    // Verified 2026-10-15 against mark.via.gp 7.3.3 (versionCode 20260823, single universal
    // APK, no native libs; signer CN=Various Tu, C=CN, SHA-256 3df7f89d...a390, same on APKMirror
    // and APKPure; Play developer Tu Yafeng). No packer or shield. Launcher label "Via". The
    // app and the bundled Firebase SDK are R8-renamed (FirebaseAnalytics keeps its class name, but
    // logEvent is a(String, Bundle) and setAnalyticsCollectionEnabled is stripped). Telemetry is
    // Firebase Analytics only; the tracker's crash method logs locally and Crashlytics never starts
    // (no FirebaseInitProvider) [wrong, corrected 2026-12-15 below: Crashlytics does start, and the
    // manifest edit is gone]. Disable telemetry: the tracker's event sink (7.3.3: t8/b.a;
    // 7.6.1: n81.a, found by its (String, Map)V shape plus its call to FirebaseAnalytics' only
    // (String, Bundle)V method) returns at once, and the manifest gets firebase_analytics_collection_deactivated =
    // true for the automatic events. The tracker init (t8/f.i) is left alone, because the hub
    // queues events until a tracker registers. The remote config fetch (c.viayoo.com/api/frontend),
    // which carries identifiers, is deliberately left alone as functional (it drives app
    // features), as are update/sync (app.viayoo.com), report-abuse and the ad-block filter list
    // downloads. ViaSmokeTest asserts the sink and the manifest switch. CLI (no -f) rewrites only
    // the sink plus the manifest; apkanalyzer shows return-void first in the sink and the meta-data set
    // to true. Emulator (FA verbose logging): stock logs 5 events (first_open, session_start,
    // fetch_conf, channel_new_unknown, search_google); patched logs "App measurement deactivated via
    // the manifest" and 0 events; browsing, search, bookmarks, settings and ad blocking work. The
    // manifest edit re-encodes resources; the UI was checked in English only.
    val COMPATIBILITY_VIA = Compatibility(
        name = "Via",
        packageName = "mark.via.gp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFB700, // The icon's largest stroke (amber; with red and blue, on white).
        signatures = setOf("3df7f89d3b8d1315f05710c914fccbcf3a4e24980afddccb8dcebde90836a390"), // CN=Various Tu
        // 2026-11-13: updated to 7.4.1 (versionCode 20261113); signer unchanged; smoke test passed.
        // 2026-11-27: updated to 7.5.0 (versionCode 20261125); signer unchanged. Smoke test passed; CLI without -f applied every patch. Runtime not run. 7.4.1 dropped.
        // 2026-12-10: updated to 7.6.1 (versionCode 20261210, same signer). ViaSmokeTest passed; CLI 2.1.1
        // without -f applied Disable telemetry (output C4B36943D40008C6EFFB68B3507E711627FCB9AAFA844A9BAD8EDF48F581FDD4);
        // independent apply byte-identical, resource table ID/value-equivalent. Runtime NOT_RUN.
        // 2026-12-15: Disable telemetry corrected. The claim above that Crashlytics never starts was wrong: the
        // tracker's constructor calls FirebaseApp.initializeApp (R8-renamed) and ComponentDiscoveryService
        // registers CrashlyticsRegistrar. The AndroidManifest.xml edit (a resource patch, rule 12) is replaced by
        // forceFirebaseManifestSwitches (Analytics deactivated TRUE + ad ID FALSE, Crashlytics arbiter getter
        // false; Sessions/Performance absent), anchored on the Firebase key strings and the "Crashlytics
        // automatic data collection " log line; the tracker sink hook stays. ViaSmokeTest asserts the forced
        // reads, the sink, and that no resource patch runs (manifest and resources.arsc byte-identical);
        // FingerprintProbe (1 OK-unique), CLI without -f and the full stock-vs-patched comparison (4 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "7.6.1", versionCode = 20261210))
    )

    // Added 2026-10-16 against ro.rcsrds.digisport 1.1.15 (versionCode 75, single universal APK;
    // signer CN=DigiSport, O=RCS&RDS, L=Bucharest, C=RO, SHA-256 014322fe...80c2853). Launcher label
    // "DigiSport". App code (ro.rcsrds.digisport.*) and its player library (ro.rcsrds.lib.player.*)
    // are not obfuscated, so every anchor is a readable class + method name with its full signature.
    // Disable ads: AdMobManager.loadAd hides the container and returns, requestAd / putAd return at
    // once (the app's only AdRequest / AdView.loadAd); VHSectionAd.bind sets the ad row GONE with
    // a 0 layout height; UiLivePreroll.getEnable answers false (no live "Reclama" pre-roll);
    // ArticleApiPayloads.getMVideoPreroll answers "" (no article/VOD pre-roll in GetArticleVod);
    // ExtensionServiceKt.initImaAds answers null, so media3 plays any item that still carries an
    // ad tag without ads (PlayerService.onCreate ignores the result; every mImaPreRoll reader
    // null-checks). MobileAds (never called by the app) and SatiManager (analytics) are untouched.
    // Disable ads also returns a new empty ArrayList from the four server
    // "ads" list getters (ApiArticleData/ApiEpgData.getAds, listingArticles.Data.getAdsList,
    // APIResultsResponseData.getAds), answers false from GetArticleDetailsLiveTab1.adConstraints
    // (<ad-api> elements), null from GetArticleDetailsWidgets.addAdWidget and returns early from
    // SyncEpgRepositoryBase.addBanner. Hide betting odds: UIResultsMatch.getBet answers null (the
    // odds block @id/nas goes GONE). Disable telemetry: manifest Firebase switches (Analytics and
    // Performance deactivated, Crashlytics off), FirebaseCrashlytics/FirebasePerformance collection
    // setters forced off, Crashlytics recordException/log/sendUnsentReports, CxenseSdk.pushEvents
    // and FirebaseAnalytics.logEvent return early; FCM is untouched. Disable update prompts:
    // MainActivityBase.checkUpdate returns early. Skip ad consent form: GoogleConsentUmp
    // .loadConsentInfo posts SUCCESS and returns before any UMP call, and
    // IncludeSettingsUserDataAdsBindingImpl.executeBindings first sets its root (mboundView0) GONE,
    // hiding the then buttonless "Publicitate" block in Settings / GDPR details. Hide sponsored articles:
    // listing and widget cards with a non-blank ApiArticle.getSponsored are skipped / become
    // spacing. Hide promotions: "widgetCross" cards become spacing and get no heading, and
    // HomeViewModel.getExclusiveVideo returns early. Verified 2026-10-16: DigiSportSmokeTest
    // (all eight patches); CLI (no -f) applies all eight and changes exactly the 23 hooked
    // classes plus the three manifest meta-data (the manifest edit re-encodes resources.arsc; no
    // visible effect); emulator, two cold starts, no crash: the UMP form, the Temu test-ad rows in
    // the home feed, articles and ProgramTV (no gaps left) and the Settings "Publicitate" block
    // are gone, an article video plays, and logcat shows "App measurement deactivated via the
    // manifest" and Performance off. Not seen on the emulator: betting odds (none shown by stock
    // either), a "Reclama" pre-roll (no ad fill), sponsored / cross-promo cards, the Home
    // "Exclusive online" bar and a Play update prompt.
    // Disable live stream ads (2026-10-16, same target): UiLiveDai.getEnable answers false, so
    // live channels are built from the plain stream (UiLiveStream.getMUrl) instead of the IMA DAI
    // ssai:// item, and ExtensionServiceKt.updateAdViewForDai returns at once. The plain stream is
    // only fetched when the channel config carries a livestream URL, so a DAI-only channel would
    // not play (the patch description says to turn it off then). Smoke- and decompile-verified; the
    // emulator run passed (no crash) but live playback could not be checked there: LiveTv is
    // geo-blocked to the DIGI network ("LIVE stream-ul este disponibil doar din reteaua DIGI") for
    // the stock app too. 2026-11-12: no longer experimental on the owner's word that DIGI-network
    // users report it works; not confirmed by us, so there is no live-playback run on record.
    // 2026-11-22: updated to 1.1.16 (versionCode 76, Google Play; signer unchanged, 014322fe...).
    // 1.1.16 is R8-obfuscated: app, player and SDK classes (AdMob, Crashlytics, Performance,
    // Cxense, Play Core, UMP, jsoup, media3, Kotlin) are renamed, merged and partly inlined into
    // multi-case lambdas, so every 1.1.15 anchor above is gone. The behaviour of all eight patches
    // is unchanged; the anchors are now kept names, strings and shapes only:
    // - data-class getters (UiLivePreroll / UiLiveDai enable, the four ad lists, UIResultsMatch
    //   bet, ApiArticle sponsored, ApiArticleLayout type) by class + return type + the kept field;
    // - requestAd / putAd as the app's only two (ViewGroup, UIAd)V methods (instance with the
    //   300/250/320/100/468/60 sizes, static with removeAllViews/addView); VHSectionAd.bind as the
    //   (UIAd)V with View.post. AdMobManager.loadAd no longer exists (inlined into bind), so its
    //   old hook and test assertion are replaced by the bind hook;
    // - getMVideoPreroll is inlined: the field is the one after ", mVideoPreroll=" in
    //   ArticleApiPayloads' toString, and every outside read becomes "";
    // - initImaAds / updateAdViewForDai as static PlayerService methods (ImaAdsLoader's 10000 ms
    //   preload timeout; "media_item_type" + "dai"); addBanner as static (List, UIEpgCacheDay,
    //   String)V with "ad"; adConstraints inlined: hasAttr("data-slot") is forced false;
    //   addAdWidget inlined into a lambda that reads the article ad list step 6 already empties,
    //   so its old step and assertion are replaced by the ad-list ones;
    // - parseListingArticles / addArticleWidget / widgetTitle cases of merged lambdas found by the
    //   app strings "1" + "bg", "widgetCross" and "row.widget.title"; each hook first checks the
    //   lambda's byte case selector (case key read from the switch payload); getSpacing by its
    //   SectionType.SPACING; getExclusiveVideo inlined into HomeFragment: both UIExclusive count
    //   reads read 0;
    // - checkUpdate: MainActivity ()V with Play Core's "requestUpdateInfo(%s)"; loadConsentInfo:
    //   (Z)V reading STATUS.STARTED + "mConsentInformation", posting SUCCESS through its own
    //   LiveData field/post method; the include_settings_user_data_ads binding (from
    //   DataBinderMapperImpl's layout tag) hides its ViewDataBinding root in its constructor
    //   (mboundView0 is gone);
    // - telemetry: Crashlytics by "FirebaseCrashlytics component is not present." (the (Z) switch
    //   with "firebase_crashlytics_collection_enabled", recordException(RuntimeException), the
    //   Boolean.TRUE sendUnsentReports, the core's timed log(String)); Performance's (Z) switch by
    //   "Firebase Performance is permanently disabled"; Cxense: pushEvents and putEventsInDatabase
    //   are inlined, so the store case of a merged Runnable (the only Event[] cast) returns,
    //   guarded on its case selector; every concrete measurement AIDL logEvent
    //   (FirebaseAnalytics.logEvent is inlined).
    // All 28 Fingerprints declared under patches/digisport were run through tools.FingerprintProbe
    // (the real matcher) on the 1.1.16 APK on 2026-11-22: each matches exactly 1 method
    // (OK-unique). Not Fingerprints but scans inside the patches, which fail loudly when their
    // shape is not found: the Crashlytics class members and core log (found from the
    // getInstance fingerprint's class), the pre-roll field readers, the AppMeasurement logEvent
    // overloads, the ViewHolder itemView field, the lambda case selector/keys/captures
    // (LambdaCases.kt) and the consent binding's superclass root view. DigiSportSmokeTest finds
    // each target in the stock APK the same way, pins the case keys by hand and asserts the
    // patched bytecode. The stock 1.1.16 manifest has none of the three Firebase meta-data
    // switches. The Morphe CLI without -f applied all 8 patches on 1.1.16 (31 methods changed,
    // all mapped to patch steps, the smali of every changed method checked by hand, resources and
    // manifest clean; no ART verifier was available). Only the emulator run is missing: "Skip ad
    // consent form" follows the 1.1.15 design (GdprActivity.onResume -> loadConsentInfo(false) ->
    // observe the status; the 1.1.15 patch also posted SUCCESS at once and passed an emulator
    // run), but 1.1.16 has not run on a device.
    val COMPATIBILITY_DIGISPORT = Compatibility(
        name = "Digi Sport",
        packageName = "ro.rcsrds.digisport",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1D56A8, // The icon's blue gradient (mid-tone).
        signatures = setOf("014322fe24ad21500ec22894f597be2f29904fe0762f7a27b887762de80c2853"), // CN=DigiSport, O=RCS&RDS
        targets = listOf(AppTarget(version = "1.1.16", versionCode = 76))
    )

    // Smoke-tested 2026-10-17 against com.football433 2.3.548 (versionCode 868, APKPure XAPK
    // merged, arm64-v8a only; APKMirror has no listing). Signer: the Play app-signing key
    // (CN=Android, O=Google Inc., SHA-256 87a49808...b2d0) with a Play source stamp
    // (2026-09-30), so there is no developer certificate to compare. Launcher label
    // "433 Football". A Flutter app: the UI is Dart (libapp.so); the Java plugins are R8-renamed,
    // so every anchor is a method-channel string, a kept SDK class/method name or a method shape.
    // Disable ads: AdMob / Ad Manager ads come only from the google_mobile_ads plugin (Dart in this
    // build uses loadBannerAd, loadAdManagerBannerAd and loadRewardedInterstitialAd). The
    // AdInstanceManager is found by its onAdFailedToLoad event method ("adId", "eventName",
    // "onAdFailedToLoad", "loadAdError"; (int, FlutterLoadAdError)V) and trackAd ("Ad for
    // following adId already exists: %d"), whose first parameter is FlutterAd. In
    // GoogleMobileAdsPlugin.onMethodCall (the (MethodCall, Result)V with every load* string) each
    // of the 9 load cases calls trackAd(ad, adId) and then the ad's no-arg load; those 9 calls
    // resolve to 8 load methods (the fluid ad inherits the Ad Manager banner's) and cover all 9
    // concrete FlutterAd classes. Each load now calls a new manager helper (morpheFailLoad(I)V)
    // that builds FlutterLoadAdError(3 = NO_FILL, "com.google.android.gms.ads", "Ad blocked",
    // null) and passes it to onAdFailedToLoad, and returns before any ad view or SDK call. The
    // plugin codec writes the null ResponseInfo as null; the platform-view factory returns an
    // empty View for an ad without a view; show and immersive-mode calls null-check the ad.
    // MobileAds.initialize (and with it Liftoff/Vungle adapter init, which loads no ads) and
    // the unused preloader (MobileAds#startPreloading is absent from libapp.so) are untouched.
    // Rewarded interstitials fail to load like every other ad. Football433SmokeTest asserts the
    // helper and every load prologue.
    // Decompile-checked 2026-10-17 (CLI, no -f): the helper, all 8 load prologues (+5
    // instructions each, nothing dropped) and the untouched onMethodCall/initialize match.
    // Emulator 2026-10-17 (stock control, same test key, ARM translation): stock shows the Home
    // carousel ad, the Matches "Sponsored" card and banner, and match-overview/line-ups banners;
    // patched shows none of them and leaves no ad box (a little extra spacing on the match
    // overview), no ad log lines in 60 s idle (so no retry loop), no crash in either build. The
    // wallpaper "Download [AD]" button: stock plays a rewarded ad first; patched downloads at
    // once. That is the app's own reaction to the failed load, not a patched reward path.
    // 2026-10-23: target moved to 2.3.585 (versionCode 905; APKPure XAPK, armeabi-v7a only, same
    // signing certificate). Only R8 renames (plugin classes P8 -> w9, UXCam/Branch handlers); every
    // string and shape anchor is still unique and the smoke test passes unchanged. CLI decompile
    // (no -f): 28 hooked methods change plus the added NO_FILL helper, resources byte-identical.
    // Not run on the emulator (armeabi-v7a only, which the emulator cannot install).
    // 2026-11-07: updated to 2.3.608 (Play arm64 build via gplaydl, versionCode 928, same signer;
    // the fixture is now arm64 instead of the old armeabi-v7a APKPure XAPK), all patches apply unchanged; smoke + CLI without -f.
    // Runtime not run yet; smoke test and CLI run only.
    // 2026-11-25: updated to 2.3.646 (Play arm64 build via gplaydl, versionCode 966, same signer 87a49808...b2d0).
    // Anchor diff against 2.3.608: every string anchor is still OK-unique; only R8 renames (plugin w9 -> zj, UXCam
    // handler T7/g.u -> wg/c.m, Branch n3/x -> q7/z); the Branch fingerprint still matches its two readers. Smoke test
    // passes; CLI without -f changed 14 classes (helper, 8 load prologues, UXCam, Airship, Branch, manifest).
    // 2026-12-13: updated to 2.3.674 (Play arm64 build, versionCode 994, same signer 87a49808...b2d0). R8 now
    // inlines most google_mobile_ads plugin load bodies into its onMethodCall (only 2 of 12 trackAd sites still call
    // a FlutterAd load; the rest call the GMA SDK directly), so the plugin-load design no longer applies. Disable ads
    // now works at the SDK level (shared failGmaSdkLoads): every static load of InterstitialAd,
    // AdManagerInterstitialAd, RewardedAd, RewardedInterstitialAd and AppOpenAd hands its XxxLoadCallback to a new
    // static AdLoadCallback.morpheFailLoad, and BaseAdView.loadAd / AdManagerAdView.loadAd hand the view to a new
    // static BaseAdView.morpheFailLoad (its AdListener, if set); both report LoadAdError(3 = NO_FILL, "No fill",
    // "com.google.android.gms.ads", null, null) to onAdFailedToLoad and the load returns before any request.
    // AdLoader.loadAd/loadAds return silently (no stable listener); libapp.so has no loadNativeAd, its load* channel
    // methods are only loadBannerAd, loadAdManagerBannerAd and loadRewardedInterstitialAd. The plugin's banner
    // listener and rewarded-interstitial callback forward the failure to Dart as before. Smoke test, CLI 2.7.0 without -f and a full
    // stock-vs-patched comparison (31 methods changed, 2 helpers added, all intended) pass; runtime NOT_RUN.
    val COMPATIBILITY_FOOTBALL433 = Compatibility(
        name = "433",
        packageName = "com.football433",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF1FF00, // The adaptive icon's neon yellow background.
        signatures = setOf("87a49808a3bbed73e6af698a594f2ef984d35a36bda298eb400a5b2ed29fb2d0"), // Google Play app signing key
        // 2026-12-17: updated to version 2.3.688 (Play arm64 build, versionCode 1008, same signer). Football433SmokeTest
        // PASS; CLI 2.7.0 without -f; full comparison: 31 changed methods + 2 helpers, as on 2.3.674. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.3.688", versionCode = 1008))
    )

    // Same app, used only by "Disable telemetry", so Morphe Manager flags it as experimental
    // (2026-10-17, 2.3.548 / versionCode 868; smoke- and decompile-checked, effect not visible on
    // the emulator, see below). The manifest gains
    // io.sentry.enabled=false: Dart starts Sentry Android through JNI, the SDK applies the manifest
    // before Dart's options callback (which never calls setEnabled) and Sentry.init stops when
    // disabled; Dart's envelopes go through the native SDK. UXCam: the flutter_uxcam
    // startWithConfiguration handler ((Map, Result)V with "userAppKey" and
    // "enableMultiSessionRecord") answers false at once, and every static void UXCam.start*
    // returns at once. Airship: AirshipConfigOptions$Builder.getAnalyticsEnabled answers false
    // (push and channel registration stay; event-triggered in-app automations stop). Branch: both
    // flutter_branch_sdk readers of the "branchAttributionLevel" argument (init and
    // setConsumerProtectionAttributionLevel) get "NONE" (tracking disabled, deterministic deep
    // links only; share links may come out in long form). Not covered: Segment and the app's own
    // analytics.prod.by433.com collector, both sent by Dart over HTTP with keys from
    // flutter_assets/env/.env.prod (blanking them could make Dart throw). Firebase Analytics is
    // not bundled: the GMA measurement client disables itself, so no Firebase flag is set.
    // Decompile-checked 2026-10-17 (every hook and the one-line manifest change). On the emulator
    // neither stock nor patched logged Sentry, UXCam or Branch lines, so the effect can't be told
    // apart there; Airship push work still runs, as intended. Stays experimental.
    // 2026-10-23: moved to 2.3.585 with the main entry (telemetry anchors unchanged apart from R8 renames).
    // 2026-11-07: updated to 2.3.608 together with the main entry; all patches apply unchanged; smoke + CLI without -f.
    // 2026-11-25: updated to 2.3.646 together with the main entry (see there for the anchor diff).
    // 2026-12-13: updated to 2.3.674 together with the main entry. R8 inlined the flutter_uxcam handler into the
    // plugin's onMethodCall and the OnVerificationListener callbacks into the SDK's dispatch (the interface has no
    // methods left), so the UXCam step now works at the SDK level: UXCam.addVerificationListener does not register
    // the listener and answers it the SDK's own way on verification failure (check-cast to the plugin listener,
    // read its Result, success(Boolean.FALSE)), the dispatch found as the one method that walks the listener list
    // and answers FALSE. Dart's startWithConfiguration future still completes with false. Branch: R8 also inlined
    // both "branchAttributionLevel" readers into the plugin's onMethodCall (key string hoisted) and unboxed the
    // BranchAttributionLevel enum, so each read is now found as the MethodCall.argument(String) result that reaches
    // the unboxed valueOf(String)I ("No enum constant io.branch.referral.Defines.BranchAttributionLevel."); "NONE"
    // still goes into the result right after the read (2 reads). The UXCam static start API, Airship and Sentry
    // steps are unchanged. Smoke test and matcher probe (both Branch fingerprints OK-unique) pass, as do CLI 2.7.0
    // without -f and the full stock-vs-patched comparison; runtime NOT_RUN.
    val COMPATIBILITY_FOOTBALL433_EXPERIMENTAL = Compatibility(
        name = "433",
        packageName = "com.football433",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF1FF00,
        signatures = setOf("87a49808a3bbed73e6af698a594f2ef984d35a36bda298eb400a5b2ed29fb2d0"), // Google Play app signing key
        // 2026-12-17: updated to version 2.3.688 together with the main entry; CLI without -f and the
        // full comparison show only the intended telemetry hooks and io.sentry.enabled=false. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.3.688", versionCode = 1008, isExperimental = true))
    )

    // Written 2026-10-17 against com.mail.mobile.android.mail 9.18.3 (versionCode
    // 405213, APKMirror bundle merged). Signer CN=Raimund Rix, OU=Mobile & Media Services, O=1&1
    // Mail & Media GmbH, SHA-256 07ada088...dfbe, the same as on APKMirror. The app classes are not
    // R8-renamed, but the remote-config models are still found by their toString() output and
    // the methods by name plus shape (concrete only).
    //   - Disable ads: AdvertisingIdentityConfig ("AdvertisingIdentityConfig(isId5Enabled=")
    //     answers false from isAdEnabled, isGoogleInboxAdEnabled, isGoogleBannerEnabled,
    //     isHtmlBannerEnabled, isEndlessIbaEnabled, isMetaNativeIBAsEnabled,
    //     isMetaNativeBannerEnabled, isAdsInCustomFoldersEnabled and isId5Enabled (the patch fails
    //     if one is missing); isUnifiedInboxAdsEnabled is inverted and left alone.
    //     InterstitialAdConfig.isEnabled ("InterstitialAdConfig(isEnabled=") answers false, and
    //     AdTracker.send (the (String)V with the "AdTracker: url is null or invalid" and
    //     "AdTracker failed" logs), which only sends ad pixels, returns at once. The paid ad-free
    //     state (PayMailManager / BillingAdFreeStateProvider), the News userlevel field and the
    //     MobileAds statics are not touched. The server's inbox promo cards go away too.
    //   - Disable telemetry: Tracking2Config.isTracking2Enabled ("Tracking2Config(batchSize=")
    //     and AppMonConfig.isAppMonEnabled ("AppMonConfig(isAppMonEnabled=") answer false;
    //     TrackingPermissions(ZZZZZ) ("TrackingPermissions(isBrainTrackingAllowed=") sets Brain,
    //     Reach (INFOnline) and Trop false at entry, the registers taken from their iput-boolean
    //     stores (p1..p3 here); SentryAPI.start (the instance (1 arg)V calling SentryAndroid.init;
    //     the manifest has io.sentry.auto-init=false) returns at once. FCM push is untouched.
    //   - Disable rating prompts: InAppRatingManager.canRequestInAppReviewFlow()Z (reads the
    //     clock) answers false; it gates the only Play review request, after a mail is sent.
    //   - Hide upsells: Swipe2UpsellFeature.isEnabledByConfig (the ()Z returning
    //     isSwipe2UpsellEnabled) answers false, so swiping ads away no longer opens the upgrade
    //     sheet. IapUpsellingFeature is not touched: it also gates the Settings "Upgrade" row and
    //     the drawer's Premium item.
    // Decompile-checked 2026-10-17 (CLI, no -f: every hook, nothing dropped, ad-free entitlement
    // and IapUpselling untouched, resources byte-identical). Emulator 2026-10-17, logged out
    // (stock control): 2 cold starts each, no crash; the start screen and login load. The inbox
    // ads, promo cards, rating prompt and upsell sheet sit behind a login, so those effects are
    // verified in bytecode only.
    // 2026-10-25: updated to version 9.19.0 (versionCode 405215; APKPure XAPK merged, same signer);
    // every patch anchor is unchanged. MailcomSmokeTest needed one fix: 9.19.0 replaced the
    // IapUpsellingFeature toggle with the per-account suspend check
    // UpsellFeatureImpl.isIapUpsellEnabled(Account, Continuation), so the test's "left untouched"
    // check now looks at that method; it passes on patcher 2.0.0.
    // 2026-11-04: updated to version 9.20.2 (versionCode 405218; Play arm64 split bundle merged,
    // same signer). All four patches apply unchanged: MailcomSmokeTest green and CLI without -f
    // applied them.
    val COMPATIBILITY_MAILCOM = Compatibility(
        name = "mail.com",
        packageName = "com.mail.mobile.android.mail",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x283167, // The adaptive icon's navy background.
        signatures = setOf("07ada0886afd11865d631373b2078ee6d15d8c4769f622b890bcbef778ccdfbe"), // CN=Raimund Rix, O=1&1 Mail & Media GmbH
        // 2026-11-18: updated to version 9.21.2 (versionCode 405222, same signer).
        // Re-anchored: Disable ads (the ad pixel sender is now the suspend CommonTracker.trackCustomUrl, returns Unit),
        // Disable telemetry (R8 inlined SentryApi.start into MailApplication.onCreate, so CrashTrackingConfig's constructor
        // forces isCrashTrackingAllowedByUser false), Disable rating prompts (inlined into MailListModuleAdapterImpl.shouldStartInAppFlow)
        // and Hide upsells (Swipe2UpsellFeature.isEnabledByConfig, found by its "feature.swipe2upsell.enabled" key).
        // Side effect: every CrashTrackingConfig now reads off, so the About screen's crash-report switch
        // always shows off and snaps back if turned on. Smoke test (real matcher) green; CLI without -f, all
        // 5 patches Applied; changed sites checked with apkanalyzer; not run on a device.
        // 2026-12-03: updated to version 9.22.1 (versionCode 405224, Play arm64 merged, same signer). All 9 fingerprints OK-unique on the
        // real matcher; smoke test (fresh) and CLI without -f verified; whole-APK method diff: 17 changed methods (ads 11, rating 1,
        // upsell 1, telemetry 4), all intended; runtime not run. The ad-free entitlement (Play Billing, not investigated whether it is
        // also checked server-side) is left alone on purpose.
        // 2026-12-18: updated to 9.23.4 (versionCode 405229, Play arm64 merged, same signer). R8 now renames many app classes,
        // methods and fields, so four steps were re-anchored without names: Disable rating prompts (the 30 s review gate by its
        // body: iget-wide, 30000 literal, currentTimeMillis, iput-wide), Hide upsells (the swipe-to-upsell toggle by its preference
        // key and ()Z shape), Disable telemetry (TrackingPermissions and CrashTrackingConfig fields taken by declaration
        // position from their toString) and the Disable ads pixel sender (returns the Unit singleton its stock body returns,
        // because kotlin.Unit itself is renamed in 9.23.4). All 9 fingerprints OK-unique on the real matcher; smoke test (fresh) passed; CLI without
        // -f applied all 4 patches; whole-APK method diff: 17 changed methods (ads 11, rating 1, upsell 1, telemetry 4), as in
        // 9.22.1; runtime not run.
        targets = listOf(AppTarget(version = "9.23.4", versionCode = 405229))
    )

    // Updated 2026-10-23 to com.eurosport 8.34.1 (versionCode 113929; replaces 8.33.0 /
    // 113758). Signer: v3.1 key rotation; the developer cert CN=Unknown, OU=Eurosport,
    // O=Eurosport, L=Issy, C=fr (SHA-256 03428013...9a17) signs for SDK 24-32 and the rotated
    // Google key (CN=Android, SHA-256 cabdcdfd...09a1) for SDK 33+; apksigner verifies the
    // lineage. 8.34.1 dropped PlayerModel (and its showAds flag), so Disable ads step 3 now nulls
    // PlayerMediaInfo's adsMetadata instead; every other anchor is unchanged. EurosportSmokeTest
    // passes on 8.34.1 (2026-10-23). Decompile-checked on 8.34.1 (CLI, no -f): exactly the 37
    // hooked methods change, the null store sits right before the only adsMetadata write, and
    // the string values are unchanged. Emulator on 8.34.1 (stock control): no crash; the home
    // GAM banner and native ad card are gone and an on-demand video plays with no FreeWheel or
    // doubleclick requests. Not seen: in-app live playback (live cards open HBO Max on the web)
    // and the partner-promo banner.
    // Written 2026-10-17 against 8.33.0 (APKMirror bundle merged).
    // The app is R8-renamed almost everywhere, so its models are found by their toString()
    // output and the methods by shape; the Storyteller, Teads, Comscore, New Relic, AppsFlyer and
    // Apptentive SDKs keep their class names. EurosportSmokeTest asserts every hook. On 8.33.0 a
    // CLI build (no -f) applied all three patches and changed the 13 hooked classes; a dexdump of
    // the SdkConfig, PlayerModel, Settings, StorytellerEventTrackingOptions and setModules hooks
    // matched, and the string values were unchanged after the manifest edit (aapt2 diff of every
    // string, plurals and array entry, rule 12).
    // Limitation: ads inserted into live and premium streams (AdSparx SSAI) and video
    // entitlement / DRM are server-side and not touched.
    //   - Disable ads: the SdkConfig model ("SdkConfig(sdk=") constructor stores enabled = false
    //     for GOOGLE_AD and TEADS (matched by the Sdk enum's name()), so the ad view factory makes
    //     a 0x0 view; the only static (1 arg) AdPlaceholderModel factory ("AdPlaceholderModel(
    //     content=", in the class with "Unsupported provider: ") answers null; PlayerMediaInfo
    //     ("PlayerMediaInfo(id=") stores null as adsMetadata (its only final field of the
    //     "AdsMetadata(id=" type, cross-checked against what toString prints after
    //     "adsMetadata="), so the player sets up no IMA ads (8.33.0 instead forced PlayerModel's
    //     showAds false); Storyteller Settings (both constructors) store AdSource.NoAds (the enum
    //     with NoAds / IntegratingApp / Storyteller); StorytellerClipsAdConfiguration
    //     getBottomBannerEnabled / getPreRollEnabled answer false; Storyteller.setModules gets an
    //     empty list (the patch fails if a non-ads StorytellerModule exists; the app registers
    //     only StorytellerGamModule); the app's TeadsAdPlacementMedia creator (load()V) returns
    //     at once. MobileAds and MobileAdsInitProvider are not touched.
    //   - Disable telemetry: SdkConfig stores enabled = false for ADOBE, APPSFLYER, CHARTBEAT,
    //     PERMUTIVE, MUX and MEDIAMELON (STORYTELLER keeps the server value; both blocks can be
    //     applied together); com.comscore.Analytics.start(Context) and its static notify*
    //     methods, NewRelic.start(Context), the AppsFlyerLib subclass's start / logEvent /
    //     logSession / logAdRevenue and Apptentive register / engage return at once;
    //     StorytellerEventTrackingOptions(ZZZZZZList) stores false for enableStorytellerTracking,
    //     enableUserActivityTracking, enableAdTracking and enableFullVideoAnalytics (registers
    //     taken from the field stores); the manifest gains firebase_analytics_collection_
    //     deactivated=true, google_analytics_adid_collection_enabled=false and
    //     firebase_crashlytics_collection_enabled=false. Firebase Messaging, Remote Config and
    //     Batch are untouched. AppsFlyer deep links may stop.
    //   - Hide partner promotions (off by default): the only static (1 arg) WatchBannerUi
    //     factory ("WatchBannerUi(label=") answers null, which also hides the HBO Max /
    //     discovery+ links to the event.
    // Decompile-checked on 8.33.0, 2026-10-17 (CLI, no -f; jadx confirms the SdkConfig blocks
    // clear the ad/telemetry vendors and never STORYTELLER; the string table is unchanged).
    // Emulator on 8.33.0, 2026-10-17 (stock control): 2 cold starts, no crash with Comscore/New Relic/Apptentive
    // stubbed; the home-feed "ADVERTISEMENT" card is gone and the feed closes up; a free clip
    // plays without pre-roll (stock showed none at that moment either); no
    // Comscore/NewRelic/Teads/Permutive/Chartbeat/Mux log lines. Not seen on either build:
    // Storyteller stories (the carousel didn't render) and the discovery+/HBO Max watch banner.
    // 2026-11-12: updated to version 8.35.0 (versionCode 114066; same signer). The five
    // fingerprints are each unique on the real matcher. The SdkConfig enum lost MUX (the Mux SDK is
    // gone), so the enum-name guard now tolerates a missing MUX; the block still compares it. New
    // Relic is also gone (its start step now only runs when the class exists), and
    // StorytellerEventTrackingOptions gained a seventh flag after the list (the constructor is now
    // found as ZZZZZZList plus any tail, minus the DefaultConstructorMarker one). The decompile
    // and emulator checks above were run on 8.33.0 only.
    val COMPATIBILITY_EUROSPORT = Compatibility(
        name = "Eurosport",
        packageName = "com.eurosport",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000, // The adaptive icon's black background.
        signatures = setOf("cabdcdfd15a3395a9cbcd9a073784338383f4260adf2f9b1125a512ca3fb09a1"), // Google Play app signing key
        // 2026-12-13: updated to 8.36.0 (114235, Play split merge, same signer). SdkConfig(sdk, enabled, notAllowedCountries)
        // became SdkConfigModel(sdk, enabled) (uak, two-argument constructor), still the only source of the per-SDK
        // Map<Sdk, Boolean>; the kill-switch blocks now use only the two argument registers and end with a nop.
        // EurosportSmokeTest (all three patches), FingerprintProbe, CLI without -f and a full stock-vs-patched comparison
        // (36 methods changed, all intended; manifest adds only the three telemetry meta-data) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "8.36.0", versionCode = 114235))
    )

    // Verified 2026-10-17 against lequipe.fr 10.69.1 (versionCode 1616) in bytecode only (smoke
    // test + decompile check; no emulator run yet).
    // Source: an apkcube .apks (base + split_config.arm64_v8a, so arm64-v8a only) merged with
    // APKEditor. The apkcube splits are signed by the developer (CN=Xavier Debbasch, OU=Airweb,
    // SHA-256 6d9f086b...6e59, plus a Google Play source stamp); the merge breaks that signature.
    // No packer or PairIP.
    // Disable ads: every native ad goes through Google Mobile Ads / Ad Manager. The banner slots
    // call AdManagerAdView.loadAd(AdManagerAdRequest) and the bidding interstitial calls
    // AdManagerInterstitialAd.load from R8-renamed coroutines, so the patch anchors on the GMA
    // library classes only: every concrete void load / loadAd / loadAds on BaseAdView, AdLoader,
    // AdManagerAdView, AdManagerInterstitialAd, InterstitialAd, RewardedAd,
    // RewardedInterstitialAd and AppOpenAd returns at once (the app's two loads and the mediation
    // adapter's BaseAdView / InterstitialAd loads are mandatory), and the patch fails if any GMA
    // load call in the APK resolves to an unpatched method or the app stops calling the two Ad
    // Manager loads. Rule 9: all MobileAds static voids return at once (registerWebView, which
    // fr.lequipe.ads.a calls, is mandatory) and putPublisherFirstPartyIdEnabled answers false.
    // Teads (TeadsAdapter) and Equativ (SASGMAMediation*Adapter) only fill through GMA mediation
    // and Prebid / Amazon bid into the Ad Manager request, so they are covered. The ad listeners
    // get no callback, so a slot that reserves space before loading may stay blank.
    // Known limitations: Taboola Classic widgets (sponsored content, TBLClassicUnit) are not
    // covered, nor are ads inside L'Équipe's web/PWA pages. The paywall (Piano/Purchasely) is
    // server-side and untouched. LequipeSmokeTest asserts every hook.
    // Decompile-checked 2026-10-17 (CLI, no -f): the 9 GMA classes above change, every load and
    // MobileAds static void starts with return-void, putPublisherFirstPartyIdEnabled returns 0,
    // and the app's banner and interstitial call sites still call the patched loads.
    // Emulator 2026-10-17: not runnable here. The 10.69.1 source was arm64-only React Native, and on the x86_64
    // emulator SoLoader never finds its arm64 libs, so stock and patched both crash at start with the
    // same AssertionError (environment, not the patch). The target is EXPERIMENTAL until it is
    // checked on an arm64 device: ads gone, no empty boxes, no crash. Shipped in v1.17.0 as
    // experimental and on by default (owner decision; the arm64 device check is still pending).
    // 2026-10-23: target moved to 10.70.0 (versionCode 1620; APKPure XAPK, armeabi-v7a only, same
    // Airweb signing certificate). The GMA library anchors are unchanged; the app's banner and
    // interstitial callers were only renamed by R8. Smoke test and CLI decompile (no -f; the same
    // 25 GMA methods change) pass; not run on the emulator (an armeabi-v7a APK doesn't install on
    // it). Still experimental (arm64 device check pending).
    // 2026-11-11: updated to 10.71.1 (versionCode 1626; Play arm64-v8a build via gplaydl, same Airweb
    // signer). The GMA library anchors are unchanged; LequipeSmokeTest passes. This is the first
    // arm64-v8a build of the target (earlier targets were armeabi-v7a only). Still experimental.
    val COMPATIBILITY_LEQUIPE = Compatibility(
        name = "L'Équipe",
        packageName = "lequipe.fr",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A1E32,
        signatures = setOf("6d9f086b1df6eb441304d1d114c674185c985bc46fafcb045211db6172bd6e59"), // CN=Xavier Debbasch, O=Airweb
        // 2026-11-22: updated to 10.72.0 (versionCode 1627, same signer); LequipeSmokeTest passes, anchors unchanged. APK from Play; smoke test, CLI 2.1.1 without -f and a 25-method whole-APK diff (GMA ads classes) done; not run on a device.
        // 2026-12-07: updated to 10.73.0 (1631, Play arm64-v8a, same signer). LequipeSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-15: new "Disable telemetry" on 10.73.0 (held APK = target): Firebase Analytics/
        // Crashlytics/Sessions/Performance manifest switches forced in the bytecode (shared helper;
        // the deactivated flag also outlasts the consent listener), Chartbeat never set up
        // (Tracker.setupTracker terminal overload returns) and its app wrapper (user status, page
        // view, left view; found by log lines) returns Unit, every suspend send method of the app's
        // Piano Analytics sender (tag "PianoAnalyticsSender"; page/click/publisher/media events)
        // returns Unit, and Facebook app events are off (AppEventsLoggerImpl.logEvent funnel,
        // getAutoLogAppEventsEnabled false). Consent and the cookie wall are untouched. Smoke test
        // and real matcher run on 10.73.0; CLI 2.7.0 without -f applied it and the full comparison shows
        // 20 changed methods = targets. Runtime NOT_RUN. Taboola is still not covered by Disable ads.
        targets = listOf(AppTarget(version = "10.73.0", versionCode = 1631, isExperimental = true))
    )

    // Written 2026-10-17 against de.transfermarkt.v2 4.3.2 (versionCode 2075, Play bundle merged).
    // Signed with the Play App Signing key, cert SHA-256 69932f3c...4f08 (the merge breaks the
    // signature). The app is a Cordova + Ionic Angular web app in assets/www; the native plugins
    // keep their class names. A shared extension (extensions/transfermarkt) checks each WebView
    // request's host against a suffix blocklist and answers an empty 200 script on a match, because
    // the app's CMP / Adobe / SDG loaders only continue on script.onload. The hook goes at the start
    // of every concrete shouldInterceptRequest(WebView, WebResourceRequest) on Cordova's
    // SystemWebViewClient and its subclasses (4.3.2: the base class and the live client,
    // IonicWebViewEngine$ServerClient); InAppBrowser's client is not touched. Transfermarkt's own
    // hosts, Bitmovin, YouTube, Twitter and the Sourcepoint consent dialog are never blocked.
    //   - Disable ads: the admob-plus webview-ad lambda that calls MobileAds.registerWebView and logs
    //     "Integrated the WebView API for Ads in " returns at once; rule 9: every MobileAds static
    //     void returns at once (initialize and registerWebView mandatory; the web app never calls
    //     admob-plus start, and AdMob.execute is not touched); ad hosts (Ströer SDG, Yieldlove,
    //     Adscale, DoubleClick/GPT/AdSense, Outbrain, oddsserve) are blocked. A raw-resource step
    //     (no resource table re-encode, rule 12) hides <app-adtags>/<app-odd-banner> with a style
    //     before index.html's </head>, makes the main.<hash>.js AdtagService refreshAds /
    //     refreshSingleAds / appendAdtags / loadInterstitial (each the only definition with a
    //     parameter list) return at once, and empties the Outbrain feature's allow list.
    //     setGTM / adobeInit are not stubbed (dataLayer / tmAnalytics must exist).
    //   - Disable telemetry: Google Tag Manager / Analytics, Adobe (adobedtm, omtrdc, demdex), m6r
    //     and INFOnline hosts are blocked; cordova-plugin-idfa's getInfo (AdvertisingIdClient call +
    //     "aaid"/"trackingLimited") answers {aaid:"", trackingLimited:true}. No Firebase Analytics.
    // Consent (Sourcepoint), billing, login and push (OneSignal) are untouched.
    // TransfermarktSmokeTest asserts every hook and asset edit. Decompile check passed. Emulator
    // (morphe-play, arm64 under translation) 2026-10-17, stock re-signed vs both patches: no crash,
    // consent dialog still shown, home / article / match / player pages render with no ad frames or
    // gaps (stock showed banners), back button works. Push: neither run logged a token or a
    // Firebase error, so re-signed push is undetermined (same in stock).
    val COMPATIBILITY_TRANSFERMARKT = Compatibility(
        name = "Transfermarkt",
        packageName = "de.transfermarkt.v2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x001AA3, // The adaptive icon's blue background.
        signatures = setOf("69932f3cc60e277715dd59f601a6ad3455b2850f03cace2131eef8ccb1454f08"), // Google Play app signing key
        // 2026-10-28: updated to 4.3.3 (versionCode 2078, arm64-v8a, same Play signer).
        // Disable ads and Disable telemetry apply unchanged: smoke test green and CLI without -f
        // applied both.
        // 2026-11-27: updated to 4.4.0 (versionCode 2080, same Play signer). R8 now renames Cordova's CallbackContext
        // (org.apache.cordova.d, success(JSONObject) -> f), moved the AdvertisingIdClient call into a wrapper and reshaped the
        // WebView ad-integration guard, so: Disable ads forces that guard false, neutralises MobileAds.setPlugin and finds the
        // SystemWebViewClient / Ionic ServerClient by shape; Disable telemetry anchors IdfaPlugin.getInfo by class + name + one
        // parameter + the "aaid"/"trackingLimited" strings and reads the callback type and success() from the original body.
        // Smoke test passed; CLI without -f applied both patches. Runtime not run. 4.3.3 dropped.
        // 2026-12-07: updated to 4.4.1 (2081, Play arm64-v8a, same signer). TransfermarktSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-15: added Disable rating prompts on the same 4.4.1 (held APK = target), a raw-asset step like Disable
        // ads' (no resource table re-encode): index.html gets app-apprating{display:none!important} before </head>, and
        // main.<hash>.js (found from index.html's script tag; the rating service checked by its "Dialog (App-Bewertung)"
        // category) has checkAppRatingStatus() return at once, so the home feed's rating card stays invisible and the
        // AppRate plugin is never called (nothing left pending). TransfermarktSmokeTest asserts both edits exactly;
        // CLI 2.7.0 without -f applied it, and the stock-vs-patched comparison shows only index.html and main.<hash>.js
        // changed. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.4.1", versionCode = 2081))
    )

    // Written 2026-10-18 against org.mozilla.focus 158.0 (versionCode 402802337 for both the
    // x86_64 and arm64-v8a builds, APKMirror bundles), signer CN=Release Engineering, O=Mozilla
    // Corporation (cert SHA-256 6203a473...4ffc). Focus is built with -dontobfuscate and GeckoView
    // keeps its whole API, so class and method names are stable anchors.
    //   - Add-on support (extensions/firefoxfocus): WebExtensionController.setPromptDelegate wraps
    //     the delegate (stock Focus never answers install prompts, so installs hung); installs the
    //     manager starts are allowed with private browsing, anything else asks. FocusApplication
    //     .onCreate tracks the foreground Activity. WebExtensionBrowserMenuBuilder's constructor
    //     forces showAddonsInMenu and swaps onAddonsManagerTapped for the manager (install
    //     uBlock Origin / Violentmonkey / Tampermonkey / Dark Reader from AMO, settings, enable,
    //     update, remove).
    //     WebExtension$Action.openPopup shows popups in a GeckoView dialog. Installed add-ons are
    //     checked for updates on addons.mozilla.org at most once a day.
    //   - Enable about:config: GeckoRuntime.create(Context, GeckoRuntimeSettings) sets it first.
    //   - Disable telemetry: Glean is already off in Focus; the usage-reporting service and ping
    //     never start or send, the Daily usage ping setting defaults to off, Nimbus.fetchExperiments
    //     returns at once. Crash reports are untouched (Focus asks before each one).
    //   - Disable rating prompts: the inlined review step in MainActivity.onCreate ("Pending" /
    //     "ReviewNeeded" / "Reviewed") always reads "Pending".
    //   - Hide promotional prompts: Onboarding isCfrEnabled / isPromoteSearchWidgetDialogEnabled
    //     delegate reads are false (tips and the search-widget promo after erase).
    // FirefoxFocusSmokeTest and FirefoxFocusAddonsSmokeTest pass; CLI applies all five without -f
    // and the disassembly shows each change. Emulator (morphe-play, API 35, x86_64) 2026-10-18,
    // re-signed stock vs patched: no crash; uBlock Origin 1.75.0 and Violentmonkey 2.49.0
    // install from the manager, uBO blocks on canyoublockit.com and its popup renders, a Greasy
    // Fork userscript installs through Violentmonkey's confirm tab and runs, add-ons and scripts
    // survive Erase and two relaunches, about:config opens, Daily usage ping shows off. uBO's
    // "More" pane is empty, the same as in Firefox itself. Rating/promo patches bytecode-only.
    // 2026-10-25: updated to version 158.0.2 (versionCode 402940253, the Play build: APKPure
    // XAPK merged, armeabi-v7a, same Mozilla signer; Mozilla's archive builds use other per-ABI
    // codes). FirefoxFocusSmokeTest passes; CLI (no -f) applies all 5 patches, 14 methods change
    // plus the extension classes. Emulator not re-run for this bump.
    // 2026-10-26 (#86): the manager also offers Dark Reader (addon@darkreader.org); it has no
    // options_ui, so Open settings falls back to its popup page. FirefoxFocus smoke tests pass.
    // Emulator (morphe-test, arm64 158.0.2 merged from APKMirror, same signer, all 5 patches):
    // Dark Reader 4.9.133 installs from the manager, darkens example.com, its popup and Open
    // settings render, On/Off works, and it survives Erase and a relaunch; no crash.
    // 2026-11-03 (#121): "DNS filter" (opt-in; options dohUrl, default CleanBrowsing Family, and
    // dohMode strict|fallback), shared with Firefox (shared/misc/dns): GeckoRuntimeSettings
    // setTrustedRecursiveResolverMode / Uri / ExcludedDomains overwrite their argument at entry (3
    // TRR only, or 2 TRR first for fallback; the URL; an empty list), and GeckoRuntime.create
    // (Context, GeckoRuntimeSettings) calls the mode and URI setters first (Focus never sets them).
    // Focus has no Secure DNS setting to hide. GeckoView sets these as default prefs and resets
    // their user values on every start, so with Enable about:config a network.trr.* edit lasts
    // until the next restart. Strict means nothing resolves while the resolver is unreachable.
    // FirefoxFocusSmokeTest (default and fallback options) passes on 158.0.2; not runtime-tested.
    // 2026-11-04: updated to version 159.0.1 (versionCode 403061757, Play arm64 via gplaydl, same
    // Mozilla signer). 159 replaced the browser menu with Android Components' Compose menu, so
    // WebExtensionBrowserMenuBuilder (Add-on support step 3 up to 158) is gone. Add-on support now
    // hooks BrowserMenu.menuGroupsFor(BrowserState, Drawable) at its return-object: addMenuItems
    // adds a row before the "settings" row with each enabled add-on's browser action (title,
    // GeckoView icon, the selected tab's override) and "Extensions" (the manager). Taps are Focus
    // MenuItemTapped events with a ToolbarMenu$FocusMenuItem proxy; MenuMiddleware.invoke (only the
    // erased (Object, Object, Object) bridge is left, matched by name + arity) passes the action to
    // onMenuAction first, Focus dismisses the menu and the extension runs the entry. The Compose
    // menu classes are reached by reflection (R8 narrows StandardMenuItem's constructor per release).
    // The other patches apply unchanged. Both FirefoxFocus smoke tests pass; not runtime-tested.
    // 2026-11-05 (#130): "Move address bar to the bottom" (resource patch). fragment_browser.xml
    // pins the BrowserToolbar (id browserToolbar) in a CoordinatorLayout with
    // android:layout_gravity=top; the patch sets that attribute to bottom. Verified:
    // FirefoxFocusSmokeTest asserts the attribute in the decoded layout, the CLI without -f applies
    // it (aapt2 shows 0x50), and the emulator shows the bar above the navigation bar on a loaded
    // page. Height, elevation, id and behaviour are untouched.
    // 2026-11-07 (audit fix): Focus lays the page out for a top toolbar in code, so the bar slid up
    // over the page while scrolling (EngineViewScrollingGesturesBehavior with DependencyGravity.Top;
    // R8 kept no Bottom variant) and the fixed mode left a gap at the top (showAsFixed sets the
    // engine view's topMargin). A code half now makes enableDynamicBehavior call showAsFixed, and
    // showAsFixed and the fullscreen handler (FullScreenIntegration.fullScreenChanged; 162.0 moved
    // it out of the feature lambda) write bottomMargin instead. Hide on scroll is off while the bar
    // is at the bottom.
    // 2026-11-13: updated to version 160.0 (versionCode 403082131, Play arm64, same Mozilla signer).
    // 160 wraps the Compose menu item title: StandardMenuItem now takes MenuItemTitle(Text) instead
    // of the Text, so the Add-on support extension (AddonsMenu) wraps the title when MenuItemTitle
    // exists and still passes the bare Text on 159 and older. The other patches apply unchanged.
    // Both FirefoxFocus smoke tests and the CLI without -f pass; not runtime-tested.
    val COMPATIBILITY_FIREFOX_FOCUS = Compatibility(
        name = "Firefox Focus",
        packageName = "org.mozilla.focus",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7542E5, // The icon's purple.
        signatures = setOf("6203a473be36d64ee37f87fa500edbc79eab930610ab9b9fa4ca7d5c1f1b4ffc"), // CN=Release Engineering, O=Mozilla Corporation
        // 2026-11-18: updated to version 160.0.1 (versionCode 403201659, same signer).
        // 2026-11-27: updated to version 161.0 (arm64 versionCode 403222205, same signer); smoke tests and CLI without -f verified.
        // 2026-12-10: updated to 162.0 (arm64 versionCode 403381903, same signer). 2026-12-11:
        // re-anchored the Nimbus fetch through the AC subclass superclass and the fullscreen margin
        // to FullScreenIntegration.fullScreenChanged. FirefoxFocusSmokeTest 1/0; CLI 2.1.1 without
        // -f applied the six patches it was given (output A473910AE54CE16F7083B8FA3CBF96ECE9468239C49E00DD26B57FE407AE8EF9);
        // independent apply byte-identical (15 changed methods in 10 classes). Runtime NOT_RUN.
        // That run left out Add-on support, which did not match 162.0: R8 now renames the Android
        // Components classes it used (BrowserState is Ljg0;). 2026-12-12 (#241): menuGroupsFor is
        // matched by name and shape, and the patch resolves the renamed classes and members from
        // menuGroupsFor and Kotlin toString labels into FocusSymbols.table(); the extension no longer
        // names them or kotlin.* (Function0/Unit are gone in 162.0). Against the 162.0 Play split set
        // (merged, SHA-256 1D22DEA3...5DD3): FingerprintProbe 10/10 OK-unique, FirefoxFocusAddonsSmokeTest
        // and FirefoxFocusSmokeTest PASS, extension FocusSymbolsTest 4/4, CLI 2.1.1 without -f applied
        // Add-on support (output 9F0F1BAC0CA5ECC164F4D4B3EC7183B6BDE67FD5C61172E020331F064E4FAEDD).
        // Runtime PASS (2026-12-12, owner-approved local emulator, x86_64 image with arm64 translation,
        // stock re-signed control vs patched): the Extensions entry before Settings, the manager dialog,
        // installing Cookie-Editor, its menu entry and its popup all work; no crash, no reflection errors.
        // Not exercised: opening a tab from an add-on (AddonsManager's AddTab default method and
        // AppStore.dispatch lookups). Not observed: the install permission prompt (setPromptDelegate wrap).
        // 2026-12-17: updated to version 162.0.1 (Play arm64 build, versionCode 403481955, same signer). R8 renamed
        // the Android Components classes again (BrowserState is now Lgg0;); Add-on support resolves them unchanged.
        // FirefoxFocusSmokeTest and FirefoxFocusAddonsSmokeTest (names updated) PASS; CLI 2.7.0 without -f applied
        // all seven; full comparison: 20 changed methods in 15 classes plus the extension classes. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "162.0.1", versionCode = 403481955))
    )

    // Written 2026-10-18 against org.mozilla.firefox 158.0 (versionCode 2016189054 for x86_64 and
    // 2016189050 for arm64-v8a, APKMirror standalone APKs), signer CN=Release Engineering,
    // O=Mozilla Corporation (cert SHA-256 a78b62a5...9b04). Fenix is built with -dontobfuscate and
    // GeckoView keeps its API, but R8 inlines single-caller getters and narrows signatures, so
    // anchors are class + name + parameters, never a fixed return type.
    //   - Disable telemetry: every Glean PingUploader that builds HttpStatus answers HttpStatus(200)
    //     at once (pings are dropped as sent); Settings telemetry / daily usage ping / marketing /
    //     experimentation getters are false; Adjust initSdk/enable/trackEvent/trackThirdPartySharing
    //     /gdprForgetMe return; SentryService.initIfNeeded returns and every CrashReporterService
    //     report overload (Sentry, Socorro) sends nothing; Nimbus.fetchExperiments returns.
    //   - Hide sponsored content: contile / Pocket sponsored stories / sponsored suggestions getters
    //     and isPocketSponsoredStoriesFeatureEnabled are false; MacTopSitesProvider.getTopSites
    //     answers EmptyList. Non-sponsored suggestions stay.
    //   - Enable about:config: GeckoRuntimeSettings$Builder.aboutConfigEnabled(Z) gets true.
    //   - Unlock secret settings: getShowSecretDebugMenuThisSession is true and FeatureFlags
    //     customExtensionCollectionFeature is stored true after its <clinit> store.
    //   - Hide promotional prompts: NimbusMessagingStorage.getNextMessage(String, List) is null,
    //     microsurveys off, MessageNotificationWorker succeeds at once, HomeActivity.onCreate's
    //     isDefaultBrowser result is true, the onboarding filter lambda drops the default-browser
    //     card (proved at patch time through OnboardingCardType and the WhenMappings switch) and
    //     the sync sign-in page, ContinuousOnboardingFeature.start returns, ShowReviewPromptBinding
    //     .onState returns Unit. Sign-in in the menu and settings is untouched.
    //   - Keep background tabs loaded (default off, experimental): ServiceAllocator$InstanceInfo
    //     .setPriorityLevel (162.0: ServiceAllocator$e.d) raises IDLE to BACKGROUND for content
    //     processes; tab reload cover on.
    // FirefoxSmokeTest passes; CLI applies all six without -f on both ABIs; the decompile check
    // found exactly the 18 intended classes changed. Emulator (morphe-play, API 35, x86_64)
    // 2026-10-18, re-signed stock vs patched: no crash; no default-browser card or system prompt
    // (stock showed both), no sponsored shortcuts (stock: adidas, Trip.com), about:config opens,
    // Secret Settings / Install extension from file / custom collection shown, Data collection
    // toggles off, no Nimbus fetch in logcat, uBlock Origin installs from AMO and blocks. With
    // the tabs patch, background tab processes sat at adj 0-100 in the foreground (stock not
    // measured). Sponsored stories and sponsored suggestions did not appear on stock in that run,
    // so those two steps are bytecode-only. Re-signing may break Send Tab and web push.
    // 2026-10-25: updated to version 158.0.2 (archive.mozilla.org, arm64-v8a 2016191570; x86_64
    // 2016191574 read from Mozilla's x86_64 build; same Mozilla signer). FirefoxSmokeTest passes;
    // CLI (no -f) applies all 6 patches and only the intended 37 methods change (+1 helper).
    // Emulator not re-run for this bump.
    // 2026-11-03: updated to 159.0 (Play arm64 build via gplaydl, versionCode 2016191887; x86_64
    // 2016191886 read from Mozilla's archive x86_64 build, same signer; Mozilla's archive arm64
    // build is 2016191882), all 6 patches apply unchanged; smoke + CLI without -f.
    // 2026-11-03 emulator: stock and patched cold starts OK, no crash.
    // 2026-11-03 (#121): "DNS filter" (opt-in; options dohUrl, default CleanBrowsing Family, and
    // dohMode strict|fallback). The GeckoView half is shared with Focus (see there: the TRR mode /
    // URI / excluded-domains setters are pinned and GeckoRuntime.create applies them). Fenix only:
    // Settings.getDohSettingsMode() returns Engine$DohSettingsMode MAX (INCREASED for fallback),
    // and SettingsFragment.onResume passes false to the DNS over HTTPS preference's setVisible
    // (the value read from showDohEntryPoint$delegate), so the entry is hidden, not removed.
    // DoH exceptions the user adds are dropped. With Enable about:config a network.trr.* edit
    // lasts until the next restart. Strict means nothing resolves while the resolver is
    // unreachable. FirefoxSmokeTest (default and fallback options) passes on 159.0; not
    // runtime-tested.
    // 2026-11-07: updated to 159.0.1 (Play arm64 build via gplaydl, versionCode 2016193999; x86_64
    // 2016193998 read from Mozilla's archive x86_64 build, same Mozilla signer), all patches apply unchanged; smoke + CLI without -f.
    // Real-device check (Android 15, arm64), patched build: cold start to the welcome screen, no
    // crash log.
    // 2026-11-13: updated to 160.0 (Play arm64 build, versionCode 2016194415; x86_64 2016194414
    // read from Mozilla's archive x86_64 build, same Mozilla signer). 160 dropped the notification,
    // widget and toolbar onboarding cards, so the card filter lambda now captures only the default
    // browser flag: Hide promotional prompts finds it as the Function1 whose <init> takes only
    // booleans, and the patch-time proof accepts the single if-ne case branch. Smoke + CLI without
    // -f; not runtime-tested.
    val COMPATIBILITY_FIREFOX = Compatibility(
        name = "Firefox",
        packageName = "org.mozilla.firefox",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF7139, // The icon's orange.
        signatures = setOf("a78b62a5165b4494b2fead9e76a280d22d937fee6251aece599446b2ea319b04"), // O=Mozilla Corporation
        targets = listOf(
            // 2026-11-25: updated to version 161.0 (Play arm64 build, versionCode 2016197111, Mozilla
            // Release Engineering signer a78b62a5...9b04). Only the arm64 code was seen; the x86_64 code
            // was not checked, so it is not declared.
            // 2026-12-03: updated to version 161.0.1 (Play arm64 build, versionCode 2016199487, same signer). All seven patches
            // apply (the Fenix code is not obfuscated: the patches find targets by name or shape; only the DNS filter uses Fingerprint
            // objects, the four shared GeckoView API fingerprints in shared/misc/dns); smoke test and CLI without -f verified; whole-APK
            // method diff: 43 changed methods + 1 added helper, all intended; runtime not run.
            // 2026-12-10: updated to version 162.0 (Play arm64 build, versionCode 2016200159, same signer).
            // 2026-12-11: re-anchored ServiceAllocator$e/b/d, the Nimbus fetch (AC superclass), the
            // renamed Kotlin Continuation/Flow/Unit shapes for MessageNotificationWorker and
            // ShowReviewPromptBinding, the DoH entry hiding (Settings.getShowDohEntryPoint call in
            // SettingsFragment.onResume) and the default-browser prompt guard (uc2$a.b(Context) in
            // HomeActivity.onCreate). FirefoxSmokeTest 1/0; CLI without -f applied all seven (output
            // AB78D3F559D1161D9160EBEEAB4F7BAC9E22095B4FFFCF5B36BCC84EF31369F9); independent apply
            // byte-identical (33 changed methods in 17 classes + 1 helper; the two 2026-12-11 fixes are
            // the only differences from the earlier output). Runtime NOT_RUN.
            // 2026-12-17: updated to version 162.0.1 (Play arm64 build, versionCode 2016202079, same signer). FirefoxSmokeTest PASS;
            // CLI 2.7.0 without -f applied all seven; full comparison: 33 changed methods in 17 classes + 1 helper,
            // the same set as 162.0 (only R8 rename: the default-browser guard is now yc2$a.b). Runtime NOT_RUN.
            AppTarget(
                version = "162.0.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2016202079),
            )
        )
    )

    // Written 2026-10-17 against com.bleacherreport.android.teamstream 11.12.0.33 (versionCode
    // 54053, APKMirror bundle), developer signer CN=Sam Parnell, OU=Bleacher Report (cert SHA-256
    // 60baa405...a4f0). The app (com.bleacherreport.phoenix) and its Kotlin runtime are R8-renamed
    // but keep .source names and toString strings; Unit and Result.failure are copied from the
    // patched methods' own code, never hard-coded. Launch tasks are found by the task id string in
    // their config's <clinit>, the LaunchTask base by its "...launchtaskmanager.LaunchTask" cast
    // message and ExecutionResult.Success by "Success(taskId=".
    //   - Disable ads: AdConfigInteractorImpl ("getFeaturesAdConfig() " + "Returning hardcoded ad
    //     config") answers Result.failure(AdConfigException) at entry; AdContentInserterImpl
    //     (AdContentInserterImpl.kt, "content"/"ads"/"channelAdUnit") gets an empty ad list and no
    //     alerted ad; AdsManagerImpl loadAd ("Ad Unit is missing in ") returns at once, loadSplashAd
    //     ("loadSplashAd() ad=") answers its "Ad Unit is missing" failure and the Amazon DTB start
    //     ("Amazon Services SDK could not be started") returns Unit; AdSetupLaunchTask and
    //     SplashAdLaunchTask answer Success(taskId). Rule 9: every MobileAds static void returns at
    //     once (initialize and registerWebView mandatory), putPublisherFirstPartyIdEnabled is false.
    //     Video ads are server-stitched (SSAI) into the streams and are not patched.
    //   - Disable telemetry: MParticleLaunchTask (mParticle and its Apptentive kit),
    //     DatadogLaunchTask and ComScoreLaunchTask answer Success; every comScore Analytics static
    //     void returns at once; Crashlytics DataCollectionArbiter ("firebase_crashlytics_collection_
    //     enabled manifest flag") answers false; the 3 Branch reads of "bnc_tracking_state" are
    //     forced to true (tracking disabled; the SDK still starts); Beam PersistentEventQueue.add
    //     ("EnrichedEventQueue.add(): exception") and EventQueueMonitor ("onTaskExecution skipped,
    //     mode is ") return Unit; CanonicalEventInteractorImpl ("br-braze-event-forwarding", 2 args)
    //     returns Unit, so no Braze custom events. Braze init/push, OneTrust consent, IsdkLaunchTask
    //     and Prism/PSM are not touched.
    //   - Hide betting content: the ChannelItemsMapper.kt Stats mapper answers null for the
    //     StatsItemType betting/odds/line/prop types (Stats found by "Stats(type="); the
    //     OddsStateMapper.kt and TrendingBetsStateMapper.kt module mappers answer null; the Scores
    //     model ("Scores(calendarNavigation=") stores no bettingLink / bettingDisclaimer.
    // BleacherReportSmokeTest asserts every hook. Decompile check passed. Emulator (morphe-play)
    // 2026-10-17, stock re-signed vs all three patches: no crash, consent still shown, home / Scores
    // / gamecast / alerts / article / NFL channel render; stock showed native ads and empty ad gaps,
    // patched none; no Datadog / comScore / Branch / DoubleClick traffic; Braze push token
    // registered on the patched build. Betting removal not seen on screen: no game tested showed
    // odds in stock either. ANRs on both builds came from the emulator's software video decode.
    // Updated 2026-11-13 to 11.14.0.35 (versionCode 54488, APKMirror bundle merged; signer
    // unchanged, cert 60baa405...a4f0). Work started 2026-11-13. Re-anchored for this build:
    //   - Disable ads steps 1 and 3: R8 inlined Result.failure(Throwable) into a new kotlin
    //     Result.Failure(Throwable) (Lkotlin/t$a;), so the failure Result is copied from whichever
    //     shape the method uses (static call or inlined constructor).
    //   - Disable ads step 2: the feed ad inserter lost its "content"/"ads"/"channelAdUnit"
    //     null-check strings (now getClass() calls); found by AdContentInserterImpl.kt plus shape.
    //   - Launch tasks: the LaunchTask base lost its "...launchtaskmanager.LaunchTask" cast message;
    //     found as the abstract LaunchTask.kt class whose equals reads its own config field.
    //   - Hide betting content step 1: the Stats item mapper moved from a static ChannelItemsMapper.kt
    //     method a(Stats, model) to an instance GamecastItemMapperImpl.kt method a(model, Stats); the
    //     Stats register (p2, above v15) is now computed from the parameter index.
    // Verified: BleacherReportSmokeTest passes (1 run, 0 skipped) for all three patches; morphe-cli
    // 1.19.0 without -f applied Disable ads, Disable telemetry and Hide betting content; every step
    // was disassembled in the patched APK with apkanalyzer (ad config failure, feed inserter, loadAd /
    // loadSplashAd / Amazon init, AdSetup and SplashAd launch tasks, MobileAds statics, MParticle,
    // Datadog and comScore launch tasks, comScore statics, Crashlytics, 3 Branch reads, Beam queue
    // add and monitor, Braze forwarding, Stats mapper, Odds and TrendingBets mappers, Scores
    // betting fields). Runtime not run.
    val COMPATIBILITY_BLEACHER_REPORT = Compatibility(
        name = "Bleacher Report",
        packageName = "com.bleacherreport.android.teamstream",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1A1A1A, // The adaptive icon's background colour.
        signatures = setOf("60baa40540f4950406f327d85761d6e4c533a169d7129e20dfac56fb3124a4f0"), // CN=Sam Parnell, O=Bleacher Report
        // 2026-12-17: updated to version 11.16.0.40 (versionCode 55089, same signer). AdContentInserterImpl.insert gained a seventh String
        // parameter; the fingerprint now accepts the six known parameters plus an optional trailing String (p2 and p5 keep their meaning).
        // BleacherReportSmokeTest PASS, FingerprintProbe 16 fingerprints OK (Branch tracking-state reader 3 matches by design), CLI 2.7.0 without -f
        // applied all three patches; full comparison: 52 methods changed, all intended (20 ads, 28 telemetry, 4 betting), manifest unchanged,
        // only the baseline profiles differ. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "11.16.0.40", versionCode = 55089))
    )

    // Verified 2026-10-27 against com.getupnote.android 9.22.8 (versionCode 360, APKPure XAPK merged
    // with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 2b546d93...d196 - the
    // Play app-signing key). Small Kotlin app, R8-renamed, Play Billing and Play Integrity present, no
    // ads. Premium is the account's subscription record (valid / cancelled / expiresDateMs from the
    // UpNote API): a no-arg Boolean getter in the record class (9.22.8: mo3.h(), one Long and two
    // Boolean fields) answers "premium", and the settings singleton copies it once at startup.
    // Enable Premium makes that getter return Boolean.TRUE. Local only: cloud sync still needs a real
    // account and is left to the server. UpNoteSmokeTest asserts the hook.
    val COMPATIBILITY_UPNOTE = Compatibility(
        name = "UpNote",
        packageName = "com.getupnote.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2F6FED,
        signatures = setOf("2b546d93493095f7314f6b26d17fb238a8c94d95594a52d76db78e81f73ed196"),
        // 2026-12-15: Disable telemetry added on 9.22.8 (Crashlytics arbiter getter false and Firebase Sessions override false via
        // forceFirebaseManifestSwitches; no Analytics). App.onCreate force-enables Crashlytics at every start, the forced getter
        // still wins; App has no synchronized ()Z, so the holder search stays unique. UpNoteSmokeTest,
        // FingerprintProbe (1 OK-unique), CLI without -f and the full comparison (2 methods changed, manifest and resources
        // unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "9.22.8", versionCode = 360))
    )

    // Verified 2026-10-27 against io.unorderly.structured 3.9.6 (versionCode 30533, APKPure XAPK
    // merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 9e808bcb...36bc
    // - the Play app-signing key). Kotlin/Compose app, R8-renamed, RevenueCat for "pro" and
    // "recurring_tasks"; PairIP is the licence-check wrapper only (LicenseClient, no VM shield), so a
    // re-signed stock build stops at LicenseActivity. Disable license check returns from
    // LicenseClient.checkLicense(Context). Enable Premium: the app's only CustomerInfo consumer is a
    // static (CustomerInfo) mapper that reads entitlements.active.keySet() and tests "pro" and
    // "recurring_tasks"; the patch loads 1 into the "pro" answer right after Set.contains.
    // StructuredSmokeTest asserts both hooks. The CLI (no -f) applies both; resources.arsc and
    // AndroidManifest.xml stay byte-identical.
    val COMPATIBILITY_STRUCTURED = Compatibility(
        name = "Structured",
        packageName = "io.unorderly.structured",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4D6BFE,
        signatures = setOf("9e808bcb0eed0fb8620403fbf174186a5fe3a7ade002d547a79ce3beea7e36bc"),
        // 2026-11-03: updated to 3.9.6 build 30537 (versionCode 30533 -> 30537, Play arm64 build
        // via gplaydl, same Play signer), both patches apply unchanged; smoke + CLI without -f.
        // 2026-11-03 emulator: patched cold starts reach MainActivity (stock stops at the PairIP licence screen), no crash.
        // 2026-12-03: updated to version 4.1.0 (versionCode 41040, Play arm64 merged, same signer). The entitlement method is unchanged
        // (R8 rename and state-class rename only; OK-unique on the real matcher), the inline "pro" finder and LicenseClient.checkLicense
        // are unchanged. Firebase Analytics is new in 4.1.0. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.
        // 2026-12-03: Disable telemetry added (4.1.0). Firebase Analytics via forceFirebaseManifestSwitches (no Crashlytics/Sessions/
        // Performance in the build); PostHog ("posthog-java" 6.6.2, host us.i.posthog.com): the two void(ArrayList) uploads (/batch
        // events and /s/ replay snapshots) in the class holding the "/batch" string return early, the flags and remote-config
        // reads are kept; Sentry: SentryAndroid.init (found by "Fatal error during SentryAndroid.init(...)") returns early, the one
        // entry for both SentryInitProvider and Application.onCreate, no manifest edit. RevenueCat and FCM untouched.
        // 2026-12-07: updated to 4.1.0 (41041, Play arm64-v8a, same signer). StructuredSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-13: updated to 4.1.1 (41042). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.
        // 2026-12-18: updated to 4.1.2 (41044, Play arm64 merged, same signer). StructuredSmokeTest, CLI without -f (all three
        // patches applied) and the stock-vs-patched comparison (only the 8 intended methods changed) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.1.2", versionCode = 41044))
    )

    // Current verified target: see `targets` below (2.4.5). History: first verified 2026-10-27 against com.twodoor.bookly 2.4.2 (versionCode 505, APKPure XAPK merged with
    // APKEditor; signer CN=Iancu Tudor, OU=TwoDoor, O=TwoDoor, cert SHA-256 abe821f2...2255). Kotlin
    // app with readable app packages, RevenueCat for the lifetime entitlement (active product id
    // "chest_of_diamonds_3000") and Superwall for the paywall UI. The billing client's RevenueCat
    // listener sets SubscriptionManager's StateFlow to Active when that product is active and Free
    // otherwise; every Pro gate reads that flow. Enable Premium returns true from the entitlement
    // check and seeds the manager with Active, so both the pre-callback frames and the listener are
    // Pro. Disable ads and Disable telemetry were added 2026-12-15 (see the dated line below).
    val COMPATIBILITY_BOOKLY = Compatibility(
        name = "Bookly",
        packageName = "com.twodoor.bookly",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D5B,
        signatures = setOf("abe821f2d1f04d226fe1e994f68e13929c2b75745a8c0ed08fffa7bd1a362255"),
        // 2026-11-16: updated to version 2.4.3 (versionCode 507, same signer); smoke test + CLI verified.
        // 2026-11-18: updated to version 2.4.4 (versionCode 508). Source changed from APKPure (v7a-only
        // build) to Google Play (arm64); same signer.
        // 2026-11-20: updated to version 2.4.5 (versionCode 509, same signer). R8 removed the constructor of SubscriptionState$Active, so Enable Premium now seeds it with Object.<init> like SubscriptionManager.b (do not restore Active.<init>). Smoke test + CLI without -f + whole-APK method diff verified; runtime: cold start matched stock on the emulator but both stalled at the splash screen, so the entitlement effect was not observed.
        // 2026-12-15: added Disable ads and Disable telemetry on 2.4.5 (509, same signer). Ads: the app's own interstitial and rewarded helpers call GMA directly (AppLovin/Meta are only GMA mediation adapters), so every GMA load entry point returns at once (shared GMA_LOAD_HOOKS, SDK names); MobileAds.initialize and the UMP consent flow are left alone. Telemetry: Firebase Analytics/Crashlytics/Sessions switches forced in the bytecode (Crashlytics getter by kept class DataCollectionArbiter + synchronized ()Z shape, the log line is stripped; no Performance SDK) and Superwall's EventsQueue.addIfAllowed answers false (no event upload; triggers unaffected). BooklySmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full comparison (17 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.4.5", versionCode = 509))
    )

    // Verified 2026-10-27 against com.qqlabs.minimalistlauncher 1.22.8 (versionCode 236, APKPure XAPK
    // merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 30ab0a6a...6a47a
    // - the Play app-signing key). Kotlin/Compose launcher, R8-renamed; Play Billing for the one-time
    // "full version", Braze/Branch for the referrer upload, no ad view in the dex (only
    // AdvertisingIdClient refs). The purchase flag lives in the default SharedPreferences under "full
    // version": a no-arg boolean getter (9.22.8: f83.u()) seeds the purchase StateFlow, and a setter
    // (qz.l(boolean, purchase), log line "setting full version to ") writes the pref and the flow on
    // every billing refresh. Enable Premium returns true from the getter and loads 1 into the setter's
    // boolean parameter, so both the startup seed and later refreshes report the purchase.
    val COMPATIBILITY_MINIMALIST = Compatibility(
        name = "Minimalist Launcher",
        packageName = "com.qqlabs.minimalistlauncher",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1B1B1B,
        signatures = setOf("30ab0a6a032881270eed4c161fc304d3d5c22f5822dcf4505708f97e6fb6a47a"),
        // 2026-11-22: updated to 1.22.10v238 (versionCode 238, same signer); MinimalistSmokeTest passes, anchors unchanged. APK from APKPure (Play only has 1.22.8v236); smoke test, CLI 2.1.1 without -f and a 2-method whole-APK diff done; not run on a device.
        // 2026-11-27: updated to 2.0.1v242 (versionCode 242, same signer); FullVersion getter/setter anchors unchanged (bump only); smoke test + CLI without -f verified.
        // 2026-12-15: Disable telemetry added on 2.0.1v242: Firebase Analytics, Crashlytics and Sessions (forceFirebaseManifestSwitches);
        // Mixpanel hasOptedOutTracking() true (the only ()Z caller of the opt-out reader found by "Cannot read opt out flag from
        // sharedPreferences." + "opt_out_"); Branch tracking-state field reads forced true (field from the Branch constructor's
        // "bnc_tracking_state" load, 6 reads in this build). Branch only carries purchase/trial attribution events. MinimalistSmokeTest,
        // FingerprintProbe (4 OK-unique), CLI without -f and the full comparison (11 methods changed, manifest and resources
        // unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.0.1v242", versionCode = 242))
    )

    // Updated 2026-11-13 to 10.0 (versionCode 83; the old 575 was a typo, 8.2 was really 75). Signer
    // unchanged. The developer ships armeabi-v7a only (8.2 too), so the owner's arm64-v8a rule cannot
    // apply to this app. Re-anchored for 10.0: the GMA public method names are unicode-obfuscated
    // (class names intact), so MobileAds is neutralised without a required name (every concrete static
    // void, rule 9; initialize(Context, OnInitializationCompleteListener) is also required by shape) and
    // the GMA loads are found by shape (concrete void taking AdRequest / AdManagerAdRequest on
    // BaseAdView, AppOpenAd and RewardedAd required, others optional). The rewarded flow may show a
    // waiting UI because the init callback never fires (same as 8.2; not runtime-tested).
    // Earlier verification 2026-10-27 against 8.2 (APKPure single APK; signer O=DEV47APPS, C=CA, cert
    // SHA-256 c7190a0f...27f3). App classes are R8-mangled with random unicode names, so the anchors
    // are the ad SDK library APIs. DroidCam calls Google Mobile Ads directly (initialize after UMP
    // consent, BaseAdView.loadAd, AppOpenAd, RewardedAd); AppLovin, InMobi and Vungle
    // (com.vungle.ads.VungleAds and the GMA Vungle adapter are present in 10.0) are GMA mediation
    // adapters, and the only MAX caller is GMA's AppLovinWaterfallAppOpenAd. The Meta/Unity/Pangle/
    // IronSource entry classes are not in the APK. Disable ads neuters AppLovinSdk.initialize and
    // InMobiSdk.init, returns from every MAX load/show, and keeps MaxAdView GONE.
    val COMPATIBILITY_DROIDCAM = Compatibility(
        name = "DroidCam",
        packageName = "com.dev47apps.obsdroidcam",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F8B4C,
        signatures = setOf("c7190a0fe7b87e46212ae3ddf26dd31435c5aa9558bfeb442f2f64386fff27f3"),
        targets = listOf(AppTarget(version = "10.0", versionCode = 83))
    )

    // Verified 2026-10-27 against app.pinya.mango 1.64 (versionCode 64, APKPure XAPK merged with
    // APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 7959db39...e98d - the Play
    // app-signing key). Mango Launcher; R8-renamed, Play Billing for the subscription
    // "mango_pro_yearly" plus the lifetime in-app "mango_pro_lifetime", no ads. The billing client
    // keeps a Play-Billing-backed state (REAL/FREE/EXPIRED/YEARLY/YEARLY_CANCELED/LIFETIME, cached in
    // "billing_cached_is_pro") and seeds a StateFlow with "YEARLY, YEARLY_CANCELED or LIFETIME" in its
    // constructor; every Pro gate reads that flow. Enable Premium loads 1 into that seed. PairIP is
    // the licence-check wrapper only, so Disable license check returns from checkLicense(Context).
    // 2026-11-09 (issue #145, reported with the 2.2.0 build): Enable Premium unlocked Pro only until
    // Play Billing answered. The purchase query writes Boolean.valueOf(hasPurchase) into the same
    // Pro flow, which is false for a user who never bought Pro, so Pro locked again seconds after
    // start. The patch now also forces that write to Boolean.TRUE (the other writers - the purchase
    // listener and the cached-Pro loader - only ever store true). Smoke test and a CLI run without -f
    // checked the forced write in the patched query method; not run on a device.
    val COMPATIBILITY_MANGO = Compatibility(
        name = "Mango Launcher",
        packageName = "app.pinya.mango",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A524,
        signatures = setOf("7959db394ab099fd6827d09ecc2ae865b1e5952f0bdf4e273aa37004a668e98d"),
        // 2026-11-11: updated to 1.67 (versionCode 67): all fingerprints unique on the real matcher; smoke test passed.
        // 2026-11-13: updated to 1.68 (versionCode 68, same signer). Re-anchored Enable Premium
        // step 1: 1.68 inserts an unrelated iput-boolean between the Set.contains result and the Pro
        // StateFlow store in the billing client constructor, so the flow field is now found from the
        // Boolean.valueOf(Z) call that consumes the contains result (not a fixed distance). Smoke
        // test green, CLI without -f applied both patches (2 changed classes), disassembly shows
        // the const/4 1 after the contains result, 5 Boolean.TRUE flow writes and checkLicense
        // starting with return-void. Runtime not run on 1.68.
        // 2026-11-22: updated to 1.70 (versionCode 70, same signer). Re-anchored Enable Premium step 2: the
        // purchase-query writer now computes Boolean.valueOf before it reads the Pro flow field (1.68 read
        // the field first), so the writer search looks on both sides of the field read and requires the
        // valueOf result to still be in the register handed to the flow's (Object, Object)Z setter.
        // The site must follow the read, its setter receiver must be the register the read loaded, and neither register may be rewritten before the setter.
        // MangoSmokeTest passes. APK from Play via gplay (1.64 was APKPure); smoke test, CLI 2.1.1 without -f and a 3-method whole-APK diff done; not run on a device.
        // 2026-11-25: updated to 1.71 (versionCode 71, same signer, Play via gplay arm64). No patch code changed (the Enable Premium constructor and writer shapes were not diffed between versions; the smoke test covers them): the billing client is still found by "billing_cached_is_pro" + "billing_had_pro" (unique in 1.70 and 1.71), LicenseClient.checkLicense unchanged. MangoSmokeTest passes, CLI 2.1.1 without -f applied both patches (2 changed classes); disassembly of the patched APK shows const/4 1 after the Set.contains result, a Boolean.TRUE store after the Boolean.valueOf write into the Pro flow, and checkLicense starting with return-void. Not run on a device.
        // 2026-11-28: updated to 1.72 (72), Play, same signer; string anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN. R8 renamed the billing class; the patch finds it by the "billing_cached_is_pro" + "billing_had_pro" strings, so no code change.
        // 2026-12-03: updated to version 1.74 (versionCode 74, Play arm64 merged, same signer). R8 renamed the billing class
        // (ve0 -> dj0); the string anchors are unchanged and the billing-client fingerprint is OK-unique on the real matcher; the
        // shape-found premium steps and LicenseClient.checkLicense are unchanged. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.
        // 2026-12-03: added Disable telemetry (forceFirebaseManifestSwitches: Analytics deactivated flag TRUE + ad id FALSE, Crashlytics
        // arbiter getter false, Sessions local override FALSE; Performance is not bundled and the helper fails if it appears). Anchors are the
        // Firebase library keys ("firebase_analytics_collection_deactivated" etc. and the "Crashlytics automatic data collection " log).
        // No AppsFlyer/Adjust/Sentry; Remote Config, Installations and Play Billing are untouched, so the Pro flow does not depend on it.
        // MangoSmokeTest asserts the forced reads register-matched (fresh run passed); CLI without -f + whole-APK method diff verified; runtime not run.
        // 2026-12-13: updated to 1.75 (75). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.75", versionCode = 75))
    )

    // Verified 2026-10-27 against ie.rte.news 10.0.2 (versionCode 440, APKPure XAPK merged with
    // APKEditor, armeabi-v7a only; signer CN=Karina Carroll, OU=RTÉ Publishing, O=RTÉ, cert SHA-256
    // fe9b87e6...2117). Compose/Kotlin app, app modules R8-renamed, no PairIP and no billing. The ad
    // is an app widget, not an SDK slot: the article renderer builds an RteAdContainer (advertising
    // info + AdView), calls AdView.loadAd(request), and a Compose block draws the "ADVERTISEMENT"
    // heading and hosts the view ("adContainer" is its parameter name; "Ad request targeting: " is
    // the loader's log line). Disable ads returns from that block, so neither heading nor empty
    // placeholder is laid out, and removes the loadAd call so no request is made; the AdView and its
    // request object are still built, and the OneTrust consent stack is untouched.
    // RteNewsSmokeTest asserts both hooks. The CLI (no -f) applies the patch and changes the two
    // methods; resources.arsc and AndroidManifest.xml stay byte-identical. The APK is armeabi-v7a
    // only, which the x86_64 emulator refuses (INSTALL_FAILED_NO_MATCHING_ABIS), so the runtime check
    // used a copy with lib/ stripped and re-signed for both builds: stock shows the "ADVERTISEMENT"
    // heading and an empty black AdView placeholder in an article; the patched build shows the same
    // article with no heading and no placeholder, and no crash. That stripped copy is a test vehicle
    // only - the shipped APK keeps its libs.
    val COMPATIBILITY_RTENEWS = Compatibility(
        name = "RTÉ News",
        packageName = "ie.rte.news",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0B6E69,
        signatures = setOf("fe9b87e61648c71b5ecc586907a04698334f953c450bfc076c518d50f9112117"),
        // 2026-12-14: updated to version 10.0.5 (versionCode 442, Play merged, same signer). RteNewsSmokeTest passes, real
        // probe PASS, CLI 2.7.0 without -f applied Disable ads; full comparison 2/2 methods (the ad block composable and
        // its loadAd call), none unintended; independent semantic review PASS. Runtime NOT_RUN.
        // 2026-12-15: added Disable telemetry for Raygun crash reporting (com.raygun.raygun4android, names kept;
        // no Firebase Analytics/Crashlytics in the app): every RaygunClient enableCrashReporting (2), send (4)
        // and enableRUM (2) overload returns at once, and CrashReporting.postCachedMessages (the stored-report
        // flush at the end of init) returns too; init and setVersion stay stock. XtremePush, OneTrust and
        // Gigya untouched. RteNewsSmokeTest asserts every hook and the stock init path; FingerprintProbe
        // (2 OK-unique), CLI without -f and the full stock-vs-patched comparison (9 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "10.0.5", versionCode = 442))
    )

    // Verified 2026-10-26 against se.footballaddicts.livescore 6.15.10 (versionCode 731,
    // owner-supplied APKCube split bundle merged with APKEditor, arm64-v8a only), developer signer
    // O=FootballAddicts, C=SE (cert SHA-256 57c298f0...6c2c). Kotlin Multiplatform app, heavily
    // R8-renamed; anchors are toString/log/event strings, kept class names and method shape, and
    // kotlin.Unit is copied from each patched method's own return (its field is renamed).
    //   - Disable ads: the ad slot's suspend load (the only method with the "AdOpportunity" event
    //     and the "ads/opportunity" trace) returns Unit at entry, so slots stay idle; the next-gen
    //     GMA SDK still initialises (rule 9). AdsSettings ("AdsSettings(appVersionName=") stores
    //     prebidEnabled = false (field after ", prebidEnabled=") before every constructor return.
    //     subscriptionActive is not touched.
    //   - Disable telemetry: the single "firebase_analytics_collection_deactivated" read answers TRUE
    //     (shared forceAnalyticsDeactivated, bytecode only); com.forzafootball.SentryInitializer.create
    //     (kept, named in the manifest) returns Unit; every concrete AppsFlyerLib start / logEvent /
    //     logSession / logAdRevenue returns at once; the Crashlytics arbiter (the synchronized ()Z
    //     calling the "firebase_crashlytics_collection_enabled manifest flag" logger) answers false.
    //     Intercom (support chat) and Firebase Performance are not touched.
    //   - Hide betting content: Betting ("Betting(country=") stores optedOut = true (field after
    //     ", optedOut=", the app's "Opt out of gambling ads" setting) before every constructor
    //     return, so betting is never allowed; the opt-out switch cannot be turned off while the
    //     patch is on. Remote-config odds switches are not touched.
    // ForzaFootballSmokeTest asserts every step. The CLI (no -f) applies all three and exactly 15
    // methods change; resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (ARM
    // translation, stock re-signed vs patched): no crash or ANR through onboarding, home, a match
    // page, news and Intercom; Firebase Analytics logged 35 events in stock and 1 patched (31 more
    // refused as "Event not sent since app measurement is disabled"), Sentry's native libs never load, Crashlytics fetches no settings. Neither build
    // requested an ad and the gambling setting never showed (en-US/en-GB), so Disable ads and Hide
    // betting content are bytecode-verified only. Push: the re-signed stock build gets 403
    // API_KEY_ANDROID_APP_BLOCKED from Firebase Installations and never registers ("FCM
    // Registration failed!"), so Spoof signature is part of the app's patch set (below).
    // Enable Premium (2026-10-27): Forza Legend is a RevenueCat entitlement. The app's only gate is
    // a static (CustomerInfo)Z that walks customerInfo.entitlements.active and asks whether the
    // identifier "Forza Legend" is among them (its (CustomerInfo) neighbour only reads the
    // expiration date for display). The patch returns true from it; RevenueCat, the offerings, the
    // purchase screen and the expiration date stay untouched, so account-backed features still need
    // a real account.
    // Spoof signature (2026-10-27): the Play signing certificate (O=FootballAddicts, SHA-1
    // 6e1189e8...6529, DER from the v2/v3 block of the owner-supplied 6.15.10 base split) is
    // injected into the shared signature extension, which routes every
    // PackageManager.getPackageInfo call, so Firebase's X-Android-Cert is the original and
    // Installations accepts the re-signed build. On by default; the patch comment records the
    // certificate.
    // The smoke test (2026-10-27) applies all five patches. The CLI (no -f) applies them and
    // changes 72 classes (the signature extension rewrites every getPackageInfo call site);
    // resources.arsc and AndroidManifest.xml stay byte-identical. Emulator (ARM translation, stock
    // re-signed vs patched, same data): stock Settings shows "Become A Legend", patched shows
    // "Thanks for being a subscriber!"; the patched build logs a new FCM token and
    // OnNewTokenWorker SUCCESS, while the re-signed stock build logs 403
    // API_KEY_ANDROID_APP_BLOCKED and "FCM Registration failed!".
    val COMPATIBILITY_FORZA_FOOTBALL = Compatibility(
        name = "Forza Football",
        packageName = "se.footballaddicts.livescore",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2BC4CC, // The teal of the icon's stripe (its background is white).
        signatures = setOf("57c298f08356061f9028f9b13b641b18a577660a7ff60cf2e7814944effb6c2c"), // O=FootballAddicts
        // 2026-12-18: updated to version 7.0.1 (versionCode 733, arm64-v8a splits merged, same O=FootballAddicts
        // signer). All five patches apply unchanged: smoke test green, real matcher finds all 6 fingerprints
        // unique, CLI without -f applied them, and the full
        // comparison changes 90 methods: 74 whose getPackageInfo calls Spoof signature redirects, plus the 16 intended
        // hooks (ad load, AdsSettings and Betting constructors, AppsFlyer, Sentry, Crashlytics, the analytics
        // switch, and the Forza Legend check, whose expiry helper stays stock). Resources and manifest unchanged; the three
        // z25 fields the comparison lists as changed are not written by any changed code (likely an encoding difference
        // of their default values; not checked further). Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "7.0.1", versionCode = 733))
    )

    // Verified 2026-11-05 against kgs.com.addmusictovideos 9.5 (versionCode 121; Google Play arm64
    // splits via gplaydl, merged with APKEditor; app label Add Music; signer CN=Android, OU=Android,
    // O=Google Inc., the Play app-signing key, cert SHA-256 f84527d6...f3cd). Native Kotlin app,
    // 249k methods over 5 dex, no PairIP or packer. Ads use the next-gen Google Ads SDK
    // (com.google.android.libraries.ads.mobile.sdk, R8-repackaged as ads_mobile_sdk.*), 156 refs;
    // Play Billing 376, Qonversion 3534, Firebase 31.
    // Premium: Qonversion entitlement "premium", synced by an R8-renamed manager into the
    // "premium_access" SharedPreferences flag "is_premium" and a StateFlow; the app seeds the flow
    // from the cached flag at startup and then re-checks Qonversion. Enable Premium returns true
    // from the manager's static ()Z getter, forces the mapper's Boolean.valueOf input true and
    // seeds the startup cache read true. A re-signed stock build starts (no app-level signature
    // check; the Lucky Patcher crash is not reproduced by re-signing alone).
    // Verified 2026-11-05: AddMusicSmokeTest passes; the CLI (no -f) applies Enable Premium;
    // apkanalyzer shows the getter returning const/4 v0,1, the mapper's const/4 v0,1 before
    // Boolean.valueOf and the startup seed const/4 v2,1 after getBoolean("is_premium"). Emulator:
    // re-signed stock opens the paywall (kgs.billings.PurchaseActivity) after onboarding; the
    // patched build (same test key and data) goes straight to the main screen with the "PRO"
    // badge. The interstitial helpers (p5.m.b, p5.n.b) return before loading when W3.c.d() answers
    // true, so premium also suppresses those ads; the remaining native units are next-gen GMA and
    // are not patched separately.
    // 2026-11-12: updated to version 9.6 (versionCode 122; Google Play arm64 merged, same signer).
    // The patch has no Fingerprint objects (shape lookups in execute), so AddMusicSmokeTest and a
    // CLI patch run (no -f) are the evidence; bytecode only, no runtime check on 9.6.
    val COMPATIBILITY_ADDMUSIC = Compatibility(
        name = "Add Music",
        packageName = "kgs.com.addmusictovideos",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE94122, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("f84527d66a38d0b79dc2a329d9d351bd28fae6efb58d5862a28d08f5c973f3cd"), // CN=Android, O=Google Inc. (Play app-signing key)
        // 2026-11-27: updated to version 9.7 (versionCode 123, Google Play arm64 merged, same signer). AddMusicSmokeTest + CLI patch run (no -f) done; bytecode only.
        // 2026-12-03: updated to version 9.8 (versionCode 124, Google Play arm64 merged, same signer). The patch has no Fingerprint objects
        // (shape lookups in execute): the CLI applied Enable Premium on 9.8 (-f, only because the target was still 9.7; 2 classes), the
        // entitlement manager body is identical (R8 rename only). Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run. Ads: see the Disable ads
        // note below.
        // 2026-12-03: added Disable telemetry (forceFirebaseManifestSwitches: Analytics deactivated TRUE + ad id FALSE, Crashlytics getter false,
        // Sessions override FALSE, Performance off). R8 stripped the Crashlytics log line, so the arbiter's synchronized isAutomaticDataCollectionEnabled()
        // is found by its shape (CrashlyticsDataCollectionFingerprint, OK-unique on the real matcher, 1 match). Remote Config, Messaging and
        // Qonversion (the Premium entitlement source and its attribution) are left alone. AppMetrica (Yandex) is left alone: the app never calls
        // AppMetrica.activate or the Varioqub config API; the 19 call sites are the AppMetrica library itself, its Varioqub adapter and the Yandex Mobile
        // Ads reporter (yads, AppMetrica.activateReporter), i.e. an ads-SDK internal, so it is covered by the Disable ads patch below (Yandex never starts). AddMusicSmokeTest asserts
        // the forced reads register-matched (fresh run passed); CLI without -f + whole-APK method diff verified; runtime not run.
        // 2026-12-03: added Disable ads (owner decision: includes the rewarded ads, like Mp3Tagger). Google's next-gen SDK is R8-renamed and started
        // by one merged Runnable (found by the "APPLICATION_ID missing from the manifest" text; return-void goes in front of the exact
        // "com.google.android.gms.ads.APPLICATION_ID" read, so MobileAds.initialize and the app's own "initialized" flag never run; the only writer of
        // that flag). Every preload/show reads that flag, and the loads that do not (banner, native, the preload runnables) go through the static
        // (Context, Runnable)V "run when ready" queue, which the patch ends (shape: static, AtomicBoolean + ArrayList in its class, "context" string),
        // so nothing is parked in a list that nothing drains. Yandex Mobile Ads keeps its names: YandexAds.initialize, the manifest provider's
        // onCreate (returns true) and RewardedAdLoader.loadAd(AdRequest, listener) end at once (both init listeners are empty). The suspend loadAd overload
        // has no app caller. All five fingerprints OK-unique on the real matcher. AddMusicSmokeTest (fresh) asserts each cut; CLI without -f and the
        // whole-APK method diff change exactly those 5 methods (also together with Enable Premium + Disable telemetry); runtime not run.
        // Side effects: a free user without Enable Premium never gets a rewarded ad. The rewarded check (V4/p.a) reports "not available", so the
        // callers take their own no-ad branch (the audio picker raises NO_AD_OPEN_PURCHASE_ACTIVITY, which opens the purchase screen) and the
        // reward callback is not called with true; a few screens have their own fallback (e.g. DenoisePreview "ad_vanished_fallback"), not
        // checked per screen. Banner slots keep their reserved height but stay empty. The UMP consent form is not an ad and is left alone.
        // 2026-12-17: updated to version 9.9 (versionCode 125, Google Play arm64 merged, same signer). AddMusicSmokeTest PASS, FingerprintProbe
        // 6/6 OK-unique, CLI 2.7.0 without -f applied all three patches; full stock-vs-patched comparison: 16 methods changed, all intended
        // (5 ads cuts, 3 premium edits, 8 telemetry reads incl. the Firebase switch reads), manifest unchanged, only the baseline profiles differ;
        // semantic review of that comparison done. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "9.9", versionCode = 125))
    )

    // Verified 2026-11-05 against com.soosu.notialarm 1.3.29 (versionCode 350103236; Google Play
    // arm64 splits via gplaydl, merged with APKEditor; app label NotiAlarm; signer CN=soosu,
    // OU=soosu studio, O=soosu studio, cert SHA-256 5848c223...2df3). Native Kotlin app (no
    // Flutter/RN), 247k methods over 5 dex. Ads are a large mediation stack (GMA 2927 hits, Meta
    // 1115, AppLovin/MAX 20, Unity/IronSource/Vungle/Pangle/InMobi 24921); Play Billing 628,
    // Firebase, Play Integrity.
    // PairIP is the license-check wrapper only: the manifest Application is
    // com.pairip.application.Application, which calls LicenseClient.checkLicense(Context) from
    // attachBaseContext (and LicenseContentProvider, which is registered, calls it too), but there
    // is no libpairipcore.so and no VMRunner/SignatureCheck. Re-signed builds fail the check, get
    // LicenseActivity and exit, so Disable license check returns from checkLicense.
    // Premium is local: AppPreference.isPremiumUser() reads the "is_premium_user" boolean from the
    // "app_preference" SharedPreferences file, and every premium gate calls it (the BillingClient
    // wrapper d10 seeds its cached premium state from it, the billing UI state k10 starts from it,
    // MainActivity and DetailActivity check it). Enable Premium returns true from that getter; the
    // Play Billing client, the product premium_upgrade_2026 and setPremiumUser stay intact.
    // Verified 2026-11-05: NotialarmSmokeTest passes; the CLI (no -f) applies both patches;
    // apkanalyzer shows checkLicense's return-void first and isPremiumUser starting with
    // const/4 v0, 0x1; return v0. Emulator (x86_64, same test key): re-signed stock fails
    // LicenseClient ("Licensing service could not process request") and stays on
    // SplashScreenActivity; a license-only build starts and Settings shows "Premium Upgrade" plus
    // an ad banner; the full patched build reaches MainActivity, Settings shows "Premium User" and
    // the banner is gone.
    val COMPATIBILITY_NOTIALARM = Compatibility(
        name = "NotiAlarm",
        packageName = "com.soosu.notialarm",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFAF5FF, // The adaptive icon's background colour (ic_launcher_background).
        signatures = setOf("5848c2237e07f41aa409ca5ff5076f5a46cc74170330aa5b34d51c720ac62df3"), // CN=soosu, OU=soosu studio, O=soosu studio
        // 2026-11-25: updated to version 1.3.35 (versionCode 350103242, Play arm64, same signer). The two anchors
        // (LicenseClient.checkLicense(Context), AppPreference.isPremiumUser()) were looked up in 1.3.31 and 1.3.35
        // with dexindex; smoke test passed; CLI patched without -f.
        // 2026-11-27: updated to version 1.3.37 (versionCode 350103244). Smoke test passed; CLI without -f applied every patch. Runtime not run. 1.3.35 dropped.
        // 2026-11-29: updated to 1.3.40 (350103247), Play arm64-v8a, same signer; anchors unchanged (dexindex diff), smoke-tested
        // and CLI without -f; runtime NOT_RUN. 1.3.37 dropped.
        // 2026-12-03: updated to version 1.3.44 (versionCode 350103251, Play arm64 merged, same signer). IsPremiumUserFingerprint
        // OK-unique on the real matcher; LicenseClient.checkLicense unchanged. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.
        // 2026-12-03: Disable telemetry added (forceFirebaseManifestSwitches): the unshrunk Firebase Analytics (+ad id), Crashlytics
        // (arbiter log line present), Sessions and Performance (ConfigurationConstants flags) SDKs are all bundled and read as off.
        // Remote Config / ABT (shared analytics connector), Play Integrity, Play Billing and isPremiumUser are not touched.
        // 2026-12-03: Disable ads added. Ads are only Google's next-generation Mobile Ads SDK (+ UMP) through the developer's wrapper
        // com.soosu.nextgen.admobnative (all names kept); no mediation adapters are bundled (the "com.google.ads.mediation.*" strings
        // are the SDK's adapter-name registry). Every surface (splash and foreground app-open, detail interstitial, native alert ad,
        // exit banner) is gated by AdmobConsentManager.getCanRequestAds (ow2.a()/b(), AppApplication.d()), and the SDK is only
        // initialized from ow2.c() when it is true. The patch makes getCanRequestAds return false and gatherConsent (suspend,
        // resolves to Boolean) return Boolean.FALSE at once, so the SDK is never initialized, no ad loads and the UMP consent form is
        // not shown (the user-opened privacy options form is untouched). Every other MobileAds static the wrapper calls
        // (setUserMutedApp, setRequestConfiguration) is only reached after initialize, so none can throw. Side effects: the consent
        // answer reads false for the whole session (analytics event field), MainActivity runs the instant consent coroutine on each
        // resume, and FullAlertActivity sends one UMP consent-info request (no form) per alert. Both anchors OK-unique on the real
        // matcher; bytecode checked by a whole-APK method diff (2 changed methods); runtime NOT_RUN.
        // 2026-12-11: updated to 1.3.46 (350103253, Play arm64, same signer). NotialarmSmokeTest 1/0;
        // CLI 2.1.1 without -f applied all four (output 0633C62939A37F99B41068AE068FDF517ECD94A4740B1ABAD9C7691DFCE997BB);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        // 2026-12-13: updated to 1.3.51 (350103258). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (main-session); runtime NOT_RUN.
        // 2026-12-19: updated to version 1.3.52 (versionCode 350103259, Play, same signer), no patch code changed.
        // Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.3.52", versionCode = 350103259))
    )

    // 2026-11-07 (#133): EX File Manager 1.6.2 (versionCode 51), Play arm64 via gplaydl. The Play
    // download is signed with a Google-generated app signing key (CN=Android, O=Google Inc.,
    // SHA-256 bb9b5045...10ef); it came straight from Play, so that is the release signer.
    //   - Enable Premium: the app-wide premium check (gx7.e here, 17 callers: the splash ad, the
    //     subscription dialog, encryption, SFTP/WebDAV, gallery, video streams, cleaner cards) is a
    //     static ()Z wrapper around the premium store's cached flag (a37.i, the only method reading
    //     "key_p_entitlement_active_v2"); it now answers true. Purchases are verified by the
    //     developer's server (premium_server_verify), which only writes that cache; the store and
    //     the billing / verification code stay stock.
    //   - Disable ads: the app loads AppLovin MAX and, for app-open and interstitial ads, Pangle
    //     directly; every MAX load/show and every Pangle loadAd returns at once and MaxAdView stays
    //     GONE. GMA here is only the Pangle mediation adapter and the next-gen stub (no load classes).
    //   - Disable telemetry: Firebase Analytics deactivated (shared read), measurement logEvent,
    //     Crashlytics collection off (its settings holder, the only class with the collection key),
    //     every static void of AppMetrica (activate, activateReporter, reportEvent, ...).
    //   Verified: smoke test, CLI without -f, emulator (API 35) with a stock control signed by the
    //   same key: both start (the signature reads do not block a re-signed build); stock shows ads on
    //   Cloud Drive / FTP / LAN / View on PC (a GMA test ad, a Temu native via Liftoff), patched
    //   shows none, and Firebase logs "App measurement deactivated via the manifest". Premium-only
    //   features were not opened one by one.
    val COMPATIBILITY_EXFILEMANAGER = Compatibility(
        name = "EX File Manager",
        packageName = "com.ace.ex.file.manager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1F6AFF, // The app's brand blue (its result pages use #1F6AFF).
        signatures = setOf("bb9b5045146677bd3bad51046d95b0deea69befcd29012bb5ef515f034a510ef"), // CN=Android, O=Google Inc. (Play app signing)
        targets = listOf(AppTarget(version = "1.6.2", versionCode = 51))
    )

    // Verified 2026-10-28 against com.fenchtose.reflog 1.3.3 (versionCode 1331, APKPure single
    // APK, all four ABIs; signer CN=Jay Rambhia, cert SHA-256 5ab41983...6727, the developer's own
    // key). The package is still named reflog but the app label is Taskito (it was Reflog).
    // Kotlin app, R8-renamed, Play Billing, Firebase Analytics, no ad SDK (the triage's
    // "Google Mobile Ads" hits are only the advertising-ID client inside Firebase Measurement).
    // Premium is local: the server entitlement is cached in SharedPreferences "entitlement"
    // ("premium" plus "sku_<id>") and verified Play orders in "orders"/"order_tokens", and one
    // Boolean getter answers "premium" for the app - features.purchase.d.d()Z in 1.3.3, the only
    // method behind purchase-keeper f.d(). Its only caller, features.purchases.g.q(), ORs it into
    // every feature gate (the t7.e implementation), so a single returnEarly(true) unlocks them all.
    // Enable Premium hooks that getter; the billing client and the entitlement sync stay intact,
    // and account-backed features still need a real account.
    // 2026-11-02 (issue #100), 1.3.3: Hide Premium tab. The bottom bar appends a "premium" tab
    // when purchase-keeper o() ("no entitlement and no orders", which Enable Premium leaves alone)
    // and the remote "premium_tab" experiment are both true. Anchor: the builder returning the
    // kept custom View BottomNavigationBar with the "premium" and "base_activity" strings
    // (base.i.d1() in 1.3.3, "base_activity" is unique to it); the experiment result before the
    // if-eqz that skips the tab is forced to 0. Smoke test, CLI without -f and decompile checked;
    // emulator: with "premium_tab":"1" put in the cached Remote Config, stock shows Timeline/Board/
    // Unplanned/More/Premium and the patched build (same data) the first four, all tabs open.
    // 2026-11-07: updated to 1.3.4 (Play build via gplaydl, versionCode 1340, same CN=Jay Rambhia
    // signer), all patches apply unchanged; smoke + CLI without -f.
    // 2026-11-12: Enable Premium no longer pins the R8 class name purchase.d; the anchor is now the
    // no-argument Boolean method reading both the "premium" and "sku_" keys (OK-unique on 1.3.4).
    // Runtime not run yet; smoke test and CLI run only.
    val COMPATIBILITY_TASKITO = Compatibility(
        name = "Taskito",
        packageName = "com.fenchtose.reflog",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E7D32, // The green of the icon's background.
        signatures = setOf("5ab419834c1f5279b1ccaf262d75a6db2c2dcd9e8c1dab9bead92a640cf26727"), // CN=Jay Rambhia
        // 2026-11-18: updated to build 1341 of 1.3.4 (versionCode 1341, same signer).
        // 2026-11-28: updated to 26.11.2 (versionCode 261102, Play build via gplaydl, single base APK,
        // same CN=Jay Rambhia signer; the Play listing now shows developer "Studio Zeli" and the
        // version scheme changed to date-style). Real matcher: both fingerprints OK-unique, nothing
        // re-anchored; smoke test and CLI without -f. Runtime not run.
        // 2026-12-07: updated to 26.12.2 (261202, Play arm64, same signer). 26.12.2 moved the
        // Premium tab into the tab factory; Hide Premium tab now forces the feature guard false.
        // TaskitoSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-16: new Disable telemetry on 26.12.2 (same signer): the shared Firebase switches for
        // Analytics, Crashlytics (R8 arbiter found by its log line) and Sessions; Performance is not
        // bundled and there is no ad SDK. TaskitoSmokeTest asserts each switch and the stock bodies;
        // no Fingerprint declarations in this patch (matcher N/A; the 2 OK-unique belong to the other patches), CLI without -f and the full stock-vs-patched comparison (4 methods
        // changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-19: updated to version 26.12.3 (versionCode 261203, Play, same signer), no patch code changed.
        // Smoke test, the matcher (CLI --validate), CLI without -f and the stock-vs-patched comparison pass. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "26.12.3", versionCode = 261203))
    )

    // Verified 2026-10-28 against com.gmail.jmartindev.timetune 5.6.3 (versionCode 584, APKPure
    // single APK, no native libs; signer CN=Joaquin Martin, C=ES, cert SHA-256 e7d2d2ab...4e87).
    // Kotlin app, readable app packages, Play Billing (the old com.android.billingclient library),
    // Firebase Analytics, no ad SDK. Premium is cached in the billing preferences:
    // "PREF_PREMIUM_SUBS" for the premium_subs subscription and "PREF_DIALOG" for the legacy
    // one-time purchase (SKU dialog_title). One static getter per flag feeds the public premium
    // check (5.6.3: Lug$a->a(Context) ORs b() and c()), and the whole app (schedule, backup,
    // calendar, widgets, settings) calls it. Enable Premium returns true from the subscription
    // getter (Lug$a->c(Context), anchored on the PREF_PREMIUM_SUBS string); the billing client and
    // the preference writes stay intact. Local only: Google Play account features are untouched.
    val COMPATIBILITY_TIMETUNE = Compatibility(
        name = "TimeTune",
        packageName = "com.gmail.jmartindev.timetune",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5, // The blue of the icon.
        signatures = setOf("e7d2d2abeead23bb674aaf5524bced66325b5e57d53e5f3b332ed684931f4e87"), // CN=Joaquin Martin
        // 2026-12-15: Disable telemetry added on 5.6.3: Firebase Analytics switches only (forceFirebaseManifestSwitches; no
        // Crashlytics, Sessions, Performance or other analytics SDK). TimeTuneSmokeTest, FingerprintProbe
        // (1 OK-unique), CLI without -f and the full comparison (2 methods changed, manifest and resources unchanged)
        // verified; runtime NOT_RUN.
        // 2026-12-20 (5.6.3, no target change): new Disable nags: the PREF_SHOW_SUPPORT_ANNOUNCEMENT writer (anchored
        // on PREF_SUPPORT_ANNOUNCEMENT_SHOWN + PREF_RATE_APP + putBoolean) returns early, and the flag's reads in the
        // schedule menu (heart overflow icon, "Settings" with a heart) and the settings screen (support dialog) are
        // forced false, so an already-set flag is ignored too. Smoke test, real matcher (new fingerprints OK-unique)
        // and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Emulator, flag seeded true: stock shows the heart and "Settings" with a heart, patched shows neither.
        targets = listOf(AppTarget(version = "5.6.3", versionCode = 584))
    )

    // Verified 2026-10-28 against bbc.mobile.news.ww 2026.9.1 (versionCode 10007111, APKPure XAPK
    // merged with APKEditor, armeabi-v7a only; signer O=BBC Worldwide Limited, C=GB, cert SHA-256
    // fd76b3b8...65dc7). React Native app (13.5 MB assets/index.android.bundle), 12 dex, 540k
    // methods, Play Billing, Play Integrity and a large analytics stack (AppsFlyer, Firebase,
    // Comscore, Permutive, Optimizely). No premium tier: the only "subscribe" strings are Urban
    // Airship notification topics, and there is no Pro/premium UI, so an Enable Premium patch has
    // nothing to unlock. Ads are Google Mobile Ads only (all eight load entry points present, no
    // AppLovin MAX classes): Disable ads neuters every GMA load with the shared hooks and leaves
    // MobileAds.initialize alone, because the React Native module awaits it and the next-gen
    // statics throw without it. The JS side already handles a failed (no-fill) load. Bytecode-only
    // verification: the APKPure bundle is armeabi-v7a and the x86_64 AVD cannot install it.
    // 2026-11-12: updated to version 2026.10.0 (versionCode 10007113; Google Play arm64 merged
    // bundle, same signer). Disable ads uses only the Google Mobile Ads library hooks (no
    // fingerprints); the smoke test and a CLI patch run (no -f) confirm all eight load entry points
    // are neutered. Bytecode only, no runtime check.
    // 2026-11-16: added Spoof signature (issue #164, notifications do not work). Push is Urban Airship
    // over FCM; Firebase Installations and Remote Config send the app's signing-certificate SHA-1 as
    // X-Android-Cert, and the re-signed build most likely gets 403 API_KEY_ANDROID_APP_BLOCKED, so
    // FcmPushProvider never receives a token. The shared builder routes every getPackageInfo call
    // through the signature extension with the original BBC Worldwide cert (SHA-256 fd76b3b8...065dc7,
    // matches the signatures hash above). Cause analysis is static; runtime is NOT_RUN (no owner-approved
    // emulator run).
    // 2026-11-27: updated to version 2026.11.0 (versionCode 10007114, same signer). R8 now renames and
    // inlines the Google Mobile Ads SDK (BaseAdView, AdLoader, InterstitialAd, RewardedAd,
    // RewardedInterstitialAd and AppOpenAd are gone by name), so Disable ads anchors on the kept
    // AdManagerAdView (its superclass is BaseAdView, loadAd) and on the react-native-google-mobile-ads
    // modules ReactNativeGoogleMobileAdsFullScreenAdModule.load and ReactNativeGoogleMobileAdsNativeModule.load,
    // which report no-fill to JS. Smoke test and CLI patch (no -f) checked; bytecode only, no runtime check.
    // 2026-12-15: added Disable telemetry on the same 2026.11.0 (held APK = target). It cuts the React
    // Native bridge modules, which keep their names: AnalyticsManager (BBC Echo/ATI and comScore view
    // events) initialise, initialiseEcho, trackViewEvent, trackUserAction and setComscoreceUserConsent
    // return at once, so Echo and its AppsFlyer/comScore delegates never start; Chartbeat setupTracker,
    // trackView, userLeftView and stopTracker return; PermutiveModule.startSDK returns and every bridge
    // method reaching the Permutive SDK resolves its promise (getCohorts an empty array, the rest null);
    // RNAppsFlyerModule startSdk/logAdRevenue return, initSdkWithCallBack/logEvent call the success
    // callback with "Success" and initSdkWithPromise/logEventWithPromise resolve "Success" (no promise or
    // callback left unsettled). comScore's start is the R8-renamed lifecycle onActivityResumed(Activity)
    // calling com.comscore.Analytics.start (ComscoreStartFingerprint), which returns at once. Firebase
    // Analytics, Crashlytics and Sessions are forced off with the shared switches (no Performance) and
    // the RN Crashlytics sendUnsentReports returns. Piano, FedIdManager, Airship and the consent modules
    // are untouched. BbcNewsSmokeTest asserts every step with stock-register checks; real matcher
    // OK-unique. CLI 2.7.0 without -f applied it; the full stock-vs-patched comparison shows 32 changed
    // methods, all of them targets, each Promise/Callback settled once. Runtime NOT_RUN.
    // 2026-12-20 (2026.12.0): added Disable rating prompts (React Native AppRatingManager.requestInAppReview returns
    // at once). BbcNewsSmokeTest PASS; FingerprintProbe 2/2 OK-unique; CLI without -f + full comparison (1 method).
    // Runtime NOT_RUN: the fixture is the base split without lib/arm64, so even stock stops on libreactnative.so.
    val COMPATIBILITY_BBCNEWS = Compatibility(
        name = "BBC News",
        packageName = "bbc.mobile.news.ww",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xBB1919, // BBC News red.
        signatures = setOf("fd76b3b8df5fe8fd590957eb0f78a996967dd3c8bd87aff41f47e7799d065dc7"), // O=BBC Worldwide Limited
        // 2026-12-17 updated to 2026.12.0 (10007115): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the Spoof signature call swaps and the ad and telemetry hooks only. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2026.12.0", versionCode = 10007115))
    )

    // Verified 2026-10-29 against dk.dr.webplayer 4.39.0 (versionCode 439000, APKMirror bundle
    // merged with APKEditor, no native libs; signer CN=DR TV, O=DR TV, L=København, C=DK, cert
    // SHA-256 0f5de4c3...3743, same as APKPure). The app is the Massive Axis SDK
    // (axis.android.sdk.*) and R8 keeps its class and member names, as it keeps the Firebase,
    // Segment and NPAW ones, so kept names are used as anchors here, each paired with a string or
    // call unique to the method (fingerprints in drtv/misc/telemetry and drtv/player).
    //   - Disable telemetry: Crashlytics DataCollectionArbiter.isAutomaticDataCollectionEnabled
    //     and Firebase Performance ConfigResolver.isPerformanceMonitoringEnabled answer false;
    //     SegmentAnalyticsProvider.initializeSegmentSDK ("writeKey") and NielsenUtilManager's
    //     initNielsen ("Nielsen_AppSDK") return at entry, leaving their clients null (every reader
    //     null-checks; live Nielsen tracking only starts once a NielsenUtil was handed over); the
    //     "npawEnabled" flag reader answers false and initializeNpaw passes false to
    //     AnalyticsOptions.setEnabled. Firebase Analytics is already deactivated in the manifest.
    //     ResumePointService (continue watching) and PlayerStatisticsManager (debug overlay) are
    //     untouched.
    //   - Auto skip intro: in PlayerFragment.checkForBingMarkerButton(J)V (the progress-tick check
    //     that calls BingeMarkerUtility.getTimeCodeWrapper and checkSkipThresholdInRange), right
    //     after the single setViewVisibility(skipButton, 0) the patch calls skipButton.callOnClick(),
    //     which runs the app's own Skip handler (hide, record, seek to the time code's end + 1 s).
    //     Only intro/recap codes get the button; end credits and the server's threshold-0 switch
    //     are left to the app.
    //   - Allow free rotation (opt-in): PlayerActivity.onResume requests sensorLandscape (6) on API
    //     27+; the patch requests full sensor (10) instead, which overrides the manifest's 6. The
    //     player declares orientation in configChanges. Bytecode only, so API 26 and older keep 6.
    // Skipped: a seek-step patch. ExoPlayerSurface builds the player with
    // integer/player_forward_rewind_increment, which is already 15000 ms, not the 10 s default.
    // DrtvSmokeTest asserts every step. The CLI (no -f) applies all three; resources.arsc and
    // AndroidManifest.xml stay byte-identical; a whole-APK compare shows exactly the 8 intended
    // methods. Runtime 2026-10-29 (emulator, dev.3 bundle, stock control): the patched cold start
    // reaches MainActivity and loads the home page with no crash, and the Nielsen SDK that stock
    // starts at launch stays silent. Playback needs a DR login, so the auto-skipped intro and
    // portrait rotation have not been seen; the owner accepted a clean start as enough.
    // 2026-11-09: moved to 4.40.4 (versionCode 440400). The only drift was the null-check text of the
    // skip button (the Kotlin message changed from "fragmentPlayerBinding.skipButton" to "skipButton"),
    // which the Auto skip intro fingerprint used as an anchor; it now anchors on the method name
    // checkForBingMarkerButton (kept by the Massive Axis SDK) plus its two BingeMarkerUtility calls.
    // Bytecode-verified only (smoke test, CLI run); no emulator or device run.
    val COMPATIBILITY_DRTV = Compatibility(
        name = "DRTV",
        packageName = "dk.dr.webplayer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFD001E,
        signatures = setOf("0f5de4c316dc42f22ed62dd9b442b19902005e005c169cf146180a03998d3743"), // CN=DR TV, O=DR TV
        // 2026-12-03: updated to version 4.40.5 (versionCode 440500, Play merged, same signer). All 8 fingerprints OK-unique on the real
        // matcher, the inline NPAW/skip-button bodies are identical. Smoke test (fresh) and CLI without -f verified; whole-APK method diff: 8 changed methods, all intended; runtime not run.
        // 2026-12-03 Disable ads (new, bytecode only, runtime not run): the only ad surface is a Smart AdServer banner row, the
        // 'DRX11' page-entry template (front and sports pages; its click handler only opens DR's own pages, so the banners look like
        // DR's own promos and sign-in nags, inferred from code, not seen at runtime). Anchors, both OK-unique on the real matcher and
        // kept by R8: DRX11ViewHolder.registerViewItems()V (patch takes the app's own catch path first: binding = null, itemView GONE,
        // return, so the layout is never inflated and populate() never loads) and SASConfiguration.configure(Context, int) (returns at
        // entry; the 3-arg overload delegates to it). Step 2 is only safe with step 1: an unconfigured SDK throws on loadAd, and
        // populate() is the only loadAd caller in the APK (uncapped scan). The sports path still inflates the banner view itself
        // (AppLargeListHolderFactory / DRX11LegacyViewHolderFactory); the SAS view constructors and lifecycle callbacks read no
        // state configure() writes (static scan). Whole-APK method diff: exactly 2 changed methods. Side effect (sports path only):
        // the hidden inner holder reports an empty entry at adapter position -1, so the analytics row position of that page can be
        // off by one (no functional impact). A blank margin may remain on some pages (runtime not run). Not covered: the entitlement
        // code is DR's server-side account/offer model.
        // 2026-12-14: updated to version 4.40.6 (versionCode 440600, Play merged, same signer); smoke test and real probe
        // pass, CLI 2.7.0 without -f applied all 3 default patches with --validate; comparison: 9 of 9 targeted methods
        // changed as intended, target bodies identical to 4.40.5, no other method changed.
        // 2026-12-20 (4.40.6, no target change): new Keep autoplaying episodes (PlayerViewModel.chainplayTimedOut
        // answers false and the inactivity if-gtz in shouldAutoPlayNextEpisode becomes nop; next item, countdown > 0
        // and the kids-profile Autoplay setting stay) and Next episode countdown (opt-in, 1-60 s: the
        // chainPlayCountdown store in PlayerViewModel.<init> gets the chosen value; it also moves the end board for
        // episodes without an end-credits marker; Chromecast keeps its own countdown). Smoke test, real matcher (new
        // fingerprints OK-unique) and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Emulator: launches without a crash; playback NOT_RUN (needs a DR login).
        targets = listOf(AppTarget(version = "4.40.6", versionCode = 440600))
    )

    // Verified 2026-10-29 against com.viaplay.android 26.42.1 (versionCode 2642010, user-supplied
    // APKCube .apks merged with APKEditor, arm64-v8a only; signer CN=Niklas BJorkholm, OU=MTG,
    // cert SHA-256 8b1a306b...aa2c). The app and most of Firebase are R8-obfuscated into rotating
    // top-level classes, so the anchors are stable strings, kept library classes (com.npaw.*,
    // com.nielsen.*, androidx.media3.*), the kept com.viaplay.tracking model classes and method
    // shape (fingerprints in viaplay/misc/telemetry and viaplay/ads).
    //   - Disable telemetry: the Crashlytics data-collection gate (the ()Z method logging
    //     "Crashlytics automatic data collection ") and Firebase Performance's monitoring check
    //     ("fpr_enabled" + "com.google.firebase.perf.SdkEnabled") answer false; the shared
    //     forceAnalyticsDeactivated() makes the "firebase_analytics_collection_deactivated" read
    //     answer true (the manifest does not set it); the NPAW initializer ("Viaplay Android
    //     Mobile", the only NpawPluginProvider.initialize caller) and the Nielsen wrapper ("Failed
    //     to initialize Nielsen SDK", the only AppSdk constructor call) return at entry, and every
    //     reader null-checks NpawPluginProvider.getInstance() / the AppSdk field; the static
    //     Cronos dispatcher (VPTrackingEvent, BaseData, List)V returns at entry, so no
    //     cronos-events.viaplay.com session or event is sent (its callers ignore the result).
    //     The CSE playback/ad beacons, OneTrust and continue watching are untouched.
    // ViaplaySmokeTest asserts every step; the CLI (no -f) applies it. Runtime 2026-10-29
    // (emulator, dev.3 bundle, stock control): the patched cold start reaches the login screen
    // through the permission and consent dialogs with no crash, and Firebase Analytics logs "App
    // measurement deactivated via the manifest" where stock initializes it. Sign-in and VOD
    // playback need a subscription and have not been seen.
    val COMPATIBILITY_VIAPLAY = Compatibility(
        name = "Viaplay",
        packageName = "com.viaplay.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE40050, // The icon's pink-to-red gradient (mid-tone).
        signatures = setOf("8b1a306bfad5bc14025c488f6350751657dcb2b6e7eab311778d64c78a82aa2c"), // CN=Niklas BJorkholm, OU=MTG
        // 2026-11-13: updated to version 26.45.0 (versionCode 2645000; APKPure bundle merged,
        // arm64-v8a; signer CN=Niklas BJorkholm OU=MTG, cert SHA-256 8b1a306b...2aa2c, matches).
        // All six Disable telemetry steps (Crashlytics gate, Firebase Performance check, Firebase
        // Analytics manifest flag, NPAW and Nielsen initializers, Cronos dispatcher) match
        // uniquely; ViaplaySmokeTest passes. 26.44.0 dropped (latest verified version only).
        // 2026-11-25: updated to version 26.46.0 (versionCode 2646000; Google Play, arm64-v8a, same
        // signer); no patch code changed (no separate old-vs-new anchor diff was run: the smoke test and a CLI run without -f matched every anchor). 26.45.0 dropped.
        // 2026-11-27: updated to version 26.47.0 (versionCode 2647000), no patch code changed. Smoke test passed; CLI without -f applied every patch. Runtime not run. 26.46.0 dropped.
        // 2026-12-11: updated to 26.49.0 (2649000, Play arm64-v8a, same signer; Play moved past the
        // sweep's 26.48.0). ViaplaySmokeTest 1/0; CLI 2/2 (output
        // 1140872105D85B69CC983EE282B9D8F40299939BDDB6F2F5A7DEAB4B7C9B8699); independent verification
        // PASS (byte-identical output); rc=0 without -f. The NPAW initializer moved to gfb.a(ViaplayApplication); it is re-anchored on the
        // AnalyticsOptions.setAppName + NpawPluginProvider calls (the app-name string is in d9k). Runtime NOT_RUN.
        // 2026-12-19: updated to version 26.50.0 (versionCode 2650000, Play, same signer), no patch code changed.
        // Smoke test and FingerprintProbe pass; CLI without -f applied every default patch. 26.49.0 dropped. Runtime NOT_RUN.
        // 2026-12-20 (26.50.0, no target change): new Allow free rotation (opt-in): phones get the tablet value -1
        // instead of sensorLandscape 6 in VPPlayerActivity.onCreate and the player's TVE cell fragment onCreate
        // ("bundle.pop.fragment"), the only two setRequestedOrientation(6) callers; the activity handles orientation
        // changes itself (configChanges), so it is not recreated. Smoke test, real matcher (new fingerprints OK-unique)
        // and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Emulator: launches without a crash; the player NOT_RUN (needs a subscription).
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 2650000))
    )

    // Same app, used only by "Skip ads", so Morphe Manager flags it as experimental (2026-10-29,
    // 26.42.1 / versionCode 2642010). VOD ads are server-side inserted DASH periods: the only
    // implementation of Media3's ServerSideAdInsertionMediaSource$AdPlaybackStateUpdater builds
    // an AdPlaybackState for EVERY period: "ad-id-signaling" periods get one server-side ad
    // group, content periods and every live period get an empty state with no ad groups. Its
    // tail marks the ad skipped (withSkippedAd(0, 0)) only when the period is in the set of ad
    // breaks before the resume position. The patch keeps that if-eqz but feeds it the state's
    // adGroupCount instead of Set.contains (an iget inserted right before it), so every state
    // with an ad group is marked skipped and Media3 plays past it, while empty states are left
    // alone (withSkippedAd(0, 0) on them would index adGroups[0] and throw). The ad-period
    // detector is untouched. (The first draft removed the branch outright; the pre-commit review
    // caught that it would have thrown on every content period.)
    // Smoke-verified, and an apktool disassembly of the CLI-patched APK shows the adGroupCount iget
    // before the if-eqz guarding withSkippedAd (2026-10-29). The patched build starts cleanly, but
    // no real ad break has been watched (needs a subscription), and whether the app's ad UI or the
    // CSE ad beacons react badly to never-played ads is unknown, so it stays experimental.
    val COMPATIBILITY_VIAPLAY_EXPERIMENTAL = Compatibility(
        name = "Viaplay",
        packageName = "com.viaplay.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE40050,
        signatures = setOf("8b1a306bfad5bc14025c488f6350751657dcb2b6e7eab311778d64c78a82aa2c"), // CN=Niklas BJorkholm, OU=MTG
        // 2026-11-11: updated to version 26.44.0 (versionCode 2644000), re-anchored. From 26.43 R8
        // renames Media3's common classes (AdPlaybackState, Timeline, the updater interface) and
        // inlines the app's only AdPlaybackStateUpdater and AdPlaybackState.withSkippedAd into
        // ServerSideAdInsertionMediaSource's onChildSourceInfoRefreshed(MediaSource, Timeline)V, so
        // the old interface/builder-call fingerprint matched nothing (also on 26.43.1). The method
        // is now found by shape: a (X, Timeline)V that calls the kept-package exo/tools period check
        // (Timeline, int)Z and holds the Set.contains + move-result + if-eqz guard. The guard is kept
        // and now tests adGroups.length (an iget-object of the state's only AdGroup[] field plus
        // array-length into the guard register, inserted before the if-eqz), so states with an ad
        // group are skipped and empty ones (content, live) are left alone as before. Smoke-verified
        // and disassembled from the CLI-patched APK; no ad break has been watched at runtime, so it
        // stays experimental. 2026-11-13: updated to version 26.45.0 (versionCode 2645000), anchors
        // unchanged; smoke-verified. 26.44.0 dropped (latest verified version only).
        // 2026-11-25: updated to version 26.46.0 (versionCode 2646000), no patch code changed (no separate anchor diff; see the main entry);
        // smoke-verified. 26.45.0 dropped.
        // 2026-11-27: updated to version 26.47.0 (versionCode 2647000), no patch code changed; smoke-verified and CLI without -f applied "Skip ads". 26.46.0 dropped.
        // 2026-12-11: updated to 26.49.0 (2649000, Play arm64-v8a, same signer). ViaplaySmokeTest 1/0 and
        // CLI 2/2 (output 1140872105D85B69CC983EE282B9D8F40299939BDDB6F2F5A7DEAB4B7C9B8699); independent
        // verification PASS (byte-identical output); rc=0 without -f. The main telemetry object's NPAW
        // re-anchor is recorded there. Runtime NOT_RUN.
        // 2026-12-19: updated to version 26.50.0 together with the main entry (see there).
        targets = listOf(AppTarget(version = "26.50.0", versionCode = 2650000, isExperimental = true))
    )

    // Verified 2026-10-29 against dk.bold 6.5.2 (versionCode 261, owner-supplied APKCube .apks
    // bundle merged with APKEditor, arm64-v8a; signer OU=Bold.dk, O=Bold.dk, C=NL, cert SHA-256
    // 4a82f8d0...8d3c). Native Android app, 179k methods; Google Mobile Ads is the only ad SDK (all
    // eight load entry points present, no AppLovin MAX) and Firebase Analytics/Crashlytics the only
    // telemetry SDK. There is no Play Billing or RevenueCat class, so the app has no premium tier
    // and no Enable Premium to write. Disable ads neuters every GMA load with the shared hooks and
    // leaves MobileAds.initialize alone (rule 9).
    val COMPATIBILITY_BOLD = Compatibility(
        name = "Bold",
        packageName = "dk.bold",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x111111,
        signatures = setOf("4a82f8d055489660354920bffe80b57f851093b16e98d51043ca564468b28d3c"), // O=Bold.dk
        // 2026-12-15: "Disable telemetry" added (written 2026-11-08, unshipped until now): Firebase Analytics
        // (deactivated manifest read true, AppMeasurementSdk.logEvent returns early), the Crashlytics collection
        // arbiter answers false and Performance Monitoring is off; FCM and Remote Config untouched. No fingerprints
        // (class lookups and shared hooks), so no probe; BoldSmokeTest passes; runtime NOT_RUN.
        // 2026-12-20 (6.5.2, no target change): new Hide betting content (the match page odds binder, found by
        // Match.getOdds + OddsItem.getOdds1 + "binding", sees a null odds list and takes the stock GONE path; no other
        // odds surface found) and Keep screen on (opt-in: MatchDetailsFragment.onViewCreated sets keepScreenOn on its
        // view, so it ends with the view). Smoke test, real matcher (new fingerprints OK-unique) and CLI apply without
        // -f (bundle a9be8723) and a stock-vs-patched comparison pass.
        // Runtime NOT_RUN: both builds stop at the login onboarding sheet; patched launches without a crash.
        targets = listOf(AppTarget(version = "6.5.2", versionCode = 261))
    )

    // Verified 2026-11-08 against yiuo.mobile.tv 13.11.0 (versionCode 130110000, owner-supplied
    // APKCube .apks merged with APKEditor, arm64-v8a; launcher label "YouSee Play"; signer
    // OU=YIOU, O=YouSee A/S, cert SHA-256 54c2ab66...b9c2). Native Android app, 118k methods.
    // No ad SDK is used at all: there is no ad-unit string and the app code never references a
    // public ad API, so there is nothing for "Disable ads". Telemetry: Firebase Analytics,
    // Crashlytics, Performance and Sessions are registered as components and collect
    // automatically; AppsFlyer/Adjust/Branch/Amplitude appear only as strings (the old note that
    // Mixpanel is never referenced was wrong on 13.13.0, see 2026-12-15). "Disable telemetry" sets the five Firebase/ad-ID manifest
    // switches and removes Google Analytics from the Firebase component list; the other Firebase
    // components stay declared. The smoke test and the CLI without -f pass; not run on a device.
    // 2026-11-08: the manifest switches moved to the bytecode (shared forceFirebaseManifestSwitches:
    // Analytics deactivated/ad-ID reads, the Crashlytics arbiter getter, the Sessions override and
    // the Performance collection reader), so the resource table is no longer re-encoded (13 id
    // names had come out as type_0x...). Smoke-tested only; no CLI run or device run since.
    // 2026-11-11: updated to 13.12.0 (build 22025) (versionCode 130120000; Play arm64 build via
    // gplaydl, same signer); anchors unchanged; YouSeeSmokeTest passes.
    val COMPATIBILITY_YOUSEE = Compatibility(
        name = "YouSee Play",
        packageName = "yiuo.mobile.tv",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00DC00, // The adaptive icon's background colour.
        signatures = setOf("54c2ab666332018c0e5f3870a78a185f84ae1b6ce870d0360bf7786cf9e1b9c2"), // O=YouSee A/S
        // 2026-12-11: updated to 13.13.0 (build 22073) (130130000, Play arm64-v8a, same signer).
        // YouSeeSmokeTest 1/0; CLI 1/1 (output 99591C178D902DACD569EAA992B72A25FA2AC3156BB87C47B9F5E6066B4A7F93);
        // independent verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.
        // 2026-12-15: "Disable telemetry" extended on the same 13.13.0 APK. The app does use Mixpanel 8.9.0
        // (MixpanelAPI built from the "mixpanel.token" config, used by its tracker hub and the uncaught
        // exception handler): hasOptedOutTracking() answers true, found as the only ()Z caller of the opt-out
        // reader with the library log "Cannot read opt out flag from sharedPreferences." + "opt_out_". Nielsen
        // DCR: the app's wrapper (found as the constructor outside com.nielsen that builds
        // com.nielsen.app.sdk.AppSdk) returns before building the AppSdk, and its five AppSdk users (loadMetadata,
        // play, progress, stop, end) return at once. The tracker hub itself (bookmark resume points) is untouched.
        // YouSeeSmokeTest, FingerprintProbe (2 OK-unique), CLI without -f and the full stock-vs-patched comparison (14 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "13.13.0 (build 22073)", versionCode = 130130000))
    )

    // Verified 2026-11-08 against dk.ekstrabladet.breakingnews 2026.09.20 (versionCode 90318107,
    // Google Play arm64-v8a split set merged with APKEditor; launcher label "Ekstra Bladet";
    // signer CN=Spoiled Milk, cert SHA-256 7a866b4e...80d2). Native Kotlin app, 67k methods.
    // No ad SDK: there is no ad-unit string, the app code never references a public ad API, and
    // the bundled Google Mobile Ads classes are only the manifest entry points. Telemetry is
    // Firebase Crashlytics (plus the Sessions component) and the JPPol Snowplow tracker that sends
    // button, screen, WebView and media events to c.ekstrabladet.dk; there is no Analytics,
    // AppsFlyer, Adjust, Branch, Amplitude or Mixpanel. "Disable telemetry" sets the five
    // Firebase/ad-ID manifest switches, removes the Crashlytics component and makes the Snowplow
    // tracker's single emit method return at once; Pushwoosh's Firebase Messaging services are
    // untouched. Smoke test and CLI without -f pass; not run on a device.
    val COMPATIBILITY_EKSTRABLADET = Compatibility(
        name = "Ekstra Bladet",
        packageName = "dk.ekstrabladet.breakingnews",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // EB red.
        signatures = setOf("7a866b4e501bae03df60687e1c574d041061fc01e40e7e077ac6e85849e580d2"), // CN=Spoiled Milk
        targets = listOf(AppTarget(version = "2026.09.20", versionCode = 90318107))
    )

    // Verified 2026-11-08 against dk.nordjyske.reader 8.0.17 (versionCode 2012312510, Google Play
    // arm64-v8a split set merged with APKEditor; launcher label "Nordjyske"; signer
    // O=NORDJYSKE Medier A/S, cert SHA-256 485110a9...da31). PugPig Bolt reader app, 260k methods.
    // Ads are served by PugPig's GoogleMobileAds module (Google Ad Manager): adViewForId builds and
    // loads an AdManagerAdView, presentInterstitialAdViewForId loads AdManagerInterstitialAd and
    // registerWebAdView wires the WebView bridge. "Disable ads" returns null from adViewForId (the
    // module's own pre-sdkReady path) and returns early from the other two plus destroyAdView, which
    // would otherwise cast the null view. The SDK stays initialised; nothing calls a load.
    // "Disable telemetry" sets the Firebase/ad-ID manifest switches and makes PugPig's
    // AnalyticsDispatcher sendEvent/setScreen/setUserInfo return at once, which drops Firebase,
    // Mixpanel, Facebook and the publisher's endpoint at one choke point; OneSignal push is
    // untouched. "Unlock articles" forces Story.isEntitled() true, which is the gate behind every
    // paywall manager (isLocked() is !isEntitled()). Runtime-verified 2026-11-08 on the emulator
    // with the signed stock control: stock opens the subscription screen ("Du skal have et
    // abonnement...") while the patched build renders the full article. The website still uses
    // Poool and stays paywalled; only the app's story JSON is unlocked. Smoke test and CLI without
    // -f pass.
    // 2026-11-08: the Firebase switches (Analytics, ad ID, Crashlytics, Sessions; the four PugPig
    // apps bundle no Performance) moved from the manifest to the bytecode (shared
    // forceFirebaseManifestSwitches), so the resource table is no longer re-encoded (Fyens, Stiften
    // and JydskeVestkysten had id/imageView+imageview and webView+webview renamed to type_0x...).
    // Smoke-tested on all four APKs only; no CLI run or device run since.
    val COMPATIBILITY_NORDJYSKE = Compatibility(
        name = "Nordjyske",
        packageName = "dk.nordjyske.reader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE20110, // The launcher foreground's red.
        signatures = setOf("485110a9940f451d9e5e03f82f471e79dbfcfcb0d0bf71e8ddbb31d6a8daea31"), // O=NORDJYSKE Medier A/S
        // 2026-12-18: updated to 8.0.21 (2012312511, Play arm64-v8a, same signer). NordjyskeSmokeTest, CLI without -f
        // and the full stock-vs-patched comparison verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "8.0.21", versionCode = 2012312511))
    )

    // Verified 2026-11-08 against dk.jyllandsposten.jp 2026.09.24 (versionCode 90322937, Google Play
    // arm64-v8a split set merged with APKEditor; launcher label "Jyllands Posten"; signer
    // CN=Rune Lippert, O=Jyllands-Posten, cert SHA-256 ceca81c9...15d0). Shared JP/Politikens
    // platform, 92k methods. Telemetry: Gemius audience (BaseEvent/NetpanelEvent/AudienceEvent
    // sendEvent), the JPPol Snowplow tracker (endpoint https://c.jyllands-posten.dk; the wrapper is
    // found by that string and its tracker emits through one void (payload) method) and Firebase
    // Crashlytics. "Disable telemetry" no-ops the three Gemius senders and the Snowplow tracker and
    // sets six Firebase manifest switches. "Disable ads" installs the webviewads extension's
    // blocking client on the article WebView: page content, consent and the paywall are untouched,
    // only ad/tracking hosts get an empty response. Smoke tests and CLI without -f pass; not run on
    // a device.
    // 2026-11-08: the Firebase switches moved from the manifest to the bytecode (shared
    // forceFirebaseManifestSwitches), so the resource table is no longer re-encoded
    // (xml/allowed_media_library_callers had been renamed). The dex has no Firebase Analytics or
    // Performance, so only the Crashlytics arbiter getter and the Sessions override are forced.
    // Smoke-tested only; no CLI run or device run since.
    // 2026-11-11: updated to 2026.10.15 (versionCode 90353255; Play arm64 build via gplaydl, same
    // signer); JyllandspostenSmokeTest passes. Two anchors widened: the article WebView is now an app
    // subclass of android.webkit.WebView (Disable ads accepts the framework class or a direct subclass),
    // and the Snowplow wrapper has three app-typed fields (the tracker is the one the wrapper
    // instantiates itself).
    // 2026-11-11: fixed "Disable ads" replacing the app's own WebViewClient. The wrapper's configure
    // callback sets a WebViewClientCompat (link routing, page callbacks, its own
    // shouldInterceptRequest, renderer-crash handling) before the injected AdBlock.install, which used
    // to overwrite it. install() now reads the client back (API 26+) and wraps it in a client that
    // forwards every WebViewClient callback and only answers ad/tracking hosts itself; below API 26
    // it still replaces the client. The configure callback also calls MobileAds.registerWebView, whose
    // GMA client wraps whatever client it finds, so the two chain. Extension unit tests, smoke test and
    // CLI without -f pass; not run on a device.
    val COMPATIBILITY_JYLLANDSPOSTEN = Compatibility(
        name = "Jyllands Posten",
        packageName = "dk.jyllandsposten.jp",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC8102E, // JP red.
        signatures = setOf("ceca81c9c7ab3bd9327c1a33189d3511910f2e1191a97d8aebcb9c7a71d415d0"), // CN=Rune Lippert, O=Jyllands-Posten
        // 2026-12-16: Disable telemetry's Snowplow hook moved one level down. The SDK's automatic screen-view,
        // lifecycle, install, crash and diagnostic observers call the tracker's track(Event): UUID directly and
        // bypassed the old wrapper-controller no-op; that tracker method (reached from the controller's only
        // UUID-returning call) now returns null at once, as stock does while paused, and the controller is stock
        // again. Same held 2026.10.15 APK and signer. JyllandspostenSmokeTest PASS; no Fingerprint declarations (anchors
        // are the endpoint string and call shape, matcher N/A). CLI without -f and the full stock-vs-patched
        // comparison (6 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-18: updated to 2026.11.20 (90405314, Play arm64-v8a, same signer). The app now bundles the
        // next-gen GMA SDK (never initialised by app code), whose own WebView setup matched the Disable ads wrapper
        // scan, so the scan skips ads_mobile_sdk/. JyllandspostenSmokeTest, CLI without -f and the full
        // stock-vs-patched comparison (7 methods: 6 telemetry + the wrapper hook) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2026.11.20", versionCode = 90405314))
    )

    // Verified 2026-11-08 against dk.pol.news 4.1.4 (versionCode 300, Google Play arm64-v8a split set
    // merged with APKEditor; launcher label "Politiken"; the Play app-signing key, CN=Android,
    // O=Google Inc., cert SHA-256 a197b596...52e9). Shared JP/Politikens platform, 88k methods.
    // Telemetry: the Gemius audience senders plus Firebase Analytics/Crashlytics; "Disable
    // telemetry" no-ops the Gemius events, empties AnalyticsConnectorRegistrar and sets six
    // Firebase manifest switches. There is no Snowplow. "Disable ads" adds a blocking
    // shouldInterceptRequest to the app's WebViewClient, so only ad/tracking hosts get an empty
    // response; every other callback still runs. Smoke tests and CLI without -f pass; not run on a
    // device.
    // 2026-11-11: updated to 4.1.5 (versionCode 301; Play arm64 build via gplaydl, same Play
    // app-signing key); anchors unchanged; PolnewsSmokeTest passes.
    val COMPATIBILITY_POLNEWS = Compatibility(
        name = "Politiken",
        packageName = "dk.pol.news",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // Politiken red.
        signatures = setOf("a197b59666f5df008b5c089e295a75f3851f3376de119e5918522f4fb70d52e9"), // Play app-signing key
        // 2026-12-18: updated to 4.1.6 (302, Play arm64-v8a, same Play app-signing key). PolnewsSmokeTest, CLI
        // without -f and the full stock-vs-patched comparison verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.1.6", versionCode = 302))
    )

    // Verified 2026-11-08 against com.mecom.Berlingske 4.5.8 (versionCode 117085, Google Play split
    // set merged with APKEditor; launcher label "Berlingske"; signer O=Berlingske Media AS, cert
    // SHA-256 80d91716...ed92). Small native news app, 31k methods, no ad SDK. Its only telemetry is
    // Firebase Analytics (the public class is R8-shrunk to logEvent/setUserProperty/setCurrentScreen)
    // plus Crashlytics; "Disable telemetry" no-ops those three event methods and sets six Firebase
    // manifest switches while leaving the components registered - the app calls
    // FirebaseAnalytics.getInstance from a wrapper, so removing the component would fail. The app
    // is a WebWrapper: articles load in WrapperActivity's WebView, so "Disable ads" adds the
    // blocking shouldInterceptRequest to WrapperActivity$a (a WebViewClientCompat) and the
    // website's ad/tracking hosts get an empty response; every other callback still runs. The
    // article paywall is server-side. Smoke tests and CLI without -f pass; not run on a device.
    // 2026-11-11: checked against the Jyllands-Posten client-replacement bug in the webviewads
    // extension. Not affected: this patch never calls AdBlock.install; it adds the override to the
    // app's own client and uses only isAdUrl/emptyResponse. BerlingskeSmokeTest and CLI without -f
    // pass with the updated extension.
    val COMPATIBILITY_BERLINGSKE = Compatibility(
        name = "Berlingske",
        packageName = "com.mecom.Berlingske",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x002B5C, // Berlingske blue.
        signatures = setOf("80d91716e88298892a4d34076ae3562ac9e2212e08048d09dbfeca2c26a6ed92"), // O=Berlingske Media AS
        targets = listOf(AppTarget(version = "4.5.8", versionCode = 117085))
    )

    // Added 2026-11-08. Same binary as Berlingske: 4.5.8 (versionCode 117085), the same
    // dk.berlingske.webwrapper
    // classes, the same 30,851-method dex and the same Berlingske Media AS signer
    // (80d91716...ed92); only the package and launcher label ("B.T.") differ. COMPATIBILITY_BT and
    // COMPATIBILITY_BERLINGSKE therefore share the same patch code. Smoke-tested on both APKs; not
    // run on a device.
    val COMPATIBILITY_BT = Compatibility(
        name = "B.T.",
        packageName = "com.mecom.bt",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE30613, // B.T. red.
        signatures = setOf("80d91716e88298892a4d34076ae3562ac9e2212e08048d09dbfeca2c26a6ed92"), // O=Berlingske Media AS
        targets = listOf(AppTarget(version = "4.5.8", versionCode = 117085))
    )

    // Verified 2026-11-08 against dk.fyensstifts.areader 15.32 (versionCode 2012312710, Google Play
    // arm64-v8a split set merged with APKEditor; launcher label "Fyens Stiftstidende"; Play
    // app-signing key d2a6e458...d518). PugPig Bolt reader, same platform as Nordjyske, so the
    // Nordjyske "Disable ads", "Disable telemetry" and "Unlock articles" patches apply unchanged.
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_FYENS = Compatibility(
        name = "Fyens Stiftstidende",
        packageName = "dk.fyensstifts.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // Fyens red.
        signatures = setOf("d2a6e4587a311a6f83d6531fed0e6e4616c4b1e345859f84b9a41bd99e94d518"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    // Verified 2026-11-08 against dk.aasmain.areader 15.32 (versionCode 2012312710, Google Play
    // arm64-v8a split set merged with APKEditor; launcher label "Århus Stiftstidende"; Play
    // app-signing key c0fc4e51...f459). PugPig Bolt reader, same platform as Nordjyske; the same
    // three patches apply. Smoke-tested; not run on a device.
    val COMPATIBILITY_STIFTEN = Compatibility(
        name = "Århus Stiftstidende",
        packageName = "dk.aasmain.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00539B, // Stiften blue.
        signatures = setOf("c0fc4e51454de69c159dd0e58693cee896ead3fcda6d588b2178d936ce4ef459"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    // Verified 2026-11-08 against dk.jydskevestkystenmain.areader 15.32 (versionCode 2012312710,
    // Google Play arm64-v8a split set merged with APKEditor; launcher label "JydskeVestkysten";
    // Play app-signing key 0502eeee...e23c). PugPig Bolt reader, same platform as Nordjyske; the
    // same three patches apply. Smoke-tested; not run on a device.
    val COMPATIBILITY_JYDSKEVESTKYSTEN = Compatibility(
        name = "JydskeVestkysten",
        packageName = "dk.jydskevestkystenmain.areader",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // JV red.
        signatures = setOf("0502eeeedc11af996b8beed4a4aae0bb9f0ab43b7327b4d59425add358b1e23c"), // Play app-signing key
        targets = listOf(AppTarget(version = "15.32", versionCode = 2012312710))
    )

    // Verified 2026-11-08 against dk.tv2.nyhedscenter 2026.10-10188:RELEASE (versionCode 10188,
    // Google Play arm64-v8a split set merged with APKEditor; signer CN=Bjarne Lundgren, OU=Digital,
    // O=TV 2, cert SHA-256 ed472cfc...e819). Native Kotlin app.
    //   - Disable ads: Google Ad Manager is the only network that serves. Banners load through
    //     AdManagerAdView.loadAd (the app's Le fa; helper), native slots through AdLoader and
    //     full-screen slots through InterstitialAd.load; Prebid Mobile only supplies bids, and the
    //     bundled Gemius AdOcean SDK is never instantiated (no BillboardAd/FullScreenAd callers,
    //     no layout). Every GMA load entry point is neutered through the shared GMA_LOAD_HOOKS.
    //     MobileAds.initialize is left alone: NyhedscenterApplication.onCreate calls it and the SDK
    //     statics keep working.
    //   - Disable telemetry: Chartbeat Tracker.setupTracker (both overloads) is no-oped, and the
    //     Bugsnag start call inside BugsnagContentProvider.onCreate is replaced with nop.
    // Updated 2026-11-13 to 2026.11-10189:RELEASE (versionCode 10189), same signer; the patches
    // applied unchanged (smoke test + CLI patch without -f).
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_TV2NYHEDER = Compatibility(
        name = "TV 2 Nyheder",
        packageName = "dk.tv2.nyhedscenter",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // TV 2 red.
        signatures = setOf("ed472cfc59a2e354adafd9198e72ab1ada44ce088d77c5d0b58fbe8c233ee819"), // O=TV 2
        // 2026-12-07: updated to 2026.12-10190:RELEASE (10190, Play arm64-v8a, same signer). Tv2NyhederSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-13: updated to 2026.12.1-10191:RELEASE (10191, Play arm64 split set merged, same signer). Bugsnag is now
        // started from NyhedscenterApplication.onCreate (the provider no longer starts it) and MainActivity reads the client,
        // so Disable telemetry keeps the client and makes Bugsnag's single HTTP delivery (DefaultDelivery.deliver) return
        // DELIVERED without a request. Tv2NyhederSmokeTest PASS; no Fingerprint declarations (matcher N/A); CLI 2.7.0 without
        // -f with --validate applied both patches; full comparison (15 intended methods) and semantic review PASS. Runtime NOT_RUN.
        // 2026-12-16: Chartbeat was not the only analytics SDK. Disable telemetry now also no-ops the Gemius audience
        // events (shared helper; NyhedscenterApplication starts Gemius and the app sends AudienceEvents) and forces
        // Adobe's setPrivacyStatus (found by its own log text) to OPT_OUT, so Analytics, Media, Identity and Campaign
        // Classic stop sending. Disable ads also drops IMA video prerolls: in media3's createMediaSource (found by its
        // two "Playing media without ads" logs) the ads-loader provider reads as null, so the content plays alone; no
        // server-side ad insertion is used. Airship push analytics, the Datadog stub and the review prompt stay.
        // Same held 10191 APK and signer. Tv2NyhederSmokeTest PASS; real probe OK-unique for both new fingerprints (the
        // 2026-12-13 probe "FAIL" only meant the package had no Fingerprint declarations). CLI without -f and the full
        // stock-vs-patched comparison (20 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.
        // 2026-12-20 (2026.12.1-10191, no target change): new Turn off video autoplay: the PlayerConfiguration
        // constructor (toString "PlayerConfiguration(articleUrl=", (String, Z x5)) stores isAutoPlay AND isFullScreen,
        // so inline players wait for a tap (a stock path for autoplayDisabled articles) and full-screen playback still
        // starts. Smoke test, real matcher (new fingerprints OK-unique) and CLI apply without -f (bundle a9be8723)
        // and a stock-vs-patched comparison pass.
        // Runtime NOT_RUN: both builds stop at the TV 2 login wall (no test sign-ins); patched launches without a
        // crash.
        targets = listOf(AppTarget(version = "2026.12.1-10191:RELEASE", versionCode = 10191))
    )

    // Verified 2026-11-08 against dk.tv2.tv2play 2026.10-1 (versionCode 90851, Google Play
    // arm64-v8a split set merged with APKEditor; signer CN=Bjarne Lundgren, OU=Digital, O=TV 2,
    // cert SHA-256 ed472cfc...e819 - the same key as TV 2 Nyheder). Native Kotlin app.
    //   - Disable telemetry: Google Analytics for Firebase (the full measurement SDK is bundled) is
    //     switched off through the manifest switches. Bugsnag stays on: this app builds the Client
    //     inline in PlayApplication.onCreate, so there is no start call to drop (unlike TV 2
    //     Nyheder). Firebase Messaging (push) is left alone.
    //   - No billing client: the subscription is a TV 2 account state, so there is nothing for
    //     Enable Premium to hook. (The 2026-11-08 "no ads" finding missed the player library's
    //     client-side IMA prerolls; see 2026-12-15 below.)
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_TV2PLAY = Compatibility(
        name = "TV 2 Play",
        packageName = "dk.tv2.tv2play",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613, // TV 2 red.
        signatures = setOf("ed472cfc59a2e354adafd9198e72ab1ada44ce088d77c5d0b58fbe8c233ee819"), // O=TV 2
        // 2026-11-22: updated to 2026.11 (versionCode 90852, Play arm64, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 1-method whole-APK diff done; not run on a device.
        // 2026-11-28: updated to 2026.12 (90853), Play, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.
        // 2026-12-15 (same 2026.12 APK, signer checked): added Disable ads (ImaAdStreamController.verify: the ad URL
        // isBlank checks answer true, so client-side IMA ad breaks end through the app's empty-ad path; "Dai"/Yospace
        // live paths stock, so ads stitched into live channels remain) and Disable rating prompts
        // (InAppReviewHelper.requestReview); Disable telemetry now also stops Adobe (trackState/trackAction/
        // lifecycleStart, AdobeMediaTrackerWrapper; push registration kept), the Nielsen wrapper and NPAW (initNpaw,
        // feature-flag NpawPlugin components). Anchors are kept dk.tv2 class/method names plus SDK call filters.
        // Tv2PlaySmokeTest, FingerprintProbe (4 OK-unique), CLI without -f and the full stock-vs-patched comparison
        // (23 methods changed, all intended; resources unchanged, the manifest edit is the existing telemetry
        // meta-data) verified; runtime NOT_RUN.
        // 2026-12-18: updated to 2026.12-1 (90854, Play arm64-v8a, same signer). Tv2PlaySmokeTest, CLI without -f
        // and the full stock-vs-patched comparison verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2026.12-1", versionCode = 90854))
    )

    // Verified 2026-11-08 against dk.tdc.blockbuster.nordic 7.1.27 (versionCode 610000900, Google
    // Play arm64-v8a split set merged with APKEditor; signer O=Visualized, cert SHA-256
    // a0b7ba54...a4e7). React Native (SF Anytime player modules bundled).
    //   - Disable telemetry: @react-native-firebase/analytics (the JS consent flow can re-enable
    //     collection, so the native module's setAnalyticsCollectionEnabled argument is pinned to
    //     Boolean.FALSE) plus the Sentry RN SDK, whose every SentryAndroid.init overload returns at
    //     once. Firebase auto-init of Sentry is already off in the stock manifest. Firebase
    //     Messaging, the Play Billing purchase flow and the player are untouched.
    //   - No ads: the only play-services-ads classes are the advertising-ID client; rentals and
    //     subscriptions are Play Billing + SF Anytime account state, so no client-side premium gate.
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_BLOCKBUSTER = Compatibility(
        name = "Blockbuster",
        packageName = "dk.tdc.blockbuster.nordic",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0057B8, // Blockbuster blue.
        signatures = setOf("a0b7ba546cc4a358aaf11d1055523c98d90b2e09d326c620864e8f34e25ae4e7"), // O=Visualized
        // 2026-12-17: updated to version 7.1.29 (versionCode 639954290, same O=Visualized signer). 7.1.29 ships no Sentry SDK (no io.sentry
        // classes, native libraries or JS bundle references), so Disable telemetry dropped its SentryAndroid.init step; the smoke test now asserts
        // Sentry is absent. BlockbusterSmokeTest PASS, FingerprintProbe 1/1 OK-unique, CLI 2.7.0 without -f applied Disable telemetry; full
        // comparison: 1 method changed (setAnalyticsCollectionEnabled forced false), manifest gains the Firebase switches, aapt2 resource dump
        // unchanged. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "7.1.29", versionCode = 639954290))
    )

    // Verified 2026-11-08 against com.nordiskfilmplus.android 1.5.4 (versionCode 1050401, Google
    // Play arm64-v8a split set merged with APKEditor; Play app-signing key cc9acc7c...8c0e).
    // Native Kotlin app on the Red Bee Enigma player.
    //   - Disable telemetry: Sentry is bundled with R8-minified internals, but the auto-init
    //     provider keeps its library name and both start paths (SentryInitProvider.onCreate and
    //     MobileNFApplication.onCreate) call the same static init. The patch locates that method
    //     through the provider and makes it return at once, and sets io.sentry.auto-init=false plus
    //     the Firebase switches. Firebase Messaging (push) is untouched.
    //   - No ads and no billing client: the subscription is an account state, so there is nothing
    //     for Disable ads or Enable Premium to hook.
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_NORDISKFILMPLUS = Compatibility(
        name = "Nordisk Film+",
        packageName = "com.nordiskfilmplus.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0B1F3A, // Nordisk Film+ navy.
        signatures = setOf("cc9acc7c3e4532a5a231d831d820517a7b89e70c4875f86199e5b971167f8c0e"), // Play app-signing key
        targets = listOf(AppTarget(version = "1.5.4", versionCode = 1050401))
    )

    // Verified 2026-11-08 against com.canaldigital.go 6.2.1.0 (versionCode 1000006031, Google Play
    // arm64-v8a split set merged with APKEditor; signer CN=Kristian Hesthaug, O=Canal Digital AS,
    // cert SHA-256 2497860f...0d39d). React Native TV app.
    //   - Disable telemetry: @react-native-firebase/analytics, shipped enabled by the stock
    //     manifest. The native module's setAnalyticsCollectionEnabled argument is pinned to
    //     Boolean.FALSE and the Firebase switches are set. Firebase Messaging (push) is untouched.
    //   - No ads and no billing client: the subscription is an Allente account state. The bundled
    //     Play Integrity API is only used by the Firebase Auth phone sign-in flow
    //     (s7.b.a(FirebaseAuth, ...)), not as an anti-tamper check on the app signature.
    // Smoke-tested; not run on a device.
    val COMPATIBILITY_ALLENTE = Compatibility(
        name = "Allente",
        packageName = "com.canaldigital.go",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0096D6, // Allente blue.
        signatures = setOf("2497860f6d690d0178f76d9ee637c9ae7a38e03c7dd790fd8645850c74d0d39d"), // O=Canal Digital AS
        // 2026-11-28: updated to 6.3.0.0 (1000006076), Play arm64-v8a split set as before, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.
        // 2026-12-15: "Disable telemetry" extended on the same 6.3.0.0 APK: New Relic (with session replay) is
        // started only from JS through the RN bridge Lcom/NewRelic/NRMModularAgentModule;->startAgent (kept
        // library name; its impl is the only NewRelic.start caller), which now returns at once; the bridge's
        // other methods call New Relic's static API, which was checked to tolerate an agent that never started.
        // ReactNativeFirebasePerfModule.setPerformanceCollectionEnabled is pinned to FALSE like the analytics
        // switch. AllenteSmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (3 methods changed, resources unchanged; the manifest delta is the existing telemetry manifest patch) verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "6.3.0.0", versionCode = 1000006076))
    )

    // Verified 2026-11-03 against com.gkfriend.gpsmapcameraeditor 1.0.31 (versionCode 89, Google
    // Play arm64-v8a split set merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc.,
    // cert SHA-256 ad0e1988...8d37 - the Play app-signing key, confirmed by Play and APKPure only).
    // Kotlin app whose own classes keep their names (a keep rule; only R8's synthetic lambdas get
    // letters), so the anchors are those kept names plus PairIP's library API (GitHub issue #118).
    //   - Disable license check: PairIP is the licence-check wrapper only (Application subclass,
    //     LicenseActivity, CHECK_LICENSE; no VMRunner, SignatureCheck or libpairipcore), so
    //     LicenseClient.checkLicense(Context) returns at its entry.
    //   - Disable ads: Google Mobile Ads only (the other networks are mediation adapters). The
    //     canShowAds() gate of AdManager and AppOpenAdManager answers false, the app's own
    //     subscriber/no-consent path: no MobileAds.initialize, no loads, banner containers empty
    //     or GONE, and the rewarded "Advanced search" step reports "Ad failed" at once. The shared
    //     GMA load hooks are neutered as a backstop. The splash waits on no ad.
    //   - Enable Premium: SubscriptionManager.isSubscribed() answers true; every gate reads it
    //     (the Remote Config customize / photo EXIF switches are ANDed with it). The daily
    //     place-search limit applies to subscribers too and is not touched.
    //   - Spoof signature: the Play certificate is injected for every getPackageInfo call, so the
    //     Places SDK and Firebase send the original X-Android-Cert. The Google Maps tiles are
    //     authorised inside Google Play services, not in the app dex, so the re-signed map stays
    //     blank ("Authorization failure", emulator 2026-11-03); place search works. Emulator 2026-11-03 (stock vs patched): the PairIP licence screen is gone, no premium locks, no crash; with GmsCore support the map renders through MicroG RE.
    //   - GmsCore support (added 2026-11-03, opt-in, pulls in Spoof signature): the shared builder
    //     with the MicroG RE check at the start of SplashActivity.onCreate (the manifest
    //     MAIN/LAUNCHER class). The Maps module then loads from MicroG RE, which draws its own map
    //     without Google's key check. No clone option (the Places key is tied to the package).
    // GpsMapCameraSmokeTest asserts every hook.
    // 2026-11-12: updated to version 1.0.32 (versionCode 90; same signer). All four fingerprints are
    // OK-unique on the real matcher; bytecode only, the emulator checks above were run on 1.0.31.
    // 2026-11-25: updated to version 1.0.34 (versionCode 92; Play arm64-v8a, same signer). The five
    // anchor methods (both canShowAds, isSubscribed, LicenseClient.checkLicense, SplashActivity.onCreate)
    // were diffed against 1.0.32 with dexindex: same kept names and shape, only obfuscated or synthetic
    // references inside them changed. GpsMapCameraSmokeTest passes; bytecode only, no runtime check.
    val COMPATIBILITY_GPSMAPCAMERA = Compatibility(
        name = "GPS Map Camera Editor",
        packageName = "com.gkfriend.gpsmapcameraeditor",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3FA9E0,
        signatures = setOf("ad0e198835238d37a5519b4cc50173c2a28a556b8806c3ab963fcbd516238d37"),
        // 2026-12-11: updated to 1.0.35 (93, Play arm64, same signer). GpsMapCameraSmokeTest 1/0;
        // CLI 2.1.1 without -f applied all five (output BB295B935256FB7163380BB6296FB6F73721AB3CEEB969F1B69A3856FE194CD5);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "1.0.35", versionCode = 93))
    )

    // 2026-11-13: new app, ported from bearinmindcat/morphe-patches (GPL-3.0) commit 5f79152
    // (v2.9.6), the ten Samsung Keyboard patches plus their dependency patches (system access,
    // Android 13 Java calls, language downloads, SPR icons, One UI member shims). Verified here on
    // 5.9.40.75 (versionCode 594075300, APKMirror arm64-v8a nodpi build; signer CN=Samsung Cert,
    // O=Samsung Corporation, cert SHA-256 34df0e7a...900a42, accepted by the owner 2026-11-13):
    // every patch applies on the real matcher and SamsungKeyboardSmokeTest asserts the emitted
    // bytecode. Anchors are Android/Samsung framework calls (Settings, Context, sem* members,
    // SemCscFeature), the kept HoneyBoardService and ScpmReceiver classes, and log/error strings
    // the keyboard prints (e.g. "Tracker is not initialized, status : ", "getGifCp ",
    // "certification failed"), never R8 names. Runtime NOT_RUN. Risk: the extension's 47 stand-ins
    // for One UI classes and the sem* shims are version-specific (names and signatures this build
    // uses), so a newer keyboard can pass the patcher and still fail only at runtime on a non-One UI ROM.
    // 2026-11-13: five feature patches added on 5.9.40.75 (Bigger clipboard history, Clipboard columns,
    // Swipe cursor control, One-handed keyboard, Restore key vibration). Anchors: the Clip entity
    // getters + ArrayList.get in the clipboard enforcer (cap = the int static it reads from another
    // class, set in that class's <clinit>), ClipboardViewModel.getColCount, the floating-feature keys
    // SEC_FLOATING_FEATURE_SIP_SUPPORT_CURSOR_CONTROL / ..._COMMON_CONFIG_ONEHAND_MODE_POLICY in one
    // <clinit> (first boolean store after each key forced true) and the "vib is off" gate (its flag
    // field's store in the same <clinit>). All FingerprintProbe OK-unique; SamsungKeyboardSmokeTest
    // asserts the emitted bytecode. Runtime NOT_RUN.
    // 2026-11-13: two opt-in patches added on 5.9.40.75 (Toolbar item count, Autofill in any field).
    // Anchors: the toolbar cap is the public final ()I with a packed-switch and the literals 8/4/7,
    // cross-checked against the saved-toolbar loader ("loadUserSet" + "edit_toolbar": it holds a field
    // typed as the cap's class and calls the cap by name through an interface); every 7/8 constant in it
    // becomes the chosen count. The sibling ()I that also answers 8 is the page size of the hidden-items
    // grid (used as an index divisor with 4/8 columns), so it is left alone. Autofill: the
    // InlineSuggestionsResponse callback with the "Cursor is not at first position, skipping suggestions"
    // log; the CharSequence.length() result is zeroed before its if-lez. FingerprintProbe OK-unique.
    // 2026-11-13: crash guard in "Enable non-One UI ROM support" (5.9.40.75): the sticker panel's "download more"
    // click (onClick(View) with the "samsungapps://CategoryList/0000005276" string, FingerprintProbe OK-unique) and any
    // other method building a samsungapps:// link get their try-less Context.startActivity moved to
    // SystemAccess.startActivitySafely (no Galaxy Store -> nothing opens instead of ActivityNotFoundException).
    // 2026-11-14: Patch settings and the Swipe down to dismiss runtime switch added on 5.9.40.75. Anchors, all
    // FingerprintProbe OK-unique by kept class + name + descriptor: HoneyBoardSettingsFragment onCreateOptionsMenu /
    // onOptionsItemSelected ("Patch settings" overflow item), HoneyBoardLayout.onInterceptTouchEvent (swipe from the
    // strip: CandidateTableLayout / CandidateView / ... by class simple name) and HoneyBoardService.onCreate (service
    // fallback). The host's provider authority follows "Change package name" in either patch order. Swipe down to
    // dismiss is ON once the patch is selected (the patch is opt-in). SamsungKeyboardSmokeTest asserts the emitted
    // bytecode and the registry. Runtime NOT_RUN.
    // 2026-11-14 (round 2, stage 1b): nine existing patches became Patch settings features on 5.9.40.75, keeping their
    // Manager names and defaults (the option now only sets which runtime choice starts on): Swipe cursor control,
    // One-handed keyboard, Restore key vibration (their forced flag stores in the features <clinit> go through a (Z)Z
    // value helper; restart), Autofill in any field (the CharSequence length goes through an (I)I helper), Always
    // incognito (row "Always use incognito mode", id samsungkeyboard.always_incognito; gate at index 0 of the incognito
    // check; there is no separate incognito toggle), No GIF tracking (gate at index 0 of the GIPHY pingback sender and
    // the Tenor register), Always use GIPHY and Show GIFs in every region (answers go through Gifs.giphyFirst /
    // noticeLanguage / gifRegion, which ask the switch; the CSC read is restart), and the three number patches as
    // choices of one switch per value (Bigger clipboard history 100/200/500/1000 via Choices.clipboardCap on the cap's
    // <clinit> store, restart; Clipboard columns 1-6 via Choices.clipboardColumns at the start of getColCount; Toolbar
    // item count 8-12 via Choices.toolbarItems on every int return of the cap, restart). The registry holds 24 features
    // (9 switches plus 15 choice entries; one more when the clipboard size option is not a preset). Accepted option
    // values stay as before: toolbar 8-12, clipboard columns 1-6, clipboard size any value >= 1 (a non-preset size gets
    // its own switch, id samsungkeyboard.clipboard_size_<n>, passed to Choices through the cap helper). "Normal"
    // (every switch of a choice off) is the keyboard's own value. The empty-list guard of the clipboard enforcer stays
    // ungated (it only avoids an IndexOutOfBounds).
    // Read-once flags and direct boot: the app is directBootAware, so a read-once flag whose class loads before the
    // first unlock (swipe cursor, one-handed, key vibration, GIF region, clipboard size) keeps its registered default
    // until the keyboard process restarts; the old always-on patches had no switch to ignore, so this is not a
    // regression. Re-patching: a choice the user saved on the Patch settings screen wins over a different Manager
    // option. Not converted, build time only: Disable telemetry, Stop remote updates, Remove internet permission,
    // Change package name, Change app name, Enable non-One UI ROM support.
    // SamsungKeyboardSmokeTest asserts every gate, helper and the registry. Runtime NOT_RUN.
    // 2026-11-14 rule 12 (patcher 2.0.0 and 2.3.0 alike): Change app name decodes res/values/strings.xml, and the
    // patcher's decoder writes its 48 format="float" items (the *_fraction, dead_zone_*, grip_zone* values) back as
    // plain strings. Harmless: the keyboard reads all 48 with getString + parseFloat (or appends them as text), and
    // the text equals what stock getString returned.
    // 2026-11-24 (owner delegated, audit): "Stop remote updates" (drops Samsung policy/blocklist pushes) and "Always use
    // GIPHY" (changes where typed GIF searches go) are now opt-in (default = false): they change behaviour, not only
    // privacy, and no runtime evidence exists. Non-One UI support, Change package name, Change app name and Disable
    // telemetry stay on. Runtime NOT_RUN.
    // 2026-11-25 (GitHub #176): Change package name now carries, on its own, the fixes the renamed keyboard needs on any
    // ROM (shared patch renamedPackageFixesPatch, also a dependency of the non-One UI patch, so that one is unchanged):
    // the clipboard caller allow-list and the two provider Samsung-signer checks (found by their log strings), the
    // dialogs' window type and flags (Window.setType/setFlags through OneUi), the onCreate keyboardCreated hook and the
    // Resources.getIdentifier stock-package retry. Verified on 5.9.40.75 by the smoke test (rename alone, non-One UI
    // off; stock APK asserted to lack them) and a CLI patch without -f. Runtime NOT_RUN.
    // 2026-11-30 (GitHub #199, empty clipboard on One UI 7): on a Galaxy phone the real semclipboard service exists, so
    // Services never created LocalClipboard and nothing fed the renamed keyboard's clipboard history (static analysis:
    // the keyboard's SemClipboardManager listener is empty, copies arrive only through inserts into its
    // RichcontentProvider, and Samsung's service fills the stock authority). The feed and the two self checks moved to
    // the extension's ClipboardHistory (plain Object subclass, so nothing loads the system's SemClipboardManager through
    // LocalClipboard on One UI); OneUi.keyboardCreated starts it under a non-stock package, LocalClipboard still starts
    // it off One UI (one feed per process). Smoke test asserts both calls. Translation (only English) comes from
    // com.samsung.android.intellivoiceservice, most likely refused to a re-signed app: not changed. Runtime NOT_RUN (no
    // One UI device).
    // 2026-12-20: 17 patches added on 5.9.50.48 (595048400), each a Patch settings switch unless noted; smoke tests
    // (SamsungKeyboardHide/Look/ExtrasSmokeTest) and FingerprintProbe (22/22 OK-unique) PASS:
    //   - Hide group: Hide Galaxy AI (SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI reads, the "Galaxy Ai restriction is
    //     null" policy check, AI settings rows and toolbar buttons), Hide Translate and Hide Samsung Pass (toolbar
    //     registration "addBee : "), Hide store links ("getStoreName failed" sticker "+" test, CONTACT_US row), Hide
    //     Bitmoji (CscFeature_Sip_DisableToolbarAppList reads; 5.9.50.48 has no mojitok list check), Hide predictive
    //     text download prompt (NEED_TO_DOWNLOAD_SELECTED_LANGUAGES reads, non-Galaxy only), Hide tips (SmartTipLayout
    //     pop-up), Hide new badges (build-time layouts) and No contacts access (build-time, READ_CONTACTS removed).
    //     Settings rows go through the split row visibility checks (strings landscape_view_type/split_keyboard_land).
    //   - Look group: Frosted glass (HoneyBoardService onCreate/onComputeInsets), Faster backspace ("getRepeatInterval
    //     Time : "), Bigger size range (NORMAL/FLOATING/ONEHAND_HEIGHT tables, named tables only), Faster suggestion
    //     animations (SEC_FLOATING_FEATURE_SIP_CONFIG_CANDIDATE_DURATION_TYPE), Voice input without navigation bar
    //     button (honey_voice_guide_dialog_title guide check), and build-time Pure black theme (3 dark colours) and Key
    //     vibration length (settings_key_tap_feedback slider, custom_vibrate_duration_setting).
    //   - Keyboard Lab (off by default): the build-type flag reads in KeyboardDeveloperOptions.onCreate, its 7 test
    //     pages and the About pages' tap listener answer true while the switch is on, and the listener's
    //     use_developer_options read answers false so six taps reopen the Lab every time (stock ignores taps once
    //     unlocked and the main settings row stayed hidden on the emulator); the Galaxy apps QA server item is hidden.
    //     Not built: split keyboard on phones (device-class flag inside the mode logic), minimized SIP (flag
    //     never read), direct writing (needs an S Pen), emoji shortcut (hardware keyboard only, parked).
    //   CLI 2.7.0 without -f applied all 17 with Patch settings, non-One UI support and Change package name; the full
    //   comparison changed exactly the intended methods and resources (re-applied after the Lab re-entry step: the
    //   listener gains only the helper call). Runtime on morphe-test (x86_64, host GPU, renamed package): typing,
    //   Patch settings, Key vibration length (value saved), READ_CONTACTS gone, Keyboard Lab unlock, re-entry and
    //   switch-off, Pure black (0,0,0 vs 1,1,2 in a same-bundle control) and Hide Translate (button gone vs shown) PASS;
    //   Hide Samsung Pass / Galaxy AI not demonstrable (no such buttons off One UI); Frosted glass not shown on a plain
    //   background; Bigger size range NOT_RUN (the resize keyboard does not appear on the emulator). Not observed: Hide
    //   Bitmoji, tips, store links and the predictive prompt (need One UI apps, tips or Galaxy Store state), Faster
    //   backspace / suggestion animations (timing) and Voice input (no navigation bar keyboard button here).
    //   On by default: Hide predictive text download prompt and Hide new badges; the rest are opt-in.
    // 2026-12-20: Bigger emoji history (the recent emoji store's cap of 40 goes through a Patch settings choice of
    //   80/120/200, default 120; 40 while none is chosen) and opt-in Hide space bar label (the space key's main label
    //   answers INVISIBLE while the switch is on). Smoke tests, the real probe, CLI without -f and the method
    //   comparisons pass. Runtime on morphe-test: with 40 seeded emojis, two new ones gave a saved list of 42 with the
    //   default size and 40 (oldest dropped) with the choice off. Hide space bar label not observed: with one language
    //   the stock space bar is already blank and language packs cannot be downloaded on the emulator; the label view's
    //   binding (KeyLabelViewBindingImpl -> getBindableVisible) calls getVisible() virtually, so the gate is reached.
    //   Known limit: choosing a smaller size later does not shrink a longer list (stock drops one entry per new emoji).
    val COMPATIBILITY_SAMSUNG_KEYBOARD = Compatibility(
        name = "Samsung Keyboard",
        packageName = "com.samsung.android.honeyboard",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3E91FF,
        signatures = setOf("34df0e7a9f1cf1892e45c056b4973cd81ccf148a4050d11aea4ac5a65f900a42"), // CN=Samsung Cert, O=Samsung Corporation
        // 2026-12-10: updated to 5.9.50.48 (595048400; APKMirror arm64-v8a single APK, same signer,
        //   sha256 5e08de32...9814). Five anchors moved: the toolbar cap split into the bl.c.i() /
        //   uk.g.i() delegates (the loader clamps via Math.min), the inline-suggestions callback became
        //   nj0.i.i(Context, List), the sticker store link moved to CurationContentLayout.K (a duplicate
        //   in a31.l.c is also guarded), and the Tenor register code was removed, so "No GIF tracking"
        //   now covers GIPHY only. FingerprintProbe 17/17 OK-unique; SamsungKeyboardSmokeTest 1/0;
        //   CLI 2.1.1 without -f applied 19/19; independent bytecode verification PASS; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "5.9.50.48", versionCode = 595048400))
    )

    // Checked 2026-11-13 against com.piriform.ccleaner 26.16.1 (versionCode 800011534, Google Play
    // arm64-v8a split set merged; signer CN=Piriform Ltd, cert SHA-256 a6b7f6a1...814a). Avast
    // Cleaner codebase, 361k methods; app-owned classes keep readable package names while members
    // use private-use Unicode glyphs, so every hook is anchored on shape and callee.
    //   - Enable Premium: the single no-arg boolean on PremiumServiceImpl that reads the active
    //     flag of AclLicenseInfo in the billing license flow, with 75 call sites (feature gates,
    //     dashboard cards, adviser, the ad service). It returns true now. Play Billing and the
    //     Avast account are untouched; the product type getter only feeds two adviser cards.
    //   - Disable ads: GMA only. BaseAdService and the home feed's AdMobDataSource initialize GMA
    //     and load every format; the MAX/Meta/IronSource/Unity/Vungle/Mintegral/Pangle/InMobi
    //     classes are mediation adapters with no app call sites. areAdsAllowed() is forced false,
    //     MobileAds.initialize and the other MobileAds statics are no-oped (the app calls
    //     setAppVolume, rule 9), and every GMA load entry point returns at once.
    //   - Disable telemetry: Avast tracking2 maps domain events to Firebase events and sends them
    //     through FirebaseTracker, with FirebaseTrackerProxy in front; both plus FirebaseManager
    //     (user properties, Crashlytics keys) are no-oped, every public void FirebaseCrashlytics
    //     method returns at once, and the manifest collection switches are forced off. Burger and
    //     local logging are untouched.
    // Smoke-tested and bytecode-verified; NOT run on a device.
    val COMPATIBILITY_CCLEANER = Compatibility(
        name = "CCleaner",
        packageName = "com.piriform.ccleaner",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D32,
        signatures = setOf("a6b7f6a15459bd7570c1dcfcd74fee577b113ea7b1610169c01de0aa3a6a814a"),
        targets = listOf(AppTarget(version = "26.16.1", versionCode = 800011534))
    )

    // Checked 2026-11-13 against com.actionlauncher.playstore 53.0 (versionCode 53000001, Google
    // Play splits merged; signer cert SHA-256 5f8dbfbe...41a2; Play download). Plus is bought with
    // Play Billing and decided on-device: the purchase mapping (al3_plus, al_plus_ex,
    // al3_plus_and_donate_1, the supporter packs) stores one integer purchase code, and a single
    // () -> boolean answers whether it equals the Plus code 0x10382 (31 feature call sites:
    // Quickbar, Shutters, covers, extra grids, onboarding and settings). "Enable Premium" forces
    // that method true. Billing and the purchase flow are untouched.
    //   - Disable ads: the native ad loads through AdMobAdHandle.d(), the only concrete AdHandle
    //     and the only caller of MobileAds in the app; it returns at once, so nothing requests an
    //     ad and no other MobileAds static can throw (rule 9).
    //   - Disable telemetry: Crashlytics is the only telemetry SDK (the app's logger calls log() and
    //     recordException(), both no-oped) and the manifest switches stop automatic crash/session
    //     collection. The aapt2 string diff against stock is empty (33585 string lines, 0 changed).
    // Smoke-tested and bytecode-verified; NOT run on a device.
    val COMPATIBILITY_ACTIONLAUNCHER = Compatibility(
        name = "Action Launcher",
        packageName = "com.actionlauncher.playstore",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009688,
        signatures = setOf("5f8dbfbee8b6372d3a515ab6f748fa894325ea40568ed6036a55f77cbcab41a2"),
        targets = listOf(AppTarget(version = "53.0", versionCode = 53000001))
    )

    // Checked 2026-11-13 against nextapp.fx 9.1.0.8 (versionCode 9108, single APKPure APK, no splits;
    // signer CN=Tod Liebeck, OU=android.nextapp.com, O=NextApp Inc., cert SHA-256
    // 02f79730...c677). The Play account has not acquired it (paid/region), so the APKPure build is
    // the source; the signer matches the developer's.
    //   - Enable Premium: Plus is a client-side licence check. One (Context) -> boolean method
    //     reads "plus_json" + "plus_signature" from <package>_license SharedPreferences and verifies
    //     the signed payload, with the separate nextapp.fx.rk licence app (signature match) as the
    //     second source; it is forced to true. Play Billing and purchases are untouched.
    //   - No ad SDK and no telemetry SDK: the only billing is Play Billing for Plus, so there is
    //     nothing for Disable ads or Disable telemetry to hook.
    // Smoke-tested and bytecode-verified; NOT run on a device.
    val COMPATIBILITY_FXEXPLORER = Compatibility(
        name = "FX File Explorer",
        packageName = "nextapp.fx",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E7D32,
        signatures = setOf("02f79730223f454ccd108414ec063618b762a4768aedfb64462d8416f417c677"), // O=NextApp, Inc.
        targets = listOf(AppTarget(version = "9.1.0.8", versionCode = 9108))
    )

    // Checked 2026-11-23 against Listonic 9.25.2 (versionCode 240092502; Google Play arm64-v8a split
    // set merged with APKEditor, unsigned). Signer of the original base split: CN=Listonic, cert
    // SHA-256 a466547928e0...a859d9b (agrees between Play and APKPure; there is no published developer
    // certificate to compare it with). Native Kotlin/Compose app, R8; no PairIP, Play Integrity or
    // root checks.
    //   - Disable ads: the app's own ad layer is Listonic's AdCompanion library
    //     (com.listonic.adcompanion.*, class names kept). AdCompanion.getLocks() holds a lock set;
    //     ListonicApplication.onCreate engages the PREMIUM lock (and REWARDED), and a collector
    //     releases PREMIUM only when RevenueCat reports no premium. While PREMIUM is held every ad
    //     type is filtered out of the display, fullscreen and text-ad paths. The release method is
    //     found by its shape (non-static (L)V that tests Set.contains with if-nez, then logs the
    //     lock event through AdCompanion.logEvent$AdCompanion_core) and returns at once, so the
    //     startup lock stays; the engage method is left alone. The PREMIUM lock blocks every ad type, rewarded ones included (the REWARDED lock blocks every format except REWARDED), so a "watch an ad to earn" offer (the RewardedAdOffer composable) may still show but its ad never loads.
    //     AdProviderRegistry.initializeEager (kept name) only warms provider init up in launched
    //     coroutines (AppLovin MAX, next-gen Google Mobile Ads, Amazon APS); every real load calls
    //     AdProviderCore.ensureInitialized itself, so skipping it hangs nothing and no ad SDK or
    //     its network traffic starts. The AppConfiguration constructor (toString holds
    //     "AppConfiguration(theme=") gets isAdsEnabled forced to false: the only reader feeds the
    //     BottomAdBanner composable's "hidden" flag, so the bottom banner slot is not reserved.
    //   - Enable Premium: not shipped. Entitlement is RevenueCat CustomerInfo cached in DataStore,
    //     which RevenueCat validates against its server, so the gate is server-side.
    //   - Disable telemetry (2026-11-24): no manifest edit (rule 12), the values are forced in the SDKs:
    //     Firebase Analytics (deactivated, adid off), Crashlytics, Sessions and Performance through the
    //     shared helper; the TikTok Business SDK wrapper (start, beginTracking, track, setConsent);
    //     the AdShift attribution wrapper (initialize, start, stop, handleAppLinkIntent; the device id
    //     reads null, which its one caller checks; the app's deep-link callback is a no-op default, so
    //     app links still open normally); Microsoft Clarity (both initialize overloads return FALSE,
    //     sendCustomEvent false, setCurrentScreenName FALSE); Gemius (GemiusSdk.init,
    //     AudienceEvent.sendEvent); Facebook SDK auto-logged events and advertiser id off (it stays for
    //     login). Anchors: kept app wrapper and library class names plus the Firebase key strings.
    //     Deliberately left: push (Firebase Messaging), consent/UMP, RevenueCat purchases, the AdShift
    //     ActivityTrackerInitializer (androidx.startup entry; only tracks the current activity locally,
    //     no traffic once AdShift is never initialised) and PromotionsEventWorker (first-party promotion
    //     view/click events posted to Listonic's own API; its Result type is obfuscated, so not hooked).
    // Smoke-tested and bytecode-verified; NOT run on a device.
    // 2026-12-20 (9.27.1): added Disable rating prompts, Disable update prompts, Disable in-app messages, Hide partner
    // offers, Hide Premium offers, Hide Premium buttons / Broccoli coins / Assistant suggestions (opt-in), Remove
    // unneeded permissions, Remove location access (opt-in); Disable ads now also skips ConsentFlowManager.showIfNeeded
    // (the ad-partner consent form). ListonicSmokeTest PASS; FingerprintProbe 32/34 OK-unique (the 2 others are
    // intentional multi-matches read with matchAll). CLI 2.7.0 without -f + full comparison: exactly the target methods,
    // 15 permission entries removed. Runtime on morphe-test (all opt-ins on): no ad-partner consent form, no Buy premium
    // button or coin counter, the 13 permissions gone, list created, no crash through onboarding and the item picker.
    val COMPATIBILITY_LISTONIC = Compatibility(
        name = "Listonic",
        packageName = "com.l",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE8472C,
        signatures = setOf("a466547928e013613e4d99bb06743c45a45bc4dfdeb51aee8974e9d99a859d9b"), // CN=Listonic
        // 2026-12-07: updated to 9.26.0 (240092600, Play arm64-v8a, same signer). AdProviderRegistry.initializeEager is optional now; the lock/banner hooks still block ads. ListonicSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-11: updated to 9.26.1 (240092601, Play arm64-v8a, same signer). ListonicSmokeTest 1/0;
        // CLI 2.1.1 without -f applied both (output F4EAEBFD353B1032F425EFC8901DEC048E6D057AB7A45904EFBE4DFC4274C3A1);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        // 2026-12-14: updated to version 9.27.0 (versionCode 240092700, Play merged, same signer). The eager ad-SDK warm-up
        // is initializeEager$AdCompanion_core now (Kotlin name mangling); since 9.26.0 the optional step had silently
        // matched nothing, so the warm-up still started. The fingerprint now accepts both names and the step is required.
        // ListonicSmokeTest passes (asserts the warm-up returns early), real probe PASS, CLI 2.7.0 without -f applied
        // both patches; after the fix CLI 2.7.0 without -f + full comparison: 25/25 methods changed as intended (the 24
        // earlier ones plus initializeEager$AdCompanion_core), none unintended; independent semantic review of the rest. Runtime NOT_RUN.
        // 2026-12-17: updated to version 9.27.1 (versionCode 240092701, Google Play merged, same signer). ListonicSmokeTest PASS, FingerprintProbe
        // 19/19 OK-unique, CLI 2.7.0 without -f applied both patches; full comparison: 25 methods changed, the same 25 as on 9.27.0 (R8 renames
        // only, identical instruction counts), manifest unchanged, only the baseline profiles differ; semantic review done. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "9.27.1", versionCode = 240092701))
    )

    // 2026-11-26 (GitHub #180): My Talking Tom 26.5.4.9664 (merged Play splits, arm64; signer
    // CN=Marko Stamcar, O=Outfit7 Ltd., checked against the original base split). Disable ads
    // anchors: the kept interface com.outfit7.engine.inventory.InventoryBinding (its one concrete
    // implementer is R8-renamed, Af.n here) for isAdsEnabled (false), loadInterstitialAd and
    // showInterstitialAd (return-void) and setBannerAdVisible(Z) (return-void); and the kept log
    // literal "Load splash ad" (splash loader coroutine; its "ads removed" billing check is forced
    // true so no splash is requested). Deliberately untouched: rewarded video (opt-in "watch for
    // coins"), promo news, dream bubble, and Outfit7's own cross-promotion (CrossPromoBindingImpl
    // game wall / hub) and video gallery, which are first-party features that were not
    // patched. Rewarded ads are untouched on the Java side, but Unity is told _OnAdsEnabled=false
    // (through the ads-free listener), so rewarded availability could change at runtime:
    // INFERRED, runtime NOT_RUN. startFetchingNativeAd is already an empty stub in both apps.
    // Facts: no PairIP; the LVL string belongs to the Singular attribution SDK; the
    // remove-ads entitlement is a Java preference (PaidUser.isAdsFreeUser) mirrored natively and is
    // NOT touched by Disable ads (the opt-in cheats below are native byte patches).
    // Telemetry: present, deferred ("Disable telemetry" is not shipped yet; ads is the primary
    // value, owner to accept ads-only). Present: Bugsnag (Java/NDK/ANR) started from
    // ErrorReportingInitProvider, whose Felis wrapper (FelisErrorReporting) calls the client from
    // many places, so skipping start looks unsafe; Singular; apminsight (Pangle); Tom 2 also has
    // an AppLovin native crash reporter. Candidate anchors exist (the Singular endpoint string
    // "singular.net", the Bugsnag endpoint strings "sessions.bugsnag" / "bugsnag.com"), but
    // redirecting or neutering them was not attempted or verified (needs a runtime run). Firebase
    // Analytics is already off by manifest. Ads verified by MyTalkingTomSmokeTest and a CLI run
    // without -f; runtime NOT_RUN (no emulator check approved).
    // 2026-11-26 owner-requested local cheats, both OPT-IN (default off), Tom 1 only (Tom 2 is not
    // covered): byte patches to lib/arm64-v8a/libil2cpp.so (rawResourcePatch, 48,897,552 bytes, sha256
    // d783a253...afd1), found by static analysis only (capstone + REA). "Free purchases": the
    // non-generic CurrencyAccount.Debit (RVA 0x21ef45c, file offset 0x21eb45c) becomes `ret` and
    // CanDebit (RVA 0x21ef478) always answers true (`cbz x1` -> `b` to its `mov w0,#1; ret` tail), so
    // coin/diamond/ticket spending costs 0. Debit has two direct callers (the spend function 0x17a7c30
    // and the signed adjust 0x17a7cdc, which calls Debit(-amount) for a negative amount), so any
    // negative adjustment (e.g. a backend correction) is skipped too. "Freeze pet meters":
    // MainGameLogic.RecalculateMeters (RVA 0x23bccf8, offset 0x23b8cf8; calls CalculateDeltaTime
    // 0x23bd8a0, early exits return false) returns false at once. Its callees (0x23bda30, 0x23bdcf8,
    // 0x23bddcc, 0x23bdfac) are only called from it and also do the time-based recovery and auto-wake,
    // so the freeze means: no recovery over time while asleep or on the toilet, Tom never wakes by
    // himself, away time is ignored, must-eat/must-sleep events never fire, and a later unpatched
    // build applies the whole frozen gap at once (SetLastTimeCalculation is never advanced). The
    // meter names food/fun/sleep/toilet are INFERRED from the four meter fields 0xac/0xb0/0xb4/0xb8
    // (structure verified); what the player sees is INFERRED. Build pin: the library must have the
    // stock length, each window must hit exactly once (the meters one is a 60-byte window with the
    // adrp/ldr-offset/tbnz/bl fields masked, since its 16-byte prologue is shared by 135 functions) and
    // the hit must sit at the documented file offset, else the patch throws before writing anything;
    // the offset check is what makes -f safe. Local single-player values only: purchase receipts,
    // Play billing, BackendUserEntity.Purchase/ReceiptData, video rewards and Play Games rewards are
    // untouched. UNVERIFIED: runtime NOT_RUN; the backend may detect or reset cheated state
    // (BackendStateManager ApplyAdjustment, ForcingOverwriteAsRestored and cloud restore were not
    // disassembled); the analytics currency event still reports negative amounts; shop buttons that
    // read the balance directly may still grey out at a zero balance; offsets and codegen change
    // every release.
    // 2026-12-18: updated to 26.6.2.9859 (versionCode 202606022, merged Play splits, arm64, same
    // signer; libil2cpp.so 50,454,168 bytes, sha256 ae209557...92a7). The three native sites have
    // the same instructions as 26.5.4 apart from masked address/offset fields; the old 26.5.4
    // patterns matched each exactly once (the windows were then widened as a margin), and the IL2CPP
    // metadata (global-metadata.dat v31) names the hits: CurrencyAccount.Debit file offset 0x22cecc8
    // (RVA 0x22d2cc8, still two direct callers), CanDebit 0x22cece4 (RVA 0x22d2ce4, directly after
    // Debit), MainGameLogic.RecalculateMeters 0x24ab09c (RVA 0x24af09c, same body: early exits
    // return false, its four tail callees still have it as their only caller). The build pin above
    // (library length + file offset) is replaced by search: the library length and offsets are no
    // longer checked; Debit and CanDebit share one fully compared 14-instruction window (both whole
    // bodies) and the RecalculateMeters window grew from 15 to 33 instructions (through the
    // elapsed-time call; one sibling shares the first 14), and every window must still match
    // exactly once, else the patch throws before writing anything. Disable ads anchors unchanged.
    // Verified by MyTalkingTomSmokeTest (stock bytes at each site, whole library equal to stock
    // except the three sites), the real matcher (OK-unique) and a CLI run without -f (all three
    // patches applied; stock vs patched: the library differs only at the three sites, and exactly
    // the five intended DEX methods changed, none removed); runtime NOT_RUN. Residual risk without
    // the offset pin: the meters window covers only the first 33 instructions, so a future build
    // forced with -f could change RecalculateMeters' early exits or callees and still match; the
    // exact-version target and the smoke test's hard-coded offsets force a review on every update.
    val COMPATIBILITY_MY_TALKING_TOM = Compatibility(
        name = "My Talking Tom",
        packageName = "com.outfit7.mytalkingtomfree",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A623,
        signatures = setOf("64d775b87675e4fcb9e6466efa2e38d6fe1c9dc75d74967880c48763c89f83d3"), // CN=Marko Stamcar, O=Outfit7 Ltd.
        targets = listOf(AppTarget(version = "26.6.2.9859", versionCode = 202606022))
    )

    // 2026-11-26 (GitHub #180): My Talking Tom 2 26.5.2.29411 (merged Play splits, arm64; signer
    // O=Outfit7 Limited). Same Felis layer and the same Disable ads steps as My Talking Tom (the
    // InventoryBinding implementer is Jf.m here; isAdsEnabled is `ads.k != null && !billing.U()`);
    // see COMPATIBILITY_MY_TALKING_TOM for the anchors, what is left untouched and the telemetry
    // finding (Tom 2 adds an AppLovin native crash reporter; telemetry is deferred). Verified by
    // MyTalkingTom2SmokeTest and a CLI run without -f; runtime NOT_RUN.
    // 2026-12-02: updated to 26.6.0.30070 (versionCode 202606000, arm64, same signer). The Google
    // Mobile Ads SDK was cut from 647 to 90 classes (internal/nonagon removed, only API types
    // left); AppLovin, ironSource, Unity, InMobi, Vungle, Fyber and Bytedance counts are unchanged.
    // The patch anchors on the Felis InventoryBinding interface (still one implementer) and the
    // "Load splash ad" string (probe OK-unique), above every ad SDK, so no step changed: same anchors
    // as 26.5.2; other ad entry points and the provider that serves the ads were NOT re-audited. The
    // InventoryBinding method list is unchanged except that getDreamBubble (DreamBubbleBinding) is gone
    // (the "left alone" list above still names it; the smoke helper skips it when absent) and the
    // implementer is now a different R8 class. MyTalkingTom2SmokeTest and MyTalkingTomSmokeTest passed
    // fresh, CLI without -f Applied, decompile check of the changed methods (5 methods, nothing else changed);
    // runtime NOT_RUN. Known uncovered surface: the video-gallery interstitial (Hi/e in 26.6.0) loads and shows
    // a full-screen ad behind its own paid-user check and is not touched (reachability unchecked).
    val COMPATIBILITY_MY_TALKING_TOM_2 = Compatibility(
        name = "My Talking Tom 2",
        packageName = "com.outfit7.mytalkingtom2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5A623,
        signatures = setOf("45307b7ee00c3bd28f9c30b01a5bb446ba569bd3993831db8c053edb2227e7ce"), // O=Outfit7 Limited
        // 2026-12-07: updated to 26.6.1.30742 (202606010, Play arm64-v8a, same signer). MyTalkingTom2SmokeTest and CLI without -f verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "26.6.1.30742", versionCode = 202606010))
    )

    // Verified 2026-11-28 against com.adguard.android 4.16.1 (versionCode 42421001), the official
    // CDN APK supplied by the owner: 81 MB, all four ABIs, signer CN=Adguard, O=Adguard, cert
    // SHA-256 bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7. AdGuard is not
    // distributed on Google Play. R8 rotates the class names every release; the patch anchors on
    // stable strings and shapes instead:
    //   PlusManager        LK0/b    ("Failed to get state from backend. Remaining retry count: ")
    //   PaidLicense        LN0/i$n  ("PaidLicense(licenseKey=")
    //   LicenseDuration    LN0/i$l$a ("Lifetime")
    //   Backend supporter  LN0/f    ("The Backend response is null, let's provide the Unknown Plus state")
    // Enable Premium injects a lifetime Family PaidLicense and forces the cached/set/fetch/promo
    // paths to it; activateLicenseKey, when present, returns early. Verified by AdGuardSmokeTest
    // (helper, three returning callers, setPlusState overwrite), a CLI run without -f and a
    // decompile of LK0/b. Runtime NOT_RUN.
    // No ad SDK (it is an ad blocker) and no third-party telemetry SDK classes (the package scan
    // found no Firebase, AppsFlyer, Crashlytics, Braze, Segment, Adjust, Amplitude or Mixpanel
    // classes), so this app ships the premium patch only.
    //
    // 2026-12-06 (issue #221): AdGuard also publishes an Android TV build of the same version
    // (4.16.1, versionCode 42421002, same package, same signer, https://agrd.io/tvapk). It is a
    // separate R8 run - PlusManager LE0/b, PaidLicense LH0/g$n, LicenseDuration LH0/g$l$a - and the
    // FingerprintProbe reports every AdGuard fingerprint OK-unique on it; activateLicenseKey is
    // absent there, which the patch now resolves by shape instead of an optional Fingerprint.
    // The TV APK carries its own versionCode and the patcher refuses two AppTargets with the same
    // version string, so it is declared as its own Compatibility with formFactor TV (the patcher
    // models a second form factor of one package this way); the phone entry stays MOBILE.
    // Smoke-tested on both fixtures (AdGuardSmokeTest, AdGuardTvSmokeTest) plus a CLI run without
    // -f on the TV APK; runtime NOT_RUN (no TV device or TV AVD).
    // 2026-12-10: both builds updated to 4.16.2 (official GitHub release v4.16.2, published
    // 2026-12-08; phone 42422001, TV 42422002, same signer, four ABIs). FingerprintProbe 8/8
    // OK-unique on each build (R8 names rotated, strings/shapes unchanged). AdGuardSmokeTest and
    // AdGuardTvSmokeTest 1/0 each; CLI 2.1.1 without -f Applied "Enable Premium" on both;
    // independent bytecode verification PASS (outputs byte-identical); runtime NOT_RUN.
    // 2026-12-13: "Disable update check" added for both builds; the TV fixture is now the agrd.io CDN
    // build of 4.16.2 (42422002, same signer; a rebuild with a different SHA-256 than the GitHub asset).
    // Smoke tests, FingerprintProbe, CLI 2.7.0 without -f, full comparison and semantic review PASS on
    // both builds for both patches; runtime NOT_RUN.
    // 2026-12-17 (issue #221): opt-in "Log filter update errors" for both builds. The filter library
    // (com.adguard.flm, not obfuscated) sends its errors to FlmLogger, whose callback the app never
    // sets, and the app drops UpdateResult.filters_errors; the patch logs both under the tag
    // "AdGuardFLM" (FlmLogger.error$flm_release at index 0; FlmAdapterImpl.updateFilters /
    // updateFiltersByIds / forceUpdateFiltersByIds before each return-object). Anchors are those
    // library class and method names, identical in the phone and TV builds. AdGuardSmokeTest and
    // AdGuardTvSmokeTest pass; FingerprintProbe OK-unique for the new fingerprints on both builds; CLI
    // without -f applied it on both, and a whole-APK method comparison showed only those 4 methods
    // changed. The opcode-guard fix leaves Disable update check's output identical. Runtime NOT_RUN.
    // 2026-12-18: both builds updated to 4.16.3 from the official developer links (phone https://agrd.io/apk
    // 42423001, TV https://agrd.io/tvapk 42423002; same signer, four ABIs). FingerprintProbe OK-unique on the
    // phone build; on the TV build UpToDateToString matches two toString methods as on 4.16.2, which
    // Disable update check resolves by the update-info superclass (matchAllOrNull; it picked i/d$d$b).
    // AdGuardSmokeTest and AdGuardTvSmokeTest PASS; CLI 2.7.0 without -f applied all three patches on both
    // builds, and a whole-APK comparison showed only the intended methods changed (phone 10, TV 9) with
    // resources byte-identical; runtime NOT_RUN.
    val COMPATIBILITY_ADGUARD = Compatibility(
        name = "AdGuard",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71, // AdGuard green
        signatures = setOf("bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"),
        // 2026-12-19 (#221): Log filter update errors also logs FlmLogger.warn and a start line at the top of each
        // FlmAdapterImpl update call (with the requested filter ids for the by-ids calls), so a log without it
        // shows the patch is not in the app. AdGuardSmokeTest and AdGuardTvSmokeTest assert every hook; the new
        // warn fingerprint is OK-unique on both builds; CLI without -f applied it on both. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.16.3", versionCode = 42423001)),
        formFactor = FormFactor.MOBILE,
    )

    // The Android TV build of the same release (issue #221). Same package and signer, own
    // versionCode; both AdGuard patches are compatible with both entries.
    val COMPATIBILITY_ADGUARD_TV = Compatibility(
        name = "AdGuard (Android TV)",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71, // AdGuard green
        signatures = setOf("bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"),
        targets = listOf(AppTarget(version = "4.16.3", versionCode = 42423002)),
        formFactor = FormFactor.TV,
    )

    // Verified 2026-11-28 against com.intsig.camscanner 7.29.6.2611250000 (versionCode 72961),
    // merged Play split set (base + arm64 + en, 174 MB). Signer CN=IntSig, OU=IntSig Information
    // Co.,Ltd, cert SHA-256 7fb4c4f789b7258fc63d300a8e94f393a6a8ec2f29d86dd0cafd1f36347ea23f.
    // CamScanner is a split-only APKM; the merged base is used for the smoke test.
    //   Disable ads:       AppInterceptor / PositionInterceptor / ItemHolderInterceptor /
    //                      SourceInterceptor, the (Context, Object, Object)Z bridge that every
    //                      ad request checks.
    //   Enable Premium:    AccountPreference reads the local vip status "qp3sdjd79xhdas02sd",
    //                      the vip boolean "qp3sdjd30renew02sd", the expiry
    //                      "tkreds3sdvv22ccsx3xd3"; VipUtil reads "5c65f9ecd002f4af". The local
    //                      subscription gates are forced; cloud credits and server-side
    //                      conversions stay remote. (2026-11-28) The account_state getter (the
    //                      "is an account logged in" check) and KEY_SYNC are no longer forced:
    //                      with them true a signed-out app showed "The login information has
    //                      expired" ~7 s after launch (emulator; the stock re-signed build did not).
    //   Remove PDF watermark: ShareRightsUtil.checkWatermarkHidden (the
    //                      "checkWatermarkHidden -> watermarkFreeSwitch = " log anchor).
    //   Hide piracy warning: PirateAppControl.O8(Context, DialogDismissListener)Z and
    //                      Oo08(Context)V; the internal pirate state is left alone so editing keeps
    //                      its local fallback.
    //   Disable telemetry:  LogAgent.Init overloads, CamScanner's own log agent.
    //                      2026-12-04 (issue #204): LogAgent.record(JSONObject) also returns early.
    //                      Without an agent it throws on every event, and the What's New dialog path
    //                      (NewFeaturesRemindControl -> LogAgent.pageView on the main looper) did not
    //                      catch it: uncaught crash after launch for a signed-out user (reporter's
    //                      CustomExceptionHandler log, 7.29.6). Static analysis, runtime NOT_RUN.
    //   GmsCore support (2026-11-28, off by default): the app signs in with the legacy Google
    //                      sign-in (id token to CamScanner's server), which Play services ties to
    //                      the original certificate. Anchors: MainActivity.onCreate (manifest
    //                      launcher), the sign-in start action
    //                      com.google.android.gms.auth.api.signin.service.START
    //                      (getStartServiceAction) and com.google.android.gms.auth.GOOGLE_SIGN_IN
    //                      (SignInHubActivity and its intent builder). signInOnly scope names both,
    //                      so "Push via Google Play services" keeps FCM on real Play services.
    //                      allowClone false: the provider authorities com.intsig.provider.* are
    //                      outside the package, the dex hard-codes content://com.intsig.provider.*
    //                      URIs and the Firebase config is registered for com.intsig.camscanner
    //                      (no clone was built). No "Spoof signature" dependency; push through
    //                      MicroG RE (whole-app mode) was not runtime-tested.
    //   Fix cloud sync (2026-12-03, issue #207): SyncThread has a private R8-renamed ()Z guard
    //                      (pinned by class, shape and the salt "some_entrance_hide") that md5s the
    //                      installed signature plus the salt and returns true (= skip the document
    //                      sync, SyncThread.O00 returns early) unless it matches one of two
    //                      original-certificate hashes; a re-signed build never syncs. The patch
    //                      forces it false. Static analysis only: the sync request itself was not
    //                      found to carry the signature. Runtime NOT_RUN: if the list is still empty
    //                      after this patch, the server or native code may validate it too, which
    //                      needs a logcat to tell. The duplicate guards in AccountUtil and
    //                      CaptureModeMenuFactory only hide menu entrances and are left alone.
    //   Spoof signature / Spoof install source (2026-12-16, issue #228, both on by default):
    //                      a zero-patch re-signed 7.30.5 still loops then errors on scan and fails
    //                      crop (reporter matrix and Weegley); a relocated decompile shows
    //                      CamScanner hashes its own signature in AppHelper (getPackageInfo ->
    //                      PackageInfo.signatures) and reads the installer in IntentUtil. Doom's
    //                      working build applies Spoof app signature + Spoof install source.
    //                      Spoof signature uses the shared builder with the original IntSig
    //                      certificate (DER from META-INF/BNDLTOOL.RSA; SHA-1 3573b53f...df854,
    //                      SHA-256 matches the Compatibility signer), routing every dex
    //                      getPackageInfo call through the extension. Spoof install source replaces
    //                      every present installer getter result with com.android.vending (2 for
    //                      InstallSourceInfo.getPackageSource), with an installerPackageName option
    //                      defaulting to Google Play. 15/15 present installer getter call sites are
    //                      patched (12 PackageManager + 3 InstallSourceInfo); absent
    //                      getUpdateOwnerPackageName/SessionInfo/getPackageSource variants are
    //                      future-proofing. The dex route alone did not reach the signature checks
    //                      that libscannercs.so and libnative-encrypt.so make through JNI (#228).
    //   Spoof signature (2026-12-16, #228): CsApplication.attachBaseContext also wraps
    //                      PackageInfo.CREATOR, so PackageInfo read by native code is spoofed too
    //                      (libnative-encrypt.so checks it before signing the Magic Pro request).
    //                      Contributor (PR #266) reports a device run on 7.30.5 (Android 16): Magic
    //                      Pro, import and camera crop work, also after an update over
    //                      v3.5.0-dev.3; page edge detection (libscannercs.so) was not tested.
    //                      Ours: smoke, CLI without -f and a targeted bytecode check; runtime NOT_RUN.
    // Smoke-tested, CLI without -f and decompiled. Runtime (2026-11-28, local emulator): no relogin
    // dialog after launch, Prestige shown in Me, email login screen opens; with GmsCore support
    // (whole-app mode) Sign in with Google opens MicroG RE's account picker (MicroG RE was installed, so the
    // install prompt was not exercised; the account was not chosen).
    val COMPATIBILITY_CAMSCANNER = Compatibility(
        name = "CamScanner",
        packageName = "com.intsig.camscanner",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x19BCAA, // CamScanner teal
        signatures = setOf("7fb4c4f789b7258fc63d300a8e94f393a6a8ec2f29d86dd0cafd1f36347ea23f"),
        // 2026-12-18: updated to 7.31.0.2612020000 (73101, Play arm64-v8a, same signer). CamScannerSmokeTest, sign-in-only smoke and CLI without -f with full comparison verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "7.31.0.2612020000", versionCode = 73101))
    )

    // Verified 2026-11-28 against com.meitu.wink 3.21.5 (versionCode 32105, merged Play split
    // set, base + arm64 + xxhdpi; signer CN=meitu, O=meitu Inc, cert SHA-256
    // 5fff7312661f889266713284367684b0356f63ef52a7ed00200dbad5c6244652). No PairIP, DexGuard or
    // other shield. Ads run through Google Mobile Ads and AppLovin MAX mediation; the app's own
    // com.meitu.business.ads wraps them. Disable ads neuters the public GMA/MAX load and show
    // hooks and keeps MaxAdView GONE. Premium (AccountSdkLoginSsoCheckBean/AccountVipBean) is
    // server-populated and is not patched. (The 2026-11-28 note that no third-party telemetry SDK
    // was found was wrong for 3.22.5, see below.) Smoke-tested, CLI without -f and decompiled;
    // runtime NOT_RUN.
    // 2026-12-16: Disable telemetry added on 3.22.5 (same APK and signer). 3.22.5 bundles Firebase
    // Analytics (no Crashlytics/Sessions/Performance), Adjust and the Facebook SDK (kept for login).
    // Firebase Analytics switches forced (shared helper); FacebookSdk.getAutoLogAppEventsEnabled /
    // getAdvertiserIDCollectionEnabled answer false, publishInstallAsync and the App Events core
    // logEvent ("app_events_killswitch") + enqueue ("fb_mobile_activate_app") return at once. Adjust
    // is left stock: wink-global.go.link deep links resolve via processAndResolveDeeplink, which
    // only calls back from an initialised SDK, and the app never calls trackEvent/trackAdRevenue.
    // Meitu first-party analytics untouched. WinkSmokeTest; matcher/CLI/runtime state in
    // docs/patch-candidates.md (round 4).
    val COMPATIBILITY_WINK = Compatibility(
        name = "Wink",
        packageName = "com.meitu.wink",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF48FB1, // Meitu pink
        signatures = setOf("5fff7312661f889266713284367684b0356f63ef52a7ed00200dbad5c6244652"),
        // 2026-12-07: updated to 3.22.5 (32205, Play arm64-v8a, same signer). WinkSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-19: updated to version 3.24.5 (versionCode 32405, Play, same signer), no patch code changed.
        // Smoke test and FingerprintProbe pass; CLI without -f applied the default patches. Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "3.24.5", versionCode = 32405))
    )

    // Added 2026-12-20 (Morphe request board) on com.lemurbrowser.exts 2.7.6.049 (versionCode 276049, Play arm64-v8a
    // split set merged; signer CN=Lemur Browser, O=CQ, C=CN). No PairIP, no ad SDK: the ads are Lemur's own,
    // configured by its bootstrap server (placement banners and the app pop-up, sponsored home tiles, "ad" cards in
    // the Discover feed). VIP is not patched: a purchase counts only after login, when Lemur's backend verifies the
    // Play purchase token. Telemetry: Umeng, Firebase Analytics/Crashlytics/Sessions and two first-party beacons.
    // Disable ads: the placement lookup returns an empty list (its VIP answer), "ad" Discover articles are not
    // renderable, no server home tile is displayable. Disable telemetry: canCollectAnalytics false, Umeng preInit/init
    // return, the Firebase switches are forced, the search and launch beacons return (the country lookup stays).
    // Smoke test, the real probe (9/9 OK-unique), CLI without -f and the method comparisons pass. Runtime NOT_RUN: the
    // arm64 Chromium code crashes under the emulator's ARM translation (stock control crashes identically, SIGSEGV
    // in libchrome); Play serves no x86_64 split.
    val COMPATIBILITY_LEMUR_BROWSER = Compatibility(
        name = "Lemur Browser",
        packageName = "com.lemurbrowser.exts",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF0C050, // The lemur's amber (on a white background).
        signatures = setOf("eb1e57d8d918e7a0b80cc57780b08e560d3e26e18e375910c2110fe2502b404a"),
        targets = listOf(AppTarget(version = "2.7.6.049", versionCode = 276049))
    )

    // Verified 2026-11-29 against com.eyecon.global 4.2026.11.25.2040 (versionCode 809), an
    // owner-supplied split set merged into one APK; the signer (CN=Yuval Samson, O=Eyecon Global
    // Ltd) was confirmed against an APKPure copy. No PairIP or DexGuard; R8-obfuscated, so every
    // anchor is a string or method shape.
    //   - Enable Premium: the cached entitlement getter (Boolean in, Boolean out, logs
    //     "isPremiumFromCache_ false, local cache not valid") returns Boolean.TRUE; the free-premium
    //     check (the static ()Z beside the "SP_KEY_LAST_DATE_FOR_FREE_PREMIUM" <clinit>, which
    //     compares a long field with currentTimeMillis) and the one-off purchase check (static
    //     (I)Z logging "Did purchase ") return true. That unlocks the locally gated Ai chat, Talk
    //     to me, Whatsapp Id and Custom background flags. Server-side limits: the AI replies, and
    //     the caller-ID and reverse lookups, stay on Eyecon's servers.
    //   - Disable ads: the ad-free phase gate ("duration_without_ads_v2") and the popup/after-call
    //     gate ("duration_without_popup_and_aftercall") answer true; the Google Mobile Ads loads and
    //     the app-open, interstitial and rewarded preloader starts, the Meta Audience Network loads
    //     and the Instabridge loader ("ensureIsInitialized"/"use_IB_ad_loading", "ad_load_nativemed"),
    //     the in-call popup entry ("showAdIfNeeded canceled, not IN_CALL_SCENE") and the house-ad
    //     activity are neutered. MobileAds.initialize is kept (rule 9).
    //   - Disable telemetry: Firebase Analytics (deactivated flag, ad ID), Sessions and Performance
    //     through forceFirebaseManifestSwitches; Crashlytics through an Eyecon-local anchor (the
    //     synchronized ()Z holding "FirebaseCrashlytics" and calling Log.isLoggable returns false,
    //     because R8 stripped the log line the shared search needs). Singular (kept
    //     com.singular.sdk.Singular): every init/event/eventJSON/revenue/customRevenue Z overload
    //     returns false, the adRevenue, FCM/GCM token, user-id and lifecycle hooks return at once.
    //     Amplitude: the static enable check ("calculateEnable result = true, countryCode") returns
    //     false and the session replay start ("startSessionReplay:", String) returns. The call-log
    //     upload worker (kept EyeconAnalyticsWorker): the scheduler ("scheduleTask canceled,
    //     disabled by remote") returns and doWork() answers Result.success() first. Eyecon's own
    //     analytics hub and the Instabridge config SDK (A/B config) are left alone: the hub fans out to
    //     the SDKs cut above (its third sink was not identified). The TikTok Business SDK is bundled
    //     (com.tiktok.TikTokBusinessSdk, app events, crash handler) but nothing in the app calls
    //     initializeSdk or builds a TTConfig, so it stays dormant and is not patched. The Meta core SDK
    //     is bundled with AutoLogAppEventsEnabled, AdvertiserIDCollectionEnabled and AutoInitEnabled
    //     false in the manifest; an explicit app-events call path was not ruled out.
    //   - Disable nags: the "showRateUs" dialog builder returns false; the popup entry ("showPopup
    //     canceled, isRateUsDone true, for ") cancels on its first call, the static isRateUsDone()
    //     ("eia_done", required by the patch), which is forced true. That in-app state also gates the
    //     outgoing-call and page-view campaign popups (invite / cash offers), so those stop too;
    //     nothing else reads it. The Google review listener ("loadGoogleReviewPopup,
    //     success") returns; SmsMainFragment's promo refresh (the V,(Z) method holding
    //     "default_sms_promo_card_enabled") reads the card and full-screen promo flags as false.
    //   - 2026-12-01, three more patches on the same build (real Morphe probe: each fingerprint
    //     OK-unique; smoke test on the emitted bytecode; runtime NOT_RUN):
    //     "Disable contact upload" (off by default; same name as Truecaller's): the static (String)Z
    //     upload gate holding
    //     "shouldUploadContactsListToServer[%s]: not Google Play - RC ignored, allow upload" returns
    //     false. Its two callers (DBContacts.j0, which then takes the app's own "uploads_disabled"
    //     branch, and the single-contact add runnable "AddressBook.addNameToServer") skip the
    //     addcontacts.jsp bulk upload. NOT blocked (checked in the code, not patched): per-contact
    //     picapproval.jsp (the contact's phone number) from DBContacts.j0, removecontacts.jsp,
    //     notifyaddcontact.jsp and the SMS history upload; requests queued before the patch are replayed.
    //     Caller-ID lookups (getnames.jsp) are separate requests and untouched; the effect on
    //     server-side results for users who never upload is unknown.
    //     "Hide AI chat button" (off by default): in MainFragment's no-argument void method that reads
    //     View.isFocused then View.setVisibility, the result of the first static ()Z check (the
    //     AI-chat availability flag, which also gates Premium AI features and a deep link, so it is
    //     not patched itself) is forced to 0 right after its move-result, so the stock GONE branch
    //     runs; the patch fails unless that result feeds an if-eqz/if-nez on the same register.
    //     "Disable update prompts" (on by default): the one-parameter instance V method holding
    //     "queryForUpdate canceled, disabled by remote" returns at once, the app's own exit when
    //     remote config turns update checks off.
    //   - 2026-12-01, batch 2 on the same build (resource patches, all off by default; runtime NOT_RUN;
    //     signatures untouched): "Hide SMS tab", "Hide ID+ tab", "Hide Spam tab" add
    //     android:visibility="gone" to EIB_sms / EIB_id / EIB_spam in res/layout/activity_main_new.xml
    //     (the only main layout) after checking the bar LL_bottom_navigation still holds exactly
    //     EIB_home, EIB_sms, EB_keypad, EIB_id, EIB_spam, EIB_premium. The views stay in the layout:
    //     MainActivity looks them up by id, wires their click handlers and moves EIB_spam inside the
    //     bar by child index. Nothing in the smali sets their visibility (checked); deep links and
    //     the "after language / font / theme change" flow (which re-opens the settings fragment with
    //     the Spam button as its anchor) can still open the fragments. Home and the keypad cannot be
    //     hidden. "Start on tab" was NOT done (it would need to know which tab is hidden).
    //     "AMOLED black": EyeconAppDarkTheme (the default dark theme, theme_id 2, DARK in the theme
    //     enum) is an empty style on EyeconBaseDarkTheme in res/values/styles.xml; the patch checks the
    //     stock values and gives it #000000 for bg_00, b00, bg_05, b02, activitys_bg, bg_01, bg_04 and
    //     dialer_bg (bg_03, bar_bg, popup_bg, input_bg, info_block_bg stay grey on purpose). The
    //     wallpaper themes (EyeconBaseDarkTheme.ImageAsBackground, its .TransparentBackground and
    //     everything below them) and EyeconDarkGreenTheme.TransparentBackground inherit from it, so
    //     they get their stock values back for the attributes they do not set; the patch fails unless
    //     the children of EyeconAppDarkTheme and of its .TransparentBackground are exactly the expected
    //     ones. Black after the patch: EyeconAppDarkTheme and EyeconAppDarkTheme.TransparentBackground
    //     (its own transparent activitys_bg stays); Dark green, the base theme and the light theme keep
    //     their effective values (smoke test: aapt2 table, stock vs patched, default configuration only).
    //     Edge: on Android 8.0 (API 26) the (v26) variant of EyeconAppDarkTheme.TransparentBackground
    //     has no activitys_bg, so the wallpaper and Dark green transparent variants take activitys_bg
    //     from EyeconAppDarkTheme (black) there. The attribute ids are read from code only by b00 (a
    //     fallback colour) and bg_00 (one colour lookup).
    //     Windows patching renames 16 case-duplicate resource names (8 case-only duplicate groups, e.g.
    //     ET_search/et_search, Incoming_Call/incoming_call) to id_0x.../string_0x...; numeric ids and
    //     string values are unchanged, no by-name lookup was found in the dex; native libs, assets and
    //     server-driven names were not checked.
    //   - 2026-12-02 (issue request, no AppTarget change; runtime NOT_RUN): "Hide Premium tab" (off by
    //     default). EIB_premium is GONE in the layout and is only shown by MainActivity's no-argument
    //     void instance method holding "home_screen_keypad_btn_location" and "above_bottom_bar" (remote
    //     setting: keypad above the bar, Premium takes its slot), so a layout patch would not stick.
    //     Before each return-void of that method the patch inserts
    //     findViewById(id/EIB_premium).setVisibility(8); it fails unless the method is not static, still
    //     loads the id (resolved from the resource table) and has a findViewById(int) call, a
    //     return-void and two free registers. Only users on that variant see the tab at all.
    //   - 2026-12-03: a "Quiet caller ID notification" patch (new channel ids at IMPORTANCE_MIN for the three
    //     foreground-service channels) was written and verified at bytecode level, then NOT shipped: every one of those
    //     notifications is posted through startForeground, and Android 13 to 16 (NotificationManagerService, checked in
    //     the AOSP source) raises a foreground-service notification from MIN to LOW unless the user locked the channel
    //     importance, so the patch would report Applied and change nothing a user can see (rule 6).
    //   - 2026-12-03: updated to 4.2026.11.30.1453 (versionCode 811, was 4.2026.11.25.2040 / 809). Signer
    //     unchanged (CN=Yuval Samson). All 21 fingerprints are OK-unique on the real matcher; R8 renamed
    //     classes only (the ad-free gate is now Ll7/l;->l(), the channel helper Lge/D0;->A), no anchor
    //     changed. New in this build: the CloudX ad SDK (io.cloudx plus Vungle, Pangle, Moloco, Meta,
    //     InMobi, DigitalTurbine and BidMachine adapters, MRAID/VAST activities; wrapper Lo7/r) and the
    //     READ_BASIC_PHONE_STATE permission. CloudX banner / MREC / native views are created only from
    //     the bid flow (the shared bid entry, found by its callers only, is skipped whenever the ad-free
    //     gate answers true), so the forced gate in "Disable ads" stops CloudX loads and creation without
    //     Enable Premium (static check of the callers of CloudX.createBanner/createMREC/
    //     createNativeAdLoader). The SDK start at application start (CloudX.initialize, behind the remote
    //     "cloudx_bidding_enabled" flag and an app key, like the Meta, Moloco and Google starts) is NOT
    //     behind that gate and stays untouched, together with the CloudX SDK's own telemetry; not hooked.
    //     Runtime NOT_RUN.
    //   - The app reports its signing-certificate hash to Eyecon's server when remote config enables
    //     it; the effect on a re-signed build is unknown. Runtime NOT_RUN.
    val COMPATIBILITY_EYECON = Compatibility(
        name = "Eyecon",
        packageName = "com.eyecon.global",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3, // blue
        signatures = setOf("5e96ba4651af6183093d85ee5a9bbb4547446c40ff92f4be63fad1b21eb40778"), // CN=Yuval Samson, O=Eyecon Global Ltd
        // 2026-12-11: updated to 4.2026.12.10.0946 (815, Play arm64, same signer). EyeconSmokeTest 1/0;
        // CLI 2.1.1 without -f applied all twelve (output 372E168E85A1C961887CA8186FB99BCFE7E38C7E79D4E005B06095F0D858839F);
        // independent verification PASS (byte-identical output). Runtime NOT_RUN.
        // 2026-12-13: updated to 4.2026.12.10.1545 (816, Play arm64, same signer). The bottom bar gained a Rewards
        // button (EIB_rewards, gone in the stock layout, shown from MainActivity.onCreate); the tab patches' expected
        // bar list includes it and leaves it untouched. EyeconSmokeTest PASS, FingerprintProbe 21/21 OK-unique, CLI 2.7.0
        // without -f applied every patch, full stock-vs-patched comparison and semantic review PASS. Runtime NOT_RUN.
        // 2026-12-14 (same build, issue #206): "Hide Rewards tab" (off by default). EIB_rewards is GONE in the layout and
        // only shown by the keypad-position method (the one Hide Premium tab patches, found here by "rewards_tab_enabled",
        // read nowhere else but the remote-config defaults): the remote flag shows Rewards, sets EIB_spam GONE and moves
        // the keypad above the bar. The patch forces the flag's move-result register to 0 right after the read, so the app
        // builds its Rewards-off bar (Spam back, keypad from its own setting); the bar is a weight-1 LinearLayout, no gap.
        // Deep links can still open the Rewards screen.
        // Same day, "Hide Spam tab" fixed: the 2026-12-01 note "Nothing in the smali sets their visibility" no longer holds
        // for 816. The keypad-position method (called from onCreate and onActivityResult) sets EIB_spam VISIBLE whenever the
        // Rewards flag is off, which undid the layout edit at runtime. Hide Spam tab keeps the layout edit (covers the time
        // before that method runs) and now also inserts findViewById(id/EIB_spam).setVisibility(8) before each return-void
        // of it, through the same helper as Hide Premium tab (v0/v1 only, locals dead at a return; both steps can sit in
        // front of one return in either order). No other code sets EIB_spam's visibility (field and id xrefs checked);
        // HistoryFragment and the Spam-fragment highlight read getVisibility and fall back to their non-Spam branch.
        // The keypad-position fingerprint is now KeypadPositionFingerprint (was PremiumTabFingerprint, same anchors).
        // EyeconSmokeTest PASS with Premium + Spam + Rewards applied together (both GONE steps before every return-void,
        // the forced flag, every other instruction of the method identical to stock); FingerprintProbe on eyecon.ui:
        // KeypadPositionFingerprint, RewardsTabFingerprint and AiButtonFingerprint OK-unique. (With the flag on, W0 also
        // shows Premium.) Morphe CLI 2.7.0 without -f (--validate) applied defaults + Spam, + Premium + Rewards, and Spam
        // alone; whole-APK comparison vs stock and vs the v3.4.0-dev.11 build (same selection): only MainActivity.W0
        // differs from dev.11 (the Spam GONE steps and the forced Rewards flag), resources identical to dev.11.
        // Runtime NOT_RUN.
        // 2026-12-15 (same build, issue #239): "Disable contact upload" gap closed. DBContacts' server sync
        // (ContactsServerSyncFingerprint: kept class DBContacts, (String, ArrayList x3, Z)V, "DBContacts.updateServer:")
        // posted the removed contacts (removecontacts.jsp, number@name pairs) before it asks the upload gate: when p3 is
        // not empty it builds a Runnable over p3 and hands it to a static (executor, int, Runnable)V dispatch. The patch
        // removes only that dispatch call (found as the call right after the constructor that carries the move-object copy
        // of p3, before the log string; void, no result read, no branch target), so no register changes; the Runnable
        // class itself (an R8-merged 18-case switch) is not hooked. New opt-in "Skip contacts consent prompt": the kept
        // RegistrationActivity's ()Z check reading "SP_KEY_DID_EYECON_CONSENT_APPROVED" (ConsentPromptCheckFingerprint)
        // returns false, the answer after consent; its three callers (A0, a0, b0) then take their stock go-on branch.
        // Unlike Continue, this skips the Pakistan-only GPS region request that the dialog's continuation runs, and the
        // consent key stays unset. EyeconSmokeTest PASS (server sync = stock minus that call, same registers and branch
        // targets; consent check forced false, callers branch if-eqz on it); FingerprintProbe 24/24 OK-unique; CLI 2.7.0
        // without -f 7/7, and the whole APK vs the previous verified build with the same selection changes only
        // DBContacts.j0 (one dispatch call removed, branch targets kept) and RegistrationActivity.O0 (returns false);
        // resources identical to stock. Runtime NOT_RUN.
        // 2026-12-17: updated to version 4.2026.12.14.1611 (Play arm64 build, versionCode 817, same signer). R8 now
        // puts a const of another register between the AI check's move-result and its branch; Hide AI chat button
        // skips that const (only when it leaves the check register alone). CLI 2.7.0 without -f applied the five
        // default patches (77 changed methods in 35 classes). EyeconSmokeTest PASS with the fix; with Hide AI chat button selected too, 78 methods (the ad-free gates are now l7/l.o and l7/l.r). Runtime NOT_RUN.
        targets = listOf(AppTarget(version = "4.2026.12.14.1611", versionCode = 817))
    )

    // Yara Kids 44 (versionCode 44), verified 2026-12-04 on the merged Play split set (arm64-v8a,
    // sha256 df5be5a5...7191, one R8-renamed dex); issue #202 asks for a premium unlock.
    // Signer: a Play App Signing certificate (CN=Android, O=Google Inc.), first-use pinned by the owner's
    // decision 2026-12-04; it is not corroborated against a published developer certificate.
    // Anchors are strings, library calls and method shape only (all OK-unique on the real Morphe matcher):
    //   - Enable Premium: premium is client-side, SharedPreferences "name_is_subscribed" / boolean
    //     "key_is_subscribed", written only by the Play Billing listener (the writer is never touched). Three
    //     methods read it: the static (Context)Z getter (many callers: locked list items, the interstitial), the
    //     banner constructor (Activity)V and an (Activity, int)V method, both of which call getBoolean
    //     directly. The patch asserts exactly 3 readers, forces the getter true and overwrites the
    //     getBoolean result with 1 in the two direct readers. Locked content is on the device.
    //   - Disable ads (works without Premium): AdMob only, no mediation. The interstitial loader (static
    //     (Activity)V with "req_ad_type", "interstitial", "admob_requested" and FirebaseAnalytics.getInstance)
    //     returns at once; the show method is unchanged (with no stored ad it runs its navigation callback, then
    //     the empty loader). The banner constructor's subscribed read is forced true, so its container stays
    //     gone and no banner loads. The opt-in rewarded-interstitial "watch an ad to unlock" flow is left alone,
    //     and so is MobileAds.initialize (hence rule 9 does not apply): the flow is user-started and a no-op
    //     initialize leaves its screen waiting with no callback (its load-failed handler would also NPE on a null error).
    //   - Disable telemetry: Firebase Analytics, Crashlytics and Sessions (forceFirebaseManifestSwitches);
    //     no Performance SDK and no first-party tracker; Messaging left alone. The splash's
    //     app_state_is_leg events are analytics only.
    // No LVL, Integrity or PairIP checks found. Runtime NOT_RUN (no emulator approved); the evidence is the
    // smoke test and the bytecode.
    val COMPATIBILITY_YARAKIDS = Compatibility(
        name = "Yara Kids",
        packageName = "com.yarakids.game_learning_kids",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF9800, // orange
        signatures = setOf("ee24c6d923bf841b6dd480a8ee82cf006ddae6ca9c259fca6ef8de6803e0ed2d"), // CN=Android, O=Google Inc. (Play app-signing key, first-use pinned)
        // 2026-12-07: updated to 47 (47, Play arm64-v8a, same signer). The interstitial loader is now instance OooO0Oo(Context); all six premium readers are forced true. YaraKidsSmokeTest and CLI without -f verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "47", versionCode = 47))
    )

    // Automatic Tag Editor 2.4.7 (versionCode 809), verified 2026-11-29 on the merged Play split set
    // (arm64-v8a); signer O=fillobotto, developer self-signed. R8-obfuscated; anchors are strings and
    // method shapes only (next-generation Google Mobile Ads SDK).
    //   - Enable Premium: purchases live in AutomaTag.db, table "setting", key "map_api_key_" + sku
    //     (adsfree, premium, fingerprint, pro). The root lookup (the (Context, String)Z holding
    //     "getSpecialSetting:") answers true for every sku except "fingerprint". The sku gate (the
    //     (Context, String)Z holding premium/fingerprint/adsfree/pro, which lets premium and
    //     fingerprint inherit from adsfree or pro) answers "fingerprint" with whether the stored
    //     purchase token reader (static (Context) returning the token holder, holding AutomaTag.db,
    //     map_api_key_ and purchaseToken; it only reads the database) finds a real token for
    //     fingerprint, pro or adsfree. Real pro/adsfree buyers keep fingerprint matching, which runs
    //     on the developer's server and answers 403 purchase_missing without a real token, so
    //     without a purchase that gate keeps the stock upsell (fingerprint is NOT unlocked). The
    //     token reader calls the row check forced true for pro/adsfree, so a stored pro or adsfree
    //     row with a purchaseToken opens the gate even when its orderId is not "GPA" (the server
    //     still decides); a row without a token keeps it closed. Batch credits and the
    //     other local premium gates open.
    //   - Disable ads: the ads-free check ((Context)Z holding adsfree/premium/fingerprint) answers
    //     true (banner never built; the startup consent flow behind it is skipped); the consent step
    //     (static (Activity, X)V in the SDK-start class that calls the SDK start; the rewarded
    //     helper reaches it with no ads-free check) and the SDK start (static (Context)V with
    //     AtomicBoolean.getAndSet and Thread.start) return at once; the banner and rewarded loads
    //     (the const-strings of the developer's two ad unit ids in one runnable) end before the
    //     request. The next-generation
    //     SDK throws without init, so nothing reaches it any more. The rewarded ad that earns batch
    //     credits is gone: credits need Enable Premium. Runtime NOT_RUN.
    //   - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions,
    //     Performance) plus the app's only Firebase event and user-property senders (static
    //     (Context, String, Bundle)V and (Context, String, String)V calling
    //     FirebaseAnalytics.getInstance). The Crashlytics custom-key sender is left alone: it only
    //     queues to Crashlytics, which the collection switch stops.
    //   - Disable nags: the in-app review request (static (Activity, String)V holding
    //     "review_last_request" and "review_request") returns at once.
    val COMPATIBILITY_MP3TAGGER = Compatibility(
        name = "Automatic Tag Editor",
        packageName = "com.fillobotto.mp3tagger",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE91E63, // pink
        signatures = setOf("538fbf04f304c4a9a6dc48638bcab88620e445c3be2b1d671bb3228fb04ff6d8"), // O=fillobotto
        // 2026-12-07: updated to 2.4.8 (810, Play arm64-v8a, same signer). The native helpers.Auth.isOriginal launch check is bypassed by "Disable signature check" (issue #224); Mp3TaggerSmokeTest and CLI without -f verified; runtime NOT_RUN.
        // 2026-12-16: issue #261: tag saving failed with errorCode 24 from lib/arm64-v8a/libtaglib.so's own signer-certificate gate (FUN_001f37e4, file offset 0xf37e4). "Disable signature check" now also applies the dependent arm64 native patch, rewriting the gate entry to return true; Mp3TaggerSmokeTest and CLI without -f verified; runtime NOT_RUN.
        targets = listOf(AppTarget(version = "2.4.8", versionCode = 810))
    )

    // Verified 2026-11-29 on Flat Equalizer - Bass Booster 6.3.5.8 (versionCode 355, merged Play split
    // set, arm64-v8a; signer is Play app signing, CN=Android). The app bundles zipoapps PremiumHelper
    // 5.2.1 (R8-merged; names rotate, so every anchor is a string or a method shape).
    //   - Enable Premium: PremiumHelper's local entitlement flag (the one ()Z among the methods that
    //     mention "has_active_purchase"; it reads the "premium_helper_data" preference) returns true.
    //     The 23 readers (menu, settings, the foreground service that otherwise resets bass boost and
    //     loudness limits, ad gates, relaunch/onboarding offers, consent) follow it, and the billing
    //     state flow is re-seeded from it after every refresh. The stored purchase details stay null,
    //     which every reader of them null-checks (checked: Toto register, push service, debug dump,
    //     billing refresh, analytics). Premium here is entirely client-side.
    //   - Disable ads: PremiumHelper's ad-type gate (the Z method taking the ad type enum, holding
    //     "PH_ALLOWED_AD_TYPES") answers false, so banner, interstitial and rewarded (AppLovin MAX and
    //     GMA behind it) end through the app's own "forbidden" result without starting a load; the
    //     banner's reserved height (private ()I calling the premium getter) is 0 and its flow collector
    //     (emit with Boolean.booleanValue and setVisibility) takes the premium branch, so no shimmer
    //     strip stays. The splash waits up to 10 s for a first interstitial by default
    //     (prevent_ad_fraud and wait_first_interstitial_on_ad_fraud default true), so that wait helper
    //     (the (long, continuation) call after the "Ad-fraud: Waiting for Interstitial Ad" log) returns
    //     null at once, as it does on timeout. That helper is the shared full-screen-ad wait, not
    //     splash-only; its other caller, the interstitial show path, is built only after the
    //     ad-type gate, so it is unreachable. MobileAds and AppLovin initialisation are left alone
    //     because startup awaits them. Works without Premium.
    //   - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    //     Performance). The analytics-user-id suspend entry (stock waits up to 120 s once for Firebase,
    //     then falls back to a saved UUID) reads the saved "app_instance_id" from the PremiumHelper
    //     preferences, creates and saves a UUID when there is none, and returns it, so the id is stable
    //     and the Firebase instance id stays out of Toto and analytics; the two field references come
    //     from the coroutine that reads the same key. Singular is neutered. Left untouched: Toto
    //     (PremiumHelper's own config, purchase and push-token backend: it fetches remote config and
    //     registers purchases, so cutting it could change ad and premium behaviour; it now only gets
    //     the stable local id), the Facebook SDK (the app only forwards its deferred app link as a
    //     Firebase event, which the analytics switch already drops; its own app-events setup was not
    //     researched), and the Yandex Ads SDK's AppMetrica reporter (it lives inside an ad mediation
    //     adapter that never loads, because Disable ads blocks every load). Runtime NOT_RUN.
    //   - Not done: Disable nags (the consent form and relaunch offers need Premium to go; no
    //     separate clean anchor was verified).
    val COMPATIBILITY_FLATEQUALIZER = Compatibility(
        name = "Flat Equalizer",
        packageName = "com.jazibkhan.equalizer",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3F51B5, // indigo
        signatures = setOf("ff7a74e94b17df3d02c69e1abfe0893fc1bc8f10f7fcbde8ca1594e41b8e8956"), // Play app signing, CN=Android
        targets = listOf(AppTarget(version = "6.3.5.8", versionCode = 355))
    )

    // WeNote 6.95 (versionCode 695), added 2026-12-15 on the merged Play split set (base + arm64-v8a +
    // xxhdpi, sha256 0dc57f63...b682f, two R8-renamed dex files). Signer: the Play App Signing certificate
    // (CN=Android, O=Google Inc.) taken from the original Play base split. Anchors are strings, kept field
    // names and method shape only:
    //   - Disable ads: the static ()Z "should display ad" gate (the only method with "ads_enabled_key_v3",
    //     "ads_activity_launched_count_key" and "ads_app_first_launched_duration_key") answers false; the
    //     main screen's banner, native and interstitial paths ask it first. The opt-in rewarded "watch an
    //     ad" free trial in the shop does not ask it and is left alone, as is the lazy MobileAds init it uses.
    //   - Enable Premium: the Gson-kept options flags premiumUser and paidUser (each getter is a
    //     non-static ()Z whose body is iget-boolean of that field on its own class) answer true. The
    //     central feature check asks premiumUser for every feature except Cloud, so ads also go. cloudUser
    //     stays stock: WeNote Cloud is checked by cloud-storage.wenote.me against the Play purchase token
    //     (server-side). Google Drive backup sign-in will likely fail on a re-signed build because Google
    //     ties the OAuth client to the original certificate (server-side, not patchable).
    //   - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    //     Performance). The a.wenote.me/app_access ping (random install id + hash, answer only counted,
    //     sent from MainActivity.onCreate until "SHARED_PREFERENCES_APP_ACCESS_DONE_COUNT" reaches 4) is
    //     stopped by reading that count as Integer.MAX_VALUE; affiliate signup/claim and the push-token
    //     signups on notification/cloud-notification.wenote.me are left alone.
    // No licence, Integrity or PairIP checks found (the signature reads are Google/AndroidX library code).
    // WeNoteSmokeTest, FingerprintProbe (4 OK-unique), CLI without -f and the full stock-vs-patched comparison
    // (11 methods changed, all intended; manifest and resources unchanged) verified; runtime NOT_RUN.
    val COMPATIBILITY_WENOTE = Compatibility(
        name = "WeNote",
        packageName = "com.yocto.wenote",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107, // amber
        signatures = setOf("e39838040fdf12b12adea86a14feea20691716a178d19caa7382afb6c0e97d64"), // CN=Android, O=Google Inc. (Play app-signing key)
        targets = listOf(AppTarget(version = "6.95", versionCode = 695))
    )

    // 2026-12-15: new app, LWP+ - Live Wallpaper Plus 3.83 (versionCode 283), Google Play universal APK
    // (single APK, all four ABIs), SHA-256 746f27c4..., Play App Signing cert (CN=Android). Fully
    // R8-renamed; anchors are the constant names in three small enums' <clinit>s, the one static
    // (Context)V reading the ad SDK "Initialization" state, the ad providers' kept manifest class names
    // and the Firebase manifest keys. Field cross references were checked with dexindex on this APK.
    //   - Disable ads: the ad state enum's Loading and NotDonated fields point at its Donated instance
    //     (Loading is read only by the ad LiveData's initial value, NotDonated only by its one writer),
    //     so the ad state is always Donated; the ad SDK starter returns at once; the Yandex Ads, AdMob
    //     integrity, Audience Network and Vungle providers' onCreate return true at once. Not traced: whether the
    //     opt-in "ad-free time" screen asks the never-started SDK for a rewarded ad (runtime risk).
    //   - Enable Premium: the same ad-free state (shared patch) plus the purchase state enum's
    //     NotDonatedYet field pointing at Donated (read only by its two compare-then-set writers). The
    //     app's own signing-certificate check, which blocks a Donated purchase from reaching the ad state
    //     on a patched build and gates extra crash data, is not forced. The purchase screen's
    //     per-product rows still show Play's real answer.
    //   - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    //     Performance in this build).
    //   LwpPlusSmokeTest, FingerprintProbe (7 OK-unique), CLI without -f and the full stock-vs-patched
    //   comparison (12 methods changed, all intended; manifest and resources unchanged) verified;
    //   runtime NOT_RUN.
    val COMPATIBILITY_LWPPLUS = Compatibility(
        name = "LWP+",
        packageName = "com.lb.lwp_plus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F51B5,
        signatures = setOf("daee083fa21a4e1d0dadcd3ef0e23d7bc155285aff34272594863fa6dcd3b592"), // Play app signing, CN=Android
        targets = listOf(AppTarget(version = "3.83", versionCode = 283))
    )
}
