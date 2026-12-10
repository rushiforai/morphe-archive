# Custom quick reactions

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["quick_reaction_params"]`:

1. **Zero-String-Table Emoji Construction (`quickReactionParams`):** Tokenizes your configured emoji list into grapheme clusters via `BreakIterator.getCharacterInstance(Locale.ROOT)` and constructs each emoji string at runtime with `String.fromCodePoint(...)` (supporting multi-codepoint variation selectors like `❤️` and ZWJ sequences without modifying the HBC string table).
2. **Pinned Order (`pinOrder`):** Sets `suggestions_enabled = false` when `pinOrder` is `true` so `EmojiFrequencyProvider` calls `getDefaultReactions(config, count)` directly instead of reordering your bar by usage frequency.

## Configurable Patch Options

- `emojis`: space- or comma-separated list of `1–9` emojis (`default: "❤️ 🔥 😂 😭 💀"`)
- `pinOrder`: keep custom emojis in exact order (`default: true`)

## Notes

- **Defaults OFF in Settings:** Patch is included by default (`default: true`), while its in-app **Custom quick reactions** switch defaults **OFF** in **Akira Patches** so stock frequency-ranked reactions stay untouched until you opt in (`Restart` required).
- Friends see the exact reaction emoji you send (`reactToMoment` transmits the Unicode emoji string directly).
