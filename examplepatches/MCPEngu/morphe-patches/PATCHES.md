# Patches

> Generated from `patches-list.json` — **v1.0.1** (`main`) · **13 patches** across **2 apps** · back to [README](README.md)

---

## Bitwarden (com.x8bit.bitwarden)

| Patch | Details |
|---|---|
| **Allow patched browser passkeys** | Adds patched/cloned browsers to Bitwarden's assets/fido2_privileged_community.json allowlist so passkeys work with re-signed browsers builds.<br><sub>Options: Browser package names, Signing certificate SHA-256 fingerprints</sub> |

---

## Samsung Browser (com.sec.android.app.sbrowser)

**Supported versions:** `31.0.2.63`

| Patch | Details |
|---|---|
| **Clone Samsung Browser** | Renames the app and its package ID so the patched build installs side by side with stock Samsung Browser.<br><sub>Options: App name, Package name</sub> |
| **Developer tools** | Adds a "Developer tools" item to Samsung's "Layout and menus" customization: on by default in the More menu, hideable, reorderable, and draggable to the toolbar as a button (the arrangement is saved by the browser itself). Opens full Chrome DevTools (Elements, Console, Sources, Network, Performance, Memory, Application, ...) for the current tab in a new devtools://devtools/bundled/devtools_app.html tab. Also renames the browser's DevTools socket so the patched app works alongside the stock Samsung Browser. The frontend for Samsung Browser 31.0.2.63 is bundled and served locally. |
| **Disable telemetry and analytics** | Stops and removes Samsung Analytics (SALogging/DiagMon), Samsung Browser usage and statistics logs (SILog), Context Survey logs (AppLogging), activation telemetry, Chromium UMA metrics, Firelog telemetry, and crash reports while keeping Sync, Galaxy AI, Samsung Account, and other services intact. |
| **Enable Galaxy AI** | Enables all Galaxy AI and Browsing Assist features (Summarize, Full-page Translate, Read highlights aloud, Ask AI, Video Summarize, and Drawing/Image Assist where supported) on low-end Samsung and non-Samsung devices via the Cloud SCS gRPC bridge, offline extractive Summarize/Read Highlights Aloud, disk-cached &amp; on-device fallback Translate, and Android &lt;15 resource fallbacks. |
| **Enable extensions** | Enables Samsung Browser's extension system end to end: keeps the SIX runtime on independently of the remote config, keeps sideloaded CRX extensions installed, opens extension options pages through the browser's own tab API, provides the internet://extensions page and its extension details (including Allow User Scripts, site access and file URL access), adds the Add-ons sub-menu in the More menu, enables native Chrome Web Store install, and exposes the chrome.userScripts extension API. |
| **Fix Samsung Account and Cloud Sync** | Fixes non-cloned APK installation conflicts and bridges Samsung Account (auto-detecting system account access or routing via built-in OAuth2 PKCE), full Samsung Cloud RPC &amp; HTTPS sync (Open Tabs, Bookmarks, Saved Pages, Quick Access, History), and Samsung Pass (native Android Autofill Framework &amp; Credential Manager). |
| **Remove address bar and tabs blur** | Adds options in Settings -&gt; Layout and menus to remove the address bar/toolbar blurred gradient and Tabs screen blur, replacing them with solid backgrounds. |
| **Remove default shortcuts** | Removes Samsung Browser's online default Quick Access shortcuts while keeping the Add shortcut (+) button and any user-added shortcuts. |
| **Remove promotions and default browser prompts** | Removes Samsung Browser for PC/Windows promotional banners on Quick Access and in Settings, the Samsung Cloud Sync status and suggestion banners (such as "All of your data is synced"), as well as the Set as default browser card and startup/post-intro popup prompts. |
| **Skip first-run intro** | Skips the first-run intro (legal agreement and feature walkthrough pages) so the browser opens directly to the main view on a fresh install. Marks the intro preferences as completed; later legal version update prompts still work. |
| **Unlimited tabs** | Removes the 99-tab limit: Samsung Browser silently closes the oldest tab with a "Max tabs reached (99). Oldest tab closed." snackbar once 99 tabs are open across all windows. This patch makes the tab limit unlimited, so new tabs are never rejected and session restore no longer drops tabs. |
| **Use secure DNS** | Adds Chromium's "Use secure DNS" (DNS-over-HTTPS) setting to More menu -&gt; Settings -&gt; Security and privacy, with Automatic mode, built-in DoH providers (Cloudflare, Google, Quad9, CleanBrowsing, OpenDNS, NextDNS, DNS.SB, DNS4EU, CZ.NIC, IIJ), and custom RFC 8484 DoH server URL templates applied live without restarting the browser. |

---
