# 🧩 fyfix Patches — VN Video Editor

Community patch bundle for **VN Video Editor** (`com.frontrow.vlog`) built with the Morphe patcher.

## ❓ About

VN is one of the most popular mobile video editors, but its best creative tools sit behind
VN Pro. These patches unlock the client-side Pro experience and strip out third-party
advertising and tracking. Everything happens locally on your device when you patch.

**What you get today:**

- **Unlock VN Premium** — premium filters, effects, transitions, templates, fonts and
  stickers, custom LUT (`.cube`) import, chroma key and mask tools, project folders,
  project and sharing limits, export presets, and a clean UI without the Pro tab or
  upgrade prompts.
- **Disable ad & analytics SDKs** — Google Mobile Ads, Meta Audience Network, Pangle,
  Unity Ads, Vungle, AppLovin and common attribution/analytics SDKs are kept dormant.
- **Reduce tracking (manifest opt-outs)** — first-party analytics opt-outs plus tracking
  broadcast receivers disabled, crash-safe by design.

Server-side features (AI credits, VN Cloud sync, account purchases) cannot be unlocked
because they are verified on VN's servers.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager:
https://github.com/fyfixCOM/vn-patches

<a href="https://morphe.software/add-source?github=fyfixCOM/vn-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

You need the original VN `.apkm` (e.g. from APKMirror) — Morphe Manager walks you through it.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/fyfixCOM/vn-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VN**](PATCHES.md#vn-comfrontrowvlog) | 3 | `2.12.0` | [`com.frontrow.vlog`](https://play.google.com/store/apps/details?id=com.frontrow.vlog) |
<!-- PATCHES_END -->

## 🗺️ Roadmap

The features below are the most requested ones from the community (patch-request boards
and VN mod request threads). They need bytecode reverse engineering of the current VN
releases before they can ship as patches — tracked in
[issues](https://github.com/fyfixCOM/vn-patches/issues).

| Feature | Status |
|---|---|
| Premium assets & tools (filters, LUT import, chroma key, masks, fonts) | ✅ shipped (Unlock VN Premium) |
| Ad-free editing | ✅ shipped (Disable ad & analytics SDKs) |
| Tracking & telemetry reduction | ✅ shipped (Reduce tracking) |
| Hide export review/rating nags | 🔜 planned |
| Remove "Made with VN" ending card generator | 🔜 planned |
| Disable in-app update prompts | 🔜 planned |
| Unlocked custom export bitrate/fps presets beyond the entitlement gate | 🔜 planned |
| Remove project-list ad banners inside the editor UI | 🔜 planned |

## 🙏 Credits

- VN Premium unlock logic adapted from
  [Paresh-Maheshwari/paresh-patches](https://github.com/Jonas8274/paresh-patches) (GPLv3),
  which stopped being maintained upstream.
- Built on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template)
  and the Morphe Patcher framework.

## ⚠️ Disclaimer

These patches are community-made, unofficial, and not affiliated with or endorsed by
Ubiquiti Labs, LLC (VN) or the Morphe project. Patching modifies the app locally on your
device; you are responsible for how you use the result. Do not use pre-patched APKs from
unknown sources — always patch yourself with Morphe.

## 🛠️ Building locally

Requirements: JDK 21, Node.js LTS.

```bash
./gradlew buildAndroid
# bundle: patches/build/libs/patches-*.mpp
```

Apply the bundle with Morphe Desktop or add this repository as a patch source in
Morphe Manager. Commits use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
messages (`feat:`, `fix:`, `chore:`) — releases are created automatically by `release.yml`.

Licensed under the GNU General Public License v3.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
