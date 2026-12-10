# Moment drafts

**Patch name:** `Moment drafts` · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAMERA & MEDIA**)

Adds a native-feeling post-capture **`DRAFT`** button so you can save captured photos, videos, or Camera Roll picks along with your live caption locally, clearly marks drafted moments with a gold **`DRAFT`** badge, and lets you reopen them anytime from the viewfinder drawer or **Akira Patches → Tools → Moments & Media → Saved drafts**.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`Home` captureStage & caption child closures, `HomeHeader` & `onDownloadPress`, `HomeMediaPreview`, `CommandChannel`) + Dalvik (`LocketDraftStore`, `LocketDraftDialog`, `LocketBridgeDispatcher`, `LocketGridDrawable`)

## Options

| Option | Key | Default | Toggle Mode | Description |
|---|---|---|---|---|
| **Return to camera after saving draft** | `returnToCameraAfterSave` | `true` | `Restart` | Returns cleanly to the live camera after tapping **`DRAFT`**. Switch **OFF** to stay on preview with the **`DRAFT`** badge shown immediately. |
| **Remove draft after sending** | `autoDeleteDraftOnSend` | `true` | `Live` | Automatically deletes a loaded draft from local storage once you send it to friends. Switch **OFF** to keep reusable drafts. |
| **Show Saved drafts viewfinder button** | `showDraftsQuickToggle` | `true` | `Live` | Shows a Saved drafts shortcut with a live gold count badge inside the collapsible `^` viewfinder drawer (also manageable under **Master → Viewfinder icons**). |

All options can be customized inside **Akira Patches → CAMERA & MEDIA** without repatching.

## How it works

1. **Post-capture `DRAFT` pill button:** Places a gold-accented **`DRAFT`** pill button on the empty left side of Locket's post-capture header (opposite the right-side Download button). Tapping **`DRAFT`** sends the active photo/video metadata and live caption through `LocketBridgeDispatcher` into `LocketDraftStore`, copies the media into private persistent storage, shows a `"Saved to drafts"` toast, and refreshes the viewfinder drawer badge.
2. **Clear `DRAFT` badge mark (never burned into uploads):**
   - **On post-capture preview:** When a draft is loaded (or kept on screen when **Return to camera after saving draft** is OFF), `HomeMediaPreview` renders a translucent top-left **`DRAFT`** pill badge (`pointerEvents="none"`). Because `HomeMediaPreview`'s ref is only used for layout measurement and never captured for upload, friends always receive a clean moment with no watermark.
   - **In the Saved Drafts sheet:** Every saved draft card displays an async rounded thumbnail, a gold **`DRAFT`** pill badge, media type (`PHOTO` or `VIDEO` + duration), caption preview, relative timestamp, and 1-tap **Open / Edit** or **Delete** controls.
3. **Reload & auto-clear lifecycle:** Opening a draft emits a `"draft"` command through `CommandChannel`, restoring the saved media and caption straight into `POSTCAPTURE` with `draftId` attached. When the moment transitions to `SENT`, Locket notifies `LocketBridgeDispatcher` so the draft is automatically removed if **Remove draft after sending** is ON.
4. **Zero `Home` frame bloat:** Mirrors `Home` state hooks exclusively through two tiny child closures rather than modifying `Home` itself, keeping `Home` well within Hermes's compact register-frame budget alongside all other camera patches.

## Local storage & cache safety

- Drafts are stored in private app files under `files/locket_patches_drafts/` (up to **25 drafts**, newest first, with FIFO eviction of the oldest draft and its media file when full).
- Because drafts live under `files/` rather than `cache/`, running **Akira Patches → Tools → Storage & Backup → Manage cache & storage** never deletes your saved drafts.
