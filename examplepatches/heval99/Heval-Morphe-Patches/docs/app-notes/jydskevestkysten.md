# JydskeVestkysten

`dk.jydskevestkystenmain.areader`, `COMPATIBILITY_JYDSKEVESTKYSTEN`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.jydskevestkystenmain.areader 15.32 (versionCode 2012312710,
Google Play arm64-v8a split set merged with APKEditor; launcher label "JydskeVestkysten";
Play app-signing key 0502eeee...e23c). PugPig Bolt reader, same platform as Nordjyske; the
same three patches apply. Smoke-tested; not run on a device.

## Newer notes

2026-12-26: "Article line spacing" (off by default), same patch and same code as in Nordjyske; see nordjyske.md.
Not in stock: the dex has the app's font size key and no string with "linespac", "line_spac" or "line_height".
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator 2.0
is clearly wider, with the same text size.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
