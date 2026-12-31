# Status — release ledger

Single source of truth for what is shipped, how it was verified, and what is next.
Updated at each milestone; automated asset checksums and build provenance live on GitHub Releases.

## Google Photonest (this repository)

Google Photonest continues GPhotos Ultimate from its `v1.2.2`. Releases below were cut in this repository.

| Version | Notes |
|---|---|
| `v1.3.0` | First release here. Morphe Settings regrouped into seven sections with search and a Settings / Toolkit / Queue switcher, Storage & Library card, dynamic color switch, free-text custom package name, timed-boost chip fix. |
| `v1.4.0` | Custom branding gains an "Icon style" option: Photonest Original (default) or Morphe classic. New logo, banner and README. |
| `v1.4.1` | Fix: the Toolkit failed to open (NullPointerException in 16 margin call sites inherited from the `c429834` consolidation). Found on a real phone via logcat. |
| `v1.4.2` | Fixes: Morphe Settings opened from Toolkit/Queue no longer draws under the camera cut-out; AI model seeding works with custom package names of any length; GmsCore map killswitch hook is safe with several matches per method and registers above `v15`. |
| `v1.4.3` | Fixes: the runtime "Decouple DCIM folders" switch is back under Backup & Storage (present in Morphe Google Photos, lost in an earlier merge); Backup Storage Profile, Upload photos only and the two creation save-status resets are hidden when their patch or patch option is not included. |
| `v1.5.0` | Backup Health "Not backed up" list and retry via the Toolkit's manual backup scheduler, `8.3.0` scheduler binding and DCIM folder check, DCIM decoupling applied to indexed items, retry result notice, and excluding already-uploaded items from the list. |
| `v1.6.0` | Export and import Morphe settings and flag overrides; Toolkit layout tidy-up with gear icon; fixes for clipped action buttons and storage figures / selection badge fitting on narrow screens. |
| `v1.6.1` | Switched settings export/import from the clipboard to a file; kept Toolkit action buttons inside their row. |
| `v1.6.2` | Fixed settings export to save as a JSON file. |
| `v1.6.3` | Moved the "Not backed up" cross-table diagnostic probe to report generation only (cached column lists, batched queries, single-pass filename check) and moved saving `not_backed_up_report.txt` off the UI thread. |
| `v1.6.4` | Switched the timeline folder filter's `remote_media` / `local_media` `IN` / `NOT IN` checks to keyed `EXISTS` / `NOT EXISTS` lookups on `dedup_key` to avoid slowing down Collections after cold start. Reverted the experimental album/collection query bypass (`2b06fb4`) so the filter remains active there. |
| `v1.7.0` | New `gms-provider` patch option for Morphe MicroG 8.0+. |
| `v1.8.0` | Toolkit album list: search box (from 7 albums, every word must match, case ignored) and ticked albums listed first. New "Toolkit shortcut in albums" (**OFF by default**; Morphe Settings → Tools, AI & Diagnostics): a button in the album screen's top bar opens the Toolkit on the Albums source with that album ticked; if the album cannot be identified the Toolkit opens normally with a message. The album-screen hook is optional at patch time, so a Photos build where it does not match keeps the Toolkit patch. Requested in issue #2. Pre-releases `v1.8.0-dev.1` to `dev.3` are kept in `CHANGELOG.md`. |
| `v1.8.1` | The album shortcut is drawn as a Material 3 Expressive filled icon button (theme primary colour, round, rounded square while pressed) because the first icon took the bar's tint and was hard to see on some album covers. |
| `v1.8.2` | Fix: the album Toolkit shortcut is taken away while a single photo or video is open (it had also landed in the viewer's top bar and, with the bars hidden, as a round button over the picture). The round fallback button is now only used on a screen that never had a top bar. Reported in issue #2. Pre-release `v1.8.2-dev.1` is kept in `CHANGELOG.md`. |
| `v1.9.0` | Backup delay & guards (hold new items 30 min to 24 h, Wi-Fi only, Charging only; **OFF by default**). Backup history (30 days, counted once shortly after Photos opens, bar chart, retry follow-up) and an **Open** button per item in the "Not backed up" list. Status-only **What is hidden** view in Comfort & Cleanup. Morphe Settings redesign: categories closed on open with a summary of what is on, **Favorites**, **Advanced**. In-app icon switcher in Custom branding (option `icon-switcher`): nine extra launcher icon styles switched from Morphe Settings → App icon; plain launch screen and hidden top-bar pinwheel while another icon is chosen. `GmsCore support` patch renamed `MicroG support`. "Not backed up" list fixes: a server key in either `remote_media` column counts as a cloud copy, and likely copies of cloud items are labelled. Pre-releases `v1.9.0-dev.1` to `dev.9`. |
| `v1.10.0` | Redesigned **About** section (renamed from `About Morphe`): Material 3 identity row with single-line version pill and tap-to-copy build summary, distinct verified stock icons, **Developer** (`likhsout`), **GitHub Repository**, **Project Website**, **Report an Issue**, and **Credits & License** dialog (lineage + GPL-3.0). **Export settings** and **Import settings** moved to **Advanced**. Pre-releases `v1.10.0-dev.1` and `dev.2`. |
| `v2.0.0` | **Breaking change:** consolidated **22 → 19 patches** without removing features. `Flag Snapshots & Diff` and `Comfort & Cleanup` folded into `Phenotype flag manager`; `Storage Rescue Planner` folded into `Backup Health & Pipeline Ledger`. All three remain **OFF by default** inside Morphe Settings. |

### Verification for this repository

| Check | Status |
|---|---|
| Offline suites (`tests/security`, `tests/fixes` + SQLite timeline, `tests/ultimate`) | Pass in CI on every push |
| Gradle build, JUnit, R8, AnimalSniffer | Pass in CI on every push |
| Patch-time bindings against stock APKs | `v1.4.2` build: `scripts/verify-bindings.sh` passed on one real stock APK, Google Photos `8.4.0.1038368332` (base APK pulled from a phone, morphe-cli `2.8.0`), all required bindings, 0 warnings. `8.0.0` and `8.3.0` **not re-run here**. `v1.9.0`: the Custom branding patch alone (icon switcher, launch screen, top-bar pinwheel) was applied with morphe-cli `2.8.0` to stock `8.0.0`, `8.3.0` and `8.4.0` and the result inspected; the full binding script was not re-run. `v2.0.0`: all 19 patches applied and resolved 100% of dynamic bindings on stock `8.0.0.1011730683` via Morphe Manager `2.14.0-dev.5`. |
| Emulator end-to-end | **Not re-run here** |
| Real device | Informal only: one phone, used to find and confirm the `v1.4.1` Toolkit fix path via logcat. `v1.8.0` pre-releases on the same phone: album search worked (`dev.1`), the album shortcut opened the Toolkit on the right album (`dev.2`), the top-bar icon was hard to see (`dev.3`). `v1.8.2-dev.1` on the same phone: reported working by the maintainer (shortcut hidden in the photo viewer). The maintainer also reports the shortcut working on Photos `8.0.0`. Photos `8.1`–`8.3` are **not checked on a device**. `v1.9.0` pre-releases on one phone (Honor, Android 17, Photos 8.0.0, cloned package): settings redesign, icon switching with Apply & Restart, Recents entry, plain launch screen and hidden top-bar pinwheel confirmed by the maintainer; the first Backup history entry was recorded; the history chart, the retry follow-up and the holding of Backup delay & guards are not confirmed. `v2.0.0` patched on device (HONOR `DNY-NX9`, Android 17, Photos `8.0.0.1011730683`): all 19 patches succeeded, installed and confirmed working. |

Everything below this line is the GPhotos Ultimate ledger as inherited.

---

## Version line (GPhotos Ultimate)

| Version | Channel | Assets | Notes |
|---|---|---|---|
| `v0.9.0` | baseline tag | — | MGP feature parity + factory bootstrap. No release. |
| `v0.10.0-dev.1` | `dev` prerelease | `patches-0.10.0-dev.1.mpp`, `SHA256SUMS` | First dev-channel build of the Ultimate line. |
| `v0.10.0` | `main` stable | `patches-0.10.0.mpp`, `SHA256SUMS` | Backup Health v1 (observability). |
| `v0.11.0` | `main` stable | `patches-0.11.0.mpp`, `SHA256SUMS` | Comfort & Cleanup declutter toggles (4 flag-backed). |
| `v0.11.1` | `main` stable | `patches-0.11.1.mpp`, `SHA256SUMS` | Honesty pass: README shipped-vs-planned ledger, non-functional retry toggle removed. |
| `v1.0.0` | `main` stable | `patches-1.0.0.mpp`, `SHA256SUMS`, SLSA provenance | First stable release: Full-Speed Background Network Engine + scheduler, Pipeline & Storage Ledger, Comfort & Cleanup (7 filters), Flag Snapshots & Diff, 100% real-APK bindings (8.0.0 & 8.3.0), 38/38 dual-build Android 10 emulator E2E verified, brand, GitHub Pages site & homepage overhaul. |
| `v1.1.0` | `main` stable | `patches-1.1.0.mpp` (`4,086,272 B`, `sha256: 73dafcf1...`), `SHA256SUMS`, SLSA provenance | Ultimate Suite v1.1.0 (`1ae26ac`): Full-Speed v2 (1h/3h Timed Boost, broadcast Stop Boost notification action, peak TrafficStats, Android 15–16 `onTimeout` hardening), Storage Rescue v1 (read-only dry-run quota & space planner), Library Power v1 (smart views, directory-cached Takeout/filename date-drift audit, atomic `manifest_version: 1` JSON export), Flag Snapshots validated clipboard JSON import/export, system nav-bar insets, 531 offline checks, and 48/48 dual-build Android 10 E2E verified (`8.0.0` + `8.3.0`). |
| `v1.2.0` | `main` stable | `patches-1.2.0.mpp` (`4,360,123 B`), `SHA256SUMS`, SLSA provenance | MGP v1.20.0 merge + **22 individually selectable patches** and Google Photos `8.4.0` support (`e7056c1`). |
| `v1.2.1` | `main` stable | `patches-1.2.1.mpp` (`4,050,524 B`, `sha256: fe5a3568...`), `SHA256SUMS`, SLSA provenance | Hot-path regex/LRU/HTTP/crash-guard perf (`c68bdb0`) + >52% SLOC consolidation & unified Colab E2E (`c429834`), verified `499` offline + `17` JUnit + `48/48` dual-build Android 10 E2E (`8.0.0` + `8.3.0`), plus overhauled homepage and interactive product site. |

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

## Verification ledger — GPhotos Ultimate v1.2.1 (inherited, not re-run for Google Photonest)

| Check | Evidence |
|---|---|
| Offline regression suites | **499 / 499 passed** (`tests/security/run.sh`: 193, `tests/fixes/run.sh`: 122 + 5 SQLite timeline assertions, `tests/ultimate/run.sh`: 179) |
| Gradle unit tests & checks | `./gradlew :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid generatePatchesList` — **BUILD SUCCESSFUL**, **17 / 17** JUnit tests (`PonytailGPhotosAuditTest` + `BytecodeAndGmsTests`), R8 + AnimalSniffer `minApiLevel 26` |
| Code optimization delta | Baseline `c68bdb0` (`87,855L / 73,158S` source; `93,040L / 78,335S` +XML) → **`39,606L / 34,711S`** source (`-54.9%L / -52.6%S`), **`42,211L / 37,308S`** +XML (`-54.6%L / -52.4%S`), zero broken features |
| Real stock APK verification | Google Photos `8.0.0.1011730683` and `8.3.0.1032258758` acquired and verified against official Google signing certificate |
| Patch-time symbol bindings | `scripts/verify-bindings.sh` passed **100% bindings, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| Real patched APK signature | `morphe-cli patch` → `zipalign` → `apksigner verify` (APK Signature Scheme v2 + v3) verified cleanly |
| Android 10 (API 29) Dual-Build Live E2E | **48 / 48 passed** on both **`8.0.0.1011730683`** (**24 / 24** in `2105s`, 0 crashes) and **`8.3.0.1032258758`** (**24 / 24** in `1570s`, 0 crashes) via `scripts/e2e/colab_e2e.py` with MicroG-RE `7.5.0` and real seeded `MediaStore` fixtures: stock-first OFF, live version badge, Timed Boost `1h` + `AlarmManager` shutoff, broadcast `ACTION_STOP_NOW`, foreground `dataSync` service + `WakeLock` + monochrome notification (`49102`), unfocused survival, force-stop cold auto-restore, Pipeline Ledger, Storage Rescue dry-run estimate with zero file mutations, Comfort Phenotype write, Library Power off-gate → smart views + date drift + `manifest_version: 1` JSON export, Flag Snapshots save + clipboard import ready, and **0 `FATAL EXCEPTION` / `RemoteServiceException` crashes** |
| Live UI screenshots | 8 fresh emulator captures checked into `docs/assets/screenshots/emu-02..09.png` and visually verified (`8/8 PASS`) |
| Project site & distribution | Live GitHub Pages site (`https://likhsout.github.io/google-photonest/`), `SECURITY.md`, `AGENTS.md`, `main` & `dev` synced, CI-gated `semantic-release`, and jsDelivr CDN purge |

Full reproduction commands: [docs/TESTING.md](TESTING.md).

---

## Infrastructure note — hosted runners (resolved)

GitHub-hosted `ubuntu-latest` runners run both `CI` and `Release` normally on the public repository.
The unified Colab E2E harness ([scripts/e2e/colab_e2e.py](../scripts/e2e/colab_e2e.py)) and Colab release runner (`scripts/colab/release_from_colab.py`) remain available for heavy Android emulator E2E runs and fallback publishing.

---

## Next milestones (`v1.2+` / `v2.x`)

1. **Backup Health v2:** the item-level "Not backed up" list and retry are in; the list has run on one real phone (Photos 8.3.0), the uploads a retry starts are not confirmed on a device yet. Still planned: per-item server failure classes, queue priority, time-of-day backup schedule. Shipped in `v1.9.0`, not yet tried on a device: an **Open** button per listed item (shows it in Photos' viewer), a status-only **What is hidden** view in Comfort & Cleanup (which filters are on and for how long; no per-view counts), the `GmsCore support` patch renamed to `MicroG support`, and **Backup delay & guards** (hold new items 30 min to 24 h, Wi-Fi only, Charging only; off by default, automatic backup only), and **Backup history** (30 days of not-backed-up counts on days Google Photos was opened, counted once shortly after the home screen opens and never while Photos is closed; a bar chart of those counts; the outcome of each retry the user started; and the names of retried items still waiting, read live and not stored). For Backup delay & guards the settings were opened on one real phone and the holding itself is not confirmed; for Backup history the first day's entry was seen there and the chart and retry follow-up are not confirmed. Also shipped in `v1.9.0` and tried on one real phone (Photos 8.0.0, Android 17): the Morphe Settings hub redesign (categories closed when the screen opens, remembered only until Photos is closed, with a summary of what is on; Favorites pinned by press-and-hold; rarely used rows moved to an Advanced category; search unchanged). Also shipped in `v1.9.0`, patched against stock `8.0.0`, `8.3.0` and `8.4.0`, with switching, Apply & Restart, the Recents entry, the plain launch screen and the hidden top-bar pinwheel tried on that phone: the **in-app icon switcher** of the Custom branding patch (option `icon-switcher`, on by default): nine extra launcher icon styles as disabled `activity-alias` entries plus an enabled default alias, with the `LAUNCHER` category moved off `HomeActivity`; switched from Morphe Settings → App icon (`AppIconPlanner`, `AppIconSwitcher`, `AppIconScreen`).
2. **Storage Rescue v2:** active on-device Storage Saver re-encode + verified delete execution with undo (`v1.2+`).
3. **Library Power v2:** live date-restore apply, embedding-based cloud dedup, and custom saved queries (`v1.2+`).
4. **Automation:** local IF-THIS-THEN rules on new media (`v2.x`).
