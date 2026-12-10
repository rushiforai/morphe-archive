# Long-press copy captions

**Patch name:** `Caption overlays, polls & copy` *(sub-feature: Long-press copy captions)* · **Default:** `ON` · **In-App Settings:** `Live` (under **CAPTIONS**)

Lets you long-press any moment caption to copy it straight to the Android clipboard, and extends Locket's built-in Group Chat Copy menu to copy captions on group moments.

## How it works

1. **Moment & overlay captions (`DynamicAnimatedText`):** `DynamicAnimatedText` is used by `Caption` (sent/received moment captions and overlay captions) and has zero overlap with `UnlimitedCaptionsPatch` (`BasicCaptionOverlayWrapperForSentOverlayItem`). The patch attaches `onLongPress` via `VolumeKeyModule.addListener.bind(mod, "locket:copy:" + text)`.
2. **Interactive caption pill opt-out (`OverlayItem` → `Caption` → `DynamicAnimatedText`):** Interactive `OverlayItem` caption pills (the Captions picker sheet, `NowPlayingButton`, and the Post-Capture carousel) tag their child `Caption` props with `toBeShowedOnCaptionsSheet = true`, which `Caption` forwards to `DynamicAnimatedText`. When that flag is truthy, `DynamicAnimatedText` skips attaching `onLongPress` so tapping directly on a caption pill's text always selects the overlay cleanly without a nested text responder swallowing the press, while History and Chat moment captions keep live-toggleable long-press copy.
3. **Native bridge (`LocketBridgeDispatcher`):** Intercepts `locket:copy:<text>` in `VolumeButtonModule.addListener(String)V`, checks `LocketPatchesSettings.isActive("copy_text")` live, writes to `ClipboardManager`, and displays a `"Copied caption"` toast.
4. **Group moment captions (`getBodyText`):** Extends `getBodyText(body)` (used by Locket's built-in Group Chat Copy menu) so `type === "moment"` bodies return `body.moment?.caption ?? body.caption ?? ""` instead of an empty string.
