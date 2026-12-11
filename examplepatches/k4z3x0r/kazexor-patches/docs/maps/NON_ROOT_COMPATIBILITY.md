# Google Maps (`com.google.android.apps.maps`) — Non-Root Compatibility & Hygiene Audit

- **Non-Root Score:** `19 / 19` Flagship Suites (**100% Non-Root** — zero `su`, Magisk, KernelSU, Xposed, or LSPosed dependencies).
- **Zero Invasive Permissions:** Zero `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE`. All overlays render strictly inside owned `Activity` `DecorView`s, and companion package visibility uses explicit `<queries>` entries (`vn.vietmap.live`, `com.vietmap.live`, `com.wyn.vietmap`, `app.revanced.android.gms`).
- **Android 10–18 Beta Hardening (`MapsAndroid18CompatGuard`):**
  - Enforces `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` on API 30+.
  - Enforces strict `PendingIntent` mutability flags on API 31+.
  - Enforces explicit `RECEIVER_EXPORTED` / `RECEIVER_NOT_EXPORTED` registration on API 33+.
  - Relocates `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` cleanly during side-by-side cloning (`com.google.android.apps.maps.x0r`).
- **Zero PII Leakage:** Private saved places (`local_places_*`), local visit timeline (`local_timeline_*`), parked car coordinates (`parking_*`), quick notes (`quick_notes_*`), trip notes (`trip_notes_*`), virtual GPS coordinates, app lock credentials, and proxy endpoints are strictly excluded from public JSON / `.kxprof` settings exports (`ZaxorMapsPrefs.isSensitiveKey`).
