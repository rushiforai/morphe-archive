# Fyens Stiftstidende

`dk.fyensstifts.areader`, `COMPATIBILITY_FYENS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.fyensstifts.areader 15.32 (versionCode 2012312710, Google Play
arm64-v8a split set merged with APKEditor; launcher label "Fyens Stiftstidende"; Play
app-signing key d2a6e458...d518). PugPig Bolt reader, same platform as Nordjyske, so the
Nordjyske "Disable ads", "Disable telemetry" and "Unlock articles" patches apply unchanged.
Smoke-tested; not run on a device.

## Newer notes

2026-12-26: "Article line spacing" (off by default), same patch and same code as in Nordjyske; see nordjyske.md.
Not in stock: the dex has the app's font size key and no string with "linespac", "line_spac" or "line_height".
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator 2.0
gives lines 84 px apart against 63 in stock, with the same text size.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
