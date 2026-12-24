package semicoloncolonel.mobilestream.patches.paramount.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Paramount+",
        packageName = "com.cbs.app",
        description = "The phone app, not the Android TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0064FF,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("17.3.0"),
            AppTarget("17.4.1", versionCode = 420001015),
            AppTarget("17.5.0", versionCode = 420001043),
            devTarget("17.6.0", versionCode = 420001075),
            AppTarget("17.2.0", versionCode = 420000962),
        )
    )

    // The international app, which accounts outside the US sign in to. It shares
// the US app's code: Skip ads and picture-in-picture do not match the older
// 16.17.0, so only the version matching the US target is listed.
    val INTERNATIONAL_COMPATIBILITY = Compatibility(
        name = "Paramount+",
        packageName = "com.cbs.ca",
        description = "The international phone app, for accounts outside the US.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0064FF,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("17.5.0"),
        )
    )
}
