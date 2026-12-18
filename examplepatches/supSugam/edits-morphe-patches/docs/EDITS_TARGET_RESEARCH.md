# Target Research: Edits, an Instagram App (`com.instagram.basel`)

## 1. Target Overview

* **App Name:** Edits: Video Editor (*"Edits, an Instagram app"*)
* **Developer:** Instagram / Meta Platforms, Inc.
* **Package Name:** `com.instagram.basel` (internal codename: **Basel**)
* **Current Morphe / ReVanced Patch Status:** **None** — no public Morphe or ReVanced patches exist yet for `com.instagram.basel` (existing Instagram patches like `brosssh/morphe-patches` and `crimera/piko` target `com.instagram.android`).

---

## 2. Known Technical Architecture & Meta Constraints

1. **Distribution (Split APKs / App Bundles):**
   * Distributed via Android App Bundles (`.aab`) / Split APKs (`arm64-v8a` native libs + base + resource splits) on Play Store and APKMirror.
   * Morphe Manager and `morphe-desktop` natively handle merging split packages (`.apkm`/`.apks`/`.xapk`), though downloading clean builds for `jadx` analysis is the starting point.
2. **Hybrid Stack:**
   * **Kotlin/Java + Bloks:** Meta's server-driven UI framework (**Bloks**) dynamically renders notices, settings, feedback forms, and creator insight screens.
   * **React Native / Hermes + Native C++ NDK:** Media timeline processing, filters, AI tools, and 4K export rendering live heavily in C++ NDK `.so` libraries bridged to the UI/application layer.
   * **Single-Activity / Modular Navigation:** Follows Meta's modular single-host-activity style (`CometActivity`-like containers, deep links, media pickers).
   * **MobileConfig:** Meta's centralized remote feature-flag and A/B testing framework compiled into the app. Feature gates, experimental tools, and logging toggles are queried through MobileConfig interfaces in bytecode.
3. **Cross-App Auth & Signing Certificate Catch:**
   * Manifest includes Meta cross-process communication permissions such as `com.instagram.basel.permission.CROSS_PROCESS_BROADCAST_MANAGER` and `com.instagram.basel.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
   * **Key Implication:** Stock `com.instagram.basel` shares SSO tokens and Reels publishing handoffs with `com.instagram.android` using Meta's release signing certificate. Once `com.instagram.basel` is patched and re-signed with a custom Morphe keystore:
     * Direct SSO/token sharing with stock Instagram will break due to signature mismatch.
     * Users must either log in manually inside Edits, sign both apps with the same custom key, or use an offline/no-login patch.
4. **Account Integrity Risks:**
   * Users on Reddit report aggressive automated suspensions and broken verification loops when logging into Edits with fresh or secondary accounts.
   * **Design Principle:** Focus patches strictly on **local, client-side UX improvements** (and offline usability) rather than attempting risky API/auth spoofing against Meta login servers.

---

## 3. Documented User Pain Points

From community feedback (`r/Instagram`, `r/InstagramMarketing`, etc.):
* **Forced Login / Auth Loops:** Users getting stuck in "can't log in" loops or getting secondary accounts flagged just to open the editor.
* **Multi-Account Clunkiness:** Poor support for managing/pushing drafts across multiple brand or client accounts.
* **Unexpected Watermark / Signature Glitches:** Even though marketed as watermark-free, certain templates, automated features, or share flows can attach a "Made with Edits" watermark or attribution signature.
* **Export / Rendering Annoyances & Nags:** Export stalls, audio glitches, and creator/Reels-algorithm push banners or telemetry bloat.

---

## 4. Candidate Patch Roadmap (To Verify in `jadx`)

All targets below must be verified directly against decompiled `com.instagram.basel` bytecode before writing fingerprints:

| Priority | Patch Idea | Why It Matters | Likely Implementation Surface |
| :--- | :--- | :--- | :--- |
| **P0** | **Offline / No-Login Editor Mode** | Lets users open the editor, cut/edit timelines, and export to gallery without a Meta login (eliminating login loops & ban risk). | Auth/session gate check at startup / editor entry activity. |
| **P1** | **Guaranteed Watermark-Free Export** | Ensures templates, AI features, or direct export paths never burn or attach "Made with Edits" watermarks/attribution. | Export pipeline / watermark composer / MobileConfig flag. |
| **P2** | **Disable Telemetry & Analytics** | Strips Meta analytics/funnel logging and background telemetry uploads while preserving local editing/exporting. | Meta analytics/logger dispatchers. |
| **P3** | **MobileConfig Overrides & UI Cleanup** | Hides Reels/inspiration push banners, upsell nags, or unlocks client-side staged editor toggles; streamlines local gallery export. | MobileConfig getter hooks (`boolean`/`string`/`long`) + Bloks/UI visibility hooks. |

---

## 5. Background Note: Why Wear OS YouTube Music Was Deprioritized

Before choosing `com.instagram.basel`, we evaluated patching **YouTube Music on Wear OS** (`com.google.android.apps.youtube.music` Wear OS variant):
* **No existing patches** in Morphe or ReVanced, and phone-patched YTM APKs fail on round watch UIs.
* **GmsCore / MicroG-RE fails on Wear OS:** Google sign-in crashes/fails due to missing watch-specific Play Services plumbing.
* **Server-side Premium gating & Widevine DRM:** Standalone streaming and Smart Downloads on Wear OS are gated server-side behind Premium and encrypted with Widevine DRM, making simple client-side patches ineffective for free users.
* **Existing Alternative:** `Rahyan/SimpMusic-WearOS` already solves standalone Wear OS YouTube Music playback via InnerTube without patching Google's binary.
