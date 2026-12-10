# Hide History friend suggestions

**Patch name:** `Hide UI clutter & prompts` *(sub-feature: Hide History friend suggestions)* · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Restart` (under **APPEARANCE**)

Removes injected "Add Friends" suggestion cards from the History feed and marks QR discovery and add-by-username tips as already dismissed for a clean, distraction-free History stream.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidHistoryFriendCardEnabled`, `androidUsernameTipEnabled`, `getDismissedHomeQrCodeDiscoveryTooltip`, `getDismissedProfileQrCodeDiscoveryTooltip`, `getDismissedAddByUsernameTip`)

## How it works

1. Guards five client-side prompt gates behind `RNFBConfigModule["android_history_friend_card_enabled"]` via `HermesMutation.GuardWithRNFBConfig`:
   - `androidHistoryFriendCardEnabled()` -> `false`
   - `androidUsernameTipEnabled()` -> `false`
   - `getDismissedHomeQrCodeDiscoveryTooltip()` -> `true`
   - `getDismissedProfileQrCodeDiscoveryTooltip()` -> `true`
   - `getDismissedAddByUsernameTip()` -> `true`
2. Keeps your History timeline focused strictly on friends' moments without injected suggestion cards or recurring tooltips.
3. Starts **OFF** in **Akira Patches → APPEARANCE** (takes effect on restart).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
