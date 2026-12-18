# Reference Sync Server

Because `yt-session-sync` uses a plain HTTP `GET` / `PUT` contract on a single JSON document, you have two ways to host it:

## Option 1: Use WebDAV / Nextcloud (no custom server)

Point both Android and the browser extension at a single JSON file URL on any WebDAV server:

- **Sync URL:** `https://cloud.example.com/remote.php/dav/files/<user>/yt-session.json`
- **Authorization header:** `Basic <base64(user:app-password)>`

> Note: Plain WebDAV does not enforce monotonic `updatedAt` conflict checks server-side, though the Android and browser clients still compare `updatedAt` before adopting a remote snapshot.

## Option 2: Run the included zero-dependency Python server

`server.py` uses only the Python 3 standard library and adds monotonic `updatedAt` conflict protection (`X-Sync-Stale: 1`), constant-time bearer-token auth, CORS headers, and atomic `0600` file persistence.

```bash
export SYNC_TOKEN="$(python3 -c 'import secrets; print(secrets.token_urlsafe(32))')"
python3 server.py
```

By default it binds to `127.0.0.1:8799` over plain HTTP with `CORS_ORIGIN=*`. For non-local use, always terminate **HTTPS** in front of it (Caddy, Nginx, Traefik, or Cloudflare Tunnel) and optionally narrow `CORS_ORIGIN` if you only sync from a specific web origin (the Android app and Chromium extension background worker do not require wildcard CORS). Point your clients at:

- **Sync URL:** `https://sync.example.com/api/session`
- **Authorization token / header:** `<your SYNC_TOKEN>` (clients auto-prefix `Bearer `)

### Endpoints

| Method | Path | Behavior |
| :--- | :--- | :--- |
| `GET` | `/health` | Unauthenticated liveness probe (`{"ok":true,"sync_enabled":true}`) |
| `GET` | `/api/session` | Returns `200` + session JSON, or `204` if empty |
| `PUT` / `POST` | `/api/session` | Saves JSON atomically; rejects older `updatedAt` writes with `200` + `X-Sync-Stale: 1` |
| `DELETE` | `/api/session` | Removes stored session file (`204`) |
