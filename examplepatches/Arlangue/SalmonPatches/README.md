# 🐟 Salmon Patches

Morphe patch bundle for the Google Street View Android app.

## Add to Morphe

Click here to add these patches to Morphe:

https://morphe.software/add-source?github=Arlangue/SalmonPatches

Or manually add this repository URL as a patch source in Morphe Manager:

https://github.com/Arlangue/SalmonPatches

You can also download the bundle directly:
[`dist/streetview-photosphere-fix.mpp`](dist/streetview-photosphere-fix.mpp)

## Patches

Target app: **Street View** (`com.google.android.street`), tested on version `2.0.0.484371618`
(versionCode `66899`, arm64-v8a, Android 14).

| Patch | Description |
| --- | --- |
| **Fix Photo Sphere save** | Saves captured Photo Spheres to `Pictures/panoramas` on Android 11+ by skipping the obsolete `WRITE_EXTERNAL_STORAGE` permission check that leaves the saved file empty. |
| **Open local Photo Spheres without sign-in** | Hides the signed-out profile content scrim so local Photo Sphere cards can be opened from the profile tab without signing in to a Google account. |

Both patches are enabled by default.

## Building

```bash
./gradlew buildAndroid
# output: patches/build/libs/patches-*.mpp
```

The built bundle is also committed at `dist/streetview-photosphere-fix.mpp` for direct download.

## Development notes

See [`AGENTS.md`](AGENTS.md) for the root-cause analysis, bytecode fingerprints, device test
evidence and instructions for porting the patches to another Street View version.

## License

Salmon Patches are licensed under the GNU General Public License v3.0. See `LICENSE` and
`NOTICE`.
