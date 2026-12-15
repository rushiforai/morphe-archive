# Status — release ledger

Single source of truth for what is shipped, how it was verified, and what is next.
Updated at each milestone; automated asset checksums and build provenance live on GitHub Releases.

## Version line

| Version | Channel | Assets | Notes |
|---|---|---|---|
| `v0.9.0` | baseline tag | — | MGP feature parity + factory bootstrap. No release. |
| `v0.10.0-dev.1` | `dev` prerelease | `patches-0.10.0-dev.1.mpp`, `SHA256SUMS` | First dev-channel build of the Ultimate line. |
| `v0.10.0` | `main` stable | `patches-0.10.0.mpp`, `SHA256SUMS` | Backup Health v1 (observability). |
| `v0.11.0` | `main` stable | `patches-0.11.0.mpp`, `SHA256SUMS` | Comfort & Cleanup declutter toggles (4 flag-backed). |
| `v0.11.1` | `main` stable | `patches-0.11.1.mpp`, `SHA256SUMS` | Honesty pass: README shipped-vs-planned ledger, non-functional retry toggle removed. |
| `v1.0.0` | `main` stable | `patches-1.0.0.mpp`, `SHA256SUMS`, SLSA provenance | First stable release: Full-Speed Background Network Engine + scheduler, Pipeline & Storage Ledger, Comfort & Cleanup (7 filters), Flag Snapshots & Diff, 100% real-APK bindings (8.0.0 & 8.3.0), 38/38 dual-build Android 10 emulator E2E verified, brand, GitHub Pages site & homepage overhaul. |
| `v1.1.0` | `main` stable | `patches-1.1.0.mpp` (`4,086,272 B`, `sha256: 73dafcf1...`), `SHA256SUMS`, SLSA provenance | Ultimate Suite v1.1.0 (`1ae26ac`): Full-Speed v2 (1h/3h Timed Boost, broadcast Stop Boost notification action, peak TrafficStats, Android 15–16 `onTimeout` hardening), Storage Rescue v1 (read-only dry-run quota & space planner), Library Power v1 (smart views, directory-cached Takeout/filename date-drift audit, atomic `manifest_version: 1` JSON export), Flag Snapshots validated clipboard JSON import/export, system nav-bar insets, 531 offline checks, and 48/48 dual-build Android 10 E2E verified (`8.0.0` + `8.3.0`). |

| `v1.2.0` | `main` stable | `patches-1.2.0.mpp`, `SHA256SUMS`, SLSA provenance | MGP v1.20.0 merge: **22 individually selectable patches** (monolithic Morphe Core split into 16 MGP feature patches + 6 Ultimate extras), Google Photos `8.4.0.1038368332` support added alongside 8.3.0.1035852144 / 8.3.0.1034681970 / 8.3.0.1032258758 and the 8.0–8.2 line, USB & external storage scanner, share privacy & EXIF scrubber, telemetry removal, story fonts & memory carousel, auto-download AI models, Floating tab bar, Phenotype flag manager, and MGP settings hub. |

Version numbers are computed by `semantic-release` from conventional commits since the previous tag.
`dev` publishes prereleases (`vX.Y.Z-dev.N`), `main` publishes stable releases.

---

## What shipped in v1.1.0

- **Full-Speed Background Network v2 (`OFF` by default):** adds one-tap **Timed Boost (`1h` / `3h`)** with automatic `AlarmManager` expiry shutoff, interactive **"Stop Boost" broadcast action** directly on the ongoing `dataSync` notification (`id=49102`), peak `TrafficStats` throughput & elapsed duration telemetry, consistent expired-boost state handling, and unconditional `stopSelf()` on Android 15–16 `onTimeout`.
- **Storage Rescue v1 (`OFF` by default, strictly read-only):** dry-run quota & verified-space planner (`StorageRescuePlanner`, `StorageRescueManager`, `StorageRescueScreen`) over real `MediaStore` and read-only `gphotos*.db` — clearly labelled `estimated` Storage Saver savings, policy-aware `RAW/HEIC/Motion` & video skip lists, fail-closed `Keep recent originals` (`7d` / `30d` / `90d` / `Forever`) floor, and clipboard report (zero files modified or deleted).
- **Library Power v1 (`OFF` by default, strictly read-only):** zero-scan-while-OFF stock-first gate, Smart Library Views (Screenshots, Messaging Media, Large Videos, Local-Only Unbacked-Up), >24h capture-date drift preview from Pixel/Camera/WhatsApp/Screenshot filenames and directory-cached Takeout `.json` sidecars (eliminating per-item FUSE `stat()` overhead on Android 11–16), filtered low-memory SQLite cloud index, and atomic `manifest_version: 1` Immich/PhotoPrism JSON export.
- **Flag Snapshots v1.1 & UI Polish:** validated clipboard JSON import/export (UTF-8 2 MiB byte cap, label sanitization, `_`-key filtering, zero `content://` UI-thread coercion, RFC 8259 control-char round-trip), vertical fading edge on `QuotaLedgerScreen`, Material 3 pill outlines on schedule presets, and proper system nav-bar `WindowInsets` padding on `MorpheSettingsScreen`.
- **Carried forward from v1.0.0:** Backup Health console, Pipeline & Storage Ledger, Comfort & Cleanup (7 reversible filters), and 100% MGP parity across Google Photos `8.0.0.1011730683` through `8.3.0.1032258758`.

---

## Verification ledger — v1.1.0

| Check | Evidence |
|---|---|
| Offline regression suites | **531 / 531 passed** (`tests/security/run.sh`: 193, `tests/fixes/run.sh`: 154 + 5 SQLite timeline assertions, `tests/ultimate/run.sh`: 179) |
| Real stock APK verification | Google Photos `8.0.0.1011730683` and `8.3.0.1032258758` acquired and verified against official Google signing certificate |
| Patch-time symbol bindings | `scripts/verify-bindings.sh` passed **100% bindings, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| Real patched APK signature | `morphe-cli patch` → `zipalign` → `apksigner verify` (APK Signature Scheme v2 + v3) verified cleanly |
| Android 10 (API 29) Dual-Build Live E2E | **48 / 48 passed** on both **`8.0.0.1011730683`** (**24 / 24**, 0 crashes) and **`8.3.0.1032258758`** (**24 / 24**, 0 crashes) via `scripts/e2e/colab_v11_e2e.py` with MicroG-RE `7.5.0` and real seeded `MediaStore` fixtures (`PXL_20230615_143000.jpg`, `Screenshot_20260115-091233.png`, `WhatsApp Images/IMG-20240229-WA0042.jpg`, `RAW_TEST.dng`): stock-first OFF, live `v1.1.0` badge, Timed Boost `1h` + `AlarmManager` shutoff, broadcast `ACTION_STOP_NOW`, foreground `dataSync` service + `WakeLock` + monochrome notification (`49102`), unfocused survival, force-stop cold auto-restore, Pipeline Ledger, Storage Rescue dry-run estimate with zero file mutations, Comfort Phenotype write, Library Power off-gate → smart views (`Screenshots: 1`, `Messaging Media: 1`) + date drift + `manifest_version: 1` JSON export, Flag Snapshots save + clipboard import ready, and **0 `FATAL EXCEPTION` / `RemoteServiceException` crashes** |
| Live UI screenshots | 8 fresh `v1.1.0` emulator captures checked into `docs/assets/screenshots/emu-02..09.png` and visually verified |
| Live release bundle & provenance | Published `v1.1.0` (`1ae26ac`): `patches-1.1.0.mpp` (`4,086,272 B`, `sha256: 73dafcf1748ded90cfa7122192261fb414e0d345fd299dd516f5bc904fb9b5a8`), 1-line `SHA256SUMS` verified `OK`, SLSA attestation attached, all 11 `v1.1.0` DEX symbols verified inside live `extensions/shared.mpe` |
| Project site & distribution | Live GitHub Pages site (`https://mjyoke1111.github.io/gphotos-ultimate/`), GitHub Discussions, `SECURITY.md`, `AGENTS.md`, `main` & `dev` synced, CI-gated `semantic-release`, and jsDelivr CDN purge (15/15 endpoints `HTTP 200`) |

Full reproduction commands: [docs/TESTING.md](TESTING.md).

---

## Infrastructure note — hosted runners (resolved)

GitHub-hosted `ubuntu-latest` runners run both `CI` and `Release` normally on the public repository.
The Colab E2E harnesses ([scripts/e2e/colab_v11_e2e.py](../scripts/e2e/colab_v11_e2e.py), [scripts/e2e/colab_live_release_e2e.py](../scripts/e2e/colab_live_release_e2e.py)) and Colab release runner (`scripts/colab/release_from_colab.py`) remain available for heavy Android emulator E2E runs and fallback publishing.

---

## Next milestones (`v1.2+` / `v2.x`)

1. **Backup Health v2:** item-level failure list + queue retry hooks (`v1.x`).
2. **Storage Rescue v2:** active on-device Storage Saver re-encode + verified delete execution with undo (`v1.2+`).
3. **Library Power v2:** live date-restore apply, embedding-based cloud dedup, and custom saved queries (`v1.2+`).
4. **Automation:** local IF-THIS-THEN rules on new media (`v2.x`).
