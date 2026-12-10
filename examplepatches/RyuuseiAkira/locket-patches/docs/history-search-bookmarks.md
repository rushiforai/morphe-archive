# History search, filters & bookmarks

**Patch name:** `History search, filters & bookmarks` · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**); Quick-action pill toggles apply **Live** (under **MASTER → Quick-action pill**)

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`HistorySearchAndBookmarksRewriter`) + DEX (`VectorDrawableManager.setResourceName` → `LocketBrandIcons`) + `LocketBookmarkStore`, `LocketBookmarksDialog`, `LocketHistoryFilterDialog`, `LocketGridDrawable`

## Mechanism

1. **Live History Search & Filters (`LocketHistoryFilterDialog`):**
   - Filters both the vertical History pager (`HistoryProvider`) and the 3-column Grid (`HistoryScreen`) live by caption/overlay keyword text, media type (`All` / `Photos` / `Videos`), date range, and bookmarked-only mode.
2. **Bookmarks Vault & Native Bookmarks Feed Mode (`LocketBookmarkStore`, `LocketBookmarksDialog`):**
   - Bookmarks moments with full captions and multi-overlays, caption-pill photo export, and offline cached photo & video backups (`LocketBookmarksDialog` accessible from **Tools → Bookmarks Vault** or Share/overflow menus).
   - Native **Bookmarks feed mode** merges offline/expired bookmark snapshots into Locket's History feed and shows translucent **Bookmarks** / **Search** mode indicator pills below the quick-action pill (tap pill to clear).
3. **Floating Quick-Action Pill (History & Camera Viewfinder):**
   - **History pill (3 icons):** unified **Bookmark** ribbon (`bookmark-outline` → filled gold `bookmark-filled` when saved; tap to bookmark/unbookmark, hold `350 ms` for Bookmarks Feed mode), **Search** (tap to filter, hold to clear active search), and **Add to VIP** (tap on a friend's moment to confirm VIP auto-save). Smoothly fades out during pinch-to-zoom (`historyZoomStyle`) and hides automatically in Z Flip cover mode.
   - **Viewfinder top pill (2 icons):** **Bookmark** (tap for Bookmarks Feed mode) and **Search** (tap for History Search & Filter) centered at the top of the camera viewfinder via `LocketGridDrawable`.
   - All pill visibility toggles (`Quick-action pill`, `Bookmark button`, `Search button`, `Add to VIP button`) apply live under **Akira Patches → MASTER → Quick-action pill**.
4. **Share & Overflow Custom Category:**
   - Adds a sorted **Custom** tile category (`Bookmark`/`Saved`, `Bookmarks` vault, `Search`) inside History Share and overflow sheets (`TileGrid` / `openHistoryOverflow`), aliasing `bookmark-outline` / `bookmark-filled` cleanly via `LocketBrandIcons`.
