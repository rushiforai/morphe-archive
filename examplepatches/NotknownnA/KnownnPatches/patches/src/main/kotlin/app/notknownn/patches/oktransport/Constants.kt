package app.notknownn.patches.oktransport

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Exact versionName values this bundle supports, newest first (Compatibility documents
    // "newest to oldest"; AppTarget.version has no ranges). Add a build only after validating
    // every locator against its pristine decompile.
    val SUPPORTED_VERSIONS = listOf(
        "1.53",
        "1.51"
    )

    val COMPATIBILITY_OKTRANSPORT = Compatibility(
        name = "Madrid Transit Planner & Times",
        packageName = "com.oktransportemadrid",
        // Base + config splits. 1.51: config.en, config.es, config.xxhdpi.
        // 1.53 adds config.arm64_v8a (AndroidX DataStore stub .so); APKS layout unchanged.
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml: colorPrimary = #000000 (colorPrimaryDark is also #000000).
        appIconColor = 0x000000,
        targets = SUPPORTED_VERSIONS.map { version ->
            AppTarget(
                version = version,
                // apktool.yml declares minSdkVersion 24 in both supported builds.
                minSdk = 24
            )
        }
    )
}
