package app.sledgesune.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SYNCME = Compatibility(
        name = "Sync.ME",
        packageName = "com.syncme.syncmeapp",
        // APKMirror ships this app as a split bundle (.apkm).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x089CFC,
        targets = listOf(
            // Version the patch was developed and verified against.
            AppTarget(version = "4.71.2.1"),
            // The fingerprint avoids obfuscated names, so newer versions will likely work too.
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_WAZE = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            // Stable release; every fingerprint verified against this build. (The beta 5.27.4.900 it was first
            // developed on shared the same obfuscation mapping, but is no longer listed.)
            AppTarget(version = "5.27.0.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    /** CP - Comboios de Portugal. A Flutter app; only its Android shell (Java) can be patched. */
    val COMPATIBILITY_CP = Compatibility(
        name = "CP",
        packageName = "pt.cp.mobiapp",
        // Tested with a single ("antisplit") APK.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6CA437,
        targets = listOf(
            // Version the patch was developed against.
            AppTarget(version = "2.3.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    /** pixiv. APKMirror ships 6.203.0 as a single universal APK. */
    val COMPATIBILITY_PIXIV = Compatibility(
        name = "pixiv",
        packageName = "jp.pxv.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0096FA,
        targets = listOf(
            // Version the patch was developed against.
            AppTarget(version = "6.203.0"),
            // Hooks only un-obfuscated Material library code, so newer versions will likely work too.
            AppTarget(version = null, isExperimental = true),
        )
    )
}
