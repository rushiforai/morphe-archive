## Aevryn Timey Patches 0.3.1

First public release, based on the maintainer's device-tested build.

- OpenFreeMap: replaces the embedded Google map view with MapLibre and public OpenFreeMap vector tiles.
- Original transit badges show route numbers and supported transport-type glyphs; stops, selected stops, and clusters have distinct markers.
- Remove ads: standard banner, referral/house, native, interstitial, and app-open advertising.
- The unused JUDU fallback was removed. Timey's own stop data is used.
- Supported target: Timey 4.4.3 (version code 357, ARM64-v8a XAPK), package `com.ntacticsoftware.rigapublictransport`.

Download the `.mpp` patch bundle or add the repository as a remote Morphe source.
This is an independent patch project; no Timey APK, third-party patch, license-check bypass, or premium unlock is included. Original app authorization and signing checks are unchanged. The original app may reject a modified or re-signed installation.

The published asset is the exact maintainer-tested build. The SHA-256 checksum is provided in SHA256SUMS. Map tiles require internet access; the native Android device must support the MapLibre WebView renderer.
