# Unlock Groups, Rollcall & Birthday

**Patch name:** `Unlock Groups, Rollcall & Birthday` · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Unlocks Locket's staged and region-gated social Remote Config features — Groups Chat & creation (with configurable member cap), Rollcall & Rollcall Notifications V2, Privacy Choices settings, upload failure alerts, raised client friend cap, and Birthday frames/profile menu — all guarded live behind Akira Patches Settings.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`, 8 dynamically located Remote Config getters) + `LocketPatchesRuntime`

## Options

| Option | Key | Default | Values / Range | Description |
|---|---|---|---|---|
| **Group member cap** | `groupsUserLimitCap` | `30` | `10–100` (presets `15`, `30`, `50`, `100`) | Client-side maximum member limit allowed when creating or managing Groups (`groups_user_limit`). |
| **Client friend cap** | `clientMaxFriendsCap` | `50` | `20–100` (presets `20`, `50`, `75`, `100`) | Client-side maximum friend cap checked in UI flows (`max_friends_count`; server limits still apply). |
| **Unlock Birthday frames & profile menu** | `unlockBirthdayConfig` | `true` | `true` / `false` | Enables Locket's Birthday profile menu entry and birthday frame overlay (`birthday_feature_config`). |

All options can be customized inside **Akira Patches → FEED & PRIVACY** without repatching.

## How it works

1. **Master runtime gate (`RNFBConfigModule["android_rollcall_enabled"]`):** Every getter falls straight through to stock Remote Config when the patch is toggled **OFF** or **Pause all patches** is active.
2. **8 guarded Remote Config getters (`GroupsAndRollcallRewriter`):**
   - `groupsFeatureMode` → `"enabled"`
   - `groupsUserLimit` → configured `groups_user_limit` integer cap (`default: 30`)
   - `androidRollcallEnabled` → `true`
   - `androidRollcallNotificationsV2Enabled` → `true`
   - `androidPrivacyChoicesSettingEnabled` → `true`
   - `androidUploadFailureNotificationEnabled` → `true`
   - `maxFriendsCount` → configured `max_friends_count` integer cap (`default: 50`)
   - `getBirthdayFeatureConfig` → two-level guard (master switch + `birthday_feature_config`) returning `{ profile_menu: true, prompt_interval: null, show_frame: true }`.
3. **Clean coexistence:** Does not collide with **Hide UI clutter & prompts** (`android_rollcall_banner_config`) or **Streak & nudge silencer** (`streak_count`).
