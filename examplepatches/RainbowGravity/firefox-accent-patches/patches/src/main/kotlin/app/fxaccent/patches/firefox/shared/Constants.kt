package app.fxaccent.patches.firefox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Firefox for Android, release channel.
     *
     * 162.0 is the version the patch was developed and tested against (Nova palette).
     * Older versions use the Photon/Acorn palette and are not supported.
     */
    val COMPATIBILITY_FIREFOX = Compatibility(
        name = "Firefox",
        packageName = "org.mozilla.firefox",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF7139,
        targets = listOf(
            // Newer versions: likely to work while Firefox keeps the Nova palette.
            // If it does not, the patch fails with a clear message and the APK is not changed.
            AppTarget(version = null, isExperimental = true),
            AppTarget(version = "162.0"),
        ),
    )
}
