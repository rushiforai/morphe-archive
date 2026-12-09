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
                version = "8.3.0.1032258758",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.2.1.1030301731",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.2.1.1030128190",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.2.0.1026567706",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.2.0.1023899193",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.1.0.1023737660",
                isExperimental = true,
            ),
            AppTarget(
                version = "8.1.0.1020990585",
                isExperimental = true,
            ),
            AppTarget("8.0.0.1011730683"),
        ),
    )
}
