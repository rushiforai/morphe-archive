# mapscompat: the Android 10 layer of "Android 10 support" (Maps Automotive 26.11)

## What is here
- `src/app/mapsvoice/mapscompat/Api.java` (generated): one static shim per Android 11/12 member of a class Android 10
  has. Names: `Owner_member` (the object as the first parameter), `Owner_get_FIELD`, `Owner_new`. Owner is the simple
  binary name with `$` as `_`.
- `Api.java` also ends with hand-written shims (`Gen.EXTRA`) for older members Maps calls with values only newer
  Android knows: `NetworkRequest.Builder.addCapability/removeCapability` drop a capability this Android lacks (Maps
  removes NOT_VCN_MANAGED, 28, which throws on Android 10 and 11).
- `src/app/mapsvoice/mapscompat/Fallbacks.java` (hand-written): the Android 10 fallbacks the shims use.
- `src/android/...`: 31 generated stand-ins for classes Android 10 lacks. Inner classes whose outer class exists on
  Android 10 are top-level files named `Outer$Inner`.
- `tools/`: the generator.
  - `apiscan.py` and `members.py` list what Maps uses (`members-26.11.tsv`).
  - `Gen.java` writes `Api.java` and the stand-ins.
  - `Probe.java` (run with app_process on the Android 10 emulator) checks which classes Android 10 really has
    (`android10-missing-classes.txt`). WindowInsets$Type, android.icu.number.* and GnssCapabilities are there but hidden,
    so they go through shims and get no stand-ins.
- `build.sh`: javac (`-source 8`, newest android.jar) and d8 (`--min-api 29`) into
  `patches/src/main/resources/extensions/mapscompat.mpe`. Run it after changing `src/`. Gradle can't build this:
  it refuses `android.*` class names.

## Tested (Maps 26.11.300002.E, local bundle, Morphe Desktop CLI 2.7.0)
- Patching: both patches apply.
  - Android 10 support: 148 calls and field reads go through shims.
  - MicroG-RE support: 31 manifest names, 143 code strings, 3 availability checks, 2 location actions,
    9 Car.createCar calls, system-user exit skipped.
- Android 10 emulator (BYD_Android_10: API 29, google_apis x86_64, 1920x1080), with MicroG-RE pulled from the
  Android 17 emulator:
  - Maps starts; onboarding (welcome, trip data, privacy centre) works and the map screen opens.
  - Settings opens.
  - No crashes in any Maps process.
  - Map tiles stay empty: MicroG-RE's Cronet module ships only `lib/arm64-v8a/libcronet.*.so`, so in an x86_64 Maps
    process Cronet waits forever for its library (`CronetLibraryLoader.ensureInitializedOnInitThread`) and nothing is
    fetched. Maps' own fallback (`JavaCronetProvider`, HttpURLConnection) can't do the bidirectional streams Maps
    needs either.
  - ARM head units load MicroG-RE's Cronet, but tiles on real Android 10 hardware are still to be confirmed.
- Android 17 emulator (x86_64): the map and tiles load, and onboarding works. Android 14 and up use Android's own
  Cronet (HttpEngine).

## Left
- Confirm on a real Android 10 BYD (DiLink 3): tiles, search, navigation, voice.
- With a newer Maps, read the patch log's "no shim for" list, regenerate with `tools/`, and run `build.sh`.
  - Today's two entries (`EdgeEffect_new(Context)`, `Font_Builder_new(Resources,int)`) exist on Android 10 and need
    no shim, so the patch leaves them out of that list (`ON_ANDROID_10`).
