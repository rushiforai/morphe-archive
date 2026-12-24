# Master Plan — gphotos-ultimate

> **Historical bootstrap plan (v0.9 → v1.0.0).** For what actually shipped through `v1.1.0` (including Full-Speed v2, Storage Rescue v1 dry-run planner, Library Power v1 smart views/date-drift/manifest, and Flag Snapshots clipboard import/export) and live verification evidence, see **[docs/STATUS.md](STATUS.md)**, **[docs/TESTING.md](TESTING.md)**, and **[README.md](../README.md)**. Any unshipped item below (active Storage Rescue re-encode/delete execution, live Library Power date-apply/cloud-dedup, `Automation`, item-level Backup Health retry, view-hook upsell suppression) remains **planned for `v1.2+` / `v2.x`** and is not claimed as shipped.

Software-factory plan for the `gphotos-ultimate` patch bundle: what we are building, in what order, with
which gates, and what "done" means for v1.0.0.

Companion documents: [ARCHITECTURE.md](../ARCHITECTURE.md) (how the system works), `docs/specs/` (per-feature
specs), `docs/GOOGLE_PHOTOS_KNOWLEDGE.md` (Photos/MicroG internals), `docs/flags/FLAGS_348_CLASSIFICATION.md`
(flag surface), `COMMANDS.md` (runbook).

---

## 1. Mission

Ship the most trustworthy Google Photos patch bundle available: **stock behaviour by default, unlimited
unmetered backup out of the box, and every other capability opt-in and reversible.**

Three commitments define the product more than any feature list:

1. **Stock-first.** Install it and Google Photos behaves exactly like stock. The only default-on components
   are the invisible plumbing that makes unlimited backup work: the backup-identity spoof engine and the
   GmsCore layer.
2. **Reversible.** Every feature is a live Morphe Settings toggle. No re-patch, no data migration, no
   "uninstall to go back".
3. **Honest.** Claims about quota, bytes, and behaviour are computed in code and traceable to a log line.
   No green checkmark in a table for something that is not implemented.

---

## 2. Product definition

### 2.1 Baseline (100% of MGP, kept intact)

Morphe Core (backup identity spoofing with Pixel XL / Pixel 5 / Original Device profiles, DCIM decoupling,
per-folder backup toggles, on-device AI model seeding, Phenotype flag manager with presets, Material 3
Morphe Settings), AMOLED dark theme, GmsCore/MicroG support, custom branding, embedded
Google-Photos-Toolkit userscript, storage and toolkit utilities.

### 2.2 Six Ultimate sections (all opt-in, default OFF)

| Section | Promise | Ships |
|---|---|---|
| **Backup Health** | Failed-backup finder + one-tap retry, verified "0 bytes" quota ledger, backup scheduler, queue priority | v1.0.0 |
| **Storage Rescue** | Quality laddering (download → Storage Saver re-encode → re-upload with EXIF), checksum-verified free-up-space with keep-last-N-days | v1.x |
| **Library Power** | Smart albums / saved searches, embedding-based cloud dedup, in-app date restorer, full-library exporter with Immich/PhotoPrism manifest | v1.x |
| **Comfort & Cleanup** | Kill Google One upsells, print-store ads and nags; control memories categories | v1.0.0 |
| **Automation** | IF-THIS-THEN rules on new media, dry-run first, per-rule rate limits, audit log | v2.x |
| **Developer Mode** | Flag risk labels, flag snapshot/diff, diagnostics, local companion API — default OFF, gated | v2.x |

### 2.3 Non-goals

- No new dangerous/runtime permissions (only deduplicated non-dangerous foreground/network declarations for the opt-in Full-Speed service; all added components are `exported="false"`), no new third-party network endpoints.
- No telemetry, no accounts, no cloud service of our own.
- No root-only features. Non-root (GmsCore/Shizuku) is the supported path; mount installs stay unavailable.
- No client-side attempt to defeat server-side quota or attestation logic beyond the established spoof
  pipeline — if Google's server debits, we surface it truthfully rather than hiding it.

---

## 3. Roadmap

### v1.0.0 — "MGP feature-complete + Backup Health + Comfort & Cleanup"

Deliverables:

1. All four MGP patches at parity with upstream (`Morphe Core`, `AMOLED dark theme`, `GmsCore support`,
   `Custom branding`), same names, same defaults, same 8 supported targets.
2. **Backup Health** settings group: status strip (profile chip · quota · failed count · last run), failed-
   backup list grouped by failure class with retry/skip/open, optional auto-retry (max 2), quota ledger,
   scheduler (Wi-Fi / charging / time window), queue priority (newest / oldest / skip screenshots).
3. **Comfort & Cleanup** settings group: upsell/print-store/nag suppression, memories category control.
4. Repo hygiene: `LICENSE` (GPL-3.0), `NOTICE.md` (full attribution chain), `docs/ARCHITECTURE.md` stub or
   redirect to the root document, `README.md` links resolving, `COMMANDS.md` rebranded and pointed at this
   fork.
5. CI that actually gates: build + tests + verify-bindings + patched-APK smoke.

Exit criteria: §9, all boxes.

### v1.x — "Storage Rescue + Library Power"

- Storage Rescue: dry-run planner reporting reclaimable quota and metadata deltas per step; ladder
  (`original → Storage Saver`), EXIF/date preservation, album/share-URL breakage warning, re-upload path,
  checksum-verified device-space reclaim with keep-last-N-days.
- Library Power: smart albums / saved searches backed by a rule model; embedding-based cloud dedup reusing
  `ImageSimilarityEngine` + `DedupBreaker`; date restorer for Takeout sidecars; library exporter with
  Immich/PhotoPrism manifest.
- Both sections meet the same OFF-state-stock test requirement as v1.0.0.

### v2.x — "Automation + Developer Mode"

- Automation: rule model (trigger on media insert, conditions on folder/type/size/exif, actions archive/
  favourite/album/notify), dry-run against existing library, per-rule rate limits, per-run audit log with
  undo for archive/favourite/album state.
- Developer Mode: risk labels per flag in `PhotoFlagsRegistry`, flag snapshot + diff across app versions,
  extended diagnostics, loopback-only companion API (non-exported provider, token-gated).
- Hard requirement: no automation path may act on the library without a dry-run result available first.

### v3.x — "Pixelify crossover + companion API"

- Pixelify (Baltiapps) hook-set crossover for eligible devices, profile negotiation with the existing spoof
  engine, feature-flag equivalence table.
- Companion API promoted from Developer Mode: documented local endpoints, versioned schemas, migration notes.

---

## 4. Quality gates

Every change passes G1–G3; releases additionally pass G4–G6.

| Gate | Command | Pass criteria |
|---|---|---|
| **G1 compile** | `./gradlew :patches:compileKotlin` | Zero warnings introduced by our change |
| **G2 build** | `./gradlew :patches:buildAndroid generatePatchesList` | `.mpp` produced, `patches-list.json` regenerated, `checkAndroidApi` (AnimalSniffer/D8, minApi 26) green |
| **G3 unit/regression** | `sh tests/security/run.sh && sh tests/fixes/run.sh` | Security regression (trusted-media, redirect resolver, export safety, redaction) and timeline-SQL fix tests pass, including the SQLite end-to-end assertions |
| **G4 verify-bindings** | `./scripts/verify-bindings.sh <mpp> <apk…>` | All `REQUIRED_BINDINGS` present, no `null` bindings, zero `WARNING:`/`ERROR:`/`Exception` lines, minimum the stable anchor `8.0.0.1011730683` |
| **G5 patched-APK smoke** | install patched APK, launch, sign in, back up one photo | Cold start with no crash, Morphe Settings card present, settings persist across restart, one photo backs up at 0 bytes, no new permission prompt |
| **G6 release** | `gh workflow run release.yml -f bump=auto` | semantic-release publishes, git notes repaired, jsDelivr purged, downstream APK build dispatched |

Rules:

- G4 is mandatory for any change touching `High`-risk fingerprint areas (gms, flags, backup, toolkit) — see
  ARCHITECTURE.md §10.
- G5 is mandatory for any change that alters injection points, settings screen structure, or DEX merge
  behaviour. It is currently manual; wiring it into CI is a v1.0.0 deliverable.
- A gate that cannot run (missing APK, missing CLI, missing token) counts as **failed**, not as skipped.

---

## 5. Branch and version strategy

### Branches

| Branch | Channel | Release | Notes |
|---|---|---|---|
| `dev` | prerelease `v1.0.0-dev.N` | automatic on merge (semantic-release, `prerelease: true`) | All feature work lands here |
| `main` | stable `v1.0.0`, `v1.0.1`, … | via `.github/workflows/open_pull_request.yml` (`dev` → `main`) then `release.yml` dispatch | Releases are manual (`workflow_dispatch`), deliberately |
| `sync/upstream-YYYYMMDD` | ephemeral | — | Weekly upstream merge staging branch (ARCHITECTURE.md §8) |

Commit convention: Conventional Commits. Types in use: `feat`, `fix`, `perf`, `refactor`, `revert`,
`build`, `chore`, `docs`, `test`, plus the project-specific `bump` and scope `compat*`.

### What semantic-release actually does here (read before promising a version)

From `.releaserc` `releaseRules`: `feat` → **patch**, `fix` → patch, `perf`/`refactor`/`revert` → patch,
`breaking: true` → **patch**, `type: bump` → **minor**, `scope: compat*` → **minor**, `type: major` →
**major**.

Consequence: features do not bump the minor digit. Minor is reserved for `bump(...)` / `feat(compat):` —
i.e. new Google Photos version support — and major requires an explicit `major:` commit (which is what the
`release.yml` `bump=major` override generates). This is intentional: the bundle version tracks *compatibility
era*, not feature count. Document it in the release notes template so no one assumes otherwise.

### Version baseline (open item, blocks v1.0.0)

`gradle.properties` currently reads `version = 1.19.0`, inherited from upstream, and
`gradle-semantic-release-plugin` reads and writes that file. To make the first stable release `v1.0.0`
rather than `v1.19.x`, the baseline must be reset once, at branch cut, as a deliberate step:

```
# one-time, at v1.0.0 branch cut, main only
sed -i 's/^version = .*/version = 1.0.0/' gradle.properties
```

Then the first `release.yml` dispatch on `main` publishes `v1.0.0`. Reset it *before* the cut, not after, or
the tag graph and CHANGELOG ordering get confusing.

### Artifacts per release

`patches-<version>.mpp` (assets), `patches-bundle.json`, `patches-list.json`, regenerated `README.md` and
`CHANGELOG.md`, attestation (build provenance), jsDelivr purge.

---

## 6. Swarm roles and ownership

One owner per artifact. Overlapping ownership of a document is the fastest way to get two contradicting
truths in one repo.

| Role | Owns | Must not touch |
|---|---|---|
| **Product / README owner** | `README.md`, capability matrix, roadmap table, install copy | Code, specs |
| **Legal & attribution owner** | `LICENSE`, `NOTICE.md`, credits table consistency, bundled-asset licences (MIT userscript) | Feature copy |
| **Spec owner (per section)** | `docs/specs/<section>.md` — problem, user stories, UX rows, settings keys, acceptance | Implementation |
| **Architecture owner** | `ARCHITECTURE.md`, layer contracts, merge policy, fingerprint risk table | Feature specs |
| **Knowledge owner** | `docs/GOOGLE_PHOTOS_KNOWLEDGE.md`, `docs/flags/*` | Build config |
| **Patch owner (per area)** | `patches/src/main/kotlin/.../<area>/` — fingerprints + patch body | Settings UI text, specs |
| **Extension owner (per section)** | `extensions/shared/library/...` classes + settings keys + settings screen block | Fingerprints |
| **QA owner** | `tests/`, `scripts/verify-bindings.sh`, patched-APK smoke script, release checklist | Feature code |
| **Build/CI owner** | `.github/workflows/*`, `.releaserc`, `gradle/*`, `scripts/*` portability | Product copy |
| **Release manager** | version baseline, branch cut, tag graph, release notes | — |

Handoff rule: a section is transferred to QA only when spec + settings keys + fingerprint file + OFF-state
test exist. A doc change that contradicts `patches-list.json` (patch names, defaults, supported versions) is
a defect in the doc, not in the code.

---

## 7. Risk register

| ID | Risk | Impact | Likelihood | Mitigation | Owner |
|---|---|:---:|:---:|---|---|
| **R1** | **Google Photos version churn** — obfuscation change breaks `High`-risk fingerprints (gms 22, flags 15, backup 12) | Bundle fails to patch or silently degrades on new releases | High | Stable anchor never dropped; optional fingerprints degrade with warnings; weekly `align-toolkit.sh` + `verify-bindings.sh` sweep; new targets land as `feat(compat):` | Patch owners |
| **R2** | **APK acquisition** — stock APKs are not redistributable and the verify-bindings path is hardcoded to a developer machine (`/home/akashsriram/Projects/Morphe/...`) | G4 cannot run in CI; releases carry unverified bindings | High | Env-var + repo-relative fallbacks, local `stock_apks/` cache (gitignored), document the exact expected filename pattern, fail loudly when absent | QA / CI owner |
| **R3** | **GmsCore matrix** — MicroG forks differ in account APIs, push routing, font provider | Account not bound, push dead, fonts broken; reports confuse it with a patch bug | High | Support matrix doc (MicroG-RE version → behaviour), diagnostics surface GMS state, never claim GMS parity beyond tested combos | Extension owner (gms) |
| **R4** | **Upstream divergence** — weekly merges accumulate conflicts in shared files | Merge pain, stale features, accidental rewrite of upstream logic | Medium | Feature isolation rules (ARCHITECTURE.md §8), divergence metric, merge before feature work when the metric grows two weeks running | Architecture owner |
| **R5** | **Inherited upstream automation** — `release.yml` dispatches the APK build to `Akash-Sriram/GooglePhotos-Patched` using secret `GPR_KEY` | Release fails or, worse, silently triggers a build in a repo we do not control | Medium | Repoint to our own builder or remove the step; treat a missing secret as a hard failure with an actionable message | Build/CI owner |
| **R6** | **Version baseline mismatch** — `1.19.0` inherited vs promised `v1.0.0` | First "stable" release is `1.19.x`; roadmap communications wrong | High | One-time reset at branch cut (§5), recorded in the release checklist | Release manager |
| **R7** | **Promise drift in copy** — README capability matrix marks Storage Rescue / Library Power / Automation ✅ while they ship in v1.x/v2.x; AMOLED is default-ON while the stock-first promise implies only spoof+gms are on | Users distrust the matrix; the single strongest product claim loses credibility | High | Matrix uses shipping state, not intent ("v1.x" cells); decide the AMOLED default (open item O1) and align README, `patches-list.json`, and this plan | Product owner |
| **R8** | **GPL-3.0 compliance gap** — README links `LICENSE`, `NOTICE.md`, `docs/ARCHITECTURE.md`; none exist yet; a MIT userscript (`google_photos_toolkit.user.js`) ships inside | Distribution without licence = compliance defect and a fair criticism vector | High | Publish `LICENSE` + `NOTICE.md` with the full attribution chain before the first stable release; verify links in CI (link checker) | Legal owner |
| **R9** | **Test gap on the patched artifact** — CI builds an `.mpp` and unit-tests helpers, but never patches a real APK and runs it | Regressions reach users; gates G4/G5 are manual and therefore skipped under time pressure | High | Move G4 into CI with a cached stock APK; script G5 as `scripts/smoke-patched-apk.sh` (install → launch → assert no `FATAL EXCEPTION` → toggle a setting) | QA owner |
| **R10** | **Monolith maintenance** — `NativeToolkitDialog.java` 8.4k lines, `StorageScanner.java` 5.8k, `MorpheSettingsScreen.java` 1.1k growing per section | Every new section edits a giant file; merge conflicts and review fatigue | Medium | Sections land as contiguous fenced blocks with one helper call each; extract a section builder interface before the third new section; no reformatting of neighbours | Extension owners |
| **R11** | **Build reproducibility** — depends on GitHub Packages auth for the Morphe registry and on `local-repo/` vendored jars | Contributor builds fail without a token; silent version drift in vendored deps | Medium | Keep `local-repo/` authoritative and pinned, document the token requirement in `COMMANDS.md`, verify a clean clone build weekly | Build/CI owner |
| **R12** | **Automation blast radius** (v2.x) | A misfiring rule damages a library at machine speed | Medium (low now, high at v2) | Dry-run mandatory, rate limits, audit log, undo of archive/favourite/album state, master switch default OFF | Spec + extension owner |

---

## 8. Open decisions

| ID | Decision | Options | Recommendation |
|---|---|---|---|
| **O1** | AMOLED dark theme default | (a) keep `true` (matches upstream + current README table) · (b) flip to `false` (matches the stock-first promise) | (b) for v1.0.0, with README updated in the same PR — a pure styling change that contradicts the headline promise is not worth the trust cost |
| **O2** | Release trigger | (a) manual `workflow_dispatch` only (current) · (b) auto-release on `main` merge | (a) until G4/G5 are automated; then (b) for `main` only |
| **O3** | Downstream APK build (R5) | (a) repoint to our builder · (b) remove the dispatch step and document manual patching | (a) once we have a builder repo; (b) meanwhile |
| **O4** | Version baseline reset (R6) | (a) reset to `1.0.0` at v1.0.0 cut · (b) continue upstream numbering | (a) — the roadmap, README, and release notes all assume it |

---

## 9. Definition of done — v1.0.0

Product

- [ ] Four patches ship with MGP-identical names, defaults, and 8 supported targets; `patches-list.json` diff
      against upstream shows only the `about` block and description text.
- [ ] Backup Health complete: status strip, failed list with retry/skip/open, optional auto-retry, quota
      ledger, scheduler, queue priority — every row functional, no dead toggles.
- [ ] Comfort & Cleanup complete: upsell/print-store/nag suppression and memories category control.
- [ ] Every Ultimate section defaults OFF; with all sections off, a diff of user-visible behaviour against
      stock is empty apart from the spoof engine and GmsCore layer.
- [ ] Settings persist across process death and app update; import/export covers the new keys.

Correctness and safety

- [ ] G1–G3 green on `dev` and `main`.
- [ ] G4 green on the stable anchor `8.0.0.1011730683` plus at least two experimental targets.
- [ ] G5 recorded as a written smoke run (device model, Android version, GmsCore build, Photos version,
      result per step).
- [ ] OFF-state tests exist for every new section (`tests/` proves stock behaviour when disabled).
- [ ] No new dangerous/runtime permissions in the patched manifest; all added manifest components remain `exported="false"`.

Docs and compliance

- [ ] `LICENSE` (GPL-3.0) and `NOTICE.md` present, with the full attribution chain: De-Vanced, MGP, xob0t
      (Toolkit/gpmc/gotohp, MIT), Baltiapps, mtalcott, TheLastGimbus, mattwilson1024, anderbggo, garzj,
      hmy0901, polodarb, RevealedSoulEven, MorpheApp.
- [ ] `ARCHITECTURE.md` published and reachable from the README link it advertises.
- [ ] README capability matrix reflects shipping state; roadmap table matches this plan.
- [ ] `docs/specs/` covers all six sections; `COMMANDS.md` rebranded to this fork and free of upstream paths.
- [ ] No personal email address anywhere in the tree, commit metadata, or generated files.

Release

- [ ] Version baseline reset (§5), first stable tag `v1.0.0`, CHANGELOG generated, attestation attached.
- [ ] Release notes state what is stock, what is default-on, and which sections are still roadmap.
- [ ] `dev` remains the prerelease channel and is ahead of `main` only by unreleased work.
