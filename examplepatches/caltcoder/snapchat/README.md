# Morphe Snapchat Patches

Morphe community patch bundle for **Snapchat** (`com.snapchat.android`), featuring the most requested additions from the Morphe community ([morphe-patches.software/requests](https://morphe-patches.software/requests)): media downloader, anti-screenshot stealth mode, tracking link sanitization, Snapchat+ upsell blocking, and ad blocking.

Target repository: `https://github.com/caltcoder/snapchat`

---

## Supported Versions

| App | Version | Format | Min SDK |
|---|---|---|---|
| **Snapchat** | `14.37.0.56` / `14.33.1.0` | APKM | Android 8.0 (API 26) |

---

## Features & Patches

### 📥 Community-Requested Additions (Morphe Requests)
- **Download Media** *(Morphe Request ID 1238 — 114 votes)*: Save Snaps, Stories, and Spotlight videos/images directly to your device storage (`/sdcard/Download/Snapchat` or `Pictures/Snapchat`) without watermarks and without notifying the sender.
- **Clean Tracking Links** *(Morphe Request ID 1565 — 49 votes)*: Strips telemetry and tracking query parameters (`share_id`, `locale`, `sid`, `sc_channel`, `utm_*`, etc.) from shared Snapchat URLs.
- **Hide Snapchat+ Upsells** *(Morphe Request ID 1197 — 79 votes)*: Removes subscription banners, Plus promo cards, and upgrade popups from feeds and settings.
- **Stealth Mode (Anti-Screenshot)**: Suppresses screenshot and screen-recording detection notifications when viewing snaps and private chats.

### 🛡️ Core & Privacy Patches
- **Spoof Snapchat Signature**: Patches PackageInfo signature verification so native Argos security recognizes the APK as officially signed, preventing login lockouts on re-signed builds.
- **Disable Ads & Analytics**: Blocks sponsored ads, story promotions, and strips advertising ID (`AD_ID`) permissions.
- **Disable Location**: Revokes runtime location permissions and shuts down background location daemon services (`LodaDaemonService`).

### 🎨 Appearance & UI Customization
- **AMOLED Dark Theme**: Replaces grey surface backgrounds with solid pure black (`#000000`).
- **Hide My AI**: Cleans the chat feed by removing the pinned My AI conversation row.
- **Hide Team Snapchat**: Removes the Team Snapchat row from the chat feed.
- **Tab Customization**: Toggle individual navigation tabs on or off (Map, Stories, Spotlight, Games).
- **In-App Patch Settings**: Native settings activity styled like Snapchat's UI to toggle patches on the fly without re-patching.
- **Show Disclaimer**: First-launch safety warning for modified clients.

---

## Building the Bundle

The build uses hash-pinned, standalone public toolchains (`javac`, `kotlinc`, `d8`, `android.jar`, and `morphe.jar`). No external Gradle credentials or GitHub Packages authentication tokens are required.

```bash
# Compile native extension (.mpe), Kotlin patches, and produce .mpp artifact
python3 scripts/build.py
```

Output:
- Bundle: `patches/build/libs/patches-1.0.0.mpp`
- Checksum: `patches/build/libs/SHA256SUMS`
- Metadata: `patches-bundle.json` & `patches-list.json`

---

## Running Tests

```bash
./tests/run_tests.sh
```

---

## How to Install in Morphe Manager

1. Open **Morphe Manager** on Android.
2. Go to **Settings → Patch sources → Add source**.
3. Enter `https://github.com/caltcoder/snapchat` (or import `patches-1.0.0.mpp` locally via **Sources → + → Local**).
4. Select the target Snapchat APKM file (`14.37.0.56` or `14.33.1.0`).
5. Choose your desired patches and tap **Patch**.
6. Install and launch!
