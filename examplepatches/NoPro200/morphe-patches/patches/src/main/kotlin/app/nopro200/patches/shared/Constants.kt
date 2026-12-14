package app.nopro200.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

/**
 * Carly OBD2 (com.iViNi.bmwhatLite).
 *
 * The app ships as an XAPK, so the patches require an XAPK and refuse to run on a bare base APK.
 * Only the version that was actually decompiled and tested is listed. Add another [AppTarget] once a
 * newer release has been verified; until then the patches simply report as incompatible.
 */
val COMPATIBILITY_CARLY = Compatibility(
    name = "Carly — OBD2 car scanner",
    packageName = "com.iViNi.bmwhatLite",
    apkFileType = ApkFileType.XAPK_REQUIRED,
    appIconColor = 0xEC8502,
    targets = listOf(
        AppTarget(
            version = "50.08",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 50012),
        ),
    ),
)

/**
 * AirConsole (com.airconsole.controller).
 *
 * The app is a thin Cordova shell that loads the whole platform as a remote page, so the patches
 * hook the WebView traffic instead of app logic. It also ships as an XAPK.
 */
val COMPATIBILITY_AIRCONSOLE = Compatibility(
    name = "AirConsole — Multiplayer games",
    packageName = "com.airconsole.controller",
    apkFileType = ApkFileType.XAPK_REQUIRED,
    appIconColor = 0x00C853,
    targets = listOf(
        AppTarget(
            version = "2.8.27",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 605087),
        ),
    ),
)
