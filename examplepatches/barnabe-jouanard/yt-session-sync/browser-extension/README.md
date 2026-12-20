# YouTube Session Sync — Browser Extension (MV3)

Lightweight Manifest V3 extension for Chrome, Brave, Edge, Vivaldi, and other Chromium browsers. Syncs your active YouTube watch progress with the same HTTP `GET`/`PUT` endpoint used by the Android add-on patch.

## Install (unpacked)

1. Download and unzip `yt-session-sync-extension-*.zip` from the Releases page (or use this `browser-extension/` folder directly).
2. Open `chrome://extensions/` (or `brave://extensions/`, `edge://extensions/`).
3. Enable **Developer mode** and click **Load unpacked** → select the `browser-extension/` folder.
4. Click the extension toolbar icon, enter your **Sync URL** (e.g. `https://sync.example.com/api/session`) and **Authorization token / header**, then click **Save** (grant the host permission prompt for your sync domain) and **Test Sync**.

## Behavior

- **Push:** every 10s while playing on `/watch` (skips ads, Shorts, first 3s, and last 15s), immediately on pause / YouTube navigation / tab hide / tab close, or on demand via **⬆ Push Tab**.
- **Pull:** shows a floating bottom-left **Continue watching** card on `youtube.com` when another device has a newer timestamp, and lets you resume or clear from the popup.
- **Privacy:** zero telemetry, zero hardcoded endpoints. Requests network access only to `youtube.com` and the endpoint origin you configure.
