# Monthly Rewind 24/7

**Patch name:** `History feed, timestamps & reactions` *(sub-feature: Monthly Rewind 24/7)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Unlocks Locket's time-gated Monthly Rewind video recap generator and Journal banner every day of the month instead of only during the brief end-of-month window.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidWidgetRewindMonthlySchedule`) + `LocketPatchesRuntime`

## How it works

1. **Dynamic 24/7 schedule injection (`LocketPatchesRuntime`):**
   - Computes a schema-validated monthly schedule JSON matching `RewindScheduleJsonCodec` whose active window spans the entire current calendar month with zero boundary overlap, and exposes the boolean guard on `RNFBConfigModule["widget_rewind_monthly_schedule"]` alongside the dynamic JSON string on `RNFBConfigModule["RewindScheduleJsonCodec"]`.
2. **Hermes runtime guard (`UnlockMonthlyRewind247`):**
   - Relocates `androidWidgetRewindMonthlySchedule` and checks `RNFBConfigModule["widget_rewind_monthly_schedule"]` at entry.
   - When **Monthly Rewind 24/7** is active, loads the dynamic schedule string from `RNFBConfigModule["RewindScheduleJsonCodec"]` and jumps straight into Locket's own `RewindScheduleJsonCodec.safeParse(...)` path so the parsed schedule passes all client validation cleanly.
   - When disabled or paused in Settings, falls through to stock Remote Config fetching.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
