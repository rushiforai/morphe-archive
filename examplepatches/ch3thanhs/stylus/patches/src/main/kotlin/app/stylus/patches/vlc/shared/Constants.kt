package app.stylus.patches.vlc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_VLC = Compatibility(
        name = "VLC for Android",
        packageName = "org.videolan.vlc",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF8800,
        signatures = setOf(
            "c8768d2cea0c4b622e419b4b4715981946821e4ebc035fb41776cad395a7f68e"
        ),
        targets = listOf(
            AppTarget(
                version = "3.7.2",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 13070206,
                    SupportedAbi.ARMEABI_V7A to 13070205,
                    SupportedAbi.X86_64 to 13070208,
                    SupportedAbi.X86 to 13070207,
                ),
                minSdk = 21,
            ),
        ),
    )
}
