# Third-Party Notices & GPL-3.0 Attributions — Google Maps Suite

This Google Maps patch suite in **KazeXor Patches** is distributed under the **GNU General Public License v3.0 (GPL-3.0)** in full compliance with upstream licenses and the **Morphe Section 7(c) Project Name Restriction** (see root [`NOTICE`](../../NOTICE) and [`LICENSE`](../../LICENSE)).

---

## Morphe Compatibility Notice (Section 7c)

"KazeXor Patches" / "Zaxor Maps" is an independent open-source project and is **not** authored, endorsed, or affiliated with the Morphe project. References to "Morphe" appear strictly for factual compatibility descriptions (e.g., *"compatible with Morphe"*).

---

## Upstream Community Patch Repositories (GPL-3.0)

Portions of `extensions/maps/`, `extensions/maps-car/`, `patches/src/main/kotlin/app/zaxor/patches/maps/`, and `patches/src/main/resources/{googlemaps,navigation-warning-icons,car-app-ports}/` are derived from, adapted from, or informed by the following open-source GPL-3.0 repositories:

1. **JohnInNL (`johninnld/nl-morphe-patches`)** — GPL-3.0  
   Core Google Maps `26.47.00` compatibility, native Android Auto host projection (`maps-car`), external third-party road alerts receiver (De-Waze / Flitsmeister / Waze feed), System Voice navigation, microG-RE & original microG support, Pixel Power Saving mode port, Offline Saved Places & Timeline, Speed/Flock cameras, and Play Services bypass.
2. **Bearinmind (`bearinmindcat/morphe-patches`)** — GPL-3.0  
   Ungoogled Maps v2.10.4 refinements including `ScrollRow`, `MediaPanel`, `ReviewCounts`, `AppLanguage`, `ScreenCapture`, `SearchAds`, `BlackTheme`, `LightMap`, `MapRegion`, `RectangleShapes`, `BluePin`, `LegacyIcon`, `BetterOfflineMaps`, `HideScreenshotShare`, `NavigationReviewCounts`, `AnyMediaApp`, `MediaPanelClosable`, and `FollowPlayingMedia`.
3. **v1rtu0s (`v1rtu0s/morphe-googlemaps-blitzer`)** — GPL-3.0  
   Blitzer.de / Atudo live mobile speed camera & radar alert integration, plus Directions Route Preview speed camera support (`3cddd98`, Dec 2026).
4. **Fangkampanat (`fangkampanat/google-maps-automotive-patches` & `fangkampanat/gmaps-patches`)** — GPL-3.0  
   BYD EV battery & range navigation card integration (`byd-open-remote`) and ElevenLabs AI navigation voice synthesis UI & bridge (`ElevenLabsActivity`, `MapsBridge`).
5. **ShindouAris (`ShindouAris/morphe-patches`)** — GPL-3.0  
   Elevate right navigation buttons, Morphe/ReVanced YouTube Music mini-player support, Picture-in-Picture toggle, Live Update notification toggle, and non-root `AppWidgetHost` VIETMAP LIVE alert widget reader concept (`c1c222e`, Dec 2026).
6. **Dan1elTheMan1el (`Dan1elTheMan1el/Morphe-Patches`)** — GPL-3.0  
   Show all map icons while navigating, navigation 3D vehicle in all travel modes, Find Hub people pins on Android Auto, Ditto 3D navigation vehicle, and Pokémon GO auto-catcher stats card.
7. **Selim Durmus (`selim-durmus/ungoogled-maps-local-enhancements`)** — GPL-3.0  
   Home & Work quick shortcut chips and 100% on-device local label & saved-place search suggestions.
8. **Shuili1013 (`shuili1013/Maps-AA-AnyMode-Morphe`)** — GPL-3.0  
   Android Auto unrestricted travel modes (including two-wheeler/motorcycle) and Android Auto template-only manifest mode.
9. **Additional Research & Cross-Verification References (GPL-3.0):**
   - `kennyric/byd-maps-patches` (BYD automotive integration research)
   - `Johnnycyan/waze-morphe-patches` (Waze alert sharing protocol research)
   - `bartlomiejfornalczyk/morphe-patches`, `rhubarbshoelaces/morphe-patches`, `richomeless/x-swipe-patch` (UI/privacy cross-verification)

---

## Upstream Runtime Attribution

- **OpenStreetMap & DeFlock contributors**: Optional opt-in Speed Camera & Flock ALPR camera datasets (disabled by default; user-triggered only).
- **BRouter (`brouter.de`)**: Optional opt-in Flock-camera detour routing (disabled by default; user-triggered only).
- **Blitzer.de / Atudo**: Optional opt-in live mobile speed trap alerts (disabled by default; user-triggered only).
- **ElevenLabs API**: Optional opt-in user-supplied API key voice synthesis (disabled by default; API keys are stored strictly on-device and automatically excluded from JSON settings backups).
