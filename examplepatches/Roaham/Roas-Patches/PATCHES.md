# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## GitHub (com.github.android)

**Supported versions:** `1.289.1`

| Patch | Details |
|---|---|
| **Browser Features Bridge** | Integrates web-only tools (github.dev, Actions/CI, Insights, Network, Repo Settings, DeepWiki, Star History, Blame, clone, ZIP, raw URL) natively into Repository and File overflow menus, and enhances GitHub's built-in WebView with Catppuccin Mocha / system24 CSS and desktop UA toggle. |
| **Catppuccin Mocha Theme** | Applies the Catppuccin Mocha color palette to GitHub Mobile's dark theme XML resources with configurable accent color.<br><sub>Options: Accent color, AMOLED pure black background, system24 sharp corners (0dp)</sub> |
| **Remove tracking permissions** | Removes advertising ID, AdServices attribution, and Play install referrer permissions from AndroidManifest.xml and lets you disable GitHub's internal analytics and crash reporting from Settings -&gt; Roa's Patches. |
| **TUI Quick Dock** | Optional floating [gh+] quick dock overlay (disabled by default; all features are natively integrated into GitHub's Explore, Repository/File menus, and Settings). |
| **Trending &amp; Discovery Feed** | Integrates a daily/weekly/monthly multi-source trending feed (GitHub Trending, OSS Insight, GitHub Search, Hacker News) with live filtering directly inside GitHub's Explore -&gt; Trending screen (trending+ \| native \| web hub). |
| **Unlock developer settings shortcut** | Adds shortcuts inside Settings -&gt; Roa's Patches to launch GitHub's hidden DeveloperSettingsActivity, TestingSettingsActivity, Copilot overrides, and Mocked API responses. |

---

## Google Antigravity (com.google.android.apps.antigravity)

**Supported versions:** `2026.12.18.1048586977`

| Patch | Details |
|---|---|
| **Android 11 compatibility** | Lowers minSdkVersion to Android 11 (API 30) and shims Android 12-14 (API 31-34) framework calls so Google Antigravity runs on Android 11, 12, and 13 devices. |
| **MicroG support** | Routes Google Play Services and Google account auth calls in Google Antigravity to Morphe MicroG (8.0.2+ recommended for GoogleAuthAangService) with package signature spoofing.<br><sub>Options: MicroG / GmsCore vendor, Target package name</sub> |

---
