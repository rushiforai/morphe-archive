# v14 device-test checklist — Opera Beta 104.0.5262.91143 custom universal APK

**Track:** B (custom universal APK, `sandbox-backup/v14/`).
**Build:** `OperaBeta-104.0.5262.91143-custom-v14-universal.apk`,
sha256 `0bab9fa5e8925b0634ff4e15a523eb8054f4687e9b54915a049e5fe6199329a1`.
**Signer cert SHA-256:** `62:C9:FA:6F:DA:E6:82:66:29:93:A5:AB:41:7C:71:17:79:D1:A0:BC:8F:F6:43:E4:4D:E5:20:11:87:A9:6A:DF`
(same as v9–v13 → in-place upgrade path exists; see §2.1 and §5).
**Patch bundle:** 44 patches (40 enabled, 4 disabled) — ledger at
[`sandbox-backup/v14/patches/PATCHES.md`](../sandbox-backup/v14/patches/PATCHES.md).

**Verification status: PENDING.** No Android device or emulator was available
in the environment that produced this checklist (reconfirmed 2026-12-01: no
`adb`, emulator, Android SDK, or `/dev/kvm` present in the execution
environment). Every row below carries an explicit *static* / *runtime*
distinction. Static verification was performed on the signed artifact's own
bytes (opcode-level patch re-verification, miniverify register-type gate,
class-set equality, asset-byte-identity, bo3 exact-delta gate — see
`PATCH-NOTES-v14.md` and the reproducibility table in §6). Runtime verification
requires the device steps in §3 and has NOT been run. No feature is marked
Passed without runtime evidence.

**What miniverify does and does not prove:** miniverify is a static, host-side
register-type analysis of *disassembled* bytecode. A PASS means no
register-type conflicts were found in the analyzed classes — the `bo3`
VerifyError class that killed v11/v12/v13 is ruled out for the analyzed code.
It does **not** prove that the app starts on Android: runtime startup,
navigation and relaunch can only be established by the device steps in §3.

---

## 1. Feature → patch map

Each v14 feature named in the task brief is mapped to its concrete patch
implementation (patch ID, target smali, effect). "Static" = verified on the
signed APK's own dexes; "Runtime" = needs a device.

| Feature | Patch ID(s) | Target | Effect | Static | Runtime |
|---|---|---|---|---|---|
| **Opera startup (no crash)** | PT.1, PT.3 (v14 rewrite) | `bo3.smali` | invoke-only deletion of the Rewards + default-browser row-adds; consts kept as dead stores → verifier-clean | PASS (miniverify + bo3 exact-delta gate) | **PENDING** — acceptance: stays up ≥ 30 s, navigates normally, relaunches cleanly (§4). Surviving the historical ~5–10 s crash window of v11/v12/v13 is necessary but NOT sufficient |
| Opera startup (skip onboarding) | P1 | `OperaApplication.smali` | `a()Z → return true` (skips T&C, default-browser prompt, CMP consent, interests, "Start browsing") | PASS (opcode-verified) | **PENDING** — first screen is the start page |
| Opera startup (splash) | P6, P7 | `SplashView.smali`, `ssi.smali` | white splash background, spinner never shown | PASS | **PENDING** — no 2 s loading circle |
| **Rewards** | PT.1 | `bo3.smali` | Rewards menu row never added (verifier-safe) | PASS | **PENDING** — main menu has no Rewards row |
| Rewards | P4 | `d37.smali` | rewards menu item gate → unconditional `goto` | PASS | **PENDING** |
| Rewards | P2.6 | `SettingsManager.smali` | `rewards_notifications` default OFF | PASS | **PENDING** |
| **Premium icons & wallpapers** | PA.1 | `k15.smali` | `k15.a()Z → true` (entitlement gate forced open) | PASS | **PENDING** — unlock flows succeed without points |
| **eSIM** | P5 | `d37.smali` | eSIM menu item gate → unconditional `goto` | PASS | **PENDING** — no eSIM item in main menu |
| eSIM | P2.7 | `SettingsManager.smali` | `esim_notifications` default OFF | PASS | **PENDING** |
| eSIM | PV.5 | `EsimTimeZoneChangeReceiver.smali` | `onReceive → return-void` | PASS | **PENDING** |
| **Default-browser notices** | PT.3 | `bo3.smali` | "Set Opera as default" settings row removed (verifier-safe) | PASS | **PENDING** — no default-browser row at top of Settings |
| Default-browser notices | P1 | `OperaApplication.smali` | first-run default-browser prompt skipped (part of onboarding skip) | PASS | **PENDING** |
| **Trending searches** | PD.3 | `SettingsManager.smali` | `enable_trending_searches` default OFF (stock 1) | PASS | **PENDING** — Search → General suggestions: trending off |
| **Premium VPN locations** | PV.1 | `ldn.smali` | `cnk.a(Map) → EMPTY_LIST` (entitlement-filtered list emptied; only Optimal/America/Asia/Europe remain) | PASS | **PENDING** — VPN server list shows only free locations |
| Premium VPN surfaces | P3, PV.2, PV.3, PV.6, PV.7 | `pfn`, `zfn`, `cgn.smali` | VPN upsell banner / VpnProBanner / restore-account button / reactivate + upsell banners GONE; `cgn.J0 → return-void` | PASS | **PENDING** |
| Ad-block defaults | PD.1, PD.4, PD.7, PD.9 | `SettingsManager.smali` | ad_blocking ON, tracker blocker ON, mode CUSTOM, 39 custom lists selected (no opera_fixes/allow-rules) | PASS | **PENDING** — Settings → Ad blocking shows custom lists |
| Secure DNS | PD.5, PD.6 | `SettingsManager.smali` | dns_over_https ON, mode 1 (Cloudflare) | PASS | **PENDING** |
| Cookies | PD.8 | `SettingsManager.smali` | accept_cookies = 2 (enabled, excluding third-party) | PASS | **PENDING** |
| Notification defaults | P2.1–P2.5, P2.8, P2.9, PT.2 | `SettingsManager.smali`, `rqd.smali` | 9 promo/rewards/esim/product-suggestion notifications default OFF; 7 notification-settings promo rows hidden | PASS | **PENDING** |
| Data collection | PD.2, PD.10 | `SettingsManager.smali`, `sb6.smali` | usage reports OFF; data-collection toggles grayed out | PASS | **PENDING** |
| Speed dial | PN.1 | `y2g.smali` | partner speed-dial component never applied (`d([B)V → return-void`) | PASS | **PENDING** — speed dial starts empty |
| Wallpapers/icons (gate) | PA.1 | `k15.smali` | entitlement gate → true (see above) | PASS | **PENDING** |
| **Disabled (updater integrity)** | AB.1–AB.4 | `f9`, `cv2`, `lj3.smali` | maintainer-direct blocklist updates DISABLED by the v13 revert — an updater-**integrity** defect (breaks the `k9d` content-hash pairing invariant), **not** the cause of the v12 startup crash (that was the `bo3` VerifyError; see `moe/2026-11-16-v14-logcat/ROOT-CAUSE-ADJUDICATION.md`); f9/cv2/lj3 stock | PASS (byte-proven stock) | N/A — not in the build |

**Patch interactions to test explicitly on device:**

- PT.1 + PT.3 together (both edit `bo3.smali`) — the v14 fix makes them
  verifier-safe individually AND in combination (miniverify PASS on the
  combined output). Runtime: confirm both rows are absent in the same build.
- P1 (skip onboarding) + the notification/default-browser defaults — P1
  short-circuits the onboarding state machine; confirm the defaults still
  apply on a fresh install (they are written in the SettingsManager ctor,
  which runs regardless of the onboarding path).
- PA.1 (entitlement gate) + PV.1 (VPN locations) — both rely on
  entitlement/purchase state; confirm the unlock does not interfere with the
  free VPN location list.
- PV.4 (`p12.n() → null`) — kills a feature provider used by
  rewards/minipay plumbing; confirm no NPE surfaces in a menu the provider
  would have populated.

---

## 2. Test environment to record

| Field | Value |
|---|---|
| Opera version | 104.0.5262.91143 (Beta) |
| Android version | (record `adb shell getprop ro.build.version.release` + `sdk`) |
| Device / emulator | (record model + ABI; note ARM vs x86) |
| Patch bundle version | v14 (40 enabled / 4 disabled) |
| Selected patches | all 40 enabled (AB.1–AB.4 disabled by the registry) |
| Install profile | one of **U / C / F** from §2.1 (record which was used; test more than one if the device situation allows) |

### 2.1 Installation profiles (three distinct cases — do not conflate them)

| Profile | Commands | What it actually tests | Destructive? |
|---|---|---|---|
| **U — In-place upgrade, data preserved** | `adb install -r <v14.apk>` over an existing v9–v13 install | Upgrade-path compatibility: v14 code running against data written by an older build — including the N3 risk (data left behind by a previously crashed v11/v12 install, which may hold unknown state) | No — application data is preserved |
| **C — Clean data via `pm clear`** | `adb install -r <v14.apk>` **then** `adb shell pm clear com.opera.browser.beta` | First-run behavior of an *already-installed* APK with factory-fresh app data | **Yes — wipes ALL application data** (settings, per-app files, databases, caches; runtime-permission grants reset). The APK itself stays installed. **`pm clear` is NOT a fresh installation** — it neither removes the APK nor reproduces a true out-of-box install |
| **F — True fresh installation** | `adb uninstall com.opera.browser.beta` **then** `adb install <v14.apk>` | The genuine out-of-box path: nothing pre-existing (no prior data, no prior install record) | **Yes — the uninstall permanently removes the app AND all its data**, after which the new install starts from nothing |

**Safety requirements (read before running C or F):** both profiles destroy
application data unconditionally, and F additionally removes the installed
app. Run them **only on a dedicated test device or emulator**, or after
copying off anything that must survive — Android has no reliable full
app-data backup for production, non-debuggable apps (`adb backup` is
deprecated and unreliable for this). Do not run destructive profiles on a
device holding real user data.

---

## 3. Device test procedure

```bash
# Platform assumptions: adb (Android platform-tools) on PATH; a device or
# emulator attached with USB debugging enabled; a POSIX shell for the
# background-job syntax below. Tested shell syntax assumes bash.

# RUN-TAG + EVIDENCE RULES (apply to every run):
#   * One RUN = one (install profile, launch sequence) execution. Give every
#     run a unique tag — RUN="<profile><n>" (U1, U2, C1, F1, ...) — and name
#     every file this procedure writes "v14-$RUN-<what>.log" so runs can
#     never overwrite each other's evidence.
#   * NEVER clear a log buffer (`adb logcat -c`) until the PREVIOUS run's
#     logs have been saved (copied off-device or renamed into the tagged
#     files below) and verified non-empty. `logcat -c` destroys the
#     in-memory buffer evidence of the previous run — preserve FIRST,
#     clear SECOND.
#   * Preserve the FULL logs; derive any filtered view from the preserved
#     files, never as the primary capture.
RUN="U1"   # <-- set per run; the letter comes from the §2.1 profile

# 0. Pre-flight (recorded as the run's pre-flight log)
adb devices > v14-$RUN-preflight.log
adb shell getprop ro.build.version.release >> v14-$RUN-preflight.log   # expect >= 10
adb shell getprop ro.build.version.sdk >> v14-$RUN-preflight.log       # expect >= 29
adb shell dumpsys package com.opera.browser.beta | grep -E "versionName|lastUpdateTime" >> v14-$RUN-preflight.log

# 1. Install per the chosen profile from §2.1. Example for Profile U:
adb install -r OperaBeta-104.0.5262.91143-custom-v14-universal.apk
#    Profile C additionally: adb shell pm clear com.opera.browser.beta
#    Profile F:             adb uninstall com.opera.browser.beta
#                           adb install OperaBeta-104.0.5262.91143-custom-v14-universal.apk
#    DATA-LOSS WARNING (prominent — see §2.1): profiles C and F destroy ALL
#    application data and F additionally removes the app. Run them only on
#    a dedicated test device or after copying off anything that must
#    survive; never on a device holding real user data.
adb shell dumpsys package com.opera.browser.beta | grep -E "versionName|lastUpdateTime" >> v14-$RUN-preflight.log   # verify the install actually landed

# 2. Launch + CONTINUOUS capture. Start capture BEFORE launching so nothing
#    is lost between reproduction and capture; preserve the FULL log and
#    filter later. Use one continuous capture per RUN. Keep this online
#    capture running through startup, navigation, relaunch and feature
#    checks (2a–2d). Save it at 2e before starting another scenario.
#    Give 4a and 4b separate RUN tags and captures. Start each capture
#    before that scenario's launch and save it using 2e before clearing
#    logcat. A 30-second startup sample can miss later navigation crashes.
adb logcat -c                      # ONLY after the previous run's logs are saved
adb logcat -v threadtime > v14-$RUN-continuous.log &
CAPTURE_PID=$!
adb shell monkey -p com.opera.browser.beta -c android.intent.category.LAUNCHER 1
sleep 30

# 2a. Objective startup-survival checks — a sleep alone proves nothing.
adb shell pidof com.opera.browser.beta > v14-$RUN-alive-30s.txt
adb shell dumpsys activity activities | grep -E "ResumedActivity" > v14-$RUN-focus-30s.txt
adb shell dumpsys window | grep -E "mCurrentFocus" >> v14-$RUN-focus-30s.txt
#    PASS for this phase requires ALL of: a live pid; the resumed/focused
#    window belongs to com.opera.browser.beta; no FATAL/VerifyError in the
#    capture so far (checked in 2e). If the process is already dead here,
#    keep the capture running, snapshot all buffers (2e) and stop — that is
#    a FAIL with preserved evidence, not a manual judgement call.

# 2b. Navigation while the capture continues (per §4: main menu, Settings,
#     start page, at least one web page; ~1–2 min of manual interaction).
#     Capture keeps running the whole time.

# 2c. Relaunch while the capture continues: force-stop, relaunch, wait,
#     then repeat the objective checks into relaunch-tagged files.
adb shell am force-stop com.opera.browser.beta
adb shell monkey -p com.opera.browser.beta -c android.intent.category.LAUNCHER 1
sleep 30
adb shell pidof com.opera.browser.beta > v14-$RUN-alive-relaunch.txt
adb shell dumpsys activity activities | grep -E "ResumedActivity" > v14-$RUN-focus-relaunch.txt

# 2d. Feature checks (the §4 rows) — capture still running.

# 2e. Stop the capture and snapshot EVERY buffer immediately (crash buffer
#     included), then derive the filtered view from the preserved files:
kill $CAPTURE_PID
adb logcat -d -b all > v14-$RUN-allbuffers.log
adb logcat -d -b crash > v14-$RUN-crashbuffer.log
grep -iE "FATAL|AndroidRuntime|VerifyError|bo3|Lazy" v14-$RUN-continuous.log > v14-$RUN-main.log
# NOTE: the VogelkopDiag self-reporting log (vogelkop-diag.log) and the
# VogelkopDiag logcat tag exist only on Track-A (Morphe bundle) builds that
# include the Startup diagnostics patch. The v14 custom APK is Track B and
# does NOT carry that extension, so there is no VogelkopDiag tag to filter
# for here — capture the full logcat instead.

# 3. Play Protect (Play Store UI): avatar -> Play Protect -> Scan now.
#    Expect "No harmful apps found"; re-check after 24-48h.

# 4. OFFLINE tests — two DIFFERENT scenarios, do not conflate them:
# 4a. Offline RELAUNCH (app already initialized once online): force-stop,
#     airplane mode ON, relaunch, expect start page + no crash, airplane
#     mode OFF. Run it under its own capture and run tag (or a suffix, e.g.
#     v14-$RUN-offrelaunch-*.log) with the same 2a/2e objective checks.
# 4b. Offline FIRST launch — genuinely different from 4a: it exercises the
#     true first-run path with no network at all. It REQUIRES a clean
#     installation (§2.1 Profile F fresh install, or Profile C clean-data)
#     and a DEDICATED TEST DEVICE, because:
#       - networking must be disabled BEFORE the first application launch
#         (airplane mode, or Wi-Fi + mobile data off), and
#       - profiles C/F destroy ALL application data (the §2.1 warning
#         applies — real user data must be copied off first, or the device
#         must be disposable).
#     Procedure: install per profile C/F -> enable airplane mode BEFORE the
#     first launch -> start a continuous capture -> launch the app for the
#     FIRST time -> expect the start page, no crash, no FATAL in the
#     capture -> run the 2a objective checks -> snapshot buffers (2e).
#     Record that first-launch-offline exercises the no-network code paths
#     (blocklist downloads cannot run; the bundled lists must suffice).

# 5. Updater soak: leave installed >= 48h (list TTL = 1 day), re-run step 2
#    under a NEW run tag, confirm no FATAL and lists still function; record
#    adblock %.

# 6. Rollback attempt if needed — see §5 FIRST: it is a downgrade ATTEMPT,
#    not a guaranteed rollback. Verify any install result before trusting it.
```

---

## 4. Per-feature pass/fail criteria

For each row in §1 marked Runtime PENDING, record PASS / FAIL / N-A with a
screenshot or log excerpt. A feature counts as PASS only when its intended
*behavior* is observed — not merely when the corresponding menu entry
disappears (a menu entry can vanish because the whole screen crashed, which
is a FAIL). The startup acceptance threshold is **≥ 30 seconds of uptime,
plus successful navigation and a successful relaunch** — surviving less than
that, or surviving 30 s but failing navigation/relaunch, is not a pass.
Startup verdicts must rest on the §3 objective evidence files for the run
(`v14-$RUN-alive-30s.txt`, `v14-$RUN-focus-30s.txt`, the relaunch pair, and
the preserved full log) — not on the absence of an observed crash. A row
without its recorded evidence remains **PENDING**; a missing file, an empty
pid check or an unverified focus output is PENDING, never an assumed PASS.
Specifically:

- **Startup**: the app stays up ≥ 30 s, reaches the start page, and survives
  a relaunch. Any `FATAL` / `VerifyError` in the preserved logs = FAIL.
- **Normal navigation**: open the main menu, Settings, the start page, and at
  least one web page; confirm no screen is blank/crashed and no uncaught
  exception appears in logcat during navigation. A missing menu row that is
  *intended* to be removed (Rewards, eSIM, default-browser) is PASS; a missing
  row that should be present, or a blank screen, is FAIL.
- **Rewards**: the main menu has no Rewards row AND the menu is otherwise
  intact (not a blank/crashed screen).
- **Premium icons & wallpapers**: at least one previously-locked icon and
  one previously-locked wallpaper can be selected without a points prompt.
- **eSIM**: no eSIM entry in the main menu AND no eSIM notification channel
  fires.
- **Default-browser notices**: no "Set Opera as default" row at the top of
  Settings AND the first-run default-browser prompt did not appear.
- **Trending searches**: Search settings → General suggestions shows
  trending OFF by default.
- **Premium VPN locations**: the VPN server list contains only
  Optimal/America/Asia/Europe (no premium cities), and the free VPN
  connects.

---

## 5. Rollback safety

- **`adb install -r -d <v10.apk>` is a downgrade ATTEMPT, not a guaranteed
  rollback.** Before relying on it, understand each failure mode:
  - **Android downgrade restrictions**: `adb install -d` requests
    `INSTALL_ALLOW_DOWNGRADE`, which modern Android honors **only for
    debuggable packages**. These custom builds are release-signed and not
    debuggable, so expect the install to be refused (e.g.
    `INSTALL_FAILED_VERSION_DOWNGRADE` or a comparable error) on current
    Android builds.
  - **Signing-certificate requirement**: the older APK must be signed with
    the *same* certificate as the installed build (both are the v9-lineage
    key here); a mismatch fails outright
    (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).
  - **Data compatibility**: even if the downgrade installs, application
    data written by v14 (settings with newer schemas, updated databases) may
    be unreadable or misinterpreted by v10. Android never migrates app data
    backwards — expect possible crashes or silently reset settings on the
    older build's first launch.
  - **Verify, don't assume**: after any install command, confirm the result
    with
    `adb shell dumpsys package com.opera.browser.beta | grep -E "versionName|lastUpdateTime"`.
- **Data-loss risks**: the downgrade attempt itself does not clear data, but
  its common "fallback" — uninstalling v14 to install v10 — **destroys all
  application data**. Do not uninstall as an automatic fallback; uninstalling
  also converts the rollback into a first-run of v10 rather than a
  restoration of the previous state.
- **Preservation**: keep the known-good v10 APK
  (sha256 `44a70d1c4f4c0c0bc7399f3e2f1cb6bc1536413e723f8b7377e913c808829ecd`)
  and verify its checksum before use; if the device holds data worth
  keeping, copy it off before any destructive profile (§2.1) or downgrade
  attempt — on a dedicated test device there is nothing to lose. If the
  downgrade is refused and v14 misbehaves, prefer capturing diagnostics
  (§3) over destructive recovery.

---

## 6. Static-verification reproducibility

The v14 verification gates live in this repository, but several of their
*inputs* (Opera dexes, base APKs, the toolchain, the signing keystore) do
not — they are `sandbox-storage` GitHub-release assets. What can be
reproduced, from where, with which inputs:

| Verification | Anchor in this repo | Reproduce with | Inputs present in this repo? |
|---|---|---|---|
| Synthetic register-type regression (the `bo3` defect class) | [`sandbox-backup/v14/scripts/test_miniverify_bo3.py`](../sandbox-backup/v14/scripts/test_miniverify_bo3.py) driving [`miniverify.py`](../sandbox-backup/v14/scripts/miniverify.py) | `python3 sandbox-backup/v14/scripts/test_miniverify_bo3.py` (host-only, Python stdlib only) | **Yes — fully runnable as-is** (3/3 assertions GREEN, re-run 2026-12-15). This is *synthetic* regression testing: it proves miniverify reproduces ART's verdict on synthetic stock/broken/fixed `bo3` smali |
| Register-type verification of the actual disassembled v14 dexes | [`sandbox-backup/v14/build_v14.sh`](../sandbox-backup/v14/build_v14.sh) gate **[4b]** (miniverify over `verify-off-c1`/`verify-off-c3`, disassembled with `--code-offsets`) | `bash sandbox-backup/v14/build_v14.sh` | **No** — requires `sandbox-backup/v14/tools/` (baksmali 2.5.2 / smali 2.5.2 / dexlib2 / util / guava / jcommander / antlr-runtime jars), `sandbox-backup/v14/dex/v9/*.dex`, `sandbox-backup/v14/apks/v12.apk` and `sandbox-backup/forensics/*` trees. None are committed; they are `sandbox-storage` release assets |
| bo3 exact-delta verification (v14 bo3 == stock bo3 minus exactly the two row-add invokes, label-normalized) | `build_v14.sh` gate **[5]** (unified-diff comparison against disassembled stock bo3) | same build | same missing inputs as above |
| Class-set verification (45,244/45,244 classes) | `build_v14.sh` gate **[3b]**, using `dex_classes` from [`sandbox-backup/v14/scripts/verify_v9.py`](../sandbox-backup/v14/scripts/verify_v9.py) | same build | same missing inputs as above |
| Asset byte-identity (`assets/op/abp.manifest` byte-identical to the v12/stock layer) | `build_v14.sh` steps **[6]** and **[8b]** | same build | same missing inputs as above |
| APK signature + hash verification | `build_v14.sh` steps **[7]/[8]** (uber-apk-signer with the v9-lineage keystore + structural walk via `verify_v9.py`) | `sha256sum <apk>` must equal `0bab9fa5e8925b0634ff4e15a523eb8054f4687e9b54915a049e5fe6199329a1`; `apksigner verify --print-certs <apk>` (or `keytool -printcert -jarfile`) must show cert SHA-256 `62:C9:FA:6F:…:A9:6A:DF` | **No** — the shipped APK and `opera-custom-build.keystore` are `sandbox-storage` release assets, not committed |
| Recorded gate results for the exact shipped file (historical evidence) | [`PATCH-NOTES-v14.md`](PATCH-NOTES-v14.md) (byte-identical copy at `sandbox-backup/v14/PATCH-NOTES-v14.md`) and the patch ledger [`sandbox-backup/v14/patches/PATCHES.md`](../sandbox-backup/v14/patches/PATCHES.md) | cited evidence — not re-executed here | n/a |

**Missing prerequisites to re-run gates [3b]–[8b] from a plain clone:** the
`sandbox-storage` release assets must be fetched first — the v14/v12/v10
APKs, the v9 dex set, `opera-custom-build.keystore`, and the baksmali/smali
toolchain jars placed at the paths `build_v14.sh` hard-references
(`sandbox-backup/v14/tools/`, `sandbox-backup/v14/dex/v9/`,
`sandbox-backup/v14/apks/`, `sandbox-backup/forensics/`). Until then, the
recorded results in `PATCH-NOTES-v14.md` are the preserved evidence for the
shipped file. No paths, commands or results beyond those listed here are
claimed.

---

## 7. Rollback artifact and known open items

- **Known-good rollback artifact:** v10 (sha256
  `44a70d1c4f4c0c0bc7399f3e2f1cb6bc1536413e723f8b7377e913c808829ecd`) is the
  last device-proven floor — but see §5 for why installing it over v14 is a
  downgrade attempt, not a guaranteed rollback.
- **Do NOT install v13** — it carries the same broken `bo3` as v11/v12
  (miniverify-convicted unbootable; never device-tested).
- **Known open items (unchanged from v12/v13, see `PATCH-NOTES-v14.md`):**
  1. VPN padlocked rows ("Auto connect", "VPN protocol") — free backend
     behavior needs on-device confirmation.
  2. News-section banner ads — not yet patched.
  3. Custom blocklist management UI — not yet surfaced.
  4. MiniPay full component strip — menu row + provider removed; full strip
     pending.
  5. Optional strips (news / live scores) — flags scaffolded, modules not
     written.
  6. Maintainer-direct blocklist updates — disabled since v13; the v14+
     redesign must respect the k9d content-hash invariant (see
     `updater-hardening-spec.md`).
