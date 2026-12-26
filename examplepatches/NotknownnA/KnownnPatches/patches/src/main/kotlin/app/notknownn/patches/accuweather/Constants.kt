package app.notknownn.patches.accuweather

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Exact versionName values this bundle supports, newest first (Compatibility documents
    // "newest to oldest"; AppTarget.version has no ranges). Add a build only after validating
    // every locator against its pristine decompile.
    val SUPPORTED_VERSIONS = listOf(
        "21.2.3-1-rc",
        "21.2.2-1-rc",
        "21.2.1-1-rc"
    )

    val COMPATIBILITY_ACCUWEATHER = Compatibility(
        name = "AccuWeather",
        packageName = "com.accuweather.android",
        // Base + config split set, identical on all supported builds:
        // base, split_config.arm64_v8a, split_config.en, split_config.xxhdpi.
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml colorOrange = #f05514 (line 86 on 21.2.1, 76 on 21.2.2/21.2.3).
        appIconColor = 0xF05514,
        targets = SUPPORTED_VERSIONS.map { version ->
            AppTarget(
                version = version,
                // apktool.yml declares minSdkVersion 32 in all supported builds.
                minSdk = 32
            )
        }
    )
}
