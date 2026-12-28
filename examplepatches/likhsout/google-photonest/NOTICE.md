# NOTICE

Third-party licenses, derivative-work statement, and attribution obligations for
**Google Photonest** (`likhsout/google-photonest`), an unofficial Morphe-compatible patch bundle for Google Photos.

Per-component detail lives in [ATTRIBUTION.md](ATTRIBUTION.md). The license text itself is
[LICENSE](LICENSE).

---

## 1. What this project is — and what it is not

Google Photonest is an independent, **modified** patch bundle. It is not the Morphe project, not
Morphe Google Photos (MGP), not GPhotos Ultimate, and not De-Vanced, and none of those projects has
reviewed or endorsed it. This matters legally, not just editorially: the `morphe-patcher` we link
against ships its own `NOTICE` invoking **GPL-3.0 §7(c)** (no misrepresentation of origin; modified
versions must be marked as different) and **§7(e)** (no trademark rights in the name "Morphe").

How this repository handles that:

- every artifact is labelled as an unofficial derivative of GPhotos Ultimate and MGP, never as either
  of them, and the README, product site and in-app About row say so;
- the bundle is published from its own repository and release channel (`likhsout/google-photonest`);
- the project name does not use the name "Morphe"; Morphe is mentioned only to say which patcher
  the bundle targets;
- **the project name contains the word "Google".** It is used descriptively, to say that the bundle
  patches the Google Photos app, and no trademark right is claimed or implied. The project is not a
  Google product and has no connection to Google Nest. This naming is a known risk: if Google
  objects, the project will be renamed.

No affiliation with Google LLC. "Google", "Google Photos", "Google One", "Pixel", "Android" and
related marks are trademarks of Google LLC, used here only to describe interoperability. GmsCore /
MicroG, Morphe Manager, and Morphe are the products of their respective projects.

---

## 2. Derivative work chain

```
RookieEnough/De-Vanced                      original patching foundation
  └── Akash-Sriram/morphe-google-photos     direct upstream ("MGP")
        └── mjyoke1111/gphotos-ultimate     direct source ("GPhotos Ultimate")
              └── likhsout/google-photonest   this repository — GPL-3.0 derivative
```

- **Fork points:** GPhotos Ultimate forked MGP `main` at bundle version **1.19.0** (marked by commit
  `b925329`, *build: rebrand bundle as GPhotos Ultimate (based on MGP by Akash Sriram)*). This
  repository continues GPhotos Ultimate `main` at **v1.2.2** (commit `be5ea19`). The git history here
  *is* the MGP and GPhotos Ultimate history up to those points; nothing was squashed or re-authored.
- **Inherited as-is:** the patch sources under `patches/src/main/kotlin/app/morphe/patches/`
  (namespace `app.morphe.patches.*`), the runtime extension library under
  `extensions/shared/library/`, the vendored engine in `local-repo/`, and the build/release
  tooling.
- **Contributed by GPhotos Ultimate (mjyoke1111):** the modified-version identity it shipped under,
  the documentation set (`README.md`, `ARCHITECTURE.md`, `docs/specs/`, `PATCHES.md`, `COMMANDS.md`),
  these legal files, the test suites, Toolkit helpers, the release and QA tooling, and the Ultimate
  feature sections (Full-Speed Background Network, Backup Health, Storage Rescue, Library Power,
  Comfort & Cleanup, Flag Snapshots) — the boundary is described in `ARCHITECTURE.md` §8 (upstream
  merge policy: additivity only, upstream-owned files untouchable without a marker).
- **Changed in this repository (likhsout), after `be5ea19`:** project name, repository links and
  this notice; Morphe Settings regrouped into seven categories with search, a Settings / Toolkit /
  Queue switcher and a Storage & Library card (the search bar, switcher and dynamic-colour switch
  restore behaviour MGP v1.20.0 had); a free-text custom package name option on MicroG support (named GmsCore support before v1.9.0); and
  a fix so only the running timed-boost chip is highlighted. Everything else is unchanged upstream
  work. `git log be5ea19..` lists these changes exactly.

Because GPhotos Ultimate is a derivative of MGP, and MGP of De-Vanced, the GPL-3.0 obligations below
reach back to the authors of all three and run forward to anyone who receives this bundle.

---

## 3. License of this repository

**GNU General Public License, version 3.** The complete, verbatim text is in
[LICENSE](LICENSE), reproduced from <https://www.gnu.org/licenses/gpl-3.0.txt>
(SHA-256 `3972dc9744f6499f0f9b2dbf76696f2ae7ad8af9b23dde66d6af86c9dfb36986`, 674 lines).

### Why this repository ships a LICENSE file and upstream does not

MGP's README declares GPL-3.0, but no license text existed anywhere in the inherited upstream history
prior to fork commit `b925329` (`git log b925329 -- LICENSE` is empty),
and that history includes the De-Vanced lineage MGP forked from. A declaration without the text makes
the grant incomplete: GPL-3.0 §4 and §5 condition conveyance of object code and modified source on
**including a copy of the License**. Adding the canonical text is therefore not a license change — it
is the missing step that lets the declared terms actually operate.

### Scope and version

- GPL-3.0 covers the whole distributed work: inherited MGP/De-Vanced patch code, our additions, and
  the combined extension APK that the patcher embeds into Google Photos.
- No upstream repository in this chain publishes terms granting "or later", so this project does not
  assert one. We distribute under **version 3 as reproduced**, and contributions are accepted on the
  same terms. If upstream ever publishes text granting "or later", this notice will be updated rather
  than silently reinterpreted.
- Nothing here is legal advice; it is the factual statement of what this repository contains and
  under what terms it is offered.

---

## 4. MIT-derived material (remains MIT)

One component is **not** GPL: the embedded userscript. MIT and GPL-3.0 are compatible, and the MIT
grant survives combination — recipients receive the GPL-3.0 work as a whole *and* retain MIT rights
in the MIT-covered files.

### 4.1 Embedded userscript — xob0t/Google-Photos-Toolkit

| | |
|---|---|
| File | `extensions/shared/library/src/main/assets/toolkit/google_photos_toolkit.user.js` |
| Origin | <https://github.com/xob0t/Google-Photos-Toolkit> |
| Version | 3.3.0 (per the `==UserScript==` header) |
| Declared license | MIT (`@license MIT` in the file header) |
| How we ship it | verbatim, as an asset loaded into the in-app WebView host |

### 4.2 Toolkit conventions and fixtures

The bridge surface we mirror — menu-command entry points, batch-operation naming, DOM/selector
conventions, and the fixture shapes used when exercising the toolkit — is derived from the same MIT
project. These conventions remain MIT with attribution.

### 4.3 MIT license text (as required by the MIT terms)

```
MIT License

Copyright (c) xob0t

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

The authoritative copyright line for the userscript is the one in the upstream repository and in
the `@author` / `@namespace` header of the shipped file; if upstream states a different holder,
that statement controls and this block will be corrected to match.

---

## 5. What this repository distributes

- the `.mpp` patch bundle, the patch sources, the extension sources, and documentation;
- **not** APKs, and **not** any Google code. A patched Google Photos APK is produced locally by the
  user's Morphe Manager from the user's own installation; this project never hosts one.

Consequences a redistributor must respect: if you publish a **patched APK**, you are conveying object
code built from GPL-3.0 sources and must satisfy GPL-3.0 §6 (corresponding source, or a written offer)
in addition to anything Google's own terms impose on the proprietary app. Publishing the bundle and
sources, as this repository does, keeps that obligation at the source level where it belongs.

---

## 6. Attribution summary

Every project below is credited in full, with role and license, in [ATTRIBUTION.md](ATTRIBUTION.md).
Summary of the chain and the material it contributed:

| Project | Author | Role | License |
|---|---|---|---|
| [De-Vanced](https://github.com/RookieEnough/De-Vanced) | RookieEnough | Original patching foundation (grandparent) | GPL-3.0 as declared upstream (no license text shipped there) |
| [gphotos-ultimate](https://github.com/mjyoke1111/gphotos-ultimate) | mjyoke1111 | Direct source: Ultimate feature sections, tests, docs, legal files, release and QA tooling | GPL-3.0 (license text shipped) |
| [morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos) | Akash Sriram | Upstream of GPhotos Ultimate: Morphe Core, patch sets, extensions | GPL-3.0 as declared upstream (no license text shipped there) |
| [MorpheApp](https://github.com/MorpheApp) | Morphe | Patch engine (`morphe-patcher` 2.0.1), Gradle plugin 2.0.0 | GPL-3.0 (declared in artifact; §7(c)/§7(e) notice inside jar) |
| [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) | xob0t | Embedded userscript v3.3.0, toolkit conventions, fixtures | **MIT** |
| [gpmc](https://github.com/xob0t/gpmc), [gotohp](https://github.com/xob0t/gotohp) | xob0t | API-shape reference for media tooling (no code vendored) | MIT per upstream |
| [GMS-Flags-Reborn](https://github.com/polodarb/GMS-Flags-Reborn) | polodarb | Flag-database and flag-manipulation concepts | See upstream repository |
| [XposedPhotosFIX](https://github.com/RevealedSoulEven/XposedPhotosFIX) | RevealedSoulEven | DCIM decoupling / folder-backup approach | See upstream repository |
| [GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner) | hmy0901 | Library-scanning approach (concept) | See upstream repository |
| [Pixelify-Google-Photos](https://github.com/Baltiapps/Pixelify-Google-Photos) | Baltiapps | Backup-spoofing hook set — **planned**, v3.x crossover | See upstream repository |
| [google-photos-deduper](https://github.com/mtalcott/google-photos-deduper) | mtalcott | Embedding-based dedup — **planned**, v1.x | See upstream repository |
| [GooglePhotosTakeoutHelper](https://github.com/TheLastGimbus/GooglePhotosTakeoutHelper) | TheLastGimbus | Takeout repair — **planned**, v1.x | See upstream repository |
| [google-photos-exif](https://github.com/mattwilson1024/google-photos-exif) | mattwilson1024 | Sidecar/EXIF fixing — **planned**, v1.x | See upstream repository |
| [GooglePhotosMatcher](https://github.com/anderbggo/GooglePhotosMatcher) | anderbggo | Album/media matching — **planned**, v1.x | See upstream repository |
| [google-photos-migrate](https://github.com/garzj/google-photos-migrate) | garzj | Migration manifest — **planned**, v1.x | See upstream repository |

"See upstream repository" marks a project we reference conceptually and have **not** vendored: no
code is copied, so no license obligation attaches to this tree — the credit is given because the
design is theirs. When any such code is actually ported, its license text is added to this file and
its table row is updated in the same change (see ATTRIBUTION.md §"Porting rules").

---

## 7. Corrections

If you hold rights in anything credited here and believe the attribution, license label, or scope is
wrong, open an issue on this repository. Attribution errors are defects and are fixed in the next
release.
