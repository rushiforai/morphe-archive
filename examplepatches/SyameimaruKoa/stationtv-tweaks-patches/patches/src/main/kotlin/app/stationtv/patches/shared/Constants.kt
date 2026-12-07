package app.stationtv.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_STATIONTV = Compatibility(
        name = "StationTV",
        packageName = "jp.pixela.px02.stationtv.localtuner.full.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1565C0,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(
                version = "2.0028-r47276",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2847276),
                minSdk = 28
            )
        )
    )
}
