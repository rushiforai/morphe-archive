package app.dutchpharaoh.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val GEARSLIP_PACKAGE = "app.seb3thehacker.gearslip"

    val COMPATIBILITY_GEARSLIP = Compatibility(
        name = "Gearslip",
        packageName = GEARSLIP_PACKAGE,
        // Gearslip is published as a single universal APK on GitHub.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F1F1F,
        targets = listOf(
            AppTarget(
                version = "0.4.0-alpha",
            ),
        ),
    )
}
