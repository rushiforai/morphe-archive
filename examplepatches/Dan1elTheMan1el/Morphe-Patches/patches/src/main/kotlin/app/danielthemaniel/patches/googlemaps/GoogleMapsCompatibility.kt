package app.danielthemaniel.patches.googlemaps

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Google Maps is R8-obfuscated and its class names change every build. The Find Hub patch resolves
 * the map-label classes structurally; the location-sharing classes come from a per-build table
 * (MapsBuild), matched against the APK at patch time, so another build fails with a PatchException.
 *
 * Meant to be patched in the same run as the bearinmind patches Maps bundle, which supports 26.44.06 only,
 * so 26.47 is marked experimental and Morphe recommends 26.44.06. "Native navigation for Android Auto"
 * carries a name table per build (ABI_TABLES).
 */
internal val COMPATIBILITY_GOOGLE_MAPS = Compatibility(
    name = "Google Maps",
    packageName = "com.google.android.apps.maps",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x34A853,
    targets = listOf(
        AppTarget(version = "26.47.00.1022347503", versionCode = 1068892333, isExperimental = true),
        AppTarget(version = "26.44.06.1006895251", versionCode = 1068856906),
    ),
)

