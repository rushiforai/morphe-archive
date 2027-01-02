package app.aapam.patches.sunnxt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_SUN_NXT_TV = Compatibility(
        packageName = "com.suntv.sunnxt",
        name = "Sun NXT",
        description = "Sun NXT (Android TV)",
        apkFileType = ApkFileType.APKS,
        formFactor = FormFactor.TV,
        appIconColor = 0xE53935,
        signatures = setOf(
            "52541293d444e3645fe76ec6d3cb688b300ffb4ff5477ca212ffb40eee996848",
        ),
        targets = listOf(
            AppTarget(
                version = "5.1.21",
                minSdk = 21,
            ),
        ),
    )
}
