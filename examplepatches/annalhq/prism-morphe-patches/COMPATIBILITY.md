# NewX and Piko compatibility

## NewX 12.54.3-prod.01

Prism targets the stock arm64 XAPK with version code `312543001` and minimum Android API 32. The base APK and splits passed signature verification against the signer of the earlier stock fixture.

Morphe Patcher 2.9.2 applied the Grok replacement, dedicated inline action, and share-sheet action in memory with Piko’s `3.14.0-dev.1` bundle. These checks exercised the inline download and custom sharing-domain combinations and verified registration of the two inline settings. A rebuilt APK and on-device behavior remain unverified for this target. [Piko v3.14.0-dev.1](https://github.com/crimera/piko/releases/tag/v3.14.0-dev.1)

## NewX 12.53.0-prod.01

Validation used Morphe Desktop `2.9.0`, Piko `3.13.0`, and the stock arm64 NewX `12.53.0-prod.01` split archive with version code `312530001`. The archive requires Android API 32. Morphe reports a minimum SDK mismatch because upstream Piko declares API 29 for this target. [Piko v3.13.0](https://github.com/crimera/piko/releases/tag/v3.13.0)

| Patch selection | APK rebuild |
| --- | --- |
| Prism inline action | Passed |
| Piko defaults for this fixture (51 patches) | Passed |
| Piko defaults and Prism inline action (52 patches) | Passed with both bundle input orders |
| Piko defaults, NewX Clone, and Prism inline action (53 patches) | Passed using `com.twitter.android.piko` |

The default Piko selection includes Client-side bookmark folders, Customize inline actions, Inline download button, Customize post menu items, Customize media menu items, Custom sharing domain, Hide profile Grok button, Feature switch overrides, Theme, and Custom font. APK inspection checked the inline post callback, Prism resources, and a single **Prism → Connection** registration under Piko Settings. In the Clone build, the APK manifest and resource table both use `com.twitter.android.piko`. The signed combined build with Piko defaults passed Android SDK DEX and APK verification.

### In-memory patch checks

| Prism configuration | Piko patch | Result |
| --- | --- | --- |
| Replace Grok | Inline download button | Applied and registered the replacement toggle. |
| Dedicated inline action | Inline download button | Applied and registered the visibility toggle. |
| Replace Grok with share action | Custom sharing domain | Applied with both patches selected. |
| Share action with inline disabled | None | Applied to the stock base APK in memory. |

The APK rebuilds above covered the original Grok replacement. The in-memory checks covered the later placement hooks and setting registration. Theme changes, narrow layouts, switching after restart, and live Prism capture remain unverified on-device.

## Inline Grok availability

Piko's **Hide profile Grok button** changes the profile-header model. Prism replaces the post's dedicated inline Grok action. Piko's **Customize inline actions** filters the ordinary action list, and **Inline download button** adds an entry to that list. [Profile Grok patch](https://github.com/crimera/piko/blob/v3.13.0/patches/src/main/kotlin/app/crimera/patches/newx/misc/profileheader/HideProfileGrokButtonPatch.kt) · [Inline action filter](https://github.com/crimera/piko/blob/v3.13.0/patches/src/main/kotlin/app/crimera/patches/newx/misc/inlineactions/CustomizeInlineActionsPatch.kt) · [Inline download patch](https://github.com/crimera/piko/blob/v3.13.0/patches/src/main/kotlin/app/crimera/patches/newx/misc/inlineactions/InlineDownloadButtonPatch.kt)

Replace Grok is unavailable on a post when NewX omits the inline Grok slot. The combined APK still checks `grok_android_analyze_timelines_enabled` in the native eligibility check. A Piko override that sets it to `false` makes posts ineligible for that slot. NewX also applies its native placement and post eligibility checks.

## Network isolation

The extension sends pairing, device rename, catalog, and capture requests to the configured Prism origin. Local tests covered pairing, renaming, credential reload, duplicate responses, and isolation from process-wide cookies and redirects. [Prism capture API](extensions/extension/PRISM_API.md)
