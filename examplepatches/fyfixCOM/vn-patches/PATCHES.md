# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **6 patches** across **1 app** · back to [README](README.md)

---

## VN (com.frontrow.vlog)

**Supported versions:** `2.12.0` `2.20.0` `2.22.1` `2.26.2`

| Patch | Details |
|---|---|
| **Disable ad &amp; analytics SDKs** | Stops third-party ad, attribution and analytics SDKs from initializing and from loading ads, so ad and tracking libraries stay dormant. SDKs not bundled in the app are skipped safely. |
| **Hide Pro tab &amp; upgrade prompts** | Hides the Pro tab in the bottom navigation bar so the upgrade entry point disappears. Works standalone or together with Unlock VN Premium. |
| **Hide export nags** | Hides the post-export review dialog and the inspiring-tips guidance banner. |
| **Hide projects ads** | Hides AdsLayout banners (Projects list and other in-app ad slots). |
| **Reduce tracking (manifest opt-outs)** | Adds first-party analytics collection opt-outs and disables tracking broadcast receivers declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |
| **Unlock VN Premium** | Spoofs the VN Pro entitlement check. Unlocks premium filters, effects, transitions, templates, fonts and stickers, custom LUT import, chroma key and masks, project folders, removes the project and sharing limits, and unlocks export presets. Server-side features (AI credits, cloud sync) stay locked. |

---
