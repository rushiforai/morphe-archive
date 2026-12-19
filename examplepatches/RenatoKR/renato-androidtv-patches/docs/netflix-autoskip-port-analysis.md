# Netflix TV AutoSkip port — analysis (milestone 0)

Scaffold: this repo started as a copy of `ajstrick81/morphe-androidtv-patches`
(template chosen for the port) under a fresh local git history.
Source patch: `AutoSkipPatch.kt` from `k4z3x0r/kazexor-patches` (mobile Netflix,
`com.netflix.mediaclient` 9.95.0 build 3 74836).
Target: Netflix Android TV, `com.netflix.ninja`.

## APKs analyzed (APKMirror bundles, in `../APKS/`)

| Build | package | versionName (manifest) | versionCode | base DEX |
|---|---|---|---|---|
| Mobile control | `com.netflix.mediaclient` | `9.95.0 build 3 74836` | 74836 | 6 dex, 54 MB |
| TV | `com.netflix.ninja` | `13.2.2` | 27250 | 2 dex, 11 MB |
| TV (newest) | `com.netflix.ninja` | `13.2.5` | 29004 | 2 dex, 14 MB |

Full sweep output: `../analysis/apks-sweep.txt`.

## Findings

1. **Mobile anchors absent on TV (confirmed, both TV builds).**
   `skipCreditsButtonTestTag`, `NextEpisodeButtonTestTag`, `WatchCreditsButtonTestTag`,
   and the whole skip-intro/recap/next-episode vocabulary: **0 hits** in TV DEX string pools.
   TV `[skip]` strings are media-session/logic noise (`ACTION_SKIP_TO_NEXT`, `decoderSkipped`, ...);
   TV `PlayNext` = home-row manager, unrelated. No `androidx.compose` in TV DEX.
   Mobile control has all anchors (testTags 1x each, `postplay` x353).
   => A bytecode copy of `AutoSkipPatch.kt` cannot work on TV. The TV player UI is the
   downloaded appboot JS bundle (Gibbon/Hermes in `libgibbon.so` ~64 MB); no JS/HBC ships in the APK.

2. **Application anchor unchanged on TV:** `.NetflixApplication`
   (`Lcom/netflix/ninja/NetflixApplication;`), `extractNativeLibs=false`, `requiredSplitTypes=base__abi`.

3. **versionName is plain on TV** (`13.2.5` / `13.2.2`, no `build N` suffix), unlike the
   template's `Constants.kt` targets (`13.2.2 build 27250`). New bundle targets must use the
   plain manifest versionNames (re-verify Morphe matching at build time).

4. **Anti-tamper prerequisite differs per version (blocker on newest):**
   - 13.2.2: `CertCheck failed, crash!!!` + DexGuard strings present -> template
     `DisableCertCheckPatch` fingerprint resolves.
   - 13.2.5: all DexGuard/CertCheck/tampering strings absent from DEX (native hit is
     BoringSSL `StrictCertCheck.mode`, unrelated). Template fingerprint will **not** resolve;
     the check may be string-encrypted or relocated. Needs runtime recon (logcat of a
     re-signed build) before 13.2.5 can be targeted safely.
   - Mobile/kazexor bypass is unrelated (native shim + manifest descriptor resolution).

5. **Native/assets (TV):** base assets are only PublicSuffixDatabase, baseline profiles and
   `assets/nrd/<abi>/26.2/{info,libraries}` (libs: `libgibbon.so`, `libnetflix.so`, `libc++_shared.so`).
   Split `config.armeabi_v7a` ships `libgibbon.so` (~64 MB, main runtime), bootstrap `libnetflix.so`
   (~2 MB), rotating obfuscated lib (`libcd10.so` @27250 / `libc856.so` @29004).
   No skip-vocab plain strings in native either (ci sweep = 0).

## Verdict / route

- **Port concept: feasible. Port file: no.** Reimplement AutoSkip on TV in the gadget script
  (`killads.js` pattern): heap-scan appboot JS for segment/CTA markers, gated by a default-OFF
  flag flipped by a `resourcePatch` (household-suppression pattern), `dependsOn` the cert-check
  prerequisite + gadget bundle/load patches.
- **Next recon (runtime, needs a real TV/Fire TV device):** dump/probe the live appboot Hermes
  heap for skip-intro/recap/next-episode markers and the CTA dispatch (existing probes:
  `experimental/netflix-native-adstrip/frida/dump_appboot.js`, `CLCS_PROBE` pattern in `killads.js`).
- **Version strategy:** scaffold targets `13.2.2` (prerequisite anchor verified) now; add
  `13.2.5` only after the CertCheck anchor question is resolved on device. Template gadget is
  `armeabi-v7a` only — an arm64 device needs an arm64 gadget binary.

Status codes: DEX sweep PASS (anchors absent, both TV builds) · CertCheck anchor on 13.2.5
BLOCKED (static) · runtime JS recon NOT_RUN (needs device) · build/device test NOT_RUN.


## Device target (2026-12-13)

- **TCL C6K, Realtek SoC (RTD6748-class, G15 platform, 2026 batches).**
- Silicon arm64-v8a, but the system userspace runs **armeabi-v7a** -> the armeabi-v7a split APK
  and the template's armeabi-v7a frida-gadget are the correct pair; no ABI barrier for the
  gadget route. (Verify `ro.product.cpu.abilist` on-device before the recon run; an arm64-first
  abilist would flip the requirement to an arm64 .apkm + arm64 gadget.)
- Runtime recon probe prepared: `experimental/netflix-autoskip-probe/` (`autoskip_probe.js` +
  README runbook) — read-only heap scan modeled on the template's adprobe/dump_appboot/CLCS_PROBE
  patterns, log tag `ASKIP`, bundle-region dump to the app external dir. Recon target build is
  13.2.2 (27250) first (CertCheck anchor present); 13.2.5 remains blocked on its prerequisite.


## Static phase 0 — zero-install recon (2026-12-13)

Done without touching the TV (user constraint: proceed without installing things on the TV):

- `libgibbon.so` (TV 13.2.2) printable strings (~942k): `skip`/`seek`/`segment` hits are
  V8/GPU/DWARF/media-session noise (`MediaSourcePlayerEvent::skipped`, `NFErr_Skip`).
  `intro`/`recap`/`credits`/`nextEpisode`/`postPlay`/`interstitial`/`cuePoint`/`playgraph`:
  **0 real hits**. Embedded bootstrap JS only contains the loader
  (`nrdp.gibbon.load/loadScript`, `hookAppboot`, appboot key handling).
- Gibbon<->Java bridge (template's `gibbon2bridge-methods.txt`): rendering methods only
  (fonts/keys/eval/sync) — no player control seam in Java.
- Appboot host template `http://{}.appboot.netflix.com/appboot/`; real URL comes from the
  server `boot_request`. Live test: bare GET -> 403 (milo control -> 200). Unauthenticated
  bundle fetch: **BLOCKED**.
- Remaining zero-install route: Phase 1 — pull the stock app's on-disk bundle cache over ADB
  (developer-options toggle only, nothing installed). Scoped-storage may still block shell
  reads of `Android/data`; internal cache needs root. If both fail, Phase 2 is the patched
  recon build in `experimental/netflix-autoskip-probe/README.md`.
- Note: any *final* Morphe patch inherently ships as a patched APK the user installs — that
  is normal patch use, distinct from recon installs.


## Read-only device check (2026-12-13, authorized; zero modifications)

Standing user constraint: **absolutely no modifications on the TV without explicit
authorization** (installs, settings, writes prohibited). Only read-only ADB was used
(connect, getprop, dumpsys, pm path, ls). No files were copied out.

- Device confirms: `ro.product.cpu.abi=armeabi-v7a`, abilist `armeabi-v7a,armeabi`,
  Android 14 (SDK 34). v7a split + v7a gadget pair confirmed correct on-device.
- Installed Netflix: `versionName=13.2.5 build 29003`, versionCode 29003, splits
  `base.apk` + `split_config.armeabi_v7a.apk` under `/data/app/...`.
  NOTE: the APKMirror 13.2.2/13.2.5 files parsed `versionName` plain (`13.2.2`/`13.2.5`),
  while the device-installed build carries the `build N` suffix — resolve by reading the
  actual device APK (pull = copy-out read, pending explicit authorization) before fixing
  Compatibility targets. Morphe target strings must match the APK being patched.
- `/sdcard/Android/data/` is listable by adb shell, but there is **no
  `com.netflix.ninja` external dir** — Netflix keeps its cache in internal storage only.
  Phase 1 (stock cache pull) is therefore **BLOCKED** without root; Phase 2 (patched recon
  build) would be a TV modification and needs separate explicit authorization.
- Open read-only question a pull would answer: does device build 29003 still carry the
  CertCheck crash string (present @27250, absent @29004)?


## Device build 13.2.5-29003 pulled (authorized copy-out read, 2026-12-13)

User authorized an adb pull (copy to PC only; TV unmodified). Pulled to
`../APKS/device-13.2.5-29003/` (`base.apk` sha256 `3318b4bd8bf7ee88...`,
`split_config.armeabi_v7a.apk` sha256 `6f1fdd1fc952f5b5...`):

- `versionName` in the device APK manifest is **`13.2.5 build 29003`** (utf-16 string
  present verbatim) — matches dumpsys and the template's `build N` target style. The
  APKMirror 13.2.2/13.2.5 bundles parsed plain (`13.2.2`/`13.2.5`): Morphe targets must
  match the APK actually being patched, so verify per-source with `morphe validate`
  at build time (open item, NOT_RUN).
- CertCheck/DexGuard/tamper strings: **all absent** from the 29003 DEX (same as 29004;
  present in 27250). The prerequisite anchor vanished between 27250 and 29003, i.e. on
  the exact version installed on the user's TV. Template `DisableCertCheckPatch`
  fingerprint will not resolve on 13.2.5-by-29003/29004 (static verdict; PC-side Morphe
  patch attempt is the empirical confirmation, still to run).
- Device split libs: `libgibbon.so` 63.9 MB, `libnetflix.so` 2.0 MB, `libc++_shared.so`,
  `libb254.so` (rotating obfuscated name again), `libbugsnag-root-detection.so`, plus
  Play-delivery stamp (`stamp-cert-sha256`, BNDLTOOL signatures).
- TestTags/skip vocab: still absent (unchanged verdict).

Consequence: targeting the user's installed 13.2.5 needs a new CertCheck anchor for
13.2.5 (PC-side work: Morphe build/patch attempt against the pulled APKs + DEX-diff
anchor hunt around PackageManager/MessageDigest signing checks). Targeting 13.2.2
(anchor present) would require installing that older build on the TV — a modification,
still prohibited without explicit authorization.


## Emulator workspace (B2 path) — installed 2026-12-13, boot pending reboot

Free emulator route chosen by user (no installs on the TV). Installed on this PC
(user-authorized): Android SDK at `%LOCALAPPDATA%\Android\Sdk` — cmdline-tools
13114758, emulator, platform-tools r37, platforms android-36, build-tools 36.0.0,
`system-images;android-36;android-tv;x86_64`. User env updated: `ANDROID_HOME` /
`ANDROID_SDK_ROOT` set, PATH extended with platform-tools/emulator/cmdline-tools bin.
AVD `netflix_tv` created (device `tv_1080p`, 4 cores, 4096 MB RAM).

Boot attempts pre-reboot:
- Emulator log confirms **WHPX operational** ("Windows Hypervisor Platform accelerator
  is operational") — Gate G1 acceleration PASS.
- Attempt 1 exited silently after netsim startup (exit 2816, no fatal line).
- Attempt 2 reached `unauthorized`, then stayed `offline` in adb even after an SDK-adb
  server restart — guest boot not completing. Emulator stopped cleanly before reboot.
- User decision: reboot the machine to clear hypervisor/WHPX state, then resume.

Resume after reboot:
1. Launch: `%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe -avd netflix_tv -gpu swiftshader_indirect -no-audio`
2. Poll (SDK adb): `adb -s emulator-5554 shell getprop sys.boot_completed` until `1` (~2-3 min);
   if stuck `offline` again, check the emulator window state + process log before rebooting again.
3. Read `ro.product.cpu.abilist` + `ro.dalvik.vm.native.bridge` (ARM translation gate G2).
4. `adb install-multiple` the pulled device APKs (`../APKS/device-13.2.5-29003/base.apk` +
   `split_config.armeabi_v7a.apk`), launch via Leanback, screencap (Gate G3).
5. Recon probe build in the emulator (Gate G4) only after G2/G3 evidence.

Statuses: SDK/AVD install PASS · WHPX PASS · guest boot BLOCKED (offline, pre-reboot) ·
Netflix install/launch NOT_RUN · probe capture NOT_RUN.


## Emulator gates update (2026-12-14, post-reboot)

Root cause of earlier boot failures: **SwiftShader** (`-gpu swiftshader_indirect`) crashes
QEMU on this host (crashpad dumps; guest freezes ~9s kernel time). With **`-gpu host`**
everything boots in ~1 min. WHPX itself is operational.

AVDs on this PC:
- `netflix_tv` — API36 android-tv x86_64 (crashes under swiftshader; not retested with host GPU)
- `netflix_a34` — API34 google_apis x86_64: boots with `-gpu host`; abilist
  `x86_64,arm64-v8a` + `libndk_translation` (arm64 translation only) -> armeabi-v7a split
  rejected (INSTALL_FAILED_NO_MATCHING_ABIS)
- `netflix_tv32` — API34 android-tv x86: boots with `-gpu host`; abilist
  `x86,armeabi-v7a,armeabi` + `libndk_translation`

Gate results:
- G1 boot/acceleration: PASS (`-gpu host`; swiftshader FAIL)
- G2 install Netflix 29003 (device-pulled APKs) on tv32: PASS
  (`primaryCpuAbi=armeabi-v7a`, versionName `13.2.5 build 29003`)
- G3 launch stock app: **FAIL (deterministic)** — MainActivity displays (+~0.6s),
  `libgibbon.so` dlopens, Widevine factory initializes, then the native **RaspChecks**
  thread SIGSEGVs inside `libndk_translation` (`DecodeInsn`/`HandleNoExec`,
  SEGV_ACCERR, same fault addr across runs, ~0.7-1.3s after display). Tombstone written;
  process dies back to launcher. 32-bit ARM translation cannot run Netflix's RASP probes.

Next emulator option: arm64 route — existing `netflix_a34` AVD (arm64 translation) +
an arm64-v8a Netflix TV bundle (needs one APKM download; the pulled bundle is armeabi-v7a).
Caveat: appboot bundle for an arm64 emulator device profile may differ from the TCL's;
markers are expected to carry over but recon results carry that caveat.
Otherwise: PC-only progress (CertCheck anchor + Morphe build) and runtime recon deferred
to an authorized TV install.


## Emulator arm64/32-bit routes exhausted + RASP/CertCheck anatomy (2026-12-14)

- **No arm64 Netflix TV bundle exists** on APKMirror (arm64-v8a variant filter: "No apps
  found") — the TV app is armeabi-v7a-only as distributed.
- **API30 google_apis x86_64 AVD** (`netflix_a30`, abilist includes armeabi-v7a via
  libndk_translation): boots with `-gpu host`, Netflix 29003 installs, launch dies with the
  **same deterministic RaspChecks SIGSEGV** in translation. Stock-app emulator recon is
  therefore BLOCKED on x86 hosts in both translation generations (API34 tv-x86 libndk and
  API30 google_apis libndk). SwiftShader remains the QEMU-crash culprit; `-gpu host` is the
  known-good GPU mode for all AVDs here.
- **RASP entry mapped (jadx of device base.apk, `analysis/jadx-29003/`)**: class
  `Lo/onActivityPrePaused;` — `cancel()` (static, @JvmStatic) CAS-guards and starts a daemon
  thread named `RaspChecks`; its runnable sleeps then runs 3 checks (root / emulator /
  virtual-environment), reporting threats as `raspThreats` JSON via logblob
  (`Lo/setThumbSize;`). A Morphe recon patch can fingerprint by the unique `RaspChecks`
  string and neutralize the starter/check methods (return-void), letting the app survive
  translation in the emulator long enough to dump the appboot bundle. Recon-build only;
  shipping decision separate.
- **CertCheck anatomy (jadx of 27250, `analysis/jadx-27250/`)**: entry static method spawns
  a thread running `verify(ctx, "36:38:63:59:...:4E:6B")` (SHA-256
  `36386359...682164e6b`); on mismatch it logs `CertCheck failed, crash!!!` and
  killProcess-es after a random delay. Template fingerprint matches that runnable by string.
- **29003 equivalent**: strings/hex gone (DexGuard encryption; jadx shows decrypt-helper
  style), native modules carry no plain needles. Structural candidate found:
  `Lo/LinearLayoutManager;` performs getPackageInfo(GET_SIGNING_CERTIFICATES=0x8000000) +
  signingInfo.getSigningCertificateHistory() comparison — the likely verifier. A 13.2.5
  fingerprint will need custom matching (method references/opcodes), not strings.
- **Build blocker**: Morphe bundle build requires a GitHub PAT with `read:packages`
  (template docs: `~/.gradle/gradle.properties` `gpr.user`/`gpr.key` or env). The local
  `gh` OAuth token lacks that scope (plugin resolution failed 401-style). User must create
  the PAT and write gradle.properties himself; token never goes in chat.

Next (in order): (1) user sets PAT in ~/.gradle/gradle.properties; (2) verify scaffold
build; (3) write RASP-disable recon patch + fingerprint the 13.2.5 CertCheck verifier,
empirically resolve on PC against pulled APKs; (4) install recon build in emulator,
dump appboot bundle, seam-lock skip markers; (5) implement AUTOSKIP flag kill.


## Build verified (2026-12-14)

- User configured a `read:packages` PAT in `~/.gradle/gradle.properties`
  (`gpr.user`/`gpr.key`; values never recorded in repo/chat).
- `./gradlew :patches:build` PASS -> `patches/build/libs/patches-1.68.0.mpp` (17 MB).
  First attempt failed on a Windows file lock from the interrupted prior build;
  `./gradlew --stop` + cleaning `patches/build` fixed it.
- Next: download Morphe CLI, PC-patch the pulled 29003 and APKMirror 27250 APKs to
  empirically test fingerprint resolution (CertCheck on 13.2.5), then write the
  RASP-disable recon patch. Bundle identity is still the template's
  (name/author/version 1.68.0) — rebrand pending before any distribution.

## Emulator recon: startup neutralized to gibbonStartup (2026-12-14, commits ef2b224, bfa2cc5)

Re-signed device build 29003 now boots in `netflix_a30` through providers →
`NetflixApplication.onCreate` → `MainActivity.onCreate/onStart/onResume` →
`serviceAttach` → `NetflixService` bind/init → `gibbonStartup` log, and stays
alive (pid stable 80s+, splash + `-13` error dialog). Remaining blocker is
server-side only: `CONFIG_DEVICE_NOT_PERMITTED (-13)` for the emulator device
identity (`device *not* good to proceed`); `ro.*` props are immutable on the
emulator so it cannot be spoofed there. On the certified TCL TV this gate is
not expected to fire.

DexGuard CG layers neutralized in `DisableCertCheckPatch` (13.2.5 fallback),
each verified one crash at a time in the emulator:

- Epilogue-crossing integrity guards: `if-*` branches from the body over the
  final `return-void` into the tamper region (prep blocks + throw + handlers +
  payloads after it). Neutralized by unconditional goto to the fallthrough;
  throw left unreachable. (Application guard idx1116, MainActivity.onCreate
  idx1798, onStart idx54/78.)
- Divide-by-zero traps behind opaque equality guards (guard -> goto skip),
  plus computed-divisor `div/rem` replaced by `const/16 0` (legit divisions
  with CG-corrupted divisors, e.g. MainActivity.onCreate line1251).
- Goto-skipped OOM trap blocks (`new-array` + `Toast.makeText` inside a block
  an unconditional goto skips on the genuine path; guard targets block entry):
  NetflixService.onCreate guard892, NetflixService$30 guard1079. Scoped to
  NetflixService classes only — the same shape matched legitimate flattened
  blocks in Application/MainActivity (NPE regression when generalized).
- NetflixService$28 (HDMI_AUDIO_PLUG receiver) entry neutralized outright:
  its trap block survives div/guard neutralization (Toast with null Context).
- InitializationProvider must NOT be neutralized: its Startup initializers
  (incl. ProcessLifecycleInitializer) are required for the process-lifecycle
  observer that attaches NetflixService. FirebaseInitProvider stays
  neutralized, so `GCMPushNotificationAgent.doGcmRegistration` (sole
  FirebaseInstanceId consumer) is entry-neutralized instead.
- New opt-in recon patch `Enable Netflix verbose log (recon)` (default OFF):
  forces `com.netflix.mediaclient.Log` gate booleans on in `<clinit>`
  (custom fingerprint — declarative matching does not resolve `<clinit>`),
  making the whole startup flow visible in logcat. Essential for recon;
  keep out of TV ship builds unless wanted.

Appboot recon findings (static): bundle URL pattern
`http://{}.appboot.netflix.com/appboot/` inside `libgibbon.so` (63.9 MB,
extracted to scratch), but the JS is crypto-wrapped (WebCrypto DH
`nflxDhDerive`, device-provisioned `appbootKey`) — no plaintext skip markers
in the native lib (113 `appboot` hits, zero skip-intro/next-episode strings).
Dump must happen in-process after Gibbon decrypts (heap scan / JSVM tap).
Frida gadget scripts do not execute under emulator ARM translation
(no script output via logcat/file channels), so the dump needs the real TV.

Next step needs explicit user authorization (TV installs were prohibited):
install a recon build (CertCheck + gadget loader with the dump script;
RASP/verbose OFF on hardware) on the TCL C6K via ADB, dump appboot,
seam-lock skip markers, then implement the `AUTOSKIP` flag kill in
`killads.js` + resourcePatch following the `HH_ENABLED` pattern. The
clarify prompt for this authorization timed out unanswered (2026-12-14);
no TV modification has been made. Emulator AVDs/SDK and scratch recon
artifacts (dex dumps, logs recon24–37) live under the Hermes scratch dir.

## Update 2026-12-16 — bundle gate solved; ASKIP seam patched on TV

- **Bundle gate (the long block) solved by copying the template:**
  the renamed clone (`com.netflix.ninjz`, same length 17) now adds
  `<queries><package android:name="com.netflix.ninja"/></queries>`
  (from ajstrick81's `CloneAppPatch`). The native signature check reads
  the genuine stock signature cross-package, `CERTIFICATE_TAMPER`
  disappears, and the server delivers the Gibbon appboot bundle —
  `skipIntro`/`postplay`/`appboot` markers measured in heap on the TV.
  Earlier conclusion "bundle gate is package-based" is superseded:
  the gate is the cross-package signature visibility.
- **GMS credentials fragment traps** (`zza` lifecycle): entry-stubbed
  with `invoke-super/range` to `android.app.Fragment` + `return-void`
  (35c nibble registers silently drop high regs; bare `return-void`
  trips `SuperNotCalledException`; guard gotos broke verification).
- **AutoSkip seam implemented** (`Enable Netflix AutoSkip` patch +
  `ASKIP_ENABLED` block in `killads.js`, copied HH pattern): async
  heap scan anchored on `playmode_skip_intro`; regex rewrites the
  skip-button focus effect call (`X((0,d.a.YR)({path:W}))`) to the
  button's own submit handler (`Re()`), length-padding with spaces.
  On-device log: `PATCH ASKIP ... @0x3da38c31` at +35.7 s (pass 2).
- **Pending:** visual confirmation needs a logged-in playback session
  on the clone (user input). If the button appears but nothing skips,
  the module compiled before the patch — restart playback/app.
- Commits: `ae6923c` (bundle reached), `8449664` (ASKIP seam).


## Update 2026-12-16 (2) — still-watching seam + AutoSkip cache-neuter fix

- **Still-watching seam located in the local heap dumps (seam4_* pulled from
  `com.netflix.ninjz`):** the playmode redux slice (appboot module 229775) gates
  the interrupter route (`/svod/playback/interrupter`) with
  `autoPlayCount >= interruptionThreshold` (default 3 autoplayed episodes) **and**
  `timeSinceInteraction > timeBasedThreshold` (default `54e5` ms = 90 min). The
  selector is exported as `Cj` (`Te = Ae && Pe`). The JS is present in the normal
  appboot source in memory, so no playback-only lazy chunk is required for the
  gate itself.
- **New opt-in patch `Skip Netflix Still Watching Prompt`**
  (`EnableSkipStillWatchingPatch.kt`, flips `SW_ENABLED` in the bundled script):
  killads.js `(SW)` block scans the rw ranges for `timeSinceInteraction>` and
  regex-rewrites the time predicate's RHS `<param>.timeBasedThreshold` to `9e15`
  (space-padded to the same length, verify-before-write), so the selector can
  never become true and the prompt never opens.
- **AutoSkip hardening:** `GIBBON_VADDR_OFFS` now carries the 13.2.5 anchor vaddr
  `0x3c6bf8b` next to the 13.2.2 one (`0x3c70f31`); the 64 MB fallback scan runs
  only once. NOTE: the V8 script-cache neuter (`patchGibbonBootstrap`, clear
  `V8ScriptCache` + `e.cache(1)`/`e.cache(100)`) stays **HH-only** — arming it for
  ASKIP/SW made 13.2.5 enter the error screen `tvq-rnd-100` ("A Netflix encontrou
  um erro. Tentaremos novamente em 20 segundos") on playback, because clearing the
  script cache breaks the appboot async route-chunk loads (RenderingException).
  With the cache off/empty on this TV the heap-source rewrite works without it.
- **Note:** recon builds 52/53 were installed without the AutoSkip patch
  (`patch-29005aa/ab.log` only applied CertCheck/RASP/verbose/loader); the last
  TV build that actually carried AutoSkip was 51. The shipped test build now
  includes CertCheck + RASP + loader + AutoSkip + StillWatching.

## Update 2026-12-16 (3) — AutoSkip root cause fixed (tvq-rnd-100) + verified skip

- **Root cause of `tvq-rnd-100` at the skip button:** the rewritten effect called
  the button's submit handler `Re` by name. The effect is lazily compiled by V8
  from the heap source, and `Re` is a component-local var that no stock inner
  function captured — V8 did not context-allocate it, so the lazy effect failed
  with `ReferenceError: Re is not defined` when the button reached ENTERED. The
  `ApplicationErrorBoundary` caught that error and showed `tvq-rnd-100` ("A
  Netflix encontrou um erro..."). Stack captured from the nrdp crash report /
  retained log buffer via a temporary diagnostic (now removed).
- **Failed alternative:** rewriting the effect as an arrow function
  (`() => {...}`) made V8 abort (SIGABRT) with
  `Check failed: start_position == start_position_from_data` when compiling it —
  the chunk's preparse data expects the stock `function(){}` literal at that
  source position. Keep the `function(){}` shape.
- **Fix (ASKIP v3, committed here):** run `Re`'s body inline at the ENTERED
  transition using only variables the stock `Re` closure already captured:
  `he.current = ue.skipToTime; we()`. `he`/`ue`/`we` are context-allocated
  because `Re`'s inner function references them, so the lazy effect can resolve
  them. No `setTimeout` / fixed delay: skip fires as soon as the button's
  transition state reaches ENTERED. Length-preserving (spaces pad to the 133-byte
  stock effect), verify-before-write, identifiers captured by regex from the
  matched module so minified aliases can rotate.
- **Verified on TV (13.2.5 build 29005, clone `com.netflix.ninjz`):** log
  `PATCH ASKIP v3: inline skip he.current+we() at ENTERED (no Re ref) verify=OK`;
  user-visible playback confirmed intro/recap skips automatically with no error
  dialog.
- Diagnostic scaffolding (`ERRHOLD` / `ERRSTK` / `DBGSCAN`) is NOT part of the
  shipped `killads.js`; it was scratch-only and is intentionally excluded from
  this milestone.
