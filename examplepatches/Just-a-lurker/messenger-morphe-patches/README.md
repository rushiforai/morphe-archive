# Messenger Morphe Patches

Ad-removal, QuickSnap removal, and coexist patches for Messenger on Android, built for [Morphe](https://morphe.software).

## Patches

Every patch is enabled by default and has no runtime settings. They target Messenger `589.0.0.118.98`.

- **Remove QuickSnap**: Removes Messenger's Locket-style ephemeral photo sharing (QuickSnap / Instants / S'more) from the inbox tray, corner peek, toolbar, jewels, widgets, activities, and push notifications.
- **Hide inbox and thread promotions**: Hides quick-promotion banners in Messenger's thread list and thread view, growth promotion units, Active Now and storage upsell banners, ad creation prompts, and Marketplace promos.
- **Hide business and marketing ads**: Disables Messenger marketing messages, business marketing messaging, Click-to-Messenger ad context banners, and professional-mode ad creation entry points.
- **Block ad telemetry**: Stops Limit Ad Tracking reports, advertiser-ID GraphQL uploads, Privacy Sandbox attribution pings, and ad impression lifecycle tracking.
- **Disable Audience Network**: Disables Audience Network activity components in Messenger's manifest.
- **Install beside Meta's apps**: Renames Meta's shared `FB_APP_COMMUNICATION` and `receiver.permission.ACCESS` permissions under `app.justalurker.` (matching `facebook-morphe-patches`) so patched Messenger and stock Meta apps can coexist cleanly.

## Usage

Use the standalone Messenger `589.0.0.118.98` APK (`arm64-v8a`, `nodpi`).

Click the button below, or manually add this repo URL to Morphe Manager: `https://github.com/Just-a-lurker/messenger-morphe-patches`

<a href="https://morphe.software/add-source?github=Just-a-lurker/messenger-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then open Messenger on Morphe Manager's **Apps** tab, tap **Patch**, and install the result. You can also download the `.mpp` directly from [Releases](https://github.com/Just-a-lurker/messenger-morphe-patches/releases).

Releases are signed. Morphe Manager remembers the signing key and refuses a bundle that was changed or swapped after publication.

## Supported patches

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/Just-a-lurker/messenger-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;6 patches total
<details open>
<summary>📦 Messenger&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**Package name:** `com.facebook.orca`

**🎯 Supported versions:**

| 589.0.0.118.98 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block ad telemetry](#block-ad-telemetry) | Stops Messenger's Limit Ad Tracking reports, advertiser-ID GraphQL uploads, Privacy Sandbox attribution pings, and ad impression lifecycle tracking. |  |
| [Disable Audience Network](#disable-audience-network) | Disables Audience Network components in Messenger's manifest so third-party ad SDK activities cannot start. |  |
| [Hide business and marketing ads](#hide-business-and-marketing-ads) | Disables Messenger marketing messages, business marketing messaging, Click-to-Messenger ad context banners, and professional-mode ad creation entry points. |  |
| [Hide inbox and thread promotions](#hide-inbox-and-thread-promotions) | Hides quick-promotion banners in Messenger's thread list and thread view, growth promotion units, Active Now and storage upsell banners, ad creation prompts, and Marketplace promos. |  |
| [Install beside Meta's apps](#install-beside-meta-s-apps) | Lets stock Facebook, Facebook Lite, Business Suite and Workplace install and update beside this re-signed Messenger. Without it, Android refuses one of them because they share two permissions with Messenger. Works as soon as you patch it in, with no switch. |  |
| [Remove QuickSnap](#remove-quicksnap) | Removes Messenger's Locket-style ephemeral photo sharing (QuickSnap / Instants / S'more) from the inbox tray, corner peek, toolbar, home drawer, jewels, widgets, and push notifications. |  |

</details>

<!-- PATCHES_END -->

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
