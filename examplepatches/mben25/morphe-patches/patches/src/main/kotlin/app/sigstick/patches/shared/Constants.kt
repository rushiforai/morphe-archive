package app.sigstick.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Verified against the decompiled `apps/sigstick/smali` (5.33.1) and 5.28.1 (versionCode 249).
     * 5.28.1 is the first R8-obfuscated build, so 5.25.0 (unobfuscated, different SDK
     * signatures) is no longer matched.
     */
    val COMPATIBILITY_SIGSTICK = Compatibility(
        name = "SigStick",
        packageName = "com.sigstick.myapp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x527AE9,
        targets = listOf(
            AppTarget(version = "5.33.1"),
            AppTarget(version = "5.28.1"),
        ),
    )
}
