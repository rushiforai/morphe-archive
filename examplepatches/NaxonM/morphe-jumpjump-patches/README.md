**English** · [فارسی](README.fa.md)

# JumpJump VPN patches

Choose which apps use the VPN, connect from Quick Settings and keep sessions running past 90 minutes. These [Morphe](https://morphe.software) patches target **JumpJump VPN 3.6.5** on **arm64-v8a · Android 7+**.

[What's new](CHANGELOG.md) · [All 16 patches and defaults](PATCHES.md) · [Build and verify](CONTRIBUTING.md)

> **Check your routing before patching.** By default, 48 Iranian apps on first setup, Iranian domains and IP addresses, and private IPs can connect **outside the VPN**. Those connections use your regular network. See [routing choices](#routing-choices) to change this.

## Install

1. Add this repository to Morphe Manager using the button below or paste `https://github.com/NaxonM/morphe-jumpjump-patches` as a source.

   <a href="https://morphe.software/add-source?github=NaxonM/morphe-jumpjump-patches"><img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48"></a>

2. Select the original [JumpJump VPN 3.6.5 APKM on APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/) (version code `365`, package `app.jumpjumpvpn.jumpjumpvpn`). Use this link if Manager suggests another version.
3. Review the selections in Manager, patch the bundle and install the result. **Custom package name** defaults to `app.jumpjumpvpn.mod` so both apps can coexist. Both use the same launcher name unless you change it. Look for the navy **J** icon.

## Choose your setup

15 patches are on by default. **Hide Account section** is off so you can sign in.

| Goal | What changes |
|---|---|
| Longer sessions | Remove the native 90-minute cutoff, reduce VIP and invite prompts, and hide locked server groups. Hiding groups does not grant paid access. |
| Routing | Choose direct access for local services, edit the app list and set two DNS servers. |
| Fewer ads and trackers | Remove ad and billing components, reduce analytics, replace device identifiers and strip unused libraries. |
| Everyday controls | Get a persistent **VPN status notification** (v2rayNG-style) with localized location, real exit IP, protocol, elapsed timer, and **Stop / Restart** actions, plus a **JumpJump MOD** Quick Settings tile. Disable **Skip onboarding screens** if you want to review language and data collection prompts yourself. |
| Appearance | Simplify Home and Settings, choose the launcher name and icon, and show `3.6.5 MOD` in Versions. |

### Routing choices

| Patch | Default behavior | To change it |
|---|---|---|
| Preset Iran bypass list | Seeds 48 apps on first setup and safely merges newly added defaults on upgrade when in Bypass VPN mode. | Edit **Split Tunneling → Bypass VPN**. Disabling the patch won't erase a saved list. |
| Bypass Iran domains & IPs | Routes `.ir`, listed Iranian domains, Iranian IPs and private IPs directly. Blocks listed ad domains using [Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules). | Toggle **Block ad domains** or add comma-separated **Extra direct/blocked domains** before patching. |
| Custom DNS & LAN bypass | Uses AdGuard `94.140.14.14` and Cloudflare `1.1.1.1` in the tunnel. Marks the VPN unmetered on Android 10+ and excludes private LAN, CGNAT/Tailscale (`100.64/10`), link-local (`169.254/16`) and multicast (`224/4`) on Android 13+. | Edit **Primary DNS** and **Secondary DNS** before patching. Turn off the patch to omit these exclusions. |

To avoid all three sets of exceptions, disable all three patches and review any saved Split Tunneling settings.

## Mod Info and updates

Tap **MOD** on Home or long-press the launcher icon and choose **Mod info** on supported launchers. The pill uses a visual Home check and may be hidden if the layout changes.

| Indicator | Meaning |
|---|---|
| **MOD** | Open release notes and the list of installed patches. |
| **MOD •** | You haven't read this version's notes yet. |
| **MOD ↑** | A newer patch bundle is available. Open Mod Info to update in Morphe or view GitHub Releases. |

Notes open once per patch version. Turn off **Show notes after updates** to open them manually. The update check uses GitHub Releases, caches successful results for 24 hours and can be retried manually. Reapply your selections to the original APKM when updating.

Independent community project by **NaxonM**, unaffiliated with Morphe. [Notice](NOTICE) · [GPLv3](LICENSE)
