# Architecture

> Applies to `google-photonest` (**19 selectable patches**, `8.0.0–8.4.0`). GPL-3.0 derivative of
> `Akash-Sriram/morphe-google-photos` (MGP), itself derived from `RookieEnough/De-Vanced`, built on the
> Morphe patch engine (`app.morphe:morphe-patcher` 2.0.1, plugin `app.morphe.patches` 2.0.0).

This document describes what runs where, how a patch flow executes end to end, where new Ultimate
features attach, and which surfaces break first when Google ships a new Photos build.

---

## 1. Three layers

```
┌──────────────────────────────────────────────────────────────────────────────┐
│  L1  KOTLIN PATCH LAYER  patches/src/main/kotlin/app/morphe/patches/…        │
│      Design-time code. Runs inside Morphe Manager on the APK, never on the    │
│      device. Decides what the APK will contain.                              │
│      • fingerprints (what to find)      • bytecode edits (what to change)     │
│      • resource patches (what to add)   • settings preference declarations    │
└───────────────────────────────┬──────────────────────────────────────────────┘
                                │ injects + binds + packages
┌───────────────────────────────▼──────────────────────────────────────────────┐
│  L2  INJECTED JAVA EXTENSION RUNTIME  extensions/shared/…  → shared.mpe      │
│      Ships inside the APK as classes + assets. Runs on device, in the Photos  │
│      process. Owns Settings UI, backup plumbing, diagnostics, media helpers.  │
└───────────────────────────────┬──────────────────────────────────────────────┘
                                │ drives
┌───────────────────────────────▼──────────────────────────────────────────────┐
│  L3  EMBEDDED TOOLKIT  assets/toolkit/google_photos_toolkit.user.js          │
│      + native bulk-op UI + the symbol resolver that survives obfuscation.     │
└──────────────────────────────────────────────────────────────────────────────┘
```

The rule that keeps this maintainable: **L1 may know about L2 class names; L2 must never know about L1.**
L2 reaches into the Photos app only through symbols L1 bound at patch time, or through the resolver chain
in L3. Anything else is a build-time or runtime crash waiting for the next Photos release.

---

## 2. L1 — Kotlin patch layer

### 2.1 Shipped patches (what Morphe Manager lists)

The bundle ships **19 individually selectable patches**: **16 core MGP v1.20 patches** (`Morphe settings`, `MicroG support`, `Spoof features`, `Phenotype flag manager` — which also includes `Flag Snapshots & Diff` and `Comfort & Cleanup`, `Toolkit bindings`, `DCIM & backup control`, `Timeline folder filter`, `Restore Made for You & creation downloads`, `External storage & USB media scanner`, `Remove telemetry & analytics`, `Share privacy & EXIF scrubber`, `Auto-download AI models`, `Story fonts & Memory carousel`, `Floating tab bar`, `AMOLED dark theme`, `Custom branding`) plus **3 opt-in extra suite patches** (all `default = false`): `Full-Speed Background Network`, `Backup Health & Pipeline Ledger` (which also includes `Storage Rescue Planner`), and `Library Power`.

Shared helper consolidation keeps patch-time resolution uniform across `GooglePhotos`: `BindingHelpers.kt` (`googlephotos/misc/`) and `BytecodeUtils.kt` (`util/`), plus `PhenotypeFlagManagerPatch` / `SettingsPatch` / `ToolkitBindingsPatch` driving runtime bindings.

| Patch | Primary Entry / Area | Type | Default | Notes |
|---|---|---|:---:|---|
| **Core MGP Suite (16)** | `googlephotos/...` | `bytecodePatch` / `resourcePatch` | `true` (`AI`/`Branding` `false`) | Full MGP v1.20.0 parity, Pixel spoof, USB scanner, EXIF scrubber, AMOLED, GmsCore |
| **Ultimate Engine & Suite (6)** | `shared/.../patches/` + `flags/` | opt-in patches | `false` | Full-Speed v2, Backup Health Ledger, Storage Rescue Planner, Library Power, Comfort, Flag Snapshots |

`Morphe Core` composes four sub-patches, in dependency order:

```
phenotypeFlagManagerPatch
├── dcimAndBackupControlPatch      backup/  — DCIM decoupling, per-folder backup, creations export
├── mediaEngineAndAIFixesPatch     engine/  — MDD model seeding, font loading, memory carousel
├── spoofFeaturesPatch             features/ — SystemProperties + Pixel feature strings
└── toolkitBindingsPatch           flags/    — patch-time symbol binding into ToolkitBindings
```

`spoofFeaturesPatch` in turn depends on `spoofBuildInfoPatch`, `sharedExtensionPatch`,
`resourceMappingPatch` and `transformInstructionsPatch`. `dcimAndBackupControlPatch` and
`mediaEngineAndAIFixesPatch` are **optional-method** consumers: they use `Fingerprint.methodOrNull` and
degrade to a no-op plus a warning when a symbol is missing, instead of aborting the patch. That is the
mechanism that lets one bundle cover 8.0.0 through 8.3.0.

### 2.2 Directory contract

| Path | Contents | Ownership rule |
|---|---|---|
| `patches/src/main/kotlin/app/morphe/patches/googlephotos/` | Photos-specific patches, grouped by area (`backup`, `bento`, `engine`, `extension`, `features`, `flags`, `gms`, `models`, `theme`, `branding`) | New Ultimate features get **new** area directories (`health/`, `storage/`, `library/`, `cleanup/`, `automation/`, `developer/`) |
| `patches/src/main/kotlin/app/morphe/patches/shared/` | Cross-app layer: extension injection, settings preference resource patches, resource mapping, GMS support, environment checks, proto fix, hex builder | Upstream-owned. Additivity only; see §8 |
| `patches/src/main/kotlin/app/morphe/patches/all/` | App-agnostic utilities: build-info spoof base, `addResourcesPatch`, `transformInstructionsPatch` | Upstream-owned |
| `patches/stub/` | `android.os.Build` stubs so patches compile off-device | Do not extend without need |
| `patches/src/main/resources/` | String/drawable resources merged into the APK | Additive |

Every area splits into two files by convention: `Fingerprints.kt` (declarative matchers, no side effects)
and `*Patch.kt` (composition + edits). Keep it that way — the fingerprint files are the review surface for
version churn, and they are worthless if they hide edit logic.

### 2.3 Build-time enforcement

- `checkAndroidApi` (AnimalSniffer) runs `D8` over the built patches jar at `minApiLevel 26`, then checks
  the desugared classes against Android API signatures. It is wired into `check` **and** `buildAndroid`,
  so a patch that uses a host-JVM-only API fails the release build, not the user's device.
- `generatePatchesList` emits `patches-list.json`, which the Python scripts in `.github/scripts/` fold into
  `README.md`, and which semantic-release rewrites into `patches-bundle.json`.
- `checkStringResources` validates resource format strings.

---

## 3. L2 — Injected Java extension runtime

### 3.1 Modules and packaging

```
extensions/
├── proguard-rules.pro
└── shared/
    ├── build.gradle.kts        extension { name = "extensions/shared.mpe" }
    │                           namespace = app.morphe.extension.shared
    └── library/
        ├── build.gradle.kts    namespace app.morphe.extension, compileSdk 35, minSdk 23, Java 17
        ├── src/main/assets/    phenotype/*.xml, toolkit/google_photos_toolkit.user.js, fonts/
        └── src/main/java/app/morphe/extension/shared/
```

`settings.gradle.kts` sets `defaultNamespace = "app.morphe.extension"` and points the Gradle plugin at
`extensions/proguard-rules.pro`. The plugin compiles the library, runs R8, and emits a single `.mpe`
that the patcher merges into the APK's DEX. One extension, one DEX cluster, one set of proguard rules —
resist the urge to split it.

### 3.2 Java package map

| Package | Owns | Notable classes |
|---|---|---|
| `settings/` | Settings model + Material 3 UI | `Setting`, `BooleanSetting`/`IntegerSetting`/`StringSetting`/`EnumSetting`/`LongSetting`/`FloatSetting`, `BaseSettings`, `MorpheSettingsScreen` |
| `settings/preference/` | Preference widgets used by the patched preference screen | `AbstractPreferenceFragment`, `ColorPickerPreference`, `ImportExportPreference`, `LogBufferManager` |
| `patches/` | Feature bodies | `DeviceSpoofHelper`, `PhotosModelSeeder`, `PhenotypeFlagManager`, `PhotosOnlyBackupFilter`, `PhotosTimelineFilter`, `TimelineSqlRewriter`, `LocalCreationDownloader`, `GmsCoreSupportPatch`, `StoryFontResolver` |
| `patches/backup/` | Backup runtime | `PhotosBackupHelper` (`MORPHE_BACKUP` tag) |
| `patches/backup/health/` | Backup Health & Ledger (Ultimate) | `BackupHealth`, `BackupFailureParser`, `BackupHealthScreen`, `QuotaLedgerScreen` |
| `patches/network/` | Full-Speed Background Network Engine (Ultimate) | `FullSpeedNetworkManager`, `FullSpeedNetworkService`, `FullSpeedNetworkScreen`, `FullSpeedSchedule`, `FullSpeedScheduleReceiver` |
| `patches/comfort/` | Comfort & Cleanup declutter layer (Ultimate) | `ComfortCleanup`, `ComfortCleanupScreen` |
| `patches/developer/` | Flag Snapshots & Diff (Ultimate) | `FlagSnapshotCodec`, `FlagSnapshotManager`, `FlagSnapshotScreen` |
| `patches/flags/` | Flag data + GMS flag client | `PhotoFlagsRegistry`, `GmsFlagsApiClient` |
| `patches/toolkit/` | Native toolkit + resolver chain | see §4 |
| `requests/` | Media/export/permission plumbing | `MediaExport`, `ExportSafety`, `AllFilesPermission`, `TrustedGoogleMedia`, `Route`, `Requester` |
| `diagnostics/` | Log capture + redaction + sharing | `SessionLogManager`, `DiagnosticRedactor`, `DiagnosticsDialog`, `DiagnosticProvider`, `SafeLog` |
| `ui/`, `checks/` | Dialog primitives, environment checks | `SheetBottomDialog`, `CustomDialog`, `CheckEnvironmentPatch` |

### 3.3 Injection points (the only two entry hooks)

`patches/.../googlephotos/misc/extension/SharedExtensionPatch.kt` declares exactly two `ExtensionHook`s:

| Hook | Fingerprint | Insert index | Context register |
|---|---|:---:|---|
| `PhotosApplicationInitHook` | `PhotosApplicationOnCreateFingerprint` | `0` | `p0` |
| `HomeActivityInitHook` | `HomeActivityOnCreateFingerprint` | `0` | `p0` |

Static initialisers in the extension run from these two call sites. New runtime features hook here or are
called from a feature body already reached from here — do not invent a third entry point without updating
`scripts/verify-bindings.sh` (`REQUIRED_BINDINGS`).

The same patch adds three non-exported manifest components (plus deduplicated standard network/foreground permissions):

```xml
<provider android:name="app.morphe.extension.shared.diagnostics.DiagnosticProvider"
          android:authorities="<package>.morphe.diagnostics"
          android:exported="false"
          android:grantUriPermissions="true"/>
<service  android:name="app.morphe.extension.shared.patches.network.FullSpeedNetworkService"
          android:exported="false"
          android:foregroundServiceType="dataSync"/>
<receiver android:name="app.morphe.extension.shared.patches.network.FullSpeedScheduleReceiver"
          android:exported="false"/>
```

Non-exported by construction. `FullSpeedNetworkService` is `START_NOT_STICKY`, promotes itself in `onCreate()`, and prefers foreground `startService()` with `IllegalStateException` fallback to `startForegroundService()` to prevent Android 8–15 cold-start `RemoteServiceException` timeouts. Any future companion API keeps the non-exported / loopback-only property.

### 3.4 Settings runtime (why sections are live)

`Setting<T>` reads and writes `SharedPreferences` at call time; there is no compile-time feature flag baked
into the APK. Consequence: every Ultimate section can be toggled without re-patching, and every section
must therefore guard its own call sites — a setting that is read but never enforced is a bug, not a
placeholder. `Setting.parent(...)` gives cascading availability so a sub-toggle cannot be live while its
section master switch is off.

`MorpheSettingsScreen.createRootView` builds the page imperatively. Current section order:

| # | Section | Contents |
|:--:|---|---|
| 0 | Storage & Library overview | card above all categories |
| 1 | Favorites | up to 8 rows pinned by press-and-hold; open by default |
| 2 | Backup & Storage | backup profile, photos-only upload, Backup delay & guards, DCIM folders, Backup Health, Storage Rescue |
| 3 | Network & Transfer Speed | opt-in Full-Speed Background Network + schedule |
| 4 | Library & Timeline | timeline folders, USB scanner, Smart Views & Date Audit, Quiet Google Photos |
| 5 | Privacy & Clean Share | link and EXIF cleaning, Recents privacy shield, biometric lock |
| 6 | Interface & Experiments | floating menu bar, App icon, dynamic color, Curated Presets |
| 7 | Tools, AI & Diagnostics | Google Photos Toolkit, Toolkit shortcut in albums |
| 8 | Advanced | settings export / import, pipeline ledger, flag manager and snapshots, cache cleaner, AI models, diagnostics, resets |
| 9 | About | version hero (tap to copy build info), developer, GitHub repository, project website, report an issue, credits & license; always last |

Categories 2 to 9 are closed when the screen opens. Rows of a patch that is not included are hidden.

---

## 4. L3 — Embedded toolkit and symbol resolution

### 4.1 Contents

| Component | Size | Role |
|---|---|---|
| `assets/toolkit/google_photos_toolkit.user.js` | ~4.0k lines, v3.3.0, MIT (xob0t) | Upstream bulk-organise script: search, filter, archive, trash, album ops, download |
| `patches/toolkit/ToolkitWebViewDialog.java` | ~400 lines | WebView host; loads the asset from app assets, injects the bridge |
| `patches/toolkit/NativeToolkitDialog.java` | ~2.8k lines | Native Material 3 toolkit surface; calls Photos internals directly, no WebView |
| `patches/toolkit/StorageScanner.java` | ~1.1k lines | Local + cloud media enumeration, size accounting, bounded LRU regex/schema caches |
| `patches/toolkit/ToolkitBindings.java` | ~120 lines | Static fields overwritten at patch time by `toolkitBindingsPatch` |
| `patches/toolkit/ToolkitMappings.java` | ~140 lines | Version-tagged obfuscation map with candidate arrays (`TARGET_VERSION = 8.2.1.1030128190`) |
| `patches/toolkit/StructuralSymbolResolver.java` | ~400 lines | Runtime structural search when no bound name matches |
| `patches/toolkit/ReflectionCache.java` | ~120 lines | Memoised reflection lookups |
| `patches/toolkit/ThermalGovernor.java` | ~250 lines | CPU/thermal throttling for long exports |
| `patches/toolkit/DedupBreaker.java`, `similarity/ImageSimilarityEngine.java` | — | Perceptual dedup primitives (L3 groundwork for Library Power) |

### 4.2 Resolution ladder

Obfuscated names change every release. Resolution is a four-step ladder, and each step must fail loudly
into the diagnostics log rather than silently returning `null`:

1. **Patch-time binding** — `toolkitBindingsPatch` scans the DEX being patched, resolves the symbol against
   *that exact APK*, and writes the descriptor into `ToolkitBindings` via `returnEarly`. Highest trust;
   zero runtime reflection.
2. **Static mapping** — `ToolkitMappings` exact version + candidate arrays (`SERVICE_LOCATOR_CLASSES`,
   `TASK_RUNNER_CLASSES`, `ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES`, …).
3. **Structural resolution** — `StructuralSymbolResolver` matches on shape (string constants, field
   references, call graph) instead of names.
4. **Reflection + cache** — `ReflectionCache` for late-bound members; guarded, logged, and downgraded to
   "capability unavailable" instead of a crash.

Anything that reaches step 4 on a supported version is a defect: either add it to `ToolkitMappings` or add
it to the binding patch.

### 4.3 Tooling

| Script | Purpose |
|---|---|
| `scripts/ToolkitAligner.java` | dexlib2 scanner: given a stock APK, discovers and prints the obfuscated symbols; regenerates `ToolkitMappings` |
| `scripts/align-toolkit.sh` | Wrapper: compiles the aligner against cached `smali-dexlib2` + `guava` jars, runs it on a target APK, `--version-only` mode for quick version checks |
| `scripts/verify-bindings.sh` | Runs the built `.mpp` through `morphe-cli` against a set of stock APKs, asserts every `REQUIRED_BINDINGS` line is present, rejects `null` bindings and any `WARNING:`/`ERROR:`/`Exception` line |

`verify-bindings.sh` is the highest-value gate in the repo. It reads `MORPHE_CLI` and `STOCK_APK_DIR` from the environment with repo-relative defaults (`stock_apks/`), runs automatically in CI when a stock APK is mounted, and runs inside the unified Colab E2E harness (`scripts/e2e/colab_e2e.py`) against Google Photos `8.0.0.1011730683` and `8.3.0.1032258758`.

---

## 5. End-to-end patch flow

```
1  Morphe Manager fetches the .mpp (signed zip: classes.dex + patches metadata + extension .mpe payload)
2  User picks Google Photos APK 8.x and the bundle; patcher builds the patch graph from dependsOn()
3  Resource phase        resource patches decode resources.arsc/manifest, apply AMOLED colours,
                         branding name/icon, settings preference XML, diagnostic provider
4  Fingerprint phase     every Fingerprint matches against the target DEX; optional ones return null
5  Binding phase         toolkitBindingsPatch + phenotypeFlagManagerPatch resolve obfuscated symbols
                         and patch them into ToolkitBindings / PhenotypeFlagManager as literal returns
6  Bytecode phase        each sub-patch edits methods (addInstructions, replaceInstruction, returnEarly)
7  Merge phase           extension .mpe DEX + assets (userscript, phenotype XML, fonts) are appended
8  Verify phase          patcher re-checks method references, registers, and unresolved symbols
9  Package+sig           APK rebuilt, zipaligned, signed; package renamed to app.morphe.android.apps.photos
                         unless "Keep official package name" is selected
10 Install               standard or Shizuku install; mount install is declared UNAVAILABLE
11 First run             PhotosApplication.onCreate hook initialises extension statics; HomeActivity hook
                         injects the Morphe Settings card; spoof engine applies the Pixel identity;
                         GmsCore layer binds the account; backup runs at 0 bytes
```

Failure domains map 1:1 onto phases: phase 4/5 failures are version churn, phase 6 failures are register or
verifier errors (a bad `addInstructions` sequence), phase 7 failures are packaging/proguard, phase 10/11
failures are usually signature, package-name, or GmsCore state.

---

## 6. Runtime data flow for the two paths that matter

**Backup.** `HomeActivity` → `PhotosBackupHelper` reads `DeviceSpoofHelper` profile → applies
`ro.product.*` SystemProperties overrides → `ensureStoragePolicy` → upload decision →
`PhotosOnlyBackupFilter` / `TimelineSqlRewriter` shape what the UI shows → `MORPHE_BACKUP` log lines feed
`SessionLogManager` → Diagnostics. Quota truth lives server-side; the UI's "free up space" percentage is
device storage and stays stock.

**Toolkit.** Settings card → `NativeToolkitDialog` → `StorageScanner` enumerates → operation dispatch via
bound builder/task classes → `MediaExport`/`ExportSafety` for any file write → `ThermalGovernor` throttles →
`ToolkitWebViewDialog` is the fallback surface for operations not yet native. A second, optional entry point
(OFF by default) is `AlbumToolkitShortcut`: a hook at the start of `AlbumActivity.onCreate` adds a button to
the album screen's top bar that calls `NativeToolkitDialog.showForAlbum` with the album key read from the
activity's intent; while the switch is off the hook returns after reading one preference. The button is removed while Photos'
single photo / video viewer is open on top of the album (detected by the viewer's own view ids), because the
Toolkit cannot yet be opened on one item or on a selection.

---

## 7. Where each Ultimate section plugs in

All six sections are **new Morphe Settings groups, default OFF, live-toggleable**, inserted into
`MorpheSettingsScreen.createRootView` with the existing `createSectionHeader` / `createCardContainer` /
`createPreferenceItem` / `createSwitchPreferenceItem` helpers. No new patch is required to ship a section's
UI; a new patch is required only when a section needs a bytecode surface that is not already bound.

| Section | Settings insert point | L1 patch surface | L2 home | Binds / consumes | Ships |
|---|---|---|---|---|---|
| **Full-Speed Background Network** | after *Backup & Storage* | `SharedExtensionPatch.kt` (non-exported service + receiver + non-dangerous perms) | `patches/network/` | `FullSpeedNetworkService`, `FullSpeedSchedule`, `ThermalGovernor`, `TrafficStats`, `AlarmManager` (1h/3h Timed Boost + Stop Boost broadcast action) | **v1.0.0 / v1.1.0** |
| **Backup Health & Pipeline Ledger** | after *Network & Transfer Speed* | reuses `PhotosBackupHelper` + `ToolkitBindings` | `patches/backup/health/` | `MORPHE_BACKUP` log buffer, `QuotaLedgerScreen` (read-only Photos SQLite, GmsCore, Doze) | **v1.0.0** (retry `v1.x`) |
| **Storage Rescue** | after *Backup Health* | reuses `Morphe Core` runtime (zero new permissions) | `patches/storage/` | `StorageRescuePlanner`, `StorageRescueManager`, `StorageRescueScreen` (read-only dry-run quota/space planner) | **v1.1.0** (`v1` dry-run; execution `v1.2+`) |
| **Comfort & Cleanup** | after *Storage Rescue* | reuses `PhenotypeFlagManager` | `patches/comfort/` | 7 curated Phenotype declutter flags in `ComfortCleanup` + `ComfortCleanupScreen` | **v1.0.0** (upsells `v1.x`) |
| **Library Power** | after *Timeline & Photos View* | reuses `Morphe Core` runtime (zero new permissions) | `patches/library/` | `LibraryDateParser`, `LibraryPowerManager`, `LibraryPowerScreen` (smart views, directory-cached sidecar/filename date-drift audit, v1 JSON manifest export) | **v1.1.0** (`v1` audit/export; dedup/apply `v1.2+`) |
| **Flag Snapshots & Diff** | inside *Flags & Experiments* | reuses `PhenotypeFlagManager` | `patches/developer/` | `FlagSnapshotCodec`, `FlagSnapshotManager`, `FlagSnapshotScreen` (validated clipboard JSON export/import) | **v1.0.0 / v1.1.0** |
| **Automation** | planned (after *Library Power*) | planned `googlephotos/misc/automation/` | planned `patches/automation/` | media insert observer, toolkit action dispatch, dry-run audit log | planned `v2.x` |

Per-section definition of "plugs in": one settings group, one `Fingerprints.kt` (possibly empty for pure
reuse), one feature body, one spec in `docs/specs/`, one entry in `tests/` proving the off state is stock.
A section with no test for its OFF state is not finished — that is the whole product promise.

---

## 8. Upstream merge policy

`upstream` remote is already configured:

```
origin    github.com/likhsout/google-photonest
upstream  github.com/Akash-Sriram/morphe-google-photos
```

Cadence: **weekly**, plus an out-of-band merge within 48h of an upstream release that fixes a Google Photos
version break.

```
git fetch upstream
git switch -c sync/upstream-$(date +%Y%m%d) upstream/main   # or from dev, see below
git merge --no-ff upstream/main
./gradlew :patches:compileKotlin && sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh
git switch dev && git merge --no-ff sync/upstream-$(date +%Y%m%d)
```

Merge, never rebase, on `dev`/`main`: rebasing published branches destroys the semantic-release tag graph
(and `release.yml` already has to repair git notes for prerelease tags).

Feature isolation, in order of importance:

1. **New files over edits.** Every Ultimate feature lives in its own area package. A merge conflict in
   `MorpheSettingsScreen.java` is expected and cheap; a conflict inside `SpoofFeaturesPatch.kt` means we
   touched upstream logic, which is the failure we are designing against.
2. **Additive settings block.** Insert new sections as contiguous blocks at the documented anchors
   (§3.4). One block per section, `// === gphotos-ultimate: <Section> ===` fences, no reformatting of
   neighbouring code. Re-applying a block after an upstream rewrite is then mechanical.
3. **No shared-file edits without a marker.** If a one-line change to an upstream-owned file is truly
   required, add it as `// GPHU: <reason>` so the weekly diff surfaces it.
4. **Fingerprint additions live in our area directories**, not in upstream `Fingerprints.kt` files. Shadow
   matching beats patching their matcher.
5. **Branding and metadata are ours** (`patches/build.gradle.kts` about block, `README.md`, `LICENSE`,
   `NOTICE.md`); upstream will never conflict there, so keep those edits confined.
6. **Do not fork the engine.** `morphe-patcher` and the Gradle plugin stay version-pinned in
   `gradle/libs.versions.toml` and `local-repo/`; bump them deliberately, not as merge fallout.
7. **Track divergence.** `git log --oneline upstream/main..dev | wc -l` is the divergence metric; if it
   grows for two consecutive weeks without a merge, stop feature work and merge.

Post-merge smoke: rebuild the bundle, run `verify-bindings.sh` against the stable anchor APK at minimum,
and re-check that the four shipped patch names/defaults are unchanged (`patches-list.json` diff).

---

## 9. Supported-version strategy

| Tier | Version | Policy |
|---|---|---|
| Stable anchor | `8.0.0.1011730683` | Never dropped. Every release patches it cleanly with zero warnings. `verify-bindings.sh` must pass on it before any release |
| Experimental | `8.1.0.1020990585` – `8.4.0.1038368332` (incl. `8.3.0.1032258758`) | Best-effort across 8.x targets (`verify-bindings.sh` + 24-pt E2E green on `8.3.0.1032258758`) |
| Unsupported | anything else | Patch is refused by the patcher's compatibility check |

Adding a target is a three-part change, never one: `AppCompatibilities.kt` target list, a fingerprint risk
pass against that APK (`verify-bindings.sh` + `align-toolkit.sh`), and a `feat(compat):` commit so
semantic-release records it. Removing a target is a breaking change to users and needs a release note.

Version numbers are opaque to us; treat "8.2.1" as a label, not an ordering guarantee. Obfuscation churn
between two 8.2.1 builds is normal — `8.2.1.1030128190` → `8.2.1.1030301731` is already in the matrix.

---

## 10. Fingerprint risk per area

Counts are declared `Fingerprint(...)` matchers in the tree today. "Anchor style" is what the matcher keys
on; weaker anchors break more often.

| Area | Files | FPs | Anchor style | Churn risk | First symptom when it breaks |
|---|---|:--:|---|:---:|---|
| **gms** | `googlephotos/misc/gms/` (+ `shared/misc/gms/`) | 22 (+7) | class/method descriptors, package-name and signature constants, protobuf/header hooks | **High** | Account not bound, push dead, `Luvh` verifier error, instant backup failure |
| **flags** | `googlephotos/misc/flags/` | 15 | `SettingsActivityV2.onCreate`, string literals (`photos_settings_internal`), clinit field discovery | **High** | Morphe Settings card missing, flag manager empty, AI/Stories gates wrong |
| **toolkit** | `googlephotos/misc/flags/ToolkitBindingsPatch.kt` + `ToolkitMappings` | dynamic | DEX scan, string constants, candidate arrays, structural | **High** | Toolkit opens but bulk ops no-op; "capability unavailable" in diagnostics |
| **backup** | `googlephotos/misc/backup/` | 12 | `InCameraFolder` setter, backup prefs, creation-save mixins, literal comparisons | **High** | Uploads metered/debited, DCIM folder list empty, creations not exported |
| **features** | `googlephotos/misc/features/` | 5 | `NEXUS_PRELOAD` string, feature enum init, byte-size factory | Medium | Spoof silently inactive; quota debits reappear |
| **models / engine** | `googlephotos/misc/models/`, `engine/` | 2 (engine consumes 7) | `ModelDownloadManager` clinit string, MDD callback format string | Medium | Editor chips stuck at 0 MB, MDD crash loop |
| **bento** | `googlephotos/misc/bento/` | 2 | literal built from resolved `og_ai_tier_label_format` resource ID | Medium | Account menu model build fails, avatar menu blank |
| **theme (AMOLED)** | `googlephotos/misc/theme/` | 0 | colour resource **names** across `values*` variants | Low–Med | Some surfaces grey instead of black; no crash |
| **branding** | `googlephotos/branding/` | 0 | resource + manifest entries | Low | Wrong title/icon only |
| **shared infra** | `shared/misc/{settings,checks,extension,fix}` | 9 | extension descriptor, version getter, preference fragment class | Low | Settings screen fails to inflate; environment check loops |

Mitigation ladder for any `High` row: prefer string/format-string anchors over obfuscated names; wrap
optional surfaces in `methodOrNull` + warning; provide candidate arrays; keep a structural fallback; and add
the surface to `REQUIRED_BINDINGS` **only** once it is stable across three consecutive supported versions.

---

## 11. Debugging map

| Symptom | Look at |
|---|---|
| Patch aborts | patcher log; missing fingerprint in `High` rows above |
| Patch succeeds, app crashes on launch | phase 6 register/verifier error; `adb logcat \| grep -E "AndroidRuntime\|Morphe"` |
| Settings card missing | `PhenotypeFlagManagerPatch` settings-menu clinit discovery, `photos_settings_internal` resource |
| Backup fails silently | `MORPHE_BACKUP` lines in Diagnostics (`SessionLogManager`); `DeviceSpoofHelper` profile state |
| Toolkit action no-ops | `ToolkitBindings` values in the patch log (`verify-bindings.sh` output) |
| Account/push dead | GmsCore package rename, `PhotosBackupHelper.resolveBackupAccount`, GNP/Chrome headers |

---

## 12. Invariants

1. **Stock first.** With everything off, behaviour is stock Photos. Only the spoof engine and the GmsCore
   layer are default-on, and both are invisible plumbing.
2. **No new dangerous/runtime permissions.** The bundle declares only deduplicated standard non-dangerous
   network/foreground permissions (`WAKE_LOCK`, `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`,
   `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`) for the opt-in Full-Speed service; all added
   manifest components (`DiagnosticProvider`, `FullSpeedNetworkService`, `FullSpeedScheduleReceiver`) are
   strictly `exported="false"`. Any feature needing a dangerous permission triggers the stock Android prompt.
3. **No new network endpoints** except documented Google CDNs already used by the app (MDD models, fonts)
   and the flag client that mirrors stock behaviour.
4. **Live settings.** No feature may require a re-patch to enable or disable.
5. **Fail loud, degrade quiet.** Missing optional symbol → no-op + warning + diagnostics line, never a
   crash and never a fake success.
6. **Verifiable claims.** Any user-facing statement about quota or bytes must trace to a computation in
   code, not to a hardcoded string.
