# Twitch Morphed

Morphe patches for the Twitch Android app: a stream ad blocker, song removal with the Ear condom limiter, a quality
unlock through a built-in WireGuard client, and smaller fixes. Published as the patch source
`Overhypedcat/overhypedcat-twitch-patches` for Morphe Manager. The global rules in `~/.claude/CLAUDE.md` apply; this
file holds what is specific to this project.

## Related

- Mor (`C:\Apps\Mor Asistant`): the desktop browser extension with the same features. This project follows it: Twitch
  Morphed gives the same experience as Mor, except where Android does not need a feature.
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
- Releases are made by semantic-release in CI (`.releaserc`, `.github/workflows/release.yml`): a `feat:`/`fix:` push
  to `dev` makes a pre-release (`vX.Y.Z-dev.N`), to `main` a release. CI adds a `chore: Release ...` commit,
  so fetch and rebase before pushing.
- To release: wait for every review, push `dev`, wait for its pre-release, then `git push origin origin/dev:main`.
  That push starts the release by itself. CI's own release commit starts no run, as GitHub ignores pushes made with
  the workflow's token, so it carries no `[skip ci]`: with it, the push to `main` would start none either.

## Twitch's React Native screens

- Home and the stream screen (theatre, chat) are React Native (Hermes bytecode bundle, Fabric). Their views carry
  React test ids as the view tag `react_test_id`; uiautomator shows them as resource-id (it only dumps with the video
  paused). Debug mode logs the test id tree of a screen, and each test id once as it is first drawn.
- In-flow RN views can't be hidden natively without a gap (Yoga keeps their space): `ui/InterfacePrelude` loads a
  JS script before the bundle (hook in `ReactInstance.loadJSBundle`, patch `ui/InterfacePatch.kt`) that drops elements
  by test id. React Native flushes its start-up buffer after the first script it runs, so the JS thread is held from
  the hook until the method's end (Twitch's bundle queued); without that, buffered calls could reach JS before the
  bundle registered its modules.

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
- Afterwards leave the phone at rest: home screen, Twitch and Morphe Manager force-stopped, and any setting changed for
  a test set back.
- The unpatched Twitch APKMs sit in the root for patching on the PC; `*.apkm` is git-ignored.
