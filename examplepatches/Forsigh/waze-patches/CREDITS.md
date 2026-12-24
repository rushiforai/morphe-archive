# Credits

This bundle is GPLv3 (see LICENSE). Some rows port work from other Morphe patch projects; their
authors' credits live here and in the per-file headers. Thank you to all of them.

## Raitofod: in-app panel, audio apps, alert distances, Radarbot cameras and Driving assistant
- Pull requests: [#30](https://github.com/Forsigh/waze-patches/pull/30) (audio apps picked from inside Waze),
  [#38](https://github.com/Forsigh/waze-patches/pull/38) (alert distances edited inside Waze),
  [#39](https://github.com/Forsigh/waze-patches/pull/39) (Radarbot's fixed cameras, phone and Android Auto)
  and [#41](https://github.com/Forsigh/waze-patches/pull/41) (Forsigh Patches in Waze's own settings list,
  speed-camera icons on the map, a per-surface FPS counter and the compass keys), and
  [#50](https://github.com/Forsigh/waze-patches/pull/50) (Driving assistant preview: route, weather,
  police, speed and stop settings, and the hide-recent-destinations fix for route-overview Go on 5.29) and
  [#60](https://github.com/Forsigh/waze-patches/pull/60) (5.30 road-feedback radar alerts, police controls,
  stop-sign streaming fetch and the readable Picture-in-picture window)
- Used by: **Additional players as audio partners**, **Alert distances** (the sheet behind the Alerts row),
  **Speed cameras** / **Camera units**, **Show FPS**, the compass rows, the settings entry itself,
  **Driving assistant** and **Picture-in-picture**.
- Ported from them: the audio-app picker, the sheet's level chips, per-alert steppers, enforcement zones and
  reset path; the `radars_v3` feed client (country files, ETag revalidation, weekly refresh, entry-on-drive),
  the phone card, the Android Auto alert card and its "Waze's alerts go first" rule, and the 24-language
  strings; and the settings-tree injector with its marker-funnel camera icons.
- Changed here: their Mod settings page was dropped - every feature hangs off the in-app panel instead, the
  switch and units live in `forsigh_settings.xml`, and every lambda became an anonymous class so D8 cannot
  emit default-package synthetics that collide with Waze's own classes. The settings entry lands through the
  panel's own tree hook, and the skin writes the theme picker makes are atomic.

## Loupric: Morphe Waze music patch
- Repository: https://github.com/Loupric/morphe-waze-music-patch (GPLv3), release v1.0.2, commit e9de88d0e579c19e8b71ee37f287eac6e48f5979
- Used by: **Additional players as audio partners**
- Ported from them: both edits, the manifest `<queries>` declaration and the `updateAppList` injection that builds the partner entry with the five-argument `au` constructor (feature bits 0x200001).
- Changed here: the fingerprint is pinned by class name and signature, and the patch also forces Waze's audio-extension switches so the partner does not depend on a server rollout.

## aaayd: Waze custom patches
- Repository: https://github.com/aaayd/waze-custom-patches (GPLv3), release waze-5.25.0.1-1030736-patches-1.15, commit b6811e594b1ea51167f22535e9d7476cb3da7554
- Used by: **Unlock driver moods** (their moods opening) and the resource refresh (SkinRefreshPatch).

## MorpheApp: morphe-patches
- Repository: https://github.com/MorpheApp/morphe-patches (GPLv3, with the Section 7 notice terms in their NOTICE; the preserved notice travels in our file header)
- Used by: **Disable Play Store updates**, adapted: the version code is locked above Play's ceiling and in-app reads of the version are preserved.

## OpenStreetMap contributors: stop sign data
- Data: © OpenStreetMap contributors, available under the Open Database License (ODbL) 1.0, https://www.openstreetmap.org/copyright
- Used by: **Stop signs on the map**. No pack is bundled; users import a SQLite pack or fetch a named city or country from the public Overpass API. Positions stay on the device and are not sent anywhere.
- Build a pack from any Geofabrik extract with `python tools/osm_stop_signs.py <extract.osm.pbf> <out.db> <unused.java> <version> <region>`.

## bearinmindcat: morphe-patches
- Repository: https://github.com/bearinmindcat/morphe-patches (GPLv3), release v2.5.5, commit de89b20;
  key/seam research also cross-checked against release v2.10.6, commit 100da313fb53c52bd0b089736cabf6923df72e5f
- Used by: **Speed-limit sign style**, **Report speed limit**, the phone side of **Keep Waze alive**,
  the extra keys folded into **Remove ads**, **Enable police & enforcement alerts** and **Alert distances**,
  and (seam ideas and cross-checked key names only, our own code) **No Google Assistant**, **No AI reporting**,
  **Average speed zone bar** and **Speed cameras everywhere**.
- Ported from them (in v2.5.5 items): the hook points and key sets named above.
- Ideas cross-checked at v2.10.6 without copying code: Google Assistant master flag pinning, the core
  conversational-reporting key list, native zone-update/insight/speedometer hook seams and wrapping Waze's
  Android Auto car-pill holder through its public `(Bitmap)` constructor, and the 6% / 6 km/h tolerance defaults.
- Changed here: their versions are adjustable in-app; ours apply the same keys through Morphe-side options or
  our own Forsigh Patches switches and `ConfigGate`/`ConfigOps` emitter. **No Google Assistant** also pins
  `GOOGLE_ASSISTANT_OPT_IN_FLOW_ENABLED` and `GOOGLE_ASSISTANT_MIC_ON_MAP` (our additions); **No AI reporting**
  adds `_AGENT_NEW_UI_ENABLED` and `_AAOS_ENABLED`; **Average speed zone bar** re-anchors zone callbacks on
  `AverageSpeedCameraNativeManager` (their `NavigationInfoNativeManager` class is absent on 5.29.5.0/5.30.0.0),
  renders with our own `Hud` and our own AA pill bitmap/layout, and uses its own `avg_zone_bar_on` switch;
  **Speed cameras everywhere** deliberately does not touch `enf`'s keys and pairs its own unowned keys with
  our Radarbot external-camera bridge.

## ShindouAris: morphe-patches (Google Maps traffic overlay)
- Repository: https://github.com/ShindouAris/morphe-patches (GPLv3), dev branch v1.18.0-dev.4, commit 4f2513c; traffic code from commit 597a034, Waze Mod upstream sync commit 3fb2764
- Used by: **Google Maps traffic** (Waze 5.30.0.0 experimental target)
- Ported from them: the ten traffic Java classes in `extensions/waze/google-traffic/` and the map-hook call sites (the local 5.30 patch carries its own wiring; the original native generator and `libgwtraffic` delta are not included because their source is not public and the delta is locked to Waze 5.27.90.900).

