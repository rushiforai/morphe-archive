# Aurora YouTube TV (`com.google.android.youtube.tv`) — Feasibility & Architecture Research

- **Date:** 2026-12-16
- **Status:** `RESEARCH_PRESERVED` (Not immediately feasible as a pure Java/DEX Morphe extension without dedicated Cobalt/WebView JS-bridge tooling)
- **Requested Feature:** Aurora YouTube TV (YouTube for Android TV)

## 1. Architecture Analysis (`com.google.android.youtube.tv`)

Unlike standard Android mobile apps (Java/Kotlin View/Compose hierarchies with DEX-resident business logic and OkHttp/Cronet REST/Protobuf endpoints), **YouTube for Android TV** (`com.google.android.youtube.tv`) is built on Google's **Cobalt** engine (C++ / Starboard native binary `libcobalt.so`):

1. **Rendering & UI Layer:**
   - The entire TV interface, D-pad spatial focus navigation, player controls, and settings menus are rendered via an HTML5/CSS/JavaScript web app (`tv.youtube.com` / YouTube Leanback) inside Cobalt's custom Skia/GLES canvas — **not** Android `View`, `RecyclerView`, or `Jetpack Compose` nodes.
   - Standard Android `ViewGroup` / `Window.Callback` overlays and resource-ID hooks cannot inspect or restyle Leanback UI cards or settings rows natively.
2. **D-Pad & Remote Control Compatibility:**
   - D-pad `KEYCODE_DPAD_*`, `KEYCODE_MEDIA_*`, and `KEYCODE_BACK` events are routed directly from `CobaltActivity` JNI into Starboard's `SbInputData` event queue.
   - Injecting an Android-side Settings Hub requires either intercepting a dedicated long-press / media-key chord at `CobaltActivity.dispatchKeyEvent` (launching a native TV-friendly `Leanback`/Compose overlay `Activity` with full D-pad focusable rows) or injecting a JS bridge into Cobalt's local/remote bundle.
3. **Ad-Blocking & SponsorBlock Constraints:**
   - Ad manifests, player responses, and playback telemetry are fetched and parsed inside Cobalt's internal C++ network stack (`net::URLRequest` / `cronet`) and Leanback JS runtime (`ytInitialPlayerResponse`), bypassing Java `OkHttpClient` / `HttpURLConnection` hooks.
   - Clean-room JS/network interception on Cobalt requires either hooking Cobalt's native `SbSocket` / `URLRequest` / JS evaluation symbols across `arm64-v8a` & `armeabi-v7a` stripped `.so` binaries (high maintenance fragility across Cobalt versions) or using established TV-native open-source alternatives.

## 2. Feasibility Verdict & Ecosystem Recommendation

- **Immediate Morphe Patch Feasibility:** **LOW / DEFERRED**.
  - Pure DEX bytecode patching cannot cleanly control Leanback HTML5 UI, player ad-skipping, or SponsorBlock inside `libcobalt.so` without brittle native C++ symbol hooking or external JS injection.
- **Preserved Path for Future Expansion:**
  1. Target a specific pinned `com.google.android.youtube.tv` APK version (e.g. `4.x` / `5.x` arm64-v8a) for `.so` symbol analysis (`Cobalt` JS `ExecuteScript` / `URLRequest` interceptor).
  2. Build a **D-pad-first TV Aurora Settings Hub** (`android.hardware.type.television` / `LEANBACK_LAUNCHER`, `focusable=true`, `nextFocusUp/Down` spatial navigation, 10-foot UI typography) triggered via `Menu` or long-press `Back` on `CobaltActivity`.
  3. Respect non-root constraints and YouTube TV DRM/Widevine boundaries (never bypass DRM/entitlements).
