# Locket: names, pins, private upload, filters, camera, widget, low-data

Target: Locket Widget 2.6.2 (688). Approved in conversation on 2026-12-24.

**Why:** the owner wants closest friends first everywhere, more control over who sees or appears, and richer capture tools.

## Features (each its own patch, with a Locket Extra switch)
1. **Names:** second line under the friend's name: `dinokhoa - UID:abcxyz`. Tap to copy. Replaces the floating label, which does not render.
2. **Pins:** long-press a friend or group to pin. Pins first in the friend list ("locket list" = friend list), send row, History friend picker and chats. The History feed stays in date order.
3. **Widget friends:** choose who can appear; other posts leave the current photo in place.
4. **Widget double-tap:** sends a yellow heart, brief confirmation. A single tap opens Locket about 0.3 s later.
5. **Private:** "Only me" in the send row, never preselected. Uses the app's own self-only upload flag.
6. **Dual camera:** simultaneous where supported, otherwise back then front. Movable, swappable inset. Photos only.
7. **Crop and rotate:** on the review screen, photos only.
8. **Level line:** yellow when level, never in the photo.
9. **Battery:** caption card plus `{battery}` in Custom Captions Studio, fixed at capture.
10. **Low-data mode:** on metered networks load thumbnails, stop autoplay, tap for full quality.
11. **Filters:** Mono, Noir, Soft Gray, Pixelated, `.cube` import, in Camera Styles. Applied to the captured photo.

## Approaches
- Separate patches (picked): each can fail or be left out alone. One combined patch would be less code but all-or-nothing.
- Native rows and state for names/pins/private (picked) over floating views, which already proved unreliable.

## Constraints
- Private uploads still reach Locket's servers.
- Testing: "Only me" posts are allowed from the emulator account; test hearts only to toidicakhia and Dino Khoa.

## Added on request, 2026-12-24
12. **Account switcher:** Accounts screen in Locket Extra: add, switch, remove. Each account's login and local data are kept in app-private storage; switching restarts Locket. Only the active account receives notifications and widget updates.
