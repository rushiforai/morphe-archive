# Instagram X0R — Upstream Ecosystem Research & Architecture Audit

- **Target Application**: Instagram (`com.instagram.android`)
- **Verified Official Stable Baseline**: `457.0.0.55.73` (`versionCode=386314341`, `minSdk=28`, `targetSdk=37`, `arm64-v8a` Meta-signed `.xapk`, SHA-256 `2B6654E7D42779742A5A203F477A5790F5B2ED40B0C49474685000E8F9DC5BD1`)
- **Meta Official Signing Certificates (Verified via `apksigner verify --print-certs`)**:
  - Rotated (2025–2026): `3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014` (`CN=Meta Platforms Inc., OU=Meta Mobile, O=Meta Platforms Inc.`)
  - Legacy: `5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305`

## 1. Audited Open-Source Ecosystem (22 Repositories, 347 Unique Candidate Patches)

| # | Repository | License | Patch Count | Key Architectural Takeaways | Reuse Policy |
|---|---|---|---|---|---|
| 1 | `HushGram` (Morphe Instagram flagship) | GPL-3.0 | 216 | Comprehensive feature surface, MediaOptions/ReelOptions download seams, DM seen reconciliation, `BasePrismColors` AMOLED, `PreservePostCaption`, `PassiveFollowerTracker` | Concepts & structural strategies adapted; 7 critical architectural weaknesses fixed in KazeXor |
| 2 | `Crimera/piko` | GPL-3.0 | 72 | Clean Tigon network filter, FeedItem JSON key replacement, QuickPromotion/netego pruning, share-link sanitizer | Ideas & structural patterns adapted cleanly |
| 3 | `Piko-IG-Lite` | GPL-3.0 | 6 | Lightweight feed/ad suppression concepts | Research reference |
| 4 | `Oxbow / Feurstagram` | GPL-3.0 | 21 | Ghost stories/DM, distraction-free tab filtering, Reels pager blocking | Ideas adapted cleanly |
| 5 | `Proteus` | GPL-3.0 | 23 | Modular privacy & declutter seams | Research reference |
| 6 | `Brosssh` | GPL-3.0 | 18 | Distraction-free Home/Explore/Reels, notification grouping | Ideas adapted cleanly |
| 7 | `Southstar21` | GPL-3.0 | 10 | Signature coexistence, share domain rewrites | Research reference |
| 8 | `Wagg13Patch` | GPL-3.0 | 4 | Custom sharing domain & privacy tweaks | Research reference |
| 9 | `Kveld9` | GPL-3.0 | 3 | Feed declutter & UI polish | Research reference |
| 10 | `Foxxo` | GPL-3.0 | 3 | Feed/Reels declutter | Research reference |
| 11 | `Brandonp2412` | GPL-3.0 | 3 | Quick-toggle UX & privacy ideas | Research reference |
| 12 | `Prophet1218-iris` | GPL-3.0 | 2 | Meta coexistence & trust recovery research | Research reference |
| 13 | `Warleysr` | GPL-3.0 | 2 | Link sanitization & privacy | Research reference |
| 14 | `AAK1767-SaveInstants` | GPL-3.0 | 1 | `QuickSnapCameraViewModel` / QuickSnap item structural capture | Ideas adapted cleanly |
| 15 | `Dudek`, `Zerobun0`, `Giaaaacomo`, `Dan1el`, `M3-Redesign` | GPL-3.0 | 5 | Notification grouping, SDR display, AMOLED/Material tweaks | Research reference |
| 16 | `Instafel` (`mamiiblt`) | MIT | Tooling | `assets/params_map.txt` (v2) MobileConfig schema documentation | Research-only reference (no MobileConfig IDs hardcoded) |
| 17 | `rex-ig-lite` | **Tainted / Excluded** | — | Stripped GPL-3.0 §7b notices & empty stub `execute {}` blocks | **Strictly excluded** |
| 18 | `hemk651-meta` | **Missing Root LICENSE** | — | No root license file present | **Strictly excluded** |

## 2. Seven Upstream Weaknesses Explicitly Solved in Instagram X0R

1. **Zero Hardcoded `LX/*` Obfuscated Class Pins**: Every patch resolves targets structurally via strings, interfaces, Pando hash codes, Redex `@OriginalName` annotations, or official SDK APIs (`InstagramExtensionSyncTest` statically fails CI if any `LX/[A-Za-z0-9_]+;` literal enters the codebase).
2. **Zero Hardcoded 64-Bit MobileConfig Specifier IDs**: Instead of brittle version-locked IDs that break every Meta release, Instagram X0R provides a portable **Runtime MobileConfig Override Engine** (`overrideBoolean`/`overrideLong`/`overrideDouble`/`overrideString` with register-clobber checks and atomic volatile map swap).
3. **Zero Hardcoded `0x7f` Resource IDs**: Dynamic `Resources.getIdentifier(...)` lookups and safe resource overlays eliminate `Resources.NotFoundException` across APK versions.
4. **0.0% Idle CPU Unified Lifecycle Dispatcher**: Replaces 35+ separate `ActivityLifecycleCallbacks` and 17 unconditional 120Hz `OnPreDrawListener` callbacks with a single `UnifiedLifecycleDispatcher`, `WeakReference<Activity>`, and zero infinite UI animators.
5. **Async I/O & Lock-Free Settings Cache**: Uses a `ConcurrentHashMap` cache hydrated strictly after `SharedPreferences != null`, async `.apply()` persistence, and an off-main-thread `IO_POOL` for MediaStore downloads and symlink-safe cache clearing.
6. **Hardened Security & Real Privacy Controls**: Own-certificate-only SHA-256 signature verification (`getApkContentsSigners()`, single signer, exact field equality — never trusting arbitrary third-party apps), PBKDF2-HMAC-SHA256 (100k iterations, 16-byte `SecureRandom` salt, `MessageDigest.isEqual`, 5-attempt exponential lockout, monotonic `SystemClock.elapsedRealtime()`) PIN App Lock protecting both Instagram and `InstagramSettingsActivity`, strict `URI`-parsed `l.instagram.com` unwrapper + `CATEGORY_BROWSABLE`, Meta CDN allowlist + `IS_PENDING` Scoped Storage MediaStore writes, and per-app non-root `ProxySelector`.
7. **Zero DEX Bloat & Pure Bilingual VI/EN Hub**: Eliminates multi-megabyte generated translation tables in favor of a compact, 100% native Vietnamese / English `InstagramPatchFeature` catalog verified by automated cross-language leak tests (`InstagramExtensionTest.localizationPurityZeroLeaksAcrossAll94Features`), plus a built-in GPL-3.0 §0 / §5(d) Licenses modal.

## 3. Honesty Gate & Wave 2–4 Forensic Audit (108 Verified Non-Root Patches)

During Wave 1 auditing, 22 unbacked placeholder patches were pruned to ship an honest 80-patch baseline. In **Wave 2**, a 3-layer emitted-DEX forensic audit repaired all 15 silent/shallow hooks and expanded the suite to 95 patches. In **Wave 3**, a full deep-hook remediation replaced remaining shallow/Tigon-only seams with real Pando `Media`/`User`/`FeedItem`/`StoryMention` bridges and added 2 IG-457-verified flagship patches (**Stop swipe to create**, **Show if a profile follows you**), reaching 97 patches. **Wave I** added Patch `#98` (`fixNotificationRegistrationCrashPatch`), and **Wave J** added 2 more HushGram-parity patches (**Keep stories playing on zoom** & **Hide suggested accounts on profiles**), bringing the baseline to 100 patches. Finally, **Wave K / Instagram Wave 4** added **8 additional fail-fast, zero-Redex non-root patches** (**Start on x86 devices**, **Glass over videos (TextureView)**, **Ask for VP9 instead of AV1**, **Keep photo locations from Instagram**, **Do not report Blend visits**, **Remove empty space under bottom bar**, **Skip collections tray on Save**, **Keep your place in Home**), all independently audited (`security-auditor` + `code-reviewer`, 100% remediated) and dual-device verified (`127.0.0.1:16544` Non-Root Android 12 + `49d8c506` Physical Xiaomi 12T Pro ARM64 Android 15), reaching **108 total verified non-root patches** (`104` default + `4` opt-in; `107` canonical Feature IDs + `Settings menu`).
