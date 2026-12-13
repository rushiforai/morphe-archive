# Changelog

All notable changes to Oxbow are documented in this file. Oxbow is a fork of
[FeurStagram](https://github.com/jean-voila/FeurStagram); its history before the fork is
kept below, unchanged.

## Oxbow v458-0-0-58-163, patch bundle 1.3.6

### Added
- **Mark as seen for a single story in Ghost mode.** When hiding story views is on, the story
  menu now includes a Mark as seen row so you can send a view receipt for just that story without
  turning Ghost mode off.

### Changed
- **Based on Instagram 458.0.0.58.163.** All patches apply to it, including Download media with
  Instagram 458's obfuscated model names.
- **Response-layer filtering for blocked content.** Oxbow now empties blocked content lists as
  JSON responses arrive instead of failing requests at the network layer. Blocked feeds no longer
  trigger error retries, and post captions stay visible when comments are off.
- **Contacts and location pre-prompts stay quiet.** Popup hiding now skips Instagram's contacts
  sync modal and extra location pre-prompt without breaking normal permission dialogs.
- **Readable release notes in the app and Morphe Manager.** The What's new card renders bold text
  and hanging bullets, and release notes stay on single lines in Morphe Manager.
- **Quieter GitHub star prompt.** Once you tap Star on GitHub it does not show up again; first-time
  users get a single prompt four days after installing.

## Oxbow v456-1-0-56-78, patch bundle 1.3.5

### Fixed
- **Download media failed to patch on some builds of Instagram 456.1.0.56.78** (the larger
  APKMirror bundle): the post menu builder is an instance method there, and the patch only looked
  for a static one. Both shapes are found now.

## Oxbow v456-1-0-56-78, patch bundle 1.3.4

### Changed
- **Based on Instagram 456.1.0.56.78.** All 19 patches apply to it. Instagram removed most of the
  diagnostic markers Oxbow's patches anchored on, so the Reels comment button, the reel pager, the
  Reels menu and the post menu are now found by their code shape; the post menu builds its list a
  new way, and the hook follows.
- **A ready cooldown request lapses.** A request can be applied for as long as its wait was; after
  that it cancels itself. Until now every request could be banked and applied at any time, which
  defeated the wait.
- **The landing page applies when you open Instagram.** It no longer fires when the screen is
  rebuilt (folding a foldable, switching dark mode), when Instagram rebuilds its tab bar, or when
  a notification or a shared link opens the app.
- **Hide screenshots says what else it does:** screens Instagram blocks screenshots on become
  capturable too.

### Fixed
- **Suggested accounts with a story stay out of the story tray.** Instagram 456 marks them with
  a new type the tray filter did not know, so they showed up even with *Suggested accounts*
  blocked.
- **A cooldown request survives a restart.** A reboot used to reset the count: once the phone had
  been on longer than at the time of the request, the wait jumped back to almost its full length,
  and with regular restarts a 72-hour wait could never end.
- **An update started in the background no longer disappears.** If you left Instagram while the
  update was being prepared, Android dropped its install prompt without a word. The prompt now
  arrives as a notification you tap to install, or opens as soon as you return to Instagram when
  notifications are off.
- **The update page shows the download's full size from the start.** GitHub writes its sizes
  with a space after the colon, which the updater's parser never got past, so the total only
  appeared once the download had begun.
- **No more stuck "Updating Oxbow" notification** after Instagram was closed mid-download; it is
  cleared at the next launch.
- **Cancel is honoured while the update is being prepared,** instead of the install prompt
  appearing anyway.
- **Clear cache and restart runs once** even if Done is tapped twice, and stops Instagram's other
  processes before clearing, so caches and databases are not refilled mid-delete.
- **Home can no longer be hidden on a layout without a Messages tab,** which would have left no
  way into the settings.
- **Ghost mode's record of what you read fills three times slower,** so it is wiped far less often.
- **Updater hardening on Android 9 to 12:** another app can no longer send Oxbow's updater a fake
  install status, which could show a screen in Instagram's name or delete the downloaded update;
  an APK swapped on storage for one of another package is refused.

## Oxbow v455-0-0-51-72, patch bundle 1.3.3

### Added
- **What's installed, in Settings → Updates.** The page now shows the Instagram version, the
  patch bundle, whether this is an official release or a build you patched yourself, whether
  it's the clone, and which app installed it. Long-press it to copy all of that for a bug report.
- **Notes block works on every account.** Where Instagram draws the Notes tray with Compose
  and no view id, the whole row is taken out of the inbox list instead.
- **Caption edits survive opening other posting options.** Editing a caption now saves it to
  the draft before music or story sharing opens; deliberately clearing a caption still works.

### Changed
- **Based on Instagram 455.0.0.51.72.** All 19 patches apply to it. The post menu's option
  list moved into a coroutine dispatcher and its row adder takes an extra argument, so the
  download row and Copy caption now go in where Instagram creates the menu list; share links
  are cleaned in the share intent builder that now returns a result.
- **"Star on GitHub" in the What's new card**, replacing the Sponsor button there. Sponsoring
  is still in Settings, under Support, next to a new Star button.
- **Following feed only joins the permanent lock.** Once the lock is on, the ranked feed
  cannot come back without reinstalling.
- **Tablets and large screens.** The tab bar is found on the side rail too, so hiding Home
  works there and the settings open again on a long press.

## Oxbow v454-0-0-54-77, patch bundle 1.3.2

### Fixed
- **Hidden tabs coming back, and the settings long-press going away, after a while.** On some
  Instagram 454 builds Oxbow attached to the wrong screen element instead of the bottom bar,
  so a hidden Reels tab could reappear and holding Home or Messages stopped opening the
  settings. Oxbow now finds the bottom bar reliably and follows it if Instagram rebuilds it.

## Oxbow v454-0-0-54-77, patch bundle 1.3.1

### Changed
- **Hide screenshots can now take the screenshot.** The switch only kept Instagram from telling
  the chat, while the disappearing-media window itself still refused screenshots ("This app does
  not allow screenshots") — so there was nothing for the detectors to hide. While the switch is
  on, that window stops being marked screenshot-protected. On the test phone, view-once: the
  screenshot goes through and the sender sees no notice; switch it off and the stock block
  returns. Also from HushGram (its Allow screenshots half).

## Oxbow v454-0-0-54-77, patch bundle 1.3.0

### Added
- **Instagram 454.0.0.54.77 is supported.** All 18 patches apply to 454.
- **Hide screenshots** (Keep > Ghost mode > Hide screenshots, off by default): screenshot a
  disappearing photo or video (view-once, replayable or vanish mode) without the sender being
  told. Instagram has two screenshot detectors, and each passes a new screenshot to the chat; with
  the switch on, neither does, so the chat never hears of it. Detection and Android's own screenshot
  block are left as they are. Long-press **New message** now flips four Ghost switches together.
  Approach adapted from HushGram. Build and hook are verified on 454; sending a view-once photo to
  a second account to see the notice stay away has not been confirmed end to end yet.
- **Back with Home hidden** leaves the app from the first icon left on the bar, instead of walking
  back onto the hidden feed. From FeurStagram.

### Fixed
- **Ghost mode read receipts on 454.** Instagram reshaped the inbox's "is this chat unread" answer
  in 454, so the patch that keeps chats cleared in your own inbox no longer matched; it does again.
- **Launch cards fit short screens.** What's new, the follow prompt and the settings guide could
  squeeze their buttons on short screens. From FeurStagram.

## Oxbow v453-0-0-55-79, patch bundle 1.2.0

### Added
- **Cooldown lock** (Settings > Lock, off by default): a softer alternative to the permanent
  lock. Loosening a block or showing a hidden nav icon starts a wait (1, 6, 24, 48 or 72 h, default
  24 h) instead of applying; when it ends you confirm it. Requests survive restarts and can be
  cancelled, the page shows what is waiting and the time left, and tightening stays instant. The
  wait runs on the device's uptime clock, so moving the date back doesn't skip it. Once on, the
  cooldown can only be switched off through the same wait. The permanent lock wins if both are on.
- **Hold Download to save all slides**: long-press the Download row in a carousel post's `⋯`
  menu to save every slide even with *Download all slides* off. A normal tap still saves the
  slide on screen.
- **Ghost mode shortcut**: long-press **New message** at the top of the inbox to switch story-seen,
  read-receipt and typing hiding on or off together, with a toast and a short haptic (Keep >
  Ghost mode > Long-press New message, on by default). The Messages tab keeps opening settings.
  Idea from HushGram; the button is found at runtime, no code ported.
- **Hide Meta AI / Muse** (*Blocked surfaces* > Meta AI and Muse, on by default): removes Muse's
  target from the share sheet, the Meet Muse promo cards and the generated "About this reel"
  summary (with its Ask Meta AI box) in post and Reels menus, and drops Vibes, Meta AI chats and
  Imagine units from the feed. Approach adapted from HushGram. Search-bar, inbox, profile and
  Blend entries are not covered.
- **Copy caption** in the `⋯` menu of posts and Reels (Keep > Copy caption, on by default).
- **Patch-only releases reach you now**: the update check used to compare only the Instagram
  version, so a new Oxbow on the same Instagram build was never offered. It compares the patch
  bundle version too (Keep > Check for updates), and the prompt names the bundle when only that
  moved.

### Fixed
- **Ghost mode: chats clear for you again.** With read receipts off, opening or replying in a chat
  used to leave it bold in your own inbox. Instagram still gets no receipt — the sender stays on
  Delivered — but the row, its "N new messages" line and the Messages tab badge clear on your
  phone, and stay cleared after a refresh or a restart. The queued receipt is now finished through
  Instagram's own callback instead of being dropped, and the ids you read are kept so the inbox's
  "has this message been seen" answer can say yes without anything leaving the phone. Approach
  informed by HushGram's read-without-receipt patch; no code ported.

### How to use
- **Read DMs without a receipt, still cleared for you**: Keep > Ghost mode > *Don't send read
  receipts*, or hold **New message** in the inbox to flip all three ghost switches at once.
- **Download a whole carousel**: hold the Download row in a post's `⋯` menu.
- **Copy a caption**: `⋯` menu of a post or reel > Copy caption.
- **Cooldown lock**: Settings > Lock.
- **Hide Meta AI / Muse**: Blocked surfaces > Meta AI and Muse.

## Oxbow v453-0-0-55-79, patch bundle 1.1.1

### Fixed
- **Ads in the home feed** are blocked again on 453. The 453 update missed one part of
  Instagram's changed post parser, so sponsored posts were no longer recognised. Sponsored
  carousels are caught too.

## Oxbow v453-0-0-55-79, patch bundle 1.1.0

### Added
- **Instagram 453.0.0.55.79.** Clean share links, ad blocking and hidden comment
  buttons were rebuilt for the parts Instagram changed in 453.
- **Sponsor button** in the "What's new" card that appears after an update.
- **Story swipe-up toggle** (on by default, *Blocked surfaces*, covered by the
  permanent lock): the swipe-up gesture on a story does nothing — no reply bar, no
  quick reactions, no keyboard. Swipe-down to dismiss, taps and story navigation
  keep working.

### Fixed
- **HD profile pictures** download at full size again on 453; when the HD field
  carries a smaller image, the regular avatar's CDN size segment is upgraded instead.

## Oxbow v452-0-0-48-64, patch bundle 1.0.1

### Added
- **Oxbow icon and logo.** A lake ring cut off by a passing river: the launcher icon is
  now Oxbow's own (adaptive, with a monochrome layer for themed icons) on every Instagram
  alternate-icon alias. New wordmark, site favicon and social preview. All assets are
  generated from `brand/build.py`.
- **Download all slides** (off by default, *Keep and privacy*): downloading a carousel
  post saves every slide, not just the one on screen.

### Fixed
- **GitHub and Sponsor links in settings** open in your browser. The GitHub app claimed
  them but can't show Sponsors pages, and MIUI blocked its hand-off to the browser.

### Docs
- Every default on a fresh install, in one table in `OXBOW.md`.

## Oxbow v452-0-0-48-64 (first release)

### Added
- **Downloads** of posts, carousel slides, videos, Reels, stories and highlights from a
  native "Download" row in Instagram's `⋯` menus.
- **HD profile pictures** by long-pressing an avatar on a profile.
- **Ghost mode** (off by default): no story views, no read receipts, no typing indicator.
- **Tracker-free links**: copied and shared links lose `igsh`, `utm_*`, `obrf` and other
  tracking parameters.
- **Comments off** (off by default) and **no endless scrolling**, both covered by the
  permanent lock.
- **Hide the Home tab**; settings then open from a long-press on Messages.
- **Morphe Manager patch source**: patch Instagram yourself on your phone.

### Changed
- Renamed to Oxbow: app name, clone package `com.instagram.android.oxbow`, update
  checks and signing key.

---

# FeurStagram history

## FeurStagram v452-0-0-48-64

### Added
- **Docker build environment.** Build with JDK 21 and the Android SDK in a
  container. The documented commands select Linux amd64 so Android's x86-64
  build tools also run on Apple Silicon with container emulation enabled.

### Changed
- **Auto-updater improvements.**
- **Material 3 Expressive switches.** Settings now use animated switches matching
  the rest of the interface, including their selected, pressed and disabled states.
- Updated to Instagram 452.0.0.48.64. The English and French compatibility guides
  and their modification dates now match this base version.
- **Settings open on an overview of sections.** The settings page used to be one long
  list. It now opens on an overview with one row per section (Blocked surfaces,
  Navigation bar, Feed, Landing page, Display and popups, Updates, Support), each with
  Instagram's own outline icon and a summary of its current state. A row opens that
  section's page in the same window, with a back arrow; Back returns to the overview.
  Permanent lock and Done stay pinned on every page. The Navigation bar page shows a
  live preview of the bar and greys out toggles for tabs the running Instagram build
  does not have. No setting, key or default changed.

### Fixed
- **Settings close with an animation.** Android Back now reverses the settings
  opening transition before closing the overview. Back from a section still
  returns to the overview.
- **Sponsored-media filtering works on Instagram 452.** The media parser now
  delegates to a codec with two field-dispatch paths instead of the old static
  dispatcher. Follow the wrapper's codec call by signature and hook field-name
  reads in both paths, including the direct parser used for carousel children.
  The previous parser hook remains available for older Instagram builds.
- **Suggested accounts no longer fill the story tray.** Instagram mixes suggested
  accounts into the home story tray as ordinary entries of the tray response (typed
  `suggested_user`), so blocking the suggestion endpoints did not catch them: on a test
  account, 12 of the 19 tray entries were suggestions. They are now dropped as the tray
  is parsed when *Suggested accounts* is blocked, and come back when it is turned off.

## v451-0-0-20-80

### Fixed
- **Sponsored posts are removed from the feed.** Instagram now sends its in-feed ads,
  "Sponsored" posts and "ad break" posts alike, inside the timeline response itself,
  wrapped in the same `media_or_ad` unit as a regular post, then injects them client-side
  between the posts. No ad URL to block and no ad unit type to drop, so the Ads toggle
  let them all through (about one post in two on a test account). The media parser now
  reports each post's JSON fields, and a post carrying an ad-only field (`injected`,
  `dr_ad_type`) is dropped before it reaches the feed. Regular posts, including paid
  partnerships, are untouched. Gated on the Ads toggle.
- **Network blocking applies again on Instagram 451.** Instagram 451 turned
  `TigonServiceLayer.startRequest` into a tracing wrapper around a new
  `startRequestInternal`, so the network hook no longer found the request URI and the patch
  failed to apply, which would have let the feed, stories, explore, reels, ads and
  telemetry back in. The hook now targets whichever `startRequest*` method reads the URI.

### Changed
- Updated to Instagram 451.0.0.20.80. The guides that name the Instagram version they were
  checked against now name 451.0.0.20.80.

## v450-0-0-50-77

### Changed
- **New official Instagram account.** Feurstagram moved to a new account,
  [@feurstagram_off](https://www.instagram.com/feurstagram_off/). The card shown after an
  install or update now introduces it as the new account, and *Follow* opens it. The card
  runs once per update, so users who already dismissed it for the old account see it again
  with this release.
- The README and the website (home page, French home page, press kits, Instagram without
  Reels pages and structured data) link to the new account.
- Updated to Instagram 450.0.0.50.77. The guides that name the Instagram version they were
  checked against now name 450.0.0.50.77.

## v446-0-0-49-77

### Added
- **Follow the official account.** The first launch after installing or updating
  FeurStagram shows a card inviting the user to follow
  [@feurstagram_official](https://www.instagram.com/feurstagram_official/), where every
  release is announced. *Follow* opens the profile inside the app, *Not now* closes it.
  "After an install or update" is read from the package's `lastUpdateTime`, not its
  versionName, so a re-release on the same Instagram base counts too; it is shown once per
  install or update, and the "What's new" card only runs once it has been dismissed.
- **Website: Instagram without Reels pages, guides and a press kit.** A landing page for
  "Instagram without Reels" comparing the ways to hide Reels, guides (removing Reels on
  Android, Instagram without the feed, DFInstagram alternative, Feurstagram vs ScrollGuard vs
  WallHabit, the EU's findings on Instagram's addictive design), a press kit, a French
  version of the main pages, structured data, `hreflang` pairs and a `sitemap.xml`.
- The website shows the total download count, loaded from GitHub when the page opens, and
  the official contact address, feurstagram@gmail.com.

### Fixed
- **Deep links keep working on Instagram 446.** Instagram 446 reshaped the family-app scope
  trust check that the signature-check bypass disables: the static
  `boolean(KeyHash, KeyHash, Z)` became an instance method taking the caller identity and
  reading both key hashes from it. The patch failed to apply, which would have sent shared
  posts, reels and profiles back to the home feed. It now matches either form, the new one by
  structure alone.
- The website's canonical and Open Graph URLs pointed at `/Feurstagram/`, which returns 404 on
  GitHub Pages; they now use `/FeurStagram/`.

### Changed
- **The settings page opens with an animation.** Long-pressing Home now brings the
  Feurstagram settings page in with a short rise-and-fade instead of it appearing at once.
- Updated to Instagram 446.0.0.49.77.
- The README's download badge shows the total number of downloads, and the README lists the
  official contact address.

## v445-0-0-45-83

### Fixed
- **Ad and "suggested" filtering in the feed works again.** The patch that drops
  ad/promo units injected inline into the timeline stopped applying on Instagram
  444: its fingerprint required the `in_feed_survey` unit type, which Instagram
  removed from the feed-item parser. The patch failed silently and every inline
  ad/netego unit came back. The fingerprint now anchors on four load-bearing
  tokens instead of seven. Fixes #117.
- **Hidden navigation tabs can no longer be reached by swiping.** Hiding a tab
  only removed its icon; the page stayed in the swipe pager, so a flick still
  opened Search, Messages or Reels — and walked straight around the permanent
  lock. A swipe released toward a hidden tab is now re-aimed at the nearest
  visible one, mid-flight, so it stays a single continuous gesture rather than
  landing on the hidden page and cutting away. Always on: it is not a toggle,
  because a switch that turns it off would be a way around the permanent lock.
  Fixes #121 and #92.
- **The landing page can no longer point at a hidden surface.** Search stayed
  selectable as the cold-start page even when its tab was hidden and the
  permanent lock was on, which handed back the surface the lock was meant to
  remove. Options for hidden tabs are now greyed out, and an already-stored one
  falls back to the home feed. Fixes #116.

- **The updater no longer raises two install prompts.** A second Android
  "update this app?" dialog was queued behind the first and surfaced once the
  install had already finished, reporting a failure for an APK that was no
  longer there. Only one confirmation is ever raised now, a second update can't
  start while one is running, and any installer session left over from an
  earlier attempt is abandoned first.

### Added
- **Rebuilt update flow, as full-screen pages.** "Update available" shows the
  release's own notes (headings, bullets and all); choosing Update opens a
  progress page with a real progress bar, transferred size, percentage and a
  Cancel. Leaving that page does not stop the download — it carries on behind an
  ongoing notification with the same progress and the same Cancel. Neither
  screen is a popup any more.
- **What's new.** The first launch after an update shows a card with that
  version's release notes, pulled from its GitHub release. Shown once per
  version, and not gated on the update-check toggle — that toggle is about being
  nagged to update, not about being told what an update did.
- **Design guidelines** written down in `docs/DESIGN.md`, so the Material 3
  Expressive monochrome system is followed the next time the UI changes.
- **Debug builds** (`./build.sh … --debug`): the settings become readable and
  writable over ADB broadcasts, so on-device testing no longer needs the UI.
  Development only, never enabled in a release.

### Changed
- **Feurstagram's own screens are redesigned in Material 3 Expressive,
  monochrome.** No more purple: white is the only accent. Options are grouped
  into connected lists with large outer corners, buttons are pills, section
  labels are sentence case, and the headline is larger and tighter. Settings,
  the update pages, the confirmations and the first-run guide all share it.
- **Every Feurstagram screen now fits any device.** They pad themselves against
  the system bars and the display cutout, so the action buttons are no longer
  hidden behind a three-button navigation bar; the scrolling area shrinks to
  what is actually on screen instead of being cropped; and the content column is
  capped at a readable width on tablets, foldables and wide screens.

### Changed
- Updated to Instagram 445.0.0.45.83.
- `build.sh` now reports which patches applied (`build/patch-report.json`), so a
  fingerprint that stops matching is visible instead of silent, and it accepts
  the renamed `morphe-desktop-*.jar` CLI.
- The update download no longer goes through the system `DownloadManager`; it is
  fetched in-app so its progress can be shown, cancelled, and mirrored into a
  notification when the page is closed.

## v444-0-0-46-85

### Added
- **Force dark (disable HDR)** toggle (Settings → Display, on by default): stops
  Instagram forcing its window into HDR mode, which lifted the black floor and
  washed out the dark UI on HDR OLED screens. Turn it off to restore Instagram's
  HDR behaviour.

### Fixed
- **Deep links** into Instagram now open their target (shared posts, reels,
  profiles) instead of dropping to the home feed, via a new signature-check
  bypass that makes Instagram trust the re-signed build. Fixes #36 and #106.
  Thanks @na-ji.

### Changed
- Updated to Instagram 444.0.0.46.85.

## Previous releases

See GitHub Releases for APK downloads and version-specific changes.
