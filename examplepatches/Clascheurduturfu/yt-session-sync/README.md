# YouTube Session Sync (`yt-session-sync`)

Self-hosted cross-device playback session sync for YouTube across **Android phones, Android tablets, desktop Chromium browsers, and custom web players** — built as a standalone add-on patch bundle compatible with [Morphe](https://github.com/MorpheApp/morphe-patches)'s **Continue watching on startup** feature (`PlaybackSessionPatch`).

> **Independent project notice:** This is an independent third-party add-on compatible with Morphe; it is not authored by, endorsed by, or affiliated with the Morphe project. See [`NOTICE`](NOTICE) and [`LICENSE`](LICENSE).

## Why this exists

Morphe's built-in **Continue watching on startup** saves your active video, timestamp, playlist, queue, and captions locally without expiring — but only on one device. `yt-session-sync` mirrors that exact `version: 1` JSON snapshot over plain HTTP `GET` / `PUT` so you can pick up the same video across phone ↔ tablet ↔ desktop browser ↔ web players using your own server or WebDAV/Nextcloud, with **zero fork maintenance** and **zero obfuscated YouTube fingerprints**.

## Components

| Component | Path | Version | What it does |
| :--- | :--- | :--- | :--- |
| **Android Add-on Patch (`.mpp`)** | [`patches/`](patches/), [`extensions/session-sync/`](extensions/session-sync/) | `v0.1.5` | Hooks only Morphe's unobfuscated `PlaybackSessionPatch` and `AbstractPreferenceFragment` in `finalize { }`. Injects runtime settings under **Settings → Morphe → Player → Miniplayer** right below **Continue watching on startup** (including **Ignore Shorts**, ON by default). |
| **Chromium MV3 Extension** | [`browser-extension/`](browser-extension/) | `v0.1.2` | Pushes active desktop YouTube progress and shows a native-styled bottom-left **Continue watching** card when another device has a newer timestamp. |
| **Reference Sync Server** | [`server-example/`](server-example/) | `v0.1.4` | Optional zero-dependency Python 3 `GET`/`PUT`/`DELETE` JSON server with bearer auth, CORS, monotonic `updatedAt` guard, and atomic `0600` persistence (or skip it and use WebDAV/Nextcloud). |

---

## Quick Start

### 1. Choose a sync endpoint

Either point at a single JSON file on **WebDAV / Nextcloud** (e.g. `https://cloud.example.com/remote.php/dav/files/<user>/yt-session.json` with `Basic <base64>`), or run [`server-example/server.py`](server-example/server.py) behind HTTPS. See [`server-example/README.md`](server-example/README.md).

### 2. Patch YouTube with the add-on bundle

Apply this bundle **alongside official `MorpheApp/morphe-patches`** (`v2.5.0+` with the `Miniplayer` patch enabled):

- **Morphe Manager (Android, v2.11.0+):**
  1. Enable **Expert mode** in Morphe Manager settings.
  2. Tap [**Add to Morphe**](https://morphe.software/add-source?github=barnabe-jouanard/yt-session-sync) or add this repository URL as a patch source:
     ```text
     https://github.com/barnabe-jouanard/yt-session-sync
     ```
     (or import `patches-0.1.5.mpp` manually from [Releases](https://github.com/barnabe-jouanard/yt-session-sync/releases)).
  3. Patch YouTube with both official Morphe patches and **Playback session sync** selected.

- **Morphe CLI (Desktop):**
  ```bash
  java -jar morphe-desktop-all.jar patch \
    -p official-morphe-patches.mpp \
    -p patches-0.1.5.mpp \
    -e "Playback session sync" \
    -o youtube-synced.apk \
    youtube-stock.apks
  ```
  Optional patch-time defaults (all blank by default; can also be edited in-app at runtime):
  `-OsyncUrl=https://sync.example.com/api/session -OsyncAuth="Bearer <token>" -OdeviceName=my-phone`

### 3. Enable in YouTube (Android)

1. Open YouTube → **Settings → Morphe → Player → Miniplayer**.
2. Turn ON **Continue watching on startup** (restart when prompted).
3. Right underneath it, under **Cross-device session sync**, set:
   - **Sync URL** — your `GET`/`PUT` endpoint URL (leave blank to keep sync completely inactive).
   - **Authorization token / header** — raw bearer token (auto-prefixed with `Bearer `) or full header like `Basic ...`.
   - **Device name** — optional label (blank automatically uses `android.os.Build.MODEL`, e.g. `SM-S948B` / `SM-X810`).
   - **Ignore Shorts** — ON by default; keeps your saved long-form video and queue intact when you open a Short or Short notification (both locally and remotely).
4. Tap **Test sync now** to verify connectivity.

### 4. Load the desktop browser extension (optional)

See [`browser-extension/README.md`](browser-extension/README.md) — load unpacked from `browser-extension/` (or the Release zip), enter the same Sync URL + token, click **Save** to grant permission for your endpoint origin, and click **Test Sync**.

---

## Push / Pull Behavior

All clients coordinate via a **last-write-wins `updatedAt` epoch-millisecond timestamp**:

| Platform | Pushes (`PUT`) | Pulls (`GET`) |
| :--- | :--- | :--- |
| **Android (`v0.1.5`)** | Every **10s** during foreground/background playback (when position moved ≥ 2s), immediately on video switch, pause/background flush, and miniplayer dismiss (`cleared: true`). Skips Shorts when **Ignore Shorts** is ON. | On **cold launch** (up to 2.5s budget before miniplayer restore) and **warm resume** when no player is open (6s cooldown). Skips remote Shorts when **Ignore Shorts** is ON. |
| **Browser (`v0.1.2`)** | Every **10s** on `/watch` (skips ads, Shorts, `< 3s`, and final `15s`), immediately on pause / SPA navigation / tab hide / page close, or via **⬆ Push Tab** | On `youtube.com` load, navigation back to Home, tab focus (6s cooldown; never interrupts an active video), and popup open |

## Wire Contract (`version: 1`)

Backwards-compatible superset of Morphe's `PlaybackSessionSnapshot`:

```json
{
  "version": 1,
  "account": "*",
  "video": "aqz-KE-bpKQ",
  "position": 101014,
  "kind": "VIDEO",
  "playlist": "",
  "keptQueue": false,
  "captions": null,
  "title": "Big Buck Bunny 60fps 4K - Official Blender Foundation Short Film",
  "duration": 635000,
  "device": "SM-S948B",
  "updatedAt": 1797371943708
}
```

When dismissed across devices:

```json
{
  "version": 1,
  "cleared": true,
  "device": "SM-S948B",
  "updatedAt": 1797372005157
}
```

- Android strips its internal account ID (`"account": "*"`) before uploading and binds incoming sessions to the active signed-in non-incognito account locally.
- Optional `queue` / `captions` fields written by Morphe are preserved verbatim across Android-to-Android syncs.

---

## Build from Source

Requires JDK 21 and an Android SDK (`ANDROID_HOME`):

```bash
./gradlew buildAndroid
```

Outputs:
- `patches/build/libs/patches-0.1.5.mpp`

To regenerate `patches-list.json` after editing patch metadata:

```bash
./gradlew generatePatchesList
```

## Limitations

- Requires Morphe's **Miniplayer** patch (`PlaybackSessionPatch`, Morphe patches `v2.5.0+`) and a signed-in non-incognito account on Android.
- Plain WebDAV servers do not enforce monotonic `updatedAt` checks server-side (clients still reject older timestamps locally; use `server-example/server.py` for server-side stale-write protection).
- Browser extension tracks standard `/watch` playback (not YouTube Shorts) and does not replicate Android-only native queue objects.

## License

Licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)). Built on top of `MorpheApp/morphe-patches-template`; please respect the branding terms in [`NOTICE`](NOTICE).
