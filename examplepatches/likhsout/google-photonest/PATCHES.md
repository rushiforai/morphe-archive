# Patches

> Generated from `patches-list.json` — **v1.9.0** (`main`) · **22 patches** across **1 app** · back to [README](README.md)

---

## Google Photos (com.google.android.apps.photos)

**Supported versions:** `experimental 8.4.0.1038368332` `experimental 8.3.0.1035852144` `experimental 8.3.0.1034681970` `8.3.0.1032258758` `experimental 8.2.1.1030301731` `experimental 8.2.1.1030128190` `experimental 8.2.0.1026567706` `experimental 8.2.0.1023899193` `experimental 8.1.0.1023737660` `experimental 8.1.0.1020990585` `8.0.0.1011730683`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Makes Google Photos dark surfaces true black while keeping light mode untouched. |
| **Auto-download AI models** | Auto-seeds Gemini Nano, Magic Eraser, and MDD editing models so on-device AI tools work without Play Store MDD waits. Leave off for stock on-demand downloads, or enable with bypass mode for manual control in Morphe Settings.<br><sub>Options: Bypass auto-download (manual only)</sub> |
| **Backup Health &amp; Pipeline Ledger** | Adds a Backup Health console for failed uploads, a list of local items that have no cloud copy with the likely reason and a retry through Photos' own Back up now scheduler (retry needs the Toolkit patch), plus a local pipeline &amp; storage ledger self-check (spoofed profile, GmsCore binding, local/cloud counts, Doze status). |
| **Comfort &amp; Cleanup** | Quiet Google Photos: per-card declutter toggles for Explore/Memories promos, photo puzzles, hero banners, suggestion chips, and Google One upsell rings. |
| **Custom branding** | Customizes the Google Photos app name, and optionally replaces launcher icon and in-app logos with one of two icon styles: Photonest Original (amber / orange / green / cream pinwheel on dark green) or Morphe classic (violet / teal / indigo / slate pinwheel).<br><sub>Options: Application name, Change launcher icon &amp; branding, Icon style, +1 more</sub> |
| **DCIM &amp; backup folder control** | Prevents Camera/DCIM folders from auto-backing up unless enabled, restores independent Camera folder backup controls &amp; upload status badges, and optionally adds the 'Upload photos only' toggle inside Morphe Settings.<br><sub>Options: Decouple DCIM folders by default, Upload photos only control</sub> |
| **External storage &amp; USB media scanner** | High-speed 2-phase USB pendrive &amp; external storage media scanner for Google Photos with built-in SAF folder picker UI in Photos Settings, instant replug restore, passthrough zero-overhead default mode, LRU SAF cache, and &gt;200MB video support.<br><sub>Options: Bypass 200MB backup file size limit, Always mirror native MediaStore, Custom scan folders (optional)</sub> |
| **Flag Snapshots &amp; Diff** | Save, diff with risk labels, import/export JSON, and roll back Phenotype flag experiments in one tap. Keeps up to 15 local snapshots. |
| **Floating tab bar** | Enables Floating Menu Bar style switching (Stock / Compact / Minimal), adjustable both at patch time and inside Morphe Settings.<br><sub>Options: Default floating bar style</sub> |
| **Full-Speed Background Network** | Keeps Google Photos at foreground-service priority with optional high-performance Wi-Fi and partial wake locks so uploads and downloads keep full throughput while unfocused. Supports a time-window scheduler, timed boost, and Wi-Fi/charging guards. Default OFF. |
| **Google Photos toolkit** | Enables the Native Media Toolkit, Safe Offload, Storage Cleaner, and resumable Batch Export Queue inside Morphe Settings. |
| **Library Power** | Smart Views, date-drift audit and a versioned local library manifest export for the on-device photo library. |
| **MicroG support** | Enables GmsCore / MicroG support and renames package for non-root installs. Leave enabled for standard non-root installs; disable only for rooted system installs using genuine Google Play Services.<br><sub>Options: Package name, Custom package name, GmsCore / MicroG provider</sub> |
| **Morphe settings** | Adds the in-app Morphe Settings hub inside Google Photos Settings, including diagnostics, session logs, and shared settings screens for other Morphe patches. |
| **Phenotype flag manager** | Enables the in-app Phenotype Flag Manager, curated feature flag presets (Ultra Pixel, Modern UI, Editor), and automatic curated flag overrides on startup.<br><sub>Options: Apply curated flag presets on startup</sub> |
| **Remove telemetry &amp; analytics** | Strips AD_ID permission and Primes/Install analytics receivers and disables HTTP/Firebase telemetry metadata while keeping backups and notifications working. |
| **Restore Made for You &amp; creation downloads** | Restores the Made for You carousel in the Create tab and enables local saving of Creations and Stories without cloud upload. |
| **Share privacy &amp; EXIF scrubber** | Strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from shared links and losslessly scrubs GPS, EXIF, XMP, IPTC, and Motion Photo trailers on outgoing JPEG shares. |
| **Spoof features** | Spoofs a Pixel XL / Pixel 5 device identity for unlimited Google Photos backup, includes Exynos video encoder compatibility fixes, and works standalone with Auto profile selection.<br><sub>Options: Default backup profile</sub> |
| **Storage Rescue Planner** | Dry-run quota and verified free-space audit of on-device photos with keep-recent-days, RAW/HEIC and video skip rules. Never deletes anything without explicit confirmation. |
| **Story fonts &amp; Memory carousel** | Fetches Google Sans story fonts on demand for Skottie rendering and enables the organic scrapbook Memory carousel styling and typography. |
| **Timeline folder filter** | Adds per-folder allowlist / blocklist filtering in Morphe Settings to customize which local device folders appear in the main Photos timeline. |

---
