package semicoloncolonel.mobilestream.patches.pbs.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "PBS",
        packageName = "com.pbs.video",
        description = "The PBS app for phones.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2638C4,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("5.27.0"),
            devTarget("5.28.0", versionCode = 515814),
        )
    )
}
