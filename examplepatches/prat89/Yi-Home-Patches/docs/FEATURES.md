# Feature guide

Patch names, descriptions and defaults are taken from the v0.2.2 release candidate Kotlin declarations. A default-enabled patch can still be deselected in Manager. Runtime settings may be separate from patch selection. Patch-provided runtime controls appear under **Morphe Settings** on the native App Settings screen; only successfully initialized installed controls are shown.

## General

| Patch | Default | Description |
| --- | --- | --- |
| Clone app | On | Installs YI Home Clone beside the original, with its own package, provider authorities, permissions and local app data. |

## Ads & Promotions

| Patch | Default | Description |
| --- | --- | --- |
| Hide Kami Cloud promotion | On | Hides the entire Kami Cloud card in Account, including Try Free, Purchase Another Plan and Order History. |
| Remove ads | On | Blocks ads, promotional popups and banners; disables advertising consent locally. Does not unlock paid features. |

## Appearance & Interface

| Patch | Default | Description |
| --- | --- | --- |
| Dark mode | On | Adds a Dark Mode switch to Morphe Settings (Android 12+). Uses Android Force Dark. |
| Hide Activity risk banner | On | Hides Know what matters / Unlock in Activity without changing risk filters or alerts. |
| Hide AI tab | On | Hides the AI button in bottom navigation and lets the remaining tabs distribute their width equally. |
| Hide Explore section | On | Hides the Explore heading and promotional cards on Home. |
| Hide floating assistant | On | Prevents creation of the floating support robot and its expandable feedback bubble. |

## Video & Playback

| Patch | Default | Description |
| --- | --- | --- |
| Auto-play SD card recordings | On (runtime setting Off) | Adds a persistent Morphe Settings switch. When enabled, eligible camera Activity events directly dispatch the native View on SD Card action before the first eligible draw, with a consistent loading screen and stable portrait header; when off, the original two-step flow and Delete action remain. Cloud playback is unchanged. |
| Default video quality | Off | Selects Auto or the highest supported live quality up to a per-camera preferred limit (SD, HD, FHD, 2K, 2.5K, 3K, 4K) on direct connections. |
| Digital zoom | Off | Adds local focal-point pinch-to-zoom and drag for the received single-camera image (1–4x). |
| Fix player overlay | On | Fixes playback-controls shade and restores the portrait video layout after rotation. |
| Fix SD card playback seeking | On (runtime setting On) | Adds an independent persistent Morphe Settings switch. When enabled, preserves the selected SD timestamp, discards superseded actions, and checks newly received playback frames every 200 ms, temporarily covers stale video with a shared native-style loading screen during seeking, and accelerates bounded retries through the stock player. Supports manual, autoplay and timeline paths on the classic camera player. |
| Picture-in-Picture | On | Adds an optional native Picture-in-Picture mode for single-camera preview (Android 8+). |
| Video quality selection | Off | Allows requesting available live video resolutions over a direct camera connection. Device support may vary. |
| Video stream information | Off | Adds an optional stream information button with live refresh of available playback statistics. |

## Dependencies and limits

Default video quality depends on Video quality selection. The other three opt-in patches are Digital zoom, Video quality selection, and Video stream information. PiP and local zoom target supported single-camera player paths. The quality feature is limited to direct live connections when the stock plan condition is not satisfied; compatibility and policy implications must be reviewed before public distribution. Stream information displays available data only; unsupported values may be unavailable. Dark mode uses Android Force Dark with scoped adjustments, not a complete rewrite of the app theme.
