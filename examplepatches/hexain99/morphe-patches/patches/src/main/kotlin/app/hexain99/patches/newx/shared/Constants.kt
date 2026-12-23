package app.hexain99.patches.newx.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Matches Piko's NewX compatibility (crimera/piko `dev`, `COMPATIBILITY_NEW_X`): X Lite, the
     * Compose rewrite of X, which keeps the `com.twitter.android` package name.
     * Morphe Manager offers both bundles for the same app and versions only while these agree,
     * so when Piko adds or drops a NewX version, update [Compatibility.targets] here too.
     */
    val COMPATIBILITY_NEW_X = Compatibility(
        name = "NewX",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "12.50.0-prod.01"),
            AppTarget(version = "12.53.0-prod.01", minSdk = 28),
        ),
    )

    /**
     * Piko lists NewX patches under this category in Morphe Manager; using the same name puts
     * this bundle's patches next to them.
     */
    const val CATEGORY_NEW_X = "NewX patches"

    /**
     * Extension classes live under their own package so they never collide with
     * Piko's extension classes (`app.morphe.extension.*`) when both bundles are applied.
     */
    const val EXTENSION_PACKAGE = "Lapp/hexain99/extension/newx"
}
