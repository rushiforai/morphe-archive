# Twitch Morphed

Morphe patches for the Twitch Android app: a stream ad blocker, song removal with the Ear condom limiter, a quality
unlock through a built-in WireGuard client, and smaller fixes. Published as the patch source
`Overhypedcat/overhypedcat-twitch-patches` for Morphe Manager. The global rules in `~/.claude/CLAUDE.md` apply; this
file holds what is specific to this project.

## Related

- Mor (`C:\Apps\Mor Asistant` on Windows, `~/Projects/Mor` on Fedora): the desktop browser extension with the
  same features. This project follows it: Twitch Morphed gives the same experience as Mor, except where Android does
  not need a feature.
- Mor is never named in what users see: commit messages (they become the release notes and CHANGELOG), README,
  patch names and descriptions. Describe the change itself.
- `ante.md` in this folder is the Ante spec; it follows the code (update and push it with every change).

## Layout

- `patches/`: the Morphe patches (Kotlin): fingerprints and bytecode changes, and `shared/Constants.kt` with the
  supported Twitch versions (`AppTarget`).
- `extensions/twitch/`: the Java code the patches call inside the app, by area: `adblock`, `hls`, `musicfilter`
  (song removal, Ear condom), `unlock`, `vpn`, `quality`, `settings`, `ui`, `patches` (the entry points).
- Unit tests sit beside each in `src/test`.

## Build, test, release

- Tests: `gradlew :extensions:twitch:testDebugUnitTest :patches:test`. Bundle: `gradlew buildAndroid`, run last (the
  test task rebuilds the bundle without the Android code); result `patches/build/libs/patches-<version>.mpp`.
- Needs JDK 21, the Android SDK, and `GITHUB_ACTOR`/`GITHUB_TOKEN` with `read:packages`.
- On Fedora: Temurin 21 (`/usr/lib/jvm/temurin-21-jdk`, set for Gradle in `~/.gradle/gradle.properties`), the SDK in
  `~/Android/Sdk` (`local.properties`), `adb` from Fedora's android-tools. The token comes from gh:
  `GITHUB_ACTOR=Overhypedcat GITHUB_TOKEN=$(gh auth token) ./gradlew ...`.
- Releases are made by semantic-release in CI (`.releaserc`, `.github/workflows/release.yml`): a `feat:`/`fix:` push
  to `dev` makes a pre-release (`vX.Y.Z-dev.N`), to `main` a release. CI adds a `chore: Release ...` commit,
  so fetch and rebase before pushing.
- To release: wait for every review, push `dev`, wait for its pre-release, then `git push origin origin/dev:main`.
  That push starts the release by itself. CI's own release commit starts no run, as GitHub ignores pushes made with
  the workflow's token, so it carries no `[skip ci]`: with it, the push to `main` would start none either.

## Decisions

- Blocked ads are never told in a toast: only by the label on the stream's video and the line under the Ad blocker
  switch. With no video on screen (Home, audio only) nothing is shown, nor on the mini player.

- What Twitch does by itself (Open on Following, Open streams in full screen) is on the Behaviour page; Interface only
  hides things.
- The Patch settings rows' icons are Twitch's own drawables, each unique on the Settings page and fitting its row
  (`RowIcons`).

## Twitch's React Native screens

- Home and the stream screen (theatre, chat) are React Native (Hermes bytecode bundle, Fabric). Their views carry
  React test ids as the view tag `react_test_id`; uiautomator shows them as resource-id (it only dumps with the video
  paused). Debug mode logs the test id tree of a screen, and each test id once as it is first drawn.
- In-flow RN views can't be hidden natively without a gap (Yoga keeps their space): `ui/InterfacePrelude` loads a
  JS script before the bundle (hook in `ReactInstance.loadJSBundle`, patch `ui/InterfacePatch.kt`) that drops elements
  by test id. React Native flushes its start-up buffer after the first script it runs, so the JS thread is held from
  the hook until the method's end (Twitch's bundle queued); without that, buffered calls could reach JS before the
  bundle registered its modules.

- The player's rotate button is `TwitchScreenOrientationModule.toggle`. Home asks for upright (sensor portrait), the
  stream's screen for USER; turned before that, the turn is undone. Turning makes Twitch's video view anew: a player
  setting up its decoder then fails ("The surface has been released", shown as "Error #unknown"), so the full screen
  start waits for the first picture. The mini player keeps the stream's test ids
  (`theatre-screen`), almost as wide as the screen but a quarter of its height.
- Just after a start (seen about 1.6 s after the switch to Following, for as long as the finger goes on), Twitch's
  script answers every scroll event of Home's list with a `scrollTo` command to 0, not animated: that fought the
  finger. `ui/HomeScroll` drops it; why Twitch sends it isn't known. To see it: swipe from 1 to 2 s after a cold start.
- Home's tabs don't say which one is selected (`isSelected` is always false), and `DebugLog` writes only in Debug mode:
  a missing line there proves nothing.

## The quality unlock's connections

- A host name's addresses are asked for the VPN's place (`vpn/TunnelNames`, DNS over HTTPS through the tunnel first).
  Through a Dutch server, a connection to the address the phone's DNS (AdGuard, in Turkey) gave for gql.twitch.tv
  (146.75.2.214; elsewhere 151.101.x.214) was closed right after the TLS hello on every server. That the address
  was the cause is not confirmed: the debug log names each address dialled and whether it connected.
- DNS over UDP through a Proton free server often goes unanswered for seconds after the handshake (seen for 12 s,
  1.1.1.1 and 8.8.8.8 asked through the tunnel too), while TCP through the same tunnel answers at once.
- The tunnel's TLS context is its own (`TlsStream.newContext`): with the default one, sessions were shared with the
  patches' own `HttpsURLConnection` requests to the same hosts, and resuming them failed on both sides.

## Testing on the phone

- No emulators: Twitch's login needs Play Integrity. Test on the phone over USB (adb).
- Install through Morphe Manager on the phone (Twitch, patch button, "Use saved copy", Patch, Install): it signs with
  the key of the installed app, so the login is kept. An APK built on the PC has a different signature.
- Git Bash rewrites `/sdcard/...` paths: prefix adb commands with `MSYS_NO_PATHCONV=1`.
- Always start test streams muted: media volume to 0 before Twitch is opened, put back after
  (`adb shell cmd media_session volume --stream 3 --get` / `--set 0`; a muted player counts as a preview in the code).
- Test streams both ways: after a cold start, the top channel on Home goes on in its preview's player (logged "The
  preview of ... goes on as the stream watched"); opened later or from another row, it loads anew.
- Test ad: `adb shell setprop debug.twitchmorphed.fake_ad 3` marks the newest 3 segments of the watched stream as a
  stitched ad; `0` ends it. Logcat tag `TwitchMorphed`.
- An unreleased build: `adb push` the `.mpp` to Download, Morphe Manager, Sources, Add, "Select patch source files", then
  pick its version in the Twitch patch dialog. Remove the source and the file afterwards. A later build: push it under
  the same name, then the source's own Update button. Installing takes one to three minutes; stopping the Manager meanwhile
  cancels it, so wait for `lastUpdateTime` in `dumpsys package tv.twitch.android.app` to change.
- Afterwards leave the phone at rest: home screen, Twitch and Morphe Manager force-stopped, and any setting changed for
  a test set back.
- The unpatched Twitch APKMs sit in the root for patching on the PC; `*.apkm` is git-ignored.
