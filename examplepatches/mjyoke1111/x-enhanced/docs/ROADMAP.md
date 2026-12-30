# Roadmap

## Shipping now

| Item | State |
| --- | --- |
| Clean X Enhanced-only Morphe bundle (`79` patches, `-50.0%` `.mpp` slimming) | ✅ shipped (`v4.0.0`) |
| Instant scroll-ahead translation, mixed-language batching, `450 ms` pre-translate hold, zero-flash Post Detail &amp; WebView/in-app browser X Article translation | ✅ shipped (`v4.1.0`) |
| Master `Auto-translate everywhere` switch (`newx.translation.auto_all`), fullscreen photo gallery caption translation &amp; Compose bio card translation | ✅ shipped (`v4.2.0`) |
| Root Mount support, standalone Clone (`com.twitter.android.xenhanced`), Alt Twitter branding &amp; in-app SHA-256 updater | ✅ shipped |
| Automated CI release, SLSA build provenance attestation &amp; interactive GitHub Pages homepage | ✅ shipped |

## Ecosystem

- **[`mjyoke1111/mjyoke-morphe-patches`](https://github.com/mjyoke1111/mjyoke-morphe-patches)** (`v4.3.0`, `101` patches): Unified 1-tap Morphe source bundling **X Enhanced** (`79` patches) and **G Photos Ultimate** (`22` patches), plus automated downstream sync and Cloudflare R2 prebuilt artifacts.
- **[`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate)** (`v1.2.1`, `22` patches): Standalone Google Photos (`8.0.0–8.4.0`) patch bundle.

## Next

- Upstream X `12.52+` resolver tracking as new stable APKM targets ship.
- Per-surface translation latency diagnostics inside **X Enhanced Settings → Advanced**.
- Shared JSON settings backup/restore portability across **X Enhanced** and **MJYOKE Morphe Patches**.
