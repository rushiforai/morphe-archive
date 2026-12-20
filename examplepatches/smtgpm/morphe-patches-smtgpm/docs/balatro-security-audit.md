# Balatro (AN1 build): security audit of the patched APK

Audit of `balatro_1.9-an1.com.apk` after the five Balatro patches of this branch, run on
2026-12-19. Each check was run once by hand, on the APK file and on an emulator.

**Verdict.** None of AN1's additions can run, and the app cannot reach the network. All 35 checks
pass. Android's kernel refuses every internet socket from the app, whatever code asks for it:
Java, native or Lua. The ways the app can still reach anything outside itself all go through
Android and are listed under [What remains](#what-remains). None of them can send data unless you
tap something.

| | |
|---|---|
| Input | `balatro_1.9-an1.com.apk`, sha256 `1069415b3c419eff2593734df2ed4368979ff6c54298c77e12fcdc01edc819df` |
| Reference | Play Store Balatro 1.8 split APKs, extracted from a phone |
| Patches | Remove AN1 additions · Play offline without Google sign-in · Skip intro animation · Fast-forward scoring · Sandbox (no network, no permissions) |
| Output tested | sha256 `02504e9560af991bfd7515a734cc66c9ec532f6d368f63411fec7351ed22f736` (signed with a local test key, so yours will differ) |
| Device | Android 14 emulator (x86_64, Google APIs, rooted), with and without network; Fairphone 6 (Android 16, LineageOS with microG) for the Play services checks |

## What was checked

### 1. AN1's additions are gone or dead

| Check | Result |
|---|---|
| String decryptor library `libaaaaaaaa.so` | Deleted from the APK |
| Calls to the decryptor `a1.b2.c3.d4()` | None left: the 1,347 call sites now hold the plain strings |
| Decryptor class initializer (`System.loadLibrary`) | Returns at once |
| Update checker `org.libsdl.app.services.Event` (requests `an1build.com`) | All 7 methods return at once; only constructed from its original call site in `SDLActivity` |
| "AN1.COM" pop-up `com.android.unityengine.UnityPIayerNativeActivity.Init` | Returns at once |
| AN1 text (`an1build`, `AN1.COM`, their base64 forms) | Only inside those two dead classes; none in other code or native libraries |
| AN1 preference files (`lihqqwgghn`, `IsUnityEngine`) | Never created on a fresh install |

The patcher cannot delete classes, so the two AN1 classes stay in the dex as unreachable code.

### 2. Nothing else was added to the game

Compared with the Play Store 1.8 APKs:

- **Assets.** Every game script, image, sound and shader is byte-identical except the patches' own
  edits: two lines in `game.lua` (skip intro, no offline warning) and the fast-forward block
  appended to `main.lua`. `info.txt` changes only because the 1.9 wrapper bundles a newer
  Singular SDK. The 16 random-named assets in the Play build are PairIP's encrypted code.
- **Native libraries.** The three `.so` files have the same names. Their only removed link is
  PairIP (`libpairipcore.so`, `ExecuteProgram`). They add no network or process import (`socket`,
  `connect`, `dlopen`, `system`, `popen`, `exec*`, `fork`). They link only Android's own libraries
  and each other.
- **Code.** No `DexClassLoader`, no `Runtime.exec`, no `ProcessBuilder`. No extra `.dex`, `.jar`
  or `.apk` inside the APK. The second dex is the patcher's split of the original code.
- **Components.** Same activities, services and providers as the Play build, minus PairIP's
  license check.

### 3. No network

| Layer | Result |
|---|---|
| Requested permissions | Only `VIBRATE`, plus the app's own internal receiver permission. Removed: `INTERNET`, `ACCESS_NETWORK_STATE`, `BLUETOOTH`, `WRITE_EXTERNAL_STORAGE`, advertising ID, billing, license check, install referrer |
| Kernel filter (eBPF `sUidPermissionMap`) | App UID listed as `PERMISSION_NONE`: no internet sockets |
| Process groups | `inet` (3003) absent |
| Open sockets while playing | Only local Unix sockets (input, graphics, logging); no TCP, UDP or raw socket owned by the app |
| Singular tracker | Never started: no `singular-*.db` and no `pref-event-index` on a fresh install |
| Google telemetry (`datatransport`) | Its queue database exists but stays empty (0 events); scheduling fails without `ACCESS_NETWORK_STATE` |
| Game's online check | `isInternetAvailable()` always returns false, so the game never waits for cloud saves |

The network test ran with the emulator's network **on**, which is the case that matters.

### 4. Other apps

| Check | Result |
|---|---|
| Package-visibility `<queries>` | Removed: the app cannot list Facebook or Instagram. Play services and the Play Store stay visible on phones where they are system apps (or microG), so the two checks below rely on code changes |
| Play Games | The SDK never starts and no Play Games client is created: no sign-in request reaches Play services, and no account picker appears (checked on the phone with microG) |
| Play billing | The app never connects to the billing service (checked on the phone: no billing call in Play services' log) |
| Exported components | Only the launcher activity. The patch made the Play Games shortcut activity and the sign-in revocation service private |
| Launcher intent data (`file://`, `content://`) | Ignored: the build has `embed=true`, so it never loads a game file another app passes |

### 5. Stability

No crash or `SecurityException` from a fresh install through a played hand with fast-forward.
Saves are written to the app's private storage.

### Correction (same day)

The first version of this report said Play billing and Play Games were unreachable. That was only
true on the emulator, which has no Play Games service. On a phone with microG, Play services
stays visible without `<queries>`. There, the Play Games SDK signed in automatically at launch:
Play services sent a sign-in request for the phone's Google account to Google, which refused it
(the re-signed app is not registered), and then showed an account picker. The app itself still
had no network access; the request went through Play services. Billing connected too, though
billing was disabled. Both are now cut in the code: the offline patch never starts the Play
Games SDK, and the sandbox patch never connects to billing.

## What remains

These are not loopholes in the patches, but they are the limits of the sandbox.

- **Links you tap open in your browser.** The game has a few links in its menus (Discord,
  playbalatro.com, Twitter, YouTube, Steam, two Google Forms). They are fixed addresses in the game
  scripts. The game only opens them when you tap one, and the page then loads in the browser,
  outside the sandbox.
- **Android backup.** `allowBackup` is still on, so Android's own backup can copy your saves to
  your Google account. That is the system copying the files, not the app sending them. It is also
  the only way to get your progress back after a reinstall. Turn off backup for the app in the
  phone's settings if you don't want it.
- **Calls to system services.** Like every app, the game talks to Android's system services:
  graphics, sound, input, vibration. Without network permissions, none of them can carry data
  off the phone for it.
- **The APK is still AN1's crack.** PairIP is removed and the APK is not signed by Playstack.
  This audit covers what the code does, not where it came from.
- **Tested on an emulator and one phone.** The kernel network block is the same on any Android
  10+ phone. The full play test (a hand, fast-forward, saves) ran on the emulator; on the phone,
  the game was checked up to the start of a run.

## How the checks were made

- **Negative control.** The same checks were run on the unpatched AN1 APK. 12 of the 24 checks
  on the APK file failed there: permissions, queries, exported components, the decryptor library
  and its callers, the update checker, the pop-up, the online check, Singular and AN1's added
  library. So the checks do detect what they look for.
- **Tools.** `apktool` decoded the manifest and code, `readelf` and `nm` listed what the native
  libraries link and import, and `adb` ran the emulator checks with root access.
