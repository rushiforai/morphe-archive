# Third-Party Notices

KazeXor Patches is licensed under the **GNU General Public License v3.0 or later** ([`LICENSE`](LICENSE)).  
This file preserves required copyright notices, naming restrictions, and third-party license attributions for all upstream code, derivative patches, libraries, and datasets used in the active **18-application** KazeXor Patches bundle.

For the full file-level and patch-level provenance audit, see [`docs/PROVENANCE_AUDIT.md`](docs/PROVENANCE_AUDIT.md), [`docs/LICENSE_COMPLIANCE.md`](docs/LICENSE_COMPLIANCE.md), [`docs/UPSTREAM.md`](docs/UPSTREAM.md), and [`NOTICE`](NOTICE).

---

## 1. Morphe GPL-3.0 §7(c) Project Name Restriction

KazeXor Patches is an independent community patch bundle compatible with Morphe. It is **not** affiliated with, endorsed by, or authored by the Morphe project. Per Morphe's GPL-3.0 §7(c) additional terms (preserved verbatim in [`NOTICE`](NOTICE)):

- The name "Morphe" is used solely in a descriptive compatibility context (e.g., "compatible with Morphe").
- This project uses its own distinct name and branding (**KazeXor Patches**).

KazeXor Patches does **not** impose any KazeXor-specific GPL-3.0 §7(b) or §7(c) additional restrictions on downstream recipients.

---

## 2. Third-Party Libraries, Derivative Components & Datasets

### Liquid-Glass-Android (`MIT License` — Active Derivative)
- **Source:** https://github.com/QWEA0/Liquid-Glass-Android
- **Copyright:** Copyright (c) 2025–2026 pandadog
- **Used in:**
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java`
  - `extensions/messenger/src/main/java/app/zaxor/extension/messenger/liquidglass/MessengerLiquidGlassView.java`
- **License Notice:** The original MIT copyright and permission notice are preserved verbatim in both source files.

### MicroG-RE (`Apache License 2.0`)
- **Source:** https://github.com/MorpheApp/MicroG-RE
- **Used in:** Side-by-side non-root GmsCore compatibility integration across Google Photos, Google Maps, Spotify, and Zalo Drive/Maps backup.

### ClearURLs Rules (`LGPL-3.0`)
- **Source:** https://github.com/ClearURLs/Rules
- **Used in:** Tracking-parameter reference taxonomy across URL sanitizers.

### Unicode CLDR Data (`Unicode License v3`)
- **Source:** https://www.unicode.org/license.txt
- **Copyright:** Copyright © 1991–2026 Unicode, Inc.
- **Used in:** ISO 639 / BCP 47 language, script, and territory metadata for the Patch Settings localization engine (`shared-ui/` and `docs/l10n/`).

### SponsorBlock API (`CC BY-NC-SA 4.0` / `LGPL-3.0`) & LRCLIB.net (`MIT`)
- **Sources:** https://sponsor.ajay.app · https://lrclib.net
- **Used in:** Optional runtime queries in Spotify podcast segment skipping and synced lyrics lookup.

---

## 3. Upstream Open-Source Patch Bundles (`GPL-3.0`)

Portions of KazeXor Patches are derived from or adapted from GPL-3.0 community Morphe and ReVanced patch repositories. Original copyright remains with the respective upstream authors, and all derivative works in this repository are distributed under `GPL-3.0-or-later` with `Modified by https://github.com/k4z3x0r/kazexor-patches` headers in accordance with GPL-3.0 §5(a):

- **Framework:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches`
- **Zalo:** `Nezumi-2711/morphe-patches` (`@cf07fe6f` / `@84c0faae`), `zeldrisho/morphe-patches`, `PATCoder97/morphe-zalo-tp75`, `rustybrozen/anhpan-patches`, `segfawlt/morphe-patches-zalo`, `MrZen287/zensetting-patches`, `mnhqngl/quang-patches`, `ElectroHeavenVN/morphe-patches`, `QWEA0/Liquid-Glass-Android` (MIT)
- **Netflix:** `semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`
- **Google Photos:** `Akash-Sriram/morphe-google-photos` (`@bed01b4c`), `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`
- **Messenger:** `SysAdminDoc/HushMessenger`, `SysAdminDoc/HushFacebook`, `andrewliang25/morphe-patches`, `mnhqngl/quang-patches`, `RookieEnough/De-Vanced`, `QWEA0/Liquid-Glass-Android` (MIT)
- **Google Maps:** `ShindouAris/morphe-patches` (`@c1c222e`)
- **Spotify:** `spicetify/morphe-patches`, `pablobaro/pablobaro-morphe-patches`, `sircoderin/morphe-patches`
- **SoundCloud:** `Allvoid/arsound`, `longthree1/morphe-patches`

Historical attributions for removed applications are preserved in [`NOTICE`](NOTICE) and [`docs/UPSTREAM.md`](docs/UPSTREAM.md).
