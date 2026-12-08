package app.notknownn.patches.youcut

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOUCUT = Compatibility(
        name = "YouCut",
        packageName = "com.camerasideas.trimmer",
        // Base + config.arm64_v8a + config.xxhdpi split set.
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml: co_1 = #fffe5722, aliased by app_main_color and
        // main_pro_icon_fill_color (colors.xml:109 / :14 / :319).
        appIconColor = 0xFE5722,
        targets = listOf(
            AppTarget(
                version = "1.730.1226",
                // apktool.yml declares minSdkVersion 26, so this matches the APK.
                minSdk = 26
            )
        )
    )
}
