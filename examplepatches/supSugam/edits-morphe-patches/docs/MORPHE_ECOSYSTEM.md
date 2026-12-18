# Morphe Software Ecosystem Research

Summary of research gathered on **Morphe** (`MorpheApp`), its technical architecture, community ecosystem, and patch authoring conventions.

---

## 1. What Morphe Is & Origins

* **Purpose:** Open-source, client-side Android application patching framework (core components like `morphe-manager` and `morphe-library` are licensed under **GPL-3.0**). Patches stock APKs locally on-device or via desktop without root access (with optional Root Mount support) to strip ads, remove annoyances, and add UX customizations.
* **Origins (ReVanced / RVX Split):**
  * After Google shut down YouTube Vanced, **ReVanced** emerged as a modular open-source patcher, and **inotia00** maintained **ReVanced Extended (RVX)** with expanded customization features.
  * Following internal governance/leadership disputes inside the ReVanced project (centered around core maintainers like `oSumAtrIX` and unmerged architectural PRs), **inotia00** permanently discontinued RVX and teamed up with **LisoUseerName** (`LisoUseInAIKyrios`) and other former ReVanced contributors to launch **Morphe** as an independent ecosystem.

---

## 2. Official Repositories & Tools (`github.com/MorpheApp`)

| Component | Repository / URL | Role |
| :--- | :--- | :--- |
| **Official Website** | `https://morphe.software/` (`MorpheApp/morphe-website`) | Official download hub and guides. |
| **Official Patch Index** | `https://morphe-patches.software/` | Community patch directory, patch requests/voting, and one-tap deep links (`https://morphe.software/add-source?github=...`). |
| **Morphe Manager** | `MorpheApp/morphe-manager` | Android app with **Simple Mode** (one-tap defaults) and **Expert Mode** (100+ patches, custom sources, real-time logs, live RAM monitoring). |
| **Morphe Patcher** | `MorpheApp/morphe-patcher` | Core Kotlin/Java Dalvik bytecode & resource patching engine. |
| **Morphe Patches** | `MorpheApp/morphe-patches` | Official `.mpp` bundle supporting **YouTube**, **YouTube Music**, and **Reddit** out of the box. |
| **Morphe Desktop (GUI + CLI)** | `MorpheApp/morphe-desktop` | Cross-platform desktop app (requires JRE 21+) with drag-and-drop GUI, CLI (`patch`, `list-patches`, `install`, `clear-cache`), and ADB install support. |
| **Morphe Library** | `MorpheApp/morphe-library` | Shared APK signing, ADB/local installation, JSON serialization, and repackaging utilities. |
| **MicroG-RE** | `MorpheApp/MicroG-RE` | Morphe's customized fork of microG **GmsCore** (Material 3 UI, distinct package name) for Google login in non-rooted Google apps. |
| **Patches Template** | `MorpheApp/morphe-patches-template` | Official Gradle template (`./gradlew buildAndroid`) for third-party `.mpp` bundles. |
| **Documentation** | `MorpheApp/morphe-documentation` | User and developer docs. |

---

## 3. Key Technical Differences vs. ReVanced

1. **`.mpp` Format & Cryptographic Verification:**
   * Morphe uses **`.mpp` (Morphe Patch Package)** instead of ReVanced's `.rvp` (binary-incompatible).
   * Morphe Manager and Desktop verify and remember the **public-key signature** of `.mpp` sources to prevent silent tampering.
2. **Optimized `ARSCLib` Fork (`REAndroid/ARSCLib`):**
   * Edits `resources.arsc` and `AndroidManifest.xml` directly on-device without `aapt2`.
   * Morphe's fork uses off-heap `ByteBuffer` entry offset reading and lazy string deduplication ($O(N \log N)$), drastically reducing object allocations and RAM crashes on mobile.
3. **Process Isolation & Memory Controls:**
   * Morphe Manager can run patching in a separate isolated background process and provides live heap/RAM monitoring (configurable limits, e.g., 1100 MB+).
4. **Native Split APK Merging:**
   * Handles `.apkm`, `.apks`, and `.xapk` bundles natively, merging base + splits and stripping unused architectures/locales (though clean universal APKs are still preferred when available).
5. **Keystore & Config Portability:**
   * Export/import password-protected PKCS12 signing keys (`Morphe.keystore`) via `Settings → Signing key` to preserve update compatibility.
   * Patched apps support in-app settings backup/restore (`Settings > Morphe > Miscellaneous > Import / Export`).
6. **Root Mount Support:**
   * Supports mounting patched APKs over stock installs via **Magisk**, **KernelSU**, and **APatch** (often paired with `Zygisk-detach`).

---

## 4. Wider Community & Third-Party Ecosystem

* **Aggregators:** `nvbangg/awesome-morphe` (`awesome-morphe.pages.dev`, `morphe-community-patches.pages.dev`) and `morphe-patches.software`.
* **Notable Third-Party `.mpp` Sources:**
  * `crimera/piko` — X (Twitter) & Instagram patches.
  * `brosssh/morphe-patches` — Distraction-free Instagram (`com.instagram.android`) patches.
  * `wchill/patcheddit` — Third-party Reddit client fixes (Relay, Sync, RIF).
  * `hxreborn/hxreborn-morphe-patches` — Viber, BeReal, Proton Suite, TeraBox, etc.
  * `binarymend/morphe-patches` — Generalist patches (e.g., TrueCaller).
  * `bearinmindcat/morphe-patches` — Samsung apps (Samsung Health Monitor, Home Up).
  * `Nai64/Nai64Patches` — Android game tweaks/decluttering.
  * `anddea` / `rushiforai` / `Ample` — Additional community/extended YouTube and generalist `.mpp` bundles.
* **Automation / Companion Tools:** GitHub Actions builders (`morphe-builder`, `revanced-morphe-builder`), **Revancify** (Termux), and **Obtainium**.

---

## 5. Authoring, Naming & Release Conventions

* **Non-Affiliation Rule:** Never name a third-party repo or bundle simply `morphe-patches` or imply MorpheApp authorship. Use a distinct prefix/suffix (e.g., `edits-morphe-patches` or `<handle>-morphe-patches`).
* **Git Workflow (from `morphe-patches-template`):**
  * Work on the `dev` branch; merge (never squash) `dev` → `main` for stable releases.
  * Use semantic commits (`feat:`, `fix:`, `chore:`). `feat:`/`fix:` trigger pre-releases on `dev` and stable releases on `main` via `.github/workflows/release.yml`.
  * **Never** manually edit or commit generated release files (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) and never force-push semantic-release commits.
* **Code Conventions:**
  * Use your own Kotlin package namespace (never `app.morphe.*`).
  * Keep UI patch names short and verb-first (e.g., `Bypass login`, `Remove watermark`).
  * Name method fingerprints in PascalCase ending in `Fingerprint` (e.g., `LoginGateFingerprint`).
* **Security:** Only `morphe.software`, `morphe-patches.software`, and `github.com/MorpheApp` are official. Always patch clean APKs locally; avoid untrusted pre-patched APKs.
