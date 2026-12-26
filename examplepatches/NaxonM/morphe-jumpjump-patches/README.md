**English** | [فارسی](README.fa.md)

# JumpJump VPN Patches

Modular patch bundle for **JumpJump VPN 3.6.5** (`app.jumpjumpvpn.jumpjumpvpn`, `arm64-v8a`), designed for use with [Morphe Manager](https://morphe.software).

> Independent community patch repository by **NaxonM** — not affiliated with or authored by the Morphe project. See [NOTICE](NOTICE) and [LICENSE](LICENSE).

## Add to Morphe Manager

Tap the button below or add `https://github.com/NaxonM/morphe-jumpjump-patches` manually in Morphe Manager:

<a href="https://morphe.software/add-source?github=NaxonM/morphe-jumpjump-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Target App Download

Download **JumpJumpVPN 3.6.5** (`app.jumpjumpvpn.jumpjumpvpn`, universal `.apkm` bundle, version code `365`, Android 7.0+) from APKMirror:

- [JumpJumpVPN: Fast & Secure 3.6.5 on APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/)

> Note: Morphe Manager resolves its automatic download button via `api.morphe.software/v2/web-search` (patch bundles cannot override that redirect URL directly). If the automatic link lands on the wrong APKMirror sub-page, use the release page above.

## Highlights

- **Centered Mod Info & Updates Dialog**: Opens a clean JumpJump-native centered dialog on launch (`fa`/`ar` RTL with Android 13+ per-app `LocaleManager` isolated for Android 12 ART safety, `ru`, `tr`, `zh`, `en`) with an inline GitHub Releases update status (`BuildConfig.PATCH_VERSION`, opens **Morphe Manager**).
- **Home-Only `MOD` Pill**: Appears solely on the Home screen beside the Split Tunneling icon (detected via `PixelCopy` on `FlutterSurfaceView`), turning green when a newer patch release is available. Dynamic launcher shortcuts (**Mod Info** / **GitHub Repo**) are also available.
- **No False Fresh-Install Error**: Fixes the `sawEndTimeKey` override bug in `isVpnUnexpectedlyDisconnected` (`XvpnCorePlugin$m1`) that previously triggered a false `"oops / network fluctuations"` dialog on fresh installs.

## Patches Included (15)

| Patch | Target | Default | Description |
|---|---|---|---|
| **Verify bypass & no timeout** | `3.6.5` (`libgojni.so`) | On | Returns the original Play Store signing cert summary inside `libgojni.so` (fixes server upgrade/52004 errors), removes the 90-minute runtime cutoff, and disables native Go telemetry, `pprof`, and Prometheus endpoints. |
| **Unlock features & strip prompts** | `3.6.5` | On | Rewrites API responses to hide VIP banners, invite prompts, ads, and forced updates; unlocks Split Tunneling; overrides the VPN end-time check strictly in `queryVpnEndTime`; and disables traffic/rating timers and disk loggers. |
| **Remove ads & telemetry** | `3.6.5` | On | Strips ad, billing, Age Signals, and analytics components/permissions from the manifest (incl. Sessions/DataTransport Firebase registrars), spoofs device IDs, disables AppMetrica/Play Integrity/DataTransport/Firebase/Tencent Beacon collection, removes dead plugin registrations from `GeneratedPluginRegistrant`, and deletes dead ad/media/compose/billing SDK assets, drawables, unused PAG libs, and 57.9k+ classes (leaving only ~25k classes; ~32 MB smaller APK total with Iran rules). |
| **Skip onboarding screens** | `3.6.5` | On | Pre-populates preferences on first launch so language and data-collection consent screens are skipped straight to the Home screen. |
| **Preset Iran bypass list** | `3.6.5` | On | Sets Split Tunneling to `Bypass VPN` mode with 48 Iranian banking, messenger, map, transport, shopping, streaming, telecom, and government apps pre-selected on first launch. |
| **Bypass Iran domains & IPs** | `3.6.5` | On | Replaces bundled `geoip.dat`/`geosite.dat` (~27 MB → 8.3 MB) with [Chocolate4U/Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules) (`geoip-lite` + `geosite`), routing Iranian domains (`.ir`, `geosite:ir`) and Iranian/private IPs (`geoip:ir`, `geoip:private`) directly outside the tunnel while blocking `geosite:ads` (PersianBlocker + AdGuard). |
| **Custom DNS & LAN bypass** | `3.6.5` | On | Configures customizable primary/secondary DNS inside the VPN tunnel (default: AdGuard `94.140.14.14` + Cloudflare `1.1.1.1`), marks the tunnel unmetered (Android 10+), bypasses private LAN subnets (Android 13+), and labels the session `JumpJump MOD`. |
| **Quick Settings tile** | `3.6.5` | On | Adds a monochrome `J` Quick Settings tile (`JumpJump MOD`) that reflects real VPN state and connects/disconnects even when the app is closed. |
| **MOD version label** | `3.6.5` | On | Appends `MOD` to the app version reported by `PackageInfoPlugin` so the Home/Settings corner and `Versions` row show `3.6.5 MOD`. |
| **Hide locked VIP servers** | `3.6.5` | On | Filters paid VIP groups (`memberLevel > 0`) out of the server picker so only the 13 free server groups are shown. |
| **Clean Home & Settings UI** | `3.6.5` (`libapp.so`) | On | Hides the Home Mail button, Settings `SECURITY` section, and trims `APP` to `Languages` and `Versions`. Keeps `ACCOUNT` visible for free login. |
| **Mod info, changelog & updates** | `3.6.5` | On | Shows a centered Mod Info dialog on launch, adds a Home-only `MOD` pill, dynamic launcher shortcuts, and a GitHub Releases update checker that opens Morphe Manager. |
| **Custom package name** | `3.6.5` (`libgojni.so`) | On | Renames the app package (default: `app.jumpjumpvpn.mod`) for side-by-side install while keeping the original launcher label (`JumpJumpVPN`) unless customized, updates authorities/intents, and returns the original package name in `libgojni.so` for backend compatibility. |
| **Custom app icon** | `3.6.5` | On | Replaces legacy, round, and adaptive launcher icons with the custom dark-navy glowing `J` icon. |
| **Hide Account section** | `3.6.5` (`libapp.so`) | Off | Optionally hides the Settings `ACCOUNT` section in `libapp.so`. Leave disabled if you want to register or sign in to a free account. |

## Build Locally

Requires JDK 21 and an Android SDK (`local.properties` with `sdk.dir=...`).

```powershell
.\gradlew.bat generatePatchesList :patches:checkAndroidApi
```

Outputs `patches/build/libs/patches-<version>.mpp` and `patches-list.json`, verified with D8 desugaring and AnimalSniffer against Android API 26.

## Notes

- **Native offset lock**: `Verify bypass & no timeout` (`libgojni.so`) and `Clean Home & Settings UI` (`libapp.so`) verify exact original bytes before patching and are locked to JumpJump VPN `3.6.5` (`arm64-v8a`).
- **Releases**: Managed automatically via `.github/workflows/release.yml` (`semantic-release`), updating `patches-bundle.json`, `patches-list.json`, `PATCHES.md`, and `CHANGELOG.md` on each release.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
