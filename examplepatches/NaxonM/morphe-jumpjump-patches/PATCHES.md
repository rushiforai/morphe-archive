# Patches

> Generated from `patches-list.json` — **v1.3.1** (`main`) · **14 patches** across **1 app** · back to [README](README.md)

---

## JumpJump VPN (app.jumpjumpvpn.jumpjumpvpn)

**Supported versions:** `3.6.5`

| Patch | Details |
|---|---|
| **Clean Home &amp; Settings UI** | Hides the Home Mail button, Settings SECURITY section, and trims APP to Languages and Versions in libapp.so. Keeps ACCOUNT visible for free login. |
| **Custom DNS (AdGuard + Cloudflare)** | Sets AdGuard DNS (94.140.14.14) ahead of Cloudflare (1.1.1.1) inside the VPN tunnel and labels the active session "JumpJump MOD". |
| **Custom app icon** | Replaces legacy, round, and adaptive launcher icons with the custom dark-navy glowing J icon. |
| **Custom package name** | Renames the app package (default: app.jumpjumpvpn.mod) so it installs side-by-side with the original app while keeping the original launcher label (JumpJumpVPN) unless customized, updates provider authorities and internal intent strings, and returns the original package name in libgojni.so for backend compatibility.<br><sub>Options: Package name, App name</sub> |
| **Hide Account section** | Optionally hides the Settings ACCOUNT section in libapp.so. Leave disabled if you want to register or sign in to a free account. |
| **Hide locked VIP servers** | Filters paid VIP groups (memberLevel &gt; 0) out of the server picker so only the 13 free server groups are shown. |
| **MOD version label** | Appends "MOD" to the app version reported by PackageInfoPlugin so the Home/Settings corner and Versions row show "3.6.5 MOD". |
| **Mod info, changelog &amp; updates** | Shows a concise localized overview of key patch changes on launch, adds a Home-only MOD pill, dynamic launcher shortcuts, and a GitHub Releases update checker that opens Morphe Manager. |
| **Preset Iran bypass list** | Sets Split Tunneling to "Bypass VPN" mode with 21 Iranian banking, telecom, shopping, and utility apps pre-selected on first launch. |
| **Quick Settings tile** | Adds a monochrome J Quick Settings tile ("JumpJump MOD") that reflects real VPN state and connects/disconnects even when the app is closed. |
| **Remove ads &amp; telemetry** | Strips ad, billing, Age Signals, and analytics components/permissions from the manifest, spoofs device IDs, disables AppMetrica/Play Integrity/DataTransport/Firebase collection, and removes dead ad SDK assets and classes (~16 MB smaller). |
| **Skip onboarding screens** | Pre-populates preferences on first launch so language and data-collection consent screens are skipped straight to the Home screen. |
| **Unlock features &amp; strip prompts** | Rewrites API responses to hide VIP banners, invite prompts, ads, and forced updates; unlocks Split Tunneling; overrides the VPN end-time check; and disables traffic/rating timers and disk loggers. Leaves disconnect detection intact. |
| **Verify bypass &amp; no timeout** | Returns the original Play Store signing cert summary inside libgojni.so (fixes server upgrade/52004 errors), removes the 90-minute runtime cutoff, and disables native Go telemetry, pprof, and Prometheus endpoints. |

---
