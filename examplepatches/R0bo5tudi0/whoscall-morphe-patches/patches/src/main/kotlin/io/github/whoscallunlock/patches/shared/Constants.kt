package io.github.whoscallunlock.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * 补丁包的目标应用与版本声明。
 *
 * 本补丁包只针对 Whoscall 8.50 (versionCode 85001976) 的原版 APK 构建，
 * 其它版本请勿套用。
 */
object Constants {
    /** Whoscall 的 Android 包名。 */
    const val WHOSCALL_PACKAGE = "gogolook.callgogolook2"

    /** Whoscall 8.50 的 versionCode。 */
    const val WHOSCALL_850_VERSION_CODE = 85001976

    val COMPATIBILITY_WHOSCALL = Compatibility(
        name = "Whoscall",
        packageName = WHOSCALL_PACKAGE,
        description = "来电识别、陌生号码识别与骚扰拦截应用",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(
                version = "8.50",
                versionCode = WHOSCALL_850_VERSION_CODE,
                minSdk = 32,
                description = "仅支持 Whoscall 8.50（versionCode 85001976，minSdk 32）的原版 APK"
            )
        )
    )
}
