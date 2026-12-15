# Third-Party Notices

KazeXor Patches is licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)).  
This file preserves required copyright notices, trademark/naming restrictions, and third-party license attributions for all software, patch derivations, and datasets used in the active **8-application** KazeXor Patches bundle (**Messenger**, **Netflix**, **Locket Widget**, **Zalo**, **Google Maps**, **Spotify**, **Google Photos**, and **Instagram** — **463** modular patches).

For the full repository-by-repository attribution table with direct URLs and technical modification notes, see [`docs/UPSTREAM.md`](docs/UPSTREAM.md) and [`NOTICE`](NOTICE).

---

## 1. Morphe GPL-3.0 §7(c) Project Name Restriction

KazeXor Patches is an independent community patch bundle compatible with Morphe. It is **not** affiliated with, endorsed by, or authored by the Morphe project. Per Morphe's GPL-3.0 §7(c) additional terms (preserved in full in [`NOTICE`](NOTICE)):

- The name "Morphe" is used solely in a descriptive compatibility context (e.g., "compatible with Morphe").
- This project uses its own distinct name and branding (**KazeXor Patches**).

---

## 2. Third-Party Libraries & Embedded Datasets (Active 8-App Bundle)

### Legacy Native Tamper Shim (`libnfkill.so` — `GNU GPL-3.0`, Historical Reference — Replaced)
- **Source:** https://github.com/semicoloncolonel/mobile-morphe-patches
- **Status:** Permanently replaced in active code by KazeXor's clean-room W^X 16 KB BTI/PAC AArch64 engine `libkxguard.so` (source in `native/kxguard/`, reproducible builder `native/kxguard/build_kxguard.py`). Retained here for Git history transparency.

### Liquid-Glass-Android (`MIT License` — Historical Reference, Replaced)
- **Source:** https://github.com/QWEA0/Liquid-Glass-Android
- **Copyright:** Copyright (c) 2025–2026 pandadog
- **Status:** Replaced in active code by KazeXor's clean-room `PrismBackdropSampler`, `PrismOpticsRenderer` (`KAZEXOR_PRISM_AGSL`), and `FrostedGlassSurface` modules. Retained here for Git history transparency.

### ClearURLs Rules (`LGPL-3.0`)
- **Source:** https://github.com/ClearURLs/Rules
- **Used in:** Tracking-parameter reference taxonomy across clean-room URL sanitizers.

### MicroG-RE (`Apache License 2.0`)
- **Source:** https://github.com/MorpheApp/MicroG-RE
- **Used in:** Side-by-side non-root GmsCore compatibility integration across Google Photos, Google Maps, and Zalo Drive/Maps backup.

### Unicode CLDR Data (`Unicode License v3`)
- **Source:** https://www.unicode.org/license.txt
- **Copyright:** Copyright © 1991–2026 Unicode, Inc.
- **Used in:** ISO 639 / BCP 47 language, script, and territory metadata for the 222-language Patch Settings localization engine (`shared-ui/` and `docs/l10n/`).

---

## 3. Upstream Open-Source Patch Bundles (`GPL-3.0` — Active 8 Apps)

Portions of KazeXor Patches were historically inspired by or adapted from GPL-3.0 community Morphe patch bundles (Google Maps, Spotify, Messenger, and Instagram were architected 100% clean-room from scratch). Copyright remains with the respective upstream authors, and all derivative works in this repository are distributed under GPL-3.0 in compliance with GPL-3.0 §5 and §7(b)/(c)/(e):

- **Framework:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches`
- **Messenger:** 100% clean-room KazeXor architecture (`111` patches; zero copied upstream code; legacy removed Messenger suite attributions preserved in `NOTICE`)
- **Spotify:** 100% clean-room KazeXor architecture (`40` patches; zero copied upstream code; legacy removed Spotify suite attributions preserved in `NOTICE`)
- **Instagram:** 100% clean-room KazeXor architecture (`31` patches; zero copied upstream code; legacy removed Instagram suite attributions preserved in `NOTICE`)
- **Google Maps:** 100% clean-room KazeXor architecture (`48` patches; zero copied upstream code; legacy removed Maps suite attributions preserved in `NOTICE`)
- **Zalo:** `Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, `PATCoder97/morphe-zalo-tp75`, `rustybrozen/anhpan-patches`, `segfawlt/morphe-patches-zalo`, `MrZen287/zensetting-patches`, `mnhqngl/quang-patches`, `ElectroHeavenVN/morphe-patches`
- **Locket Widget:** 100% clean-room KazeXor architecture (`65` patches; zero copied upstream code; Morphe Patcher framework & `RyuuseiAkira/locket-patches` historical HBC reference)
- **Netflix:** `semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`
- **Google Photos:** `Akash-Sriram/morphe-patches`, `Akash-Sriram/morphe-google-photos`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`

Historical attributions for the 45 applications permanently removed across `v1.93.0`, `v1.95.0`, and `v1.96.0` are preserved in [`NOTICE`](NOTICE) and [`docs/UPSTREAM.md`](docs/UPSTREAM.md#4-historical-attributions-removed-applications).
