# Auto-save sent moments

**Patch name:** `Auto-save sent moments` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **CAMERA & MEDIA**)

Automatically saves a clean copy of every photo and/or video Moment you actually send directly into `DCIM/Locket` on a background thread without saving discarded camera retakes or profile/group avatars.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`ReactNativeFirebaseStorageModule.putFile(...)`) -> `LocketAutoSaveSent.onPutFile`

## Options

| Option | Key | Default | Values |
|---|---|---|---|
| **Auto-save media scope** | `autoSaveScope` | `all` | `all` (Photos & Videos), `photos` (Photos only), `videos` (Videos only) |

All options can also be pre-configured or changed live inside **Akira Patches → CAMERA & MEDIA** without repatching (the toggle starts **OFF** by default in Settings).

## How it works

1. Hooks `ReactNativeFirebaseStorageModule.putFile(String, String, String, ReadableMap, int, Promise)` at method entry and forwards the storage reference path and local source URI to `LocketAutoSaveSent.onPutFile(...)`.
2. Filters out non-Moment uploads (such as profile avatars, group icons, and temporary thumbnails) so only actual sent Moments are archived.
3. Respects the configured **Auto-save media scope** (`Photos & Videos`, `Photos only`, or `Videos only`) and checks `LocketPatchesSettings.isActive(AUTO_SAVE_SENT_MOMENTS)` live.
4. Copies the uploaded media file asynchronously to `DCIM/Locket` via `MediaStore` (API 29+ scoped `RELATIVE_PATH` with `IS_PENDING`, or legacy public directory on API 26–28) without blocking the send flow.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
