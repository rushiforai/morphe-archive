# Balatro technical notes

[Setup guide](balatro.md) · [Mod catalog](balatro-mods.md)

**Remove potential malicious code (AN1 or APKVision)** targets two ARM64 builds of `com.playstack.balatro.android` version 1.9, build 48. It runs separately from **Offline sandbox**. Cleanup alone keeps Internet permission.

| Input | APK SHA-256 | link |
|---|---|---|
| `balatro_1.9-an1.com.apk` | `1069415b3c419eff2593734df2ed4368979ff6c54298c77e12fcdc01edc819df` | https://an1.com/7388-balatro-apk.html |
| `Balatro-v1.9-full-apkvision.apk` | `8638885f61a001484f9a53d48bd214c1db32327ba94c38426182cface5a7a470` | https://apkvision.org/games/strategy/balatro-116978/download/v1.9-apk/ |

The compatibility metadata lists both repack signing certificates. The cleanup patch checks the single DEX digest, the native file list and the hashes of the three retained game libraries and shared string library. These checks do not cover every APK entry. Compare the whole file against the table before testing.

## APKVision findings

The APKVision certificate SHA-256 is `a54b28d5675941c1d39d6937b4f8e4c69966dede417aca2785bd8dc840c8d1d8`.
The original APKVision file was inspected statically. Only a cleaned, sandboxed clone was launched.

- Relative to AN1, the manifest adds native library extraction and no new permissions. Both request Internet access. The three game libraries, shared string library and shared assets match byte for byte.
- APKVision replaces `PlatformActivity.onCreate(Bundle)` with a native method. The activity initializer calls `np.dcc.protect.EntryPoint.stub(7)`. The entry point loads `libstub.so`. The added `com.android.support.Main` loads `libAPKVISION.so` and declares a native configuration method.
- There are 71 APKVision-specific classes under `np.dcc`, `com.android.support` and `androidx.loader.app.services`. They include HTTP connection, WebView and external intent code. The only direct reference into those namespaces from the shared classes was in the activity initializer. The added `assets/AVConfig.json` has a TrueType font header.
- The APKVision sample lacks the AN1 update and toast classes. Comparing against the supplied Play Store 1.8 base found identical Lua files, but 1.8 is a different version. There was no publisher-signed 1.9 reference.

The native entry point can run code at startup. Static inspection did not establish its complete behavior, data theft or a specific network destination. The APK remains a third-party build even after cleanup.

### APKVision cleanup

`misc/an1/ApkVision.kt` removes the activity initializer and restores the call to the existing game startup body. The patch strips the methods and fields from all 71 injected classes. Empty class definitions remain. It deletes both extra native libraries and the font asset. Both repacks use the existing shared string cleanup.

### Verification

Both inputs were patched with cleanup alone and with cleanup, Offline sandbox and In-game mods together. The APKVision test clone reached the Mods catalog on an offline Android emulator. This was a startup check, not a full gameplay or network audit. The [earlier security audit](balatro-security-audit.md) covers only its listed AN1 output.

Run these checks from the repository root with Python 3, baksmali and aapt on PATH. Omit `--offline` for cleanup-only builds.

```sh
python3 tools/verify_balatro_cleanup.py apkvision /path/to/cleaned-apkvision.apk --offline
python3 tools/verify_balatro_cleanup.py an1 /path/to/cleaned-an1.apk --offline
```

## What AN1 added

| Addition | Where | Effect |
|---|---|---|
| Update check | `org.libsdl.app.services.Event`, started from `SDLActivity.injectEvent()` | GET `https://an1build.com/<package>/` (base64 in the code), JSON `LatestBuild`/`LatestVersion`/`url`, "MOD Update Available → Download" dialog |
| Toast | `com.android.unityengine.UnityPIayerNativeActivity.Init(Context)` (capital I), from `PlatformActivity.onCreate` | "AN1.COM" toast on first launch (prefs `IsUnityEngine`) |
| String encryption | `a1.b2.c3.d4(int)` → native `kgsuylfb`, `lib/arm64-v8a/libaaaaaaaa.so` | 1347 `const-string`s replaced by `const/16 id; invoke d4; move-result-object` (same register). AES-128-CBC with a row-major state; see `An1Strings.kt` |
| Crack | manifest, `com.pairip.*`, `libpairipcore.so` NEEDED entries | PairIP removed. Not reverted |

Game Lua files match the supplied Play Store 1.8 base.

## AN1 cleanup

`misc/an1/RemoveRepackPatch.kt` handles the AN1-specific hooks.

- raw resource patch reads the string table from `libaaaaaaaa.so`, then deletes the library;
- every void method of the update-check class and the toast method return at once;
- each `d4` call becomes `const-string vX, "<plain string>"`; `a1.b2.c3.<clinit>` (loadLibrary) returns at once.

Tested 2026-12-19 on the BeloteTest emulator: main menu reached, no AN1 prefs created, no
`d4` call left, `libaaaaaaaa.so` gone from the APK.

## Offline sandbox

### Local saves without Google sign-in

`misc/offline/PlayOfflinePatch.kt`:

- `PlatformActivity.platformInitialize()` returns right after `onNativeReady()`, so
  `GamesSignInClient.isAuthenticated()` (automatic Play Games sign-in) is never called.
- `_snapshotsClient` and `_achievementsClient` are stored as null in the onCreate body
  (`PlatformActivity$c2020060320`, PairIP-restored code called through `t2.zESy.lmWpit` by
  reflection). `loadSaveGame`/`saveGame` then take their local path (`files/1-*.jkr`,
  dirty counters in `GameSavePrefs`); achievement methods null-check already.
- `assets/game.lua` `Game:main_menu`: the `love.platform.isOffline()` check that shows
  "This device is offline. The current save may be out of date." is replaced by `if false`.

Cloud saves are no longer read or written. A run resumes at its last checkpoint (blind select),
as in the unpatched build.

Tested 2026-12-19 on the emulator in airplane mode and online: no warning, no sign-in call,
saves written to `files/`, run resumed after force-stop.

### Network and permissions

`misc/sandbox/SandboxPatch.kt` (includes the local saves changes above):

- manifest: all `uses-permission` removed except VIBRATE and the app's own
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; `<queries>` removed;
- `isInternetAvailable()` returns false (it needs ACCESS_NETWORK_STATE);
- `initializeSingular()` returns at once.

Tested with the emulator online: process groups `9997 20195 50195` (no 3003 `inet`, so every
socket is refused by the kernel), no SecurityException or crash after a minute of play.

The sandbox patch also makes the two exported Play Games components (shortcut activity,
revocation service) private. Security audit of the patched APK:
[balatro-security-audit.md](balatro-security-audit.md).

## Skip intro animation

`layout/SpeedPatches.kt`: `Game:splash_screen` (assets/game.lua) already goes straight to the main
menu when `G.SETTINGS.skip_splash == 'Yes'`, a setting with no option in the UI. The check becomes
`if true`. (The `splashVideo` path in main.lua only runs on Apple Arcade builds.)

## Fast-forward scoring

`layout/ModsPatch.kt` appends `resources/balatro/fast_forward.lua` to `assets/main.lua`.
While `G.STATE == HAND_PLAYED` in a run, `love.draw` draws a blue ▶▶ button at the right edge
(screen space, after `G:draw()`). The controller is locked during scoring (`interrupt.focus`), so
`love.mousepressed` hit-tests the button itself and swallows that press and its release. Once
tapped, `love.update` calls the game update with dt 1/30 up to 400 times per frame (50 ms budget),
setting `G.ACC = 16` and adding 0.3 s to `G.TIMERS.TOTAL` before each call, with `G.F_MUTE` on,
until the state leaves HAND_PLAYED (DRAW_TO_HAND or NEW_ROUND). The events themselves run, so
score, money and joker effects are those of the normal sequence.

Tested: pair of 9s → 56, high card K → 15, scoring done within ~1 s of the tap, button gone after.
