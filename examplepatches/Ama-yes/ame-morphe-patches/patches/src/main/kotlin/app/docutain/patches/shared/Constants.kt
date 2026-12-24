package app.docutain.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_DOCUTAIN = Compatibility(
        name = "Docutain",
        packageName = "com.infosoft.docutain",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x3DACA6,
        signatures = setOf("e988a71584e799958c1481b5bdf4a6674ec39ed7d897ffd97ac4c7ca479bde0b"),
        targets = listOf(
            AppTarget(
                version = "0.2.65.1",
                versionCodes = mapOf(SupportedAbi.ARMEABI_V7A to 233)
            )
        )
    )
}
