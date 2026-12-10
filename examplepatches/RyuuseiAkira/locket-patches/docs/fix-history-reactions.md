# Fix reactions in History

**Patch name:** `History feed, timestamps & reactions` *(sub-feature: Fix reactions in History)* · **Default:** `ON` · **In-App Settings:** Status indicator (always-on server bugfix; `keepReactionAnimations` configurable at patch time)

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`)

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Keep reaction animations** | `keepReactionAnimations` | `true` | Keeps emoji reaction rain visible even when Android *"Remove animations"* (`animator_duration_scale = 0`) is enabled. |
| **Double-tap reaction emoji** | `defaultDoubleTapEmoji` | `"❤️"` | Default emoji sent when double-tapping a History moment (enable **Double-tap to quick-react** in Akira Patches Settings). |

## Mechanism

1. **Server registration fix (`ReactionSelectorWithEmojiPicker`):**
   - Locket's History reaction bar builds the `reactToMoment` payload `{ moment_uid, owner_uid, reaction, intensity }` without `from_memory: true`, causing the backend to ignore reactions on past moments despite returning HTTP 200.
   - `FixHistoryReactionPayload` structurally locates the unique `reactToMoment` send generator containing `LoadParam rX, 3` feeding `PutNewOwnById(..., "intensity")` right after `owner_uid` and `reaction`.
   - It repurposes a non-overlapping 11-byte identifier slot to `"from_memory"` (updating the HBC v96 identifier hash table), replaces `LoadParam rX, 3` with `LoadConstTrue rX; AsyncBreakCheck`, and points `PutNewOwnById` at `"from_memory"`.
   - Live catch-up, poll, and chat reactions remain untouched.
2. **Keep reaction animations (`KeepReactionAnimations`):**
   - Reanimated skips emoji rain animations when Android's system *"Remove animations"* setting is active unless `reduceMotion: "never"` (`ReduceMotion.Never`) is passed on the timing config.
   - `HistoryReactionRewriter.applyKeepReactionAnimations` dynamically locates the unique anonymous `AnimatedEmojiV2` reaction timing function (`Easing` / `in` / `quad` / `easing` / `withDelay` / `intensity` / `onFinished`, distinct from `componentDidUpdate`), matches `Easing.in(Easing.quad) -> PutNewOwnById(cfgObj, rRes, "easing")`, and injects `LoadConstString("never") + PutNewOwnById(cfgObj, rScratch, "reduceMotion")` (reusing `rRes` with zero `frameSize` growth when unconditionally overwritten next, or expanding `frameSize` safely otherwise).
