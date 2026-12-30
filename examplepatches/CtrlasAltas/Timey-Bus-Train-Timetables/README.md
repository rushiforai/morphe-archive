# Aevryn Timey Patches

<img src=".github/assets/timey-app-icon.png" alt="Original Timey app icon" width="88" align="right">

Independent patches for **Timey — Bus & Train Timetables**, compatible with Morphe. No modified APK is distributed.

<a href="https://morphe.software/add-source?github=CtrlasAltas/Timey-Bus-Train-Timetables&amp;name=Aevryn%20Timey%20Patches&amp;app=com.ntacticsoftware.rigapublictransport">
  <img src=".github/assets/add-to-morphe.svg" alt="Add Aevryn Timey Patches to Morphe" height="48">
</a>

## Supported app

<!-- PATCHES_START -->
> **[v0.3.1](https://github.com/CtrlasAltas/Timey-Bus-Train-Timetables/releases/tag/v0.3.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src=".github/assets/timey-app-icon.png" width="24" height="24" align="absmiddle" alt=""> [**Timey**](PATCHES.md#timey-comntacticsoftwarerigapublictransport) | 2 | `4.4.3` | [`com.ntacticsoftware.rigapublictransport`](https://play.google.com/store/apps/details?id=com.ntacticsoftware.rigapublictransport) |
<!-- PATCHES_END -->

Supported input: **Timey 4.4.3 (version code 357), ARM64-v8a XAPK**. Other versions are not supported.

## Patches

| Patch | Default | Description |
|---|---|---|
| OpenFreeMap | On | Replace the embedded Google map view with bundled MapLibre and OpenFreeMap. Original transit badges display route numbers and type icons. Stops, selected stops and clusters are distinguished. |
| Remove ads | On | Block ordinary banner, house/referral, native, interstitial and app-open advertising. Rewarded ads and purchase checks remain unchanged. |

## Install

> [!IMPORTANT]
> **Device-test compatibility**
>
> The maintainer reported that the working configuration also used a separate PairIP-related patch from **[Doom's Morphe Patches v1.25.0](https://github.com/vomw/morphe-patches)**. Our two patches were verified to build and rebuild the supported APK, but standalone operation on a physical device without the additional third-party patch has not been confirmed.
>
> That third-party patch is not included, maintained, or verified by this project.

1. Install Morphe Manager from [morphe.software](https://morphe.software/).
2. Add this repository as a remote source using the button above, or paste its GitHub URL in Morphe's **Sources** page. Alternatively, download the MPP from [Releases](https://github.com/CtrlasAltas/Timey-Bus-Train-Timetables/releases).
3. Download the [original Timey app from APKPure](https://apkpure.net/timey-bus-train-timetables/com.ntacticsoftware.rigapublictransport). Select **4.4.3, version code 357, ARM64-v8a XAPK** (not a newer version). Use the untouched XAPK as input in Morphe and choose the desired patches. Both are enabled by default.
4. Back up favorites/settings and retain your own signing key for future updates.

**Tested original XAPK:** 102.6 MB, SHA-256:

```text
99094e47454dea22cdceba18fad5418b52ac45ee3e042da702e21abd28157583
```

This hash identifies the exact XAPK used for the v0.3.1 validation. APKPure is a third-party download source; we do not host the original app. If its listing changes, select the supported version and check the file hash before proceeding. The original app does not need to be installed before patching.

No third-party patch code, license-check bypass, premium unlock, original APK or private signing key is included. Original application authorization is unchanged; modified or re-signed apps can be rejected by the original app's integrity checks.

## Maps

OpenFreeMap provides public map tiles using OpenStreetMap data and OpenMapTiles. See [OpenFreeMap](https://openfreemap.org/) and [MapLibre GL JS](https://maplibre.org/maplibre-gl-js/docs/). WebView/WebGL and internet access are required. No Google Cloud account or map billing key is used by this replacement view. Timey still provides the live transport, stop, timetable and route data; address lookup and routing outside the embedded view remain Timey's existing services. The original separate Google watermark may still be visible.

Marker imagery is original and generated locally. Recognized transport types receive their own pictogram, while unknown types use a general transit glyph. Unsupported or failed icon renders safely fall back to circles. Selected stops have a gold outline, clusters show counts, and original route colors are retained.

## Version and verification

The first public release is **v0.3.1**, tested by the maintainer on Android. Automated compilation, APK rebuild, archive integrity, catalog and marker adapter checks passed; see [verification.json](verification.json). Physical device testing was reported by the maintainer; results are not a guarantee of other devices or app versions.

The published binary is the exact approved MPP, not a separately rebuilt candidate. See the SHA-256 file in Releases. Public bundles currently do not have a publisher signature.

## Development

- Requires Java 21 and Python 3; `python3 scripts/build.py` downloads SHA-256-pinned public dependencies and produces a candidate MPP plus a catalog in `build-output/`.
- Regenerate the patch documentation and its package-specific original app icon from the catalog with `python3 .github/scripts/generate_patches_readme.py CtrlasAltas/Timey-Bus-Train-Timetables main`.
- Run `node test_map.js` with `@napi-rs/canvas@0.1.100` installed for marker-art and map-adapter tests. Test original-app compatibility using your own XAPK and Morphe; do not commit an APK or private signing key.
- GitHub Actions builds candidates on dev and pull requests. The release workflow checks a rebuilt candidate catalog against the actual approved MPP and the approval's source digest before publishing the exact approved artifact. It will not overwrite an existing version.
- [release/approved.json](release/approved.json) records the artifact and source hashes for the tested release. For a new release, version the source, build and device-test the candidate, then regenerate the patch catalog and bundle metadata, stage a new approved artifact/checksum/notes, and push the approval to main. The release workflow runs automatically for new approvals.

## License and credits

The patch project is GPL-3.0; see [LICENSE](LICENSE). The Morphe template notice and the original template catalog generator copyright are retained. The bundled MapLibre distribution is under its BSD license; see [MAPLIBRE-LICENSE.txt](map-assets/MAPLIBRE-LICENSE.txt). Map credits include OpenFreeMap, OpenMapTiles and OpenStreetMap.

The original Timey app icon is displayed only to identify the supported application. It belongs to its respective rights holder and is not covered by the patch project's GPL license.

Aevryn Timey Patches is independent and is not affiliated with Timey, Morphe, OpenFreeMap or the transport operators.
