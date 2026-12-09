# Third-Party Notices — Instagram X0R (`com.instagram.android`)

Instagram X0R is part of **KazeXor Patches**, licensed under the **GNU General Public License v3.0** ([`LICENSE`](../../LICENSE)), and comes with **ABSOLUTELY NO WARRANTY**. Corresponding Source is available at <https://github.com/K4Z3X0R/kazexor-patches>.

## Morphe GPL-3.0 §7(c) Branding Notice

KazeXor Patches is an independent community patch suite **compatible with Morphe** (<https://morphe.software>). It is not affiliated with, endorsed by, or authored by the Morphe project or Meta Platforms, Inc.

## Open-Source Community Attributions

Instagram X0R's clean-room architecture was informed by public research across the following open-source projects:

| Project / Authors | License | Scope of Research / Attribution |
|---|---|---|
| **Morphe Patcher** (`MorpheApp`) | GPL-3.0 | Morphe Patcher 2.7 API, universal `Disable Play Store auto-updates`, share-link sanitization, and display refresh rate concepts |
| **HushGram** (`SysAdminDoc/HushGram`) | GPL-3.0 | Structural Media/Reel download menus, DM local seen reconciliation, `BasePrismColors` AMOLED, Compose caption draft fix, passive follower tracking, Wave J `KeepStoriesPlayingOnZoom`/`StoryNameRoom`, and Wave 4 parity (`TranslatedStart`, `VideoTexture`, `PreferVp9`, `HideGalleryLocations`, `GhostBlendVisits`, `RemoveBottomSpace`, `SkipCollectionsTray`, `KeepHomeScrollPlace`) research |
| **Crimera Piko & Piko-IG-Lite** | GPL-3.0 | Tigon network gating, `FeedItem` JSON parser filtering, QuickPromotion suppression, and share-link cleaning concepts |
| **Oxbow / Feurstagram** | GPL-3.0 | Ghost Mode, distraction-free tab filtering, and Reels pager controls research |
| **Proteus & Brosssh** | GPL-3.0 | Feed/Explore decluttering and notification grouping research |
| **Southstar21, Wagg13Patch, Kveld9, Foxxo, Brandonp2412, Prophet1218-iris, Warleysr, Dudek, Zerobun0, Giaaaacomo, Dan1el, M3-Redesign** | GPL-3.0 | Signature coexistence, custom sharing domains, SDR display, and UI decluttering concepts |
| **AhmedYarub Morphe Patches** (`ahmedyarub/morphe-patches`, `@779ea8c`) | GPL-3.0 | Overflow menu customization and Reels quick Not-Interested topic filter concepts |
| **SatanMerde D-moniakPatches** (`SatanMerde/D-moniakPatches`, `@cbb9fb6`) | GPL-3.0 | Wave M/T Reels & Feed declutter cross-verification research |
| **AAK1767 SaveInstants** | GPL-3.0 | QuickSnap (`Instants`) structural capture research |
| **Sayan201 Jellyfinsta-Morphe** (`Sayan201/jellyfinsta-morphe`) | GPL-3.0 | Android 12+ `com.google.iid.TOKEN_REQUEST` `PendingIntent.FLAG_IMMUTABLE` notification registration crash fix (`c99c8b7`, Dec 2026) |
| **Instafel** (`mamiiblt`) | MIT | Public MobileConfig `params_map.txt` documentation research (no code copied; zero hardcoded MobileConfig IDs shipped) |

## Excluded Sources (License / Hygiene Gate)

- `rex-ig-lite`: Excluded due to stripped GPL-3.0 §7(b) notices and non-functional stub blocks.
- `hemk651-meta`: Excluded due to missing root `LICENSE`.
- Closed-source / obfuscated Instagram mods (Instander, MyInsta, AeroInsta, Honista, InstaPrime, InstaFlow): Strictly excluded — zero code, binaries, or proprietary resources reused.
