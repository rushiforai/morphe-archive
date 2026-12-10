# Hide upgrade prompts

- **Patch name:** `Hide upgrade prompts`
- **Category:** `Interface`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`hideUpgradePrompts`, enabled by default)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`HideUpgradePromptsPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/HideUpgradePromptsPatch.kt)

## What It Does

Removes free-user upgrade prompts across the app without altering `isFreeUser` globally (all 4 rules respect `AkiraRuntime.enabledExpr("hideUpgradePrompts")`):

1. **Streak screen (`/streak`):** Matches `STREAK_FREEZE_UPSELL_REGEX` (`b483c9d6d2ec3f10.js`) to hide the `"No streak freeze left!"` / `"Explore plans"` upsell card.
2. **Code Duel (`/duel`):** Matches `DUEL_GO_UNLIMITED_REGEX` (`115cfd76b17db542.js` / `c710362f17c95802.js`) to hide the `"Go unlimited"` link while keeping the daily cap countdown visible.
3. **Daily Quests (`/daily-quests`):** Matches `DAILY_QUESTS_UPSELL_REGEX` (`34a79341bd08fd87.js` / `4cb35f04f9988c30.js`) to hide the `"Unlock quests"` paywall CTA button.
4. **Profile → Settings:** Matches `SETTINGS_BILLING_BUTTON_REGEX` (`1b17b77b40879706.js` / `984f4c4ffdf78e37.js`) to hide the **Billing** button while keeping the sibling **Akira patches** menu row visible.
