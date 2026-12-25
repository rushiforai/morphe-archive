# Balatro (AN1 build): technical notes

Local branch only, not for release: the target is the AN1.com repack `balatro_1.9-an1.com.apk`
(`com.playstack.balatro.android` 1.9, versionCode 48, arm64-v8a), signed with
`CN=A1, L=Lazyland, C=RU` (SHA-256 `1cbd2d05…0c98`). The Play Store build is protected by PairIP
and cannot be patched (a re-signed copy crashes at launch).

## What AN1 added

| Addition | Where | Effect |
|---|---|---|
| Update check | `org.libsdl.app.services.Event`, started from `SDLActivity.injectEvent()` | GET `https://an1build.com/<package>/` (base64 in the code), JSON `LatestBuild`/`LatestVersion`/`url`, "MOD Update Available → Download" dialog |
| Toast | `com.android.unityengine.UnityPIayerNativeActivity.Init(Context)` (capital I), from `PlatformActivity.onCreate` | "AN1.COM" toast on first launch (prefs `IsUnityEngine`) |
| String encryption | `a1.b2.c3.d4(int)` → native `kgsuylfb`, `lib/arm64-v8a/libaaaaaaaa.so` | 1347 `const-string`s replaced by `const/16 id; invoke d4; move-result-object` (same register). AES-128-CBC with a row-major state; see `An1Strings.kt` |
| Crack | manifest, `com.pairip.*`, `libpairipcore.so` NEEDED entries | PairIP removed. Not reverted |

Game Lua/assets are byte-identical to the Play Store 1.8.

## Patch

`misc/an1/RemoveAn1Patch.kt`, "Clear all AN1 Repack additions":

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

## In-game mods

Open Settings → Mods. Tap a blue (off) or green (on) entry for its description and controls.
The game saves each choice independently. Installing the catalog leaves all mods off by default.

| Mod | Behavior |
|---|---|
| LastHand | Mark first and last hands and optionally the first discard. |
| Fast-forward scoring | Tap the blue arrows during scoring. |
| Faster Cash Out | Run round evaluation at four times the selected speed. |
| Faster Planet Cards | Apply the hand upgrade without the long animation. |
| Always Show Seed | Show the seed and Copy button in the run options. |
| System Clock | Show local time during play. |
| Choose First Shop Joker | Select an unlocked Joker before starting a run. Tutorial and banned-card rules take precedence. |
| Lock the Deal | Tap a main-row price. Green prices stay through rerolls and subsequent shops until purchased or released. |
| Uncap Hermit | Double positive cash without the usual cap. |
| Easier Wheel of Fortune | Choose base odds from 1 in 4 to guaranteed. |
| Handy | Double-tap to buy, use, select from packs or highlight matching ranks. Double-tap Joker sales require a separate opt-in. |
| Easy Mode | Adjust starting money, hands, discards and slots before deck, stake and challenge modifiers. |

Settings for new runs do not rewrite existing runs. Disabling a mod does not undo purchases,
awarded money or other completed actions. Disabling Lock the Deal releases its holds.

Run the standalone checks from `patches/` with `lua src/test/lua/balatro/catalog.lua`.

### Fast-forward scoring

`layout/ModsPatch.kt` appends `resources/balatro/fast_forward.lua` to `assets/main.lua`.
While `G.STATE == HAND_PLAYED` in a run, `love.draw` draws a blue ▶▶ button at the right edge
(screen space, after `G:draw()`). The controller is locked during scoring (`interrupt.focus`), so
`love.mousepressed` hit-tests the button itself and swallows that press and its release. Once
tapped, `love.update` calls the game update with dt 1/30 up to 400 times per frame (50 ms budget),
setting `G.ACC = 16` and adding 0.3 s to `G.TIMERS.TOTAL` before each call, with `G.F_MUTE` on,
until the state leaves HAND_PLAYED (DRAW_TO_HAND or NEW_ROUND). The events themselves run, so
score, money and joker effects are those of the normal sequence.

Tested: pair of 9s → 56, high card K → 15, scoring done within ~1 s of the tap, button gone after.
