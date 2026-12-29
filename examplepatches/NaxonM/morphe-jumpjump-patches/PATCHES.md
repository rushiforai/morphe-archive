# Patches

> Generated from `patches-list.json` — **v1.6.0** (`main`) · **17 patches** across **1 app** · back to [README](README.md)

---

## JumpJump VPN (app.jumpjumpvpn.jumpjumpvpn)

**Supported versions:** `3.6.6` `3.6.5`

| Patch | Default | Details |
|---|---|---|
| **Bypass Iran domains &amp; IPs** | On | Send Iranian domains, Iranian IPs and private IPs outside the VPN. Optionally block ad domains and add custom direct or blocked rules.<br><sub>Options: Block ad domains, Extra direct domains, Extra blocked domains</sub> |
| **Clean Home &amp; Settings UI** | On | Remove Mail from Home and Security from Settings. Keep Languages and Versions under App. |
| **Custom DNS &amp; LAN bypass** | On | Set two IPv4 DNS servers for the tunnel (94.140.14.14 and 1.1.1.1 by default). Mark it unmetered on Android 10+ and exclude LAN, CGNAT/Tailscale, link-local and multicast ranges on Android 13+.<br><sub>Options: Primary DNS, Secondary DNS</sub> |
| **Custom app icon** | On | Use the navy J launcher icon, including round and adaptive variants. |
| **Custom package name** | On | Install alongside JumpJumpVPN as app.jumpjumpvpn.mod by default. Optionally change the package ID and launcher name.<br><sub>Options: Package name, App name</sub> |
| **Hide Account section** | Off | Hide the Account section in Settings. Leave this off to keep sign-in and registration. |
| **Hide locked VIP servers** | On | Hide locked VIP groups in the server picker. Requires Unlock features &amp; strip prompts. |
| **Low-RAM &amp; performance tuning** | Off | Optionally switch Flutter to Skia (EnableImpeller=false) for older GPUs. Go env options (GOGC/GOMEMLIMIT/GOMAXPROCS) are left blank by default because Android Go c-shared libgojni.so passes envv=NULL to runtime.goenvs_unix, so Os.setenv is ignored by the Go runtime.<br><sub>Options: Go memory limit (GOMEMLIMIT, unverified/ineffective on c-shared), Go GC target (GOGC, unverified/ineffective on c-shared), Go max OS threads (GOMAXPROCS, unverified/ineffective on c-shared), +1 more</sub> |
| **MOD version label** | On | Show the MOD suffix in the app version label (e.g. 3.6.6 MOD). |
| **Mod info, changelog &amp; updates** | On | Open MOD for release notes, installed patches and updates. Show notes once per version unless you opt out. |
| **Preset Iran bypass list** | On | Preset Split Tunneling to send 48 Iranian apps outside the VPN and safely add missing defaults when upgrading in Bypass VPN mode. |
| **Quick Settings tile** | On | Connect or disconnect from Android Quick Settings. Add the JumpJump MOD tile from the tile editor. |
| **Remove ads &amp; telemetry** | On | Remove ad and billing components, reduce analytics and replace device identifiers. Strip unused SDKs and assets to reduce app size. |
| **Skip onboarding screens** | On | Skip the language and data collection prompts by setting first-launch preferences automatically. |
| **Unlock features &amp; strip prompts** | On | Enable Split Tunneling, hide VIP, invite and forced update prompts, and disable app-side session timers. |
| **VPN status notification** | On | Show a silent persistent VPN notification (v2rayNG-style) with localized server location, real exit IP, protocol, elapsed timer, and Stop / Restart actions.<br><sub>Options: Show exit IP &amp; location</sub> |
| **Verify bypass &amp; no timeout** | On | Remove the native 90-minute cutoff, change how the app reports its signing certificate and disable native telemetry. |

---
