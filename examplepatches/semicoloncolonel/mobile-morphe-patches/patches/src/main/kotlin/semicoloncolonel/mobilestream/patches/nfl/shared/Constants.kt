package semicoloncolonel.mobilestream.patches.nfl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NFL",
        packageName = "com.gotv.nflgamecenter.us.lite",
        description = "The NFL phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x013369,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "61.0.19"),
            AppTarget("61.0.21", versionCode = 1357073),
            AppTarget("61.0.22", versionCode = 1357188),
            AppTarget("61.0.23", versionCode = 1357266),
            devTarget("61.0.24", versionCode = 1357416),
            devTarget("61.0.25", versionCode = 1357514),
            AppTarget("61.0.18", versionCode = 1356680),
        )
    )
}
