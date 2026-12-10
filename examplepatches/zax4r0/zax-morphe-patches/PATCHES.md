# Patches

> Generated from `patches-list.json` — **v1.0.2** (`main`) · **3 patches** across **2 apps** · back to [README](README.md)

---

## Instagram (com.instagram.android)

**Supported versions:** `447.0.0.55.81`

| Patch | Details |
|---|---|
| **Story viewer alerts** | Locally alerts via Android notification when Instagram refreshes your story list with a new viewer (no data leaves your device).<br><sub>Options: Alert on all new viewers, Alert on non-followers, Target usernames</sub> |

---

## YouTube Music (com.google.android.apps.youtube.music)

**Supported versions:** `9.35.54`

| Patch | Details |
|---|---|
| **Change package name** | Renames the YouTube Music package name (default: com.spotify.music) so Pixel Now Playing and other apps recognize it, updating manifest permissions, providers, settings headers, and bytecode fileprovider/package references.<br><sub>Options: Target package name</sub> |
| **Fix Now Playing media search** | Prevents YouTube Music's GoodIntentions intent sanitizer from dropping query, title, artist, and focus extras on MEDIA_PLAY_FROM_SEARCH intents, allowing Pixel Now Playing to play songs directly when the app package is renamed. |

---
