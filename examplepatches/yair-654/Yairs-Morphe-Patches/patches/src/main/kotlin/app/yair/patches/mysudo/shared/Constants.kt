package app.yair.patches.mysudo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Which app (and which versions of it) these patches are written for.
     * Most class names in MySudo are shortened and change with every version, so only tested versions work.
     */
    val COMPATIBILITY_MYSUDO = Compatibility(
        name = "MySudo",
        packageName = "com.anonyome.mysudo",
        // The Play Store delivers this app as a split bundle, so APKMirror/APKPure host it as a bundle too.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1D1D3B,
        targets = listOf(
            AppTarget(version = "2.19.0"),
        ),
    )
}
