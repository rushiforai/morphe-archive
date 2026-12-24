package semicoloncolonel.mobilestream.patches.nytimes.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The New York Times",
        packageName = "com.nytimes.android",
        description = "The New York Times news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget("11.99.0", versionCode = 11474926),
            AppTarget("12.0.0", versionCode = 12475013),
            AppTarget("12.1.0", versionCode = 12475161),
            AppTarget("12.2.0", versionCode = 12475331),
            devTarget("12.3.0", versionCode = 12475394),
            devTarget("12.4.0", versionCode = 12475574),
            // No version code: predates the version code rule.
            AppTarget("11.98.2"),
            // No version code: predates the version code rule.
            AppTarget("11.98.0"),
        ),
    )

    // No version targets: the unlock fingerprint is a stable method name on
    // the entitlement class. Apply to any build of the package so a new
    // release does not need a Constants update before the patch can run.
    val UNLOCK_COMPATIBILITY = Compatibility(
        name = "The New York Times",
        packageName = "com.nytimes.android",
        description = "The New York Times news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
    )
}
