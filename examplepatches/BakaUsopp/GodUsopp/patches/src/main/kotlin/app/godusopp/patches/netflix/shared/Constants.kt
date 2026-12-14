package app.godusopp.patches.netflix.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_NETFLIX_MOBILE = Compatibility(
        name = "Netflix",
        packageName = "com.netflix.mediaclient",
        apkFileType = ApkFileType.APKM,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(
                version = "9.96.0 build 14 74904",
                minSdk = 28,
            ),
        ),
    )
}
