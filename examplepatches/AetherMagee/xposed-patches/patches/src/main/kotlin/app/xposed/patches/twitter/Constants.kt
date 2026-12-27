package app.xposed.patches.twitter

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val EXTENSION_PATH = "extensions/extension.mpe"
    const val HOOKS_CLASS = "Lapp/xposed/extension/Hooks;"
    const val NEWX_HOOKS_CLASS = "Lapp/xposed/extension/NewXHooks;"
    const val NEWX_COMPOSE_CLASS = "Lapp/xposed/extension/NewXCompose;"

    val COMPATIBILITY_X = Compatibility(
        name = "Twitter",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "12.19.1-release.0"),
        ),
    )

    val COMPATIBILITY_NEW_X = Compatibility(
        name = "NewX",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "12.43.0-prod.01", minSdk = 29),
            AppTarget(version = "12.50.0-prod.01", minSdk = 29),
            AppTarget(version = "12.53.0-prod.01", minSdk = 29),
        ),
    )
}
