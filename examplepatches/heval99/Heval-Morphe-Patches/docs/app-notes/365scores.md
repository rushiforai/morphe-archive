# 365Scores

`com.scores365`, `COMPATIBILITY_365SCORES`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-08-19 against 365scores.apkm v14.8.8 (universal, Android 7.0+).
App uses Google Mobile Ads (AdMob) loaded via the Blaze GAM SDK wrapper.
MobileAds.initialize(Landroid/content/Context;)V and the (Context, Listener)
overload are both present unobfuscated in com.google.android.gms.ads.MobileAds.
Ad SDKs observed: Google Mobile Ads, Unity, InMobi, Vungle, Mintegral,
ByteDance Pangle, Meta Audience Network (all GAM-mediated).

Re-verified 2026-09-17 on 14.9.4 with morphe-cli -f: Disable ads still applies.

Re-verified 2026-09-28 on 14.9.5 (versionCode 1495, APKPure): both initialize
overloads are empty in the decompiled output.

Verified 2026-10-07 against 14.9.6 (versionCode 1496, APKPure XAPK merged): Disable
ads applies unchanged; Scores365SmokeTest passes.

2026-10-12, 14.9.6 (still the latest on APKMirror and APKPure): Disable ads also forces
every concrete showAdsForContext()/isBannerNeedToBeShown() app ad gate to false. Added
"Enable Premium" (EntitlementState constructor forces adsFree/tipster/plus/
delayedNotifications/notificationSounds true and its feature getters return true, since
the startup cache is read with Gson and skips the constructor; entitlements come from the
365 purchase gateway and are only mapped locally; the Remove ads screen reads its grace
start key "iabc_fnrts" under another name, because the forced state starts a grace period
that would make it show the purchase screen), "Disable update prompts" (BaseActivity and
BaseActionBarActivity onCreate no longer find the ForceUpdateDialog/NewVersionPopup
extras) and "GmsCore support" (shared builder, off by default; social login uses
play-services-auth GoogleSignIn, push uses FCM; signing cert SHA-1 47f994bd...f1a1 read
from the APKMirror bundle's v2/v3 block; launch activity com.scores365.ui.Splash; pulls in
"Spoof signature", which routes every getPackageInfo call through the signature extension
so Firebase's X-Android-Cert carries the original certificate and its API key stops
answering 403 API_KEY_ANDROID_APP_BLOCKED). Ideas
from github.com/0xtalos/365score-patches; its FirebaseAnalytics.logEvent hook has no
target in 14.9.6 (R8 removed the method), so no telemetry patch here. 14.9.4 and 14.9.5
were dropped from the targets: the new patches were only verified on 14.9.6. The GmsCore
"Clone" option renames the package, which Spoof signature does not follow (it spoofs
com.scores365 only), so keep Clone off when notifications matter.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-17: updated to version 14.9.7 (versionCode 1497, APKMirror bundle arm64-v8a +
armeabi-v7a 480-640dpi, merged; signer CN=Roe Aharoni, O=365 Scores, SHA-1 47f994bd...f1a1,
the same key, with a Play source stamp). Every anchor is unchanged and unique; only R8 names
moved (the GMS common holder is now common/a; the ServiceCheck (int, Context) shape still
matches). 14.9.6 dropped (latest verified version only). CLI decompile-checked (every hook,
nothing dropped). Emulator 2026-10-17 (morphe-play with MicroG RE, stock control on the same
test key): no crash in 2 cold starts; the InMobi banners, in-list ad rows and sponsored
match creative are gone with no gap; the stock re-signed build gets Firebase Installations
403 API_KEY_ANDROID_APP_BLOCKED (push broken) while the patched one initialises Firebase
without it; following a match works. The battery-optimisation dialog leaks from the
finishing Splash (known GmsCore-check gap; no crash).
Rule 12, 2026-10-19 (CLI, no -f, default set plus GmsCore support, all Applied; aapt2 dump
resources stock vs patched, PUBLIC flags ignored): no string, plural or array value changes
and no entry is lost. Only the case-twin ids subTitle/subtitle, tvSubTitle/tvSubtitle and
tvToolTipText/tvTooltipText come back as id_0x... names (same IDs).

2026-12-17 (issue #264, no AppTarget change, static only on 15.0.4, runtime NOT_RUN): Patch settings also opens
on a long press of the dashboard top bar's profile picture (iv_top_profile_avatar) or the logo beside it
(iv_app_logo, for when the picture is hidden); taps stay stock. Anchor: the kept
DashboardTopBarBrandView.onAttachedToWindow()V, right after its single super call (p0, the brand view).
Scores365SmokeTest checks the call, p0 and the stock flag read that follows.

2026-12-23 (15.0.4, no AppTarget change; smoke, matcher, CLI apply; runtime NOT_RUN): "Hide match tabs", "Default match
tab" and "Hide competition cards" (all off by default). The match page's tab groups are filtered in their
builder (m08.I2) before they become pages, and a card's link to a hidden tab does nothing
(GameCenterBaseActivity.g); the start tab is written into the activity and its view model after the first
build (O0). The competition page's card map is filtered before it is sorted (cu3.r0). Disable nags also
answers false for the follow and notification popups through the same gate.

2026-12-24 (15.0.4, no AppTarget change, seen on the emulator): four opt-in patches: "Hide competition types", "Hide
competitions by name", "Hide finished matches" (All Scores) and "Copy match details" (an icon beside the back arrow).
The number beside a country is the server's and still counts hidden matches.

2026-12-24 (15.0.4, no AppTarget change): the pickers are sorted by sport and type, and by continent; "Only show
picked countries", "Hide countries in one sport" and lower leagues are new. One new hook, GamesObj.getCountries():
the country rows of "All scores" stayed for a hidden country. The merge of game responses no longer takes a response
whose games are all hidden for an empty one: hiding the first country emptied "All scores". Seen on the emulator.

## Until 25 December 2026, from inside the entry

2026-10-28: updated to 14.9.8 (versionCode 1498, APKPure arm64-v8a, same signer). 14.9.8
replaced the classic Google Mobile Ads SDK with the next-gen Ads SDK, which is compiled
into the app and R8-renamed to ads_mobile_sdk.*: there is no MobileAds.initialize and no
BaseAdView/AdLoader/InterstitialAd/RewardedAd/AppOpenAd left, so the old GMA hooks cannot
anchor. Disable ads now works at the app layer: EntitlementRepository's "ads removed" gate
(the ()Z logging "isUserAdsRemoved=", uej.e in 14.9.8) and its sibling that reads
forceShowAds + IsUserRemovedAdsPackageBuying (uej.a) both answer true, and every
per-activity showAdsForContext/isBannerNeedToBeShown gate still answers false. Every
banner, interstitial, in-feed/MPU, AllScores and betting-promo path checks those gates,
so the app now behaves as ad-free and the betting promos (BPMB) are blocked too. The
per-activity presence check uses GameCenterBaseActivity (BaseActionBarActivity was renamed
u41). Disable update prompts anchors on the onCreate(Bundle) shape (both extras) instead
of the two class names.

2026-11-03: updated to 14.9.9 (versionCode 1499, Play arm64 build via gplaydl, same
signer). All five patches apply unchanged (the ads-removed gate is oij.e in 14.9.9):
Scores365SmokeTest passes and the smoke test applies all five; a CLI run without -f applied the three default ones. 2026-11-03 emulator on 14.9.9 (patched build of the release batch, stock control): two cold starts, no crash.

2026-11-03: updated to 15.0.0 (versionCode 1500, Play arm64 build via gplaydl, same
signer 08ab8092...963b). All five patches apply unchanged (the ads-removed gate is wij.e,
the two update readers are x41/y41.onCreate): Scores365SmokeTest passes and a CLI run
without -f with all five enabled applied them; the gates, readers, EntitlementState and Splash hook
decompile as patched. Rule 12 (aapt2, with GmsCore support): no value changes, only the
same three case-twin id pairs come back as id_0x... names. 2026-11-03 emulator: two patched cold starts, no crash.

2026-11-08: added "Spoiler-free mode" (phase 1: notification handler prologue, match and
competition page toggles, list row formatter + binder, ScoreBoxView header; extensions/scores365
store with one switch per surface). Smoke test only; not run on a device.

2026-11-09: the app now has Patch settings: a "Patch settings" row ends the Settings page's
list (built like the dev-only "Change Server" row, id 0x5EE7; the row click handler asks
SettingsEntry first), and Spoiler-free mode's master and five surfaces are Patch settings
switches (the marks still live in the extension's own store). Smoke test and a CLI run without
-f applied it and the patched list builder, click hook and registry were inspected; not run on a
device. Rule 12 (aapt2): only the case-twin id pairs (subTitle/subtitle, tvSubTitle/tvSubtitle,
tvToolTipText/tvTooltipText) come back as id_0x... names.

2026-11-09: added "Hide competitions" and "Hide countries" (Patch settings lists; GamesObj.getGames()
and getCompetitions() return a filtered copy via extensions/scores365 ListFilters). Smoke test and a CLI
run without -f applied them and the patched getters were inspected; not run on a device.

2026-11-09: added "AMOLED black" (opt-in resource patch: five dark_theme_* colors in values/colors.xml,
each checked against its stock value; the dark background was already #000000). A CLI run without
-f changed exactly those five values in the resource table (aapt2 diff); not run on a device.

2026-11-12: updated to 15.0.1 (versionCode 1501, Play arm64 merged, same signer). Probe: all nine
fingerprints OK-unique, all patches apply unchanged; smoke + CLI without -f; not run on a device.

2026-11-22: updated to 15.0.2 (versionCode 1502, Play, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 277-method whole-APK diff (mapped to the intended and rebuilt methods) done; not run on a device.

2026-11-27: updated to 15.0.3 (versionCode 1503, Play, same signer). Scores365 + clone smoke tests and CLI without -f done; not run on a device.

2026-12-10: updated to 15.0.4 (versionCode 1504, Play, same signer). 2026-12-11: re-anchored
the settings builder/click; the premium grace-key rename was removed; smoke 1/0 both; CLI
without -f applied all 10 (output
650554549AF1F79F996F53EA98FB6AE64651C8F772DD8F9B056B84134041458B); independent apply
byte-identical. Runtime NOT_RUN.

2026-12-20 (15.0.4, no target change): new Disable nags (the static popup gate called by the decision method
with MIN_DAYS_RATE_US_MSG / WIZARD_POPUP_ACTIVATION / EncourageMe answers false for RateUs, TournamentPromotion
and EncourageOnboarding; the my_scores_sorting_switch_popup_shown read is forced true; the Play in-app update
branch stays) and Hide main tabs (Patch settings switches for News, Following, Picks, Betting and Promotion:
the getMenuItems builder's returns are filtered, a hidden selected or deep-linked tab takes the stock Scores
path). MainTabsTest passes. Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a
stock-vs-patched comparison pass. Emulator: all five switches leave only Scores (after rotation, theme and recreation
too), no crash; the rate-us, promotion and wizard pop-ups were not triggered (session-gated).

2026-12-21 (15.0.4, no target change): new Disable telemetry and Keep screen on during matches.
Disable telemetry: the in-house analytics facade's single sink (the static void taking the event
class whose toString starts "AnalyticsEvent(eventName=", in the class holding the "app moved to
background, submitting analytics data" line; p00.l in 15.0.4) returns at once, so nothing reaches
the Firehose recorders (its only subscribers; the rate-us and session logic do not read it).
Firebase via forceFirebaseManifestSwitches (Analytics + ad ID, Sessions, Performance; Crashlytics
through the synchronized arbiter getter found by shape, log line stripped: k35.m). AppsFlyerLib
subclass start/logEvent/logSession/logAdRevenue return; Facebook core logEvent returns, auto-log
(instance ()Z here) and advertiser ID getters answer false. Messaging, Installations, Remote Config,
the unused TikTok SDK and the user's "send logs" button are untouched. Keep screen on during
matches: Patch settings switch (patch on, switch off) hooking GameCenterBaseActivity.onResume/onPause
(ScreenOn adds/clears FLAG_KEEP_SCREEN_ON). Smoke test (Scores365SmokeTest + Clone) passes; runtime NOT_RUN.

## Newer notes

2026-12-25 (15.0.4): Spoiler-free mode covers the whole app instead of lists and the header, and follows the rule of
Sofascore and FotMob: a marked match hides from kickoff to full time (the app's IsFinished status, so extra time and
penalties count as playing) and then shows its result by itself, unless the new "Keep final scores hidden" is on.
Before this a mark hid the result for good. An unreadable or unknown status of a marked match hides. An abnormal status
goes by the app's own names (AbnormalGameStatusTexts), asked in the app's order (StatusExtKt.a: ToFinish, finished,
active, abnormal): Postponed, Cancelled and Delayed count as not started, so the app's own text shows; Abandoned,
Awarded, WalkOver, Player1Ret and Player2Ret count as finished; Suspended, Interrupted and ToFinish stay hidden. The
marks moved to two Patch settings lists ("Marked matches", "Marked competitions"), which gives removing, export and
reset; old marks are moved over once (an old mark is named by its number there). Another thread that asks for the marks
during the move waits for it. If saving fails, the old marks stay in their file and are tried again at the next app
start; until then those matches are not hidden.

Screens that can show a score or the events of a match. "Covered" means the hook is in the patch and the code was
read; NOT RUN: written without a build, so no smoke test, matcher, CLI apply or device yet (the extension's unit tests
ran with plain javac only).

| Screen | State | Where / evidence (15.0.4) |
|---|---|---|
| Match lists (All Scores, My Scores, team and competition pages) | covered | row formatter and binder (2026-11-08); bold winner and red cards now too, through GameObj.getWinner / getMajorEvents and its fallback getRedCardsCount (t9b.f); the flashing last goal, card or VAR check (w1b.b) through getLatestNotification / getActiveVarEvents |
| Tennis, volleyball and set rows | partly | main score and set columns through getScores, getSingleScore, getSingleStringScore; a set's tie-break points through the field extraScore (oy7.b) |
| Match page header | covered | not ScoreBoxView (that is a box in cards and pop-ups): q28 with one presenter per state, c2b while playing. Score text, aggregate, qualified and win text through the getters; status, clock, fouls and the like since 2026-12-26, see below |
| Match page tabs | covered | lineups, box score, stats, standings, both play-by-plays, highlights, news, social, chat are dropped; odds, props, trends, head to head and Details stay |
| Details tab | covered | takes the branch of a match that has not started (m08.s2), without news (X2), league position (T2), winning chances and, since 2026-12-26, player cards (t08.j) |
| Live tracker | covered | GameObj.shouldShowLiveMatchTracker |
| Match page summary pop-up and stories button | covered | getGameSummaryPopupUrl; the field stories (GameCenterBaseActivity.U0) |
| Standings (page, cards, match page) | covered | TableObj.getCompetitionTable is the only reader of the rows; a hidden table is an empty table with its header (a table with groups only since 2026-12-26) |
| Brackets, series, head to head, form chips, team page cards, tips, trends, bet of the day | covered | about 50 methods outside GameObj read the score through its getters; all are redirected; a bracket's shoot-out score through tournamentPenaltyScore |
| Video highlights lists | covered | the card (gee; made in jx8.r0, jx8.b1 and w28.r0) shows a match's video, picture and score; the card of a hidden match is left out. A list that is already open when a match gets marked keeps its card, with a dash for the score, until it is loaded again |
| Series score ("leads 2-1"), qualified marks read from the field | not covered | GameObj.getSeriesScore, field toQualify (m88, onf, oy7, qy7, uik, kfa); they change at full time, so only "Keep final scores hidden" misses them |
| Notifications | covered | every push of a marked match is dropped, the full-time one too: the push object has no known field that names it |
| News lists, news videos, social posts | not covered | server text; not tied to a match id outside the match page |
| Odds that move during the match | not covered | on purpose, as on Sofascore |
| Share card | not checked | the share link has no score; the image was not looked at |
| Cricket innings | not covered | GameObj.getInningScore reads the score field itself |
| Home screen widgets | none | no widget receiver in the manifest |
| Wear OS | not covered | out of scope |

How the tabs follow: the page rebuilds its tabs when GameObj.availabilitySignature() changes, asked after every live
update and on resume. The hidden state is mixed into that number, so the tabs come back at the first update after
full time without reopening the page. Tapping the eye runs the same update at once; un-marking in Patch settings
works at the next one. The app keeps the selected group and tab when they still exist and picks the first otherwise.
In landscape the app skips the update until the phone is turned back.

A missing score is -1 to the app. Most screens then show the kickoff time or a dash; the shared "a - b" text is
patched to show only the dash. Screens that write the number into a text themselves (the video highlight card gee, box
score cells aia and vha, rfg.c, bpk.d, u68, the tip rows) get a dash for it: the patch follows every ScoreObj.getScore()
answer to String.valueOf or StringBuilder.append and sends that call through SpoilerScores. A standings page that is open at full time shows its rows again when the app reads the table again.

Standings rule: a table hides while one of its rows is playing a marked match (liveGameId) or, for a marked
competition, any match; also when the app last saw the marked match playing (at most 6 hours after kickoff). With
"Keep final scores hidden" the table of a marked match stays hidden from kickoff, a marked competition's always. The
teams, competition and kickoff of a marked match are kept in morphe_spoiler_free for this.

The manifest has no android:process at all and no widget receiver, so pushes are handled in the app's own process and
always see the current marks.

2026-12-26 (15.0.4): first emulator run of Spoiler-free mode, with a live NBA match. PASS: marking hides the score in the
list, the header, the collapsed header and the share sheet; the box score, stats, standings and Buzz tabs go; all of it
survives a cold start; a finished match shows its result and has no eye; the patch works without the others. FAIL, and
what was changed:

- Details showed "season leaders" with the live numbers of the match. The branch of a match that has not started calls
  t08.j, whose cards (k) draw GameObj.topPerformers; live updates replace that list and only the title depends on the
  branch. t08.j answers an empty list for a hidden match: pitchers, goalies, leaders and the box score button go too.
- The header showed "Q3, 00:08", the fouls and "BONUS". Status: GameExtensionsKt's two status texts (f, and c with
  baseball's inning) answer a no-break space, the app's own blank; c2b.a (every second) and fgh.w (other match rows)
  write a clock themselves and stop first; the row with set scores (oy7.b, tennis and volleyball) writes the status name
  itself and now asks too. All follow "Hide match status". Fouls, hockey's power play and shots follow
  "Hide scores on match pages"; possession (also tennis' serve) and baseball's bases, balls and outs are drawn in rows
  too and hide with that switch or the one for lists. So do red cards, last goal and VAR, which only asked the lists'.
- No eye on a competition page: "entityTypeTag" holds the app's page enum wg0 (LEAGUE 1, TEAM 2, GAME 3, ATHLETE 5), not
  eDashboardEntityType (SportType 1, Competition 3). The patch reads LEAGUE's number from the activity's own default.
- The standings page of the match's league was blank. zzi.a leaves out every group without a row, so a hidden table with
  groups had no card at all; one without groups (zzi.c) keeps its header. zzi.a now gets the real rows, of which it reads
  only the group number, and the rows of each group (zzi.d) stay hidden: the page shows the groups with empty tables, and
  below them the group's matches where the stage lists those.

Not covered: the serve mark of the scoreboard card (e58.B, not in the Details of a hidden match), the header text of a
suspended match (p7d.j), and baseball's inning when only "Hide match status" is on (rn1.a draws it with the bases).

The fixes on the emulator (same day, NBA and volleyball matches): PASS. No clock, fouls, BONUS or leaders card over 36 seconds;
each switch brings back only its own part; the eye on a competition page hides, survives a restart and un-marks; standings show
the groups with empty tables; volleyball rows show no score or set; a finished match stays hidden with "Keep final scores
hidden" and shows its result without. Not seen: a live tennis match, matches listed below the standings.
Known gaps, not fixed: a finished match has no eye on its page, so it cannot be un-marked there; its header says that the match is
over although "Hide match status" is on; the win-loss record under the team names goes up after the match, which gives the winner
away; the live spread chip hints at who leads.

**2026-12-26.** The app's own in-app alert banner follows Spoiler-free mode: the hook is at the one method that shows it (15.0.4:
ci9.e(Context, gi9), called from ai9.emit and the queue in hz1.invoke); it is made from GamesObj.getNotifications(), not from a push. With
two banners up, a blocked alert still dismisses the oldest. Default match tab and Copy match details ask "Hide scores on match pages"
instead of the master switch, a main tab failure shows on the rows that are on, and marked competitions get their name from the
page (jfi.w0()).

2026-12-27 (owner): "Spoof signature" stays unselected for now; the owner decides after the test below.
Runtime (2026-12-27, emulator, fresh installs, no sign-in): without "Spoof signature" Firebase Installations answers 403 and the app stores
no push token, the same as the re-signed stock app; with it the app stores one. An alert itself was not seen. FotMob and Flashscore
store a push token without any signature patch.
2026-12-27: names in the Patch settings dialogs and typed text were white on white in this app; the dialogs now set their own text colour
(checked on the emulator).
