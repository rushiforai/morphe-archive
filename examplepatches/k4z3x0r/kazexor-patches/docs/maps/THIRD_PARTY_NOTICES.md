# Clean-Room Provenance & License Notice — Google Maps X0R Suite

The **Google Maps X0R** suite in **KazeXor Patches** (`extensions/maps/` and `patches/src/main/kotlin/app/zaxor/patches/maps/`) is a **100% original clean-room implementation** authored by **KazeXor (`k4z3x0r`)** and distributed under the **GNU General Public License v3.0 (GPL-3.0-or-later)** with Section 7(b) & 7(c) notices (see root [`NOTICE`](../../NOTICE) and [`LICENSE`](../../LICENSE)).

---

## Morphe Compatibility Notice (Section 7c)

"KazeXor Patches" / "Maps X0R" is an independent open-source project and is **not** authored, endorsed, or affiliated with the Morphe project. References to "Morphe" appear strictly for factual compatibility descriptions (*"compatible with Morphe"*).

---

## Clean-Room Architecture Guarantee

- **Zero Upstream Code Reuse (`modified_by = 0` across all 5 apps):** All legacy third-party derived packages (`org.ungoogled.ui`, `nl.johninnl.navigation`, `patches.maps.gearslip` / `extensions/maps-car`, `app.danielthemaniel.patches`, `app.waze.elevenlabs`, and third-party PNG branding assets) have been permanently removed, and `MapsVietmapWidget` / `MapsVietmapWidgetReader` have been rewritten 100% clean-room from Android's public `AppWidgetHost` SDK.
- **Zero Hardcoded Obfuscated Symbols:** `MapsPatchKernel` hooks exclusively public Android SDK boundaries (`Application.onCreate`, `ActivityLifecycleCallbacks`, `LocationManager`, `PackageManager`, `View`, `Activity`, `Intent`, and `AndroidManifest.xml`), preserving forward compatibility across Google Maps updates and Android 10–18 Beta.
- **Zero Third-Party Artwork:** All 6 adaptive launcher icons in `Maps X0R Custom App Name & Vector Adaptive Icon Studio` are original KazeXor geometric Android `<vector>` XML drawables.
- **19 Curated Flagship Suites (`0` external name collisions, `0` dead `ZaxorMapsPrefs` markers):** Includes clean-room distilled Local Saved Places Vault & Vietnamese Diacritic Search, Offline OSM Speed Camera/ALPR Radar & Chime, OLED Driving Power-Saver Cockpit, Compact Media Strip, Map Region/Proxy Lab, and dual MicroG-RE / Original MicroG ROM support.
