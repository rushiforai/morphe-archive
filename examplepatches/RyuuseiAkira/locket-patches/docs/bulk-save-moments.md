# Bulk save moments

**Patch name:** `Moment saving, sharing & watermarks` *(sub-feature: Bulk save moments)* · **Default:** `ON` · **In-App Settings:** `Live` (under **CAMERA & MEDIA**, launchers under **TOOLS**)

Batch-downloads photos and videos from your loaded History feed in full resolution to `DCIM/Locket`, and optionally archives incoming full-resolution photos and videos from starred **VIP friends** automatically to `DCIM/Locket/VIP` — preserving original capture timestamps and skipping duplicates automatically.

## Options

| Option | Key | Default | Apply | Description |
|---|---|---|---|---|
| **Auto-save VIP friends' incoming moments** | `vipAutoSave` | `false` | **Live** | Automatically archive incoming photos & videos from starred VIP friends in full resolution with deduplication |
| **Save into DCIM/Locket/VIP subfolder** | `vipSubfolder` | `true` | **Live** | Keeps VIP friends' auto-saved moments in a dedicated `DCIM/Locket/VIP` album folder |

## How it works

1. **Chunked moment index (`HistoryProvider` `fn#38679` + `FriendsProvider` `fn#43104` + `CommandChannel` `fn#36102`):**
   - Exposes `HistoryProvider`'s unfiltered `moments` map (`Record<canonical_uid, Moment>`) and `authUserId` to the `CommandChannel` `"moments"` handler, which streams chunks of `80` moment descriptors over `"locket:moments:"` when you open the downloader or when VIP incoming auto-save runs.
   - Because `HistoryProvider`'s raw `moments` map sits upstream of `isVisibleInHistory`, moments from locally feed-muted friends remain available if you explicitly select them.
2. **Bounded native downloader (`LocketBulkSaveManager` + `LocketBulkSaveDialog`):**
   - Filters moments by scope (**All moments**, **My moments only**, **Friends only**, or **Specific friend**) and downloads full-resolution `.mp4` videos (`video_url`) or photos (`thumbnail_url` / CDN URL) on a bounded 2-thread background executor with live progress and instant **Cancel** cleanup (`cancelCurrentJob()`).
   - Writes to `DCIM/Locket` via `MediaStore` (`IS_PENDING = 1 -> 0` and `DATE_TAKEN` / `DATE_MODIFIED` set to the moment's original timestamp) on Android 10+ (API 29+), or `Environment.getExternalStoragePublicDirectory(DIRECTORY_DCIM)/Locket` + `MediaScannerConnection.scanFile` on Android 8.0–9 (API 26–28).
   - Records saved `canonical_uid`s in `files/locket_patches_saved_moments.txt` when **Skip already-saved moments** is enabled.
3. **VIP friends incoming auto-save (`LocketVipStore` + `LocketVipDialog`):**
   - Star specific friends in **Akira Patches → TOOLS → Manage VIP auto-save friends** and turn on **Auto-save VIP friends' incoming moments** under **Bulk save moments**.
   - Whenever new incoming moments from starred VIP UIDs are indexed, they are archived automatically to `DCIM/Locket/VIP` (or `DCIM/Locket` if the subfolder option is off) with persistent `canonical_uid` deduplication so each moment is saved once.

## Controls & Scope Notes

- **Bulk save moments** (in **Akira Patches → TOOLS**): Choose scope, optional friend, and duplicate-skip behavior, then monitor progress or cancel cleanly at any time.
- **Manage VIP auto-save friends** (in **Akira Patches → TOOLS**): Star or unstar VIP friends and trigger an immediate sync.
- **Loaded History scope:** Exports moments currently present in `HistoryProvider`'s local cache/memory map. To include older moments that have not been paged from Locket's servers yet, scroll back through History first before opening the downloader.

## Attribution

VIP incoming moment archiver concept inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
