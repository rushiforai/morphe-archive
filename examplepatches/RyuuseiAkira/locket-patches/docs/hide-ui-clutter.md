# Hide UI clutter & prompts

**Patch name:** `Hide UI clutter & prompts` · **Default:** `ON` · **In-App Settings:** `Restart` (under **APPEARANCE**)

Consolidates Locket's UI clutter & promotional hiding switches into one Morphe patch while keeping all three features independently toggleable in **Akira Patches → APPEARANCE**:

- **Hide upgrade and invite prompts** (`hide_upsells`, default ON in Settings): hides Gold subscription buttons, feature discovery popups, settings upsells, and rewarded referral prompts.
- **Hide Rollcall banners** (`hide_rollcall_banners`, default OFF in Settings): hides intrusive Rollcall promotional banners on Home and Profile without affecting friends' Rollcall posts.
- **Hide History friend suggestions** (`hide_history_friend_card`, default OFF in Settings): removes injected friend-suggestion cards from History and dismisses nagging QR & username discovery tooltips.

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Hide upgrade & invite prompts** | `hideUpgradePrompts` | `true` | Includes Gold subscription/referral upsell hiding |
| **Hide Rollcall promotional banners** | `hideRollcallBanners` | `true` | Includes Home & Profile Rollcall banner hiding |
| **Hide History friend-suggestion cards & tooltips** | `hideHistoryFriendCard` | `true` | Includes History friend-suggestion card & tooltip hiding |
