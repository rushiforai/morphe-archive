# Arkert Patches

Personal Android patches compatible with Morphe.

## About

Arkert Patches is an independent collection of Android application patches
built with the Morphe framework. The project uses AI-assisted tools for parts of the research, implementation,
and documentation.

The project currently supports **Comunio** and **kicker**.
See [Comunio](docs/comunio.md) and [kicker](docs/kicker.md) for
version-specific patch coverage and test limitations.

This project is not affiliated with or endorsed by
the Morphe project or the developers of the patched apps.

### How to use these patches

Use the button below or manually add this repository URL in Morphe Manager:
https://github.com/Arkert/arkert-patches

<a href="https://morphe.software/add-source?github=Arkert/arkert-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.4.3](https://github.com/Arkert/arkert-patches/releases/tag/v1.4.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;10 patches total
<details open>
<summary>📦 Comunio&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**Package name:** `de.herrenabend_sport_verein.comuniodroid`

**🎯 Supported versions:**

| 1.12.86 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Collapse Bottom Ad Slot](#collapse-bottom-ad-slot) | Collapses Comunio's bottom ad-only layout container to reclaim space. |  |
| [Disable Interstitial Prefetch](#disable-interstitial-prefetch) | Prevents Comunio from preloading AdMob, Ad Manager/Prebid and Ogury fullscreen ads. |  |
| [Hide Ad-Free Upsell](#hide-ad-free-upsell) | Hides the in-app purchase announcement for ad-free packages. |  |
| [Hide Banner Ads](#hide-banner-ads) | Prevents banner advertisements from loading in Comunio. |  |
| [Hide Fullscreen Ads](#hide-fullscreen-ads) | Prevents interstitial ads from interrupting Comunio. |  |
| [Hide Top Announcements](#hide-top-announcements) | Hides top announcements, including possible Plus promotions; may also hide important notices. |  |

</details>

<details open>
<summary>📦 kicker&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**Package name:** `com.netbiscuits.kicker`

**🎯 Supported versions:**

| 7.15.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide Kicker In-Feed Ads](#hide-kicker-in-feed-ads) | Suppresses native advertisement rendering in article and feed lists. |  |
| [Hide Kicker Interstitial Ads](#hide-kicker-interstitial-ads) | Prevents kicker interstitials from loading and interrupting navigation. |  |
| [Hide Kicker Sticky Ads](#hide-kicker-sticky-ads) | Stops sticky bottom advertisements from being added to the screen. |  |
| [Skip Kicker Media Prerolls](#skip-kicker-media-prerolls) | Skips video and audio ad tags for kicker 7.15.2. |  |

</details>

<!-- PATCHES_END -->

## 📜 License

Arkert Patches is licensed under the [GNU General Public License v3.0](LICENSE).
