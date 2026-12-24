package semicoloncolonel.mobilestream.patches.walmart.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Walmart",
        packageName = "com.walmart.android",
        description = "The Walmart shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0071DC,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "26.42.2"),
            AppTarget("26.42.3", versionCode = 26420338),
            devTarget("26.48", versionCode = 26480014),
            devTarget("26.49", versionCode = 26490013),
            // No version code: predates the version code rule.
            AppTarget(version = "26.42.1"),
            AppTarget("26.42", versionCode = 26420013),
            AppTarget("26.38", versionCode = 26380016),
        )
    )
}
