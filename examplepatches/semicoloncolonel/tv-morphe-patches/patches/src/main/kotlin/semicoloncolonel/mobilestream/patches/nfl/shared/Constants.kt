package semicoloncolonel.mobilestream.patches.nfl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NFL",
        packageName = "com.gotv.nflgamecenter.us.lite",
        description = "The NFL app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x013369,
        targets = listOf(
            AppTarget("18.27.0"),
            AppTarget("18.28.0", versionCode = 101397113),
            AppTarget("18.29.0", versionCode = 101397380),
            AppTarget("18.30.0", versionCode = 101397600),
        ),
        formFactor = FormFactor.TV,
    )
}
