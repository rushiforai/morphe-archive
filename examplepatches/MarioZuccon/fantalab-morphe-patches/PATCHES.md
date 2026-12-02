# Patches

Generated from `patches-list.json` for version 1.0.0 (v1.0.0).

## FantaLab Manager (`com.fantalab.app`), 2.11.6

7 patches.

| Patch | Description | Default |
|---|---|---|
| **Block promotional popups** | Suppresses the Manager-mode plan push and the live-stream promos shown over FantaLab: the "TRY THE MANAGER MODE" dialog and banner, the premium upsell modal, the floating "GO TO THE LIVE" widget and the Manager-mode live takeover. Alerts, confirmations and the real live/Manager features keep working. | yes |
| **Change package name** | Changes the app package name so the patched app installs next to the original one instead of replacing it. Each cloned install must use a unique package name. Cloning does not work with every app and can break features that depend on the original package name (Google sign-in, Play Billing, deep links). | no |
| **Clean home screen** | Hides the promotional cards from the FantaLab Asta dashboard: the Magic Auction card with its FREE ACCESS badge and x/10 counter, the Live Auctions strip and the news cards row. The Data Center and Serie A tiles, the bottom navigation and the auction screens themselves are not modified. | no |
| **Disable CodePush (use embedded bundle)** | Makes the app run the JS bundle shipped in the APK instead of the CodePush bundle downloaded into app data, and disables the CodePush deployment key so no OTA bundle is fetched. Required for the premium patch to take effect. | yes |
| **Disable analytics** | Stops the app's usage analytics. The JS event queue that reports events to FantaLab's collector is disabled, and the Facebook App Events logger is neutralised, including its automatic launch and session events. Login, push messaging, Remote Config and crash reporting keep working. | no |
| **Hide Manager button** | Removes the floating FLM button from the bottom-right corner of the FantaLab main screens. | no |
| **Unlock premium** | Unlocks the client-side premium gates of FantaLab Manager: the data tables that the app hides behind its `locks` map and the Redux premium selectors. Server entitlements and server-side operations are untouched. | yes |

### Block promotional popups

Suppresses the Manager-mode plan push and the live-stream promos shown over FantaLab: the "TRY THE MANAGER MODE" dialog and banner, the premium upsell modal, the floating "GO TO THE LIVE" widget and the Manager-mode live takeover. Alerts, confirmations and the real live/Manager features keep working.

| Option | Type | Default | Required | Description |
|---|---|---|---|---|
| `blockDynamicPopups` | `kotlin.Boolean` | `false` | no | Hide the server-driven per-page pending modal. Off by default because the same channel can carry non-promotional announcements. |
| `blockLivePromos` | `kotlin.Boolean` | `true` | no | Hide the floating "GO TO THE LIVE" widget, the automatic Manager-mode live takeover and the demo live banner. The live screens stay reachable manually. |
| `blockUpsellPopups` | `kotlin.Boolean` | `true` | no | Hide the Manager-mode plan push: the "TRY THE MANAGER MODE" dialog, the contextual Manager banner and the premium upsell modal. |

### Change package name

Changes the app package name so the patched app installs next to the original one instead of replacing it. Each cloned install must use a unique package name. Cloning does not work with every app and can break features that depend on the original package name (Google sign-in, Play Billing, deep links).

| Option | Type | Default | Required | Description |
|---|---|---|---|---|
| `packageName` | `kotlin.String` | `com.fantalab.app.morphe` | yes | Package name of the cloned FantaLab app. |
| `updatePermissions` | `kotlin.Boolean` | `true` | no | Update the custom permissions declared by the app. Fixes installation conflicts, but can break features in certain apps. |
| `updateProviders` | `kotlin.Boolean` | `true` | no | Update the content provider authorities declared by the app. Required, because two installed apps cannot share an authority. |

### Clean home screen

Hides the promotional cards from the FantaLab Asta dashboard: the Magic Auction card with its FREE ACCESS badge and x/10 counter, the Live Auctions strip and the news cards row. The Data Center and Serie A tiles, the bottom navigation and the auction screens themselves are not modified.

| Option | Type | Default | Required | Description |
|---|---|---|---|---|
| `hideLiveAuctionsCard` | `kotlin.Boolean` | `true` | no | Hide the "Live Auctions" section, with its count and auction cards, from the Asta dashboard. |
| `hideMagicAuctionCard` | `kotlin.Boolean` | `true` | no | Hide the Magic Auction card with its FREE ACCESS badge and x/10 participant counter. |
| `hideNewsCards` | `kotlin.Boolean` | `true` | no | Hide the news cards row on the Asta and Stagione tabs, including its "All News" header. The full news page is not modified. |

