package app.brokenn.patches.sdmaid.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_SDMAID = Compatibility(
        name = "SD Maid 1 - System Cleaner",
        packageName = "eu.thedarken.sdm",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x93C55D,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "5.6.3")
        )
    )
}
