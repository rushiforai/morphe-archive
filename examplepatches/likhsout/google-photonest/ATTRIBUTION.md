# ATTRIBUTION

Component-level provenance for **Google Photonest** (`likhsout/google-photonest`). Companion to [NOTICE.md](NOTICE.md) (derivative-work
statement, MIT text, distribution rules) and [LICENSE](LICENSE) (GPL-3.0).

This file answers one question per row: **what is in this tree, where did it come from, under what
license, and what exactly do we use it for.**

---

## Status legend

| Status | Meaning |
|---|---|
| **in-tree** | Files are present in this repository and ship in the bundle. |
| **vendored binary** | Pinned artifact under `local-repo/` or resolved by Gradle; unmodified. |
| **referenced** | No code copied; we credit the design we followed. No license obligation attaches to our code, the credit is still owed. |
| **planned (not yet included)** | Named on the roadmap; nothing in this tree derives from it yet. |

Where a license could be checked directly, the check is named (§ "How each claim was verified").
Where a project publishes no license text, the row says so instead of guessing.

---

## A. Shipped components

| Component | Source project | License | What we use / where it lives |
|---|---|---|---|
| **Patch engine** — `app.morphe:morphe-patcher` 2.0.1 | [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher) | **GPL-3.0**, declared in the artifact POM; jar carries `LICENSE` + `NOTICE` (GPL §7(c) origin clause, §7(e) no-trademark clause) | DEX/bytecode patching, resource patching, APK signing. Pinned, unmodified, `local-repo/app/morphe/morphe-patcher/2.0.1/`. Version ref: `gradle/libs.versions.toml`. |
| **Patches Gradle plugin** — `app.morphe.patches` 2.0.0 | MorpheApp toolchain (patches template) | GPL-3.0 with the rest of the Morphe toolchain (published artifact metadata declares no license block) | Build integration, extension packaging, bundle manifest generation. Applied in `settings.gradle.kts`. |
| **Ultimate feature sections, tests, docs and tooling** | [mjyoke1111/gphotos-ultimate](https://github.com/mjyoke1111/gphotos-ultimate) (GPhotos Ultimate), taken at `v1.2.2` | **GPL-3.0** (license text shipped in that repository) | `extensions/.../patches/{network,backup/health,storage,library,comfort,developer}/`, `patches/.../misc/extras/`, `tests/`, `docs/`, `scripts/`, `e2e-cloud/`, `.github/`, and these legal files. Used as-is except for the changes listed in NOTICE §2. |
| **Patch sets — Morphe Core / AMOLED / GmsCore support / Custom branding** | [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos) (MGP) | **GPL-3.0** as declared in MGP's README (MGP ships no license text; see NOTICE §3) | The four patches this bundle ships: `googlephotos/misc/features/` (identity + feature spoofing), `googlephotos/misc/theme/AmoledDarkThemePatch.kt`, `googlephotos/misc/gms/` (GmsCore layer, avatars, dynamic links, Play Store blocker, device-compliance), `googlephotos/branding/CustomBrandingPatch.kt`. |
| **Morphe Settings + preference framework** | MGP ← [De-Vanced](https://github.com/RookieEnough/De-Vanced) | GPL-3.0 (inherited) | `patches/.../shared/misc/settings/` (preference patching), `extensions/.../settings/` (Material 3 screen, `Setting<T>` runtime, colour picker, import/export, log buffer). This is the surface every Ultimate section extends. |
| **Runtime extension library** | MGP ← De-Vanced | GPL-3.0 (inherited) | `extensions/shared/library/`: `PhenotypeFlagManager`, `PhotosModelSeeder`, `LocalCreationDownloader`, `CdnAssetDownloader`, `ByteTrieSearch`/`StringTrieSearch`, `Utils`, dialogs. |
| **Shared cross-app patch layer** | MGP ← De-Vanced | GPL-3.0 (inherited) | `patches/.../shared/` and `patches/.../all/`: extension injection, resource mapping, GMS support, environment checks, proto fix, `HexPatchBuilder`, `TransformInstructionsPatch`. Treated as upstream-owned (ARCHITECTURE §8). |
| **Embedded userscript — Google-Photos-Toolkit v3.3.0** | [xob0t/Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) | **MIT** (`@license MIT` in the file header; full text in NOTICE §4.3) | `extensions/shared/library/src/main/assets/toolkit/google_photos_toolkit.user.js` — ~4.0k lines, shipped verbatim, loaded by the WebView toolkit host. MIT covers this file; it stays MIT inside the GPL-3.0 bundle. |
| **Toolkit conventions and fixtures** | xob0t/Google-Photos-Toolkit | **MIT** | Bridge and operation conventions the native toolkit mirrors: menu-command entry points, batch-op naming, selector/DOM expectations, fixture shapes used when exercising the toolkit paths. |
| **Toolkit symbol-alignment concept** | MGP | GPL-3.0 (inherited) | The patch-time binding ladder (`ToolkitBindingsPatch` → `scripts/ToolkitAligner.java` → static mappings → structural resolver → reflection cache, ARCHITECTURE §4.2). Obfuscated-name binding is MGP's design; our changes stay inside our own area directories. |
| **Flag database concepts and assets** | [polodarb/GMS-Flags-Reborn](https://github.com/polodarb/GMS-Flags-Reborn) (concepts, flag taxonomy) + MGP (shipped assets) | GMS-Flags-Reborn: see upstream repository (not vendored). Assets: GPL-3.0 via MGP | Curated preset registry and `assets/phenotype/*.xml` snapshots consumed by `PhenotypeFlagManager`. The classification vocabulary in `docs/flags/FLAGS_348_CLASSIFICATION.md` follows the flag-manager tradition GMS-Flags-Reborn popularised. |
| **DCIM decoupling / per-folder backup** | [RevealedSoulEven/XposedPhotosFIX](https://github.com/RevealedSoulEven/XposedPhotosFIX) (approach) + MGP (code) | XposedPhotosFIX: see upstream repository (not vendored). Our patch code: GPL-3.0 | `googlephotos/misc/backup/DCIMAndBackupControlPatch.kt`: decoupling backup state from account presence, per-device-folder toggles, timeline folder filtering. |
| **Library-scanning approach** | [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner) | See upstream repository (not vendored) | Concept only: local + cloud enumeration and size accounting in the storage/toolkit utilities. |
| **Media API shape (gpmc, gotohp)** | [xob0t/gpmc](https://github.com/xob0t/gpmc), [xob0t/gotohp](https://github.com/xob0t/gotohp) | MIT per upstream (not vendored) | Reference for request/response shape and media-operation semantics in the toolkit and export paths. No upstream code is copied; if that changes, the MIT notice travels with it. |

---

## B. Planned ports — nothing in this tree yet

| Component | Source project | Status | Intended use |
|---|---|---|---|
| **Pixelify crossover hook set** | [Baltiapps/Pixelify-Google-Photos](https://github.com/Baltiapps/Pixelify-Google-Photos) | **planned (not yet included)** — v3.x | Alternative backup-spoofing hook set, evaluated against our Pixel XL / Pixel 5 / Original Device profiles before any code is adopted. |
| **Embedding-based cloud dedup** | [mtalcott/google-photos-deduper](https://github.com/mtalcott/google-photos-deduper) | **planned (not yet included)** — v1.x, Library Power | Dedup strategy for the Library Power section. Local perceptual primitives already exist (`DedupBreaker`, `ImageSimilarityEngine`) as L3 groundwork only. |
| **Takeout date/sidecar restore** | [TheLastGimbus/GooglePhotosTakeoutHelper](https://github.com/TheLastGimbus/GooglePhotosTakeoutHelper) | **planned (not yet included)** — v1.x, Library Power | In-app date restorer for Takeout-style sidecar metadata. |
| **EXIF repair semantics** | [mattwilson1024/google-photos-exif](https://github.com/mattwilson1024/google-photos-exif) | **planned (not yet included)** — v1.x | Rules for recovering capture time from filenames and sidecars during Storage Rescue re-uploads. |
| **Album/media matching** | [anderbggo/GooglePhotosMatcher](https://github.com/anderbggo/GooglePhotosMatcher) | **planned (not yet included)** — v1.x | Matching downloaded media back to their albums. |
| **Migration manifest** | [garzj/google-photos-migrate](https://github.com/garzj/google-photos-migrate) | **planned (not yet included)** — v1.x | Immich/PhotoPrism export manifest format for the library exporter. |
| **Companion/local API** | — (our own) | **planned (not yet included)** — v2.x | Loopback-only developer-mode API. No third-party code involved. |

Planned rows exist so the credit is on record before adoption, not after. No row may move from
§B to §A without its license text being added to NOTICE.md in the same change.

---

## C. Provenance notes

**Repository identity.** This tree is `likhsout/google-photonest`. It continues
`mjyoke1111/gphotos-ultimate` `main` at v1.2.2 (commit `be5ea19`), which forked MGP `main` at bundle
version 1.19.0 (inherited history; fork marked by commit `b925329`). In the tables below, "we", "our"
and "this bundle" in rows inherited from GPhotos Ultimate describe work done there. Upstream merge policy and the ownership boundary — which files are
ours, which are upstream-owned — are specified in `ARCHITECTURE.md` §8, so provenance claims here can
be audited against a written rule instead of a recollection.

**Ancestry.** GPhotos Ultimate is a derivative of MGP, and MGP of De-Vanced. GPL-3.0 obligations from
all three flow to recipients of this bundle; credit to mjyoke1111, Akash Sriram and RookieEnough is a
licence condition, not a courtesy.

**Engine modification.** `morphe-patcher` and the Gradle plugin are pinned and unmodified. We never
fork the engine (ARCHITECTURE §8, rule 6); the engine's §7(c)/§7(e) notice is honoured by keeping this
bundle's identity distinct, as described in NOTICE §1.

**Dependency inventory is out of scope here.** Transitive build dependencies (smali, guava, protobuf,
okhttp, gson, Kotlin runtime, Bouncy Castle, apksig) are consumed as published artifacts under their
own licenses. This file tracks *logic* provenance — code we inherited, ported, or adapted. A full SBOM
is a separate artifact and is not claimed by this document.

---

## D. How each claim was verified

| Claim | Check |
|---|---|
| `morphe-patcher` 2.0.1 is GPL-3.0 | `local-repo/app/morphe/morphe-patcher/2.0.1/morphe-patcher-2.0.1.pom` (`<licenses>` block) |
| Engine carries a §7(c)/§7(e) notice | `unzip -p …/morphe-patcher-2.0.1.jar NOTICE` |
| Engine jar bundles the GPL text (35149 bytes) | `unzip -l …/morphe-patcher-2.0.1.jar \| grep -i license` |
| Userscript is MIT, v3.3.0, author xob0t | `==UserScript==` header of `…/assets/toolkit/google_photos_toolkit.user.js` (`@license MIT`, `@author xob0t`, `@version 3.3.0`) |
| Userscript ships verbatim | only one commit ever touched the asset (`04d6868`, inherited from upstream history); no local modification in this tree, header intact |
| MGP declares GPL-3.0 without shipping text | MGP README license section; `git log b925329 -- LICENSE` (inherited upstream history prior to fork) is empty |
| Shipped patch set is Morphe Core / AMOLED / GmsCore / Custom branding | `patches-bundle.json`, `PATCHES.md`, `README.md` supported-versions table |
| No code from referenced-only projects | tree search for their identifiers (`gpmc`, `gotohp`, `Pixelify`, `deduper`, Takeout helpers, GMS-Flags, XposedPhotosFIX) returns documentation references only |

---

## E. Porting rules

1. **Adding a port** requires three edits in one change: the source files with original copyright
   headers intact, the license text in NOTICE.md if it is not already there, and a §A row here.
2. **Never strip a header.** If a file arrives without one, add the upstream project, author, and
   license as a header comment before touching the logic.
3. **MIT stays MIT.** MIT-derived files keep their notice even though the bundle is GPL-3.0; the
   combined work is GPL-3.0 and recipients keep their MIT rights.
4. **Planned is not shipped.** A §B row must not be described in README or release notes as a
   capability; roadmap language only.
5. **Attribution errors are defects.** Wrong license label, missing credit, or an overclaimed role is
   fixed in the next release, not deferred.
