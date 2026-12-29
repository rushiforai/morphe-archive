# Jam Session (Shared Queue)

MaterialTidal includes a Spotify-style **Jam Session** patch supporting both **zero-install Wi-Fi guests (Variant A)** and **App-to-App shared queues (Variant B)**.

## Variant A — Local Wi-Fi Host + QR Code + Browser Web UI
- Start a Jam from the **Jam button** in the Full Player header, the **track context menu (`⋮` → Start Jam)**, or **Settings → MaterialTidal → Jam Session**.
- Show the generated **QR code** (or share/copy the link).
- Any guest on the same Wi-Fi scans the QR code and opens a dark Material 3 web app directly in their browser — **no app installation, no MaterialTidal, and no TIDAL account required**.
- Features: live Now Playing cover & progress (Server-Sent Events with automatic polling fallback), live TIDAL search, Add to Queue / Play Next, attribution badges (*"Added by <Name>"*), removing own songs, optional playback controls, and live participant list.

## Variant B — App-to-App Shared Queue (MaterialTidal ↔ MaterialTidal)
- **Local Wi-Fi (Zero Server):** Active Jams broadcast via UDP multicast/broadcast (`239.255.77.84:41984`). Other MaterialTidal devices automatically see them under **Nearby Jams (Wi-Fi)** and join with one tap.
- **Native Integration:** While joined as a guest, you can search & add right inside the Jam sheet **or** swipe / use `⋮ → Add to Jam queue` on any track anywhere in TIDAL (toggleable in settings).
- **Optional Internet Relay (WAN / Mobile Data):** Enter a `wss://` relay URL in **Settings → MaterialTidal → Jam Session → Internet relay** to share Jams across networks using a 6-character room code or link.

### Deploying Your Own Cloudflare Worker Relay
A ready-to-deploy reference relay is provided at [`docs/jam-relay/worker.js`](jam-relay/worker.js).
1. Create a `wrangler.toml` with a Durable Object binding named `JAM_ROOMS` pointing to class `JamRoom`.
2. Deploy with `wrangler deploy`.
3. Paste `wss://<your-worker>.workers.dev/ws` into **Settings → MaterialTidal → Jam Session → Internet relay**.

## Permissions & Safety
- All `/api/*` endpoints (except `/api/info`) require the session's random 16-character join token.
- Hosts can toggle live:
  - **Control playback** (Play/Pause/Skip/Jump) — default **Off**.
  - **Allow Play Next** — default **On**.
  - **Edit any queue item** — default **Off** (guests can still remove their own added songs).
- Sliding-window rate limiting prevents queue spam and search flooding.
