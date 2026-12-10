# Skip onboarding tours

- **Patch name:** `Skip onboarding tours`
- **Category:** `Interface`
- **Default:** `false` (off by default)
- **Runtime toggle:** Settings → Akira patches (`skipOnboardingTours`, enabled by default when built into the APK)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`SkipOnboardingToursPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/SkipOnboardingToursPatch.kt)

## What It Does

Suppresses blocking first-run spotlight tours and intro popups on fresh installs or new accounts:

- `/home` and `/advent` spotlight tour overlays (`HOME_TOUR_SEEN_PREFIX`, `ADVENT_TOUR_SEEN_PREFIX`).
- Delayed 1.5s map chest / welcome chest auto-popups (`CHEST_DIALOG_SEEN_PREFIX`, `WELCOME_CHEST_SEEN_PREFIX`).
- Code Duel battle intro modal (`STORAGE_KEYS.duelIntroSeen`), starting matchmaking immediately.

## How It Works

Guards the Home/Advent tour `useEffect` (`a7ce5bf7446cae27.js` / `a0d797de8a47d864.js`), the map chest async timer in the same chunk, and the Code Duel intro modal check (`115cfd76b17db542.js` / `c710362f17c95802.js`) with `AkiraRuntime.enabledExpr("skipOnboardingTours")`.
