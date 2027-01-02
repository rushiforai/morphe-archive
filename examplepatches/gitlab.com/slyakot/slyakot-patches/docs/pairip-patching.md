# PairIP and anti-tamper playbook

Read this before spending time on an app that ships Google PairIP (or any similar
native anti-tamper/string-virtualisation layer). It exists because **TuneIn 43.0.1
took ~40 hours across 20 runs**, most of it in an avoidable loop, while the working
capture on StrawDroid took minutes once the established recipe was followed.

The short version:

1. **Triage first** with `scripts/triage-apk.py`.
2. **Capture the hidden strings from the original signed app** on StrawDroid with
   `scripts/pairip-capture.py` (launch normally, wait, attach Frida — never spawn).
3. **Port the existing strip/restorer pattern** from Weather Network or TuneIn.
4. **Stop and reassess** at the timeboxes below. Do not build custom emulators or
   PairIP VM emulators without explicit user approval.

## 0. Non-negotiable rules

- **Run `scripts/triage-apk.py <bundle>` before writing any code or tooling.**
  Use `--deep` once the version is decompiled to see holder/virtualised counts.
- **Prefer the proven device route over building infrastructure.** The existing
  StrawDroid + original signed APK + post-launch Frida attach route has captured
  Weather Network (7.18 + 8.0) and TuneIn (43.0.1). A custom ARM64 AVD, Unicorn VM
  emulator, patched system image, SELinux policy rewrite or custom ART heap dumper
  is **out of scope without the user's explicit go-ahead**.
- **Never Frida-spawn or `LD_PRELOAD` a gadget into a PairIP app.** PairIP detects
  early injection/suspend and crashes. Launch the app normally, wait for PairIP to
  finish (start with 4 s; tune with `--wait`), then attach.
- **Validate your own capture before blaming anti-tamper.** A capture that reports
  0 classes/fields or class errors is usually a bug in your script, not PairIP.
  The TuneIn "blocker" was a one-character descriptor slice (`c[2:-1]` instead of
  `c[1:-1]`). Required success signal: `DUMP classes=<N> nonnull=<M> nulls=0`
  with `N > 0` and `M > 0`.
- **Artifacts live in `dist/<app>/` immediately**, never only in `/tmp` or a
  thread scratchpad:
  - decompiled: `dist/<app>/decompiled/<version>/{apktool,jadx}/`
  - capture: `dist/<app>/<version>-capture/fields.json` + `fields.meta.json`
  - hand-off APK: `dist/<app>/<App>_<version>_patched_<bundle-version>.apk` + `.sha256`
- **Timeboxes (active work):**
  - 30 minutes on new infrastructure (emulator image, VM emulator, root/Frida
    setup) with no new artifact → stop and write a checkpoint.
  - 60–90 minutes without a new repo diff or a new verified test result → stop and
    re-plan.
  - 2 failed attempts at the same hypothesis → change approach; do not retry a
    third variant of the same thing.
  - Never run unattended for hours without a checkpoint. "35% done" repeated for
    half a day is not progress; a committed artifact or a falsified hypothesis is.

## 1. Fast triage

```bash
scripts/triage-apk.py dist/<app>/<bundle>
scripts/triage-apk.py --deep dist/<app>/<bundle>   # slower; needs decompiled tree
scripts/triage-apk.py --json dist/<app>/<bundle>
```

It reports package/version, ABIs (and whether x86_64 is present for StrawDroid),
PairIP markers (`com.pairip.application.Application`, `libpairipcore.so`, VM
asset blobs, `StartupLauncher`/`VMRunner`/`SignatureCheck`), existing supported
versions, decompiles/captures under `dist/<app>/`, stale `*_patched*.apk` files,
and next steps.

If the bundle has no x86_64 split, look for a multi-ABI XAPK/APKM (APKPure,
Trashbox, APKMirror) before considering an ABI workaround. TuneIn's main XAPK was
arm64-only; the working capture came from the multi-ABI bundle saved under
`dist/tunein/43.0.1-capture/`. Weather Network 8.0 is genuinely arm64-only; its
capture used the already-established, non-shipped Frida hook on `SysUtil.j` and
`SoLoader.init` flags (`| 0x200`). Do not invent a third ABI workaround unless the
established one fails.

## 2. The proven PairIP recipe

Reference implementations already in the repo:

- **TuneIn 43.0.1**: `patches/.../tunein/misc/PairIpStripPatch.kt`,
  `extensions/.../tunein/TuneInBootstrap.java`, `PairipRestorerV8.java`,
  `PairipStringsDataV8.java`
- **Weather Network 7.18 / 8.0**: `patches/.../weathernetwork/misc/PairIpStripPatch.kt`,
  `PairIp8Strip.kt`, `PairIp8NativePatcher.kt`, `PairIp8Virtualized.kt`,
  `PairIp8Trampolines.kt`, `PairipNativeLibraryPatcher.kt`, `NativeElfPatcher.kt`

### 2.1 Prepare inputs

1. Put the original signed bundle in `dist/<app>/` (verify package/version and
   certificate against the previous release per UPDATE.md §4.1).
2. Pick the bundle that has `x86_64` if it exists (triage says `yes`); otherwise
   use the arm64 bundle and the established RN ABI hook or a real arm64 phone.
3. Decompile to `dist/<app>/decompiled/<version>/apktool/` (and optionally `jadx/`).
   The container has ~12 GB RAM and no swap: run **one decompiler at a time**, cap
   the heap, and do not run jadx + apktool in parallel. Keep the output on
   `/projects`, not `/tmp`.

### 2.2 Capture the hidden strings on StrawDroid

Start StrawDroid and connect ADB (AGENTS.md §7), then install the **original
signed** APK/splits. Do not install or capture a patched build — PairIP will not
populate strings if the signature/integrity check fails.

```bash
ssh strawdroid-ctl start
ADB="$(cat ~/.config/strawdroid-adb)"; adb connect "$ADB"
# --install unpacks .xapk/.apkm/.apks or a split dir, prefers the x86_64 slice,
# verifies it is not CN=Morphe-signed, and auto-detects --package:
scripts/pairip-capture.py \
  --install dist/<app>/<original-bundle-with-x86_64> \
  --uninstall-first \
  --apktool-dir dist/<app>/decompiled/<version>/apktool \
  --output dist/<app>/<version>-capture/fields_<app><version>.json
```

What the script does:

1. Finds the device (StrawDroid serial from `~/.config/strawdroid-adb` or `--serial`)
   and confirms it is in `device` state.
2. Optionally installs the original signed bundle (`--install`, preferring `x86_64`),
   and checks that the installed APK is not signed by `CN=Morphe` (it stops if the
   signature cannot be read) and that its version matches `--apktool-dir`.
3. Verifies `/data/local/tmp/frida-server --version` matches the host `frida` package,
   automatically pushing the cached binary from `~/.local/share/android-tools/frida/`
   (downloaded by `scripts/setup-dev-env.sh`) if missing or mismatched, starts it on
   `--frida-port` (default `27042`), and forwards the port.
4. Force-stops the app, launches it **normally** (`monkey` launcher or `--activity`),
   waits `--wait` seconds (default 4), then attaches via the remote Frida device. If
   fields are still null, it reads again every 2 s for up to `--timeout` (default 30).
5. Reads every declared static `String` field of each holder class using the
   `frida-tools` Java bridge (`frida` + `frida-tools` are installed by
   `scripts/setup-dev-env.sh` into `~/.local/share/android-tools/pytools`).
6. Writes the same `{class: {count, nulls, fields: {name: value}}}` JSON shape used
   by the existing restorer generators, plus a `.meta.json` with SHA-256/version.
7. Fails loudly on class/field errors, zero classes/fields, or (unless
   `--allow-nulls`) any null value. `--discover --apktool-dir ...` lists the
   auto-detected holder classes without touching a device.

Strict holder auto-discovery finds the classes that have static String fields,
no methods, and no assignments (the true PairIP holder shape). It found exactly
32 classes / 1,464 fields for Weather Network 8.0, 32 / 1,462 for 7.18, and
32 / 1,475 for TuneIn 43.0.1. The TuneIn final capture used a slightly broader
candidate list that also included `com.mbridge.msdk.foundation.same.a` (20 fields),
giving 33 classes / 1,495 fields; capture extra app classes with `--include-class`
if you have evidence PairIP writes them too. Compare the dump to the existing
`PairipStringsData*` counts before generating a restorer.

#### Capture troubleshooting

| Symptom | Likely cause / action |
|---|---|
| `class ERR ...` for every class, `DUMP 0 ...` | Bad descriptor slicing (`c[2:-1]` drops `L` and the first package char) or wrong class list. Use `Lcom/pkg/Class;` and verify `--discover` counts. |
| `nulls > 0` | App has not finished PairIP startup, wrong process, or non-original/partial install. Check `pidof`, wait longer (`--wait 6`), confirm original signed splits installed. |
| App dies before attach | It was a patched/re-signed APK, a Frida spawn/LD_PRELOAD, or wrong ABI slice. Install the original signed APK and attach after launch. |
| Frida cannot attach / remote times out | Ensure `frida-server` runs on the device and `adb forward tcp:27042 tcp:27042` succeeded; check `frida-server --version` matches the Python package. |
| `Restored N PairIP strings` missing but the app works | The line is logged first and busy apps push it out of the log buffer within seconds. Start `adb logcat > file` before launching. |
| No dump after timeout | PairIP is still working or crashed; check `adb logcat` and a tombstone. If the crash is `libpairipcore.so` in `base.apk`, you are running an old/patched APK, not the original. |

### 2.3 Build the strip and restorer

Use the existing apps as templates; do not invent a new PairIP architecture:

1. **Generate the string restorer** from the capture JSON using
   `scripts/pairip-gen-restorer.py` (writes deterministic gzip + Base64 chunks with
   big-endian length prefixes into `PairipStringsData*.java`, optionally scaffolds
   `PairipRestorer*.java`, and round-trip validates the generated Java):

   ```bash
   scripts/pairip-gen-restorer.py \
     --input dist/<app>/<version>-capture/fields.json \
     --package io.github.slyakotdev.extension.<app> \
     --data-out extensions/extension/src/main/java/io/github/slyakotdev/extension/<app>/PairipStringsData.java \
     --restorer-out extensions/extension/src/main/java/io/github/slyakotdev/extension/<app>/PairipRestorer.java \
     --log-tag SlyakotPairip --app-label "<App> <version>"
   ```
2. **Hook `StartupLauncher.launch`** so it calls `restore()` instead of the native
   startup VM. Simply stubbing the launcher (Nai64-style) leaves hidden strings
   null and crashes later (`Null libraryName` in Firebase is one example).
3. **Neutralise the integrity/licence pieces needed by the app**:
   `SignatureCheck` / `LicenseClient` as appropriate, and `VMRunner.<clinit>` /
   `VMRunner.invoke`.
4. **Handle `libpairipcore.so` and native libraries.**
   - If dependent native libraries import PairIP exports (Weather Network 7.18),
     replace with a no-op stub exporting `ExecuteProgram`; for encrypted native
     `.text`/`.data`, apply the recovered keystream/patches/relocations in the
     documented order (decrypt → `.data` → relocations; no macOS helper bundled).
   - For React Native apps (Weather Network 8.0), replace `libpairipcore.so` with
     the stub and apply the recovered DT_INIT `.data` tables to the two RN libs.
   - TuneIn 43.0.1's three PairIP-encrypted Bugsnag `.so` files can become invalid
     ELF stubs because Bugsnag catches the load failure.
   - Keep the manifest `<application>` class if its `attachBaseContext` is needed
     (TuneIn uses PairIP's Application); Weather Network switches to the app class.
5. **Reconstruct virtualised methods and hidden-dex trampolines.**
   - Use the previous pre-PairIP version's readable code where it exists (TuneIn
     43.0.1 used 40.0) and runtime call traces (`trace_reinvoke*.log`,
     `fresh_oncreate_*.json`) for constructors/branches the trace hides.
   - TuneIn 43.0.1: `TuneInApplication.onCreate` is rebuilt in `TuneInBootstrap`;
     the remaining 19 `VMRunner` wrappers are replaced with reconstructed bodies.
   - Weather Network 8.0: inline the 10 hidden-dex `Method.invoke` trampolines and
     the 20 virtualised bodies from `pairip8/trampolines/*.smali` and
     `pairip8/virtualized/*.smali`.
6. **Do not blanket no-op an R8-merged method.** `Lle4.invokeSuspend` in TuneIn is
   shared by four Flow operators; no-oping it broke startup/Home loading. Patch
   only the target case (the AdSwizz initializer, `r == 4`).

### 2.4 Verify

```bash
./gradlew buildAndroid
jar tf patches/build/libs/patches-<version>.mpp | grep -E 'classes\.dex|extension\.mpe'
morphe-desktop patch -p patches/build/libs/patches-<version>.mpp -f -o=<out>.apk <original>
# static check:
apktool d -f <out>.apk -o /tmp/out-check && rg -n 'PairipRestorer|Restored' /tmp/out-check/smali*
# on StrawDroid: install, launch, then check logcat for the restorer log + boot log:
adb -s "$ADB" logcat -c && adb -s "$ADB" install -r <out>.apk
adb -s "$ADB" shell monkey -p <pkg> -c android.intent.category.LAUNCHER 1
adb -s "$ADB" logcat -d -s SlyakotPairipV8 SlyakotTuneInBoot SlyakotPairip ...
```

Success means the exact log line `Restored <N> PairIP strings` (with `N` matching
the capture) plus the app booting to its main screen without a `libpairipcore.so`
crash. Exercise the main tabs/screens and check telemetry logs where relevant.
Stop StrawDroid when verification for the task is done.

### 2.5 Hand off the exact artifact

- Copy the tested APK into `dist/<app>/` with an unambiguous name including app,
  version, and bundle version (e.g.
  `TuneIn_43.0.1_patched_1.11.0_all6_arm64.apk`), and write a `.sha256` file.
- **Delete or move stale `*_patched*.apk` files** in `dist/<app>/` when a new build
  supersedes them. TuneIn's "immediately crashing" report came from a user
  installing a Dec 17 stale `TuneIn_43.0.1_patched.apk` whose tombstone still
  showed `base.apk!libpairipcore.so`; the fixed APK was in a different file.
- Tell the user the exact path, SHA-256, whether it is universal or arm64-only,
  what was verified statically / on StrawDroid / still needs a real phone.

## 3. What happened on TuneIn (case study)

| Time (UTC) | What happened | Cost |
|---|---|---|
| Dec 30 06:36 | Thread starts waiting on Weather Network; a background watcher is armed. | ~3 h |
| Dec 30 09:32–13:58 | Offline Unicorn PairIP VM emulator to "make the VM run string init"; not using StrawDroid. User calls this out at 14:04. | 4.5 h |
| Dec 30 14:04–Dec 31 01:45 | Custom ARM64 API 29 emulators: patching `init.rc`, EGL/guest GL, DNS, seccomp, SELinux policy, Frida server, `/data/data` corruption, ART heap dumper, dump server. **0 repo changes.** | ~12 h |
| Dec 31 01:21 → 12:10 | Status is "35% complete" at both points; more zygote/seccomp/emulator tests. | ~11 h |
| Dec 31 13:00–19:48 | Frida probes/experiments and advisor threads; 0 repo changes, odds estimated 15–25%. | ~7 h |
| Dec 31 19:57 | Original signed TuneIn 43.0.1 is running on **StrawDroid x86_64**; Frida attaches after 3 s; a one-character class-descriptor bug (`c[2:-1]` vs `c[1:-1]`) is fixed; `DUMP 33 1495 0` arrives and all strings are captured. | minutes |
| Dec 31 20:24 | Fresh-eyes review says: keep the x86_64 StrawDroid path, shut down the ARM64 emulator, rebuild `onCreate`, turn string restoration back on. | — |
| Dec 31 22:06 | Implementation committed (`31ef78f`): six patches + PairIP handling verified on StrawDroid. | ~1 h 42 m |

### Lessons

1. **The existing recipe was already in the repo.** Weather Network 7.18 and 8.0
   were patched and shipped with Frida-captured hidden strings. The TuneIn thread
   treated the problem as "make PairIP's VM pass checks" instead of "run the
   original app where it already passes and dump the holder fields".
2. **The test device was available and fast all along.** StrawDroid (x86_64
   Android 16) ran original signed TuneIn with the multi-ABI bundle; attaching
   Frida *after* startup succeeded in seconds. Most of the 30+ hours was spent
   repairing a slow, self-inflicted ARM64 emulator and a simulated VM.
3. **A capture bug looked like anti-tamper.** The first dump script sliced class
   descriptors wrongly, so every class lookup failed silently; the conclusion
   "StrawDroid is detected / PairIP never populates" was wrong. Assert counts and
   print errors per class.
4. **Subagents work best on independent branches, not one device loop.** They
   produced useful static analysis, but running research agents while the lead
   spent hours in one tightly-coupled emulator loop did not shorten the critical
   path. Use them for static fingerprint mapping, porting from the old version,
   capture-tool review, and fresh-eyes checkpoints.
5. **No checkpoints meant no forcing function.** "Progress ~35%" stayed constant
   for 12 h; `git status` was clean for ~37 h. A simple 60–90 minute checkpoint
   ("what artifact/result since last time?") would have exposed the loop.
6. **Stale artifacts cause user-visible crashes.** The corrected build was
   verified, but an older `TuneIn_43.0.1_patched.apk` remained in `dist/tunein/`.
   Keep one canonical, versioned deliverable and delete/rename stale ones.

## 4. Checkpoint and loop-breaker protocol

Paste this into the thread at each checkpoint (or at the timebox trigger):

```text
## Checkpoint YYYY-MM-DD HH:MM UTC
- Goal:
- New repo diff / artifact since last checkpoint:
- Hypothesis tested:
- Evidence (command output / log / file):
- Ruled out:
- Next smallest test (with timebox):
- Stop/go: continue / pivot / ask user
```

Rules:

- If the "new artifact/evidence" line is empty, you may not continue the same
  approach for another hour; change the hypothesis or ask the user.
- Always state repo status (`git status --short`, local commit) and artifact
  paths with SHA-256 for deliverables. Percentages alone are not a status.
- Before continuing after 2 failures on one hypothesis, ask for a fresh-eyes
  review (a new `delegate_task` or the user's preferred reviewer model) with the
  exact failure, what you ruled out, and the current checkpoint.
- Keep one agent driving StrawDroid at a time; release the device before handing
  off. Show the user the device in T3 Code when they ask.
- Legacy rescue list when stuck: (1) original signed APK on StrawDroid with
  x86_64 split; (2) capture after normal launch, never spawn; (3) previous
  version's readable code + runtime trace; (4) existing Weather Network/TuneIn
  restorer as template; (5) ask user for a real phone / fresh artifact rather
  than building an emulator.

## 5. Quick reference

| Command | Purpose |
|---|---|
| `scripts/setup-dev-env.sh` | Tools, local.properties, Frida bindings, GitLab login |
| `scripts/triage-apk.py <bundle>` | Fast PairIP/ABI/repo triage + next steps |
| `scripts/triage-apk.py --deep <bundle>` | Count strict holders and `VMRunner` call files from decompiled smali |
| `scripts/pairip-capture.py --discover --apktool-dir ...` | List auto-detected holder classes offline |
| `scripts/pairip-capture.py --install ... --apktool-dir ... --output ...` | Install original bundle + capture hidden strings via StrawDroid + Frida attach |
| `scripts/pairip-gen-restorer.py --input ... --package ... --data-out ...` | Generate & round-trip verify `PairipStringsData*.java` (+ optional restorer) |
| `scripts/try-new-version.sh --build <bundle>` | See which existing patches apply to a new version |
| `scripts/test-on-strawdroid.sh <patched.apk>` | Install/launch/screenshot/logcat smoke test |
| `morphe-desktop patch ...` | Apply bundle to original APK/bundle |
