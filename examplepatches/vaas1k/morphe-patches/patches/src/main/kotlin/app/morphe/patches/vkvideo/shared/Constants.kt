package app.morphe.patches.vkvideo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val VK_VIDEO_PACKAGE_NAME = "com.vk.vkvideo"
    const val VK_VIDEO_TV_PACKAGE_NAME = "com.vk.tv"

    val COMPATIBILITY_VK_VIDEO_TV = Compatibility(
        name = "VK Video for Android TV",
        packageName = VK_VIDEO_TV_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0077FF,
        targets = listOf(
            AppTarget(
                version = "2.129",
                minSdk = 28,
                isExperimental = false
            )
        )
    )

    val COMPATIBILITY_VK_VIDEO = Compatibility(
        name = "VK Video",
        packageName = VK_VIDEO_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0077FF,
        targets = listOf(
            AppTarget(
                version = "2.4",
                minSdk = 28,
                isExperimental = false
            ),
            AppTarget(
                version = "2.3",
                minSdk = 28,
                isExperimental = false
            ),
            AppTarget(
                version = "2.2",
                minSdk = 28,
                isExperimental = false
            ),
            AppTarget(
                version = "2.0",
                minSdk = 28,
                isExperimental = false
            ),
            AppTarget(
                version = "1.168",
                minSdk = 26,
                isExperimental = false
            )
        )
    )
}
