# Testing & verification

Everything in this document is executed by CI or by the reproducible Colab harnesses that ship in
[`scripts/e2e/colab_v11_e2e.py`](../scripts/e2e/colab_v11_e2e.py) and
[`scripts/e2e/colab_live_release_e2e.py`](../scripts/e2e/colab_live_release_e2e.py). Nothing here is a
manual "works on my machine" claim.

---

## 1. Offline gates (fast, run on every push)

| Suite | Command | What it proves |
|---|---|---|
| Security | `sh tests/security/run.sh` | URL/host allow-listing, redirect handling, diagnostic redaction — 193 assertions, zero network |
| Fixes | `sh tests/fixes/run.sh` | Timeline SQL rewriting against a real SQLite schema, smali label hygiene, bundle icon, toolkit trash/branding invariants — 154 checks + 5 end-to-end SQLite queries |
| Ultimate | `sh tests/ultimate/run.sh` | Schedule maths (overnight wrap, 24 h, Timed Boost helpers), failure classifier, Storage Rescue dry-run planner & skip/floor rules, Library Power filename/Takeout parser & manifest v1 JSON, flag-snapshot codec/diff/escaping, settings-hook invariants, cold-start service contract, monochrome FGS icon & Android 15–16 timeout guard — 179 checks |

CI runs all three before the bundle build (`ci.yml → regression`), and the release job refuses to
publish unless CI is green **for that exact commit**.

```bash
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh
```

---

## 2. Bundle + binding verification

```bash
./gradlew :patches:buildAndroid generatePatchesList
MORPHE_CLI=/path/to/morphe-cli \
  bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk
```

`verify-bindings.sh` patches a **real stock APK** with the produced bundle and asserts:

* every required patch-time binding resolved (`Bound …` lines present, no `null`),
* `PhotosBackupHelper` fields bound on 8.1+ targets,
* `Applied: GmsCore support`,
* **zero** `WARNING:` / `ERROR:` / `Exception` lines in the patcher log.

Verified matrix at release time: `8.0.0.1011730683` (stable anchor) and `8.3.0.1032258758`
(latest experimental).

---

## 3. Android runtime end-to-end

The harness boots a **pure AOSP Android 10 (API 29) x86_64** emulator inside a Colab CPU VM (no KVM,
software TCG), installs MicroG-RE and the freshly patched APK, and drives the UI through
`uiautomator` with viewport-safe scrolling.

```bash
colab new -s gphotos-e2e --high-mem
colab exec -s gphotos-e2e -f scripts/e2e/colab_v11_e2e.py \
  --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" --env "TARGET_VERSION=8.0.0.1011730683" --timeout 0
```

### The 24 live E2E checks (verified on both `8.0.0.1011730683` and `8.3.0.1032258758` = `48 / 48`)

Executed via `scripts/e2e/colab_v11_e2e.py` with real seeded `MediaStore` fixtures (`PXL_20230615_143000.jpg`, `Screenshot_20260115-091233.png`, `WhatsApp Images/IMG-20240229-WA0042.jpg`, `RAW_TEST.dng`):

| # | Check | Assertion |
|---|---|---|
| 1 | MicroG-RE installed | `app.revanced.android.gms` present |
| 2 | Patched APK installed | `app.morphe.android.apps.photos` present |
| 3 | Cold launch | `HomeActivity` alive, pid non-empty |
| 4 | **Stock-first** | `FullSpeedNetworkService` **not** foreground with defaults |
| 5 | Settings render | Morphe Settings + live `v1.1.0` badge + Ultimate sections visible |
| 6 | Schedule & Boost dialog | `Start: 23:00`, `End: 07:00`, guards, presets, `Boost 1h` / `Boost 3h` |
| 7 | Foreground service | `isForeground=true` for the DataSync service |
| 8 | Locks + notification + Stop action | `MorphePhotos:FullSpeedNetwork` WakeLock, monochrome notification `id=49102`, `Stop Boost` action |
| 9 | Timed Boost `1h` persistence | Expiry persisted + `AlarmManager` shutoff registered |
| 10 | Unfocused survival | service still foreground after `KEYCODE_HOME` |
| 11 | Live status chip | settings chip reflects active `Boost 1h` |
| 12 | Broadcast `ACTION_STOP_NOW` | Stop Boost action stops service & writes `false` cleanly |
| 13 | Schedule window | prefs `1380 → 420` persisted + `AlarmManager` tick registered |
| 14 | Cold restart | force-stop → relaunch restores the service and stays stable ≥10 s |
| 15 | Disable | toggling off stops the service and writes `false` |
| 16 | Pipeline ledger | Pixel spoof + GmsCore detected + bindings bound |
| 17 | Storage Rescue dialog | `Always Dry-Run First` banner + `Enable Storage Rescue` master switch + controls |
| 18 | Storage Rescue dry-run | Real `MediaStore` estimated savings rendered, `Save Policy` persists `enabled=true`, zero file mutations |
| 19 | Comfort dialog | all 7 declutter filters rendered cleanly |
| 20 | Phenotype write | flag `45763041` written `false` |
| 21 | Library Power smart views & drift | Stock-first OFF gate verified → toggle ON scans `Screenshots: 1`, `Messaging Media: 1`, detects `PXL_`/`WA` >24h drift |
| 22 | Library Power v1 manifest | `Export Manifest` writes valid `manifest_version: 1` JSON containing seeded items |
| 23 | Flag snapshots + clipboard import | snapshot file written + diff rendered + `Import from Clipboard` ready |
| 24 | Crash scan | zero `FATAL EXCEPTION` / `RemoteServiceException` in logcat |

Screenshots are captured to `docs/assets/screenshots/` (`emu-*.png`) and the machine-readable report
to `/content/e2e/e2e_results.json`.

### Known environment limits

* The Colab VM has **no `/dev/kvm`**; the emulator runs under TCG. Boot ≈3–4 min, install ≈10 min,
  full suite ≈20 min. This is a measurement of emulator speed, not app speed.
* API 29 is used because it is the fastest AOSP image that still covers every code path we ship:
  `FOREGROUND_SERVICE_TYPE_DATA_SYNC`, `WIFI_MODE_FULL_LOW_LATENCY`, `PowerManager.getCurrentThermalStatus`,
  `START_NOT_STICKY` semantics, and dark-mode resource switching. Android 12+/13+ specific
  foreground-start restrictions are covered by the `IllegalStateException` fallback in
  `FullSpeedNetworkManager.startService` and by the code path review in `ARCHITECTURE.md`.
* Google sign-in and real cloud uploads are **not** exercised (no account in CI). Backup behaviour is
  validated at the binding + pipeline level, plus the on-device ledger self-check.

---

## 4. Reproducing a green run from scratch

```bash
# 1. offline gates
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# 2. bundle
./gradlew :patches:buildAndroid generatePatchesList

# 3. bindings against real APKs (8.0.0 stable + 8.3.0 latest)
MORPHE_CLI=... bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk

# 4. emulator E2E (Colab)
colab exec -s gphotos-e2e -f scripts/e2e/colab_v11_e2e.py --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" --timeout 0
```

Exit code `0` means every check in §3 passed; `e2e_results.json` lists each one with its detail
string. A non-zero exit prints the failing assertions — treat that as a release blocker.
