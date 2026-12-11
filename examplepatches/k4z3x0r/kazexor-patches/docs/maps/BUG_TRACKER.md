# Google Maps (`com.google.android.apps.maps`) — Defect & Hardening Tracker

| ID | Issue / Hardening Item | Status | Verification Evidence |
| :--- | :--- | :---: | :--- |
| `MAPS-CR-01` | Eliminate all legacy third-party upstream packages (`org.ungoogled`, `nl.johninnl`, `gearslip`, `danielthemaniel`, `waze`) & rewrite `MapsVietmapWidget*` clean-room (`modified_by = 0`) | **RESOLVED** | `provenance_attribution_gate.py --strict` + `MapsExtensionSyncTest` |
| `MAPS-CR-02` | Purge 23 dead unreferenced `*Patched()` flags in `ZaxorMapsPrefs.java` and lock permanent zero-dead-marker regression test | **RESOLVED** | `MapsExtensionSyncTest` (`deadMarkers.isEmpty()`) |
| `MAPS-CR-03` | Distill clean-room Tier-1 essence (Local Saved Places + Home/Work + Diacritic Search + Timeline, Offline OSM Speed Camera/ALPR ±45° Radar + Chime, OLED Power-Saver + Media Strip + Region/Proxy) | **RESOLVED** | `MapsDistilledEssenceTest` + `MapsExtensionSyncTest` (`19` Suites) |
| `MAPS-CR-04` | Enforce PII exclusion for `local_places_*`, `local_timeline_*`, `parking_*`, `quick_notes_*`, `proxy_*`, and `app_lock*` in JSON backup | **RESOLVED** | `ZaxorMapsExtensionTest` + `MapsDistilledEssenceTest` |
| `MAPS-CR-05` | Android 15–18 Beta edge-to-edge cutout, `PendingIntent` mutability, `RECEIVER_NOT_EXPORTED`, and `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` clone relocation | **RESOLVED** | `MapsNewProFeaturesTest` + `MapsSystemAndCoexistPatches.kt` |
| `MAPS-CR-06` | Stock Google Maps APK `morphe-cli --validate` & physical Android device smoke run | **NOT_RUN** | Requires authorized stock Google Maps APK on disk & connected ADB device |
