package app.musescore.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * MuseScore: sheet music (com.musescore.playerlite).
     *
     * The app ships as an App Bundle: the base APK plus an arm64-v8a split that
     * carries every native library (libhermesvm, libreactnative, libpairipcore,
     * libNtXtz...). Patch a split-merged (universal) APK, not the bare base.
     */
    val COMPATIBILITY_MUSESCORE = Compatibility(
        name = "MuseScore: sheet music",
        packageName = "com.musescore.playerlite",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F8FE5,
        targets = listOf(
            AppTarget(
                version = "2.14.61",
                versionCodes = mapOf(),
                description = "Verified 2026-12-14 · vc2701843 · XAPK arm64-v8a",
            ),
        ),
    )
}
