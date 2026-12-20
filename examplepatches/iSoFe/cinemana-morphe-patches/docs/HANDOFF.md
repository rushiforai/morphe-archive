# Stage 92 — tablet subtitle panel and playback overlay cleanup

Requires Stage91. CC and player settings use the compact left anchored subtitle
panel; actual native builders provide toggle, language, font size and From File
action. Original sheet remains fallback and modern player preference still works.
Seek HUD renders an animated chevron and signed requested interval; original
seek animation callback and native seek timing are unchanged. Native episode
open/close hooks hide only overlapping controls, restoring prior states on
close/detach. No server, playback engine, download, image or theme table changes.
APK anchors verified on original 5.3.3 and user's v1.54.0; Java syntax and
visual accumulation tests passed. Full Gradle and Android device verification
required. Test Arabic/English, theme accents, toggle/language/font size/file,
episode list opening/closing, skip intro restoration, 3/5/10s and reduced motion.

# Stage 91 — player seek choices follow Stage90 settings

Requires Stage90. Audit of user's v1.54.0 APK shows jb.Z patched correctly but
ld3.invoke still builds the eight original seek rows. Stage91 guards exact
5.3.3 list builder and row flag, uses saved choices through player's own
context, retains active value until changed, invokes the original native
ed3.e row creator and callback. Native and modern menus now share choices.
Selected row marked via q10.n; native seeking uses same getter. Locale fixes
for menu/shortcut/HUD; remove stale player menu keepalive when detached.
Test 3/5/10 in both menus and select 3, measure ±3 s; verify selection after
reopen, reset/restore, native fallback by disabling modern menu, language,
12 choices scrolling. No server changes. JVM tests and APK structural checks
passed; CI/device build not performed locally.

# Stage 90 — settings icons and custom seek intervals

Requires Stage89. Settings categories and chevrons share AccountLayout69
outline glyphs. Player and gestures > Playback > Seek interval choices accepts
1–60 seconds, max 12, saves sorted choices (cancel changes nothing); reset
restores native defaults. Select the active value under native General settings.
Removed active interval remains visible temporarily until another selection.
Native jb.Z list injection guarded by original registers and opcodes; original
listener/persistence/player remain unchanged. Test on tablet with 3/5/10 and
select 3, then verify actual forward/back seek; test remove, cancel, restore,
RTL, theme and backup. No download, image, cache or server changes.

# Stage 89 — shared app identity

Stage88 baseline required. Fixed seven LocalPlayr swatches plus Original and
Android 12+ Material You (wallpaper accent, dark/light tones). No HEX editor
or separate player color selector. Old arbitrary RGB -> Original; old player
accent backup key accepted but ignored. One central palette feeds existing
native resource overrides and modern views, lightly tints surfaces including
Ocean, preserves AMOLED black. Native gradientShade2–6 preserve opacity;
known native tabs and player seekbar receive scoped tints; former hardcoded
purple speed/hold/gesture accents are routed to the palette. Native download
error/status and artwork/video/subtitle colors untouched. Existing locale guard
and task-only Restart retained; actual native UI coverage, theme switching and
language must be verified on tablet after CI. Preview is immediate but native
views need reopen, unlike Compose. Material You follows wallpaper colors on
palette application, not a port of all Material3 components. No server deploy.

# Stage 88 — locale preservation, restart UX and cohesive settings

Stage87 device logs confirm native 12 color resources were applied, but user
reports English UI despite Arabic preference, incomplete accent propagation
and native-looking settings dialogs. Theme changes no longer wrap the
AppCompat delegate context or force uiMode. Font override alone explicitly
preserves locales and layout direction. Read-only native key_app_language
(pinned uj2.a / df3.a, package_preferences, default ar) repairs ar/en mismatch;
no native language writes. Resource provider checks both locale list and
settings_txt translation before/after; reverts and blocks same failed palette
if affected. Logs language, expected language, font and repair status only.
Custom settings dialog component replaces all eight AlertDialog builders
in UnifiedSettings84; confirmed existing native dialog hooks style chrome
only, preserve native adapter/listeners. LocalPlayr-inspired accent/selection
tokens, selected rows, switches, filter action, native bottom nav checked
state and detail play icon. Explicit custom swatches are accent, not background.
Restart UI now/later and persistent in-session apply banner, using verified
launcher intent for same package with task flags only; no process kill, no
service stop or download state access. Settings preview remains immediate.
All 39 patch options have source consumers, not proof of device functionality.
No server/artwork/download/playback logic or preference formats modified.
Device validation of language, theme switching, dialog sizing and task restart
while downloads are active remains required. Third-party/native dialogs not
covered by existing hooks intentionally remain unchanged.

# Stage 87 — app-wide theme engine and settings refinement

Uses LocalPlayr's organization, palette preview/swatches and separate player
accent as inspiration, not its application code or playback architecture.
Adds Dark and System presets while retaining numeric IDs of existing themes.
Android 11+ public ResourcesLoader overrides only 12 verified native semantic
color resources of Cinemana 5.3.3; applies at activity attach and on settings
changes, validates resolved colors and falls back on error. Existing screens
may require reopening/restart. Hardcoded/third-party colors and artwork/player
contrast are deliberately not blindly recolored. Older Android retains patch
palette behavior. Font is scoped to Cinemana activity contexts.
Settings preview rebuilds immediately, folds advanced controls, and adds a
functional swap of the brightness/volume gesture sides (default unchanged).
Native General theme choice remains effective under Original mode.
No changes to downloader logic, cache, image resolution, matching, server,
native playback callbacks or existing stored preferences. Default visual
layout retained. Android build and device verification still required.
Default playback speed, redesigned subtitle preview and file backup remain
deferred rather than adding unverified controls.

# Stage 86 — unified settings completion (safe scope)

Native General/Filter/Subtitles preserved; five consolidated customization
sections. Native playback quality preference and autoplay keys verified in
original 5.3.3 APK. Download quality highlight and optional last-choice memory
only; no automatic transfer. Hold-speed, floating nav, TMDb visible artwork
switches; patch-only clipboard backup/import and reset by section. Clear only
exact temporary patch image cache files; last-opened-title refresh is local
metadata only (shared worker TTL unchanged). No server/quality/matching or
scheduler changes. Compatibility toggles retained. Android build/device pending.

# Stage 85 — appearance customization

Three new settings routes with original defaults and reset. Modernized screens
can use Ocean/current, AMOLED, Graphite or Light; native General still owns
native appearance. Custom accent and independent player accent, local-only
font context (r9 exact lifecycle guard), sizing, story, animations, optional
shortcuts and native menu fallback. Full restart recommended. No server,
artwork quality, cache or downloader logic changes. Build and device pending.

# Stage 84 — unified settings foundation

One original account Settings entry, still using native SettingsActivity.
Preserve all three native sections. Add four customization sections with
landscape side navigation within the new dialog, and stacked compact navigation.
Separate local preferences with exact previous defaults for gestures, hold
speed, initial season quality, logo language order and home Continue watching.
Diagnostic export moved to Advanced; reset only the patch preference file.
Minimal account depends on Modern settings to provide this entry.
No downloader queue, native data, cache, matching, image quality or server
changes. Full theme/customization controls deferred. Verify build/device.

# Stage 83 — continue watching
Tablet landscape only; adds an optional local shelf below native slider dots
and changes only the existing custom Watch now action when native progress
and episode identity are verified. Account-scoped bounded recency index
contains no progress or video URLs; original DAO is the source of truth.
Old unscoped history is not imported; observe new playback. Home cards use
native artwork and native launch (no direct stream URL). No server changes.
Build and real device playback/download/account isolation validation pending.

# Stage 82 — adaptive story height
Owner screenshots showed empty or short Cinemana stories retaining the old
three-line reserved space. Collapse empty/whitespace-only stories with
GONE (including the story margin), use the natural measured TextView height
for one to three lines, and preserve the existing three-line mask, tap to
expand and collapse for longer stories. No other details geometry, metadata,
artwork, cache, download or server changes. Device validation pending.

# Stage 81 — artwork latency and verified identity reuse
The owner's Stage80 report showed roughly 1.4s median bundle time and 0.64s
median network image time; measurements are separate, not guaranteed visible
latency. UI now requests a hero-only bundle, keeps existing single-flight,
and starts the season independently for visible episode cards. Bounded queues
cancel obsolete UI consumers without interrupting shared requests. Reuse
usable stale paths while refreshing in the background; no change to image
sizes, language preference, verified matching rules or download path. Server
adds a typed verified IMDb index in existing D1, with the same free limits.
Deploy automatically through Stage74. Test device timing and all existing
artwork/download behavior before treating this as production-validated.

# Stage 80 — filter apply caption and year gesture travel
Owner screenshot shows split styling correctly but crop on native apply
button. Reserve scaled height, reset only its native vertical insets and
padding reversibly. Shorten picker selector travel by about 30%, respecting
large fonts and keeping native year selection and callbacks. Device tests
pending, no other patch changes.

# Stage 79 — adapt filter font and refine native visuals
Stage78 report confirmed filter native mode at fontScale 1.25 despite valid
tablet width and verified structure. Remove arbitrary font cutoff; derive
minimum geometry from scaled text, retain scroll and genuine width fallback.
Style native widgets reversibly; no new controls, callbacks, or system setting
changes. Preserve native values and previous patches. Device verification pending.

# Stage 78 — persistent diagnostics and manual export
Owner requested stronger logs after repeated newest-process-only live exports.
Do not alter filter geometry until the runtime cause is known. Keep bounded
local journal across normal process restarts, capture stage and PID, lifecycle,
native exception summary, download diagnostics and existing patch timings.
Morphe settings provides manual export of a distinct report; the old live file
stays compatible. No server changes. Test on device before claiming success.

# Stage 77b — filter activation and targeted diagnostics
Owner reported original filter UI on v1.46.0. Uploaded APK verified Stage77
native hooks in u4, all five other page hooks, popup, sheet creation, and
three dialog calls; no UI77 error in live logs, but Stage77 lacked success
or fallback measurements. Exact runtime cause not proven. Make filter setup
attach-aware, match original filter owner/root, retry after native measurement,
permit actual 600dp content width for landscape tablets including localized ROM
configuration differences, widen only the verified filter sheet if its native
coordinator is substantially wider, and restore original sheet width on
fallback/rotation. Keep same native views and controls. Bounded UI77b diagnostic
events record hook, measured dp, fallback, applied and other scoped surfaces.
No new patch or changes to previous patches, downloads or server. Device/CI
verification pending.

# Stage 77 — modern native menus and landscape filter split
Owner chose mockup 3: native year controls on start side (right in Arabic),
category/rating/staff stacked on other side, original apply button full width.
Only landscape tablet (smallest width >=600dp, measured filter >=720dp, normal
font scale). Same original views/IDs, parents, listeners, values, native wheel,
slider, spinner, edit field and apply/clear/close. Original params restored in
portrait/compact space; keep scroll if keyboard/short height, original numeric
slider tooltip and wheel item count rather than changing native behavior.
Scoped popup for search category; native detail-origin list sheet only (not
shared download/cast sheet instances); three remaining confirmed native dialog
call sites; native status spinner tint in five pages. Native text toast styling
only on Android <30 for allowlisted owners; OS-managed modern toast unchanged.
No server, downloads, player, login, previous patch code or version edits.
Original APK layouts and dex call sites verified, geometry and script tests
performed. Android compile/device tests pending; no Worker redeploy.

# Stage 76 — minimal interface polish
Requires Stage75 modern settings source baseline. Adds independent default-on
Minimal interface polish patch: native settings toolbar, logout confirmation,
advanced search filter headings/buttons, scoped empty states and retry controls
in notifications, subscriptions and native list details. No data, navigation,
listeners, visibility, native picker values, downloads, player, image quality,
cache or deployment changes. No shared/global dialog hooks. Morphe settings,
staff/login and other screens are not touched. Original 5.3.3 call sites and
layouts inspected; local script tests only, CI compile/device checks pending.

# Stage 75 follow-up — modern settings and native comments hidden
Owner confirmed the original comments service was permanently retired. Restore
DetailsHeroPatch.kt exactly to Stage74: no comments visibility override. Add one
optional/default-on Modern settings and subscriptions patch, scoped to the
original settings list, general, filter, subtitle, profile edit and subscription
item. Native widgets, data bindings, options, IDs, validation, picture URLs,
clicks and navigation remain. Settings-owned dialogs get only a visual window
background; leave actual pickers, values, buttons and callbacks unchanged.
Use original palette/responsive layouts, no unrelated screens or server changes.
The profile keeps a single-column form to avoid overlapping native validation
messages. No new settings or replacement subtitle slider. Test device navigation,
light/dark, RTL/LTR, landscape/portrait, native form and all settings; build pending.

# Stage 75 — restore native Show Comments button
Both original and modified 5.3.3 hide comments. The native detail binding
kl1.i reads VideoModel.showComments and sets the original button visibility.
For the loaded-model branch only, replace that one boolean read with true
in its temporary register. Do not change the model, click handler, navigation,
login, API or download/artwork behavior. Native q0 selector 6 calls d15.n()
with the current VideoIDArg. Client restoration does not prove the old
comments service still works; check movies, series, and opening comments
on device. No Worker redeploy needed.

# Stage 74 — automatic free cache deployment
Deploy free TMDb cache now runs on main changes to server files (excluding
Markdown) or its own deployment workflow. Manual confirmed deployment remains
for initial setup/recovery. No app-only or release metadata deploys. Same
existing Free Worker/D1, secrets, tests, concurrency and quotas. Initial
setup commit automatically deploys Stage73 server; check Actions success.
No Android/runtime/paid-service changes.

# Stage 73 — artwork recovery and repeat cache speed
Device timings confirmed 3 bundles and 26 image transfers. Replaced global
30s remote gate with exact-request cooldown, added bounded visible-image
retries and local timing/failure log events. Complete verified Worker
bundles may be cached at the same edge for 300s; partial not cached.
Deploy free TMDb cache manually after push, then build/install Morphe.
No image size/quality, storage format, download or account layout changes.
The initial outage was not recorded; verify transient recovery and speed
on the real device. Worker fixtures pass; Android build pending.

# Stage 72 — series subscription icon
User clarified subscriptions are followed series/new-episode notifications,
not payments. Only AccountLayout69 Symbol case 1 changes from card to outline
TV; no other icon, layout, action, cache or download code changes.

# Stage 71 — account verifier repair
Both real device crash logs report VerifyError in jg3.onViewCreated: v2 is
xv2, not View, at the Stage69 return hook. Original APK disassembly confirms
p1=v2 is reused at code unit 11. AccountLayoutPatch now validates the exact
5.3.3 instruction sequence and inserts directly after native super call,
before p1 is overwritten. AccountLayout69 UI, TMDb cache and downloads
unchanged. Device verification pending; see STATUS Stage71.

# Stage 70b — live shared TMDb metadata
The owner deployed the Free Worker and D1. Activation script requires a live
health check and two complete known artwork bundles plus a lookup before
changing the Android client; initial live checks failed with HTTP 503, so the
isolated Cloudflare probe confirmed redirect=manual works (HTTP 200);
redirect=error failed immediately. Worker uses manual mode and rejects 3xx.
The client uses the public Worker URL, removes the prior embedded credential,
and retains local metadata, encoded image cache, native fallback, all image
sizes, downloads and playback unchanged. No build/device success claimed.
See STATUS Stage70b and services/tmdb-cache/README.md.

# Stage 70a — image queue and free shared cache preparation
User explicitly approves free-only performance work; preserve artwork quality
and previous stages. TmdbImages and EpisodeStills now bound/cancel stale queued
requests, prune only our metadata, and log timing/size; unchanged image sizes,
offline artwork and native downloader. Optional remote client defaults OFF
until verified deployment. Worker+D1 schema/manual GitHub workflow in
services/tmdb-cache, see README for once-only owner setup and Stage70b activation.
No server deployed and no new API key added. Respect TMDb licensing and keep
the Cloudflare account Free. Local Java stub/queue and Node fixtures only,
not Android CI, live Cloudflare or device measurements. See STATUS Stage70a.

# Stage 69 — Minimal full-width account page
Stage 68 initially accepted by user: several background/foreground cycles
without the completed-download bug. Keep existing patch intact.
AccountLayoutPatch hooks jg3.onViewCreated p1; AccountLayout69 styles only the
native profile hierarchy, 16dp margins, monochrome outline icons and grouped
surface, original order and native callbacks. Both profile XML variants
verified. All original options stay; Morphe settings is the sole new entry
after Settings and shows an explanatory dialog until its preferences are
separately approved. Discover native destination/labels kept, decorative logos
replaced by grid icon. No UI outside account, data or queue changes.
See STATUS Stage 69 for local APK, Java mock and script checks and device
regression checklist. CI/device validation pending.

# Stage 68 — Protect completed downloads (native disconnect)
Original 5.3.3 and actual v1.42.4 both contain rd4.disconnected -> sd4.t:
all native DB downloads are assigned ERROR, even COMPLETED. The periodic
native status worker can turn those erroneous records into PROGRESS.
Independent default-on CompletedDownloadsPatch guards the mutation by
native pw0.c()Z; completed records skip both assignment and DB write.
Unfinished/error/paused records and existing queue/UI/engine code stay
native and unchanged. No aggressive database repair or file changes.
The exact disconnect was not captured in the device log; the identified
code defect matches the symptom. See STATUS Stage 68 for the device regression
checks and concurrent-snapshot limitation. Local static/fixture checks only;
CI and real tablet confirmation pending.

# Stage 67c — Collection lifecycle and UI diagnostics
Device v1.42.3 showed two-column blank collection cards after group -> Items ->
Collections. Inspected original and actual modified APK: native grid is two
columns; listPage and bindGroup hooks really are present. Install list state
even detached, re-read actual manager at attach/visible layout, repair measured
group geometry and missing native metadata/artwork submission without replacing
the adapter. Keep prior tab/queue/playback design and original cache.
Independent bounded Downloads UI events in automatic Cinemana-Morphe-live.txt.
See STATUS Stage 67c; local mock/script tests are not actual APK/device proof.

# Stage 67b — Downloads tab restore, RTL and cancellation
User confirmed Stage 67a device install; queue capsule visible, but group ->
Items still selected wrong content. APK confirms ViewPager2.c(IZ) is the
direct switch and prior two-argument setCurrentItem did not exist. Fix physical
and logical page restore, distinct menu icon views and RTL season/duration.
Paused old menu is gx0.t; intercept only that sheet. Queue cancel is explicit,
native-backed and blocks resume while cleanup is pending. Previously seen
missing native records are retired after confirmation, not restarted.
See STATUS Stage 67b for tests, native method chain, and late-registration
limitation. Do not treat mock tests as an actual build.

# Stage 67 — Downloads queue, tab return and duration
Stage 67a: CI reported a Java nested Entry type clash in DownloadDuration67;
renamed to DurationEntry and explicitly qualified the generic override.
No runtime/feature change; CI and device test still required.
Stage 66 device showed queue-only solid band/capsule clipping, disappearing
capsule after collection -> Items, and reversed desired item margins. Stage 67
uses explicit Downloads clearance ownership instead of host fallback padding,
transparent queue, bounded native tab restoration and local video metadata on a
worker; user expects episode/season first, duration next, size/quality below.
See STATUS Stage 67 for scope and actual tablet test checklist. No original
cache changes. The script syncs main before patching and uses a conventional
fix commit for semantic release. CI/actual APK/device unverified locally.

# Stage 66 — Downloads layout corrections
Fix clipped capsule using visible window bounds, collapse unused tab toolbar,
compact anchored action menus, align size/quality with episode text. Preserve
play artwork, native actions, Stage64 queue and original cache. See STATUS Stage 66.
Local shell checks only; CI/device confirmation pending.

# Stage 65 — native Downloads redesign and collection actions
Stage 64 real device log confirmed eight native DB COMPLETED records across two
series, with queue empty at the end. Stage 65 changes only Downloads plus small
persistent episode artwork and a read/control snapshot of the existing scheduler.
Native adapters, DAO, playback and manager are retained; portrait rows remain native.
The tablet page uses a three-icon floating vertical capsule, wider episode stills
and square collection thumbnails. Completed movies can be added/moved/removed
without deleting video files. Empty collections can open; return restores group tab.
Waiting season jobs can be cancelled; manual tasks use existing native controls.
Independent artwork directory: files/morphe_download_art65, JPEG <=48 KiB,
TMDb w300 actual still only, 64 MiB bounded; no change to original cache.
Check real device in Arabic/English and airplane mode; see STATUS Stage 65 for
testing and limitations. Local tests do NOT establish APK build or runtime success.
Send rolling Download/Cinemana-Morphe/Cinemana-Morphe-live.txt for diagnosis.

# Stage 64 — global season queue and headless native download preparation
Separate season batches with a shared three-slot scheduler, exact/lower native
qualities and a five-second gap after actual bytes. No matching details screen
required. Native q15 metadata/transcode sources and queue-only IdleDownloadScope
context hook preserve wx1 / original download pipeline and native permission
gate. Do not claim success before CI and actual device tests. Queue is RAM only,
not a durable service. See STATUS Stage 64. Send the rolling
Download/Cinemana-Morphe/Cinemana-Morphe-live.txt while the app remains running;
the new bounded Season64 section identifies the preparation, coroutine, manager,
DAO and transfer lifecycle. Native Downloads redesign remains deferred.

# Stage 63 — RTL lists, instant memory preview, capsule padding
Native localized Favorites label decides row/header direction rather than
the native container's inherited direction. See All is on the opposite side
and localized. At most 30 native models are held in RAM for the current
user/language, available for immediate reuse for 10 minutes; background
refresh still uses the native first-page request. No permanent cache.
The floating capsule removes duplicated vertical inset padding inside its
56dp frame, while keeping Stage 62's system gesture transparency and native
portrait padding. See STATUS Stage 63 for device checks.

# Stage 62 — account lists and bottom gesture edge
Account > Lists has three landscape-tablet preview rows (Favorites, Watch later,
Watched). Native by4 view models each load only page zero; original routes and
full-list pages stay intact. Watched series labels separate Sxx Exx from title.
10+ means a full first page, not an exact count. No changes to the categories
layout or the original app caches. Gesture-mode windows on API 30+ extend behind
the transparent system handle; capsule and safe scrolling use the overlap inset.
Portrait and phone list layouts remain original. Device verification is still
required; see STATUS Stage 62.

# Stage 61 — compact notification cards (landscape tablets)
Native Account > Notifications rows use a small 60x90dp poster, title at
18sp, season/episode at 14sp and date at 12sp. The play decoration is hidden.
The original whole-row click still opens work details. Native recycler,
network requests, data binding, portrait and phone layout are retained.
Check long titles, rotation, scrolling and opening details from every part
of a row. Other Account pages remain unchanged.

# Stage 60 — transparent Android navigation bar
The existing Transparent status bar patch also clears the native Android
navigation bar color, divider (API 28+) and contrast scrim (API 29+).
Native navigation layout/insets, app capsule, scrolling and immersive player
behavior are unchanged. Confirm both system navigation modes on the tablet.

# Stage 59 — five native work columns in landscape categories
Only category movie/TV results use five columns on landscape tablets. The
original category grid, native category-detail page, poster design, filtering,
pagination, scroll gestures, floating navigation and logging remain unchanged.
Check movies and TV in a category, native scroll and portrait rotation.

# Selective rollback — original categories, floating navigation and logging retained
Active categories implementation is Stage 53 only. The side-by-side integrated
browser and its related performance/touch changes are removed. Floating capsule
and automatic live logging remain enabled separately. Test native categories,
opening a category, scrolling, navigation and rotation; check the live log.

# UPDATE v27 (17 December 2026) - READ FIRST
Stage 53 changes only the native categories page on landscape tablets:
four columns, two full rows in the recycler viewport, native vertical scroll,
existing category cards, images, labels, actions, order and navigation.
Uses ni1.i -> fo3.c native span binding and original GridLayoutManager.
Portrait/phones stay original. Check landscape/portrait rotation and tapping
categories on the tablet. Gradle wrapper cannot download in local environment;
do not claim full build success until CI completes.

# UPDATE v26 (17 December 2026) - READ FIRST
Stage 52 extends the Stage 51 compact quality popup to the movie hero
download button on landscape tablets, using the same Menu and native
callback. The TV hero/season download remains separate. Test one movie
and one episode, real quality choices, selection/dismissal, native Downloads,
and the Stage 50 season batch. Phone and portrait retain original behavior.

# UPDATE v25 (17 December 2026) - READ FIRST
Stage 51 replaces only the manual individual episode quality chooser in
landscape tablet details and all-episodes pages with a small anchored menu.
Uses actual qualities and the original selection/cancel callbacks, preserving
Stage 50 batch priority. If the anchor is unavailable, native chooser fallback.
Check actual tablet arrow anchoring, one-tap download and outside dismissal.
Movies, portrait, and season download remain unchanged.

# UPDATE v24 (17 December 2026) - READ FIRST
Stage 50 starts the 5-second gap on observed file bytes, reconciles stale
native DB errors with actual FileDownloader state, and adds native same-task
pause/resume per episode and all selected jobs. First launch is immediate;
three-slot cap retained. Test actual device pause/resume after all paused,
including native Downloads, notifications and progress recovery.
New starts still need the matching details screen; future settings deferred.

# UPDATE v23 (17 December 2026) - READ FIRST
Apply after Stage 48. Compact centered progress dialog uses actual native
download records, three batch slots and a minimum 3 s native-start interval.
The native details handler still selects the target episode; it is not a
detached service. Return to the matching details page if more jobs are queued
while browsing elsewhere. Native Downloads remains the source of truth for
the transfer itself. Device-test the dialog footer, 240p/2160p popup, three
parallel registrations, progress bytes, hiding/reopening and stop remaining.
Future configuration of quality/start interval/max concurrent transfers is
deferred.

# UPDATE v22 (17 December 2026) - READ FIRST
Stage 48 routes season download through the original per-episode button
handler, derives quality choices from actual transcodes, and distinguishes
requested vs registered native downloads. Pending next starts pause away from
the series page. Single-episode quality redesign and external cache remain deferred.


# UPDATE v21 (17 December 2026) - READ FIRST
Stage 47 moves season metadata and native Rx subscription to a cancellable
background worker after the Stage 46 device NetworkOnMainThreadException.
The Stage 46 layout and per-episode quality redesign deferral remain unchanged.


# UPDATE v20 (17 December 2026) - READ FIRST
Stage 46 addresses the Stage 45 first-download null status reflection bug,
restores the original hero circle, and moves quality into the dialog footer.
The individual episode quality sheet and external cache remain deferred.


# UPDATE v19 (17 December 2026) - READ FIRST
Stage 45 adds the tablet-landscape season download picker with a single-job
native completion gate, exact-or-lower quality, and explicit skip/stop policy.
Single-episode quality redesign and external TMDb cache remain deferred.
The pending batch is in-memory and requires the details page to remain attached.


# UPDATE v18 (17 December 2026) - READ FIRST
Stage 44 supersedes Stage 43's one-title override: there are NO hardcoded series
or movie identities. The shared lookup automatically checks native IMDb references,
type, names, translations, release-year evidence and ambiguity. Stage 43's specific
mapping is historical only. Image layout, cache size and buttons are unchanged.

# UPDATE v17 (17 December 2026) - READ FIRST
Stage 43 fixes failed TMDb identity lookup (Oops! I'm in Jail is directly mapped
to the user-confirmed TMDb 301874 with year/title or verified IMDb tt38628094).
Generic lookup also tries normalized queries and bounded alternative-title matching,
with short-lived in-memory miss suppression. No layout or persistent cache changes.

# UPDATE v16 (17 December 2026) - READ FIRST
Stage 42 fixes TMDb episode images hidden below the native poster in the Stage 41
View All dialog. Same TMDb resolver, fallback, cache, input and layout; only the image
elevation is corrected to match the working horizontal details row.

# UPDATE v15 (16 December 2026) - READ FIRST
Stage 41: landscape tablet View All episodes uses a compact two-column native
RecyclerView with a season dropdown. The original information, playback and download
actions are preserved. Phone/portrait and the details-page horizontal row remain native
to their previous stages. External TMDb cache remains deferred.
See STATUS.md for APK verification and real-device test checklist.

# UPDATE v14 (16 December 2026) - READ FIRST
Stage 40: transparent status bar across app activities, fixed native Watch Now banner
navigation, and circular tablet-banner watch-later +/check button using the real native
account/list service. Stage 39 touch issue not reproduced by user so far.
See STATUS.md for exact APK callbacks, tests and pending real-device verification.
No external cache or season changes.

# UPDATE v13 (16 December 2026) - READ FIRST
Stage 38 season selection is user-confirmed fixed. Stage 39 targets the remaining
direction-specific touch interruption near the bottom of the details page:
disable legacy vertical edge stretch and detach the hidden AppBar's touch behavior.
No change to the season selector, layout or cache. See STATUS.md. Hardware verification pending.

# UPDATE v12 (16 December 2026) - READ FIRST
Stage 38 corrects Stage 37's mistaken play callback: native c32.a(VideoModel,View)
is the card text/info route, d15.l2 is never used by the selector. Scoped gesture
arbitration addresses premature ancestor locks and a horizontal row still settling.
Java fixtures and isolated script test; CI and actual tablet verification required.
No cache, visual layout, or automatic entry resume changes. See STATUS.md.

# UPDATE v11 (16 December 2026) - READ FIRST
Stage 37: rounded season selector replaces Episodes heading and native visible tabs, opens
episode information using native history without playback, exact votes through 10,000,
and fade only for stories beyond three lines. See STATUS.md for same-ID playback guard
and native fallback for nonstandard seasons. CI and device verification required.
External cache and automatic entry resume remain deferred.

# UPDATE v10 (16 December 2026) - READ FIRST
Stage 36 fixes a suspected episode-touch interception conflict and replaces movie season-zero with runtime.
Stage 35 user-confirmed; Stage 36 hardware verification pending. Season dropdown and external cache remain deferred.
See STATUS.md for the exact sources and tests.

# UPDATE v9 (16 December 2026) - READ FIRST
Stage 35 stabilizes the details host and reserves the season area; a two-line expandable story fades the third line.
External caching is documented as deferred; neither the patch cache nor the native cache changed.
CI and tablet confirmation required; see STATUS.md for testing and limitations.

# UPDATE v8 (16 December 2026) - READ FIRST
Stage 34 replaces the three independent artwork lookups with TmdbImages and adds local progressive placeholders;
see STATUS.md. Stage 33 layout is unchanged. Verify both of the user's problem series, switching episodes,
the logo preference, scrolling/recycling, cold and cached loading, movies, and missing artwork. If failed,
collect TMDb34 lines from the debug panel. CI and tablet verification are still required.
Follow the one-stage script and short Iraqi Arabic handoff rules below.

# UPDATE v7 (16 December 2026) - READ FIRST
Stage 33 build fix: removed the unsupported LayoutTransition.cancel() call; CI retry needed.
Stage 33 implements the approved cast and related-title rows (tablet landscape); see the final section of STATUS.md.
Not built here (Gradle download blocked), NOT confirmed on tablet. New default Details cast and related rows for tablets
patch, without replacing the app's adapters/listeners. Keep Home, episodes, player and portrait untouched. Test cast photos
and horizontal scrolling, staff columns, related cards and original View All navigation. Read the DetailsSections debug lines
if something fails. Stage 32 has not yet been explicitly confirmed in this conversation. The one-stage script and
short Iraqi Arabic handoff rules of v6/v5 remain.

# UPDATE v6 (15 December 2026) - READ FIRST, wins over v5 and older
Same start as v5: read this, then docs/STATUS.md, check the code in the repo zip, reply in Iraqi Arabic, short:
where we are, the next step, ONE question. Work method of v5 stays (one stageN script, "built, not confirmed").

## Google login: SOLVED, it was not the patches
- The user had a CLONE of the original Cinemana installed next to the patched app. The clone owned the Android account type
  com.shabakaty, so Android refused the patched app: SecurityException "cannot explicitly add accounts of type com.shabakaty".
  The app's Rx chain swallowed it, so the circle spun for ever. After he deleted the clone, sign-in worked at once.
- If he installs a clone again for comparing, sign-in fails again while it is there.
- GmsCore support stays. The LoginDebug patch is removed in stage 19. The old "spins on and off for years" bug of the original
  app is not proven to have the same cause, only this case is.

## Details page (tablet landscape): state
- Seen working on the tablet (screenshots): logo title, info line, chips, story, row 1 and the likes|dislikes and trailer row.
- Portrait keeps the app's ORIGINAL design on purpose (maybe later).
- Stage 19 (built, not confirmed): one 440dp block for both rows; row 2 = three equal-height capsules (votes, trailer, subscribe),
  subscribe moved there from the episodes heading; watch-later icon centred; old views hidden again before each frame.
- The "rx error NoSuchElementException r15.accept" lines are from the app's own details view model (shown only because
  LoginDebug printed lost Rx errors). Not investigated. Look there only if the page misbehaves.
- Still to design (user sent screenshots): episodes heading and season chips, cast (low quality avatars, placeholders),
  director/writer lines, similar titles (huge posters).

## Next
1. Read the user's test of stage 19.
2. Home banner "شاهد الآن" button; categories page message (ask for a screen recording).
3. Cleanup at the end: DebugLog + DEBUG flags, TMDb attribution and key.
4. Player items still unconfirmed (list in STATUS.md).

# UPDATE v5 (15 December 2026) - older than v6, still valid where v6 is silent
Read this, then docs/STATUS.md, then check the code in the attached repo zip. Reply in Iraqi Arabic, short:
where we are, the next step, ONE question. The user attaches: the latest repo zip, Cinemana-5_3_3.apk, and the
results of his tests (pasted text or screenshots).

## Rules for scripts (learned the hard way)
- One stageN_name.sh file and ONE command: bash ~/storage/downloads/stageN_name.sh
- Termux has NO /tmp: write temp files to "$HOME/.name". Test every script on a copy of the repo with an
  isolated HOME before giving it. If a script fails halfway, say what it already changed.
- Commit type: anything that changes the app = fix: or feat: (that makes a release). chore:/docs: makes NO release.
  Diagnostics also use fix:.
- Never say it works. Say "built, not confirmed" until he confirms on the tablet.
- A downloaded file can arrive as "name (1).sh": tell him to delete the old ones first.

## How he tests
- He is NOT signed in and will not sign in for now. Buttons that need an account (like, dislike, watch later,
  favourite) only open a login request: that is the expected result. Full test of them waits until login works.
- The app does not run with a VPN on.
- Debug messages vanish fast and he cannot copy them. LoginDebug copies the whole log to the clipboard.

## Details page (tablet landscape) - decided layout
Column at the start side of the hero: TMDb logo title (Arabic, else English, else text), rating/year/season, chips,
FULL story (no tap), then row 1 (right to left): play pill, favourite heart, watch later (+), download;
row 2: likes|dislikes capsule (like first, numbers like 56.8K), then the trailer. Age rating (TV-MA) and the
scissors are hidden with GONE (not removed, the app looks them up). Heart, +, download are circles 48dp.
- Moving the app's own views keeps their click logic. detach() must stop animations and layout transitions first,
  or removeView leaves the view attached ("already has a parent"): heart and trailer failed with that (stage 12/13).
- Open: confirm stage 13 (heart and trailer now moved?). The stage 12 build logs errors on the black debug panel.
- Later: the main download button should download the whole series in order (heavy, last).
- Still deferred: hero crop/fade and slow loading, season chips (he wants a very different design), cast,
  similar titles (both look bad), TMDb attribution.

## Open bugs noted by the user
- Home banner "شاهد الآن" button does nothing (broke with the redesign: it forwards a click to a detached view).
- The "الأقسام" (categories) page showed a long message he could not capture. Ask him to record the screen.
- Google login spins for ever, also in the ORIGINAL app (old, on and off, new accounts too; the website login works;
  the patched app signed in fine earlier the same day). Investigation, see below.

## Google login investigation (diagnostic patch LoginDebug, temporary, default on)
Chain in the APK: account picker -> GoogleLogin.handleGoogleSigninResult -> POST googleapis.com/oauth2/v4/token
(client id and secret come from the Shabakaty server) -> UserNetworkManager.loginUsingGoogle ->
getIdentityTokensUsingGoogle (account.shabakaty.com/core/connect/...) -> onResponseLogin -> fetchUserInfoByToken ->
onResponseUserInfo. Errors go to onErrorLogin / onErrorUserInfo (they call loginResult(false)).
Result so far: login 1 ok, Google code=200, Shabakaty token reply code=200 with body present. After that nothing
visible: "login 3b" (asking user info) was not seen, maybe missed. Theory: onResponseLogin throws inside the Rx chain
and the error is swallowed. Stage 17 adds "rx lost error" (hook on kv4 = UndeliverableException) and the clipboard
log. Next: read the pasted log. If nothing shows, hook the thread's uncaught handler, and the user info endpoint.
Remove the LoginDebug patch when done.

## Cleanup list for the end
DebugLog.java and the DEBUG flags (EpisodesRow, EpisodeStills, DetailsHero), LoginDebug, TMDb attribution,
the TMDb API key that sits in the Java files of a public repo.

## About him
Iraqi, 10-15 years of using Cinemana, very precise about design, decides the look himself ("professional,
cinematic, elegant"), wants to discuss before building, and notices every regression. He appreciates honest
"I don't know" over guessing. He works from a phone with Termux.

---

# UPDATE v4 (15 December 2026) - READ FIRST
This section wins over anything older below. docs/STATUS.md has the current state.

## Start of a new chat
Read this section and STATUS.md, check the code in the attached repo zip, then reply in Iraqi Arabic in a few
lines: where we are, the next stage, and ONE question. The user attaches: fresh repo zip, Cinemana-5_3_3.apk,
and screenshots. tools/cinetools.py is in the repo.

## Delivery method (the user insists on this)
- For every stage give him ONE .sh file (stageN_name.sh) and ONE command: bash ~/storage/downloads/stageN_name.sh
- The script does everything: `( set -e; cd ~/cinemana-morphe-patches; git pull --rebase origin main; guards;
  write/patch files (python3 with exact anchors); update docs/STATUS.md; git add; commit; push )`.
- Every stage script updates the docs. feat:/fix: makes a release, docs:/chore: does not.
- Test the script on a copy of the repo before giving it. Never say it works unless he confirmed it.

## Details page (tablet landscape): the current work
Target picture: docs/design/details_target.png (if present). The user's decisions override the picture:
- Hero content in one column on the right over the backdrop (today it is centred and scattered).
- Title = TMDb logo image: Arabic logo first, else English, else the title as text. Download one logo only.
- Below: rating, year, age rating (TV-MA), season/episode; category chips; description.
- Buttons must NOT follow the picture (he finds that design bad). Use the home banner style: white pill
  "شاهد الآن", 48dp, outlined play icon in the accent color. Proposed for the other two, not yet confirmed
  by him: 48dp translucent circles (+ watch later, download arrow), 8dp apart. Reuse the app's own views so
  their actions and states keep working.
- Likes and the scissors button stay as they are for now.
- The line "الصورة السينمائية من TMDb" in the picture was read as a design note, not page text.
  TMDb attribution still has to be added somewhere small at the end.

## Deferred (keep in mind, do not do now)
Hero crop (image sometimes not fully shown) and fade; slow hero image loading; more episode row changes;
season chips (he wants a very different design); cast; similar titles (both look very bad today).

## Home banner (HomeLayout.java + HomeLayoutPatch.kt)
Edge to edge, landscape 0.74 of screen height (image 0.64), portrait 16:9 plus 90dp, side fades 20dp, bottom fade,
corner shade, centred small dots, one banner per swipe (LinearSnapHelper -> PagerSnapHelper, phones too).
No "+" button and no 4K tag on the banner.

## Internals used (5.3.3)
- Banner page: root tag id "dataBinding" holds binding m52/h42, which holds the VideoModel.
- Details page: hook kl1.i; video comes from the view model (jl1.h0 -> u15, getter v()).
- Episodes: hook uj1.i (fragment_internal_season). R8 kept LinearLayoutManager(int, boolean) only.
- Poster has 8dp elevation; layers above it need 9dp.
- TMDb: /find by IMDb id, /tv/{id}/season/{n} for episode pictures. The API key is inside the Java files and
  this repo is public.

---

# HANDOFF (v2) - Cinemana + Morphe patches project (continue in a NEW chat)

> Written by Claude at the end of the SECOND long conversation, for the next Claude instance that continues with the
> same user. This file REPLACES the first HANDOFF.md (which stopped at repo v1.11.0).
> You have no memory of the previous chats: this file + the attached files are all you have.
> Treat what is written here as accurate, but VERIFY against the attached repo before relying on a detail.
> Where it says "UNCONFIRMED" the user never told us whether it works: ask him, do not assume.

---------------------------------------------------------------------------------------------------
## 0. What you should do first

1. Make sure you can run code (bash/python) and read uploaded files. If the zip attachments cannot be opened,
   tell the user to enable "Code execution and file creation" in Settings of this account, then continue.
2. Unzip the attachments:
   - `cinemana-morphe-patches*.zip` - the user's patches repo, the source of truth for current code (must be the
     LATEST one; the old v1.11.0 zip is outdated. If the zip in the chat looks old, tell him how to make a fresh one,
     see section 13).
   - `Cinemana-5_3_3.apk` - the app.
   - `analysis-tools.zip` -> `tools/cinetools.py` for inspecting the APK (section 9).
   - `localplayr*.zip` - his own Jetpack Compose player app, used as DESIGN reference (section 8).
   - optional: screenshots of his own web app (WekDrama) and of the Cinemana website, used as home page design reference.
3. Look at the repo (file list, the Kotlin patches, the Java extension files) and compare with section 5.
4. Reply in **Iraqi Arabic dialect**, SHORT (3-6 lines): confirm you understood where we are, mention the main
   pending items (section 5 "UNCONFIRMED" and section 10), then ask: **"شنو التعديلات اللي تريدها؟"**
   (one question only). Do NOT start building anything until the user says which stage/feature.

---------------------------------------------------------------------------------------------------
## 1. The user and how to work with him

- Iraqi, writes in Iraqi Arabic. Often DICTATES by voice, so messages can be long, run-on, have
  recognition errors, be in romanized Arabic or even come out in English. Example: he wrote "emulator" meaning the
  PLAYER (المشغّل); "ليكويد جلاس" etc. Confirm your reading of a strange word in one short line, then proceed.
- Reply in Arabic (Iraqi dialect, Arabic script) even if a message comes out in English: he asked for Iraqi Arabic
  explicitly. Technical identifiers in English.
- Style that worked: warm, direct, concise; short headings; honest about uncertainty; a "تنبيهات" (caveats) section;
  end with ONE clear question or next step. No hype, no excessive apology; own a mistake in one sentence and fix it.
- **Do exactly what he asked.** Past mistake: he asked for a Morphe *patch*, Claude delivered a modded *APK*.
  If you see a better alternative, explain and ask - never substitute silently.
- **Respect "discussion only"**: when he says "نناقش / لا تشتغل / مجرد سؤال", do not write code.
- He prefers **small stages**, each testable on his device, and ONE paste-ready Termux block per stage.
  Never claim something works unless he confirmed it or a build log proves it. Say plainly: "ما بنيته ولا جربته".
- When he says "اعتمد لي / شوف لك الأفضل" he wants YOU to decide using global standards (Netflix/Disney style sizes etc.)
  and tell him what you chose. He does NOT want his own apps copied: "ما أريد Cinemana تتحول لنسخة من تطبيقي".
- He gives screenshots sometimes (tablet screenshots in portrait/landscape) and can paste GitHub Actions logs.
  When something does not work and you cannot see the app, ask for a screenshot of the tablet screen.
- He gets frustrated by repeated failures ("نفس الخرا") and by long unexplained text. When a fix fails: say what the
  real cause was (from the code), fix it, and keep the answer short.
- Boundaries: personal/family customization of an app he is entitled to use is fine. Do NOT help bypass
  subscriptions, paywalls, DRM, or license checks, and no malware.
- Your sandbox has NO network and NO `javac`: you cannot compile or test anything. Write Java/Kotlin carefully
  (review braces, imports, anonymous classes). Errors come back as GitHub Actions log lines (`e: ...kt` / `error:`).

---------------------------------------------------------------------------------------------------
## 2. The project goal

Cinemana (package `com.shabakaty.cinemana`, v5.3.3, by Shabakaty, Baghdad) is an Arabic streaming app that only
works on the user's ISP. The company stopped maintaining it. The user wants his OWN Morphe patch bundle that
customizes this app, installed as a **normal patched APK** (NOT root-mount) that he can give to family, with Google
sign-in through **MicroG-RE**. He uses a TABLET (Xiaomi Pad) mostly; originally the app was portrait-locked and the
design is poor on tablets. Work so far: player features, then a big player UI redesign, then the tablet home page.
Next big goals: finish the home redesign, other pages, a patch settings screen with user options, themes/colors.

---------------------------------------------------------------------------------------------------
## 3. Environment

- Device: a Xiaomi tablet, Android 14, rooted but root is NOT part of the plan. MicroG-RE installed.
- Morphe Manager (patcher 2.8-2.9). Patch source: `https://morphe.software/add-source?github=iSoFe/cinemana-morphe-patches`.
- Termux with `git`, `gh` (authenticated), repo at `~/cinemana-morphe-patches`. Files in `~/storage/downloads`.
- GitHub user `iSoFe`; repo `iSoFe/cinemana-morphe-patches` (public, GPLv3, from `MorpheApp/morphe-patches-template`).
- The user CANNOT build locally: Actions builds (semantic-release + Gradle). Loop: write code -> user pushes with our
  Termux block -> Actions builds -> user updates the source in Manager -> tests on tablet -> reports back.

### CI behaviour
- A push to `main` with `feat:`/`fix:` triggers a release. `chore:`/`docs:` do not. Always `git pull --rebase origin main`
  before pushing (bot commits appear).
- Harmless red at the very end: `'origin/dev' is not a commit` (no dev branch). The release is already published.
- Transient: `429 Too Many Requests` from repo.maven.apache.org at the first step. Re-run:
  `gh run rerun "$(gh run list --limit 1 --json databaseId --jq '.[0].databaseId')" --failed`
- Real code errors: lines starting `e: ` (Kotlin) or `error:` (Java). Ask for those lines.
- Java "deprecated API" notes are harmless.

---------------------------------------------------------------------------------------------------
## 4. Repo layout (current, from the second chat; verify in the attached zip)

```
extensions/extension/src/main/java/app/template/extension/
    OrientationUnlocker.java   static unlock(Activity)
    PlayerLock.java            lock button + overlay + unlock pill
    SwipeGestures.java         volume/brightness swipes, 150% boost, HUD pill
    HoldSpeed.java             hold-to-speed via structural reflection
    SpeedPanel.java (+ a small shared speed helper)   speed button + ruler panel (glass)
    PlayerSheets.java          quality + subtitles buttons (bottom row); also calls PlayerSettingsMenu.attach
    QualityMenu.java           small quality popup above the quality button (falls back to the app's sheet)
    PlayerSettingsMenu.java    redesigned player settings panel (replaces the click of the `settings` button)
    HomeLayout.java            tablet home page: banner height, poster size, top bar removal
patches/src/main/kotlin/app/template/patches/cinemana/
    UnlockScreenOrientationPatch.kt, SwipeGesturesPatch.kt, HoldSpeedPatch.kt, gms/*
    PlayerLockPatch.kt         owns the bottom-row layout rework (guidelines, left/right groups) + lock button
    SpeedPanelPatch.kt         speed button (resource) + hook
    PlayerSheetsPatch.kt       quality/subtitles buttons (resource) + hook
    HomeLayoutPatch.kt         hooks only (no resource edits at the moment)
```
- Extension package `app.template.extension`; JVM prefix `Lapp/template/extension/`. All patches use
  `compatibleWith(COMPATIBILITY_CINEMANA)` (only 5.3.3). Patches reference the extension with
  `extendWith("extensions/extension.mpe")`.
- **Kotlin top-level `private object` names must be unique across the package** (they become classes): every patch file
  uses its own prefix (e.g. `PlayerSheetsOnResumeFingerprint`, `HomeSliderFingerprint`). A duplicate causes a build error.

### The standard "one command" (keep using it)
One pasteable subshell with `set -e`; discover the extension dir and package dynamically; quoted heredocs; replace
placeholders with `sed`; guard against missing/duplicated files; commit with `feat:`/`fix:`; push.

```bash
(
set -e
cd ~/cinemana-morphe-patches
git pull --rebase origin main
OU=$(find extensions -name 'OrientationUnlocker.java' -not -path '*/build/*' | head -1)
[ -n "$OU" ] || { echo "ERROR: OrientationUnlocker.java not found"; exit 1; }
D=$(dirname "$OU")
PKG=$(grep -m1 '^package ' "$OU" | sed 's/package \(.*\);/\1/')
CLS=$(echo "$PKG" | tr . /)
K=patches/src/main/kotlin/app/template/patches/cinemana
cat > "$D/Foo.java" <<'JAVA_EOF'
package __PKG__;
...
JAVA_EOF
sed -i "s|__PKG__|$PKG|" "$D/Foo.java"
cat > $K/FooPatch.kt <<'KT_EOF'
private const val EXTENSION_CLASS = "L__CLS__/Foo;"
...
KT_EOF
sed -i "s|__CLS__|$CLS|" $K/FooPatch.kt
git add -A
git status --short
git commit -m "feat(player): ..."
git push origin HEAD
)
```
Techniques used: overwrite a whole file with `cat >` when many changes; insert one line into an existing Java file with
`sed -i '/anchor/a\ ...'` (guard first with `grep -c` that the anchor occurs exactly once); Arabic strings in Java as
`\uXXXX` escapes (generate them with python3 in your sandbox; never put `\u` in Java comments).

---------------------------------------------------------------------------------------------------
## 5. Patch inventory and STATUS

| Patch (Manager name) | What it does | Status |
|---|---|---|
| GmsCore support | Google sign-in through MicroG-RE. | **Works** (confirmed). |
| Unlock screen orientation | Manifest `fullSensor` + runtime unlock in 6 activities. | **Works** (confirmed). |
| Swipe gestures | right half volume (150% boost via LoudnessEnhancer), left half brightness (below min = auto). Glass HUD pill. | **Works** (confirmed). |
| Hold for speed | `onLongPress` replaced; 2.0x while holding; pill. | UNCONFIRMED (no test result reported). |
| Player lock button | lock hides controls, overlay eats touches, tap shows an unlock pill, pill unlocks. Lock sits in the left group of the bottom row. | UNCONFIRMED. |
| Speed panel (S2) | speed button + glass panel with ruler (0.25..2). | UNCONFIRMED. |
| Quality + subtitles buttons | `player_quality` / `player_subtitles` buttons in the bottom row; they run the same action as the matching row of the app's settings sheet (found by title). | **Works** (user: "اشتغل بدون مشاكل"). |
| Bottom row arrangement | LEFT: subtitles, speed, lock. RIGHT: settings, orientation toggle, quality. The `settings` button moved from the top to the bottom row; the episodes button (`player_episodes`) pinned top-right. Time labels/seek bar row above. | Built; UNCONFIRMED visual result. |
| Quality popup | tapping quality opens a small glass popup above the button listing qualities; picks via the controller's own method; falls back to the original sheet. | Built; UNCONFIRMED. |
| Player settings panel | design "A" (rows). Replaces the click of the `settings` button; reads the items of the app's own settings sheet and shows: zoom tabs (متناسق/ممتلئ), rows (quality, subtitles, speed, seek period) with value badges, switches last; sub-pages inside the panel; panel sits right above the seek bar row, centered on the settings button; controls stay visible while open (calls controller `D()` every second); short labels; falls back to the original sheet on any failure. | Went through 2 rounds of user feedback and fixes. Last version UNCONFIRMED. |
| Label rename | Switch label wanted: **"تخطي المشاهد الجريئة"** (replaces the skip-scenes label). A sed command was given; user never confirmed running it. Check `SHORT_AR[4]` in `PlayerSettingsMenu.java`. | PENDING. |
| Home layout for tablets | only when `smallestScreenWidthDp >= 600`, portrait AND landscape: banner height, bigger poster cards, top bar removed. | Cards size and landscape banner: **confirmed good**. Portrait banner: user not sure. Top bar: logo vanished but an empty bar strip stayed; the last fix (collapse to height 0) was given; user then said "وضعنا تمام" - ask him to confirm the strip is gone. |

---------------------------------------------------------------------------------------------------
## 6. Cinemana 5.3.3 internals (reverse engineering results)

R8 obfuscated most classes (`s64`, `ad3`, `q10`, `ed3`...) but kept: activity names, `com.shabakaty.cinemana.player.*`,
`com.shabakaty.cinemana.ui.home_fragment.*` view classes, resource NAMES (file paths are shortened, e.g. `res/y_.xml`).
Because the build is pinned to 5.3.3, a few obfuscated names (`ed3`, `jd3`, `pl4`...) are stable and were used in
analysis, but the extension code finds things by SHAPE or by resource name where possible.

### 6.1 Player (see first handoff facts; still valid)
- `CinemanaPlayerView` (gestures: onDoubleTap, onScroll [hooked], onLongPress [replaced], onSingleTapConfirmed, onTouchEvent).
- `CinemanaPlayerControllerView`: `D()` = restart the auto-hide timer (dispose + start 4 s timer), `c()` = old open-settings
  (called only from onLongPress), private `getSettingsBottomSheetList()` builds the settings sheet builder (`on$a`),
  `q(on$a)` shows a sheet, `b(Quality)` applies a quality, `getVideoModel()`, `F()` show controls.
  `ed3.d` is set to the controller in `VideoPlayerActivity.onResume` (the controller implements the interface `sd3`).
- Layout `cinemana_playback_control_view` (file `res/y_.xml`): ids `settings` (SimpleDraweeView, was top-right),
  `player_episodes` (was anchored to settings), `toggle_orientation`, `time_current`, `time`, `player_playback_seek_bar`,
  guidelines `guideline`, `guideline4`. Our guidelines: `player_buttons_guideline` (28dp from bottom),
  `player_seek_end_guideline`, `player_orientation_end_guideline` (50dp), `player_settings_end_guideline` (92dp),
  `player_settings_top_guideline`, `player_episodes_bottom_guideline`, `player_episodes_end_guideline`.
  `@drawable/ripple` is a bounded circular ripple.
- **Settings sheet structure** (all in `com.shabakaty.downloader.*`, obfuscated): `getSettingsBottomSheetList()` returns a
  builder `on$a` whose list field holds items:
  - `pl4` = a row: fields `a` Drawable icon, `b` title String, `c` callback (an object with `invoke()`), `d` value String,
    `e` boolean selected. A NAV row's callback is an `ed3$b` wrapper holding an inner action (`jd3` quality, `nd3` subtitles,
    `kd3` zoom, `ld3` seek period, `hd3` speed...) whose `invoke()` returns the sub-list builder WITHOUT showing it.
    An OPTION row's callback applies the choice directly (speed/zoom/seek/quality) and does not need the sheet.
  - `aj4` = a switch: field `a` listener (`invoke(Object)` taking a Boolean), `b` checked, `c` title.
  - `kc3` = a note/header (one String).
  - Root list order: quality, subtitles (only if the video has subtitles), zoom (title res `scale`; sub-list = 2 options
    `fit` / `zoom`), seek period (5..60 s), speed (0.25, 0.5, 0.75, 1, 1.25, 1.75, 2), then switches
    (`parental_skipping` only if the video has the flag, `auto_play_next_episode_txt` only for series).
  - String resource names used for matching: `video_quality`, `subtitles_txt`, `playback_speed_txt`, `seek_period_txt`,
    `scale`, `fit`, `zoom`, `parental_skipping`, `auto_play_next_episode_txt`.
- Quality model: `VideoModel` fields `qualities` (List) and `wantedQuality`; `Quality` fields `name`, `url`, `resolution`.

### 6.2 Home (HomeActivity)
- Activity layout holds: service banner, a fragment container, a touch-detector view, a `BottomNavigationView`
  (Material; home, categories, search, my account), a cast FAB.
- `fragment_home_root` (res/gR.xml): CoordinatorLayout = `home_fragment_container` + `<include main_toolbar>`.
  `main_toolbar` = `AppBarLayout` id `main_app_bar` (has a tag string `main_app_bar_layout_tag`, scrollFlags) with
  `main_nav_toolbar` inside. The same toolbar layout is included by other screens.
- `fragment_home`: one RecyclerView `home_page_main_recycler`. Its adapter is **`yt1`**; `yt1.onBindViewHolder` calls the row
  views: `SliderView.setSliderItem(...)` for the banner, and for rows `HorizontalScrollVideosView.setVideos(List)`,
  `setTitle(String)` and `u()` (builds the row; **`setAdapter` is NOT called by the home list - hooking it did nothing**).
- Banner `item_slider` (res/Y2.xml): root ConstraintLayout `layout_height=180dp`; image `videoThumb` is a Fresco view with
  `actualImageScaleType=0` (= fitXY, stretches); title/description views exist but are visibility GONE; a "watch now" button.
  `item_slider_view`: `SliderView` (RecyclerView subclass) + page indicator. The adapter is `uu1` (extends `ej`).
- Poster cards: the rows use `jj` (BaseHorizontalVideosAdapter, extends `ej`) with layout **`item_base_video_horizontal`**
  (two resource variants exist: res/Kg.xml and res/Tx.xml). Its poster `videoThumb` has a FIXED `layout_width=105dp`
  (aspect ratio 0.66), root width wrap_content, title is single line marquee. That is why changing the root width did nothing;
  the fix resizes the `videoThumb` view at runtime.
- `is_tablet` bool resource exists (false by default), so the app has some tablet handling.
- A GONE view keeps its old bounds and a CoordinatorLayout content stays below them: to remove the app bar we set its
  height to 0 and visibility INVISIBLE (and keep re-applying on layout changes). A row/slider is bound BEFORE it is attached
  (`getParent()` is null in the hook), so anything that walks parents must be posted with `view.post(...)`.
- Hooks: `SliderView.setSliderItem` index 0 -> `HomeLayout.onSlider(View)`; `HorizontalScrollVideosView.u` index 0 ->
  `HomeLayout.onRow(View)`. `HomeLayout` resizes children with a `ViewGroup.OnHierarchyChangeListener` on the slider
  RecyclerView and on the row's `videos_recycler` RecyclerView (layout size is read at child-add time, after bind).
- Current numbers (all in constants at the top of `HomeLayout.java`): banner height = 50% of screen height in landscape,
  = width * 9/16 in portrait; posters visible = 5.5 (landscape) / 3.6 (portrait); card horizontal margins 16dp.

### 6.3 Account page and app Settings (investigated, NOT modified yet)
- Account page layout `fragment_profile` (two resource variants: res/DU.xml and res/aj1.xml - probably tablet/landscape):
  rows built from `profile_item_layout` includes (notifications, subscriptions, downloads, favorites, app settings, help),
  then `profile_share` (LinearLayout "Share the app") and `profile_discover_more` (CardView "Discover more apps"), then logout
  (constrained to the bottom of `profile_discover_more`). The user decided to LEAVE the share/discover sections as they are for now.
- App settings = `SettingsActivity` (Toolbar + navigation fragment container); `fragment_settings_list` is a list of cards
  (two variants: res/3C.xml and res/G-.xml); the "general" page is `fragment_app_settings`.
- Any layout edit must consider that these screens have several resource variants.

### 6.4 Other facts still valid
Root-mount note irrelevant. `getDecorView()` too early crashes -> hooks use `onResume` + retry. Cinemana version change =>
re-verify every fingerprint with `tools/cinetools.py`.

---------------------------------------------------------------------------------------------------
## 7. Code idioms that COMPILED in this repo (Morphe patcher 2.8/2.9)

Do not invent signatures: copy these forms.

```kotlin
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private object MyFingerprint : Fingerprint(definingClass = "Lcom/shabakaty/cinemana/player/VideoPlayerActivity;", name = "onResume")

// resource edit (layout): only these calls are known to work
resourceXml("res/layout/cinemana_playback_control_view.xml").use { layout ->
    val e = layout.elements().firstOrNull { it.attribute("android:id")?.endsWith("/settings") == true }
        ?: throw PatchException("not found")
    e.setAttribute("app:layout_constraintEnd_toEndOf", "@id/some_guideline")    // overwrite an existing attribute
    layout.root.appendChild("ImageView") { setAttribute("android:id", "@+id/x") /* ... */ }
}
// instance method hook, p0 = this:
MyFingerprint.method.addInstruction(0, "invoke-static {p0}, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V")
// patch with a hidden resource sub-patch
private val resPatch = patch { dependsOn(otherPatch); execute { /* resourceXml ... */ } }
val myPatch = patch(name = "...", description = "...", default = true) {
    compatibleWith(COMPATIBILITY_CINEMANA); dependsOn(resPatch); extendWith("extensions/extension.mpe"); execute { ... }
}
```
Facts learned: there is NO known way to REMOVE an attribute (only overwrite with another value): when moving a view,
overwrite the SAME attribute names (e.g. use a guideline id as the new target instead of adding a conflicting one).
Forward references like `@id/x` to an id defined later with `@+id` are fine. Selecting an `<include>` element is
untested. Creating new resource files in `values-sw600dp` etc. is untested (API unknown): prefer runtime code in the
extension for sizing. A hook on a 3-unit method is fine at index 0. Java extension: plain Android SDK only (no
androidx at compile time) -> use reflection for obfuscated app classes; wrap everything injected in `try/catch(Throwable)`;
anonymous classes, no lambdas; API 21+; keep Arabic as `\uXXXX`.

---------------------------------------------------------------------------------------------------
## 8. Design references

### 8.1 His player app `localplayr` (Compose; files in app/src/main/java/com/example)
`player/PlayerWidgets.kt`: `PlayerQuickSettingsPanel` (~line 1006; side panel right, glass `#F214141D`, border, corner 20dp,
width ~296-340dp; header with title + circular close; a segmented "display mode" selector (filled tabs); 2-column
square tiles; a card of rectangular nav rows with icon/title/badge/chevron), `SubtitleStylePanel`, `SwipeHudPill`,
`HoldSpeedPill`, `SpeedRulerBar`. Tokens: glass `#15151C`, border 0.75dp `#24FFFFFF`, accent purple `#9D7BFF`, amber
`#FFB74D`, text white.
**The user chose design A for Cinemana's settings: rows (not tiles), tabs for zoom, switches last.** Colors: the accent
should become configurable later (see 10): keep colors in ONE place when you touch the extension classes
(currently `ACCENT` etc. are duplicated as constants in several classes).

### 8.2 Home page references
- His own Telegram mini web app "WekDrama" (screenshots): full-screen hero banner with large title, one-line meta,
  genres, 2-line description, buttons, pager dots; section headers with an accent bar; big portrait posters with the title
  under them and a dim sub line (country, year); floating pill bottom navigation. He does NOT want it copied exactly.
- Cinemana WEBSITE (cinemana.shabakaty.com/home; screenshots): hero banner with title, green rating badge, description,
  red "Watch now" pill + add to list + trailer buttons, a strip of small landscape thumbnails under the banner for switching;
  rows with 6 posters in landscape, title up to 2 lines, IMDB badge, year + genre line, a red scroll indicator below the row;
  dark navy background + red accent.
- His wishes for the app home: banner about half the page (the next section partly visible), no top bar so the banner starts
  at the very top, bigger poster cards (title readable), keep section headers as they are, banner keeps ONLY the "Watch now"
  button (restyle it, no extra buttons for now), tablet only but BOTH orientations, phones unchanged for now, bottom nav
  capsule LAST (close buttons together; no liquid-glass requirement).

---------------------------------------------------------------------------------------------------
## 9. Tools in `tools/`

`python3 tools/cinetools.py <apk> <command>`: `manifest`, `res-find <substr>` (lists id/name/type/file; empty substring
lists all), `layout <res/path.xml> [--all]` (`--all` shows every attribute), `classes <prefix>`, `class <Ldesc;>`,
`dis <Ldesc;> <method>`, `callers <method> [Lclass;]` (note the argument order: method first), `find-method <name>`,
`strings <regex>`, `sig`. Flow to find a hook: `res-find` -> `layout` -> `classes`/`class` -> `dis` -> `callers`.
Check `regs/ins` before injecting smali. Use `callers` to prove a method is really called (that is how we learned
`HorizontalScrollVideosView.setAdapter` is never called by the home list).

---------------------------------------------------------------------------------------------------
## 10. Roadmap / what is left

Decisions already made (do not re-ask):
- Settings panel design A; quality popup small above the button; bottom row arrangement as in section 5.
- Home: tablets only (both orientations); numbers in 6.2; top bar removed on the home screen; banner restyle keeps one button.
- Bottom navigation capsule goes last. Section headers/"عرض الكل" stay (maybe an accent bar).
- Account page share/discover sections stay untouched for now.
- User does not want to be locked to one color: colors/themes should become user-selectable (see below).

Remaining stages (suggested order; ask him):
1. **Banner redesign** (recommended next): dark gradient at the bottom, big title, one meta line (type/year/country if the data
   has it), 2-line description, rating if available, restyled "Watch now" button. Title/description views already exist in
   `item_slider` but are GONE; check whether the adapter (`uu1`/`ej`, data binding) fills them before promising anything.
   Banner image uses fitXY: a different height changes distortion; the user rejected changing the scale type to centerCrop
   ("don't change how the image fills") - keep fitXY unless he asks.
2. **Card details**: title up to 2 lines, rating/year/genre under the poster, section header accent bar (`item_base_video_horizontal`
   has two resource variants; prefer runtime code in `HomeLayout`).
3. **Other pages for tablets** (categories, search, my account, video details), portrait + landscape. Ask for screenshots first.
4. **Bottom navigation capsule** (Material BottomNavigationView; rounded floating look, buttons close together; add bottom
   padding to content so it does not cover the last row).
5. **Patch settings screen**: entry preferably as a card inside the app's own Settings list (Morphe style) OR a row on the
   account page above "share/discover" (he is undecided). The page itself uses the app's look (our own Activity registered in the
   manifest, or a full-screen dialog), values in SharedPreferences read by the extension classes at use time.
   Candidate options (to be discussed with him, he said contents come later): menu design new/original (settings panel +
   quality popup; code-level so switchable), gesture/volume/brightness sensitivity and edge margin, boost 150% on/off, auto
   brightness on/off, hold-speed value and on/off, allow swipe while locked, show/hide bottom-row buttons, theme/accent color.
   NOT switchable at runtime: the resource-level layout changes (bottom-row arrangement, time labels) - only hide buttons.
6. **Themes / colors**: the app mostly uses theme attributes (a rough scan: 198 attribute references vs 62 direct @color in the
   first 400 layouts) so several ready-made themes are feasible via theme overlays applied at start (needs restart);
   a fully free color picker for the WHOLE app is not guaranteed. A free accent color for OUR OWN components is easy.
7. Smaller items: double-tap skip override (S5), disable trackers, remove extra permissions, "MicroG-RE missing" dialog,
   push notifications via GmsCore, backup of the Manager signing keystore (remind him once).

---------------------------------------------------------------------------------------------------
## 11. Lessons / pitfalls

1. Do exactly what was asked; ask before substituting.
2. Verify with the tools, never from memory: obfuscated names change; we hooked `setAdapter` first and it was never called -
   use `callers` to confirm a hook point is on the real execution path.
3. A view is bound before it is attached: do not walk parents in the bind hook; post to the view.
4. A GONE view keeps its bounds; collapse the size to 0 instead of relying on GONE.
5. Changing a container's width does not change a child with a fixed dp width: inspect the item layout (here `videoThumb` 105dp).
6. Resource files can have several variants; edit all or use runtime code.
7. Sandbox has no network and no javac: say "ما بنيته ولا جربته", list precise things to test, ask for the screenshot/log.
8. Do not flood him with options: one recommendation + one question. Keep each stage small.
9. Keep `catch (Throwable)` around everything injected: a crash in a hook crashes Cinemana.
10. His dictated messages can have recognition errors ("emulator" = player). Confirm intent when a request seems odd.
11. First check whether a CI failure is the 429 / `origin/dev` noise before suspecting code.

---------------------------------------------------------------------------------------------------
## 13. How the user makes a fresh repo zip (for the next chat)

In Termux:
```bash
cd ~/cinemana-morphe-patches && git pull --rebase origin main \
 && git archive --format=zip -o ~/storage/downloads/cinemana-morphe-patches-latest.zip HEAD \
 && ls -la ~/storage/downloads/cinemana-morphe-patches-latest.zip
```
Attach: HANDOFF.md, START_MESSAGE.txt, cinemana-morphe-patches-latest.zip, analysis-tools.zip, Cinemana-5_3_3.apk, the
localplayr zip (and, if he has them, the WekDrama and Cinemana-website screenshots).

## Deferred after Stage 34
Read the latest "After Stage 34" entry in STATUS.md for the user's reported initial layout jump, collapsed/expandable
two-line story design and the agreed future Cloudflare Workers + KV shared TMDb cache. External caching is on hold until
the user approves after the UI fixes. The original Cinemana app cache must remain untouched.

## Stage 106 — Astra toolbar correction
The Stage 105 screenshot showed Astra text/accent working, but the owner wants
the top bar corners and side alignment to match the account profile card.
See [ASTRA_TOOLBAR_STAGE106.md](ASTRA_TOOLBAR_STAGE106.md). Only the existing
branded toolbar's presentation changes; no new patch or navigation logic.
