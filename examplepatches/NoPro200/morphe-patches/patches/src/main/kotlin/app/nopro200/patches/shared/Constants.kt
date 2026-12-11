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
