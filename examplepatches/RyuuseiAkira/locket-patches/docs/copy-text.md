# Long-press copy captions

**Patch name:** `Long-press copy captions` · **Default:** `ON` · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Lets you long-press any moment caption to copy it straight to the Android clipboard, and extends Locket's built-in Group Chat Copy menu to copy captions on group moments.

## How it works

1. **Moment & overlay captions (`DynamicAnimatedText`):** `DynamicAnimatedText` is used exclusively by `Caption` (sent/received moment captions and overlay captions) and has zero overlap with `UnlimitedCaptionsPatch` (`BasicCaptionOverlayWrapperForSentOverlayItem`). The patch attaches `onLongPress` via `VolumeKeyModule.addListener.bind(mod, "locket:copy:" + text)`.
2. **Native bridge (`LocketBridgeDispatcher`):** Intercepts `locket:copy:<text>` in `VolumeButtonModule.addListener(String)V`, checks `LocketPatchesSettings.isActive("copy_text")` live, writes to `ClipboardManager`, and displays a `"Copied caption"` toast.
3. **Group moment captions (`getBodyText`):** Extends `getBodyText(body)` (used by Locket's built-in Group Chat Copy menu) so `type === "moment"` bodies return `body.moment?.caption ?? body.caption ?? ""` instead of an empty string.
