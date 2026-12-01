package app.focusguard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Firefox for Android (`org.mozilla.firefox`).
     *
     * The patches contain no Firefox-version-specific logic: every code address, register number
     * and parameter position is derived at patch time from the methods the fingerprints match. If
     * a future Firefox changes something the patches cannot verify, they fail with a
     * [app.morphe.patcher.patch.PatchException] instead of guessing.
     *
     * `version = null` advertises the patches for every Firefox version as experimental, because
     * no version other than 160.0 has been verified. 160.0 is the version the patches were
     * developed and audited against.
     */
    val FIREFOX_COMPATIBILITY = Compatibility(
        name = "Firefox",
        packageName = "org.mozilla.firefox",
        // Firefox for Android is distributed as a regular APK file.
        apkFileType = ApkFileType.APK,
        // Firefox brand orange, used for the app icon in Morphe Manager.
        appIconColor = 0xFF7139,
        targets = listOf(
            // Any version. Experimental, because only 160.0 is verified.
            AppTarget(version = null, isExperimental = true),
            // Version confirmed working.
            AppTarget(version = "160.0"),
        ),
    )
}
