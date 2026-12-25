package app.aapam.patches.cheq.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CHEQ = Compatibility(
        packageName = "com.cheq.retail",
        name = "CheQ",
        description = "CheQ: Credit Card Bill Payment & UPI",
        apkFileType = ApkFileType.APKM_REQUIRED,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "5.2.9",
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                minSdk = 29,
                isExperimental = true,
            ),
        ),
    )
}
