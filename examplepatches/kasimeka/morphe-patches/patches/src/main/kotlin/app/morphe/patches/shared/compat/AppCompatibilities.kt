package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

internal object AppCompatibilities {

    val BUSUU = Compatibility(
        name = "Busuu",
        packageName = "com.busuu.android.enc",
        appIconColor = 0x116EEE,
        targets = listOf(
            AppTarget("32.44.1(1717099)"),
        ),
    )

    val CIB_PAY = Compatibility(
        name = "CIB Pay",
        packageName = "com.emcrey.cibpay",
        appIconColor = 0x005BAC,
        targets = listOf(
            AppTarget("1.0.1.0", versionCode = 55),
        ),
    )

    val GOOGLE_PHOTOS = Compatibility(
        name = "Google Photos",
        packageName = "com.google.android.apps.photos",
        apkFileType = ApkFileType.APK,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0xFC3F3C,
        targets = listOf(
            AppTarget("8.3.0.1032258758"),
            AppTarget("8.4.0.1038368332"),
        ),
    )
}
