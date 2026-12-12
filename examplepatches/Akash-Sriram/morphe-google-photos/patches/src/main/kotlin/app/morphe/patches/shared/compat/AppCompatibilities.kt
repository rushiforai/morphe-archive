package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

internal object AppCompatibilities {

    val GOOGLE_PHOTOS = Compatibility(
        name = "Google Photos",
        packageName = "com.google.android.apps.photos",
        apkFileType = ApkFileType.APK,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0xFC3F3C,
        targets = listOf(
            AppTarget(
                version = "8.4.0.1038368332",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.3.0.1035852144",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.3.0.1034681970",
                isExperimental = true,
            ),
            AppTarget("8.3.0.1032258758"),
        ),
    )
}
