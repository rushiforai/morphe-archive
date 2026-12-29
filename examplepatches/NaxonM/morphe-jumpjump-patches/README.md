**English** · [فارسی](README.fa.md)

# JumpJump VPN patches

[Morphe](https://morphe.software) patches for **JumpJump VPN** on **Android 7+ (`minSdk 24`)**. Remove the 90-minute session cutoff, cut out ads, trackers, and non-VPN bloat, route Iranian traffic directly, and add everyday controls like a persistent v2rayNG-style notification and Quick Settings tile.

[What's new](CHANGELOG.md) · [All 17 patches & defaults](PATCHES.md) · [Build & verify](CONTRIBUTING.md) · [Telegram `@naxworks`](https://t.me/naxworks)

> **Heads-up on routing:** By default, 48 Iranian apps (seeded on first setup), Iranian domains/IPs (on Xray; `.ir` on Sing-box), and private/LAN ranges connect **outside the VPN**. See [Routing & DNS](#routing--dns) if you want everything routed through the tunnel.

## Supported versions

| Host version | Version code | ABIs | Merged original | Patched Morphe APK |
|---|---|---|---|---|
| **JumpJump VPN 3.6.6** | `366` | `arm64-v8a` | `166.12 MiB` | **`126.88 MiB`** (`-23.6%`) |
| **JumpJump VPN 3.6.6** | `366` | `armeabi-v7a` | `155.71 MiB` | **`118.01 MiB`** (`-24.2%`) |
| **JumpJump VPN 3.6.5** | `365` | `arm64-v8a` | `166.12 MiB` | **`126.88 MiB`** (`-23.6%`) |

- Package ID: original `app.jumpjumpvpn.jumpjumpvpn` → patched `app.jumpjumpvpn.mod` by default (side-by-side install).
- Both installs keep the launcher name `JumpJumpVPN` unless you change **App name**. Tell the mod apart by its **navy J** icon.

## Quick install (Morphe Manager)

1. Add this repository as a source in Morphe Manager using the button below, or paste `https://github.com/NaxonM/morphe-jumpjump-patches`.

   <a href="https://morphe.software/add-source?github=NaxonM/morphe-jumpjump-patches"><img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48"></a>

2. Download the original APKM bundle (do **not** use a pre-patched APK):
   - [JumpJump VPN 3.6.6 on APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz-auto-pte-ltd/jumpjumpvpn-fast-secure/jumpjumpvpn-fast-secure-3-6-6-release/) (`366`, `arm64-v8a` / `armeabi-v7a`)
   - [JumpJump VPN 3.6.5 on APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/) (`365`, `arm64-v8a`)
3. Pick your patches and options in Morphe Manager, patch the original APKM, and install.
4. When upgrading later, reapply your selections to the original APKM and **keep the same signing key** so Android updates in place with your data intact.

## What's included

There are **17 patches**: **15 ON** by default, **2 OFF** by default (**Hide Account section** and **Low-RAM & performance tuning**). See [PATCHES.md](PATCHES.md) for every option key and default value.

| Area | What changes |
|---|---|
| **Sessions & unlocks** | Removes the native 90-minute cutoff via dynamic ELF + Go `.gopclntab` resolution with inline string stubs (leaving `.rodata`/`GCData` untouched). Strips VIP, invite, and forced-update prompts, enables Split Tunneling, and hides locked VIP server groups. *(Does not unlock server-side paid VIP.)* |
| **VPN status notification** | Silent persistent v2rayNG-style notification with localized country/city, optional real exit IP (`ipwho.is` / `api.ipify.org`, controlled by `lookupEgressIp`), winning protocol, elapsed timer, tap-to-open, and race-safe **Stop / Restart** actions (cancels stale callbacks, aborts Restart on a 5 s monotonic timeout without spawning a duplicate service). Prompts once for `POST_NOTIFICATIONS` on Android 13+. |
| **Quick Settings tile** | Adds a localized **JumpJump MOD** tile backed by atomic cross-process state (`files/jj_vpn_state`), own-service liveness, `NetworkCallback`, and a `1200 ms` rapid-tap debounce. |
| **Privacy & debloat** | Removes ad, billing, and telemetry SDKs, `WorkManager`, `Room`, `EmojiCompat`, `Picasso`, `AppMetrica`, `flutter_inappwebview_android` (+ 5 manifest activities), `video_player`, `pag` (`libpag.so`, `libffavc.so`, `libunitycoherencenative.so`), unused fonts/assets, `FileLogger`, `adxServiceStart`, `apiCallLoggerStart`, and startup Chromium UA loading. Removes **`62,806` of `83,026` classes (`-75.6%`)** via a dependency graph with `0` broken `superclass`/`interface` refs. Intentionally keeps **Firebase Remote Config** (`jj_xconfig_urls`), `webview_flutter` (CAPTCHA/Privacy/Terms), `share_plus`, `file_picker` (`org.apache.tika` classes), and `NOTICES.Z` and `org/apache/tika/` resources (51 KiB compressed, alongside `tika` classes for `file_picker`). |
| **Onboarding & UI** | Skips language/data-collection prompts and matches the phone's default language on first launch. Removes Mail from Home and Security from Settings, keeps Languages and Versions under App, appends `MOD` to the version label (e.g. `3.6.6 MOD`), and uses the navy **J** adaptive/round icon. |
| **Low-RAM tuning *(off by default)*** | Optional `EnableImpeller=false` (Skia renderer) for older GPUs. Go env options (`GOGC`, `GOMEMLIMIT`, `GOMAXPROCS`) default to blank because Go `1.26.12` Android `c-shared` `libgojni.so` passes `envv=NULL` to `runtime.goenvs_unix()`, so `Os.setenv` is ignored by the Go runtime. |

## Routing & DNS

| Patch | Default behavior | Xray vs. Sing-box / How to change |
|---|---|---|
| **Preset Iran bypass list** | Seeds **48 Iranian apps** into **Split Tunneling → Bypass VPN** on first setup and merges newly added defaults on upgrade without wiping custom edits. | Edit inside the app at **Split Tunneling → Bypass VPN**. Turning off the patch does not erase an already saved list. |
| **Bypass Iran domains & IPs** | Bundles trimmed [Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules) (`geosite.dat` `1.11 MiB`, `geoip.dat` `35.6 KiB`). Rules are injected idempotently without duplicating existing entries, including JumpJump's split `proxy-tcp` / `proxy-udp` catch-all rules. | **Xray:** `geosite:ir`, `geoip:ir`, `geoip:private`, plus `geosite:ads` & `geosite:category-ads` when **Block ad domains** is on. **Sing-box:** JumpJump bundles no Sing-box geo DBs, so only `.ir`, `ip_is_private`, and custom domains apply. Customize via **Block ad domains**, **Extra direct domains**, and **Extra blocked domains** (comma-separated). |
| **Custom DNS & LAN bypass** | Tunnel DNS defaults to AdGuard `94.140.14.14` and Cloudflare `1.1.1.1` (canonical IPv4 validation rejects unspecified `0/8`, loopback `127/8`, link-local `169.254/16`, multicast `224/4`, reserved `240/4`, and leading zeros). Marks the tunnel `setMetered(false)` on Android 10+ and excludes `10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `100.64.0.0/10` (CGNAT/Tailscale), `169.254.0.0/16`, and `224.0.0.0/4` on Android 13+. | Change **Primary DNS** and **Secondary DNS** before patching, or disable the patch to omit these exclusions. |

To route all traffic through the VPN, disable all three patches above and clear any saved **Split Tunneling** entries in the app.

## Mod info, shortcuts & updates

Tap **MOD** on Home or long-press the launcher icon (on supported launchers) to access **Mod info**, the **Telegram channel (`@naxworks`)**, and the **GitHub repository**. UI copy follows JumpJump's in-app language live (`en`, `fa`, `ar`, `ru`, `tr`, `zh`).

| Indicator | Meaning |
|---|---|
| **`MOD`** | Open Mod info, release notes, installed patches, and links. |
| **`MOD •`** | Unread notes for the installed patch version. |
| **`MOD ↑`** | A newer release is available on GitHub Releases. |

- Notes open once per patch version; toggle **Show notes after updates** to switch to manual only.
- Update checks hit GitHub Releases, cache successful responses for 24 hours, support manual retry, and highlight the `@naxworks` Telegram card if a check fails.

## Compact Telegram APKs (`repack_deflated.py`)

Morphe builds leave native `.so` libraries uncompressed for lower install footprint and direct mapping. For mobile-data or Telegram sharing, [scripts/repack_deflated.py](scripts/repack_deflated.py) flips `android:extractNativeLibs="true"`, deflates `.so` entries, runs `zipalign -f -P 16 4`, signs with your **existing** release keystore (never auto-generates a debug key), and verifies the certificate SHA-256 fingerprint.

- **Trade-off:** roughly **50–57% smaller download** compared to the Morphe APK; installed storage increases by ~40 MiB because Android extracts `.so` files on install.

```powershell
$env:JJ_KS_PASS  = "<keystore-password>"
$env:JJ_KEY_PASS = "<key-password>"

python scripts/repack_deflated.py `
  --keystore path/to/release.keystore `
  --ks-alias my-alias `
  --expected-sha256 <64-hex-cert-sha256> `
  input-morphe.apk output-telegram.apk
```

You can also supply `JJ_KS_PATH`, `JJ_KEY_ALIAS`, and `JJ_EXPECTED_CERT_SHA256` via environment variables, adjust compression with `--level 1..9` (default `6`), or point to custom password env var names with `--ks-pass-env` / `--key-pass-env`.

## Known limits & notes

- **Server-side VIP stays locked.** Hiding VIP groups only cleans the picker; paid nodes still require a subscription on the server.
- **Signing keys must match for upgrades.** An APK signed with a different keystore (e.g. a debug key) will fail to install over a Morphe-signed build with your data preserved.
- **`last_app.log` during active sessions.** The file is created by Dart (`libapp.so`) and cannot be stopped from Java while the app is open; lifecycle hooks delete `files/app_log_advanced/last_app.log` on `onActivityStopped`/`onDestroy` without polling.
- **Cellular meteredness.** On Android 10+, `setMetered(false)` marks the VPN interface itself unmetered, while Android still inherits meteredness from an underlying LTE connection.
- **No Sing-box geo DBs.** Only `.ir`, `ip_is_private`, and custom domains apply to Sing-box nodes; full `geosite`/`geoip` rules apply to Xray nodes.

---

Independent community project by **NaxonM**, unaffiliated with Morphe.
[Telegram `@naxworks`](https://t.me/naxworks) · [GitHub Releases](https://github.com/NaxonM/morphe-jumpjump-patches/releases) · [Notice](NOTICE) · [GPLv3](LICENSE)
