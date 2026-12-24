# Moovit testing notes

Use the original Moovit 5.207.1.1819 APKM. Version 1.0.0 keeps the Android package ID `com.tranzmate`. A renamed installation has separate permissions and data. A differently signed installation of the same package can prevent an update.

## Default selection

The default build enables Block Telemetry & Trackers, GmsCore support, Remove Rate Us Prompts, Unlock Moovit+, Use Android location provider and Use Places API (New). Change app name and Change app icon are optional. Both keep the original package ID.

## Device checks

1. Open payment registration and verify the card form appears without entering details. The original package worked in testing where renamed builds failed. The exact reason for that difference is unconfirmed.
2. Try a known stop and a partial street name. Check autocomplete with Use Places API (New) enabled.
3. Start navigation, check the first location fix and test with the screen locked. The Android location patch uses Moovit's own LocationManager implementation. Turn it off to restore automatic provider selection.
4. Open multiple search results and verify routes, map markers, light and dark styles, and Back behavior. Test each after a cold start.
5. Check the Moovit+ tab and account menu before and after a refresh. Server-controlled features may remain unavailable.

## GmsCore and map rendering

Maps-only mode uses the MicroG-RE renderer when its signing certificate matches the tested 7.6.2 installation. Otherwise it falls back to the original Maps loader. Full service redirection is available by turning off maps-only mode. Its location setting affects the fused client only when the Android location patch is off.

The native crash in [MicroG-RE issue 440](https://github.com/MorpheApp/MicroG-RE/issues/440) matches five captured Moovit traces. Both map type and style changes can trigger the same annotation layer lookup. Custom styles remain enabled. The Moovit bundle does not modify MicroG-RE.

The location option was inspired by [ShindouAris's Google Maps patches](https://github.com/ShindouAris/morphe-patches).
