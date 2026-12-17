# AGENTS.md — how to work on this repo

A Morphe/ReVanced patch bundle for **YouTube VR 1.94.08 and 1.93.10** on Quest 3 (`eureka`, Snapdragon XR2 Gen 2),
plus a Java extension injected into the app. Read this before touching anything; the traps in
"Measured traps" have each cost a full build-install-device cycle.

Deep detail lives in `docs/`: **`FINGERPRINTS.md`** (measured anchors and anchors measured *not* to
work — read it first), `INTERNALS.md`, `SPONSORBLOCK-NOTES.md`.

## Layout

| path | what it is |
|---|---|
| `patches/src/main/kotlin` | the patches (Morphe patcher API, Kotlin) |
| `extensions/src` | Java injected into the app: compiled with `javac` against `android.jar`, then `d8` into `ytvr-extension.dex` inside the `.mpp` |
| `scripts/patch-and-install.ps1` | the one-command pipeline: build → patch → install |
| `scripts/fetch-stock-apk.mjs` | downloads the newest stock APK from the store CDN straight into `apk/`, named for `check-apk.ps1`'s sweep ("download the newest apk" = `node scripts/fetch-stock-apk.mjs`; it prints the token steps when `apk/.meta-token` is missing or refused) |
| `build/probe/` | gitignored scratch: headless harnesses, probe scripts, screenshots |
| `apk/` | gitignored: the stock APKs, patched builds, the official Morphe bundle, the fetch script's token file |

## Requirements

The short version below is the full table, because a missing one fails in a
confusing place:

| tool | why it matters | where it is looked for |
|---|---|---|
| JDK 21 | Gradle, and `javac` for the extension | `JAVA_HOME` |
| Node.js 26.15.0 (LTS) | `npm ci`, semantic-release, and the Node test suites | `.nvmrc` |
| `android.jar` | the patch build compiles against it | `-PandroidJar`, `$ANDROID_JAR`, else `~/tools/android/android.jar` |
| `r8.jar` | dexes the extension into the `.mpp` | `-Pr8Jar`, `$R8_JAR`, else `~/tools/r8/r8.jar` |
| Morphe Desktop jar | applies the bundle to the APK | see the pipeline below |
| `adb` | the only way to test anything | `PATH` |
| `d8` (Android SDK build-tools) | dexes the extension into `ytvr-extension.dex` inside the `.mpp` | `PATH` |
| jadx | reading the app's bytecode and checking the patched dex | `PATH` |
| REA | device integration + APK analysis (optional) | `PATH` |

## Working loop

```powershell
$env:JAVA_HOME="C:\Users\<your-user>\tools\jdk21"
.\gradlew.bat buildAndroid --no-daemon --console=plain
pwsh -NoProfile -File scripts\patch-and-install.ps1 -Apk apk\com.google.android.apps.youtube.vr.oculus.apk `
    -PackageName app.morphe.android.youtube -AppName "YouTube VR (patched)"
```

* The script uses the newest `patches/build/libs/patches-*.mpp`. If `gradlew` did not actually print
  `BUILD SUCCESSFUL`, the install silently uses the **previous** bundle — check the file's timestamp.
* The script fails loudly if the applied patch set is missing a patch you need (`-ExtraPatches`).
  `SponsorBlock` and `Patch settings` are both in the default set. SponsorBlock mines the dead
  screen's xml id and the category tokens; the **Patch settings** resource patch builds the hub
  XML, and its `dependsOn` runs SponsorBlock first.
* `buildAndroid` also runs **Spotless** (ktlint for `patches/src/main/kotlin`, google-java-format
  AOSP for `extensions/src`) and **detekt** (defaults, baselined at `config/detekt/baseline.xml`);
  both are ratcheted/baselined so pre-existing code never churns and new code must pass. After
  touching sources run `./gradlew spotlessApply detektBaseline` if the gate fails on old patterns.
  The extension's javac runs `-Xlint:all` (warnings, not errors).

* A green `Applied:` list is **not** proof the right method was patched. Verify on the device.
* **Launching is not playing.** The app handles watch URLs, so playback starts with no taps:

  ```powershell
  adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ" `
      -n app.morphe.android.youtube/com.google.android.apps.youtube.vr.activities.YouTubeVrActivity
  ```

  That is how the `saj` VerifyError above was reproduced (`adb logcat -b crash` names it, and the
  process restarts, so a fresh PID is not proof of health) and how `starting videos at 4320p` was
  read back. A build that launches can still be dead at the first video: the player's class verifies
  when it is first *used*, not when the app starts.

## Device access

Both recipes below come from **[REA](https://github.com/morluto/rea)**'s device integration
documentation; plain `adb` is what actually executes them. One
caveat if you reach for REA's CLI here: `rea capture-adb-screen` failed in this environment (a schema
error demanding an output directory, then `unreadable_output` once given one), so use the `screencap`
route below instead.

**Wireless adb** (removes the cable):

```powershell
adb tcpip 5555                    # once, over USB
adb connect <quest-ip>:5555       # then untethered on the same Wi-Fi
$env:ANDROID_SERIAL="<quest-ip>:5555"   # pin it: two transports make bare adb ambiguous
```
The env var is inherited by child processes, so the install script keeps working. `adb tcpip` resets
on reboot and needs one USB moment to re-enable.

**Capture without wearing the headset** (verified on this device):

```powershell
adb shell svc power stayon true        # flag alone is NOT enough
adb shell input keyevent KEYCODE_WAKEUP # ...the display must be woken AFTER setting it
adb shell screencap -p /sdcard/shot.png # write ON DEVICE: host-side redirection can mangle bytes
adb pull /sdcard/shot.png
```
Frames are 4128x2208 stereoscopic (both eyes; crop one half if useful). The wake-and-launch
recipe as one command lives in `scripts/device-log.ps1` (stay-on, WAKE, clear logcat, `am start`
with a watch URL, then the extension's lines / crash buffer / process / Guardian check).

* **A headset that is not being worn sleeps, whatever the power state.** Measured 2026-10-13: AC power
  connected *and* `stay_on_while_plugged_in = 15` set, with `mWakefulness=Asleep` anyway -- Horizon OS
  overrides Android's stay-awake flag from the wear sensor. So the documented "set the flag, then
  `KEYCODE_WAKEUP`" pair only holds while the headset believes it is worn: wake immediately before
  **each** launch and each capture, and expect an `am start` against a sleeping headset to be *cached*
  rather than run -- the capture then comes back with zero matching lines, no crash, and no error from
  `am start` either (see the Guardian trap in the measured table).
* **You cannot fake being worn, and video playback does not start at all in an unattended session.**
  Measured 2026-10-13: with the headset off the head, `am start` reaches the app, the app loads and its
  extension logs, but `onPlaying` never arrives -- twice, 45 s and 65 s apart -- so any check that
  depends on *playback* (the spoof's fetch result, the media requests, the decoded size, whether an ad
  plays) needs a human present or the headset worn. Panel-mode *launch* works unworn; playback does not.
  Immersive playback additionally stops the moment it comes off the head
  (`STOPPAGE_VR_ACTIVITY_STOP_NO_BACKGROUND_PLAY`), and the documented
  `com.oculus.vrpowermanager.prox_close` broadcast answers `result=0` (no receiver). Covering the
  proximity sensor is the lab trick, not something to do to someone's headset.

**You cannot inject input.** `adb shell input tap` at panel coordinates is ignored (the panel is
hit-tested in 3D space, not at display coordinates), and key events go to the VR shell — a
`KEYCODE_DPAD_DOWN` opens the shell's control bar rather than moving focus in the app. So: rendering
and log verification are self-service; anything that needs a *tap* needs the human. Ask for one
specific tap, then verify the rest yourself.

**Privacy.** Screenshots contain the account name and avatar. Keep them in `build/probe/shots/`
(gitignored) and never commit or share them. The same goes for the app's preference file contents.

Other device notes: the original activity path is what still resolves for `am start -n <pkg>/<activity>`
on this clone; `com.oculus.vrpowermanager.prox_close` is accepted but answers `result=0` (no receiver —
do not rely on it); the app is not debuggable, so `run-as` cannot read its preferences.

## Verification discipline

This repo's central lesson, paid for repeatedly: **make the feature say what it did**, then read that
from the device.

* Prefer log signatures over assumptions: `SponsorBlock: effective: sponsor=skip-once …` reports the
  behaviour actually in force, `behaviour set: <category>=<value>` reports a write, `coloured the
  'Sponsor' row #ff00d400` reports a paint. Each of those has verified a change with no taps at all.
* Read the **patched dex** when a hook matters:
  `jadx --single-class androidx.preference.Preference -d out apk/ytvr-final.apk`, then confirm the
  injected call is where you think it is.
* Headless tests for logic that needs no device live in `patches/src/test` (JUnit, run by
  `buildAndroid` — and therefore by CI — automatically): `SponsorBlockModelTest` (behaviour model),
  `SponsorBlockPickTest` (picker precedence, plus a guard that the picker key never equals the
  legacy switch key), `VerboseLogGateTest` (the log gate, plus the key contract with
  `SettingsXml.kt`), `SettingsXmlLayoutTest` (the real `restructureSettingsXmls` against one
  decoded `res` directory, the shape `decode` hands the resource patch), and
  `scripts/tests/UpstreamCheckTest.mjs` (the upstream-version
  decision table, run by a `build.yml` step). They were promoted from hand-run `build/probe`
  harnesses. A fake `Context` is not possible — `android.jar`'s `ContextWrapper` constructor is a
  stub — so keep decision logic in pure functions and test those.
* **A store update lands** (the `upstream-update` issue from the cron checker): run
  `node scripts/fetch-stock-apk.mjs` — it downloads the newest LIVE binary into `apk/` through the
  user's own Meta session, named so `check-apk.ps1`'s sweep classifies it. It prints the steps for
  pasting the `oc_ac_at` cookie into `apk/.meta-token` whenever the token is missing or the CDN
  refuses it; against a current checkout it is a no-op. Only the *newest* build is fetchable this
  way — an exact older version is still a DownQuest/headset-backup job
  (docs/GETTING-THE-APK.md). The download is hash-verified in-script and was measured
  byte-identical to DownQuest's output for 1.93.10.
* The headless **patch-run gate** `scripts/check-apk.ps1` patches every supported stock APK in
  `apk/` with the current bundle (`-NoInstall`, default options) and fails on any failed patch,
  audit finding or role mismatch. A version is "supported" when its verified
  `tools/dexaudit/roles/<version>.json` is committed: a stock APK **older** than the newest
  supported target is skipped with a note, while one **newer** than it fails the run — that APK is
  the store update the gate exists for, so it must not pass silently (re-derive it, then commit
  its roles file). An APK whose filename carries no version needs `-Apk <path>`. This is the
  version-bump check: a fingerprint that stopped matching shows up here in minutes, without the
  device. It needs a stock APK, so it cannot run in CI — run it before pushing, and whenever a
  store update lands. The supported-version list it walks is itself policy-checked:
  `SupportedVersionsPolicyTest` holds it to the latest two normal targets, each with a
  `// Kept: <reason>` comment above it (see docs/VERSIONING.md).
* Never narrow a configuration that was verified: one "tidy-up" that relabelled a single itag made the
  8K quality option disappear from the menu.
* Diff the applied patch set against the previous build before installing over the user's app.

## Auditing a patched APK (`scripts/audit-patched-apk.ps1`)

Run this after any patch run you intend to trust:

```powershell
pwsh -NoProfile -File scripts\audit-patched-apk.ps1                       # full audit
pwsh -NoProfile -File scripts\audit-patched-apk.ps1 -SkipXml -SkipReach    # the fast half
pwsh -NoProfile -File scripts\audit-patched-apk.ps1 -Bundle patches\build\libs\patches-1.24.0.mpp   # CI mode
```

`scripts/patch-and-install.ps1` runs the fast half on every install (`-SkipAudit` to bypass) and
**refuses to patch when the bundle is older than `patches/src` or `extensions/src`**. That staleness
guard exists because a green `Applied:` list cannot see it: on 2026-10-13 a review agent had the
extension sources moved aside while `buildAndroid` ran, so the installed bundle did not contain the
crash fix that was in the source.

| check | the incident it catches |
|---|---|
| sources vs the shipped extension dex | a class or static method in `extensions/src` that the APK's extension dex does not have -- an APK built from different sources than the ones on disk (the stale-bundle incident above) |
| patch defaults vs `$RequirePatches` | a default-on patch the install script does not require, so the patcher could skip it silently. This drifted by hand twice on 2026-10-13 (the SSAI removal, then QUIC becoming default-on) |
| reachability | an app method we injected into that nothing calls. The audit resolves the legitimate shapes itself -- a supertype declaration the method overrides (a lifecycle callback, or Cronet's request factory), a call site or method handle (a lambda), and a native library containing a name long enough to mean anything -- and only complains about what is left. `tools/dexaudit/known-callerless.txt` is the escape hatch for a genuine case it cannot prove, and it is **empty**: the 2026-10-13 build's 26 hooks are all explained by the tool. This is the check that would have flagged the DRC patch on day one, which overrode nothing and was read by nothing |
| cast lint | an object result stored into a field of another type with no `check-cast`: the `saj` VerifyError, which launches fine and dies at the first video. `-SelfTest` points the lint at the pre-fix fixture and fails if it does not fire -- CI runs that, because a lint that cannot fire is worse than none |
| settings XML | an unqualified `@name` reference (the encoder stores it as a raw string and the hub crashes on inflation), plus a printed list of the hub's rows and summaries, so a row whose advice `CategoryRows` overwrites is visible instead of invisible |
| role match (`-Roles <json>`, driven by `check-apk.ps1`) | a re-anchor whose fingerprint matched the wrong-shaped-but-wrong method: the patch run stays green and only this check notices the hook moved house. `tools/dexaudit/roles/<version>.json` holds the verified build's injection-site set (site, extension call(s), role; a multi-reference site lists every call in `calls`); the patched APK's inventory must equal it exactly. Generated from a verified build when a version is re-anchored -- a supported version without a roles file fails `check-apk`. The diagnostics build adds one site the default-options file omits (the innertube route log), and the ad-slot accessors cannot appear at all (their early return carries no extension reference; their exact-name fingerprint branches fail loudly on a rename instead) |
| bundle mode (run by `build.yml`) | a patch template naming an extension member the extension dex does not have -- the half that needs no stock APK. The templates' injected smali lives in *string constants*, so the same `Lclass;->member` pattern reads out of whichever shape the bundle carries: a patcher 1.x template dex, or the `.class` template files a patcher 2.x bundle ships under `app/` (a dex-only scan found **0 references** there and passed vacuously -- caught by the pre-push review 2026-10-30). Membership is the exact `Lclass;->name` from `DexAudit extmembers`, not a substring of the dex: `log` used to satisfy `logGateToggle`. A same-length mutation (`bindRow`->`bindRoX`) fails the audit with exit 1 |

**Four of these checks were wrong when first written, and each failed silently rather than noisily** --
worth knowing before trusting any check added here. The caller needle was built as `Lsaj;;-><init>(`
(the inventory's owner already carries its `;`), so *every* hook looked caller-less. The `inherited` mode
was handed `Lowner;#method` -- the audit's own site format -- while parsing `Lowner;->method`, so no
override was ever found. The sink pattern allowed one register where smali's `iput-object` takes two
(`iput-object vA, vB, Lclass;->field:Type`), so the cast lint never fired. And a one-character method name
(`a`) is a substring of every `.so` ever built, so the native-string test "explained" twenty hooks at
once. Measure a check against a case it *must* catch: `-SelfTest` now enforces that for the lint, and the
reachability list is the check's own report of what it could not explain.

Two PowerShell traps are baked into that script's shape, because both cost time here: a function must
print **only** what it means to return (javac's chatter joined the returned classpath and every later
call operator was rejected as invalid), and no local may be called `$java` (it shadows the JDK path,
and the next invocation tries to execute a `.java` file as a command).

The dex reader is `tools/dexaudit/DexAudit.java`, compiled on demand against the patcher's own
`smali-dexlib2` + guava out of the Gradle cache, so the audit and the patcher agree on what a dex says.

## Measured traps (each verified on the device — do not re-try)

| trap | consequence |
|---|---|
| XML inflation never calls `setTitle`: `Preference`'s constructor reads `android:title` from the `TypedArray` and assigns the field | a title-setter hook fires for nothing |
| `Preference.b(View)` is a shell that calls `D()`, and `SwitchPreference.b` overrides it as **`final`** without calling the base | hooking either as "the row binder" paints nothing |
| the row binder is `a(<holder>)`; find it by the fact that it calls `TextView.setText(CharSequence)`, and its class by the literal `"Preference already has a SummaryProvider set."` | the only reason the category colouring works |
| a `ListPreference` must not share a key with a Boolean-writing switch: `SharedPreferencesImpl.getString` throws `ClassCastException` | opening the screen crashed; the pickers use `ytvr_mod_sb_behaviour_*` and the switch values are migrated |
| dialogs are never composited into the VR panel (`AlertDialog.show()` succeeds, nothing appears) | picker UI must not be a window |
| a `ListPreference` row is **inert here as well as invisible** | the app replaces androidx's preference adapter with its own, and that adapter dispatches the row click itself and does nothing for a widget type it does not know; androidx's picker is an `AlertDialog` on top of that. Either way the row renders and tapping it opens nothing — which is exactly how it reads from the headset. A setting row must be a plain `Preference` whose picker the extension builds **inside the row** (`CategoryRows`), which is how the behaviour pickers and `Default video quality` work (measured 2026-10-13, the "tapping Default video quality opens nothing" report) |
| an injected call that hands back `Object` must be followed by a `check-cast` to the field's own type | the class verifies at first *use*, so the app still launches and the failure reads as "playing a video crashes the app". Measured 2026-10-13: `VideoQuality.fixInitialResolution` returning `Ljava/lang/Object;` into `saj.j` (a `j$.util.Optional`) gave `VerifyError: Verifier rejected class saj: … [0x19] register v6 has type Reference: java.lang.Object but expected Precise Reference: j$.util.Optional`, from `sij.a` → `saj.<init>` on the main thread. The cast is a verifier hint, not a conversion |
| **an injected early return in a static, local-free method must use `p0`, not `v0`** | `mgn.c(zjp)` is static, takes one parameter and has no locals, so `v0` *is* `p0`. Injecting `const-string v0, …` / `invoke-static {p1}, …` there gave `VerifyError: Verifier rejected class mgn: vmo mgn.c(zjp): [0xFFFFFFFF] invalid reg index (3) in non-range invoke`, and the app died inside `Application.onCreate` -- **it would not open at all**, which reads like a broken install rather than a bad hook. A static method's first parameter is `p0` regardless of `.locals`; reuse it as the scratch register (measured 2026-10-13). **And do not expect a source-shape check to catch it**: a dex-wide "does every injected method name a register it has" lint was written for exactly this and *could not fire* -- rebuilding the same shape (an injected early return using `p1` and `v0` in the same static accessor) produced a dex whose registers are all valid, so the patcher evidently normalises them on the way in and that `invalid reg index (3)` is not reproducible from the source. That lint was removed rather than kept as reassurance. The guard that works is the one that already exists: install it and launch it |
| **`check-cast` satisfies the verifier, not the runtime** | returning a reflectively obtained `emptyProtobufList()` from a method declared `Lvmo;` passed the verifier and then threw `ClassCastException: wyn cannot be cast to vmo` at the first video. The empty object must be one the app itself hands out in that role: the ad-break renderer's own empty-list singleton (`Lvrm;->a:Lvmo;`, read out of the method by `loadedAndReturnedStaticField()`) is the right object for every ad-slot reader. Two failures, one afternoon: the verifier error killed startup, the cast error killed the first video -- and only the second was visible in the log as what it was (measured 2026-10-13) |
| **an injected block's scratch registers must fit the method's frame, and the frame is per-release** | the SponsorBlock defaults block injected `const-string v1` + five `const v2..v6` into `Application.onCreate` and verified on every build from 1.88.10 to 1.93.10 -- each carried a ten-register `onCreate`. 1.94.08 slimmed the method to **two registers** (one local + `this`), so the first 1.94.08 build was installed and **the app would not open at all**: `VerifyError: … onCreate(): [0xFFFFFFFF] register index out of range (2 >= 2)` -- and `const-string v1` was also clobbering `this`, which the stock body reads two instructions later. A green probe run cannot see this (nothing runs the bytecode); only install-and-launch catches it, which is why `-SmokeTest` exists. The durable fix: inject **single-register instructions only** (`v0`/`p0`) and bake values into `public static` extension fields via `const`+`sput`, fanning out inside the extension's own frame (`SponsorBlockSettings.installDefaults`, measured 2026-12-16). Two follow-on traps: the fields must be `public` -- the app class sputs into them (`IllegalAccessError` otherwise, the second launch attempt) -- and they live on `SponsorBlockSettings` specifically because Spotless' ratchet is per-file: editing any other extension file (e.g. `SponsorBlockOverlay`, byte-identical to `origin/main` until touched) turns on that file's whole-format check and its committed-but-never-checked violations fail the build |
| views added to the window's **decor** are not drawn either — only the app's own content subtree is rendered | picker UI must live *inside a row* |
| the row's text column is a **`RelativeLayout`** (title, then summary with `layout_below="@android:id/title"`) | `LinearLayout.LayoutParams` are ignored and the view lands on top of the summary |
| the row hook runs for **every row of every settings screen** | clearing a click listener on a row you do not recognise removes the app's own handler (this broke the "Patch settings" row once); return immediately for foreign rows |
| R8 renames androidx **members** but keeps **class names** (XML inflation needs them) | androidx types cannot be used from the extension, and reflective member names silently do nothing |
| every injected block in Application.onCreate is inserted at index 0, so the **last** insertion runs **first** | ordering is inverted: the verbose-log gate must be the last edit this patch makes, and a dump emitted before the gate opens must be re-emitted once it does (storeReady/dumpLogged in SponsorBlockSettings) |
| the two hosts put the patcher's **session** in different places, on the same patcher version: the CLI keeps one directory holding both the decoded tree (`temporaryFilesPath/apk/resources/…`) and the workspace (`PatcherConfig`: `fileWorkspace = temporaryFilesPath.resolve("workspace")`), while Morphe Manager deliberately splits them — tree under `cacheDir/patcher` where `cacheDir = fs.tempDir = app.getDir("ephemeral")`, workspace under `context.cacheDir/patch-workspace` ("Not under tempDir because the patcher wipes that directory when it starts") | **Historical — the mechanism it describes was removed** (2026-10-30): no code derives anything from `fileWorkspace.parentFile` any more, because the whole "find the decoded tree from the workspace" approach died with patcher 2.x's on-request decode (see the Desktop 2.x trap above; the XML work lives in the Patch settings resource patch). Kept because the underlying lesson stands: a host-specific path guess is a silent no-op until it is a thrown exception, and **the discovery that found it** — a real Manager run failing with `PatchException: Patch settings: no settings preferences XML under …/cache` — is why every resource search this repo does names every directory it tried |
| a plain androidx `SwitchPreference` on these screens can show the new state while `<package>_preferences` never receives the key | **explained 2026-10-11**: the screens' fragment sets its preference storage name to `"youtube"` before inflating (`fyp.W` calls `cfy.g("youtube")`; `cfy.c()` is `getSharedPreferences(name, 0)`), so every widget row commits to `youtube.xml` while the extension read `<package>_preferences`, a file that has never existed. Runtime proof: the key scan below shows all `ytvr_mod*` keys (pickers, master, markers, verbose) in `youtube.xml`. **Fixed the same day**: `SponsorBlockSettings.modPreferences` now reads and writes `youtube.xml` too, so the widgets own every row again; `CategoryRows.decorateLogGateRow` → `SponsorBlockSettings.setVerboseLogging` still writes the verbose value itself, so the gate follows the tap without waiting for the widget's apply |
| a settings-XML `@` reference must be **full `@type/name`**: the resource encoder stores an unqualified one (`@ytvr_vq_entries`) as a raw *string* instead of failing, and the attribute's compiled value becomes resource id 0 | opening the "Patch settings" hub crashed with `Resources$NotFoundException: Text array resource ID #0x0` inside `ListPreference` inflation (2026-10-13, the Default video quality picker's `android:entries`/`android:entryValues`). The encoder prints no warning, and a raw `rg -a` over the APK cannot catch it — the compiled XML's string pool holds the literal either way only when unresolved, so the check is a string-pool parse: the hub's pool must contain no `@ytvr_vq` literal, and resources.arsc must hold both array names |
| **a blob whose bytes disagree with `.gitattributes` reads as permanently modified** | `gradlew.bat` carried CRLF while `.gitattributes` says `*.bat text eol=crlf` (LF in the index), from the Dependabot wrapper bump `68cbae1` until 2026-10-13. `git status` always showed it modified, and a `git rebase --autostash` around it swallowed a pair of edits. The cure is a one-time history fix -- `git add --renormalize gradlew.bat` (that run staged 112 of 112 lines) -- and it cannot be automated into `git add .`, which never renormalises an unchanged file because its stat is unchanged. `build.yml` now fails on any recurrence and prints that command |
| **an object reaching native code is not evidence that native reads it** | the DRC patch hooked `PlaybackAgnosticUserPreferences.getIsDrcEnabled` on the strength of the object crossing the JNI boundary, and nothing ever read it. Measured 2026-10-13, three ways that agree: **no caller in any dex** (every reference is inside the class itself), the getter's name in **none** of the app's 40 `.so` files (while the sibling `setPlaybackAgnosticUserPreferences` *is* in `libgoogle3.so`), and **no call during a live playback** with the log gate open (`onPlaying` fired, the hook's own line never did). Before trusting a hook, ask what *calls* it — dex first, then the native symbol names, then a real run |
| **a sleeping headset with a Guardian dialog silently swallows `am start`** | `launch is blocked because: a Guardian dialog is currently showing. Caching launch` (from `[SEO] SystemUXController`, with `mWakefulness=Asleep` in `dumpsys power`) means the app **never started**: the capture comes back with zero matching lines, no crash, and no error from `am start` either. Measured 2026-10-13, after such a run looked like a broken build. Check the display state and that line before concluding anything about the patch |
| **when the spoof is refused, playback is stock -- ads included** | the ad-free property comes from *replacing* the app's player response with the spoofed client's (whose streams carry no ad time), not from removing an ad slot. So a refused fetch means the pre-roll returns and 8K is replaced by whatever the native ladder offers: measured 2026-10-13 as `player http=200 bytes=0` -> a 1080p session with an ad, whose log showed the ad creative and our own `pagead/` filter blocking it (the block cannot help -- the pre-roll is scheduled through the native SABR path). Clearing the app's ad slots instead was already measured to reset the playback director (`bestVideoFormat=0`, `STOPPAGE_DIRECTOR_RESET_INTERNALLY`), so the extension falls back deliberately; `SpoofStreams` now retries the fetch **once, 700 ms later, before arming the 5-minute cooldown** (`MAX_IMMEDIATE_RETRIES` per process), which recovers a blip but cannot beat a wall |
| **patcher 2.x hosts render a `values` map's *keys* and store its *values*** | Manager 2.2's `DropdownOptionField` and Desktop's `PatchOptionEditor` both pick by key and persist by value, and the official bundle declares `"Pure black" to "@android:color/black"` -- so on patcher 2.x a `values` map is `{display name: stored value}`. This bundle shipped the 1.x orientation (`{token: label}`), so changing any SponsorBlock category in Manager 2.2.0 stored `'Show on the seekbar only (never skips)'` and the patch's token check failed the whole pass (issue #45; the option API is unchanged 2.0->2.1, so this is a data bug, not a build one). Options are declared 2.x-style now, `storedChoice` also resolves the label a Manager has already persisted (nobody should be asked to reset saved options), and `PatchOptionValuesTest` pins all three maps. The patcher's own kdoc ("Eligible option values mapped to a human-readable name") still describes the 1.x reading -- trust the hosts and the official bundle, not the kdoc |
| **Desktop 2.x decodes resources on request -- a bytecode patch cannot read the resource tree** | patcher 2.x added `ON_REQUEST_RESOURCE_DECODING`: Desktop 2.x logs "Decoding resources on request, N files can be decoded" and decodes nothing until a resource patch asks, while Manager 2.2.0 still logs "Decoding all resources" up front. The settings screens used to be restructured from the *SponsorBlock* bytecode patch by walking the tree off `fileWorkspace`; on a real Desktop 2.x run of 1.88.10 that walk found an empty directory and threw `no settings preferences XML` -- after a full green run up to that point. The XML work lives in the **Patch settings** resource patch now (`decode(...)` is the sanctioned trigger, a no-op on up-front hosts; `dependsOn` orders it after SponsorBlock, which publishes the mined state through `PatchSettingsState`). Measured end-to-end on the device 2026-10-30. Two cousins of the same discovery: patches with a `finalize` block emit no "Applied" line until the finalize pass (an absent patch from the log may have executed fine), and 2.x *merges* the extension dex into the app's dexes -- the audit's single-"extension dex" text scan had to become `DexAudit extmembers`, an exact `Lapp/ytvr/extension/…` inventory across every dex, or it reported every source member missing on a good APK |

## SponsorBlock notes

* Preference keys: `ytvr_mod_sb_behaviour_<category>` (picker strings: `skip`, `skip-once`,
  `manual-skip`, `seekbar-only`, `ignore` — all five implemented since 2026-10-14), `ytvr_mod_cat_<category>`
  (legacy switches, migrated at start-up), `ytvr_mod_sb_enabled`, `ytvr_mod_sb_markers`,
  `ytvr_mod_sb_skip_once` (legacy), `ytvr_mod_sb_min_duration`, `ytvr_mod_sb_stats_segments`/`_millis`.
  The hub also carries `ytvr_mod_video_quality`, `ytvr_mod_verbose_logging` and — added 2026-10-13 —
  `ytvr_mod_quic_enabled`: a patch option seeds each one, and its hub row owns it from the first change
  onward. QUIC only applies after a restart, because Cronet builds its engine once per process.
  (`ytvr_mod_drc_disabled` was built the same way and was then dropped with its patch; see the DRC row
  in INTERNALS.md for why nothing read it.)
* The palette lives in `CategoryColours` and is shared by the seek-bar overlay and the settings rows,
  so a marker and its row cannot disagree. It also owns the button's wording (`skipLabel`).
* `CategoryRows` owns the row UI: colouring, the in-row behaviour list, the summaries of the two
  display-only rows (`Stats`, `Minimum segment duration`), and the one switch row whose *write* it owns
  as well (`QUIC (HTTP/3)`) — a `SwitchPreference` persists its own XML default on first bind, so a
  seeded row must not declare one.
* `manual-skip` is a real behaviour as of 2026-10-14: `SkipButtonCard` is the app's **own** skip-Ad
  card (same layout, same `addVrContentView` registration, same `gnd` panel slot, built by two bridge
  methods the patch adds to the activity and hooked off the app's skip-Ad-button constructor), hung
  `0.75` player-controls-panel widths left of that anchor, up for the phone patch's
  **3800 ms** window per segment. See `docs/SPONSORBLOCK-NOTES.md` Addendum 19.
* Upstream's default map is what ships (`sponsor=skip-once`; selfpromo/interaction/intro/outro/
  music_offtopic/poi_highlight = `manual-skip`; preview/hook/filler = `ignore`), and
  `migrateOldDefaults()` moves rows still holding this port's older defaults — chained, because a row
  can be two defaults behind (`skip` -> `seekbar-only` -> `manual-skip`), and **bounded**, because that
  walk runs inside `Application.onCreate`: a future edit that made the move table cyclic would
  otherwise hang the app's start-up with no crash and no log line. Both halves are asserted by
  `SponsorBlockPickTest`.

## Logging

The extension prints nothing unless its one gate is open. `VerboseLog` owns that gate and everything
above hangs off it.

* **The row, and who writes it.** `Verbose logging`, key `ytvr_mod_verbose_logging`, a
  `SwitchPreference` on the "Patch settings" hub, off by default (in the extension and in the row's
  own `android:defaultValue`). The extension reads and writes `youtube.xml` -- the file the screens'
  widgets persist to, see the trap above -- so the widget's own write reaches the gate, and
  `CategoryRows`' own write (`VerboseLog.setEnabled`) makes the gate follow the tap immediately
  rather than after the widget's async apply. The row renders the gate's *effective* state, so a
  development build shows it ON, and the stored value is sticky across `adb install -r`.
* **`-Diagnostics` also opens it.** The `Verbose diagnostics (development only)` option selects which
  hooks are installed *and* the gate's initial default, so a development build logs from its first
  line with no tap, while a build that never asks for the diagnostics (CI, a release, an end user
  applying the bundle) is silent. A stored choice outranks the option in both directions.
* **`-VerboseLogging` is the local-test switch, and it is the one that beats the stored value.** The
  `Force verbose logging (development builds)` option opens the gate *past* the row's stored value --
  which is the thing `-Diagnostics` cannot do, and why a device whose row was switched off once stays
  silent in a diagnostics build (the value is sticky across `adb install -r`; measured 2026-10-13,
  and it cost a session's worth of blind device runs). It installs no extra hooks and makes no probe
  request, so it is the cheap everyday build: `patch-and-install.ps1 -VerboseLogging`. A tap on the
  row still silences that session, and the next launch is loud again. Like `-Diagnostics` it also
  prints the two listing lines (the preference files, and which of them holds the `ytvr_mod` keys) —
  those are log lines, not hooks, and they are what tells you *where* a setting went.
* **One gate.** `VerboseLog.log(tag, message)` is the only place in `extensions/src` that prints;
  every class's `log(String)` is a one-line delegation to it, and `android.util.Log` is used nowhere
  in the extension. A closed gate reads one volatile field and returns before the message is
  formatted. The one deliberate exception is `VerboseLog.logGateToggle(value)`, the ungated echo of
  the verbose row's own tap: gating it swallows it (a tap ON logs while the gate is still shut; a
  tap OFF loses the race against the preference listener closing the gate from the disk-write
  thread), and the echo is the one line that proves a tap worked.
* **Testing the silent default** on a device that has had the row on needs
  `adb shell pm clear app.morphe.android.youtube` (the sticky value survives reinstall; this wipes
  SponsorBlock settings too) or a toggle-off.
* **A development build lists its preference files** (`VerboseLog.logPreferenceFiles`, only when the
  gate is open): the *names* of everything in `shared_prefs/`. That line exists because a switch on
  these screens can show a new state while the file this extension reads never receives it, and the
  only way to tell "never written" from "written somewhere else" is to look.
* **And names the file that holds the mod's keys** (`VerboseLog.logYtvrKeyLocations`, same gate):
  one line per preference file containing keys prefixed `ytvr_mod`, key *names* only. Since the
  extension reads `youtube.xml` itself this is a cross-check rather than a hunt, but it is what
  found the original split (2026-10-11: every `ytvr_mod*` key sat in `youtube.xml` while the
  extension read a file that did not exist).

## Project state and open problems

This file is about *how to work here*, not about what the project currently does. The state of the
hard problems -- the streaming spoof's current limits (unauthenticated `youtubei/v1/player` requests
being refused for every client tried), the SponsorBlock feature set and what is
still missing -- is in **`docs/SPONSORBLOCK-NOTES.md`**. Measured
anchors and the anchors that *failed* are in `docs/FINGERPRINTS.md`.

One operational rule belongs here, because ignoring it costs an outage: the 8K path depends on a
response YouTube can withhold at any time, so the fetch fails open (playback keeps working without 8K).
Five switches are easy to conflate here, cheapest first. `-VerboseLogging` only logs (no extra hooks,
no network): it is what a local test build wants, and it is also the only one that ignores the
"Verbose logging" row's stored value. `-Diagnostics` adds the innertube route log, the media-request
log and **one** fixed-video probe fetch per launch (`SpoofStreams.probe()`). `-ForceFallback`
(development only) makes every video take the native fallback -- the state a refused spoof leaves the
app in, and the only state in which the client-side ad machinery runs at all -- which is how the
ad-blocking fix was measured without waiting for YouTube to refuse the spoof, and why a fallback bug
can now be reproduced on demand instead of hoped for. `-SmokeTest` (development only) launches the app
after installing and fails the run if it crashed: the one check that catches an injected hook the
verifier rejects, which reads as "the app does not open" rather than a crash -- and with no process at
all it says INCONCLUSIVE instead of passing, because a sleeping headset caches the launch. It was
written for exactly that failure (measured 2026-10-13) and passed on its first real run. The ~14-request identity
**matrix** is its own option, `-IdentityProbe` (default off, and the install script refuses it without
`-Diagnostics`, whose route log its output needs) -- that is unauthenticated traffic of the kind that
gets an IP's innertube requests refused, so it stays off in every default build and must not be
re-hammered. All five default to **off**, and a default apply injects none of them: measured
2026-10-13 on a no-option build, the patched `Application.onCreate` carries exactly one `VerboseLog`
call, `init`, so a release is silent unless the viewer's own row says otherwise.

## Releases and CI

**Branches.** Work on `develop`. `main` is the stable branch and takes changes only through a pull
request, which `open_pull_request.yml` opens (and keeps updated) automatically on every push to
`develop`. Never commit to `main` directly.

**Nothing is built or released by a push to `main`.** `release.yml` is `workflow_dispatch` only, so a
release happens when someone asks for one: dispatch it from `main`, and semantic-release decides whether
the commits since the last tag justify one (`.releaserc.js` also allows pre-releases from `develop`).
`build.yml` compiles the bundle on every push to `develop` that touches code (its `paths` filter skips
docs-only pushes) and cancels superseded runs, so a burst of pushes costs one build. That check is the
gate before merging, and it shows on the pull request because the PR's head commit is the one it built.

**Every release's notes end with a generated "📱 Supported app versions" section.** The
`generateNotes` plugin `.github/scripts/supported-versions-notes.mjs` reads the `AppTarget`s out of
`Constants.kt` (via the shared reader `scripts/supported-versions.mjs`, which
`scripts/check-upstream-version.mjs` also imports -- one JS parser, mirrored by
`SupportedVersionsPolicyTest`) and renders "This release patches **YouTube VR 1.94.08** and
**1.93.10** (Meta Quest)…". Because semantic-release concatenates `generateNotes` output, the
section lands in the GitHub release body, `CHANGELOG.md`, the release commit message, and
`patches-bundle.json`'s description -- which is what Morphe Desktop's "Patch notes" viewer shows.
The per-release *change* ("support X added, Y dropped") still comes from the commit bullet; the
section states the *state*. `release-debug.mjs` renders the section before every release, so a
broken plugin or a blinded parser fails there instead of mid-release.

**Release notes are written for the app user, not dumped from commits.** The preset labels each
entry with the app or patch (`**YouTube VR:**`, or `SponsorBlock`, `Video quality`, ... from the
scope), hides housekeeping types and internal scopes (`ci`, `build`, `deps`, `test`, ...), and
turns the first meaningful body detail into a nested bullet. Write `fix`/`feat` subjects as
readable headlines; keep internal work under `fix(ci)`/`chore` so it stays out of the notes.

**Why the release does not use `cycjimmy/semantic-release-action`.** `release.yml` invokes
`npx semantic-release` from this repository's own `node_modules`, and that is load-bearing. The action
ran `npm ci --only=prod` inside its own directory and required `semantic-release` from there, so it
resolved `conventional-changelog-writer` from its private tree -- whose lockfile pins writer **8.2.0**,
with handlebars -- while the changelog *preset* was loaded from this repository. Preset v10 depends on
`@conventional-changelog/template`, whose legacy-writer guard plants a handlebars `mainTemplate` that
writer@8 compiles and writer@9 ignores, so the release died with "Missing helper:
conventional-changelog-conventionalcommits requires conventional-changelog-writer@9 or newer". That
message is a planted guard, not a version check, and `overrides` can never reach the action's tree --
which is why pinning the writer there was inert and why the preset had to drop to v9 to match writer@8.
Running our own semantic-release keeps the preset and the writer in one tree, so the manifest and
lockfile here are what decide. Two consequences worth keeping: the `conventional-changelog-writer`
override in `package.json` is still needed, because without it npm hoists commit-analyzer's writer@8 to
the top level and the v10 preset imports *that*; and the action's `new_release_published` output is now
reproduced in shell as a tag pointing at HEAD, so do not replace that with log parsing -- semantic-release
creates the version tag after publishing, and a failed release aborts the step under `set -e`.

**Gradle version stamping lives in `.releaserc.js`.** The `@semantic-release/exec` prepare hook
rewrites `version` in `gradle.properties` and greps it back before `generatePatchesList`; its
publish hook runs `./gradlew publish -q`. The old `gradle-semantic-release-plugin` is not used:
1.10.3 peers only `semantic-release ^24 || ^25` and cannot install in the 26 tree. Do not
reintroduce a plugin that pins older semantic-release lines; Build's `npm ci` step rejects the
peer mismatch and `ReleaseToolingTest` pins the config.

**Backmerge uses `@kilianpaquier/semantic-release-backmerge`.** The Cleyrop 6.2.0 fork imports
`semantic-release/lib/get-git-auth-url.js`, an internal path that semantic-release 26 no longer
ships, even though its declared peer range claims `>=24`. The Kilian Paquier plugin (1.9.4) is
the maintained replacement; its config uses `platform: 'github'` and **anchored regex** targets
`^main$` -> `^develop$`. The patterns are regexes: an unanchored `develop` also matched
`dependabot/npm_and_yarn/develop/*` and made the release try to open PRs to every such branch.
Its `publishCmd` also runs `git checkout -- .` after `./gradlew publish -q`, because `publish`
regenerates `patches-list.json` after `@semantic-release/git` commits it and leaves the worktree
dirty for the backmerge checkout.

**Release commits.** The workflow commits its version bump (`CHANGELOG.md`, `gradle.properties`,
`patches-bundle.json`, `patches-list.json`, `README.md`) and back-merges into `develop`, so **always
`git fetch` and rebase before pushing** and never edit those generated files by hand.

**Settings the workflows need:** Settings → Actions → General → Workflow permissions → *Allow GitHub
Actions to create and approve pull requests*. Without it `open_pull_request.yml` fails with a 403.

**The build needs no credentials.** The Morphe Gradle plugin is published on the Gradle Plugin
Portal and the patcher on Maven Central (smali comes from JitPack), so `GITHUB_TOKEN` and
`permissions: packages: read` are no longer part of the build. The failures that looked like an auth
problem were a YAML error (`steps:` sharing a line with an env value), which makes the workflow
unparseable and fails the run in 0s with no log at all -- a zero-second run without a log means a
broken workflow file, not a credential.

**Actions are pinned to major version tags**, not exact patch tags: `actions/checkout@v7`,
`actions/setup-java@v6`, `actions/upload-artifact@v7`. That is deliberate -- the monthly Dependabot
`github-actions` run keeps the majors current, while patch-level fixes should reach CI without a
hand edit, and a patch tag that exists today can be deleted or superseded. Pin a full commit SHA
instead only if a workflow ever needs byte-for-byte reproducibility.

**Artifact globs.** `actions/upload-artifact` uses `@actions/glob`, which understands only a leading `!`
negation, not `!(a|b)` extglobs. Use a `path: |` list with `!...` exclusion lines.

**Attest.** `release.yml`'s `Attest` step fails on a private repository ("feature not available for
user-owned private repositories") — cosmetic, and it should pass once the repository is public.

### Morphe Manager: the mechanics that are not visible from here

None of the four below can be read off this repository, and each one has already looked like a bug
report ("there is no clone option", "my stock app is gone"):

* **Simple mode never draws a patch list for this app.** Simple mode applies only the patches selected
  by default, and for YouTube VR the official bundle contributes none, so a Simple-mode run applies
  this bundle alone -- which is enough since this bundle has its own **Install as clone** patch, and
  that patch is one of those defaults (it is app-specific, so `default = true` is legal). It is the
  *official* **Clone app** that is reachable only in **Settings → Advanced → Expert mode** (off by
  default), in the last, *collapsed* **Universal patches** block of the *Morphe Patches* (official)
  source's page. Nothing here needs it any more.
* **A universal patch can never be default-selected.** The patcher enforces it: a universal patch
  declared default-on fails with "Universal patches must be declared with default false". That is why
  no universal patch -- `Clone app` included -- appears in a default or Simple-mode run, and why the
  clone step had to be re-implemented here as an app-specific patch before Simple mode could apply it.
* **A signature conflict can silently remove the already-installed app.** With Shizuku and "auto
  uninstall" enabled, Manager uninstalls the conflicting package first rather than only warning about
  it. That is how a stock YouTube VR disappears and a patched build ends up owning the official id,
  which Horizon OS then treats as the store app: no sideloading warning, a warning on every reboot
  (the user's report, not measured here), and a collision on the next store update because the build
  is signed differently.
* **Manager recognises a renamer by one option key.** Any patch with an option keyed exactly
  `packageName` is treated as a package renamer, which is what earns the "Clone" badge and the
  post-patch "will install as `<pkg>`" warning. `Clone app` defaults that option to `"Default"`, which
  resolves to `<original>.morphe`; this project uses `app.morphe.android.youtube`.

Manager filters patches before any patch executes within a pass, so a rename there cannot filter other
patches out of that pass. The constraint that the *official* `Clone app` has to be its own pass belongs
to our two-pass CLI script, not to Manager.

**Never select both renamers in one run.** With this bundle's **Install as clone** and the official
**Clone app** both ticked, both finalise and the **official one wins**: patches execute alphabetically
and their finalize blocks run in reverse. `scripts/patch-and-install.ps1` cannot walk into it --
`-OfficialClone` disables ours for that run.

Verify CI in the right repo: `gh run list -R commit-regrets/morphe-youtube-vr-patches`.
